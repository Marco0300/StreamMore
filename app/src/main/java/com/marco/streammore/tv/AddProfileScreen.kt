package com.marco.streammore.tv

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/** The server refuses a ninth profile (MAX_PROFILES_PER_ACCOUNT). */
internal const val MaxProfiles = 8

/** The server cuts a profile name to this length. */
internal const val MaxProfileNameLength = 24

/** The avatars the server accepts (PROFILE_AVATARS); it drops anything else. */
internal val ProfileAvatars = listOf("🦊", "🐼", "🐧", "🦁", "🐸", "🐙", "🦄", "🐻", "🐨", "🐯", "🦉", "🐺")

/** The first avatar no profile on the account uses yet, so new profiles look different. */
internal fun suggestedAvatar(profiles: List<Profile>): String =
    ProfileAvatars.firstOrNull { avatar -> profiles.none { it.avatar == avatar } } ?: ProfileAvatars.first()

/** Name, avatar and kids switch for a new profile, all reachable with a remote. */
@Composable
internal fun AddProfileScreen(
    initialAvatar: String,
    saving: Boolean,
    error: String?,
    onCancel: () -> Unit,
    onCreate: (name: String, avatar: String, kids: Boolean) -> Unit,
) {
    // Plain remember: each route keeps its saveable state, which would reopen the form
    // with the last profile still filled in.
    var name by remember { mutableStateOf("") }
    var avatar by remember { mutableStateOf(initialAvatar) }
    var kids by remember { mutableStateOf(false) }
    var nameMissing by remember { mutableStateOf(false) }
    val nameFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(80)
        runCatching { nameFocus.requestFocus() }
    }
    BackHandler(onBack = onCancel)

    Column(
        Modifier.fillMaxSize().padding(horizontal = 64.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Add a profile", color = TextPrimary, fontSize = Fs.Display, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it.take(MaxProfileNameLength); nameMissing = false },
            label = { Text("Name") },
            singleLine = true,
            isError = nameMissing,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
            modifier = Modifier.width(420.dp).focusRequester(nameFocus).testTag("profile-name"),
        )
        Spacer(Modifier.height(18.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ProfileAvatars.chunked(6).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    row.forEach { choice -> AvatarChoice(choice, choice == avatar) { avatar = choice } }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        TvButton(onClick = { kids = !kids }, modifier = Modifier.testTag("profile-kids"), selected = kids) {
            Text(
                if (kids) "Kids profile: On" else "Kids profile: Off",
                color = if (kids) WarnYellow else TextPrimary,
                fontSize = Fs.BodyLarge,
            )
        }
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            TvButton(onClick = onCancel) { Text("Cancel", color = TextPrimary, fontSize = Fs.BodyLarge) }
            TvButton(
                onClick = {
                    val clean = name.trim()
                    if (clean.isEmpty()) nameMissing = true else if (!saving) onCreate(clean, avatar, kids)
                },
                primary = true,
            ) {
                Text(if (saving) "Adding…" else "Add profile", color = Color.White, fontSize = Fs.BodyLarge)
            }
        }
        (if (nameMissing) "Enter a name first." else error)?.let {
            Text(it, color = ErrorText, fontSize = Fs.Body, modifier = Modifier.padding(top = 12.dp))
        }
    }
}

@Composable
private fun AvatarChoice(avatar: String, chosen: Boolean, onClick: () -> Unit) {
    // The chosen ring sits outside the card, so it stays visible while the card has focus.
    Surface(
        shape = CircleShape,
        color = Color.Transparent,
        border = if (chosen) BorderStroke(3.dp, Purple) else null,
    ) {
        Box(Modifier.padding(6.dp)) {
            TvCard(
                onClick,
                Modifier.size(58.dp).testTag("avatar-$avatar").semantics {
                    selected = chosen
                    contentDescription = "Avatar $avatar"
                },
                shape = CircleShape,
            ) {
                AvatarGlyph(Profile("", "", avatar), 58.dp)
            }
        }
    }
}
