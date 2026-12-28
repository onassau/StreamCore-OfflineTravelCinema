package nl.streamcore.offline

import android.net.Uri
import android.os.Handler
import android.os.HandlerThread
import android.os.ParcelFileDescriptor
import android.os.storage.StorageManager
import android.system.Os
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import nl.streamcore.ipc.OfflineCard
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.random.Random

/** With the key store and the file system of a real Android. */
@RunWith(AndroidJUnit4::class)
class ShelfDeviceTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val shelf get() = Offline.shelf(context)
    private val id = "d".repeat(64)
    private val data = Random(5).nextBytes(5 * Sealed.BLOCK + 321)
    @Before fun fill() {
        shelf.remove(id); shelf.add(id, OfflineCard("Night Train", year = 2024), null, 1); shelf.loading(id)
        shelf.writer(id, data.size.toLong(), false)!!.use { f -> var at = 0; while (at < data.size) { val n = minOf(Sealed.BLOCK, data.size - at); f.append(data.copyOfRange(at, at + n), n); at += n } }
        assertTrue(shelf.finished(id))
    }
    @After fun clean() { shelf.remove(id) }

    @Test fun theDeviceKeyOpensItAndNothingPlainIsOnDisk() {
        val (film, total) = Shelf(File(context.filesDir, "shelf"), DeviceKeys).reader(id)!!
        film.use { val out = ByteArray(total.toInt()); it.read(0, out.size, out); assertArrayEquals(data, out) }
        val disk = File(context.filesDir, "shelf/$id/film").readBytes()
        assertFalse(String(disk, Charsets.ISO_8859_1).contains(String(data, 0, 64, Charsets.ISO_8859_1)))
    }
    @Test fun aPlayerCanSeekInIt() {
        val thread = HandlerThread("reader").apply { start() }
        val (film, total) = shelf.reader(id)!!
        context.getSystemService(StorageManager::class.java).openProxyFileDescriptor(ParcelFileDescriptor.MODE_READ_ONLY, SealedReader(film, total, {}, {}), Handler(thread.looper)).use { file ->
            val part = ByteArray(1000); val at = 3L * Sealed.BLOCK - 400; var done = 0
            while (done < part.size) done += Os.pread(file.fileDescriptor, part, done, part.size - done, at + done).also { assertTrue(it > 0) }
            assertArrayEquals(data.copyOfRange(at.toInt(), at.toInt() + part.size), part)
        }
        thread.quitSafely()
    }
    @Test fun saveLocallyWritesTheSameFilm() {
        val target = File(context.cacheDir, "saved.mp4").apply { delete() }
        SaveService.state.value = SaveState.Idle
        SaveService.start(context, arrayOf(id), Uri.fromFile(target), false)
        val end = System.currentTimeMillis() + 60_000
        while (SaveService.state.value !is SaveState.Done && System.currentTimeMillis() < end) Thread.sleep(100)
        assertEquals(SaveState.Done(1, 0), SaveService.state.value); assertArrayEquals(data, target.readBytes()); target.delete()
    }
    @Test fun nobodyIsAllowedBeforeTheOwnerSaysSo() {
        val grant = HostGrant(context)
        assertNull(grant.inspect(context.packageName)); assertNull(grant.inspect("no.such.app")); assertFalse(grant.authorized(-1))
        assertFalse(grant.authorized(android.os.Process.myUid()))
    }
}
