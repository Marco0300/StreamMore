package com.marco.streammore.tv

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w960dp-h540dp-xhdpi-notouch")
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
            """{"state":"fetching","progress":0.42,"transfer":{"pct":42.7,"bytes":1,"total":2,"speedBps":5,"etaSec":125,"provider":"torbox","label":"x"}}""",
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
}
