package com.marco.streammore.tv

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w960dp-h540dp-xhdpi-notouch")
class PreparingStreamTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val ownstream = "https://streammore.example/api/proxy/ownstream/abc123/master.m3u8"
    private val other = "https://streammore.example/api/proxy/xtream/abc123/master.m3u8"

    @Test
    fun onlyOwnstreamUrlsAreRecognised() {
        assertTrue(isOwnstreamUrl(ownstream))
        assertFalse(isOwnstreamUrl(other))
        assertFalse(isOwnstreamUrl("https://cdn.example/movie.mkv"))
    }

    @Test
    fun ownstreamGetsALongerStartWindowThanOtherSources() {
        assertEquals(OWNSTREAM_START_TIMEOUT_MS, playbackStartTimeoutMs(ownstream))
        assertEquals(PLAYBACK_START_TIMEOUT_MS, playbackStartTimeoutMs(other))
        // The proxy holds the first request for 75 seconds, so the player must wait longer.
        assertTrue(OWNSTREAM_START_TIMEOUT_MS > 75_000L)
        assertTrue(OWNSTREAM_READ_TIMEOUT_MS > 75_000)
    }

    @Test
    fun aSlowOwnstreamSourceIsNotDroppedWhileItIsStillPreparing() {
        val window = playbackStartTimeoutMs(ownstream)
        assertFalse(shouldTryNextSource(PLAYBACK_START_TIMEOUT_MS, false, false, true, window))
        assertTrue(shouldTryNextSource(window, false, false, true, window))
    }

    @Test
    fun theClipShowsOnlyForAWaitingOwnstreamSource() {
        val wait = PREPARING_VIDEO_DELAY_MS
        assertTrue(shouldShowPreparingVideo(ownstream, hasStartedPlayback = false, failed = false, waitedMs = wait))
        // A cached title that starts within the delay never shows it.
        assertFalse(shouldShowPreparingVideo(ownstream, false, false, wait - 1))
        assertFalse(shouldShowPreparingVideo(ownstream, hasStartedPlayback = true, failed = false, waitedMs = wait))
        assertFalse(shouldShowPreparingVideo(ownstream, false, failed = true, waitedMs = wait))
        assertFalse(shouldShowPreparingVideo(other, false, false, wait))
    }

    @Test
    fun theOverlayRenders() {
        compose.setContent { MaterialTheme(colorScheme = StreammoreScheme) { PreparingStreamOverlay() } }
        compose.waitForIdle()
        compose.onNodeWithTag("preparing-stream").assertExists()
    }
}
