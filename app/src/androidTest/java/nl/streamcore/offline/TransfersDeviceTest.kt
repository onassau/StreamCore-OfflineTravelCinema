package nl.streamcore.offline

import android.os.Bundle
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import nl.streamcore.ipc.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream
import kotlin.concurrent.thread
import kotlin.random.Random

/** The queue against a StreamCore that breaks off, refuses and starts at another place. */
@RunWith(AndroidJUnit4::class)
class TransfersDeviceTest {
    private val root = File(InstrumentationRegistry.getInstrumentation().targetContext.cacheDir, "transfers")
    private lateinit var shelf: Shelf
    private val a = "a".repeat(64); private val b = "b".repeat(64)
    private val film = Random(3).nextBytes(6 * Sealed.BLOCK + 99)
    private val asked = mutableListOf<Pair<String, Long>>()
    private val pauses = mutableListOf<Long>()
    @Before fun start() { root.deleteRecursively(); shelf = Shelf(root, DeviceKeys); shelf.add(a, OfflineCard("Night Train"), null, 1); shelf.add(b, OfflineCard("Harborline"), null, 2) }
    @After fun stop() { root.deleteRecursively() }

    /** [until] and [reason]: break off there, the way StreamCore does. */
    private fun send(from: Long, until: Int = film.size, reason: OfflineReason? = null, data: ByteArray = film): Bundle {
        val pipe = ParcelFileDescriptor.createReliablePipe()
        thread { runCatching { FileOutputStream(pipe[1].fileDescriptor).write(data, from.toInt(), until - from.toInt()); if (reason == null) pipe[1].close() else pipe[1].closeWithError(reason.name) } }
        return OfflineWire.answer().apply { putParcelable(OfflineWire.FILE, pipe[0]); putLong(OfflineWire.OFFSET, from); putLong(OfflineWire.TOTAL, data.size.toLong()) }
    }
    private fun run(blocked: () -> OfflineReason? = { null }, answer: (String, Long) -> Bundle): Boolean {
        val host = object : IOfflineCall.Stub() {
            override fun call(operation: Int, request: Bundle): Bundle {
                val id = request.getString(OfflineWire.ID)!!; val from = request.getLong(OfflineWire.OFFSET); asked += id to from
                return answer(id, from)
            }
        }
        val source = object : Source { override suspend fun connect() = host; override fun close() {} }
        return runBlocking { Transfers(shelf, { source }, blocked, { _, _ -> true }) { pauses += it; check(pauses.size < 20) { "Keeps trying" } }.run() }
    }
    private fun whole(id: String) { assertEquals(OfflineState.READY, shelf.item(id)!!.state); val (f, n) = shelf.reader(id)!!; f.use { val out = ByteArray(n.toInt()); it.read(0, out.size, out); assertArrayEquals(film, out) } }

    @Test fun aBrokenTransferGoesOnAtTheLastWholeBlock() {
        var broken = false
        assertTrue(run { id, from -> if (id == a && !broken) { broken = true; send(from, 3 * Sealed.BLOCK + 500, OfflineReason.WATCHING) } else send(from) })
        assertEquals(listOf(a to 0L, b to 0L, a to 3L * Sealed.BLOCK), asked); whole(a); whole(b)
    }
    @Test fun anEarlyEndIsNotTheEndOfTheFilm() {
        var short = false
        assertTrue(run { _, from -> if (!short) { short = true; send(from, 2 * Sealed.BLOCK) } else send(from) })
        whole(a); whole(b)
    }
    @Test fun whatIsRefusedLeavesTheRestAlone() {
        assertTrue(run { id, from -> if (id == a) OfflineWire.answer(OfflineWire.FAILED, OfflineReason.DENIED) else send(from) })
        assertEquals(OfflineReason.DENIED, shelf.item(a)!!.reason); assertEquals(1, asked.count { it.first == a }); whole(b)
    }
    @Test fun aServerThatCannotResumeStartsAtTheFront() {
        var broken = false
        assertTrue(run { id, from -> if (id == a && !broken) { broken = true; send(from, 3 * Sealed.BLOCK, OfflineReason.NETWORK) } else send(0) })
        whole(a)
    }
    @Test fun theRulesStopTheQueueAndSayWhy() {
        assertFalse(run({ OfflineReason.NETWORK }) { _, _ -> error("Nothing may be asked") })
        assertTrue(asked.isEmpty()); assertEquals(OfflineReason.NETWORK, shelf.item(a)!!.reason)
    }
    @Test fun aWebPageIsNotAFilm() {
        val page = ("<html>" + "x".repeat(9_000)).toByteArray()
        assertTrue(run { id, from -> if (id == a) send(0, page.size, data = page) else send(from) })
        assertEquals(OfflineReason.UNSUPPORTED, shelf.item(a)!!.reason); whole(b)
    }
}
