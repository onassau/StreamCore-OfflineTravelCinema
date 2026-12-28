package nl.streamcore.offline

import android.media.MediaDataSource
import android.media.MediaExtractor
import android.os.ParcelFileDescriptor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import nl.streamcore.ipc.OfflineReason
import nl.streamcore.ipc.OfflineState
import nl.streamcore.ipc.OfflineWire
import java.io.IOException

/** Why a transfer stopped before the film was complete. */
internal class Halt(val reason: OfflineReason) : IOException(reason.name)

/**
 * Brings the waiting titles in, one after the other and each through one connection. What cannot go on now waits and
 * is tried again with growing pauses; what cannot go on at all says why and leaves the rest of the queue alone.
 */
internal class Transfers(private val shelf: Shelf, private val source: () -> Source, private val blocked: () -> OfflineReason?,
    private val check: (Sealed, Long) -> Boolean = ::playable, private val pause: (suspend (Long) -> Unit)? = null) {
    private val one = Mutex()
    val busy get() = one.isLocked
    private val wake = Channel<Unit>(Channel.CONFLATED)
    /** Something was added or somebody asked to try now: a pause between two attempts ends. */
    fun poke() { wake.trySend(Unit) }
    private suspend fun rest(millis: Long) { pause?.invoke(millis) ?: withTimeoutOrNull(millis) { wake.receive() } }
    /** True when nothing is left to do; false when the rules or the connection do not allow it now. */
    suspend fun run(moved: (Long, Long) -> Unit = { _, _ -> }): Boolean = one.withLock {
        withContext(Dispatchers.IO) {
            val source = source(); var rounds = 0
            try {
                while (true) {
                    val waited = mutableSetOf<String>(); var progress = false
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val item = shelf.next(waited) ?: break
                        blocked()?.let { reason -> shelf.items().filter { it.state in Shelf.ACTIVE }.forEach { shelf.waiting(it.id, reason) }; return@withContext false }
                        val before = shelf.have(item.id)
                        try { bring(item.id, source, moved); progress = true } catch (e: CancellationException) { throw e } catch (e: Exception) {
                            currentCoroutineContext().ensureActive()
                            val reason = (e as? Halt)?.reason ?: OfflineReason.HOST
                            if (reason.again) { shelf.waiting(item.id, reason); waited += item.id; progress = progress || shelf.have(item.id) > before } else shelf.failed(item.id, reason)
                        }
                    }
                    if (waited.isEmpty()) return@withContext true
                    rounds = if (progress) 0 else rounds + 1
                    val watching = shelf.items().any { it.reason == OfflineReason.WATCHING }
                    rest(if (watching) 10_000L else minOf(300_000L, 5_000L shl minOf(rounds, 6)))
                }
                @Suppress("UNREACHABLE_CODE") true
            } finally { source.close() }
        }
    }

    private suspend fun bring(id: String, source: Source, moved: (Long, Long) -> Unit) {
        val host = source.connect() ?: throw Halt(OfflineReason.HOST)
        shelf.loading(id)
        val from = shelf.have(id)
        // A title that was complete but not checked yet, for example after a restart, needs no connection.
        shelf.item(id)?.let { if (it.total > 0 && from == it.total) return complete(id) }
        val answer = host.call(OfflineWire.FETCH, OfflineWire.request().apply { putString(OfflineWire.ID, id); putLong(OfflineWire.OFFSET, from) })
        answer.classLoader = ParcelFileDescriptor::class.java.classLoader
        if (!OfflineWire.ok(answer)) throw Halt(OfflineReason.of(answer.getString(OfflineWire.REASON)) ?: if (answer.getString(OfflineWire.STATUS) == OfflineWire.FAILED) OfflineReason.SERVER else OfflineReason.HOST)
        @Suppress("DEPRECATION")
        val pipe = answer.getParcelable<ParcelFileDescriptor>(OfflineWire.FILE) ?: throw Halt(OfflineReason.HOST)
        val total = answer.getLong(OfflineWire.TOTAL, -1); val offset = answer.getLong(OfflineWire.OFFSET)
        val input = ParcelFileDescriptor.AutoCloseInputStream(pipe)
        input.use {
            if (total <= 0) throw Halt(OfflineReason.UNSUPPORTED)
            val known = shelf.item(id) ?: return
            if (shelf.free < total - (if (known.total == total) from else 0) + RESERVE) throw Halt(OfflineReason.SPACE)
            // Another size means another file at the provider, and a server that cannot resume starts at the front again.
            if (offset != from || known.total > 0 && known.total != total) { if (offset != 0L) { shelf.writer(id, total, true)?.close(); throw Halt(OfflineReason.SERVER) } }
            coroutineScope {
                // Reading from a pipe does not listen to cancelling; closing it does.
                val guard = launch(start = CoroutineStart.UNDISPATCHED) { try { awaitCancellation() } finally { runCatching { pipe.close() } } }
                try {
                    (shelf.writer(id, total, restart = offset != from) ?: return@coroutineScope).use { film -> copy(id, input, pipe, film, total, moved) }
                } finally { guard.cancel() }
            }
        }
        if (shelf.item(id)?.state == OfflineState.LOADING && shelf.have(id) == total) complete(id)
    }
    private suspend fun copy(id: String, input: ParcelFileDescriptor.AutoCloseInputStream, pipe: ParcelFileDescriptor, film: Sealed, total: Long, moved: (Long, Long) -> Unit) {
        val block = ByteArray(Sealed.BLOCK); var filled = 0; var told = 0L; var synced = film.length
        shelf.progress(id, film.length)
        try {
            while (film.length < total) {
                val room = minOf((block.size - filled).toLong(), total - film.length - filled).toInt()
                val n = try { input.read(block, filled, room) } catch (e: IOException) { currentCoroutineContext().ensureActive(); -1 }
                if (n < 0) {
                    currentCoroutineContext().ensureActive()
                    val said = try { pipe.checkError(); null } catch (e: IOException) { e.message }
                    throw Halt(OfflineReason.entries.firstOrNull { it.name == said?.trim() } ?: OfflineReason.NETWORK)
                }
                filled += n
                if (filled < block.size && film.length + filled < total) continue
                if (film.length == 0L && looksLikeText(block, filled)) throw Halt(OfflineReason.UNSUPPORTED)
                film.append(block, filled); filled = 0
                val now = System.nanoTime() / 1_000_000
                if (now - told > 700) {
                    told = now; shelf.progress(id, film.length); moved(film.length, total)
                    currentCoroutineContext().ensureActive()
                    // Paused or removed by the user.
                    if (shelf.item(id)?.state != OfflineState.LOADING) return
                }
                if (film.length - synced >= SYNC) { film.sync(); synced = film.length }
            }
        } catch (e: IOException) {
            // A full disk shows as a failed write; the block that did not fit does not count.
            throw if (e is Halt) e else if (shelf.free < RESERVE / 4) Halt(OfflineReason.SPACE) else Halt(OfflineReason.NETWORK)
        } finally { runCatching { film.sync() }; shelf.progress(id, film.length) }
        moved(total, total)
    }
    /** The length is right. Now see that it can be opened and is not protected; only then it is offered as ready. */
    private fun complete(id: String) {
        shelf.progress(id, shelf.have(id))
        val (film, total) = shelf.reader(id) ?: return
        val fine = film.use { try { it.read(total - 1, 1, ByteArray(1)); check(it, total) } catch (e: java.security.GeneralSecurityException) { shelf.failed(id, OfflineReason.DAMAGED); return } }
        if (fine) shelf.finished(id) else shelf.failed(id, OfflineReason.UNSUPPORTED)
    }
    companion object {
        const val SYNC = 32L * 1024 * 1024
        /** Room that always stays free for the device itself. */
        const val RESERVE = 500_000_000L
        /** A playlist, a web page or an error message instead of a film. */
        fun looksLikeText(data: ByteArray, size: Int): Boolean {
            val head = String(data, 0, minOf(size, 64), Charsets.ISO_8859_1).trimStart('\u00EF', '\u00BB', '\u00BF', ' ', '\r', '\n', '\t')
            return head.startsWith("#EXT") || head.startsWith("<") || head.startsWith("{") || head.startsWith("[")
        }
        /** Android does not know every container that the player knows, so only protection is a reason to refuse. */
        fun playable(film: Sealed, total: Long): Boolean {
            val extractor = MediaExtractor()
            return try {
                extractor.setDataSource(object : MediaDataSource() {
                    override fun getSize() = total
                    override fun readAt(position: Long, buffer: ByteArray, offset: Int, size: Int): Int {
                        if (position >= total) return -1
                        val part = ByteArray(minOf(size.toLong(), total - position).toInt())
                        return film.read(position, part.size, part).also { part.copyInto(buffer, offset, 0, it) }
                    }
                    override fun close() {}
                })
                extractor.drmInitData == null && extractor.psshInfo.isNullOrEmpty()
            } catch (_: Exception) { true } finally { extractor.release() }
        }
    }
}
