package nl.streamcore.offline

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import nl.streamcore.ipc.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** The real screens with an invented shelf: no paired app and no network. The posters are those of the StreamCore demo. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "en-rGB-w411dp-h891dp-night-xhdpi", application = android.app.Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class OwnRenderTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()
    private val out = File(System.getProperty("render.out")!!).also { it.mkdirs() }
    private val posters = System.getProperty("render.posters")?.let(::File)
    private fun shot(name: String) {
        repeat(5) { Thread.sleep(200); ui.waitForIdle() }
        val v = ui.activity.window.decorView; val image = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888); v.draw(Canvas(image))
        File(out, "$name.png").outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
    private fun item(poster: String, title: String, state: OfflineState, share: Double, gb: Double, series: String = "", number: Int = 0, reason: OfflineReason? = null) =
        OfflineItem(poster, OfflineCard(title, series, if (series.isEmpty()) 0 else 1, number), state, reason, (gb * share * 1e9).toLong(), (gb * 1e9).toLong())
    @Test fun screens() {
        val items = listOf(item("asfaltkoning", "Asphalt King", OfflineState.READY, 1.0, 2.4), item("silent-orbit", "Drift", OfflineState.READY, 1.0, 0.8, "Silent Orbit", 1),
            item("silent-orbit", "Echo", OfflineState.LOADING, .62, 0.9, "Silent Orbit", 2).copy(id = "silent-orbit:2"), item("lattice-2", "The Lattice 2", OfflineState.WAITING, .2, 3.1, reason = OfflineReason.WATCHING))
        ui.setContent { OfflineTheme { Surface(color = MaterialTheme.colorScheme.background) {
            ShelfScreen(ShelfView(items, items.sumOf { it.have }, 41_300_000_000, true, true, false), { id -> posters?.listFiles()?.firstOrNull { it.nameWithoutExtension == id.substringBefore(':') || it.nameWithoutExtension == "the-" + id }?.readBytes() }, { _, _ -> }) { _, _ -> }
        } } }
        shot("own-shelf")
    }
}
