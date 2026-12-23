package com.marco.streammore.tv

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.text.Cue
import androidx.media3.ui.SubtitleView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.net.ServerSocket
import kotlin.concurrent.thread

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w960dp-h540dp-xhdpi-notouch")
class TvFeatureScreensTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun show(content: @Composable () -> Unit) = compose.setContent {
        MaterialTheme(colorScheme = StreammoreScheme) { Surface(Modifier.fillMaxSize(), color = Bg) { content() } }
    }

    private fun save(name: String): Bitmap {
        compose.waitForIdle()
        val metrics = compose.activity.resources.displayMetrics
        val bitmap = Bitmap.createBitmap(metrics.widthPixels, metrics.heightPixels, Bitmap.Config.ARGB_8888)
        compose.activity.window.decorView.draw(Canvas(bitmap))
        File("build/screenshots").apply { mkdirs() }.resolve("$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return bitmap
    }

    @Test
    fun recentSearchesAndTheMicrophoneFillTheSearch() {
        val used = mutableListOf<String>()
        val searched = mutableListOf<String>()
        show {
            AppShell(TvScreen.Search, { }, null) {
                SearchScreen(
                    onCard = { },
                    recentSearches = listOf("The Bear", "Heat"),
                    onSearchUsed = { used += it },
                    voiceSearch = { onText, _ -> VoiceSearch(false) { onText("Dune") } },
                    onSearch = { searched += it; listOf(MediaCard("movie", 1, "Result for $it")) },
                )
            }
        }
        save("search-recent")
        compose.onNodeWithText("Speak").performClick()
        compose.waitUntil(5_000) { searched == listOf("Dune") }
        assertEquals(listOf("Dune"), used)
        compose.onNodeWithContentDescription("Result for Dune").performClick()
        assertEquals("opening a result saves the search", listOf("Dune", "Dune"), used)
        compose.onNodeWithTag("recent-searches").assertDoesNotExist()
    }

    @Test
    fun aHalfTypedSearchIsNotSaved() {
        val used = mutableListOf<String>()
        show {
            SearchScreen(onCard = { }, onSearchUsed = { used += it }, voiceSearch = { _, _ -> null }, onSearch = { emptyList() })
        }
        compose.onNodeWithTag("search-input").performTextInput("he")
        compose.waitForIdle()
        assertTrue(used.isEmpty())
        compose.onAllNodesWithText("Speak").fetchSemanticsNodes().let { assertTrue("no microphone where it cannot work", it.isEmpty()) }
    }

    @Test
    fun remindMeIsOfferedOnlyBeforeTheRelease() {
        var asked = 0
        var title by mutableStateOf(TitleDetail("movie", 5, "Coming Film", "Soon.", releaseDate = "2999-01-01"))
        show {
            DetailScreen(title, emptyList(), null, { }, { }, { }, { _, _ -> }, { }, { }, { }, onRemind = { asked++ })
        }
        save("detail-remind")
        compose.onNodeWithText("Remind me").performClick()
        assertEquals(1, asked)
        title = title.copy(tmdbId = 6, releaseDate = "2001-01-01")
        compose.waitForIdle()
        compose.onNodeWithText("Remind me").assertDoesNotExist()
    }

    @Test
    fun surpriseMeIsInTheMenuAndEveryEntryFits() {
        val chosen = mutableListOf<TvScreen>()
        show { AppShell(TvScreen.Home, { chosen += it }, null) { } }
        save("menu-surprise")
        compose.onNodeWithContentDescription("Surprise me").performClick()
        assertEquals(listOf<TvScreen>(TvScreen.Surprise), chosen)
        val item = compose.onNodeWithTag("side-nav-item-surprise", useUnmergedTree = true).fetchSemanticsNode()
        val logo = compose.onNodeWithTag("side-nav-brand-logo", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertTrue("cut off: ${item.boundsInRoot} of ${item.size}", item.boundsInRoot.height >= item.size.height - 1 && item.boundsInRoot.bottom <= logo.top)
    }

    @Test
    fun subtitlesHaveNoBoxBehindThem() {
        show {
            Box(Modifier.fillMaxSize().background(Color(0xFF3377AA))) {
                AndroidView({ context ->
                    SubtitleView(context).apply {
                        setStyle(PlainSubtitleStyle)
                        setCues(listOf(Cue.Builder().setText("Yes, chef. Two lines\nof subtitles.").build()))
                    }
                }, Modifier.fillMaxSize())
            }
        }
        val bitmap = save("subtitles")
        var dark = 0; var white = 0; var other = 0
        for (y in bitmap.height * 3 / 4 until bitmap.height) for (x in 0 until bitmap.width) {
            when (val pixel = bitmap.getPixel(x, y) and 0xFFFFFF) {
                0xFFFFFF -> white++
                else -> if ((pixel shr 16) + (pixel shr 8 and 255) + (pixel and 255) < 60) dark++ else other++
            }
        }
        assertTrue("the text is drawn", white > 1_000)
        assertTrue("only an outline is dark: $dark dark, $white white", dark < white * 2)
    }

    /** Two hours of silence with the length in its header, so the player knows how long it is. */
    private fun silence(seconds: Int): ServerSocket {
        val size = seconds * 8_000
        fun le(value: Int, bytes: Int) = ByteArray(bytes) { (value shr (8 * it)).toByte() }
        val header = "RIFF".toByteArray() + le(size + 36, 4) + "WAVEfmt ".toByteArray() + le(16, 4) + le(1, 2) + le(1, 2) +
            le(8_000, 4) + le(8_000, 4) + le(1, 2) + le(8, 2) + "data".toByteArray() + le(size, 4)
        val server = ServerSocket(0)
        thread(isDaemon = true) {
            while (true) {
                val socket = try { server.accept() } catch (_: Exception) { return@thread }
                thread(isDaemon = true) {
                    runCatching {
                        socket.use {
                            val reader = it.getInputStream().bufferedReader()
                            var from = 0L
                            generateSequence { reader.readLine()?.takeIf(String::isNotEmpty) }.forEach { line ->
                                if (line.startsWith("range", true)) from = line.substringAfter("bytes=").substringBefore('-').toLong()
                            }
                            val total = header.size + size.toLong()
                            val out = it.getOutputStream()
                            out.write("HTTP/1.1 ${if (from > 0) "206 Partial Content" else "200 OK"}\r\nContent-Type: audio/wav\r\nAccept-Ranges: bytes\r\nContent-Range: bytes $from-${total - 1}/$total\r\nContent-Length: ${total - from}\r\nConnection: close\r\n\r\n".toByteArray())
                            var at = from
                            if (at < header.size) { out.write(header, at.toInt(), header.size - at.toInt()); at = header.size.toLong() }
                            val block = ByteArray(65_536) { 128.toByte() }
                            while (at < total) { val n = minOf(block.size.toLong(), total - at).toInt(); out.write(block, 0, n); at += n }
                        }
                    }
                }
            }
        }
        return server
    }

    @Test
    fun holdingRightInThePlayerScrubsAndLettingGoSeeks() {
        silence(7_200).use { server ->
            val saved = mutableListOf<Long>()
            var visible by mutableStateOf(true)
            show {
                if (visible) PlayerScreen(
                    "http://127.0.0.1:${server.localPort}/a.wav", "Heat", subtitles = emptyList(), cookie = null,
                    onProgress = { position, duration -> assertEquals(7_200_000L, duration); saved += position },
                    onBack = { },
                )
            }
            // The player learns the length from the stream, on its own thread.
            compose.waitUntil(20_000) {
                Thread.sleep(50)
                compose.onRoot().performKeyInput { keyDown(Key.DirectionUp); keyUp(Key.DirectionUp) }
                compose.mainClock.advanceTimeBy(300)
                compose.onAllNodesWithText("/ 2:00:00", substring = true).fetchSemanticsNodes().isNotEmpty()
            }
            // Let the controls hide again, then hold right for five seconds.
            compose.mainClock.advanceTimeBy(6_000)
            compose.waitForIdle()
            compose.onAllNodesWithText("/ 2:00:00", substring = true).fetchSemanticsNodes().let { assertTrue("controls hidden", it.isEmpty()) }
            compose.onRoot().performKeyInput { keyDown(Key.DirectionRight); advanceEventTime(5_000); keyUp(Key.DirectionRight) }
            compose.waitForIdle()
            save("player-scrubbed")
            visible = false
            compose.waitForIdle()
            assertTrue("a five second hold moves many minutes: $saved", saved.last() in 240_000L..1_800_000L)
        }
    }

    /** Plays a short stream to its end with a next episode waiting. */
    private fun playToTheEnd(unattended: Int, started: MutableList<NextEpisodeInfo>, counts: MutableList<Int>, stopped: () -> Unit = {}, check: () -> Unit) {
        silence(35).use { server ->
            show {
                PlayerScreen(
                    "http://127.0.0.1:${server.localPort}/a.wav", "The Bear", season = 2, episode = 5,
                    subtitles = emptyList(), cookie = null,
                    nextEpisode = NextEpisodeInfo("tv", 2, "Fishes", 6),
                    onPlayNext = { started += it }, onBack = stopped,
                    unattendedEpisodes = unattended, onUnattendedEpisodes = { counts += it },
                )
            }
            check()
        }
    }

    private fun waitFor(condition: () -> Boolean) = compose.waitUntil(20_000) {
        Thread.sleep(20)
        compose.mainClock.advanceTimeBy(500)
        condition()
    }

    @Test
    fun theNextEpisodeStartsByItselfAndIsCounted() {
        val started = mutableListOf<NextEpisodeInfo>()
        val counts = mutableListOf<Int>()
        playToTheEnd(unattended = 2, started, counts) {
            waitFor { started.isNotEmpty() }
            assertEquals(listOf(6), started.map { it.episode })
            assertEquals(listOf(3), counts)
        }
    }

    @Test
    fun afterThreeInARowThePlayerAsksAndWaits() {
        val started = mutableListOf<NextEpisodeInfo>()
        val counts = mutableListOf<Int>()
        playToTheEnd(unattended = 3, started, counts) {
            waitFor { compose.onAllNodesWithText("Are you still watching?").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithText("Up next: S2E6 · Fishes").assertExists()
            repeat(5) { Thread.sleep(20); compose.mainClock.advanceTimeBy(5_000) }
            assertTrue("nothing starts until it is answered", started.isEmpty())
            val keepOn = android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            assertEquals("the TV may go to sleep", 0, compose.activity.window.attributes.flags and keepOn)
            compose.onNodeWithText("Keep watching").performClick()
            compose.waitForIdle()
            assertEquals(listOf(6), started.map { it.episode })
            assertEquals(listOf(0), counts)
        }
    }

    @Test
    fun stoppingLeavesThePlayer() {
        val started = mutableListOf<NextEpisodeInfo>()
        var left = 0
        playToTheEnd(unattended = 3, started, mutableListOf(), stopped = { left++ }) {
            waitFor { compose.onAllNodesWithText("Are you still watching?").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithText("Stop").performClick()
            compose.waitForIdle()
            assertEquals(1, left)
            assertTrue(started.isEmpty())
        }
    }
}
