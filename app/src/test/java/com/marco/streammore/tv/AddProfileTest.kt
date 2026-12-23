package com.marco.streammore.tv

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import java.net.ServerSocket
import kotlin.concurrent.thread
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w960dp-h540dp-xhdpi-notouch")
class AddProfileTest {
    @get:Rule
    val compose = createComposeRule()

    private fun people(count: Int) = List(count) { Profile("p$it", "Person $it", ProfileAvatars[it]) }

    @Test
    fun theFormSendsTheNameAvatarAndKidsChoice() {
        val created = mutableListOf<Triple<String, String, Boolean>>()
        compose.setContent {
            MaterialTheme(colorScheme = StreammoreScheme) {
                AddProfileScreen("🦊", saving = false, error = null, onCancel = {}) { n, a, k -> created += Triple(n, a, k) }
            }
        }
        // Nothing is sent without a name.
        compose.onNodeWithText("Add profile").performClick()
        compose.onNodeWithText("Enter a name first.").assertIsDisplayed()
        assertTrue(created.isEmpty())

        compose.onNodeWithTag("profile-name").performTextInput("  Ana ")
        compose.onNodeWithTag("avatar-🦉").performClick()
        compose.onNodeWithTag("profile-kids").performClick()
        compose.onNodeWithText("Kids profile: On").assertIsDisplayed()
        compose.onNodeWithText("Add profile").performClick()
        assertEquals(listOf(Triple("Ana", "🦉", true)), created)
    }

    @Test
    fun reopeningTheFormStartsBlank() {
        var open by mutableStateOf(true)
        compose.setContent {
            val holder = rememberSaveableStateHolder()
            MaterialTheme(colorScheme = StreammoreScheme) {
                if (open) holder.SaveableStateProvider("add-profile") {
                    AddProfileScreen("🦊", saving = false, error = null, onCancel = {}) { _, _, _ -> }
                }
            }
        }
        compose.onNodeWithTag("profile-name").performTextInput("Ana")
        compose.onNodeWithText("Ana").assertExists()
        compose.runOnIdle { open = false }
        compose.waitForIdle()
        compose.runOnIdle { open = true }
        compose.onNodeWithTag("profile-name").assertExists()
        compose.onNodeWithText("Ana").assertDoesNotExist()
    }

    @Test
    fun thePickerOffersAddUntilTheAccountIsFull() {
        var adds = 0
        compose.setContent {
            MaterialTheme(colorScheme = StreammoreScheme) { ProfileScreen(people(7), null, onAdd = { adds++ }) { } }
        }
        compose.onNodeWithTag("add-profile").assertIsDisplayed().performClick()
        assertEquals(1, adds)
    }

    @Test
    fun aFullAccountHasNoAddTile() {
        compose.setContent {
            MaterialTheme(colorScheme = StreammoreScheme) { ProfileScreen(people(MaxProfiles), null, onAdd = {}) { } }
        }
        compose.onNodeWithTag("add-profile").assertDoesNotExist()
        compose.onNodeWithTag("profile-p7").assertIsDisplayed()
    }

    @Test
    fun theNewProfileGetsTheFocus() {
        compose.setContent {
            MaterialTheme(colorScheme = StreammoreScheme) { ProfileScreen(people(3), null, focusProfileId = "p2", onAdd = {}) { } }
        }
        compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithTag("profile-p2").assertIsFocused()
    }

    @Test
    fun aNewProfileStartsWithAnUnusedAvatar() {
        assertEquals("🦊", suggestedAvatar(emptyList()))
        assertEquals(ProfileAvatars[2], suggestedAvatar(people(2)))
    }

    @Test
    fun createProfilePostsToTheProfilesRoute() {
        val server = ServerSocket(0).apply { soTimeout = 8_000 }
        var line = ""
        var sent = ""
        val worker = thread(isDaemon = true) {
            server.accept().use { socket ->
                val reader = socket.getInputStream().bufferedReader()
                line = reader.readLine()
                var length = 0
                while (true) {
                    val header = reader.readLine()
                    if (header.isNullOrEmpty()) break
                    if (header.startsWith("content-length:", true)) length = header.substringAfter(':').trim().toInt()
                }
                // Content-Length counts bytes; read up to the end of the JSON object.
                val text = StringBuilder()
                while (text.length < length && !text.endsWith("}")) text.append(reader.read().toChar())
                sent = text.toString()
                val body = """{"id":"new1","name":"Ana","avatar":"🦉","kids":true,"hasPin":false}""".toByteArray()
                socket.getOutputStream().apply {
                    write("HTTP/1.1 201 Created\r\nContent-Type: application/json\r\nContent-Length: ${body.size}\r\nConnection: close\r\n\r\n".toByteArray())
                    write(body)
                    flush()
                }
            }
        }
        try {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val profile = runBlocking { StreammoreApi(context, "http://127.0.0.1:${server.localPort}").createProfile("Ana", "🦉", true) }
            worker.join(2_000)
            assertEquals(Profile("new1", "Ana", "🦉", kids = true), profile)
            assertTrue(line, line.startsWith("POST /api/profiles "))
            val body = JSONObject(sent)
            assertEquals("Ana", body.getString("name"))
            assertEquals("🦉", body.getString("avatar"))
            assertEquals(true, body.getBoolean("kids"))
        } finally {
            server.close()
        }
    }
}
