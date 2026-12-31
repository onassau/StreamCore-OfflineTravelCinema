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
                OfflineWire.ADD->{items[id]=OfflineItem(id,OfflineCard.decode(request.getString(OfflineWire.CARD)!!),OfflineState.QUEUED,added=revision);request.getByteArray(OfflineWire.POSTER)?.let{posters[id]=it}}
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
    /** The library opens on the shelf by itself when that was the last thing in it. */
    private fun shelf(){if(ui.onAllNodesWithTag("offline-tile").fetchSemanticsNodes().isEmpty())tap("Offline")}
    @Test fun screens()=film{
        link();sizes();settle(6000)
        tap("Films");settle(5000);open("Asfaltkoning");shot("offline-film");tree("offline-film")
        assertEquals("Watching is what the page is about",0,ui.onAllNodesWithTag("offline-status").fetchSemanticsNodes().size)
        tap("Afspeelopties",0);settle(3000);shot("offline-film-menu");tree("offline-film-menu");ui.onNodeWithTag("offline-add").assertIsEnabled();back()
        put(find("MOVIE","Asfaltkoning"),null,OfflineState.LOADING,.42,2_400_000_000);settle(5000);shot("offline-film-loading")
        put(find("MOVIE","Asfaltkoning"),null,OfflineState.READY,1.0,2_400_000_000);settle(5000);shot("offline-film-ready");tap("Afspeelopties",0);settle(3000);shot("offline-film-ready-menu");back();back()
        put(find("MOVIE","The Lattice 2"),null,OfflineState.WAITING,.3,3_100_000_000,OfflineReason.WATCHING)
        put(find("MOVIE","House of the First Flame"),null,OfflineState.FAILED,.1,1_900_000_000,OfflineReason.GONE)
        settle(4000)
        tap("Series");settle(6000);open("Silent Orbit");settle(2000)
        tap("Afspelen",0);settle(4000)
        var series:Media?=null;var episodes=emptyList<Media>()
        show.onActivity{a->androidx.lifecycle.ViewModelProvider(a)[MainModel::class.java].let{series=it.selectedSeries;episodes=it.episodes}}
        for((i,e) in episodes.filter{it.season==1}.sortedBy{it.episode}.distinctBy{it.episode}.take(3).withIndex())put(e,series,if(i<2)OfflineState.READY else OfflineState.LOADING,if(i<2)1.0 else .6,900_000_000)
        settle(5000);shot("offline-episodes");tree("offline-episodes")
        ui.onNodeWithTag("offline-season").performClick();settle(2000);shot("offline-season-menu");back()
        repeat(2){back()}
        tap("Bibliotheek");settle(4000);shot("offline-library-entry");shelf();settle(5000);shot("offline-library");tree("offline-library")
        ui.onAllNodesWithTag("offline-tile")[0].performClick();settle(3000);shot("offline-sheet");back()
        ui.onAllNodesWithTag("offline-tile")[3].performClick();settle(3000);shot("offline-sheet-series");back()
        assertFalse(OfflinePreferences.save(app))
        repeat(5){ui.onNodeWithTag("offline-plane").performClick()};settle(1500)
        assertTrue("Five taps switch it on",OfflinePreferences.save(app))
        ui.onAllNodesWithTag("offline-tile")[0].performClick();settle(3000);tap("Opties");shot("offline-menu");back();back()
        tap("Instellingen");settle(2000);tap("Add-ons");settle(2000);shot("offline-settings-group");tap("Kijken zonder internet");settle(3000);shot("offline-settings");tree("offline-settings")
    }
    /** A journey from plan to arrival, and the screen for a child. The check is answered here; playing itself needs a device. */
    @Test fun travel()=film{
        link();settle(6000)
        put(find("MOVIE","Asfaltkoning"),null,OfflineState.READY,1.0,2_400_000_000)
        put(find("MOVIE","The Lattice 2"),null,OfflineState.LOADING,.64,3_100_000_000)
        val series=find("SERIES","Silent Orbit")
        for(n in 1..3)put(Media("silent-$n",DemoProvider.SOURCE,"Silent Orbit S01E0$n",MediaKind.EPISODE,"https://demo.streamcore.invalid/$n.mp4",seriesId=series.id,season=1,episode=n),series,OfflineState.READY,1.0,900_000_000)
        settle(4000);tap("Bibliotheek");settle(4000);shelf();settle(4000);shot("travel-start");tree("travel-start")
        ui.onNodeWithTag("offline-plan").performClick();settle(3000)
        ui.onNode(hasSetTextAction()).performTextReplacement(if(AppLanguage.code=="nl")"Reis naar Oostenrijk" else "Trip to Austria");settle(2000);shot("travel-plan");tree("travel-plan")
        assertEquals("All that is on its way comes along",5,OfflineTrips.state.value.trip!!.titles.size)
        OfflineTrips.probe={_,i->OfflineCheck(true,if(i.card.series.isBlank())112*60_000L else 24*60_000L,listOf("nl","en"),i.total)}
        back();settle(3000);shot("travel-card")
        ui.onNodeWithTag("offline-departure").performClick();settle(6000);shot("travel-check");tree("travel-check")
        assertEquals(4,OfflineTrips.state.value.checks.size)
        put(find("MOVIE","The Lattice 2"),null,OfflineState.READY,1.0,3_100_000_000);settle(6000);shot("travel-check-ready")
        back();settle(2000)
        work{OfflineTrips.plan(app,OfflineTrips.state.value.trip!!.copy(departure=System.currentTimeMillis()-60*60_000L,minutes=150))}
        settle(3000);ui.onNodeWithTag("offline-kids").performClick();settle(3000);shot("travel-kids-setup")
        ui.onNodeWithTag("kids-start").performClick();settle(4000);shot("travel-kids");tree("travel-kids")
        assertTrue(KidsMode.on)
        back();settle(1000);assertTrue("Back does not leave it",KidsMode.on)
        ui.onAllNodesWithTag("kids-tile").filterToOne(hasAnyDescendant(hasText("Silent Orbit",true)) or hasText("Silent Orbit",true)).performClick();settle(3000);shot("travel-kids-series")
        back();settle(1000)
        ui.onNodeWithTag("kids-lock").performClick();settle(500);assertTrue("A tap is not enough",KidsMode.on)
        shadowOf(app.getSystemService(android.app.KeyguardManager::class.java)).setIsDeviceSecure(true)
        ui.onNodeWithTag("kids-lock").performClick();settle(500);assertTrue("Only after the lock of the device",KidsMode.on)
        show.onActivity{KidsMode.stop(it)};settle(2000)
        work{OfflineTrips.plan(app,OfflineTrips.state.value.trip!!.copy(departure=1_000))};settle(3000);shot("travel-home")
    }
    /** A film night: from the shelf to the list of screens and the remote. The TV itself is not here; what it would report is filled in. */
    @Test fun tv()=film{
        link();settle(6000);val m=find("MOVIE","Asfaltkoning");put(m,null,OfflineState.READY,1.0,2_400_000_000);settle(4000)
        tap("Bibliotheek");settle(4000);shelf();settle(4000);ui.onAllNodesWithTag("offline-tile")[0].performClick();settle(3000);shot("tv-sheet")
        ui.onNodeWithTag("offline-tv").performClick();settle(5000);shot("tv-pick");tree("tv-pick");ui.onAllNodesWithTag("kept-note").assertCountEquals(1);back()
        @Suppress("UNCHECKED_CAST") val state=StreamTo::class.java.getDeclaredField("state").apply{isAccessible=true}.get(StreamTo) as kotlinx.coroutines.flow.MutableStateFlow<StreamToSession?>
        val item=StreamToItem(m,m.displayTitle(),listOf(m.url),0,ProfileContext.LOCAL,kept=KeptTitle("mkv"){null})
        state.value=StreamToSession(StreamToDevice("tv",if(AppLanguage.code=="nl")"TV woonkamer" else "Living room TV","192.168.1.20",dlna="/d.xml"),item,StreamToStage.ACTIVE,receiverState(ReceiverPhase.PLAYING,47*60_000L,112*60_000L),true,18,route=StreamToRoute.DLNA_RELAY)
        settle(2000);show.onActivity{a->androidx.lifecycle.ViewModelProvider(a)[MainModel::class.java].tvRemoteOpen=true};settle(3000);shot("tv-remote");tree("tv-remote")
        ui.onAllNodesWithTag("kept-note").assertCountEquals(1);back();settle(2000);shot("tv-bar");state.value=null
    }
    /** A trip that fills itself, a version with the wished sound, and a series that stays three episodes ahead. */
    @Test fun extras()=film{
        link();sizes();demoVideo();settle(6000)
        fun vm(use:(MainModel)->Unit)=show.onActivity{a->use(androidx.lifecycle.ViewModelProvider(a)[MainModel::class.java])}
        val series=find("SERIES","Silent Orbit");val film=find("MOVIE","Asfaltkoning");val other=find("MOVIE","The Lattice 2");val third=find("MOVIE","House of the First Flame")
        put(third,null,OfflineState.READY,1.0,1_900_000_000)
        work{Store(app).run{saveStreamTracks(film,StreamTrackSnapshot(System.currentTimeMillis(),listOf("nl","en"),emptyList()));saveStreamTracks(other,StreamTrackSnapshot(System.currentTimeMillis(),listOf("en"),emptyList()))}}
        vm{it.watchlist(film);it.favorite(other)};settle(2000)
        tap("Series");settle(6000);open("Silent Orbit");settle(2000);tap("Afspelen",0);settle(4000)
        ui.onNodeWithTag("offline-season").performClick();settle(2000);shot("extras-season-menu");ui.onNodeWithTag("offline-ahead").performClick();settle(2000)
        ui.onNodeWithTag("ahead-clear").performClick();settle(1000);shot("extras-ahead");tree("extras-ahead");ui.onNodeWithTag("ahead-on").performClick();settle(8000)
        fun episodes()=items.values.filter{it.card.series.isNotBlank()}.map{it.card.season to it.card.episode}.sortedWith(compareBy({it.first},{it.second}))
        val first=episodes();assertEquals("The next three",3,first.size)
        items.replaceAll{_,i->i.copy(state=OfflineState.READY,have=900_000_000,total=900_000_000)};revision++;settle(4000)
        val one=items.values.first{it.card.series.isNotBlank() && (it.card.season to it.card.episode)==first[0]};vm{it.editWatch(it.episodes.first{e->offlineId(e)==one.id},WatchEdit.SEEN)};settle(10000)
        assertEquals("What was watched goes and the next one comes",3,episodes().size);assertFalse(first[0] in episodes());shot("extras-after")
        repeat(3){back();settle(1000)};tap("Bibliotheek");settle(4000);shelf();settle(4000)
        ui.onAllNodesWithTag("offline-tile")[1].performClick();settle(3000);shot("extras-sheet");tree("extras-sheet");ui.onNodeWithTag("offline-ahead-line").assertExists();back();settle(2000)
        ui.onNodeWithTag("offline-plan").performClick();settle(3000)
        work{OfflineTrips.plan(app,OfflineTrips.state.value.trip!!.copy(minutes=420,titles=emptySet(),language="nl"))};back();settle(2000);ui.onNodeWithTag("offline-trip").performClick();settle(3000);shot("extras-trip");tree("extras-trip")
        ui.onNodeWithTag("trip-fill").performClick();settle(9000);shot("extras-fill");tree("extras-fill")
        ui.onNodeWithTag("fill-go").performClick();settle(6000);shot("extras-filled");tree("extras-filled")
        ui.onAllNodesWithText("0 min").assertCountEquals(0);assertFalse("Known to lack the sound, so not chosen",items.containsKey(offlineId(other)))
        assertTrue("The film of the watchlist comes along",offlineId(film) in OfflineTrips.state.value.trip!!.titles);assertTrue(items.containsKey(offlineId(film)))
        vm{it.makeOffline(listOf(other),null,null)};settle(4000);shot("extras-sound");tree("extras-sound")
        assertFalse("Nothing without an answer",items.containsKey(offlineId(other)));ui.onNodeWithTag("sound-anyway").performClick();settle(4000);assertTrue(items.containsKey(offlineId(other)))
    }
    /** As if the video of the demo was fetched. */
    private fun demoVideo(){
        val store=DemoVideo::class.java.getDeclaredField("store").apply{isAccessible=true}.get(DemoVideo)!!
        store.javaClass.declaredFields.filter{kotlinx.coroutines.flow.StateFlow::class.java.isAssignableFrom(it.type)}.forEach{f->
            @Suppress("UNCHECKED_CAST") val flow=f.apply{isAccessible=true}.get(store) as kotlinx.coroutines.flow.MutableStateFlow<DemoVideoState>
            flow.value=DemoVideoState.Ready}
    }
    /** Asking a tablet for a film and a season, its answers, and a wish that arrives here. */
    @Test fun away()=film{
        link();sizes();val kelly=SyncDevice("0123456789abcdef",PeerSyncState.IDLE,0,"Tablet Kelly");val sam=SyncDevice("fedcba9876543210",PeerSyncState.IDLE,0,"Tablet Sam")
        val posted=java.util.concurrent.CopyOnWriteArrayList<KnowledgeRequestRow>();val dao=MetadataCacheDb.get(app).knowledge()
        OfflineAway.devices={listOf(kelly,sam)};OfflineAway.post={_,row->posted+=row;dao.requestState(row.ref,"SUBMITTED",1);SyncStart.PLANNED}
        fun state(d:SyncDevice,ref:String,s:PeerSyncState)=work{KnowledgeSync.progress(dao,ref,listOf(d.copy(state=s,updatedAt=System.currentTimeMillis())))}
        fun answer(w:AwayWish,items:Map<String,AwayState>)=work{assertEquals(1,OfflineAway.receive(app,AwayWire.REPORT,AwayReport(w.id,w.ask.revision,items).encode(),w.kind,emptyList()).applied)}
        settle(6000);tap("Films");settle(5000);open("Asfaltkoning");shot("away-film");tree("away-film")
        assertEquals("Nothing asked, nothing shown",0,ui.onAllNodesWithTag("offline-away").fetchSemanticsNodes().size)
        tap("Afspeelopties",0);settle(2000);shot("away-menu");ui.onNodeWithTag("offline-away-add").performClick();settle(3000);shot("away-sheet");tree("away-sheet")
        ui.onAllNodesWithTag("away-send").onFirst().performClick();settle(3000)
        val film=OfflineAway.state.value.wishes.single();assertEquals(kelly.id,posted.single().targets);state(kelly,film.id,PeerSyncState.WAITING);settle(2000);shot("away-asked")
        state(kelly,film.id,PeerSyncState.APPLIED);answer(film,mapOf("" to AwayState.READY));settle(2000);shot("away-ready");back();settle(2000);shot("away-film-ready");back();settle(2000)
        tap("Series");settle(5000);open("Silent Orbit");settle(2000);tap("Afspelen",0);settle(5000);shot("away-season")
        ui.onNodeWithTag("offline-season").performClick();settle(2000);ui.onNodeWithTag("offline-away-season").performClick();settle(3000);shot("away-season-sheet");tree("away-season-sheet")
        ui.onAllNodesWithTag("away-send").onFirst().performClick();settle(2000);ui.onNodeWithTag("away-choice-1").performClick();settle(1000);ui.onAllNodesWithTag("away-send").onLast().performClick();settle(2000)
        val shows=OfflineAway.state.value.wishes.filter{it.kind=="SERIES"};assertEquals(2,shows.size);assertEquals("The next three",3,shows[0].ask.episodes.size)
        state(kelly,shows[0].id,PeerSyncState.APPLIED);answer(shows[0],shows[0].ask.episodes.map(AwayWire::code).mapIndexed{i,c->c to if(i==0)AwayState.READY else AwayState.QUEUED}.toMap());state(sam,shows[1].id,PeerSyncState.NO_KNOWLEDGE);settle(2000);shot("away-season-asked")
        repeat(3){back();settle(1000)};tap("Bibliotheek");settle(4000);shelf();settle(4000);shot("away-library");tree("away-library")
        // Back home: what was watched on the tablet goes on here.
        val told=OfflineAway.state.value.shown.first{it.kind=="SERIES" && it.current!=null}
        assertEquals(1,work{OfflineAway.receive(app,AwayWire.REPORT,told.current!!.copy(places=mapOf("1x1" to AwayPlace(1_400_000,1_440_000,System.currentTimeMillis(),true),"1x2" to AwayPlace(600_000,1_440_000,System.currentTimeMillis()+1,false))).encode(),"SERIES",emptyList())}.applied)
        settle(3000);shot("away-places");tree("away-places");ui.onNodeWithTag("away-take").performClick();settle(5000);shot("away-taken")
        ui.onAllNodesWithTag("away-places").assertCountEquals(0)
        show.onActivity{a->androidx.lifecycle.ViewModelProvider(a)[MainModel::class.java].watchProgress.values.filter{it.seriesId==told.media}.let{l->assertEquals(2,l.size);assertEquals(1,l.count{it.seen});assertTrue(l.any{it.resume()==600_000L})}}
        ui.onAllNodesWithTag("offline-away-device").onFirst().performClick();settle(3000);shot("away-list");tree("away-list")
        ui.onAllNodesWithTag("away-stop").onFirst().performClick();settle(2000);assertEquals(2,OfflineAway.state.value.shown.size);back();settle(2000)
        // The other side: the wish becomes titles on the shelf here, and the answer follows by itself.
        val row=work{val e=CatalogEngine(app);e.dao.activeIds(DemoProvider.SOURCE,"SERIES").map{e.dao.playableRow(DemoProvider.SOURCE,"SERIES",it)!!}.first{"Silent Orbit" in it.title}}
        val ask=AwayAsk("00000000-0000-4000-8000-00000000000a",1,setOf(EpisodeKey(1,1),EpisodeKey(1,99)),OfflineTrip("Reis",System.currentTimeMillis()+86_400_000,240))
        assertEquals(1,work{OfflineAway.receive(app,AwayWire.WISH,ask.encode(),"SERIES",listOf(row))}.applied);settle(12000)
        assertEquals(1,items.size);assertEquals("Reis",OfflineTrips.state.value.trip?.name);assertEquals(1,OfflineTrips.state.value.trip?.titles?.size)
        items.replaceAll{_,i->i.copy(state=OfflineState.READY,have=100,total=100)};revision++;settle(8000)
        val task=OfflineAway.state.value.tasks.single();assertEquals(mapOf("1x1" to AwayState.READY,"1x99" to AwayState.MISSING),task.states);assertTrue(task.closed)
        assertEquals(AwayWire.reportRef(task.id),posted.last().ref);shot("away-received")
        // Watching here is told to the device that asked, also after everything was ready.
        val part=work{val e=CatalogEngine(app);val parent=e.crypto.media(row);sourceEpisodes(e.dao,e.crypto,Provider(),DemoProvider.source(),parent).first{offlineId(it) in task.stored.values}}
        val before=posted.size;work{CatalogEngine(app).run{db.watchProgress().put(watchCheckpoint(part,900_000,1_440_000,System.currentTimeMillis())!!.copy(seen=true).toRow(crypto))}};OfflineAway.looked=0;settle(8000)
        assertEquals(before+1,posted.size);assertTrue(OfflineAway.state.value.tasks.single().places.getValue("1x1").seen)
        OfflineAway.setAllowed(app,false);assertEquals("Switched off here",1,work{OfflineAway.receive(app,AwayWire.WISH,ask.copy(revision=2).encode(),"SERIES",listOf(row))}.rejected)
    }
}
