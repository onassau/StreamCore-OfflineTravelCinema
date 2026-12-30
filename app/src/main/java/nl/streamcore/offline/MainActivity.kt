package nl.streamcore.offline

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import nl.streamcore.ipc.OfflineItem
import nl.streamcore.ipc.OfflineState

// The palette that every app of the family uses.
private val dark = darkColorScheme(
    primary = Color(0xFFA6D8B5), onPrimary = Color(0xFF173B25), secondaryContainer = Color(0xFF304E39), primaryContainer = Color(0xFF254838), onPrimaryContainer = Color(0xFFC6F2D5),
    background = Color(0xFF101714), surface = Color(0xFF101714), surfaceVariant = Color(0xFF26362C), surfaceContainer = Color(0xFF1D2621),
    onSurface = Color(0xFFE7EEE9), onBackground = Color(0xFFE7EEE9), onSurfaceVariant = Color(0xFFB8C6BE))
private val light = lightColorScheme(
    primary = Color(0xFF306743), onPrimary = Color.White, secondaryContainer = Color(0xFFD4EADB), primaryContainer = Color(0xFFD8EDE0), onPrimaryContainer = Color(0xFF153922),
    background = Color(0xFFF6FAF6), surface = Color(0xFFF6FAF6), surfaceVariant = Color(0xFFE9EFEA), surfaceContainer = Color(0xFFFFFFFF),
    onSurface = Color(0xFF17271D), onBackground = Color(0xFF17271D), onSurfaceVariant = Color(0xFF43564A))
@Composable internal fun OfflineTheme(night: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) = MaterialTheme(colorScheme = if (night) dark else light, content = content)

@Composable internal fun Brand() {
    val context = LocalContext.current
    val version = remember { context.packageManager.getPackageInfo(context.packageName, 0).let { it.versionName + " · build " + it.longVersionCode } }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Image(painterResource(R.drawable.offline_logo), null, Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)))
        Column {
            Text("StreamCore", style = MaterialTheme.typography.titleMedium)
            Text("Offline Travel Cinema", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(t("Versie ", "Version ") + version, Modifier.testTag("app-version"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
@Composable internal fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

/** All that the screen shows; [actions] is what a tap does with a title. */
internal data class ShelfView(val items: List<OfflineItem>, val used: Long, val free: Long, val linked: Boolean, val wifiOnly: Boolean, val chargingOnly: Boolean)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val shelf = Offline.shelf(this)
        setContent {
            OfflineTheme {
                var view by remember { mutableStateOf<ShelfView?>(null) }
                LaunchedEffect(Unit) {
                    var known = 0L
                    withContext(Dispatchers.IO) { Jobs.start(this@MainActivity) }
                    while (true) {
                        if (known != shelf.revision || view == null) { known = shelf.revision; view = withContext(Dispatchers.IO) { look(this@MainActivity) } }
                        delay(800)
                    }
                }
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    ShelfScreen(view, { shelf.poster(it) }, { rule, on ->
                        Rules(this).let { if (rule == "wifi") it.set(on, it.chargingOnly) else it.set(it.wifiOnly, on) }
                        shelf.touched(); Jobs.again(this)
                    }) { item, action ->
                        when (action) { "remove" -> shelf.remove(item.id); "pause" -> shelf.pause(item.id); else -> { shelf.resume(item.id); Offline.transfers(this).poke() } }
                        Jobs.start(this)
                    }
                }
            }
        }
    }
    private fun look(context: Context) = Offline.shelf(context).let { ShelfView(it.items(), it.used, it.free, HostGrant(context).current() != null, Rules(context).wifiOnly, Rules(context).chargingOnly) }
}

@Composable internal fun ShelfScreen(view: ShelfView?, poster: (String) -> ByteArray?, rule: (String, Boolean) -> Unit, act: (OfflineItem, String) -> Unit) {
    val context = LocalContext.current
    LazyColumn(Modifier.fillMaxSize().safeDrawingPadding().testTag("shelf"), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item(key = "brand") { Brand() }
        if (view == null) { item(key = "loading") { Panel { Text(t("Laden…", "Loading…")); LinearProgressIndicator(Modifier.fillMaxWidth()) } }; return@LazyColumn }
        item(key = "space") {
            val ready = view.items.count { it.ready }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(when (ready) { 0 -> t("Nog niets klaar", "Nothing ready yet"); 1 -> t("1 titel staat klaar", "1 title is ready"); else -> t("$ready titels staan klaar", "$ready titles are ready") }, style = MaterialTheme.typography.headlineSmall)
                    LinearProgressIndicator(progress = { (view.used.toDouble() / (view.used + view.free).coerceAtLeast(1)).toFloat() }, modifier = Modifier.fillMaxWidth())
                    Text(size(view.used) + t(" in gebruik · ", " in use · ") + size(view.free) + t(" vrij", " free"), style = MaterialTheme.typography.bodyMedium)
                    if (view.linked) Button(onClick = { openCore(context) }) { Text(t("Open StreamCore", "Open StreamCore")) }
                }
            }
        }
        if (!view.linked) item(key = "link") {
            Panel {
                Text(t("Koppel met StreamCore", "Link with StreamCore"), style = MaterialTheme.typography.titleMedium)
                Text(t("Open StreamCore. Daar verschijnt deze add-on vanzelf, en je bevestigt één keer.", "Open StreamCore. This add-on appears there by itself, and you confirm once."), style = MaterialTheme.typography.bodyMedium)
                Button(onClick = { openCore(context) }) { Text(t("Open StreamCore", "Open StreamCore")) }
            }
        } else if (view.items.isEmpty()) item(key = "empty") {
            Panel { Text(t("Tik in StreamCore bij een film of aflevering op Offline klaarzetten. Je ziet hier hoe ver het is.", "In StreamCore, tap Make available offline at a film or episode. Its progress shows here."), style = MaterialTheme.typography.bodyMedium) }
        }
        items(view.items, key = { it.id }) { Title(it, poster) { action -> act(it, action) } }
        item(key = "rules") {
            Panel {
                Text(t("Wanneer ophalen", "When to fetch"), style = MaterialTheme.typography.titleMedium)
                Rule(t("Alleen via wifi", "On Wi-Fi only"), view.wifiOnly) { rule("wifi", it) }
                Rule(t("Alleen aan de lader", "Only while charging"), view.chargingOnly) { rule("charging", it) }
                Text(t("Kijkt er iemand, dan wacht het ophalen vanzelf.", "While someone is watching, fetching waits by itself."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item(key = "support") { Support() }
    }
}
@Composable private fun Rule(title: String, on: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(on, role = Role.Switch, onValueChange = change), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f)); Switch(on, null)
    }
}
@Composable private fun Title(item: OfflineItem, poster: (String) -> ByteArray?, act: (String) -> Unit) {
    var menu by remember { mutableStateOf(false) }; var sure by remember { mutableStateOf(false) }
    var image by remember(item.id) { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
    LaunchedEffect(item.id) { image = withContext(Dispatchers.IO) { runCatching { poster(item.id)?.let { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() } }.getOrNull() } }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(width = 52.dp, height = 78.dp).clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.surfaceVariant)) { image?.let { Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) } }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(name(item), style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (item.card.series.isNotBlank() && item.card.title != item.card.series) Text(item.card.title, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val state = when (item.state) {
                OfflineState.READY -> t("Klaar", "Ready") + " · " + size(item.total)
                OfflineState.LOADING -> size(item.have) + t(" van ", " of ") + size(item.total)
                OfflineState.QUEUED -> t("In de wachtrij", "In the queue")
                OfflineState.PAUSED -> t("Gepauzeerd", "Paused")
                OfflineState.WAITING, OfflineState.FAILED -> reason(item.reason).replaceFirstChar { it.uppercase() }
            }
            Text(state, style = MaterialTheme.typography.labelMedium, color = if (item.state == OfflineState.FAILED) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
            if (!item.ready && item.total > 0) LinearProgressIndicator(progress = { item.fraction }, modifier = Modifier.fillMaxWidth())
        }
        Box {
            IconButton(onClick = { menu = true }) { Icon(Icons.Default.MoreVert, t("Opties voor ", "Options for ") + name(item)) }
            DropdownMenu(menu, { menu = false }) {
                if (item.state in Shelf.ACTIVE) DropdownMenuItem(text = { Text(t("Pauzeren", "Pause")) }, onClick = { menu = false; act("pause") })
                if (item.state in setOf(OfflineState.PAUSED, OfflineState.FAILED, OfflineState.WAITING)) DropdownMenuItem(text = { Text(if (item.state == OfflineState.PAUSED) t("Doorgaan", "Continue") else t("Nu proberen", "Try now")) }, onClick = { menu = false; act("resume") })
                DropdownMenuItem(text = { Text(t("Verwijderen", "Remove")) }, onClick = { menu = false; sure = true })
            }
        }
    }
    if (sure) AlertDialog(onDismissRequest = { sure = false }, title = { Text(t("Van dit toestel verwijderen?", "Remove from this device?")) }, text = { Text(name(item)) },
        confirmButton = { TextButton(onClick = { sure = false; act("remove") }) { Text(t("Verwijderen", "Remove")) } }, dismissButton = { TextButton(onClick = { sure = false }) { Text(t("Annuleren", "Cancel")) } })
}
private fun openCore(context: Context) {
    val name = HostGrant(context).current()?.packageName ?: "nl.streamcore"
    val intent = context.packageManager.getLaunchIntentForPackage(name)
    if (intent != null) context.startActivity(intent) else browse(context, "https://github.com/onassau/StreamCore/releases")
}
private fun browse(context: Context, address: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(address))) }.onFailure { Toast.makeText(context, t("Geen browser beschikbaar.", "No browser available."), Toast.LENGTH_LONG).show() }
}
/** The project's own page; ways to donate stand there, so the app names no payment service. Same address in every app. */
private const val SUPPORT_PAGE = "https://github.com/onassau/StreamCore/blob/develop/SUPPORT.md"
/** A personal note at the end. It never appears elsewhere, counts nothing and unlocks nothing. */
@Composable private fun Support() {
    val context = LocalContext.current
    Panel {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Image(painterResource(R.drawable.coffee_cup), null, Modifier.size(40.dp).clearAndSetSemantics { })
            Text(t("Met veel plezier gemaakt", "Made with joy"), style = MaterialTheme.typography.titleMedium)
        }
        Text(t("Ik heb Offline Travel Cinema met veel plezier ontwikkeld en hoop dat jij er net zoveel plezier van hebt. Geen reclame, geen abonnement, geen gedoe. Heeft het je reis een beetje korter gemaakt? Dan mag je me trakteren op een koffie.",
            "I had a lot of fun building Offline Travel Cinema and hope you have just as much fun using it. No ads, no subscription, no nonsense. Did it make your journey a little shorter? Then you are welcome to buy me a coffee."), style = MaterialTheme.typography.bodyMedium)
        Text("— oNassau", style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic)
        Button(onClick = { browse(context, SUPPORT_PAGE) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("support-open")) { Icon(Icons.Default.Favorite, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text(t("Trakteer op een koffie", "Buy me a coffee")) }
        Text(t("Opent de steunpagina in je browser. Helemaal vrijwillig: de app blijft compleet, ook zonder.", "Opens the support page in your browser. Entirely voluntary: the app stays complete without it."), style = MaterialTheme.typography.bodySmall)
    }
}
