package com.marco.streammore.tv

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.media.tv.TvContract.PreviewPrograms
import android.media.tv.TvContract.WatchNextPrograms
import android.media.tv.TvContract
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private const val WATCH_NEXT_LIMIT = 10
private const val RESUME_SCHEME = "streammore"
private const val RESUME_HOST = "resume"

/** What a tile on the TV's home screen asks the app to play. */
internal data class ResumeLink(val profileId: String, val mediaType: String, val tmdbId: Int) {
    fun toUri(): Uri = Uri.Builder().scheme(RESUME_SCHEME).authority(RESUME_HOST)
        .appendPath(profileId).appendPath(mediaType).appendPath(tmdbId.toString()).build()
}

internal fun Uri?.toResumeLink(): ResumeLink? {
    if (this == null || scheme != RESUME_SCHEME || host != RESUME_HOST) return null
    val (profileId, mediaType, id) = pathSegments.takeIf { it.size == 3 } ?: return null
    if (mediaType != "movie" && mediaType != "tv") return null
    return ResumeLink(profileId, mediaType, id.toIntOrNull()?.takeIf { it > 0 } ?: return null)
}

/** The titles worth offering: started and not finished, or a series with a next episode waiting. */
internal fun watchNextCards(cards: List<MediaCard>): List<MediaCard> =
    cards.filter { it.percent < 0.95 && (it.percent > 0.0 || it.mediaType == "tv") }
        .distinctBy { "${it.mediaType}:${it.tmdbId}" }
        .take(WATCH_NEXT_LIMIT)

/** The Continue Watching list with one title moved to the front, keeping what the update does not know. */
internal fun withContinueCard(cards: List<MediaCard>, card: MediaCard): List<MediaCard> {
    val old = cards.firstOrNull { it.mediaType == card.mediaType && it.tmdbId == card.tmdbId }
    val merged = card.copy(
        title = old?.title ?: card.title,
        poster = card.poster ?: old?.poster,
        backdrop = card.backdrop ?: old?.backdrop,
    )
    return listOf(merged) + cards.filterNot { it === old }
}

/** Keeps the "Continue watching" row on the Android TV home screen the same as the app's own. */
internal class WatchNextRow(private val context: Context) {
    private val mutex = Mutex()
    private val resolver get() = context.contentResolver

    private data class Existing(
        val id: Long,
        val key: String,
        val season: String?,
        val episode: String?,
        val positionMs: Long,
        val removedByViewer: Boolean,
    )

    suspend fun clear() = sync("", emptyList())

    suspend fun sync(profileId: String, cards: List<MediaCard>) = withContext(Dispatchers.IO) {
        mutex.withLock {
            // Some devices, Fire TV among them, have no such row.
            runCatching { replaceRows(profileId, watchNextCards(cards)) }
                .onFailure { Log.w("StreammoreWatchNext", "home screen row not updated", it) }
            Unit
        }
    }

    private fun replaceRows(profileId: String, cards: List<MediaCard>) {
        val existing = existingRows()
        val wanted = cards.associateBy { ResumeLink(profileId, it.mediaType, it.tmdbId).toUri().toString() }
        val now = System.currentTimeMillis()
        val seen = mutableSetOf<String>()
        existing.forEach { row ->
            // A duplicate is dropped as well as a title that is finished or belongs to another profile.
            if (row.key !in wanted || !seen.add(row.key)) {
                resolver.delete(TvContract.buildWatchNextProgramUri(row.id), null, null)
            }
        }
        wanted.entries.forEachIndexed { index, (key, card) ->
            val values = values(key, card, card.updatedAtMs ?: (now - index * 1_000L))
            val row = existing.firstOrNull { it.key == key }
            if (row == null) {
                resolver.insert(WatchNextPrograms.CONTENT_URI, values)
                return@forEachIndexed
            }
            val changed = row.positionMs != card.positionMs() ||
                row.season != card.season?.toString() || row.episode != card.episode?.toString()
            when {
                !changed -> Unit
                // Taken off the home screen by the viewer: it only comes back because they watched more.
                row.removedByViewer -> {
                    resolver.delete(TvContract.buildWatchNextProgramUri(row.id), null, null)
                    resolver.insert(WatchNextPrograms.CONTENT_URI, values)
                }
                else -> resolver.update(TvContract.buildWatchNextProgramUri(row.id), values, null, null)
            }
        }
    }

    private fun existingRows(): List<Existing> {
        val columns = arrayOf(
            WatchNextPrograms._ID,
            WatchNextPrograms.COLUMN_INTERNAL_PROVIDER_ID,
            WatchNextPrograms.COLUMN_SEASON_DISPLAY_NUMBER,
            WatchNextPrograms.COLUMN_EPISODE_DISPLAY_NUMBER,
            WatchNextPrograms.COLUMN_LAST_PLAYBACK_POSITION_MILLIS,
            WatchNextPrograms.COLUMN_BROWSABLE,
        )
        // The TV only ever returns this app's own rows here.
        return resolver.query(WatchNextPrograms.CONTENT_URI, columns, null, null, null)?.use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(
                        Existing(
                            id = cursor.getLong(0),
                            key = cursor.getString(1).orEmpty(),
                            season = cursor.getString(2),
                            episode = cursor.getString(3),
                            positionMs = cursor.getLong(4),
                            removedByViewer = !cursor.isNull(5) && cursor.getInt(5) == 0,
                        ),
                    )
                }
            }
        }.orEmpty()
    }

    private fun values(key: String, card: MediaCard, engagedAtMs: Long) = ContentValues().apply {
        val series = card.mediaType == "tv"
        put(WatchNextPrograms.COLUMN_TYPE, if (series) PreviewPrograms.TYPE_TV_EPISODE else PreviewPrograms.TYPE_MOVIE)
        put(
            WatchNextPrograms.COLUMN_WATCH_NEXT_TYPE,
            if (card.percent > 0.0) WatchNextPrograms.WATCH_NEXT_TYPE_CONTINUE else WatchNextPrograms.WATCH_NEXT_TYPE_NEXT,
        )
        put(WatchNextPrograms.COLUMN_LAST_ENGAGEMENT_TIME_UTC_MILLIS, engagedAtMs)
        put(WatchNextPrograms.COLUMN_TITLE, card.title)
        put(WatchNextPrograms.COLUMN_EPISODE_TITLE, card.episodeTitle)
        put(WatchNextPrograms.COLUMN_SEASON_DISPLAY_NUMBER, card.season?.toString())
        put(WatchNextPrograms.COLUMN_EPISODE_DISPLAY_NUMBER, card.episode?.toString())
        put(WatchNextPrograms.COLUMN_LAST_PLAYBACK_POSITION_MILLIS, card.positionMs().toInt())
        put(WatchNextPrograms.COLUMN_DURATION_MILLIS, ((card.durationSeconds ?: 0.0) * 1000).toInt())
        put(WatchNextPrograms.COLUMN_POSTER_ART_URI, card.backdrop ?: card.poster)
        put(
            WatchNextPrograms.COLUMN_POSTER_ART_ASPECT_RATIO,
            if (card.backdrop != null) PreviewPrograms.ASPECT_RATIO_16_9 else PreviewPrograms.ASPECT_RATIO_2_3,
        )
        put(WatchNextPrograms.COLUMN_INTERNAL_PROVIDER_ID, key)
        put(
            WatchNextPrograms.COLUMN_INTENT_URI,
            Intent(Intent.ACTION_VIEW, Uri.parse(key)).setClass(context, MainActivity::class.java).toUri(Intent.URI_INTENT_SCHEME),
        )
    }

    private fun MediaCard.positionMs(): Long = ((positionSeconds ?: 0.0) * 1000).toLong()
}
