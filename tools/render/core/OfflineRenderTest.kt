package nl.streamcore

import android.content.*
import android.content.pm.*
import android.os.*
import androidx.compose.ui.test.*
import nl.streamcore.ipc.*
import org.junit.Assert.*
import org.junit.Test
import org.robolectric.Shadows.shadowOf
import java.io.File

/** StreamCore with a shelf in memory in the place of the add-on: its buttons, its library and its settings. */
class OfflineRenderTest:RenderBase(){
    private val add="nl.streamcore.offline"
    private val items=java.util.concurrent.ConcurrentHashMap<String,OfflineItem>()
    private val posters=java.util.concurrent.ConcurrentHashMap<String,ByteArray>()
    @Volatile private var revision=1L
    private val shelf=object:IOfflineCall.Stub(){
        override fun call(operation:Int,request:Bundle):Bundle{
            val id=request.getString(OfflineWire.ID).orEmpty()
            when(operation){
                OfflineWire.LIST->return OfflineWire.answer().apply{
                    putLong(OfflineWire.REVISION,revision);putLong(OfflineWire.FREE,41_300_000_000);putLong(OfflineWire.USED,items.values.sumOf{it.have});putBoolean(OfflineWire.WIFI_ONLY,true)
                    if(request.getLong(OfflineWire.KNOWN)!=revision)putParcelableArrayList(OfflineWire.ITEMS,ArrayList(items.values.sortedBy{it.added}.map{it.bundle()}))
                }
                OfflineWire.ADD->items[id]=OfflineItem(id,OfflineCard.decode(request.getString(OfflineWire.CARD)!!),OfflineState.QUEUED,added=revision)
                OfflineWire.REMOVE->items.remove(id)
                OfflineWire.POSTER_OF->return OfflineWire.answer().apply{putByteArray(OfflineWire.POSTER,posters[id])}
            }
            revision++;return OfflineWire.answer()
        }
    }
    private fun link(){
        val component=ComponentName(add,"$add.ShelfService");val pm=shadowOf(app.packageManager)
        @Suppress("DEPRECATION")
        pm.installPackage(PackageInfo().apply{packageName=add;versionName="demo";applicationInfo=ApplicationInfo().apply{packageName=add;uid=10778;nonLocalizedLabel="Offline Travel Cinema"}
            signingInfo=org.robolectric.shadow.api.Shadow.newInstanceOf(SigningInfo::class.java).also{shadowOf(it).setSignatures(arrayOf(Signature("abcd")))}})
        pm.setPackagesForUid(10778,add)
        pm.addOrUpdateService(ServiceInfo().apply{packageName=add;name=component.className;exported=true;nonLocalizedLabel="Offline Travel Cinema";applicationInfo=ApplicationInfo().apply{packageName=add;uid=10778}})
        pm.addIntentFilterForService(component,IntentFilter(OfflineWire.SHELF_SERVICE))
        shadowOf(app as android.app.Application).setComponentNameAndServiceForBindServiceForIntent(Intent(OfflineWire.SHELF_SERVICE).setComponent(component),component,shelf)
        assertTrue(OfflineSelection(app).choose(discoverOfflineAddons(app).single()))
    }
    private fun find(kind:String,title:String)=work{val e=CatalogEngine(app);e.dao.activeIds(DemoProvider.SOURCE,kind).map{e.crypto.media(e.dao.playableRow(DemoProvider.SOURCE,kind,it)!!)}.first{title in it.title}}
    private fun put(m:Media,series:Media?,state:OfflineState,share:Double,size:Long,reason:OfflineReason?=null){
        val id=offlineId(m);items[id]=OfflineItem(id,offlineCard(m,series),state,reason,(size*share).toLong(),size,items.size.toLong());revision++
        work{offlinePoster(offlineArtwork(app,series ?: m,DemoProvider.source()))}?.let{posters[id]=it}
    }
    private fun sizes(){
        @Suppress("UNCHECKED_CAST")
        val known=OfflineShelf::class.java.getDeclaredField("sizes").apply{isAccessible=true}.get(OfflineShelf) as MutableMap<String,Long>
        work{val e=CatalogEngine(app);for(id in e.dao.activeIds(DemoProvider.SOURCE,"MOVIE")){val m=e.crypto.media(e.dao.playableRow(DemoProvider.SOURCE,"MOVIE",id)!!);known[offlineId(m)]=2_400_000_000}}
    }
    @Test fun screens()=film{
        link();sizes();settle(6000)
        tap("Films");settle(5000);open("Asfaltkoning");shot("offline-film");tree("offline-film")
        assertEquals("One button",1,ui.onAllNodesWithTag("offline-button").fetchSemanticsNodes().size)
        put(find("MOVIE","Asfaltkoning"),null,OfflineState.LOADING,.42,2_400_000_000);settle(5000);shot("offline-film-loading")
        put(find("MOVIE","Asfaltkoning"),null,OfflineState.READY,1.0,2_400_000_000);settle(5000);shot("offline-film-ready");back()
        put(find("MOVIE","The Lattice 2"),null,OfflineState.WAITING,.3,3_100_000_000,OfflineReason.WATCHING)
        put(find("MOVIE","House of the First Flame"),null,OfflineState.FAILED,.1,1_900_000_000,OfflineReason.GONE)
        settle(4000)
        tap("Series");settle(6000);open("Silent Orbit");settle(2000)
        tap("Afspelen",0);settle(4000)
        var series:Media?=null;var episodes=emptyList<Media>()
        show.onActivity{a->androidx.lifecycle.ViewModelProvider(a)[MainModel::class.java].let{series=it.selectedSeries;episodes=it.episodes}}
        for((i,e) in episodes.filter{it.season==1}.sortedBy{it.episode}.distinctBy{it.episode}.take(3).withIndex())put(e,series,if(i<2)OfflineState.READY else OfflineState.LOADING,if(i<2)1.0 else .6,900_000_000)
        settle(5000);shot("offline-episodes");tree("offline-episodes")
        repeat(2){back()}
        tap("Bibliotheek");settle(4000);shot("offline-library-entry");tap("Offline");settle(5000);shot("offline-library");tree("offline-library")
        ui.onAllNodesWithTag("offline-tile")[0].performClick();settle(3000);shot("offline-sheet");back()
        ui.onAllNodesWithTag("offline-tile")[3].performClick();settle(3000);shot("offline-sheet-series");back()
        assertFalse(OfflinePreferences.save(app))
        repeat(5){ui.onNodeWithTag("offline-plane").performClick()};settle(1500)
        assertTrue("Five taps switch it on",OfflinePreferences.save(app))
        ui.onAllNodesWithTag("offline-tile")[0].performClick();settle(3000);tap("Opties");shot("offline-menu");back();back()
        tap("Instellingen");settle(2000);tap("Add-ons");settle(2000);shot("offline-settings-group");tap("Kijken zonder internet");settle(3000);shot("offline-settings");tree("offline-settings")
    }
}
