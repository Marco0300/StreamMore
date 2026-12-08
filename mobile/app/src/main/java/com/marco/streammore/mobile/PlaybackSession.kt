package com.marco.streammore.mobile

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaSession
import androidx.media3.ui.PlayerNotificationManager

private const val PLAYBACK_CHANNEL_ID = "playback"
private const val PLAYBACK_NOTIFICATION_ID = 7101

/** Text for the media notification and lock screen: the title, and the episode when there is one. */
internal fun playbackNotificationText(title: String, episodeLabel: String?): Pair<String, String> =
    title to (episodeLabel?.takeIf { it.isNotBlank() }?.let { "$it · Streammore" } ?: "Streammore")

/**
 * Publishes the player to Android: a media session (lock screen, headphone buttons,
 * Bluetooth, Android Auto) and a media notification with play/pause and 10-second
 * skips. Both go away with the player.
 */
@OptIn(UnstableApi::class)
@Composable
internal fun PlaybackSessionEffect(player: Player, title: String, episodeLabel: String?) {
    val context = LocalContext.current
    // Android 13+ needs permission to show the controls notification. Asked once per
    // playback; Android itself stops asking after the viewer declines twice.
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            runCatching { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
        }
    }
    DisposableEffect(player, title, episodeLabel) {
        val session = runCatching {
            MediaSession.Builder(context, player)
                .setId("streammore-${System.identityHashCode(player)}")
                .setSessionActivity(openAppIntent(context))
                .build()
        }.getOrNull()
        val (heading, subheading) = playbackNotificationText(title, episodeLabel)
        val notifications = runCatching {
            PlayerNotificationManager.Builder(context, PLAYBACK_NOTIFICATION_ID, PLAYBACK_CHANNEL_ID)
                .setChannelNameResourceId(R.string.playback_channel_name)
                .setMediaDescriptionAdapter(object : PlayerNotificationManager.MediaDescriptionAdapter {
                    override fun getCurrentContentTitle(player: Player): CharSequence = heading
                    override fun getCurrentContentText(player: Player): CharSequence = subheading
                    override fun createCurrentContentIntent(player: Player): PendingIntent = openAppIntent(context)
                    override fun getCurrentLargeIcon(player: Player, callback: PlayerNotificationManager.BitmapCallback): Bitmap? = null
                })
                .build()
                .apply {
                    session?.let { setMediaSessionToken(it.platformToken) }
                    setUseNextAction(false)
                    setUsePreviousAction(false)
                    setUseFastForwardAction(true)
                    setUseRewindAction(true)
                    setPlayer(player)
                }
        }.getOrNull()
        onDispose {
            notifications?.setPlayer(null)
            session?.release()
        }
    }
}

private fun openAppIntent(context: Context): PendingIntent =
    PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
