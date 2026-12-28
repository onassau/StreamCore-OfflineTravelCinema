package nl.streamcore.offline

import android.app.Activity
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** The owner allows one StreamCore, once. Android itself says which app is asking; an extra of the Intent never does. */
class SetupActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val grant = HostGrant(this); val caller = callingPackage?.let(grant::inspect)
        if (caller == null) { setResult(Activity.RESULT_CANCELED); finish(); return }
        enableEdgeToEdge()
        Language.choose(this, intent.getStringExtra(Language.EXTRA))
        setContent {
            OfflineTheme {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column(Modifier.safeDrawingPadding().padding(20.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        fun done() { setResult(if (grant.allow(caller)) Activity.RESULT_OK else Activity.RESULT_CANCELED); finish() }
                        // The progress of a transfer is a notification; without permission it works just the same.
                        val notices = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { done() }
                        Brand()
                        Text(t("Kijk ook zonder internet", "Watch without internet too"), style = MaterialTheme.typography.headlineMedium)
                        Text(t("Zet films en afleveringen op dit toestel, thuis via wifi. Onderweg speelt StreamCore ze af alsof je gewoon verbonden bent.",
                            "Put films and episodes on this device, at home over Wi-Fi. On the road StreamCore plays them as if you were connected."))
                        Panel {
                            Text(t("Verzegeld opgeslagen", "Stored sealed"), style = MaterialTheme.typography.titleSmall)
                            Text(t("Alleen StreamCore op dit toestel kan ze openen. Ze blijven staan tot jij ze verwijdert.", "Only StreamCore on this device can open them. They stay until you remove them."), style = MaterialTheme.typography.bodyMedium)
                            Text(t("Zonder internettoegang", "No internet access"), style = MaterialTheme.typography.titleSmall)
                            Text(t("Deze app kan zelf niets ophalen en krijgt nooit een serveradres of wachtwoord te zien.", "This app cannot fetch anything itself and never sees a server address or password."), style = MaterialTheme.typography.bodyMedium)
                        }
                        Text(t("Zet alleen klaar wat je mag bewaren.", "Only store what you are allowed to keep."), style = MaterialTheme.typography.bodyMedium)
                        Button(modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), onClick = {
                            if (Build.VERSION.SDK_INT >= 33) notices.launch(android.Manifest.permission.POST_NOTIFICATIONS) else done()
                        }) { Text(t("Toestaan en terug", "Allow and return")) }
                        TextButton(onClick = { setResult(Activity.RESULT_CANCELED); finish() }) { Text(t("Annuleren", "Cancel")) }
                        SelectionContainer { Text(caller.packageName + "\n" + caller.fingerprint.chunked(8).joinToString(" "), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                }
            }
        }
    }
}
