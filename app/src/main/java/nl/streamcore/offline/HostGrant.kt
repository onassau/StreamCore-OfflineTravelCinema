package nl.streamcore.offline

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull
import nl.streamcore.ipc.IOfflineCall
import nl.streamcore.ipc.OfflineWire
import nl.streamcore.ipc.SigningIdentity

/** The one StreamCore that the owner allowed. Its package and its current signers are pinned; both are checked on every call. */
internal class HostGrant(private val context: Context) {
    private val prefs = context.getSharedPreferences("host_grant", Context.MODE_PRIVATE)
    data class Host(val packageName: String, val fingerprint: String, val uid: Int)
    fun inspect(name: String): Host? {
        if (name == context.packageName || name.length > 200) return null
        val uid = SigningIdentity.uid(context, name) ?: return null
        if (!SigningIdentity.ownsUid(context, name, uid)) return null
        return Host(name, SigningIdentity.fingerprint(context, name) ?: return null, uid)
    }
    fun allow(host: Host) = inspect(host.packageName) == host && prefs.edit().putString("package", host.packageName).putString("fingerprint", host.fingerprint).commit()
    fun current(): Host? = prefs.getString("package", null)?.let(::inspect)?.takeIf { it.fingerprint == prefs.getString("fingerprint", null) }
    fun authorized(uid: Int) = uid >= 0 && current()?.uid == uid
    fun forget() = prefs.edit().clear().commit()
}

/** Something that opens a title. In the app that is StreamCore; a test puts another one here. */
internal interface Source : AutoCloseable {
    /** Null when StreamCore is not there. The call itself may take as long as the server of the provider does. */
    suspend fun connect(): IOfflineCall?
    override fun close()
}
internal class HostSource(private val context: Context) : Source {
    private var connection: ServiceConnection? = null
    private var live: IOfflineCall? = null
    override suspend fun connect(): IOfflineCall? {
        live?.takeIf { it.asBinder().isBinderAlive }?.let { return it }
        close()
        val host = HostGrant(context).current() ?: return null
        val intent = Intent(OfflineWire.SOURCE_SERVICE).setPackage(host.packageName)
        val service = context.packageManager.queryIntentServices(intent, 0).mapNotNull { it.serviceInfo }.singleOrNull { it.exported } ?: return null
        val ready = CompletableDeferred<IOfflineCall?>()
        val c = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, binder: IBinder) { ready.complete(IOfflineCall.Stub.asInterface(binder)) }
            override fun onServiceDisconnected(name: ComponentName) {}
            override fun onNullBinding(name: ComponentName) { ready.complete(null) }
            override fun onBindingDied(name: ComponentName) { ready.complete(null) }
        }
        connection = c
        // Important: without it Android lets the process of StreamCore sleep as soon as the screen is off.
        if (!context.bindService(intent.setComponent(ComponentName(service.packageName, service.name)), c, Context.BIND_AUTO_CREATE or Context.BIND_IMPORTANT)) return null
        return withTimeoutOrNull(15_000) { ready.await() }.also { live = it }
    }
    override fun close() { connection?.let { runCatching { context.unbindService(it) } }; connection = null; live = null }
}
