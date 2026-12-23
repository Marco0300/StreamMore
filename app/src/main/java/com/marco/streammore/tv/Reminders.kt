package com.marco.streammore.tv

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** A title the profile wants to hear about once it is out. The date is null until it is known. */
internal data class Reminder(val mediaType: String, val tmdbId: Int, val title: String, val releaseDate: String? = null) {
    val key: String get() = "$mediaType:$tmdbId"
}

/** Reminders worth checking with the server: the date has passed, or was never known. */
internal fun remindersToCheck(reminders: List<Reminder>, today: java.time.LocalDate = java.time.LocalDate.now()): List<Reminder> =
    reminders.filter { !isNotYetReleased(it.releaseDate, today) }

/**
 * Brings in reminders set or removed on another device. The server reports them only for
 * the titles it lists under New & Hot, so any other reminder is left alone.
 */
internal fun mergeServerReminders(local: List<Reminder>, listed: List<MediaCard>): List<Reminder> {
    val state = listed.filter { it.reminded != null }.associateBy { "${it.mediaType}:${it.tmdbId}" }
    val kept = local.filter { state[it.key]?.reminded != false }
    val added = state.values
        .filter { card -> card.reminded == true && kept.none { it.key == "${card.mediaType}:${card.tmdbId}" } }
        .map { Reminder(it.mediaType, it.tmdbId, it.title) }
    return kept + added
}

/**
 * The server only remembers which titles were flagged, not their names or dates, and never
 * announces them. The TV keeps those details so it can say when a title is out.
 */
internal class ReminderStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("streammore_reminders", Context.MODE_PRIVATE)

    fun get(profileId: String): List<Reminder> = runCatching {
        val values = JSONArray(prefs.getString(profileId, "[]"))
        List(values.length()) {
            val item = values.getJSONObject(it)
            Reminder(item.getString("mediaType"), item.getInt("tmdbId"), item.getString("title"), item.stringOrNull("releaseDate"))
        }
    }.getOrDefault(emptyList())

    fun set(profileId: String, reminders: List<Reminder>) {
        val values = JSONArray()
        reminders.forEach {
            values.put(
                JSONObject().put("mediaType", it.mediaType).put("tmdbId", it.tmdbId)
                    .put("title", it.title).put("releaseDate", it.releaseDate ?: JSONObject.NULL),
            )
        }
        prefs.edit().putString(profileId, values.toString()).apply()
    }
}
