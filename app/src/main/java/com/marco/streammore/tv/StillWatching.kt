package com.marco.streammore.tv

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay

/** Episodes that may start by themselves, with no button pressed, before the player asks. */
internal const val UNATTENDED_EPISODE_LIMIT = 3

internal fun shouldAskStillWatching(unattendedEpisodes: Int): Boolean = unattendedEpisodes >= UNATTENDED_EPISODE_LIMIT

/** A question with two answers. The first is focused, and Back means the second. */
@Composable
internal fun TvQuestionDialog(
    title: String,
    message: String,
    confirm: String,
    dismiss: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(title, message) {
        delay(80)
        runCatching { firstFocus.requestFocus() }
    }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = Panel,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(2.dp, Purple),
            modifier = modifier.widthIn(max = 460.dp),
        ) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(title, color = TextPrimary, fontSize = Fs.Title, fontWeight = FontWeight.Bold)
                Text(message, color = Muted, fontSize = Fs.Body)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TvButton(onClick = onConfirm, primary = true, modifier = Modifier.focusRequester(firstFocus)) {
                        Text(confirm, fontWeight = FontWeight.SemiBold)
                    }
                    TvButton(onClick = onDismiss) { Text(dismiss, color = TextPrimary) }
                }
            }
        }
    }
}

@Composable
internal fun StillWatchingDialog(next: NextEpisodeInfo, onContinue: () -> Unit, onStop: () -> Unit) = TvQuestionDialog(
    title = "Are you still watching?",
    message = "Up next: S${next.season}E${next.episode} · ${next.title}",
    confirm = "Keep watching",
    dismiss = "Stop",
    onConfirm = onContinue,
    onDismiss = onStop,
    modifier = Modifier.testTag("still-watching"),
)
