package nl.streamcore.offline

import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.IBinder
import android.provider.DocumentsContract
import android.webkit.MimeTypeMap
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import nl.streamcore.ipc.OfflineItem
import nl.streamcore.ipc.OfflineWire
import java.io.OutputStream

/** Where a title goes as an ordinary file: a film by its name, an episode in the folders of its series and season. */
internal data class SavePath(val folders: List<String>, val file: String)
internal fun savePath(item: OfflineItem): SavePath {
    val c = item.card; val extension = c.extension.ifEmpty { "mp4" }
    if (c.series.isBlank()) return SavePath(emptyList(), clean(c.title + if (c.year > 0 && !c.title.contains("(${c.year})")) " (${c.year})" else "") + "." + extension)
    val number = "S%02dE%02d".format(java.util.Locale.ROOT, c.season, c.episode)
    val title = c.title.takeIf { !it.equals(c.series, true) && !it.contains(number, true) }.orEmpty()
    return SavePath(listOf(clean(c.series), t("Seizoen", "Season") + " %02d".format(java.util.Locale.ROOT, c.season)), clean(listOf(c.series, number, title).filter { it.isNotBlank() }.joinToString(" ")) + "." + extension)
}
/** Names that every file system takes, also the one of a USB stick. */
internal fun clean(name: String) = name.replace(Regex("[\\\\/:*?\"<>|\\p{Cntrl}]"), " ").replace(Regex("\\s+"), " ").trim().trimEnd('.').take(120).trim().ifEmpty { "video" }
private fun mime(name: String) = MimeTypeMap.getSingleton().getMimeTypeFromExtension(name.substringAfterLast('.')) ?: "video/x-unknown"

internal sealed interface SaveState {
    data object Idle : SaveState
    data class Busy(val title: String, val number: Int, val count: Int, val fraction: Float) : SaveState
    data class Done(val saved: Int, val failed: Int) : SaveState
}

/** Copies in a visible service, so another app may come to the front meanwhile. */
class SaveService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(Notices.SAVING, notice(null))
        val target = intent?.data; val ids = intent?.getStringArrayExtra(OfflineWire.IDS).orEmpty()
        if (target == null || ids.isEmpty() || state.value is SaveState.Busy) { if (state.value !is SaveState.Busy) stopSelf(); return START_NOT_STICKY }
        val tree = intent.getBooleanExtra(TREE, false)
        state.value = SaveState.Busy("", 1, ids.size, 0f)
        scope.launch {
            var saved = 0; var failed = 0
            for ((i, id) in ids.withIndex()) {
                val item = Offline.shelf(this@SaveService).item(id)
                if (item == null || !item.ready) { failed++; continue }
                if (save(item, target, tree, i + 1, ids.size)) saved++ else failed++
            }
            state.value = SaveState.Done(saved, failed)
            stopForeground(STOP_FOREGROUND_REMOVE); stopSelf()
        }
        return START_NOT_STICKY
    }
    override fun onDestroy() { scope.coroutineContext[Job]?.cancel(); if (state.value is SaveState.Busy) state.value = SaveState.Idle; super.onDestroy() }
    private fun save(item: OfflineItem, target: Uri, tree: Boolean, number: Int, count: Int): Boolean {
        var file: Uri? = null
        val fine = runCatching {
            val path = savePath(item)
            file = if (!tree) target else {
                var folder = DocumentsContract.buildDocumentUriUsingTree(target, DocumentsContract.getTreeDocumentId(target))
                for (name in path.folders) folder = child(target, folder, name)
                DocumentsContract.createDocument(contentResolver, folder, mime(path.file), path.file)
            }
            val (film, total) = requireNotNull(Offline.shelf(this).reader(item.id))
            film.use { source -> requireNotNull(contentResolver.openOutputStream(file!!, "wt")).use { copy(source, total, it, item, number, count) } }
            true
        }.getOrDefault(false)
        // Half a film is no film.
        if (!fine) file?.let { runCatching { DocumentsContract.deleteDocument(contentResolver, it) } }
        return fine
    }
    private fun copy(source: Sealed, total: Long, out: OutputStream, item: OfflineItem, number: Int, count: Int) {
        val block = ByteArray(Sealed.BLOCK); var at = 0L; var told = 0L
        while (at < total) {
            check(scope.isActive)
            val n = source.read(at, block.size, block); out.write(block, 0, n); at += n
            val now = System.nanoTime() / 1_000_000
            if (now - told > 500) {
                told = now; val busy = SaveState.Busy(name(item), number, count, (at.toDouble() / total).toFloat()); state.value = busy
                getSystemService(NotificationManager::class.java).notify(Notices.SAVING, notice(busy))
            }
        }
        out.flush()
    }
    private fun child(tree: Uri, parent: Uri, name: String): Uri {
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, DocumentsContract.getDocumentId(parent))
        contentResolver.query(children, arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME, DocumentsContract.Document.COLUMN_MIME_TYPE), null, null, null)?.use {
            while (it.moveToNext()) if (it.getString(1) == name && it.getString(2) == DocumentsContract.Document.MIME_TYPE_DIR) return DocumentsContract.buildDocumentUriUsingTree(tree, it.getString(0))
        }
        return requireNotNull(DocumentsContract.createDocument(contentResolver, parent, DocumentsContract.Document.MIME_TYPE_DIR, name))
    }
    private fun notice(busy: SaveState.Busy?): Notification = Notification.Builder(this, Notices.channel(this)).setSmallIcon(R.drawable.ic_notice).setOngoing(true).setOnlyAlertOnce(true)
        .setContentTitle(t("Lokaal bewaren", "Save locally")).setContentText(busy?.title.orEmpty()).setProgress(1000, ((busy?.fraction ?: 0f) * 1000).toInt(), busy == null).build()
    internal companion object {
        const val TREE = "tree"
        val state = MutableStateFlow<SaveState>(SaveState.Idle)
        fun start(context: Context, ids: Array<String>, target: Uri, tree: Boolean) = context.startForegroundService(Intent(context, SaveService::class.java).setData(target)
            .putExtra(OfflineWire.IDS, ids).putExtra(TREE, tree).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION))
    }
}

/** Writes stored titles as ordinary files, on a place that the user picks. The lock of the device comes first. */
class SaveActivity : ComponentActivity() {
    private var ids = emptyArray<String>()
    private val unlock = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { if (it.resultCode == RESULT_OK) choose() else finish() }
    private val file = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { start(it.data?.data, false) }
    private val folder = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { start(it, true) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Only the allowed StreamCore may ask, and only for titles that are here.
        val caller = callingPackage?.let(HostGrant(this)::inspect)
        if (caller == null || caller != HostGrant(this).current()) { finish(); return }
        val shelf = Offline.shelf(this)
        ids = intent.getStringArrayExtra(OfflineWire.IDS).orEmpty().distinct().filter { OfflineWire.validId(it) && shelf.item(it)?.ready == true }.toTypedArray()
        if (ids.isEmpty()) { finish(); return }
        enableEdgeToEdge()
        if (SaveService.state.value is SaveState.Done) SaveService.state.value = SaveState.Idle
        setContent { OfflineTheme { Progress() } }
        if (savedInstanceState != null || SaveService.state.value is SaveState.Busy) return
        @Suppress("DEPRECATION")
        val lock = getSystemService(KeyguardManager::class.java).takeIf { it.isDeviceSecure }?.createConfirmDeviceCredentialIntent(t("Lokaal bewaren", "Save locally"), t("Bevestig dat jij het bent.", "Confirm that it is you."))
        if (lock != null) unlock.launch(lock) else choose()
    }
    private fun choose() {
        val shelf = Offline.shelf(this)
        val opened = runCatching {
            if (ids.size > 1) folder.launch(null)
            else shelf.item(ids[0])?.let { savePath(it).file }?.let { file.launch(Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(mime(it)).putExtra(Intent.EXTRA_TITLE, it)) } ?: finish()
        }
        if (opened.isFailure) finish()
    }
    private fun start(target: Uri?, tree: Boolean) { if (target == null) finish() else SaveService.start(this, ids, target, tree) }

    @Composable private fun Progress() {
        val state by SaveService.state.collectAsState()
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.safeDrawingPadding().padding(24.dp).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)) {
                Text(t("Lokaal bewaren", "Save locally"), style = MaterialTheme.typography.headlineMedium)
                when (val s = state) {
                    SaveState.Idle -> Text(t("Kies waar je wilt bewaren.", "Choose where to save."))
                    is SaveState.Busy -> {
                        Text(s.title + if (s.count > 1) " · ${s.number}/${s.count}" else "")
                        LinearProgressIndicator(progress = { s.fraction }, modifier = Modifier.fillMaxWidth())
                        Text(t("Je mag intussen iets anders doen.", "You can do something else meanwhile."), style = MaterialTheme.typography.bodySmall)
                    }
                    is SaveState.Done -> Text(when {
                        s.failed > 0 -> t("${s.saved} bewaard, ${s.failed} niet gelukt. Controleer de vrije ruimte.", "${s.saved} saved, ${s.failed} failed. Check the free space.")
                        s.saved == 1 -> t("Bewaard. Het bestand is nu van jou en blijft staan als je de titel hier verwijdert.", "Saved. The file is yours now and stays when you remove the title here.")
                        else -> t("${s.saved} bestanden bewaard.", "${s.saved} files saved.")
                    })
                }
                Button(onClick = ::finish, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(if (state is SaveState.Busy) t("Naar de achtergrond", "Continue in the background") else t("Sluiten", "Close")) }
            }
        }
    }
}
