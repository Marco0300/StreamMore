package com.marco.streammore.mobile

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The player controls at the size of small, ordinary, tall and folding phones, both ways up. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class PlayerControlsLayoutTest(private val size: String, private val fontScale: Float) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} font {1}")
        fun sizes() = listOf(
            arrayOf("w320dp-h568dp-port-xhdpi", 1f),
            arrayOf("w568dp-h320dp-land-xhdpi", 1f),
            arrayOf("w360dp-h640dp-port-xhdpi", 1.3f),
            arrayOf("w640dp-h360dp-land-xhdpi", 1.3f),
            arrayOf("w412dp-h915dp-port-xhdpi", 1f),
            arrayOf("w915dp-h412dp-land-xhdpi", 1f),
            arrayOf("w673dp-h841dp-port-xhdpi", 1f),
        )
        private val Buttons = listOf("Back", "Back 10 seconds", "Pause", "Forward 10 seconds", "Next episode")
    }

    /** What the player offers for an episode. Fill is only there in landscape. */
    private val actions = listOf(
        "Subtitles" to R.drawable.ic_player_subtitles,
        "Quality" to R.drawable.ic_player_quality,
        "Sources" to R.drawable.ic_player_sources,
        "Episodes" to R.drawable.ic_player_episodes,
        "Settings" to R.drawable.ic_player_settings,
    ) + if ("land" in size) listOf("Fill" to R.drawable.ic_player_fill) else emptyList()

    init {
        // Before the rule starts the activity, so it opens at this size.
        RuntimeEnvironment.setQualifiers("+$size")
        RuntimeEnvironment.setFontScale(fontScale)
    }

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun save(name: String) {
        val metrics = compose.activity.resources.displayMetrics
        val bitmap = Bitmap.createBitmap(metrics.widthPixels, metrics.heightPixels, Bitmap.Config.ARGB_8888)
        compose.activity.window.decorView.draw(Canvas(bitmap))
        val dir = File("build/screenshots").apply { mkdirs() }
        dir.resolve("player-$name-${size.substringBefore("-xhdpi")}.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Composable
    private fun Frame(content: @Composable () -> Unit) = MaterialTheme(colorScheme = StreammoreScheme) {
        Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
            Box(Modifier.aspectRatio(16f / 9f).background(Color(0xFF35506B)))
            content()
        }
    }

    @Composable
    private fun Controls() = PlayerControls(
        title = "A long series title that has to be cut short on a phone",
        subtitle = "Season 2 · Episode 3",
        playing = true,
        buffering = false,
        positionMs = 3_723_000,
        durationMs = 7_530_000,
        hasNext = true,
        actions = actions.map { (label, icon) -> PlayerAction(label, icon) {} },
        onBack = {}, onPlayPause = {}, onSeekBy = {}, onSeekTo = {}, onNext = {},
        skipLabel = "Skip intro",
    )

    @Test
    fun everyControlIsOnScreenAndNoneOverlap() {
        compose.setContent { Frame { Controls() } }
        compose.waitForIdle()
        save("controls")
        val root = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val bounds = Buttons.map { it to compose.onNodeWithContentDescription(it).fetchSemanticsNode() } +
            actions.map { (label, _) -> label to compose.onNode(hasText(label) and hasClickAction()).fetchSemanticsNode() } +
            listOf("skip" to compose.onNode(hasText("Skip intro") and hasClickAction()).fetchSemanticsNode())
        val rects = bounds.map { (name, node) ->
            // boundsInRoot is clipped to the screen, so compare it with the laid-out size.
            val rect = node.boundsInRoot
            assertTrue("$name is cut off: $rect of ${node.size}", rect.width >= node.size.width - 1 && rect.height >= node.size.height - 1)
            assertTrue("$name is off screen", rect.left >= 0 && rect.right <= root.right && rect.bottom <= root.bottom)
            name to rect
        }
        for (i in rects.indices) for (j in i + 1 until rects.size) {
            assertFalse("${rects[i].first} overlaps ${rects[j].first}", rects[i].second.overlaps(rects[j].second))
        }
        val play = rects.first { it.first == "Pause" }.second
        assertEquals("play sits in the middle", root.center.x, play.center.x, 2f)
        assertEquals("play sits in the middle", root.center.y, play.center.y, 2f)
        val pxPerDp = compose.activity.resources.displayMetrics.density
        assertTrue("the seek bar is long enough to use", compose.onNodeWithTag("player-seek").fetchSemanticsNode().size.width > 130 * pxPerDp)
    }

    @Test
    fun aLongListStaysInsideItsPanelAndScrollsToTheEnd() {
        compose.setContent {
            Frame {
                Controls()
                PlayerPanelSheet("Sources", onClose = {}, startIndex = 2) {
                    itemsIndexed(List(20) { "Server ${it + 1}" }) { index, name -> PlayerPanelOption(name, index == 2, detail = "1080p") {} }
                }
            }
        }
        compose.waitForIdle()
        save("panel")
        val root = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val panel = compose.onNodeWithTag("player-panel").fetchSemanticsNode().boundsInRoot
        assertTrue("some of the video stays visible", panel.width * panel.height <= root.width * root.height * 0.65f)
        compose.onNodeWithText("Server 3").assertIsDisplayed()
        compose.onNodeWithTag("player-panel-list").performScrollToNode(hasText("Server 20"))
        compose.onNodeWithText("Server 20").assertIsDisplayed()
        compose.onNodeWithContentDescription("Close").assertIsDisplayed()
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w640dp-h360dp-land-xhdpi")
class PlayerPanelTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun player(onSource: (StreamSource) -> Unit = {}) = compose.setContent {
        MaterialTheme(colorScheme = StreammoreScheme) {
            PlayerScreen(
                source = "http://127.0.0.1:1/0.m3u8",
                title = "The Bear",
                season = 2,
                episode = 3,
                subtitles = emptyList(),
                cookie = null,
                sources = List(9) { StreamSource("Server $it", "1080p", "http://127.0.0.1:1/$it.m3u8") },
                onSelectSource = { picked, _ -> onSource(picked) },
                onBack = {},
            )
        }
    }

    @Test
    fun aSourceFarDownTheListCanBePicked() {
        var picked: StreamSource? = null
        player { picked = it }
        compose.onNodeWithText("Sources").performClick()
        compose.onNodeWithTag("player-panel-list").performScrollToNode(hasText("Server 8"))
        compose.onNodeWithText("Server 8").performClick()
        assertEquals("Server 8", picked?.name)
        compose.onNodeWithTag("player-panel").assertDoesNotExist()
    }

    @Test
    fun tappingBesideThePanelClosesItAndTappingTheVideoHidesTheControls() {
        player()
        compose.onNodeWithText("Quality").performClick()
        compose.onNodeWithTag("player-panel").assertIsDisplayed()
        compose.onRoot().performTouchInput { click(centerLeft + androidx.compose.ui.geometry.Offset(20f, 0f)) }
        compose.onNodeWithTag("player-panel").assertDoesNotExist()
        compose.onNodeWithText("Quality").assertIsDisplayed()
        compose.onRoot().performTouchInput { click(centerLeft + androidx.compose.ui.geometry.Offset(20f, 0f)) }
        compose.onNodeWithText("Quality").assertDoesNotExist()
    }
}
