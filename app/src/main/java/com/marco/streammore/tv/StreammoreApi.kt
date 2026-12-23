package com.marco.streammore.tv

import android.content.Context
import android.util.Log
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.URL
import java.util.concurrent.TimeUnit

class ApiException(val status: Int, message: String) : Exception(message)

class StreammoreApi(
    context: Context,
    private val baseUrl: String = BuildConfig.STREAMMORE_BASE_URL,
) {
    private val sessionPrefs = context.applicationContext.getSharedPreferences("streammore_session", Context.MODE_PRIVATE)
    private var cookie: String? = sessionPrefs.getString("cookie", null)

    // OkHttp, not HttpURLConnection: saving a profile's preferred source needs PATCH,
    // which java.net.HttpURLConnection refuses outright ("Invalid HTTP method").
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .retryOnConnectionFailure(false)
        .build()

    /** The stored session cookie, so ExoPlayer can authenticate media requests. */
    fun sessionCookie(): String? = cookie

    suspend fun me(): JSONObject = get("/api/auth/me")

    suspend fun login(email: String, password: String): JSONObject =
        post("/api/auth/login", JSONObject().apply {
            put("email", email)
            put("password", password)
        })

    suspend fun startDeviceLogin(): DeviceLoginCode {
        val body = post("/api/auth/device/start", JSONObject())
        return DeviceLoginCode(body.getString("userCode"), body.getString("deviceCode"),
            body.optInt("expiresIn", 600), body.optInt("interval", 5))
    }

    suspend fun pollDeviceLogin(deviceCode: String): JSONObject? {
        val body = post("/api/auth/device/token", JSONObject().put("deviceCode", deviceCode))
        return when (body.optString("status")) {
            "pending" -> null
            "approved" -> body
            else -> throw ApiException(-1, "Sign-in didn't finish. Get a new code.")
        }
    }

    suspend fun cancelDeviceLogin(deviceCode: String) {
        post("/api/auth/device/cancel", JSONObject().put("deviceCode", deviceCode))
    }

    suspend fun profiles(): List<Profile> = profilesPayload().profiles

    /** The profile list plus the streaming backends this deployment advertises. */
    suspend fun profilesPayload(): ProfilesPayload = withContext(Dispatchers.IO) {
        get("/api/profiles").toProfilesPayload()
    }

    suspend fun home(profileId: String): HomeData = withContext(Dispatchers.IO) {
        val body = get("/api/home?profileId=${enc(profileId)}")
        HomeData(
            rows = parseRows(body.optJSONArray("rows") ?: JSONArray()),
            billboard = body.optJSONObject("billboard")?.toBillboard(),
            // Autoplay previews are a per-profile preference, on by default.
            autoplayPreviews = body.optJSONObject("prefs")?.optBoolean("autoplayPreviews", true) ?: true,
        )
    }

    suspend fun detail(mediaType: String, tmdbId: Int, profileId: String): TitleDetail =
        withContext(Dispatchers.IO) {
            val body = get("/api/title/$mediaType/$tmdbId?profileId=${enc(profileId)}")
            val seasonsJson = body.optJSONArray("seasons") ?: JSONArray()
            val castJson = body.optJSONArray("cast") ?: JSONArray()
            val progressJson = body.optJSONObject("progress")
            val resume = progressJson?.toResumePoint()
            val marker = body.optJSONObject("marker")
            TitleDetail(
                mediaType = body.optString("mediaType", mediaType),
                tmdbId = body.optInt("tmdbId", tmdbId),
                title = body.optString("title", "Untitled"),
                overview = body.optString("overview", ""),
                backdrop = body.stringOrNull("backdrop"),
                poster = body.stringOrNull("poster"),
                year = body.stringOrNull("year"),
                rating = if (body.has("rating") && !body.isNull("rating")) body.optDouble("rating") else null,
                runtime = if (body.has("runtime") && !body.isNull("runtime")) body.optInt("runtime") else null,
                tagline = body.stringOrNull("tagline"),
                inMyList = body.optBoolean("inMyList", false),
                myRating = body.stringOrNull("myRating"),
                progress = progressJson?.optDouble("percent", 0.0) ?: 0.0,
                resumePositionMs = progressJson?.let { progress ->
                    resumablePositionMs(
                        progress.doubleOrNull("position"),
                        progress.doubleOrNull("duration"),
                        progress.doubleOrNull("percent"),
                    )
                },
                resumeSeason = resume?.season,
                resumeEpisode = resume?.episode,
                resumeNext = progressJson?.let { progress ->
                    val percent = progress.doubleOrNull("percent")
                        ?: progressFraction(progress.doubleOrNull("position"), progress.doubleOrNull("duration"))
                    percent >= 0.95 && progress.optJSONObject("upNext")?.toResumePoint() != null
                } ?: false,
                releaseDate = body.stringOrNull("releaseDate"),
                introEndSeconds = marker?.doubleOrNull("introEnd")?.toLong(),
                recapEndSeconds = marker?.doubleOrNull("recapEnd")?.toLong(),
                genres = body.toGenreNames(),
                seasons = List(seasonsJson.length()) {
                    val s = seasonsJson.getJSONObject(it)
                    Season(s.optInt("seasonNumber"), s.optString("name"), s.optInt("episodeCount"))
                },
                cast = List(castJson.length()) { castJson.getJSONObject(it).toPerson() },
                                collection = body.optJSONObject("collection")?.toCollection(),
                            )
        }

    suspend fun season(tmdbId: Int, season: Int, profileId: String): List<Episode> =
        withContext(Dispatchers.IO) {
            val body = get("/api/title/tv/$tmdbId/season/$season?profileId=${enc(profileId)}")
            val episodes = body.optJSONArray("episodes") ?: JSONArray()
            List(episodes.length()) {
                val e = episodes.getJSONObject(it)
                val progress = e.optJSONObject("progress")
                val fraction = progressFraction(progress?.doubleOrNull("position"), progress?.doubleOrNull("duration"))
                Episode(
                    number = e.optInt("number"),
                    name = e.optString("name", "Episode ${it + 1}"),
                    overview = e.stringOrNull("overview"),
                    still = e.stringOrNull("still"),
                    airDate = e.stringOrNull("airDate"),
                    progress = fraction,
                    watched = isWatchedProgress(fraction),
                    positionMs = resumablePositionMs(
                        progress?.doubleOrNull("position"),
                        progress?.doubleOrNull("duration"),
                        fraction,
                    ) ?: 0L,
                    // The season route has always sent a per-episode runtime (the
                    // browser renders it as "43m"); the finish time needs it too.
                    runtime = e.intOrNull("runtime"),
                )
            }
        }

    /**
     * Resolve a title's trailer to a directly playable URL.
     *
     * TMDB only ever supplies a YouTube key, which the backend resolves. A WebView
     * YouTube embed renders as a blank surface on Android TV and never starts, so
     * the trailer is played natively instead.
     */
    suspend fun trailerPlayback(mediaType: String, tmdbId: Int): TrailerPlayback? = withContext(Dispatchers.IO) {
        val body = get("/api/trailer/$mediaType/$tmdbId?audio=1")
        body.stringOrNull("url")?.takeIf { it.isNotBlank() }?.let { video ->
            TrailerPlayback(video, body.stringOrNull("audioUrl")?.takeIf { it.isNotBlank() })
        }
    }

    suspend fun trailer(mediaType: String, tmdbId: Int, withAudio: Boolean = false): String? = withContext(Dispatchers.IO) {
        val suffix = if (withAudio) "?audio=1" else ""
        val body = get("/api/trailer/$mediaType/$tmdbId$suffix")
        body.stringOrNull("url")?.takeIf { it.isNotBlank() }
    }

    suspend fun streams(mediaType: String, tmdbId: Int, profileId: String, playbackId: String? = null, season: Int? = null, episode: Int? = null): List<StreamSource> =
        resolveStreams(mediaType, tmdbId, profileId, playbackId, season, episode).sources

    /**
     * /api/streams answers HTTP 200 even when nothing could be resolved, and it
     * names the reason ("all-accounts-at-capacity", "not-indexed", …) in the body.
     * Keeping that reason lets the player tell the viewer what to do instead of
     * showing an empty source list with no explanation.
     */
    suspend fun resolveStreams(mediaType: String, tmdbId: Int, profileId: String, playbackId: String? = null, season: Int? = null, episode: Int? = null): StreamResolution =
        withContext(Dispatchers.IO) {
            val params = buildString {
                append("mediaType=${enc(mediaType)}&tmdbId=$tmdbId&profileId=${enc(profileId)}")
                playbackId?.let { append("&playbackId=${enc(it)}") }
                if (season != null) append("&season=$season")
                if (episode != null) append("&episode=$episode")
            }
            val body = get("/api/streams?$params")
            val values = body.optJSONArray("streams") ?: JSONArray()
            StreamResolution(
                sources = List(values.length()) {
                    val s = values.getJSONObject(it)
                    StreamSource(
                        name = s.optString("name", "Source ${it + 1}"),
                        quality = s.optString("quality", "Auto"),
                        url = s.optString("url"),
                        backend = s.optString("backend").takeIf { it.isNotBlank() },
                        nativeUrl = s.optString("nativeUrl").takeIf { it.isNotBlank() },
                        sourceExtension = s.optString("sourceExtension").takeIf { it.isNotBlank() },
                    )
                },
                reason = body.optString("reason").takeIf { it.isNotBlank() && it != "null" },
            )
        }

    suspend fun saveProgress(
        profileId: String,
        mediaType: String,
        tmdbId: Int,
        title: String,
        position: Long,
        duration: Long,
        season: Int? = null,
        episode: Int? = null,
        upNext: NextEpisodeInfo? = null,
        poster: String? = null,
        backdrop: String? = null,
        year: String? = null,
        playbackId: String? = null,
    ) = withContext(Dispatchers.IO) {
        post("/api/progress", JSONObject().apply {
            put("profileId", profileId)
            put("mediaType", mediaType)
            playbackId?.let { put("playbackId", it) }
            put("tmdbId", tmdbId)
            put("title", title)
            poster?.let { put("poster", it) }
            backdrop?.let { put("backdrop", it) }
            year?.let { put("year", it) }
            put("position", position / 1000.0)
            put("duration", duration / 1000.0)
            season?.let { put("season", it) }
            episode?.let { put("episode", it) }
            upNext?.let { next ->
                put("upNext", JSONObject().apply {
                    put("season", next.season)
                    put("episode", next.episode)
                    put("title", next.title)
                })
            }
        })
    }

    /**
     * The backend has no "watched" flag, so a movie is marked by writing a finished
     * position. The write also registers a live "watching" entry, which is cleared
     * straight away so the admin view does not show a phantom viewer.
     */
    suspend fun markWatched(profileId: String, card: MediaCard) {
        val playbackId = "mark-${System.currentTimeMillis()}-${card.tmdbId}"
        saveProgress(
            profileId = profileId,
            mediaType = card.mediaType,
            tmdbId = card.tmdbId,
            title = card.title,
            position = MARKED_WATCHED_MS,
            duration = MARKED_WATCHED_MS,
            poster = card.poster,
            backdrop = card.backdrop,
            year = card.year,
            playbackId = playbackId,
        )
        runCatching { clearWatching(profileId, playbackId) }
    }

    /**
     * Asks Ownstream (through Streammore, which holds its token) to delete its copy of an
     * episode and fetch it again. Returns the job id to follow.
     */
    suspend fun recacheEpisode(profileId: String, tmdbId: Int, season: Int, episode: Int): String {
        val body = JSONObject()
            .put("profileId", profileId)
            .put("kind", "tv")
            .put("tmdb", tmdbId)
            .put("season", season)
            .put("episode", episode)
        return post("/api/ownstream/recache", body).stringOrNull("job")
            ?: throw IllegalStateException("The server did not start a recache.")
    }

    internal suspend fun recacheJob(job: String): RecacheStatus = get("/api/ownstream/jobs/${enc(job)}").toRecacheStatus(job)

    suspend fun removeProgress(profileId: String, mediaType: String, tmdbId: Int): Boolean = withContext(Dispatchers.IO) {
        val params = "profileId=${enc(profileId)}&mediaType=${enc(mediaType)}&tmdbId=$tmdbId"
        delete("/api/progress?$params").optBoolean("ok", false)
    }
    suspend fun browse(mediaType: String, profileId: String, page: Int = 1): BrowsePage =
        withContext(Dispatchers.IO) {
            val body = get("/api/browse/$mediaType?profileId=${enc(profileId)}&page=$page")
            body.toBrowsePage()
        }

    suspend fun genre(mediaType: String, genreId: Int, profileId: String, page: Int = 1): BrowsePage =
        withContext(Dispatchers.IO) {
            val body = get("/api/genre/$mediaType/$genreId?profileId=${enc(profileId)}&page=$page")
            body.toBrowsePage()
        }

    suspend fun genres(profileId: String): Map<String, List<GenreOption>> = withContext(Dispatchers.IO) {
        val body = get("/api/genres?profileId=${enc(profileId)}")
        mapOf("movie" to body.toGenreOptions("movie"), "tv" to body.toGenreOptions("tv"))
    }

    suspend fun search(query: String, profileId: String): List<MediaCard> = withContext(Dispatchers.IO) {
        val body = get("/api/search?q=${enc(query)}&profileId=${enc(profileId)}")
        val values = body.optJSONArray("results") ?: JSONArray()
        List(values.length()) { values.getJSONObject(it).toMediaCard() }
    }

    suspend fun myList(profileId: String): List<MediaCard> = withContext(Dispatchers.IO) {
        val body = get("/api/list?profileId=${enc(profileId)}")
        val values = body.optJSONArray("items") ?: JSONArray()
        List(values.length()) { values.getJSONObject(it).toMediaCard() }
    }

    suspend fun toggleList(profileId: String, card: MediaCard): Boolean = withContext(Dispatchers.IO) {
        val body = post("/api/list", JSONObject().apply {
            put("profileId", profileId)
            put("item", JSONObject().apply {
                put("mediaType", card.mediaType)
                put("tmdbId", card.tmdbId)
                put("title", card.title)
                card.poster?.let { put("poster", it) }
                card.backdrop?.let { put("backdrop", it) }
                card.year?.let { put("year", it) }
            })
        })
        body.optBoolean("added", false)
    }

    suspend fun rate(profileId: String, mediaType: String, tmdbId: Int, value: String?): String? = withContext(Dispatchers.IO) {
        val body = post("/api/rating", JSONObject().apply {
            put("profileId", profileId)
            put("mediaType", mediaType)
            put("tmdbId", tmdbId)
            if (value == null) put("value", JSONObject.NULL) else put("value", value)
        })
        if (body.isNull("rating")) null else body.stringOrNull("rating")
    }

    /** One title this profile can start now, picked by the server from what it has started, listed or might like. */
    suspend fun random(profileId: String): MediaCard = withContext(Dispatchers.IO) {
        get("/api/random?profileId=${enc(profileId)}").getJSONObject("item").toMediaCard()
    }

    /**
     * Sets or clears a release reminder. The server can only flip it, so when the answer is
     * not what was asked for (it was already changed on another device) it is flipped back.
     */
    suspend fun setReminder(profileId: String, mediaType: String, tmdbId: Int, wanted: Boolean) {
        val body = JSONObject().put("profileId", profileId).put("mediaType", mediaType).put("tmdbId", tmdbId)
        if (post("/api/reminders", body).optBoolean("reminded") != wanted) post("/api/reminders", body)
    }

    /** Add a profile to the signed-in account; the server answers with the new profile. */
    suspend fun createProfile(name: String, avatar: String, kids: Boolean): Profile = withContext(Dispatchers.IO) {
        post("/api/profiles", JSONObject().apply {
            put("name", name)
            put("avatar", avatar)
            put("kids", kids)
        }).toProfile()
    }

    suspend fun unlockProfile(profileId: String, pin: String): Boolean = withContext(Dispatchers.IO) {
        post("/api/profiles/${enc(profileId)}/unlock", JSONObject().apply { put("pin", pin) })
        true
    }

    /**
     * Save this profile's preferred streaming backend. The server answers with the
     * whole updated profile, so the value is read back from the response: it
     * normalises an unknown key to "auto" rather than rejecting the request.
     */
    suspend fun updatePreferredSource(profileId: String, source: String): String = withContext(Dispatchers.IO) {
        patch("/api/profiles/${enc(profileId)}", JSONObject().apply {
            put("prefs", JSONObject().apply { put("source", source) })
        }).toPreferredSource()
    }

    suspend fun subtitles(mediaType: String, tmdbId: Int, season: Int? = null, episode: Int? = null): List<SubtitleTrack> = withContext(Dispatchers.IO) {
        val params = buildString {
            append("mediaType=${enc(mediaType)}&tmdbId=$tmdbId")
            if (season != null) append("&season=$season")
            if (episode != null) append("&episode=$episode")
        }
        val body = get("/api/subtitles?$params")
        val values = body.optJSONArray("subtitles") ?: body.optJSONArray("tracks") ?: JSONArray()
        List(values.length()) {
            val item = values.getJSONObject(it)
            SubtitleTrack(
                label = item.optString("label", "Subtitle"),
                language = item.optString("language", "eng"),
                url = absoluteUrl(item.optString("url")),
            )
        }
    }

    suspend fun newHot(profileId: String): List<HomeRow> = withContext(Dispatchers.IO) {
            val body = get("/api/new-hot?profileId=${enc(profileId)}")
            parseRows(body.optJSONArray("rows") ?: JSONArray())
        }

        // ── Upcoming air dates ───────────────────────────────────────────────────

        suspend fun calendar(profileId: String): CalendarData = withContext(Dispatchers.IO) {
            get("/api/calendar?profileId=${enc(profileId)}").toCalendarData()
        }

        // ── Live TV favourites (per profile) ─────────────────────────────────────

        suspend fun liveFavourites(profileId: String): List<String> = withContext(Dispatchers.IO) {
            get("/api/livetv/favourites?profileId=${enc(profileId)}").toChannelIds()
        }

        suspend fun addLiveFavourite(profileId: String, channelId: String): List<String> = withContext(Dispatchers.IO) {
            post("/api/livetv/favourites", JSONObject().apply {
                put("profileId", profileId)
                put("channelId", channelId)
            }).toChannelIds()
        }

        suspend fun removeLiveFavourite(profileId: String, channelId: String): List<String> = withContext(Dispatchers.IO) {
            delete("/api/livetv/favourites/${enc(channelId)}?profileId=${enc(profileId)}").toChannelIds()
        }

        // ── Person pages ─────────────────────────────────────────────────────────

        suspend fun person(personId: Int, profileId: String): PersonDetail = withContext(Dispatchers.IO) {
            get("/api/person/$personId?profileId=${enc(profileId)}").toPersonDetail()
        }

    suspend fun liveChannels(profileId: String): List<LiveChannel> = withContext(Dispatchers.IO) {
        val body = get("/api/livetv/channels?profileId=${enc(profileId)}")
        val values = body.optJSONArray("channels") ?: JSONArray()
        List(values.length()) {
            val item = values.getJSONObject(it)
            LiveChannel(
                id = item.optString("id"),
                channelId = item.optString("channelId", item.optString("id").substringAfterLast(':')),
                name = item.optString("name", "Channel"),
                genre = item.optString("genre", "Entertainment"),
                country = item.optString("country", "International"),
                nowPlaying = item.optJSONObject("nowPlaying")?.toLiveProgram(),
                nextPlaying = item.optJSONObject("nextPlaying")?.toLiveProgram(),
            )
        }
    }

    suspend fun liveSchedule(): LiveSchedule = withContext(Dispatchers.IO) {
        val body = get("/api/livetv/schedule?live=1")
        val categories = body.optJSONArray("categories") ?: JSONArray()
        LiveSchedule(
            available = body.optBoolean("available", categories.length() > 0),
            reason = body.stringOrNull("reason"),
            categories = List(categories.length()) { categoryIndex ->
                val category = categories.getJSONObject(categoryIndex)
                val events = category.optJSONArray("events") ?: JSONArray()
                LiveEventCategory(
                    name = category.optString("name", "Events"),
                    icon = category.optString("icon", "📺"),
                    events = List(events.length()) { eventIndex ->
                        val event = events.getJSONObject(eventIndex)
                        val eventChannels = event.optJSONArray("channels") ?: JSONArray()
                        LiveEvent(
                            id = event.optString("id", "$categoryIndex-$eventIndex"),
                            time = event.stringOrNull("time"),
                            localTime = event.stringOrNull("localTime"),
                            title = event.optString("title", "Live event"),
                            isLive = event.optBoolean("isLive", false),
                            channelIds = List(eventChannels.length()) { channelIndex ->
                                eventChannels.getJSONObject(channelIndex).optString("channelId")
                            }.filter { it.isNotBlank() },
                        )
                    },
                )
            },
        )
    }

    suspend fun liveHeartbeat(profileId: String, channelId: String, title: String, channelMeta: String, playbackId: String) {
        post("/api/watching", JSONObject().apply {
            put("profileId", profileId)
            put("mediaType", "live")
            put("channelId", channelId)
            put("title", title)
            put("channelMeta", channelMeta)
            put("playbackId", playbackId)
            put("client", "Streammore TV")
        })
    }

    suspend fun clearWatching(profileId: String, playbackId: String) {
        request("DELETE", "/api/watching?profileId=${enc(profileId)}&playbackId=${enc(playbackId)}", null)
    }

    suspend fun liveStreams(channelId: String, profileId: String? = null, playbackId: String? = null): List<StreamSource> = withContext(Dispatchers.IO) {
        val suffix = listOfNotNull(
            profileId?.let { "profileId=${enc(it)}" },
            playbackId?.let { "playbackId=${enc(it)}" },
        ).joinToString("&").takeIf { it.isNotEmpty() }?.let { "?$it" } ?: ""
        val body = get("/api/livetv/stream/${enc(channelId)}$suffix")
        val values = body.optJSONArray("streams") ?: JSONArray()
        List(values.length()) {
            val item = values.getJSONObject(it)
            StreamSource(item.optString("name", "Live"), item.optString("quality", "Live"), item.optString("url"))
        }
    }

    private fun parseRows(rows: JSONArray): List<HomeRow> = List(rows.length()) { index ->
        val row = rows.getJSONObject(index)
        val values = row.optJSONArray("items") ?: JSONArray()
        HomeRow(
            id = row.optString("id"),
            title = row.optString("title"),
            items = List(values.length()) { values.getJSONObject(it).toMediaCard() },
        )
    }

    private suspend fun get(path: String): JSONObject = request("GET", path, null)

    private suspend fun post(path: String, body: JSONObject): JSONObject = request("POST", path, body)

    private suspend fun patch(path: String, body: JSONObject): JSONObject = request("PATCH", path, body)

    private suspend fun delete(path: String): JSONObject = request("DELETE", path, null)

    private suspend fun request(method: String, path: String, body: JSONObject?): JSONObject = withContext(Dispatchers.IO) {
        val endpoint = baseUrl.trimEnd('/') + path
        val url = URL(endpoint)
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .header("User-Agent", "Streammore-TV/${BuildConfig.VERSION_NAME}")
            .apply { cookie?.let { header("Cookie", it) } }
            .method(method, body?.toString()?.toRequestBody(JsonMediaType))
            .build()
        try {
            client.newCall(request).execute().use { response ->
                Log.d(TAG, "$method $path -> HTTP ${response.code}")
                val text = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val message = runCatching { JSONObject(text).optString("error", text) }.getOrDefault(text)
                    throw ApiException(response.code, message)
                }
                val result = runCatching { JSONObject(text) }.getOrElse {
                    throw ApiException(response.code, "Streammore sent an unexpected reply. Try again in a minute.")
                }
                // A late response after Back must not resurrect a cancelled sign-in.
                currentCoroutineContext().ensureActive()
                response.headers("Set-Cookie").firstOrNull()?.let { setCookie ->
                    cookie = setCookie.substringBefore(';')
                    sessionPrefs.edit().putString("cookie", cookie).apply()
                }
                result
            }
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (api: ApiException) {
            throw api
        } catch (failure: IOException) {
            Log.e(TAG, "$method $endpoint failed", failure)
            throw ApiException(-1, "Can't reach Streammore. Check the TV's internet connection.")
        }
    }

    private companion object {
        const val TAG = "StreammoreApi"
        /** Two hours: any positive duration reads as 100% watched. */
        const val MARKED_WATCHED_MS = 7_200_000L
        /** Every route expects a UTF-8 JSON object as its request body. */
        val JsonMediaType = "application/json".toMediaType()
    }

    private fun enc(value: String): String = java.net.URLEncoder.encode(value, Charsets.UTF_8.name())

    /**
     * The backend hands back same-origin paths such as `/api/subtitles/file?subId=...`.
     * A browser resolves those against the page; ExoPlayer cannot, and fails with
     * `FileNotFoundException: /api/subtitles/file: open failed: ENOENT`.
     */
    private fun absoluteUrl(url: String): String = when {
        url.isBlank() -> url
        url.startsWith("http://") || url.startsWith("https://") -> url
        url.startsWith("/") -> baseUrl.trimEnd('/') + url
        else -> baseUrl.trimEnd('/') + "/" + url
    }
}
