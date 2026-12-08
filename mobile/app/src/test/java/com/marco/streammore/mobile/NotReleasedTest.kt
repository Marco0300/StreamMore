package com.marco.streammore.mobile

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import java.time.LocalDate
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xhdpi")
class NotReleasedTest {
    @get:Rule
    val compose = createComposeRule()

    private val today = LocalDate.of(2026, 12, 8)

    @Test
    fun onlyFutureDatesAreFlagged() {
        assertTrue(isNotYetReleased("2026-12-09", today))
        assertFalse(isNotYetReleased("2026-12-08", today))
        assertFalse(isNotYetReleased("2020-01-01", today))
        assertFalse(isNotYetReleased(null, today))
        assertFalse(isNotYetReleased("null", today))
    }

    @Test
    fun cardsAreFlaggedOnlyForALaterYear() {
        assertTrue(isNotYetReleasedYear("2027", today))
        assertFalse(isNotYetReleasedYear("2026", today))
        assertFalse(isNotYetReleasedYear(null, today))
    }

    @Test
    fun posterCardShowsTheBadgeForAnUpcomingYear() {
        val next = (LocalDate.now().year + 1).toString()
        compose.setContent {
            MaterialTheme(colorScheme = StreammoreScheme) { MediaCardView(MediaCard("movie", 1, "Soon", year = next), onClick = {}) }
        }
        compose.onNodeWithTag("not-released", useUnmergedTree = true).assertExists()
    }

    @Test
    fun releasedCardHasNoBadge() {
        compose.setContent {
            MaterialTheme(colorScheme = StreammoreScheme) { MediaCardView(MediaCard("movie", 1, "Old", year = "1999"), onClick = {}) }
        }
        compose.onNodeWithTag("not-released", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun unreleasedEpisodeShowsTheBadge() {
        val future = LocalDate.now().plusDays(10).toString()
        compose.setContent {
            MaterialTheme(colorScheme = StreammoreScheme) { EpisodeRow(Episode(3, "Later", airDate = future), onClick = {}) }
        }
        compose.onNodeWithTag("not-released", useUnmergedTree = true).assertExists()
    }
}
