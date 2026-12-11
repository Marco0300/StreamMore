package com.marco.streammore.tv

import android.content.Context
import androidx.compose.runtime.mutableStateMapOf
import org.json.JSONObject

/**
 * "Hold OK on an episode to recache it": Ownstream deletes its stored copy and fetches
 * it again. The progress and the Ready tag belong to the profile that asked, on this
 * device, so they are kept here rather than on the server's title data.
 */
internal enum class RecacheState { Running, Ready, Failed }

internal data class RecacheStatus(
    val job: String,
    val state: RecacheState,
    /** 0..100 while fetching; null while Ownstream is still resolving or packaging. */
    val percent: Int? = null,
    val etaSeconds: Long? = null,
    val stage: String? = null,
)

/** Ownstream job states: resolving, fetching, packaging, then ready, failed or cancelled. */
internal fun recacheStateOf(ownstreamState: String?): RecacheState = when (ownstreamState?.lowercase()) {
    "ready" -> RecacheState.Ready
    "failed", "cancelled", "canceled" -> RecacheState.Failed
    else -> RecacheState.Running
}

/** The job object from /v1/jobs/:id, as Streammore relays it. */
internal fun JSONObject.toRecacheStatus(job: String): RecacheStatus {
    val state = recacheStateOf(stringOrNull("state"))
    val transfer = optJSONObject("transfer")
    // transfer.pct is 0..100. The job's own progress is used when there is no transfer
    // yet, and read as a fraction when it is 1 or less.
    val percent = (transfer?.doubleOrNull("pct") ?: doubleOrNull("progress")?.let { if (it <= 1.0) it * 100 else it })
        ?.toInt()?.coerceIn(0, 100)
    return RecacheStatus(
        job = job,
        state = state,
        percent = if (state == RecacheState.Running) percent else null,
        etaSeconds = transfer?.doubleOrNull("etaSec")?.toLong()?.takeIf { it >= 0 },
        stage = stringOrNull("state"),
    )
}

/** The words under an episode's title while it is recached, or after. */
internal fun recacheLabel(status: RecacheStatus): String = when (status.state) {
    RecacheState.Ready -> "Ready to watch"
    RecacheState.Failed -> "Recache failed. Hold OK to try again."
    RecacheState.Running -> {
        val what = when (status.stage?.lowercase()) {
            "resolving" -> "Finding a source"
            "packaging" -> "Preparing"
            else -> status.percent?.let { "Downloading $it%" } ?: "Downloading"
        }
        val eta = status.etaSeconds?.takeIf { status.stage.equals("fetching", true) && it > 0 }?.let { secs ->
            if (secs < 60) " · under a minute left" else " · ${(secs + 59) / 60} min left"
        }.orEmpty()
        what + eta
    }
}

internal fun recacheKey(profileId: String, tmdbId: Int, season: Int, episode: Int) = "$profileId|tv:$tmdbId:$season:$episode"

/**
 * Recache jobs per profile and episode, kept in memory for the UI and saved so a job
 * started before the app closed still shows its progress or Ready tag afterwards.
 */
internal class RecacheTracker(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("streammore_recache", Context.MODE_PRIVATE)
    val statuses = mutableStateMapOf<String, RecacheStatus>()

    init {
        prefs.all.forEach { (key, value) ->
            val json = runCatching { JSONObject(value as String) }.getOrNull() ?: return@forEach
            val job = json.stringOrNull("job") ?: return@forEach
            statuses[key] = RecacheStatus(job, runCatching { RecacheState.valueOf(json.optString("state")) }.getOrDefault(RecacheState.Running))
        }
    }

    fun status(profileId: String?, tmdbId: Int, season: Int, episode: Int): RecacheStatus? =
        profileId?.let { statuses[recacheKey(it, tmdbId, season, episode)] }

    fun put(key: String, status: RecacheStatus) {
        val previous = statuses[key]
        statuses[key] = status
        if (previous?.state != status.state || previous.job != status.job) {
            prefs.edit().putString(key, JSONObject().put("job", status.job).put("state", status.state.name).toString()).apply()
        }
    }

    /** Watching the episode clears its Ready (or failed) tag; a running job keeps going. */
    fun clearWhenWatched(profileId: String?, tmdbId: Int, season: Int?, episode: Int?) {
        if (profileId == null || season == null || episode == null) return
        val key = recacheKey(profileId, tmdbId, season, episode)
        if (statuses[key]?.state != RecacheState.Running) remove(key)
    }

    fun remove(key: String) {
        statuses.remove(key)
        prefs.edit().remove(key).apply()
    }

    fun running(): Map<String, RecacheStatus> = statuses.filterValues { it.state == RecacheState.Running }
}
