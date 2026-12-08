package com.marco.streammore.mobile

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w915dp-h411dp-xhdpi")
class MobilePlayerScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun playerStartsWithSessionAndHandsOffToTheNextEpisodeOnce() {
        var played: NextEpisodeInfo? = null
        var show by androidx.compose.runtime.mutableStateOf(true)
        compose.setContent {
            MaterialTheme(colorScheme = StreammoreScheme) {
                if (show) {
                    PlayerScreen(
                        source = "http://127.0.0.1:1/never-plays.m3u8",
                        title = "The Bear",
                        season = 2,
                        episode = 3,
                        subtitles = emptyList(),
                        cookie = "sid=1",
                        nextEpisode = NextEpisodeInfo("tv", 2, "Forks", 4, 1),
                        onPlayNext = { played = it },
                        onBack = {},
                    )
                }
            }
        }
        compose.waitForIdle()
        assertNotNull("the player registers itself for picture-in-picture", MobilePip.player)
        compose.onRoot().performTouchInput { click(center) }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Next episode").performClick()
        assertEquals(4, played?.episode)
        played = null
        compose.onNodeWithContentDescription("Next episode").performClick()
        assertNull("a second tap during the hand-off is ignored", played)

        show = false
        compose.waitForIdle()
        assertNull("leaving the player clears it", MobilePip.player)
    }
}
