package nl.streamcore.offline

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Binder
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.ParcelFileDescriptor
import android.os.storage.StorageManager
import nl.streamcore.ipc.IOfflineCall
import nl.streamcore.ipc.OfflineCard
import nl.streamcore.ipc.OfflineWire

/** The calls of StreamCore. Who calls is checked before anything of the request is read. */
class ShelfService : Service() {
    private val binder = object : IOfflineCall.Stub() {
        override fun call(operation: Int, request: Bundle): Bundle {
            if (!HostGrant(this@ShelfService).authorized(Binder.getCallingUid())) return OfflineWire.answer(OfflineWire.REFUSED)
            if (!OfflineWire.compatible(request)) return OfflineWire.answer(OfflineWire.REFUSED)
            val token = Binder.clearCallingIdentity()
            return try { handle(this@ShelfService, operation, request) }
            catch (_: IllegalArgumentException) { OfflineWire.answer(OfflineWire.INVALID) }
            catch (_: org.json.JSONException) { OfflineWire.answer(OfflineWire.INVALID) }
            catch (_: Exception) { OfflineWire.answer(OfflineWire.FAILED) }
            finally { Binder.restoreCallingIdentity(token) }
        }
    }
    override fun onBind(intent: Intent?): IBinder? = binder.takeIf { intent?.action == OfflineWire.SHELF_SERVICE }

    internal companion object {
        fun handle(context: Context, operation: Int, request: Bundle): Bundle {
            val shelf = Offline.shelf(context)
            fun id() = requireNotNull(request.getString(OfflineWire.ID)).also { require(OfflineWire.validId(it)) }
            val ok = OfflineWire.answer()
            when (operation) {
                OfflineWire.LIST -> {
                    val revision = shelf.revision
                    ok.putLong(OfflineWire.REVISION, revision)
                    // An open StreamCore is the moment on which Android allows the lasting kind of task again.
                    if (shelf.active()) Jobs.start(context)
                    if (request.getLong(OfflineWire.KNOWN, -1) != revision) {
                        val from = request.getInt(OfflineWire.FROM).coerceAtLeast(0); val items = shelf.items()
                        ok.putParcelableArrayList(OfflineWire.ITEMS, ArrayList(items.drop(from).take(OfflineWire.PAGE).map { it.bundle() }))
                        if (from + OfflineWire.PAGE < items.size) ok.putInt(OfflineWire.NEXT, from + OfflineWire.PAGE)
                        ok.putLong(OfflineWire.FREE, shelf.free); ok.putLong(OfflineWire.USED, shelf.used)
                        Rules(context).let { ok.putBoolean(OfflineWire.WIFI_ONLY, it.wifiOnly); ok.putBoolean(OfflineWire.CHARGING_ONLY, it.chargingOnly) }
                    }
                }
                OfflineWire.ADD -> {
                    val poster = request.getByteArray(OfflineWire.POSTER); require(poster == null || poster.size <= OfflineWire.MAX_POSTER)
                    shelf.add(id(), OfflineCard.decode(requireNotNull(request.getString(OfflineWire.CARD))), poster, System.currentTimeMillis())
                    Jobs.start(context); Offline.transfers(context).poke()
                }
                OfflineWire.REMOVE -> { shelf.remove(id()); Jobs.start(context) }
                OfflineWire.PAUSE -> { shelf.pause(id()); Jobs.start(context) }
                OfflineWire.RESUME -> { shelf.resume(id()); Jobs.start(context); Offline.transfers(context).poke() }
                OfflineWire.RULES -> {
                    Rules(context).set(request.getBoolean(OfflineWire.WIFI_ONLY, true), request.getBoolean(OfflineWire.CHARGING_ONLY, false))
                    shelf.touched(); Jobs.again(context)
                }
                OfflineWire.OPEN -> {
                    val id = id(); val (film, total) = shelf.reader(id) ?: return OfflineWire.answer(OfflineWire.INVALID)
                    val thread = HandlerThread("film").apply { start() }
                    ok.putParcelable(OfflineWire.FILE, context.getSystemService(StorageManager::class.java).openProxyFileDescriptor(ParcelFileDescriptor.MODE_READ_ONLY,
                        SealedReader(film, total, { shelf.damaged(id) }) { thread.quitSafely() }, Handler(thread.looper)))
                    ok.putLong(OfflineWire.TOTAL, total)
                }
                OfflineWire.POSTER_OF -> ok.putByteArray(OfflineWire.POSTER, shelf.poster(id()))
                else -> return OfflineWire.answer(OfflineWire.INVALID)
            }
            return ok
        }
    }
}
