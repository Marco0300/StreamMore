package com.marco.streammore.tv

/** How often holding a direction moves the target, however fast the remote repeats the key. */
internal const val SCRUB_STEP_INTERVAL_MS = 250L

/**
 * How far one step moves after the key has been held for [heldMs]. A tap is always 10
 * seconds. Holding grows the step, up to a sixtieth of the running time, so a short
 * episode does not fly past while a film can still be crossed quickly.
 */
internal fun seekStepMs(heldMs: Long, durationMs: Long): Long {
    val step = when {
        heldMs < 1_000L -> 10_000L
        heldMs < 3_000L -> 30_000L
        heldMs < 6_000L -> 60_000L
        else -> 120_000L
    }
    return step.coerceAtMost((durationMs / 60).coerceAtLeast(10_000L))
}

/**
 * Collects held key repeats into one target. The player only seeks when the key is let go,
 * because seeking on every repeat would make the stream rebuffer over and over.
 */
internal class SeekScrubber {
    private var target: Long? = null
    private var lastStepAt = 0L

    /** Returns the new target, or null when the stream cannot be seeked. */
    fun press(direction: Int, eventTimeMs: Long, downTimeMs: Long, positionMs: Long, durationMs: Long): Long? {
        if (durationMs <= 0L) return null
        val current = target
        if (current != null && eventTimeMs - lastStepAt < SCRUB_STEP_INTERVAL_MS) return current
        lastStepAt = eventTimeMs
        val step = seekStepMs(eventTimeMs - downTimeMs, durationMs)
        return ((current ?: positionMs) + direction * step).coerceIn(0L, durationMs).also { target = it }
    }

    /** The position to seek to, or null when nothing was pressed. */
    fun release(): Long? = target.also { target = null }
}
