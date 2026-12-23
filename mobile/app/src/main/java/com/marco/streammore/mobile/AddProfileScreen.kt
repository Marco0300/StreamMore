package com.marco.streammore.mobile

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** The server refuses a ninth profile (MAX_PROFILES_PER_ACCOUNT). */
internal const val MaxProfiles = 8

/** The server cuts a profile name to this length. */
internal const val MaxProfileNameLength = 24

/** The avatars the server accepts (PROFILE_AVATARS); it drops anything else. */
internal val ProfileAvatars = listOf("🦊", "🐼", "🐧", "🦁", "🐸", "🐙", "🦄", "🐻", "🐨", "🐯", "🦉", "🐺")

/** The first avatar no profile on the account uses yet, so new profiles look different. */
internal fun suggestedAvatar(profiles: List<Profile>): String =
    ProfileAvatars.firstOrNull { avatar -> profiles.none { it.avatar == avatar } } ?: ProfileAvatars.first()

/** Name, avatar and kids switch for a new profile. Scrolls, so the keyboard or landscape never hides the buttons. */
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
    BackHandler(onBack = onCancel)

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
                .widthIn(max = 420.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Add a profile", color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(MaxProfileNameLength); nameMissing = false },
                label = { Text("Name") },
                singleLine = true,
                isError = nameMissing,
                supportingText = if (nameMissing) ({ Text("Enter a name first.") }) else null,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth().testTag("profile-name"),
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileAvatars.chunked(4).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { choice -> AvatarChoice(choice, choice == avatar) { avatar = choice } }
                    }
                }
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .toggleable(value = kids, role = Role.Switch) { kids = it }
                    .padding(vertical = 4.dp)
                    .testTag("profile-kids"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Kids profile", color = TextPrimary, fontSize = 16.sp)
                Switch(checked = kids, onCheckedChange = null)
            }
            error?.let { Text(it, color = ErrorText, fontSize = 14.sp) }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TvButton(onClick = onCancel) { Text("Cancel", color = TextPrimary, fontSize = 15.sp) }
                TvButton(
                    onClick = {
                        val clean = name.trim()
                        if (clean.isEmpty()) nameMissing = true else if (!saving) onCreate(clean, avatar, kids)
                    },
                    primary = true,
                ) {
                    Text(if (saving) "Adding…" else "Add profile", color = Color.White, fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
private fun AvatarChoice(avatar: String, chosen: Boolean, onClick: () -> Unit) {
    Surface(
        shape = CircleShape,
        color = Color.Transparent,
        border = if (chosen) BorderStroke(3.dp, Purple) else null,
    ) {
        Box(Modifier.padding(6.dp)) {
            TvCard(
                onClick,
                Modifier.size(60.dp).testTag("avatar-$avatar").semantics {
                    selected = chosen
                    contentDescription = "Avatar $avatar"
                },
                shape = CircleShape,
            ) {
                AvatarGlyph(Profile("choice-$avatar", "", avatar), 60.dp)
            }
        }
    }
}
