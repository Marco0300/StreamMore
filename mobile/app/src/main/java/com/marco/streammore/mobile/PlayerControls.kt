package com.marco.streammore.mobile

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** The list that is open over the player, one at a time. */
internal enum class PlayerPanel(val title: String) {
    Subtitles("Subtitles"),
    Quality("Video quality"),
    Sources("Sources"),
    Episodes("Episodes"),
    Settings("Player settings"),
}

/** One button in the row under the seek bar. */
internal class PlayerAction(
    val label: String,
    @DrawableRes val icon: Int,
    val active: Boolean = false,
    val onClick: () -> Unit,
)

/**
 * The controls over the video. They hold no playback state, so they can be rendered at any
 * screen size in a test. Everything has a fixed place that fits a 320 dp wide phone: nothing
 * scrolls sideways, and the edges keep clear of notches, rounded corners and system bars.
 */
@Composable
internal fun PlayerControls(
    title: String,
    subtitle: String,
    playing: Boolean,
    buffering: Boolean,
    positionMs: Long,
    /** 0 while unknown and for live channels, which cannot be seeked. */
    durationMs: Long,
    hasNext: Boolean,
    actions: List<PlayerAction>,
    onBack: () -> Unit,
    onPlayPause: () -> Unit,
    onSeekBy: (Long) -> Unit,
    onSeekTo: (Long) -> Unit,
    onNext: () -> Unit,
    onInteraction: () -> Unit = {},
    skipLabel: String? = null,
    onSkip: () -> Unit = {},
    liveNow: String? = null,
    liveNext: String? = null,
    playFocus: FocusRequester = FocusRequester(),
) {
    val keepVisible = Modifier.onFocusChanged { if (it.isFocused) onInteraction() }
    BoxWithConstraints(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                0.0f to Color.Black.copy(alpha = 0.72f),
                0.35f to Color.Black.copy(alpha = 0.25f),
                0.65f to Color.Black.copy(alpha = 0.25f),
                1.0f to Color.Black.copy(alpha = 0.88f),
            ),
        ),
    ) {
        Row(
            Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .padding(start = 8.dp, top = 8.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = keepVisible.size(48.dp)) {
                PlayerIcon(R.drawable.ic_player_back, "Back", 26)
            }
            Column(Modifier.padding(start = 4.dp).weight(1f)) {
                Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (subtitle.isNotBlank()) {
                    Text(subtitle, color = Color(0xFFD0CAD9), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // The smallest phones need the centre buttons closer together to fit beside "Skip intro".
        val compact = maxWidth < 360.dp || maxHeight < 360.dp
        // Centred on the video itself, so a notch on one side does not push it off centre.
        Row(
            Modifier.align(Alignment.Center),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 20.dp),
        ) {
            // An empty slot balances the next button, which keeps play in the middle.
            if (hasNext) Spacer(Modifier.size(48.dp))
            if (durationMs > 0L) {
                SeekButton(R.drawable.ic_player_replay, "Back 10 seconds", keepVisible) { onSeekBy(-10_000L) }
            }
            Box(Modifier.size(68.dp), contentAlignment = Alignment.Center) {
                IconButton(
                    onClick = onPlayPause,
                    modifier = keepVisible
                        .focusRequester(playFocus)
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f)),
                ) {
                    PlayerIcon(
                        if (playing) R.drawable.ic_player_pause else R.drawable.ic_player_play,
                        if (playing) "Pause" else "Play",
                        38,
                    )
                }
                if (buffering) CircularProgressIndicator(Modifier.size(68.dp), color = Purple, strokeWidth = 3.dp)
            }
            if (durationMs > 0L) {
                SeekButton(R.drawable.ic_player_forward, "Forward 10 seconds", keepVisible) { onSeekBy(10_000L) }
            }
            if (hasNext) {
                IconButton(onClick = onNext, modifier = keepVisible.size(48.dp)) {
                    PlayerIcon(R.drawable.ic_skip_next, "Next episode", 32)
                }
            }
        }

        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (skipLabel != null) {
                TvButton(onClick = onSkip, modifier = Modifier.align(Alignment.End).background(Color.Black.copy(alpha = 0.6f), CircleShape)) {
                    Text(skipLabel, color = TextPrimary, fontSize = 14.sp)
                }
            }
            liveNow?.let {
                Text(it, color = Purple, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.fillMaxWidth())
            }
            liveNext?.let {
                Text(it, color = Color(0xFFD0CAD9), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp))
            }
            if (durationMs > 0L) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(formatPlayerTime(positionMs), color = Color.White, fontSize = 13.sp, maxLines = 1)
                    SeekBar(positionMs, durationMs, onSeekTo, onSeekBy, keepVisible.weight(1f))
                    Text(formatPlayerTime(durationMs), color = Color.White, fontSize = 13.sp, maxLines = 1)
                }
            }
            // Equal shares of the width, so every action stays on screen on every phone.
            Row(Modifier.widthIn(max = 560.dp).fillMaxWidth()) {
                actions.forEach { action -> PlayerActionButton(action, keepVisible.weight(1f)) }
            }
        }
    }
}

@Composable
private fun PlayerIcon(@DrawableRes icon: Int, description: String?, sizeDp: Int, tint: Color = Color.White) {
    Icon(painterResource(icon), contentDescription = description, tint = tint, modifier = Modifier.size(sizeDp.dp))
}

@Composable
private fun SeekButton(@DrawableRes icon: Int, description: String, modifier: Modifier, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = modifier.size(48.dp).semantics { contentDescription = description }) {
        Box(contentAlignment = Alignment.Center) {
            PlayerIcon(icon, null, 40)
            Text("10", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeekBar(positionMs: Long, durationMs: Long, onSeekTo: (Long) -> Unit, onSeekBy: (Long) -> Unit, modifier: Modifier) {
    val colors = SliderDefaults.colors(
        thumbColor = Purple,
        activeTrackColor = Purple,
        inactiveTrackColor = Color.White.copy(alpha = 0.28f),
    )
    Slider(
        value = (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f),
        onValueChange = { fraction -> onSeekTo((fraction * durationMs).toLong()) },
        colors = colors,
        thumb = { Box(Modifier.size(16.dp).background(Purple, CircleShape)) },
        track = { state ->
            SliderDefaults.Track(
                state,
                Modifier.height(4.dp),
                colors = colors,
                drawStopIndicator = null,
                thumbTrackGapSize = 0.dp,
            )
        },
        modifier = modifier
            .testTag("player-seek")
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.DirectionLeft -> { onSeekBy(-10_000L); true }
                    Key.DirectionRight -> { onSeekBy(10_000L); true }
                    else -> false
                }
            },
    )
}

@Composable
private fun PlayerActionButton(action: PlayerAction, modifier: Modifier) {
    val tint = if (action.active) Purple else Color.White
    Column(
        modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = action.onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 2.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        PlayerIcon(action.icon, null, 22, tint)
        Text(action.label, color = tint, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * A list over the player: a sheet from the bottom in portrait, a side panel in landscape.
 * It always scrolls, never covers the whole video, and closes on a tap outside it.
 */
@Composable
internal fun PlayerPanelSheet(
    title: String,
    onClose: () -> Unit,
    /** The row to start at, so the current episode or source is in view. */
    startIndex: Int = 0,
    closeFocus: FocusRequester = FocusRequester(),
    content: LazyListScope.() -> Unit,
) {
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .pointerInput(onClose) { detectTapGestures { onClose() } },
    ) {
        val portrait = maxWidth < maxHeight
        val shape = if (portrait) RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp) else RoundedCornerShape(topStart = 18.dp, bottomStart = 18.dp)
        val place = if (portrait) {
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().heightIn(max = maxHeight * 0.6f)
        } else {
            Modifier.align(Alignment.CenterEnd).fillMaxHeight().widthIn(max = maxWidth * 0.55f).width(360.dp)
        }
        Surface(
            // Taps on the panel itself must not reach the close-on-tap layer behind it.
            modifier = place.pointerInput(Unit) { detectTapGestures { } }.testTag("player-panel"),
            color = Panel,
            shape = shape,
        ) {
            val sides = if (portrait) WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal else WindowInsetsSides.Vertical + WindowInsetsSides.End
            Column(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(sides))) {
                Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(title, color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    IconButton(onClick = onClose, modifier = Modifier.focusRequester(closeFocus)) {
                        PlayerIcon(R.drawable.ic_player_close, "Close", 22)
                    }
                }
                LazyColumn(
                    Modifier.fillMaxWidth().padding(bottom = 8.dp).testTag("player-panel-list"),
                    state = rememberLazyListState(initialFirstVisibleItemIndex = startIndex.coerceAtLeast(0)),
                    content = content,
                )
            }
        }
    }
}

/** A row in a [PlayerPanelSheet], with a tick on the one in use. */
@Composable
internal fun PlayerPanelOption(text: String, chosen: Boolean, detail: String? = null, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { selected = chosen }
            .heightIn(min = 50.dp)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text,
                color = if (chosen) Purple else TextPrimary,
                fontSize = 15.sp,
                fontWeight = if (chosen) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            detail?.let { Text(it, color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }
        if (chosen) PlayerIcon(R.drawable.ic_player_check, null, 20, Purple)
    }
}
