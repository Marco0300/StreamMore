package com.marco.streammore.tv

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.database.MatrixCursor
import android.media.tv.TvContract
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

/** Stands in for the TV's own programme store: one table, with the rows this app wrote. */
class FakeTvProvider : ContentProvider() {
    override fun onCreate(): Boolean = true
    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri {
        val id = nextId++
        rows[id] = ContentValues(values).apply { put(TvContract.WatchNextPrograms.COLUMN_BROWSABLE, 1) }
        return ContentUris.withAppendedId(uri, id)
    }
    override fun update(uri: Uri, values: ContentValues?, selection: String?, args: Array<out String>?): Int {
        updates++
        rows.getValue(ContentUris.parseId(uri)).putAll(values)
        return 1
    }
    override fun delete(uri: Uri, selection: String?, args: Array<out String>?): Int =
        if (rows.remove(ContentUris.parseId(uri)) != null) 1 else 0
    override fun query(uri: Uri, projection: Array<out String>?, selection: String?, args: Array<out String>?, sort: String?): Cursor {
        // The real one refuses a selection from an ordinary app.
        if (selection != null) throw SecurityException("Selection not allowed")
        return MatrixCursor(projection).apply {
            rows.forEach { (id, row) -> addRow(projection!!.map { if (it == "_id") id else row.get(it) }) }
        }
    }

    companion object {
        val rows = linkedMapOf<Long, ContentValues>()
        var nextId = 1L
        var updates = 0
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TvFeaturesTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val columns = TvContract.WatchNextPrograms.COLUMN_TITLE

    @Before
    fun setUp() {
        FakeTvProvider.rows.clear()
        FakeTvProvider.updates = 0
        Robolectric.buildContentProvider(FakeTvProvider::class.java).create(TvContract.AUTHORITY)
    }

    private fun titles() = FakeTvProvider.rows.values.map { it.getAsString(columns) }
    private val show = MediaCard("tv", 7, "The Bear", backdrop = "https://img/b.jpg", percent = 0.4, season = 2, episode = 3, positionSeconds = 600.0, durationSeconds = 1500.0)
    private val film = MediaCard("movie", 9, "Heat", poster = "https://img/p.jpg", percent = 0.1, positionSeconds = 60.0, durationSeconds = 9000.0)

    @Test
    fun theHomeScreenRowFollowsContinueWatching() = runBlocking {
        val row = WatchNextRow(context)
        row.sync("p1", listOf(show, film))
        assertEquals(listOf("The Bear", "Heat"), titles())
        val bear = FakeTvProvider.rows.values.first()
        assertEquals("2", bear.getAsString(TvContract.WatchNextPrograms.COLUMN_SEASON_DISPLAY_NUMBER))
        assertEquals(600_000, bear.getAsInteger(TvContract.WatchNextPrograms.COLUMN_LAST_PLAYBACK_POSITION_MILLIS))
        val intent = Intent.parseUri(bear.getAsString(TvContract.WatchNextPrograms.COLUMN_INTENT_URI), Intent.URI_INTENT_SCHEME)
        assertEquals(MainActivity::class.java.name, intent.component?.className)
        assertEquals(ResumeLink("p1", "tv", 7), intent.data.toResumeLink())

        row.sync("p1", listOf(show, film))
        assertEquals("nothing changed, so nothing is written", 0, FakeTvProvider.updates)
        row.sync("p1", listOf(show.copy(positionSeconds = 700.0), film.copy(percent = 0.97)))
        assertEquals("the finished film is gone", listOf("The Bear"), titles())
        assertEquals(1, FakeTvProvider.updates)
        row.sync("p2", listOf(film))
        assertEquals("another profile's titles replace them", listOf("Heat"), titles())
        row.clear()
        assertEquals(emptyList<String>(), titles())
    }

    @Test
    fun aTitleTakenOffTheHomeScreenOnlyReturnsAfterMoreIsWatched() = runBlocking {
        val row = WatchNextRow(context)
        row.sync("p1", listOf(show))
        FakeTvProvider.rows.values.first().put(TvContract.WatchNextPrograms.COLUMN_BROWSABLE, 0)
        row.sync("p1", listOf(show))
        assertEquals(0, FakeTvProvider.rows.values.single().getAsInteger(TvContract.WatchNextPrograms.COLUMN_BROWSABLE))
        row.sync("p1", listOf(show.copy(positionSeconds = 900.0)))
        assertEquals(1, FakeTvProvider.rows.values.single().getAsInteger(TvContract.WatchNextPrograms.COLUMN_BROWSABLE))
    }

    @Test
    fun onlyTheAppsOwnLinksAreFollowed() {
        assertNull(Uri.parse("https://example.com/p1/tv/7").toResumeLink())
        assertNull(Uri.parse("streammore://resume/p1/person/7").toResumeLink())
        assertNull(Uri.parse("streammore://resume/p1/tv/x").toResumeLink())
        assertNull(Uri.parse("streammore://resume/p1/tv").toResumeLink())
        assertNull(null.toResumeLink())
    }

    @Test
    fun aWatchedTitleMovesToTheFrontAndKeepsItsNameAndArtwork() {
        val cards = withContinueCard(listOf(film, show), MediaCard("tv", 7, "Episode name", percent = 0.6))
        assertEquals(listOf(7, 9), cards.map { it.tmdbId })
        assertEquals("The Bear", cards.first().title)
        assertEquals("https://img/b.jpg", cards.first().backdrop)
        assertEquals(0.6, cards.first().percent, 0.0)
    }

    @Test
    fun holdingSeeksFasterTheLongerItLasts() {
        val film = 7_200_000L
        assertEquals(10_000L, seekStepMs(0, film))
        assertEquals(30_000L, seekStepMs(1_500, film))
        assertEquals(60_000L, seekStepMs(4_000, film))
        assertEquals(120_000L, seekStepMs(9_000, film))
        assertEquals("a 20 minute episode is not skipped in a moment", 20_000L, seekStepMs(9_000, 1_200_000))

        val scrubber = SeekScrubber()
        var target = 0L
        // A remote repeating every 50 ms for eight seconds.
        for (t in 0L..8_000L step 50L) target = scrubber.press(1, t, 0L, 0L, film)!!
        assertTrue("eight seconds crosses a good part of a film: $target", target in 1_200_000L..3_600_000L)
        assertEquals(target, scrubber.release())
        assertNull(scrubber.release())
        assertNull("live TV cannot be seeked", scrubber.press(1, 0, 0, 0, 0))
        assertEquals(0L, scrubber.press(-1, 0, 0, 5_000, film))
    }

    @Test
    fun recentSearchesAreShortNewestFirstAndPerProfile() {
        assertEquals(listOf("heat", "Dune"), withRecentSearch(listOf("Dune", "Heat"), " heat "))
        assertEquals(listOf("Dune"), withRecentSearch(listOf("Dune"), "  "))
        assertEquals(RECENT_SEARCH_LIMIT, (1..20).fold(emptyList<String>()) { all, n -> withRecentSearch(all, "t$n") }.size)
        val store = RecentSearchStore(context)
        store.set("p1", listOf("Dune", "a \"quoted\" one"))
        assertEquals(listOf("Dune", "a \"quoted\" one"), RecentSearchStore(context).get("p1"))
        assertEquals(emptyList<String>(), store.get("p2"))
    }

    @Test
    fun remindersAreCheckedOnceTheirDateComes() {
        val today = LocalDate.of(2026, 12, 23)
        val due = Reminder("movie", 1, "Due", "2026-12-23")
        val later = Reminder("movie", 2, "Later", "2027-01-05")
        val unknown = Reminder("tv", 3, "Unknown")
        assertEquals(listOf(due, unknown), remindersToCheck(listOf(due, later, unknown), today))
        ReminderStore(context).set("p1", listOf(due, unknown))
        assertEquals(listOf(due, unknown), ReminderStore(context).get("p1"))
        val listed = listOf(
            MediaCard("movie", 2, "Later", reminded = false),
            MediaCard("movie", 4, "Set on another TV", reminded = true),
            MediaCard("movie", 5, "Not mentioned"),
        )
        assertEquals(listOf(due, Reminder("movie", 4, "Set on another TV")), mergeServerReminders(listOf(due, later), listed))
    }

    @Test
    fun askingStartsAfterThreeEpisodesInARow() {
        assertFalse(shouldAskStillWatching(2))
        assertTrue(shouldAskStillWatching(3))
    }

    @Test
    fun remindersAndSurpriseUseTheServersEndpoints() = runBlocking {
        val seen = mutableListOf<String>()
        var reminded = true // already set on another device
        val server = okhttpServer { method, path, body ->
            seen += "$method $path"
            if (path.startsWith("/api/random")) """{"item":{"mediaType":"movie","tmdbId":9,"title":"Heat"}}"""
            else {
                assertEquals("p1", JSONObject(body).getString("profileId"))
                reminded = !reminded
                """{"key":"movie:9","reminded":$reminded}"""
            }
        }
        server.use {
            val api = StreammoreApi(context, "http://127.0.0.1:${it.localPort}")
            assertEquals("Heat", api.random("p1").title)
            api.setReminder("p1", "movie", 9, wanted = true)
            assertTrue("it ends up on, although the server only flips it", reminded)
        }
        assertEquals(listOf("GET /api/random?profileId=p1", "POST /api/reminders", "POST /api/reminders"), seen)
    }
}

/** A loopback server that answers every request with JSON. */
private fun okhttpServer(answer: (method: String, path: String, body: String) -> String): java.net.ServerSocket {
    val server = java.net.ServerSocket(0)
    kotlin.concurrent.thread(isDaemon = true) {
        while (true) {
            val socket = try { server.accept() } catch (_: Exception) { return@thread }
            socket.use {
                val reader = it.getInputStream().bufferedReader()
                val (method, path) = (reader.readLine() ?: return@use).split(" ")
                var length = 0
                generateSequence { reader.readLine()?.takeIf(String::isNotEmpty) }.forEach { header ->
                    if (header.startsWith("content-length", true)) length = header.substringAfter(':').trim().toInt()
                }
                val body = CharArray(length).also { chars -> var n = 0; while (n < length) n += reader.read(chars, n, length - n) }
                val reply = answer(method, path, String(body)).toByteArray()
                it.getOutputStream().write("HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: ${reply.size}\r\nConnection: close\r\n\r\n".toByteArray() + reply)
            }
        }
    }
    return server
}
