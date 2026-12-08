package com.marco.streammore.mobile

// Same rules as the TV app's PlaybackRecovery.kt, kept as plain functions so they
// stay unit-testable without an Android runtime.

/** How long an ordinary source gets to start playing before the next one takes over. */
internal const val PLAYBACK_START_TIMEOUT_MS = 10_000L

/**
 * True when the source in use has had its chance: the start window has passed and it
 * is still not playing. A paused player is the viewer's choice, and with no source
 * after this one there is nowhere to go, so neither switches.
 */
internal fun shouldTryNextSource(
    elapsedMs: Long,
    hasStartedPlayback: Boolean,
    userPaused: Boolean,
    hasNextSource: Boolean,
    timeoutMs: Long = PLAYBACK_START_TIMEOUT_MS,
): Boolean = hasNextSource && !hasStartedPlayback && !userPaused && elapsedMs >= timeoutMs

/** Resume the fallback source from wherever got further: the failed player or the saved point. */
internal fun resumePositionForFallback(playerPositionMs: Long, initialPositionMs: Long?): Long =
    maxOf(playerPositionMs.coerceAtLeast(0L), initialPositionMs?.coerceAtLeast(0L) ?: 0L)

/**
 * The source after the one playing, in the server's order. Null on the last one, so the
 * chain never loops back onto a source that already failed, and null when the playing
 * URL is not in the list (Live TV, trailers).
 */
internal fun nextSourceAfter(sources: List<StreamSource>, currentUrl: String): StreamSource? {
    val index = sources.indexOfFirst { it.tvUrl() == currentUrl }
    if (index < 0) return null
    return sources.getOrNull(index + 1)
}

// ── Ownstream titles that are not cached yet ─────────────────────────────────
//
// Streammore holds the first master.m3u8 request open while Ownstream fetches the
// title: up to 75 seconds. The URL is the only signal that a source is Ownstream.

private const val OWNSTREAM_PROXY_MARKER = "/api/proxy/ownstream/"

internal const val OWNSTREAM_START_TIMEOUT_MS = 100_000L
internal const val OWNSTREAM_CONNECT_TIMEOUT_MS = 20_000
/** Longer than the proxy's 75 second hold, or ExoPlayer gives up on a healthy request. */
internal const val OWNSTREAM_READ_TIMEOUT_MS = 90_000

/** A cached title answers in a second or two; the clip only appears past this. */
internal const val PREPARING_VIDEO_DELAY_MS = 1_500L

internal fun isOwnstreamUrl(url: String): Boolean = url.contains(OWNSTREAM_PROXY_MARKER)

internal fun playbackStartTimeoutMs(url: String): Long =
    if (isOwnstreamUrl(url)) OWNSTREAM_START_TIMEOUT_MS else PLAYBACK_START_TIMEOUT_MS

internal fun shouldShowPreparingVideo(
    url: String,
    hasStartedPlayback: Boolean,
    failed: Boolean,
    waitedMs: Long,
): Boolean = isOwnstreamUrl(url) && !hasStartedPlayback && !failed && waitedMs >= PREPARING_VIDEO_DELAY_MS
