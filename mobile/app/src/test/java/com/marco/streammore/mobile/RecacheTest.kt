package com.marco.streammore.mobile

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xhdpi")
class RecacheTest {
    @get:Rule
    val compose = createComposeRule()

    private val context get() = ApplicationProvider.getApplicationContext<Context>()

    @Before
    fun clear() {
        context.getSharedPreferences("streammore_recache", 0).edit().clear().commit()
    }

    @Test
    fun ownstreamJobsAreReadWhileFetchingAndWhenFinished() {
        val fetching = JSONObject(
            """{"state":"fetching","progress":0.42,"transfer":{"pct":42.7,"bytes":427,"total":1000,"speedBps":5,"etaSec":125,"provider":"torbox","label":"x"}}""",
        ).toRecacheStatus("j1")
        assertEquals(RecacheState.Running, fetching.state)
        assertEquals(42, fetching.percent)
        assertEquals("Downloading 42% · 3 min left", recacheLabel(fetching))

        val resolving = JSONObject("""{"state":"resolving","transfer":null}""").toRecacheStatus("j1")
        assertEquals("Finding a source", recacheLabel(resolving))

        val ready = JSONObject("""{"state":"ready","transfer":null,"result":{"bytes":9}}""").toRecacheStatus("j1")
        assertEquals(RecacheState.Ready, ready.state)
        assertNull(ready.percent)
        assertEquals("Ready to watch", recacheLabel(ready))

        assertEquals(RecacheState.Failed, JSONObject("""{"state":"cancelled"}""").toRecacheStatus("j1").state)
    }

    @Test
    fun downloadPercentDoesNotStickAtZero() {
        // What Ownstream sends the moment fetching starts: no size yet, job progress 0.05.
        val starting = JSONObject(
            """{"state":"fetching","progress":0.05,"transfer":{"pct":null,"bytes":0,"total":0,"etaSec":null}}""",
        ).toRecacheStatus("j1")
        assertNull(starting.percent)
        assertEquals("Downloading", recacheLabel(starting))

        // pct sent as a fraction is read as a fraction, not rounded down to 0%.
        val fraction = JSONObject("""{"state":"fetching","progress":0.05,"transfer":{"pct":0.37}}""").toRecacheStatus("j1")
        assertEquals(37, fraction.percent)

        // Bytes over total wins over pct, whatever scale pct is on.
        val sized = JSONObject(
            """{"state":"fetching","progress":0.05,"transfer":{"pct":0.6,"bytes":150000000,"total":250000000}}""",
        ).toRecacheStatus("j1")
        assertEquals(60, sized.percent)

        // Size unknown: show how much has come in instead of a stuck percentage.
        val unsized = JSONObject(
            """{"state":"fetching","progress":0.05,"transfer":{"pct":null,"bytes":123400000,"total":0}}""",
        ).toRecacheStatus("j1")
        assertNull(unsized.percent)
        assertEquals("Downloading · 123 MB", recacheLabel(unsized))
    }

    @Test
    fun liveOwnstreamTransferShowsItsPercentage() {
        // Relayed by Streammore from a real recache on 2026-12-12: pct is a fraction and lags behind.
        val live = JSONObject(
            """{"job":"4b4f","state":"fetching","progress":0.3,"msg":"","finished":false,"transfer":{"pct":0.2678968050572356,"bytes":70085272,"total":261612945,"speedBps":520564,"etaSec":368},"result":null}""",
        ).toRecacheStatus("4b4f")
        assertEquals(26, live.percent)
        assertEquals("Downloading 26% · 7 min left", recacheLabel(live))
    }

    @Test
    fun statusBelongsToTheProfileThatAskedAndSurvivesARestart() {
        val tracker = RecacheTracker(context)
        tracker.put(recacheKey("kid", 89905, 1, 1), RecacheStatus("j1", RecacheState.Ready))
        assertEquals(RecacheState.Ready, tracker.status("kid", 89905, 1, 1)?.state)
        assertNull("another profile does not see it", tracker.status("dad", 89905, 1, 1))
        assertNull(tracker.status("kid", 89905, 1, 2))

        val reopened = RecacheTracker(context)
        assertEquals(RecacheState.Ready, reopened.status("kid", 89905, 1, 1)?.state)
    }

    @Test
    fun watchingClearsReadyButNotARunningDownload() {
        val tracker = RecacheTracker(context)
        tracker.put(recacheKey("kid", 1, 1, 1), RecacheStatus("a", RecacheState.Ready))
        tracker.put(recacheKey("kid", 1, 1, 2), RecacheStatus("b", RecacheState.Running, percent = 10))
        tracker.clearWhenWatched("kid", 1, 1, 1)
        tracker.clearWhenWatched("kid", 1, 1, 2)
        assertNull(tracker.status("kid", 1, 1, 1))
        assertEquals(RecacheState.Running, tracker.status("kid", 1, 1, 2)?.state)
        assertNull(RecacheTracker(context).status("kid", 1, 1, 1))
        assertEquals(1, tracker.running().size)
    }

    @Test
    fun episodeRowShowsTheProgressBar() {
        compose.setContent {
            MaterialTheme(colorScheme = StreammoreScheme) {
                EpisodeRow(Episode(1, "Pilot"), recache = RecacheStatus("j", RecacheState.Running, percent = 40, stage = "fetching"), onClick = {})
            }
        }
        compose.onNodeWithTag("recache-progress", useUnmergedTree = true).assertExists()
        compose.onNodeWithText("Downloading 40%", useUnmergedTree = true).assertExists()
    }

    @Test
    fun episodeRowShowsReady() {
        compose.setContent {
            MaterialTheme(colorScheme = StreammoreScheme) {
                EpisodeRow(Episode(1, "Pilot"), recache = RecacheStatus("j", RecacheState.Ready), onClick = {})
            }
        }
        compose.onNodeWithTag("recache-ready", useUnmergedTree = true).assertExists()
        compose.onNodeWithTag("recache-progress", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun episodeRowWithoutARecacheShowsNothingExtra() {
        compose.setContent {
            MaterialTheme(colorScheme = StreammoreScheme) { EpisodeRow(Episode(1, "Pilot"), onClick = {}) }
        }
        compose.onNodeWithTag("recache-ready", useUnmergedTree = true).assertDoesNotExist()
        compose.onNodeWithTag("recache-progress", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun holdingAnEpisodeOnTheTouchscreenAsksToRecache() {
        var held = false
        var opened = false
        compose.setContent {
            MaterialTheme(colorScheme = StreammoreScheme) {
                EpisodeRow(Episode(1, "Pilot"), onLongClick = { held = true }, onClick = { opened = true })
            }
        }
        compose.onNodeWithText("1. Pilot", useUnmergedTree = true).performTouchInput { longClick() }
        compose.waitForIdle()
        assertTrue("a press and hold is the long press", held)
        assertEquals("holding does not also open the episode", false, opened)
    }
}
