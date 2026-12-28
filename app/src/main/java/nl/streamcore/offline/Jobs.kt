package nl.streamcore.offline

import android.app.Application
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.BatteryManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import nl.streamcore.ipc.OfflineReason
import nl.streamcore.ipc.OfflineState
import java.io.File

class OfflineApp : Application() {
    override fun onCreate() { super.onCreate(); Language.attach(this) }
}

internal class Rules(context: Context) {
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences("rules", Context.MODE_PRIVATE)
    val wifiOnly get() = prefs.getBoolean("wifi", true)
    val chargingOnly get() = prefs.getBoolean("charging", false)
    fun set(wifi: Boolean, charging: Boolean) { prefs.edit().putBoolean("wifi", wifi).putBoolean("charging", charging).commit() }
}

/** One shelf and one queue for the whole app. */
internal object Offline {
    @Volatile private var made: Pair<Shelf, Transfers>? = null
    private fun both(context: Context) = made ?: synchronized(this) {
        made ?: run {
            val app = context.applicationContext
            val shelf = Shelf(File(app.filesDir, "shelf"), DeviceKeys)
            (shelf to Transfers(shelf, { HostSource(app) }, { blocked(app) })).also { made = it }
        }
    }
    fun shelf(context: Context) = both(context).first
    fun transfers(context: Context) = both(context).second
    fun blocked(context: Context): OfflineReason? {
        val rules = Rules(context)
        val net = context.getSystemService(ConnectivityManager::class.java).run { getNetworkCapabilities(activeNetwork) }
        return when {
            net == null || !net.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) -> OfflineReason.NETWORK
            rules.wifiOnly && !net.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) -> OfflineReason.NETWORK
            rules.chargingOnly && !context.getSystemService(BatteryManager::class.java).isCharging -> OfflineReason.CHARGING
            else -> null
        }
    }
}

/**
 * Keeps a transfer going with the screen off. A person started it, so on Android 14 and later it runs as the task that
 * Android made for that, and before that as a visible service. After a restart Android allows neither until an app is
 * opened. So an ordinary task that Android itself remembers always stands beside it, also because some brands never
 * tell an app about the restart. Only one of the two brings something in; the other one waits its turn.
 */
internal object Jobs {
    private const val BY_USER = 1
    private const val ORDINARY = 2
    fun start(context: Context) {
        val app = context.applicationContext; val jobs = app.getSystemService(JobScheduler::class.java)
        if (!Offline.shelf(app).active()) { jobs.cancelAll(); return }
        // Android starts nothing until the rules allow it, so say here already what the titles wait for.
        Offline.blocked(app)?.let { reason ->
            val shelf = Offline.shelf(app)
            for (i in shelf.items()) if (i.state == OfflineState.QUEUED || i.state == OfflineState.LOADING && !Offline.transfers(app).busy || i.state == OfflineState.WAITING && i.reason != reason) shelf.waiting(i.id, reason)
        }
        if (Build.VERSION.SDK_INT >= 34) {
            if (jobs.getPendingJob(BY_USER) == null) schedule(app, jobs, true)
        } else if (!TransferService.running && Offline.blocked(app) == null) runCatching { app.startForegroundService(Intent(app, TransferService::class.java)) }
        if (jobs.getPendingJob(ORDINARY) == null) schedule(app, jobs, false)
    }
    /** Other rules need another task. */
    fun again(context: Context) { context.getSystemService(JobScheduler::class.java).cancelAll(); start(context) }
    private fun schedule(app: Context, jobs: JobScheduler, byUser: Boolean): Boolean {
        val rules = Rules(app)
        val network = NetworkRequest.Builder().addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET).apply { if (rules.wifiOnly) addCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) }.build()
        // No estimate of the size: Android holds back a task that it expects not to finish in time on this connection, and
        // a film is too large for the time of an ordinary task. Every part that arrives counts, so an end halfway is fine.
        return runCatching {
            val job = JobInfo.Builder(if (byUser) BY_USER else ORDINARY, ComponentName(app, TransferJob::class.java)).setRequiredNetwork(network)
                .setRequiresCharging(rules.chargingOnly).setPersisted(!byUser)
            if (byUser && Build.VERSION.SDK_INT >= 34) job.setUserInitiated(true)
            jobs.schedule(job.build()) == JobScheduler.RESULT_SUCCESS
        }.getOrDefault(false)
    }
}

class RestartReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val result = goAsync()
        CoroutineScope(Dispatchers.IO).launch { try { Jobs.start(context) } finally { result.finish() } }
    }
}

class TransferJob : JobService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var work: Job? = null
    override fun onStartJob(p: JobParameters): Boolean {
        val shelf = Offline.shelf(this)
        val byUser = Build.VERSION.SDK_INT >= 34 && p.isUserInitiatedJob
        fun notify() { if (Build.VERSION.SDK_INT >= 34 && byUser) runCatching { setNotification(p, Notices.RUNNING, Notices.running(this, shelf), JOB_END_NOTIFICATION_POLICY_REMOVE) } }
        notify()
        work = scope.launch {
            var shown = 0L
            val done = Offline.transfers(this@TransferJob).run { _, _ ->
                val now = android.os.SystemClock.elapsedRealtime(); if (now - shown > 2_000) { shown = now; notify() }
            }
            Notices.result(this@TransferJob, shelf)
            jobFinished(p, !done)
        }
        return true
    }
    override fun onStopJob(p: JobParameters): Boolean { work?.cancel(); return Offline.shelf(this).active() }
    override fun onDestroy() { scope.cancel(); super.onDestroy() }
    private fun CoroutineScope.cancel() = coroutineContext[Job]?.cancel()
}

/** Android 10 to 13. */
class TransferService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var work: Job? = null
    private var lock: PowerManager.WakeLock? = null
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onStartCommand(intent: Intent?, flags: Int, id: Int): Int {
        val shelf = Offline.shelf(this)
        startForeground(Notices.RUNNING, Notices.running(this, shelf))
        if (work?.isActive == true) return START_STICKY
        running = true
        lock = getSystemService(PowerManager::class.java).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "offline:transfer").apply { acquire(12 * 3_600_000L) }
        work = scope.launch {
            var shown = 0L
            Offline.transfers(this@TransferService).run { _, _ ->
                val now = android.os.SystemClock.elapsedRealtime()
                if (now - shown > 2_000) { shown = now; getSystemService(NotificationManager::class.java).notify(Notices.RUNNING, Notices.running(this@TransferService, shelf)) }
            }
            running = false
            Notices.result(this@TransferService, shelf)
            // Waiting for wifi or the charger is the work of the ordinary task.
            Jobs.start(this@TransferService)
            stopForeground(STOP_FOREGROUND_REMOVE); stopSelf()
        }
        return START_STICKY
    }
    override fun onDestroy() { running = false; scope.coroutineContext[Job]?.cancel(); lock?.takeIf { it.isHeld }?.release(); super.onDestroy() }
    companion object { @Volatile var running = false }
}

internal object Notices {
    const val RUNNING = 1
    const val RESULT = 2
    const val SAVING = 3
    fun channel(context: Context): String {
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel("offline", t("Offline klaarzetten", "Making titles available offline"), NotificationManager.IMPORTANCE_LOW))
        return "offline"
    }
    fun open(context: Context): PendingIntent = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
    fun running(context: Context, shelf: Shelf): Notification {
        val items = shelf.items(); val now = items.firstOrNull { it.state == OfflineState.LOADING }; val left = items.count { it.state in Shelf.ACTIVE }
        return Notification.Builder(context, channel(context)).setSmallIcon(R.drawable.ic_notice).setOngoing(true).setOnlyAlertOnce(true).setContentIntent(open(context))
            .setContentTitle(now?.let(::name) ?: t("Offline klaarzetten", "Making titles available offline"))
            .setContentText(now?.let { size(it.have) + t(" van ", " of ") + size(it.total) }.orEmpty() + if (left > 1) t(" · nog ${left - 1} daarna", " · ${left - 1} more after this") else "")
            .setProgress(1000, now?.let { (it.fraction * 1000).toInt() } ?: 0, now == null || now.total <= 0).build()
    }
    /** One line when a round is over: what is ready since the last time, or what needs attention. */
    fun result(context: Context, shelf: Shelf) {
        val prefs = context.getSharedPreferences("notices", Context.MODE_PRIVATE)
        val known = prefs.getStringSet("told", emptySet()).orEmpty()
        val over = shelf.items().filter { it.state == OfflineState.READY || it.state == OfflineState.FAILED }
        val fresh = over.filter { it.id + it.state !in known }
        prefs.edit().putStringSet("told", over.map { it.id + it.state }.toSet()).apply()
        if (fresh.isEmpty()) return
        val ready = fresh.filter { it.ready }; val failed = fresh - ready.toSet()
        val text = listOfNotNull(
            when (ready.size) { 0 -> null; 1 -> name(ready[0]) + t(" staat klaar", " is ready"); else -> t("${ready.size} titels staan klaar", "${ready.size} titles are ready") },
            when (failed.size) { 0 -> null; 1 -> name(failed[0]) + ": " + reason(failed[0].reason); else -> t("${failed.size} titels lukten niet", "${failed.size} titles failed") }).joinToString(" · ")
        context.getSystemService(NotificationManager::class.java).notify(RESULT, Notification.Builder(context, channel(context)).setSmallIcon(R.drawable.ic_notice).setAutoCancel(true)
            .setContentIntent(open(context)).setContentTitle("Offline Travel Cinema").setContentText(text).build())
    }
}
