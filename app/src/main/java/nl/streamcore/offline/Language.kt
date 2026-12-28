package nl.streamcore.offline

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import nl.streamcore.ipc.OfflineItem
import nl.streamcore.ipc.OfflineReason
import java.util.Locale

/** The language chosen in StreamCore or in this app; without a choice the language of the device. */
internal object Language {
    const val EXTRA = "nl.streamcore.extra.APP_LANGUAGE"
    /** StreamCore is setting up everything in one go. */
    const val ONBOARDING = "nl.streamcore.extra.ONBOARDING"
    private val codes = setOf("nl", "en")
    private var chosen by mutableStateOf<String?>(null)
    val nl get() = (chosen ?: Locale.getDefault().language) == "nl"
    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences("language", Context.MODE_PRIVATE)
    fun attach(context: Context) { chosen = prefs(context).getString("code", null)?.takeIf { it in codes } }
    fun choose(context: Context, code: String?) {
        if (code !in codes) return
        prefs(context).edit().putString("code", code).apply(); chosen = code
    }
}
internal fun t(nl: String, en: String) = if (Language.nl) nl else en

internal fun size(bytes: Long): String = when {
    bytes < 0 -> t("grootte volgt", "size follows")
    bytes < 1_000_000_000 -> "${bytes / 1_000_000} MB"
    else -> String.format(if (Language.nl) Locale("nl") else Locale.UK, "%.1f GB", bytes / 1e9)
}
internal fun code(item: OfflineItem) = if (item.card.season > 0 || item.card.episode > 0) t("S${item.card.season} A${item.card.episode}", "S${item.card.season} E${item.card.episode}") else ""
internal fun name(item: OfflineItem) = if (item.card.series.isBlank()) item.card.title else listOf(item.card.series, code(item)).filter { it.isNotBlank() }.joinToString(" · ")
internal fun reason(reason: OfflineReason?) = when (reason) {
    OfflineReason.WATCHING -> t("wacht: er wordt gekeken", "waiting: someone is watching")
    OfflineReason.NETWORK -> t("wacht op wifi", "waiting for Wi-Fi")
    OfflineReason.CHARGING -> t("wacht op de lader", "waiting for the charger")
    OfflineReason.SERVER -> t("de server antwoordt niet, wordt opnieuw geprobeerd", "the server does not answer, trying again")
    OfflineReason.LIMIT -> t("te veel verbindingen, wordt opnieuw geprobeerd", "too many connections, trying again")
    OfflineReason.HOST -> t("wacht op StreamCore", "waiting for StreamCore")
    OfflineReason.SPACE -> t("te weinig opslagruimte", "not enough storage")
    OfflineReason.DENIED -> t("geweigerd door de provider", "refused by the provider")
    OfflineReason.GONE -> t("niet meer bij de provider", "no longer at the provider")
    OfflineReason.UNKNOWN -> t("de bron is weg of staat uit", "the source is gone or switched off")
    OfflineReason.UNSUPPORTED -> t("dit soort stream kan niet offline", "this kind of stream cannot be stored")
    OfflineReason.DAMAGED -> t("bestand beschadigd, probeer opnieuw", "file damaged, try again")
    null -> ""
}
