package com.marco.streammore.tv

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import org.json.JSONArray

internal const val RECENT_SEARCH_LIMIT = 8

/** Newest first. Searching for the same thing again moves it to the front. */
internal fun withRecentSearch(searches: List<String>, term: String): List<String> {
    val cleaned = term.trim()
    if (cleaned.isEmpty()) return searches
    return (listOf(cleaned) + searches.filterNot { it.equals(cleaned, ignoreCase = true) }).take(RECENT_SEARCH_LIMIT)
}

/** What each profile searched for, kept on this TV only. */
internal class RecentSearchStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("streammore_recent_searches", Context.MODE_PRIVATE)

    fun get(profileId: String): List<String> = runCatching {
        val values = JSONArray(prefs.getString(profileId, "[]"))
        List(values.length()) { values.getString(it) }
    }.getOrDefault(emptyList())

    fun set(profileId: String, searches: List<String>) =
        prefs.edit().putString(profileId, JSONArray(searches).toString()).apply()
}

internal class VoiceSearch(val listening: Boolean, val start: () -> Unit)

private fun speechIntent() = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
    .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
    .putExtra(RecognizerIntent.EXTRA_PROMPT, "Say a title")
    .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)

/**
 * Speech to text from whatever the TV offers: its own voice screen when it has one, which
 * needs no permission, or else its speech service. Null when it has neither, so the
 * microphone button is only shown where it can work.
 */
@Composable
internal fun rememberVoiceSearch(onText: (String) -> Unit, onError: (String) -> Unit): VoiceSearch? {
    val context = LocalContext.current
    val currentText by rememberUpdatedState(onText)
    val currentError by rememberUpdatedState(onError)
    var listening by remember { mutableStateOf(false) }
    val hasScreen = remember { speechIntent().resolveActivity(context.packageManager) != null }
    val hasService = remember { SpeechRecognizer.isRecognitionAvailable(context) }
    val recognizer = remember { arrayOfNulls<SpeechRecognizer>(1) }
    DisposableEffect(Unit) { onDispose { recognizer[0]?.destroy() } }

    fun deliver(results: List<String>?) {
        listening = false
        val text = results?.firstOrNull()?.trim().orEmpty()
        if (text.isEmpty()) currentError("Didn't catch that. Try again.") else currentText(text)
    }

    fun listen() {
        val service = recognizer[0] ?: SpeechRecognizer.createSpeechRecognizer(context).also { recognizer[0] = it }
        service.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle?) = deliver(results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION))
            override fun onError(error: Int) {
                listening = false
                currentError(
                    when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Didn't catch that. Try again."
                        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Voice search needs an internet connection."
                        else -> "Voice search isn't working right now. Type the title instead."
                    },
                )
            }
            override fun onReadyForSpeech(params: Bundle?) = Unit
            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() = Unit
            override fun onPartialResults(partialResults: Bundle?) = Unit
            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })
        listening = true
        service.startListening(speechIntent())
    }

    val askForMicrophone = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) listen() else currentError("Allow the microphone in the TV's settings to use voice search.")
    }
    fun useService() {
        when {
            !hasService -> currentError("Voice search isn't available on this TV.")
            context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED -> listen()
            else -> askForMicrophone.launch(Manifest.permission.RECORD_AUDIO)
        }
    }
    val voiceScreen = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        // Backing out of the voice screen is a choice, not an error.
        if (result.resultCode == Activity.RESULT_OK) {
            deliver(result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS))
        }
    }
    if (!hasScreen && !hasService) return null
    return VoiceSearch(listening) {
        if (listening) return@VoiceSearch
        if (!hasScreen) useService() else try {
            voiceScreen.launch(speechIntent())
        } catch (_: ActivityNotFoundException) {
            useService()
        } catch (_: SecurityException) {
            useService()
        }
    }
}
