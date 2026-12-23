package com.marco.streammore.mobile

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xhdpi")
class MobilePlaybackFixesTest {
    @get:Rule
    val compose = createComposeRule()

    private val ownstream = "https://streammore.example/api/proxy/ownstream/abc/master.m3u8"
    private val other = "https://cdn.example/movie.m3u8"

    @Test
    fun jsonNullIsARealNullNotTheWordNull() {
        val json = JSONObject("""{"airDate":null,"overview":"Hi"}""")
        assertNull(json.stringOrNull("airDate"))
        assertNull(json.stringOrNull("missing"))
        assertEquals("Hi", json.stringOrNull("overview"))
        val card = JSONObject("""{"mediaType":"movie","tmdbId":1,"title":"X","poster":null,"year":null}""").toMediaCard()
        assertNull(card.poster)
        assertNull(card.year)
    }

    @Test
    fun theCookieOnlyGoesToTheStreammoreHost() {
        val base = "https://streammore.mmcloud.co.za"
        assertTrue(shouldSendSessionCookie("$base/api/subtitles/file?id=1", base))
        assertFalse(shouldSendSessionCookie("https://provider.example/movie.mkv", base))
        assertFalse(shouldSendSessionCookie("http://streammore.mmcloud.co.za/x", base))
    }

    @Test
    fun ownstreamWaitsLongerAndOthersFallBackAfterTenSeconds() {
        assertEquals(OWNSTREAM_START_TIMEOUT_MS, playbackStartTimeoutMs(ownstream))
        assertEquals(PLAYBACK_START_TIMEOUT_MS, playbackStartTimeoutMs(other))
        assertTrue(OWNSTREAM_READ_TIMEOUT_MS > 75_000)
        assertFalse(shouldTryNextSource(PLAYBACK_START_TIMEOUT_MS, false, false, true, OWNSTREAM_START_TIMEOUT_MS))
        assertTrue(shouldTryNextSource(PLAYBACK_START_TIMEOUT_MS, false, false, true))
        assertFalse(shouldTryNextSource(PLAYBACK_START_TIMEOUT_MS, false, userPaused = true, hasNextSource = true))
    }

    @Test
    fun nextSourceFollowsTheServerOrderAndStopsAtTheEnd() {
        val sources = listOf(StreamSource("A", "1080p", "u1"), StreamSource("B", "720p", "u2"))
        assertEquals("B", nextSourceAfter(sources, "u1")?.name)
        assertNull(nextSourceAfter(sources, "u2"))
        assertNull(nextSourceAfter(sources, "live"))
        assertEquals(30_000L, resumePositionForFallback(30_000L, 5_000L))
        assertEquals(5_000L, resumePositionForFallback(0L, 5_000L))
    }

    @Test
    fun theClipShowsOnlyForAWaitingOwnstreamSource() {
        assertTrue(shouldShowPreparingVideo(ownstream, false, false, PREPARING_VIDEO_DELAY_MS))
        assertFalse(shouldShowPreparingVideo(ownstream, false, false, PREPARING_VIDEO_DELAY_MS - 1))
        assertFalse(shouldShowPreparingVideo(ownstream, true, false, PREPARING_VIDEO_DELAY_MS))
        assertFalse(shouldShowPreparingVideo(ownstream, false, true, PREPARING_VIDEO_DELAY_MS))
        assertFalse(shouldShowPreparingVideo(other, false, false, PREPARING_VIDEO_DELAY_MS))
    }

    @Test
    fun notificationTextNamesTheEpisode() {
        assertEquals("The Bear" to "S2E3 · Streammore", playbackNotificationText("The Bear", "S2E3"))
        assertEquals("Heat" to "Streammore", playbackNotificationText("Heat", null))
    }

    @Test
    fun preparingOverlayRendersAsTextWhenAnimationsAreOff() {
        // With animations off the overlay shows words instead of the clip. The clip
        // itself needs a real video surface, which the CI runner does not have.
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        android.provider.Settings.Global.putFloat(context.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        compose.setContent { MaterialTheme(colorScheme = StreammoreScheme) { PreparingStreamOverlay() } }
        compose.onNodeWithTag("preparing-stream").assertExists()
        compose.onNodeWithText("Preparing your stream").assertExists()
    }

    @Test
    fun nextEpisodeButtonClicks() {
        var clicks = 0
        compose.setContent {
            PlayerControls(
                title = "The Bear", subtitle = "", playing = true, buffering = false, positionMs = 0, durationMs = 0,
                hasNext = true, actions = emptyList(),
                onBack = {}, onPlayPause = {}, onSeekBy = {}, onSeekTo = {}, onNext = { clicks++ },
            )
        }
        compose.onNodeWithContentDescription("Next episode").performClick()
        assertEquals(1, clicks)
    }
}
