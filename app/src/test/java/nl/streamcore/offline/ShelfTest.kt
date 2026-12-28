package nl.streamcore.offline

import nl.streamcore.ipc.OfflineCard
import nl.streamcore.ipc.OfflineReason
import nl.streamcore.ipc.OfflineState
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.File
import java.io.RandomAccessFile
import java.nio.file.Files
import java.security.GeneralSecurityException
import javax.crypto.spec.SecretKeySpec
import kotlin.random.Random

class ShelfTest {
    private lateinit var root: File
    private val keys = WrappedKeys { SecretKeySpec(ByteArray(32) { 7 }, "AES") }
    private val a = "a".repeat(64); private val b = "b".repeat(64)
    private val card = OfflineCard("Night Train")
    @Before fun folder() { root = Files.createTempDirectory("shelf").toFile() }
    @After fun clean() { root.deleteRecursively() }
    private fun shelf() = Shelf(root, keys)
    private fun fill(s: Shelf, id: String, data: ByteArray, upTo: Int = data.size, restart: Boolean = false) = s.writer(id, data.size.toLong(), restart)!!.use { f ->
        while (f.length < upTo) { val n = minOf(Sealed.BLOCK, data.size - f.length.toInt()); f.append(data.copyOfRange(f.length.toInt(), f.length.toInt() + n), n) }
    }
    private fun film(size: Int, seed: Int = 1) = Random(seed).nextBytes(size)

    @Test fun aFilmComesBackTheWayItWentIn() {
        val data = film(3 * Sealed.BLOCK + 1234); val s = shelf(); s.add(a, card, null, 1); s.loading(a); fill(s, a, data)
        assertTrue(s.finished(a))
        val (film, total) = shelf().reader(a)!!
        film.use { val out = ByteArray(total.toInt()); assertEquals(data.size, it.read(0, out.size, out)); assertArrayEquals(data, out)
            val part = ByteArray(500); it.read(Sealed.BLOCK - 100L, 500, part); assertArrayEquals(data.copyOfRange(Sealed.BLOCK - 100, Sealed.BLOCK + 400), part) }
    }
    @Test fun nothingOnDiskIsReadable() {
        val data = ByteArray(2 * Sealed.BLOCK) { 'x'.code.toByte() }; val s = shelf(); s.add(a, card, null, 1); s.loading(a); fill(s, a, data)
        val disk = File(root, "$a/film").readBytes()
        assertFalse(String(disk, Charsets.ISO_8859_1).contains("xxxxxxxx"))
    }
    @Test fun aHalfFilmIsNeverReady() {
        val data = film(4 * Sealed.BLOCK); val s = shelf(); s.add(a, card, null, 1); s.loading(a); fill(s, a, data, 2 * Sealed.BLOCK)
        assertNull(s.reader(a)); assertFalse(s.finished(a)); assertEquals(OfflineState.FAILED, s.item(a)!!.state)
    }
    @Test fun goesOnWhereItWasAfterTheProcessStopped() {
        val data = film(4 * Sealed.BLOCK + 10); val s = shelf(); s.add(a, card, null, 1); s.loading(a); fill(s, a, data, 2 * Sealed.BLOCK)
        // Power fails in the middle of a block.
        RandomAccessFile(File(root, "$a/film"), "rw").use { it.seek(it.length()); it.write(ByteArray(777)) }
        val again = shelf()
        assertEquals(OfflineState.QUEUED, again.item(a)!!.state); assertEquals(2L * Sealed.BLOCK, again.have(a))
        again.loading(a); fill(again, a, data); assertTrue(again.finished(a))
        again.reader(a)!!.first.use { val out = ByteArray(data.size); it.read(0, out.size, out); assertArrayEquals(data, out) }
    }
    @Test fun anotherSizeStartsAgain() {
        val s = shelf(); s.add(a, card, null, 1); s.loading(a); fill(s, a, film(4 * Sealed.BLOCK), 2 * Sealed.BLOCK)
        val other = film(3 * Sealed.BLOCK, 2); s.writer(a, other.size.toLong(), false)!!.use { assertEquals(0L, it.length) }
        fill(s, a, other); assertTrue(s.finished(a))
    }
    @Test fun aChangedBlockIsRefusedAndFetchedAgain() {
        val data = film(3 * Sealed.BLOCK); val s = shelf(); s.add(a, card, null, 1); s.loading(a); fill(s, a, data); s.finished(a)
        RandomAccessFile(File(root, "$a/film"), "rw").use { it.seek(Sealed.STORED + 100L); val v = it.read(); it.seek(Sealed.STORED + 100L); it.write(v xor 1) }
        s.reader(a)!!.first.use { f -> assertThrows(GeneralSecurityException::class.java) { f.read(Sealed.BLOCK + 5L, 10, ByteArray(10)) } }
        s.damaged(a); assertEquals(OfflineReason.DAMAGED, s.item(a)!!.reason)
        s.resume(a); assertEquals(0L, s.have(a)); assertEquals(OfflineState.QUEUED, s.item(a)!!.state)
    }
    @Test fun blocksCannotSwapPlaces() {
        val data = film(3 * Sealed.BLOCK); val s = shelf(); s.add(a, card, null, 1); s.loading(a); fill(s, a, data); s.finished(a)
        val file = File(root, "$a/film"); val disk = file.readBytes()
        file.writeBytes(disk.copyOfRange(Sealed.STORED, 2 * Sealed.STORED) + disk.copyOfRange(0, Sealed.STORED) + disk.copyOfRange(2 * Sealed.STORED, disk.size))
        s.reader(a)!!.first.use { f -> assertThrows(GeneralSecurityException::class.java) { f.read(0, 10, ByteArray(10)) } }
    }
    @Test fun aReadyTitleThatLostItsFilmSaysSo() {
        val s = shelf(); s.add(a, card, null, 1); s.loading(a); fill(s, a, film(Sealed.BLOCK * 2)); s.finished(a)
        File(root, "$a/film").delete()
        assertEquals(OfflineReason.DAMAGED, shelf().item(a)!!.reason)
    }
    @Test fun inOrderAndGoneMeansGone() {
        val s = shelf(); s.add(a, card, byteArrayOf(1), 5); s.add(b, card, null, 9)
        assertEquals(a, s.next()!!.id); s.pause(a); assertEquals(b, s.next()!!.id); assertEquals(b, shelf().next()!!.id)
        s.add(a, card, null, 20); assertEquals(a, s.next()!!.id); assertArrayEquals(byteArrayOf(1), s.poster(a))
        s.remove(a); assertFalse(File(root, a).exists()); assertEquals(listOf(b), shelf().items().map { it.id })
    }
    @Test fun aWrongIdNeverBecomesAPath() { assertThrows(IllegalArgumentException::class.java) { shelf().add("../x", card, null, 1) } }
    @Test fun namesOfFiles() {
        Language.toString()
        assertEquals("What Now", clean("What: Now?")); assertEquals("video", clean("???"))
        assertTrue(Transfers.looksLikeText("\uFEFF#EXTM3U".toByteArray(), 10)); assertTrue(Transfers.looksLikeText("<html>".toByteArray(), 6)); assertFalse(Transfers.looksLikeText(byteArrayOf(0, 0, 0, 24, 102, 116, 121, 112), 8))
    }
}
