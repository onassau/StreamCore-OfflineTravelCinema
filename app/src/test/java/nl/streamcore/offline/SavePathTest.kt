package nl.streamcore.offline

import nl.streamcore.ipc.OfflineCard
import nl.streamcore.ipc.OfflineItem
import nl.streamcore.ipc.OfflineState
import org.junit.Assert.*
import org.junit.Test

class SavePathTest {
    private fun path(card: OfflineCard) = savePath(OfflineItem("a".repeat(64), card, OfflineState.READY))
    @Test fun aFilmGetsItsNameAndYearOnce() {
        assertEquals("Night Train (2024).mkv", path(OfflineCard("Night Train", year = 2024, extension = "mkv")).file)
        assertEquals("Night Train (2024).mp4", path(OfflineCard("Night Train (2024)", year = 2024)).file)
    }
    @Test fun anEpisodeGetsFoldersAndANumberThatPlayersKnow() {
        val p = path(OfflineCard("Echo", "Silent Orbit", 1, 2, extension = "mkv"))
        assertEquals("Silent Orbit", p.folders[0]); assertTrue(p.folders[1].endsWith(" 01")); assertEquals("Silent Orbit S01E02 Echo.mkv", p.file)
        assertEquals("Silent Orbit S01E02.mp4", path(OfflineCard("Silent Orbit S01E02", "Silent Orbit", 1, 2)).file)
    }
    @Test fun aTitleNeverLeavesTheChosenFolder() {
        assertEquals("etc passwd", clean("../../etc/passwd").removePrefix(".. .. ")); assertFalse(clean("a/b\\c:d\u0000e").contains(Regex("[/\\\\:\\p{Cntrl}]")))
        assertEquals("video", clean("..")); assertEquals("video", clean("  ")); assertTrue(clean("x".repeat(500)).length <= 120)
    }
}
