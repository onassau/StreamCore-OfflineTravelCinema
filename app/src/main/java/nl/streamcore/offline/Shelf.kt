package nl.streamcore.offline

import nl.streamcore.ipc.OfflineCard
import nl.streamcore.ipc.OfflineItem
import nl.streamcore.ipc.OfflineReason
import nl.streamcore.ipc.OfflineState
import nl.streamcore.ipc.OfflineWire
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

/**
 * What is on this device, one folder per title: the state, the picture and the sealed film. The folder is the truth, so
 * the process may stop at any moment. Nothing is ever removed unless somebody asks for it.
 */
internal class Shelf(private val root: File, private val keys: Keys, private val space: () -> Long = { root.usableSpace }) {
    private class Entry(val item: OfflineItem, val key: String?)
    private val entries = LinkedHashMap<String, Entry>()
    @Volatile var revision = 1L; private set
    /** Called after each change, outside the lock. */
    @Volatile var changed: () -> Unit = {}

    init {
        root.mkdirs()
        root.listFiles().orEmpty().filter { it.isDirectory }.mapNotNull { folder -> runCatching { load(folder) }.getOrNull() }
            .sortedWith(compareBy({ it.item.added }, { it.item.card.season }, { it.item.card.episode })).forEach { entries[it.item.id] = it }
    }
    private fun folder(id: String) = File(root, id.also { require(OfflineWire.validId(it)) })
    private fun film(id: String) = File(folder(id), "film")
    private fun load(folder: File): Entry {
        val o = JSONObject(File(folder, "item.json").readText())
        val total = o.getLong("total"); val saved = OfflineState.of(o.getString("state"))
        // A transfer that was running when the process stopped simply continues.
        val state = if (saved == OfflineState.LOADING || saved == OfflineState.WAITING) OfflineState.QUEUED else saved
        val have = Sealed.plainLength(File(folder, "film").length(), total)
        val complete = state != OfflineState.READY || total > 0 && have == total
        return Entry(OfflineItem(folder.name.also { require(OfflineWire.validId(it)) }, OfflineCard.decode(o.getString("card")), if (complete) state else OfflineState.FAILED,
            if (complete) OfflineReason.of(o.optString("reason")) else OfflineReason.DAMAGED, have, total, o.getLong("added")), o.optString("key").ifEmpty { null })
    }
    private fun save(e: Entry) {
        val i = e.item; val folder = folder(i.id); folder.mkdirs()
        val part = File(folder, "item.part")
        FileOutputStream(part).use {
            it.write(JSONObject().put("card", i.card.encode()).put("state", i.state.name).put("reason", i.reason?.name.orEmpty()).put("total", i.total)
                .put("added", i.added).put("key", e.key.orEmpty()).toString().toByteArray())
            it.fd.sync()
        }
        check(part.renameTo(File(folder, "item.json")))
        entries[i.id] = e
    }
    private fun <T> change(block: () -> T): T = synchronized(this) { block().also { revision++ } }.also { changed() }

    @Synchronized fun items(): List<OfflineItem> = entries.values.map { it.item }
    @Synchronized fun item(id: String): OfflineItem? = entries[id]?.item
    @Synchronized fun poster(id: String): ByteArray? = if (id in entries) File(folder(id), "poster.jpg").takeIf { it.exists() }?.readBytes() else null
    @Synchronized fun next(skip: Set<String> = emptySet()): OfflineItem? = entries.values.firstOrNull { it.item.id !in skip && it.item.state in ACTIVE }?.item
    @Synchronized fun active() = entries.values.any { it.item.state in ACTIVE }
    val free get() = space()
    val used get() = synchronized(this) { entries.keys.sumOf { film(it).length() } }

    /** The same title again only starts it anew when it had stopped. */
    fun add(id: String, card: OfflineCard, poster: ByteArray?, now: Long) = change {
        val old = entries[id]
        if (old == null) {
            folder(id).deleteRecursively()
            save(Entry(OfflineItem(id, card, OfflineState.QUEUED, added = now), null))
        } else if (old.item.state in setOf(OfflineState.FAILED, OfflineState.PAUSED)) save(Entry(again(old.item).copy(card = card), old.key))
        poster?.let { File(folder(id), "poster.jpg").writeBytes(it) }
    }
    /** Something beside the titles changed, such as the rules. */
    fun touched() = change { }
    fun remove(id: String) = change { entries.remove(id); folder(id).deleteRecursively() }
    fun pause(id: String) = set(id, OfflineState.PAUSED) { it.state in ACTIVE }
    fun resume(id: String) = change { entries[id]?.takeIf { it.item.state in setOf(OfflineState.PAUSED, OfflineState.FAILED, OfflineState.WAITING) }?.let { save(Entry(again(it.item), it.key)) } }
    /** A film that turned out to be damaged is fetched again from the start; anything else goes on where it was. */
    private fun again(item: OfflineItem): OfflineItem {
        val fresh = item.reason == OfflineReason.DAMAGED && film(item.id).let { !it.exists() || it.delete() }
        return item.copy(state = OfflineState.QUEUED, reason = null, have = if (fresh) 0 else item.have)
    }
    fun waiting(id: String, reason: OfflineReason) = set(id, OfflineState.WAITING, reason) { it.state in ACTIVE }
    fun loading(id: String) = set(id, OfflineState.LOADING) { it.state in ACTIVE }
    fun failed(id: String, reason: OfflineReason) = set(id, OfflineState.FAILED, reason) { it.state in ACTIVE }
    /** Playback found a block that does not open: say so, instead of offering the title as ready. */
    fun damaged(id: String) = set(id, OfflineState.FAILED, OfflineReason.DAMAGED) { it.state == OfflineState.READY }
    fun finished(id: String): Boolean {
        val whole = synchronized(this) { entries[id]?.item?.let { it.total > 0 && Sealed.plainLength(film(id).length(), it.total) == it.total } } == true
        set(id, if (whole) OfflineState.READY else OfflineState.FAILED, if (whole) null else OfflineReason.DAMAGED) { it.state in ACTIVE }
        return whole
    }
    private fun set(id: String, state: OfflineState, reason: OfflineReason? = null, allowed: (OfflineItem) -> Boolean) {
        val now = item(id) ?: return
        if (!allowed(now) || now.state == state && now.reason == reason) return
        change { entries[id]?.takeIf { allowed(it.item) }?.let { save(Entry(it.item.copy(state = state, reason = reason), it.key)) } }
    }
    /** Progress is read from the film itself, so it needs no write of its own. */
    fun progress(id: String, have: Long) = change { entries[id]?.let { entries[id] = Entry(it.item.copy(have = have), it.key) } }

    /** Opens the film for writing. Another size than before means another file at the provider: then it starts again. */
    fun writer(id: String, total: Long, restart: Boolean): Sealed? = synchronized(this) {
        val old = entries[id] ?: return null
        val again = restart || old.item.total != total || old.key == null
        if (again) film(id).delete()
        val entry = if (again) Entry(old.item.copy(total = total, have = 0), keys.create()).also { save(it); revision++ } else old
        Sealed(film(id), keys.open(entry.key!!), total, write = true)
    }
    /** Where a transfer has to continue. */
    fun have(id: String): Long = synchronized(this) { entries[id]?.item?.let { Sealed.plainLength(film(id).length(), it.total) } ?: 0L }
    fun reader(id: String): Pair<Sealed, Long>? = synchronized(this) {
        val e = entries[id]?.takeIf { it.item.ready || it.item.state == OfflineState.LOADING && it.item.have == it.item.total } ?: return null
        Sealed(film(id), keys.open(e.key ?: return null), e.item.total) to e.item.total
    }
    companion object { val ACTIVE = setOf(OfflineState.QUEUED, OfflineState.LOADING, OfflineState.WAITING) }
}
