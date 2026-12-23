package com.marco.streammore.tv

import android.app.Activity
import android.graphics.Matrix
import android.net.Uri
import android.os.SystemClock
import android.os.Bundle
import android.util.Log
import android.view.TextureView
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight

import androidx.compose.foundation.Image
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackGroup
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.MergingMediaSource
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.collect
import androidx.compose.runtime.snapshotFlow
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

// ── Palette ──────────────────────────────────────────────────────────────────
//
// The scheme uses a cool purple accent and must be built with darkColorScheme(): copying the *light* scheme and
// overriding only primary/background/surface leaves onBackground and onSurface
// near-black, which renders every default-coloured Text invisible on the black
// background.
internal val Purple = Color(0xFF9B6DFF)
/** Filled surfaces that carry white text: 5.5:1, where [Purple] gives 3.5:1. */
internal val PurpleFill = Color(0xFF7048E8)
internal val Bg = Color(0xFF0A0810)
internal val Panel = Color(0xFF181321)
internal val PanelFocused = Color(0xFF30204A)
internal val Muted = Color(0xFFBDB4CC)
internal val TextPrimary = Color(0xFFF7F3FF)
internal val BorderIdle = Color(0xFF493A5F)
internal val BorderFocused = Color(0xFFFFFFFF)
/** Focus ring for content tiles — the brand colour, so rows do not glare white. */
internal val BrandRing = Purple
/** How far a focused tile grows, and how far it lifts off its row. */
private const val FocusScale = 1.09f
private val FocusElevation = 18.dp
internal val ErrorText = Color(0xFFFF8B90)
internal val ErrorFill = Color(0xFF5B171B)
internal val WarnYellow = Color(0xFFFFD54F)
internal val MatchGreen = Color(0xFF46D369)
internal val MetaText = Color(0xFFE8E4EE)
internal val BadgeBorder = Color(0xFF7D7590)

/** The only text sizes the app uses. 12sp is the floor, for captions and badges. */
internal object Fs {
    val Caption = 12.sp
    val Body = 14.sp
    val BodyLarge = 16.sp
    val Subtitle = 18.sp
    val Title = 22.sp
    val Headline = 26.sp
    val Display = 30.sp
    val Hero = 40.sp
}

internal data class AvailableVideoQuality(
    val label: String,
    val group: TrackGroup,
    val trackIndices: List<Int>,
)

/**
 * Mirrors the web player's HLS level menu: expose only video renditions that
 * Media3 actually discovered in the source's current track groups.
 */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
internal fun availableVideoQualities(tracks: Tracks): List<AvailableVideoQuality> {
    return tracks.groups
        .filter { it.type == C.TRACK_TYPE_VIDEO && it.isSupported(false) }
        .flatMap { group ->
            val byLabel = linkedMapOf<String, MutableList<Int>>()
            for (index in 0 until group.length) {
                val format = group.getTrackFormat(index)
                val label = when {
                    format.height > 0 -> "${format.height}p"
                    format.bitrate > 0 -> "${format.bitrate / 1000}kbps"
                    else -> "Video ${index + 1}"
                }
                byLabel.getOrPut(label) { mutableListOf() }.add(index)
            }
            byLabel.map { (label, indices) -> AvailableVideoQuality(label, group.mediaTrackGroup, indices) }
        }
        .distinctBy { "${it.group.id}:${it.label}" }
        .sortedWith(compareByDescending<AvailableVideoQuality> { it.label.removeSuffix("p").toIntOrNull() ?: 0 }.thenBy { it.label })
}
internal data class AvailableAudioTrack(
    val key: String,
    val label: String,
    val group: TrackGroup,
    val trackIndex: Int,
    val isSelected: Boolean,
    val language: String? = null,
)

/** Builds a useful audio label even when a container omits a human-readable label. */
internal fun audioTrackLabel(
    trackLabel: String?,
    language: String?,
    roleFlags: Int,
    channelCount: Int,
    trackIndex: Int,
): String {
    val label = trackLabel?.trim()?.takeIf { it.isNotEmpty() }
    val languageLabel = language
        ?.takeIf { it.isNotBlank() && !it.equals("und", ignoreCase = true) }
        ?.let { java.util.Locale.forLanguageTag(it).getDisplayLanguage(java.util.Locale.getDefault()) }
        ?.takeIf { it.isNotBlank() }
    val parts = mutableListOf<String>()
    if (label != null) {
        if (languageLabel != null && !label.contains(languageLabel, ignoreCase = true)) {
            parts += languageLabel
        }
        parts += label
    } else {
        parts += languageLabel ?: "Audio ${trackIndex + 1}"
    }

    val hasCommentaryLabel = parts.any { it.contains("commentary", ignoreCase = true) }
    if (roleFlags and C.ROLE_FLAG_COMMENTARY != 0 && !hasCommentaryLabel) {
        parts += "Commentary"
    }
    val channelLabel = when (channelCount) {
        1 -> "Mono"
        2 -> "Stereo"
        6 -> "5.1"
        8 -> "7.1"
        else -> channelCount.takeIf { it > 0 }?.let { "$it ch" }
    }
    if (channelLabel != null) parts += channelLabel
    return parts.joinToString(" · ")
}

/** Expose only supported audio streams discovered by Media3 for this playback. */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
internal fun availableAudioTracks(tracks: Tracks): List<AvailableAudioTrack> {
    val options = tracks.groups.withIndex()
        .filter { (_, group) -> group.type == C.TRACK_TYPE_AUDIO && group.isSupported(false) }
        .flatMap { (groupIndex, group) ->
            (0 until group.length)
                .filter { index -> group.isTrackSupported(index, false) }
                .map { index ->
                    val format = group.getTrackFormat(index)
                    AvailableAudioTrack(
                        key = "$groupIndex:$index",
                        label = audioTrackLabel(format.label, format.language, format.roleFlags, format.channelCount, index),
                        group = group.mediaTrackGroup,
                        trackIndex = index,
                        isSelected = group.isTrackSelected(index),
                        language = format.language,
                    )
                }
        }
    val labelCounts = options.groupingBy { it.label.lowercase(java.util.Locale.ROOT) }.eachCount()
    return options.mapIndexed { index, option ->
        if ((labelCounts[option.label.lowercase(java.util.Locale.ROOT)] ?: 0) > 1) {
            option.copy(label = "${option.label} · Track ${index + 1}")
        } else {
            option
        }
    }
}

internal data class AudioTrackMenuOption(val key: String, val label: String)

internal val StreammoreScheme = darkColorScheme(
    primary = PurpleFill,
    onPrimary = Color.White,
    background = Bg,
    onBackground = TextPrimary,
    surface = Panel,
    onSurface = TextPrimary,
    surfaceVariant = Panel,
    onSurfaceVariant = Muted,
    outline = BorderIdle,
    error = ErrorText,
    onError = Color.Black,
)

// ── Metrics ──────────────────────────────────────────────────────────────────
//
// A 1080p Android TV panel is 960x540dp at xhdpi. A 270dp-tall card is half the
// viewport, so rows are sized to keep two full rows on screen.
private val Gutter = 48.dp
internal val PosterWidth = 124.dp
internal val PosterHeight = 186.dp
private val SearchPosterWidth = 84.dp
private val SearchPosterHeight = 126.dp
/** Space between tiles in a row or grid. */
internal val TileGap = 16.dp
/** Continue Watching tiles are 16:9 stills, not posters. */
private val StillWidth = 250.dp
internal val StillHeight = 141.dp
private val SideNavWidth = 64.dp
private val SideNavAccent = Purple
private val SideNavIdle = Color(0xFF9D96AD)

/**
 * How long the player shows the finished frame before auto-exiting to the page
 * that started playback. Long enough for the final progress write to land and for
 * the viewer to register the end; short enough not to feel like a hang.
 */
private const val AutoExitAfterEndMs = 2_000L

internal fun formatPlayerTime(milliseconds: Long): String {
    val totalSeconds = (milliseconds.coerceAtLeast(0L) / 1000L).toInt()
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) "%d:%02d:%02d".format(hours, minutes, seconds)
    else "%d:%02d".format(minutes, seconds)
}

internal fun formatLiveProgrammeTime(milliseconds: Long): String =
    DateTimeFormatter.ofPattern("HH:mm")
        .withZone(ZoneId.of("Africa/Johannesburg"))
        .format(Instant.ofEpochMilli(milliseconds))

internal sealed interface TvScreen {
    data object Login : TvScreen
    data object Profiles : TvScreen
    data object AddProfile : TvScreen
    data class ProfilePin(val profileId: String) : TvScreen
    data object Home : TvScreen
    data class Browse(val mediaType: String) : TvScreen
    data object Search : TvScreen
    data object NewHot : TvScreen
    /** A menu action, not a screen: picks a title and plays it. */
    data object Surprise : TvScreen
        data object Upcoming : TvScreen
        data object MyList : TvScreen

    data object Live : TvScreen
    data object Updates : TvScreen
    data class Detail(val mediaType: String, val tmdbId: Int) : TvScreen
    data class Person(val personId: Int) : TvScreen
    data class Player(
        val source: String,
        val title: String,
        val subtitles: List<SubtitleTrack> = emptyList(),
        val nextEpisode: NextEpisodeInfo? = null,
        val mediaType: String? = null,
        val tmdbId: Int? = null,
        val season: Int? = null,
        val episode: Int? = null,
        val initialPositionMs: Long? = null,
        val sources: List<StreamSource> = emptyList(),
        val introEndSeconds: Long? = null,
        val recapEndSeconds: Long? = null,
        val poster: String? = null,
        val backdrop: String? = null,
        val year: String? = null,
        val audioSource: String? = null,
        val playbackId: String? = null,
        val liveProgramTitle: String? = null,
        val liveNextProgramTitle: String? = null,
        val liveNextProgramStartMs: Long? = null,
        val liveChannelId: String? = null,
    ) : TvScreen
}

private data class SideNavDestination(
    val key: String,
    val label: String,
    val icon: Int,
    val route: TvScreen,
    val active: Boolean,
)

private val LocalSideNavReturnFocusRequester = staticCompositionLocalOf<androidx.compose.runtime.State<FocusRequester>?> { null }

private fun routeStateKey(screen: TvScreen): String = when (screen) {
    TvScreen.Home -> "home"
    TvScreen.Profiles -> "profiles"
    TvScreen.AddProfile -> "add-profile"
    TvScreen.Login -> "login"
    is TvScreen.ProfilePin -> "profile-pin:${screen.profileId}"
    is TvScreen.Browse -> "browse:${screen.mediaType}"
    TvScreen.Search -> "search"
    TvScreen.NewHot -> "new-hot"
    TvScreen.Surprise -> "surprise"
        TvScreen.Upcoming -> "upcoming"
        TvScreen.MyList -> "my-list"

    TvScreen.Live -> "live"
    TvScreen.Updates -> "updates"
    is TvScreen.Detail -> "detail:${screen.mediaType}:${screen.tmdbId}"
    is TvScreen.Person -> "person:${screen.personId}"
    is TvScreen.Player -> "player"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // A recreated activity gets its old intent again; that title was already started.
        if (savedInstanceState == null) resumeLink = resumeLinkFrom(intent)
        setContent { StreammoreTvApp(resumeLink, onResumeLinkUsed = { resumeLink = null }) }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        resumeLinkFrom(intent)?.let { resumeLink = it }
    }

    private var resumeLink by mutableStateOf<ResumeLink?>(null)

    private fun resumeLinkFrom(intent: android.content.Intent?): ResumeLink? = intent
        ?.takeIf { it.flags and android.content.Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY == 0 }
        ?.data.toResumeLink()
}

@Composable
internal fun StreammoreTvApp(resumeLink: ResumeLink? = null, onResumeLinkUsed: () -> Unit = {}) {
    val context = LocalContext.current
    val api = remember(context) { StreammoreApi(context.applicationContext) }
    val scope = rememberCoroutineScope()
    val playbackPrefs = remember(context) { PlaybackPrefsStore(context.applicationContext) }
    val hints = remember(context) { HintStore(context.applicationContext) }
    val recaches = remember(context) { RecacheTracker(context.applicationContext) }
    val recentStore = remember(context) { RecentSearchStore(context.applicationContext) }
    val reminderStore = remember(context) { ReminderStore(context.applicationContext) }
    val watchNext = remember(context) { WatchNextRow(context.applicationContext) }
    // Follows every running recache, including ones started before the app was closed.
    LaunchedEffect(recaches) {
        while (true) {
            recaches.running().forEach { (key, status) ->
                runCatching { api.recacheJob(status.job) }
                    .onSuccess { recaches.put(key, it) }
                    .onFailure { failure ->
                        // The job is gone (Ownstream restarted); there is nothing left to follow.
                        if (failure.message?.contains("404") == true || failure.message?.contains("not found", true) == true) {
                            recaches.put(key, status.copy(state = RecacheState.Failed))
                        }
                    }
            }
            delay(if (recaches.running().isEmpty()) 5_000 else 2_000)
        }
    }
    var tip by remember { mutableStateOf<String?>(null) }
    var screen by remember { mutableStateOf<TvScreen>(TvScreen.Login) }
    var profiles by remember { mutableStateOf<List<Profile>>(emptyList()) }
    var pendingProfile by remember { mutableStateOf<Profile?>(null) }
    var newProfileId by remember { mutableStateOf<String?>(null) }
    var profileSaving by remember { mutableStateOf(false) }
    var profileId by remember { mutableStateOf<String?>(null) }
    var rows by remember { mutableStateOf<List<HomeRow>>(emptyList()) }
    var billboard by remember { mutableStateOf<Billboard?>(null) }
    // Effective Live TV entitlement supplied by the authenticated account package.
    // Older server responses omit the flag, so preserve the historical enabled default.
    var liveTvEnabled by remember { mutableStateOf(true) }
    var autoplayPreviews by remember { mutableStateOf(true) }
    // The streaming backends this deployment offers, and whether a save is in flight.
    var sourceOptions by remember { mutableStateOf<List<SourceOption>>(emptyList()) }
    var sourceSaving by remember { mutableStateOf(false) }
    var cards by remember { mutableStateOf<List<MediaCard>>(emptyList()) }
    var myListKeys by remember { mutableStateOf<Set<String>>(emptySet()) }
    var contextCard by remember { mutableStateOf<MediaCard?>(null) }
    var browsePage by remember { mutableStateOf(1) }
    var browseTotalPages by remember { mutableStateOf(1) }
    var browseTotalResults by remember { mutableStateOf(0) }
    var browseGenres by remember { mutableStateOf<List<GenreOption>>(emptyList()) }
    var browseGenreId by remember { mutableStateOf<Int?>(null) }
    var browseLoadingMore by remember { mutableStateOf(false) }
    var detail by remember { mutableStateOf<TitleDetail?>(null) }
    var episodes by remember { mutableStateOf<List<Episode>>(emptyList()) }
    var liveChannels by remember { mutableStateOf<List<LiveChannel>>(emptyList()) }
    var liveFavouriteIds by remember { mutableStateOf<List<String>>(emptyList()) }
    var upcoming by remember { mutableStateOf<CalendarData?>(null) }
    var person by remember { mutableStateOf<PersonDetail?>(null) }
    var personLoading by remember { mutableStateOf(false) }
    var personReturn by remember { mutableStateOf<TvScreen>(TvScreen.Home) }

    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    // A failed next-episode resolve happens while the player is on screen, where
    // the general error banner is suppressed, so it carries its own message.
    var nextEpisodeError by remember { mutableStateOf<String?>(null) }
    var availableUpdate by remember { mutableStateOf<AppUpdate?>(null) }
    var updateDismissed by remember { mutableStateOf(false) }
    var updateBusy by remember { mutableStateOf(false) }
    var updateError by remember { mutableStateOf<String?>(null) }
    var updateChecking by remember { mutableStateOf(false) }
    var updateCheckMessage by remember { mutableStateOf<String?>(null) }
    // The screen that opened the player. Back from playback returns there instead
    // of always dumping the user back onto Home.
    var playerReturn by remember { mutableStateOf<TvScreen?>(null) }
    var detailReturn by remember { mutableStateOf<TvScreen?>(null) }
    // The profile whose Home has finished loading; null while another one loads.
    var homeLoadedFor by remember { mutableStateOf<String?>(null) }
    // The whole Continue Watching list. The rows state cannot be used for this, because
    // New & Hot replaces it.
    var continueCards by remember { mutableStateOf<List<MediaCard>>(emptyList()) }
    var recentSearches by remember { mutableStateOf<List<String>>(emptyList()) }
    var reminders by remember { mutableStateOf<List<Reminder>>(emptyList()) }
    var releasedReminders by remember { mutableStateOf<List<Reminder>>(emptyList()) }
    // Episodes that started by themselves since a button was last pressed.
    var unattendedEpisodes by remember { mutableStateOf(0) }
    val routeStateHolder = rememberSaveableStateHolder()

    LaunchedEffect(error) {
        val message = error ?: return@LaunchedEffect
        // Load failures on these screens stay until retried or dismissed with Back.
        if (screen is TvScreen.Home || screen is TvScreen.Browse || screen is TvScreen.NewHot || screen is TvScreen.MyList) return@LaunchedEffect
        delay((message.length * 70L).coerceAtLeast(7_000L))
        error = null
    }

    LaunchedEffect(screen, profileId) {
        val player = screen as? TvScreen.Player ?: return@LaunchedEffect
        val channelId = player.liveChannelId ?: return@LaunchedEffect
        val profile = profileId ?: return@LaunchedEffect
        val playbackId = player.playbackId ?: return@LaunchedEffect
        try {
            while (true) {
                runCatching {
                    api.liveHeartbeat(profile, channelId, player.title, "Africa · International", playbackId)
                }
                delay(10_000)
            }
        } finally {
            withContext(NonCancellable) {
                runCatching { api.clearWatching(profile, playbackId) }
            }
        }
    }

    // The TV's home screen follows Continue Watching: shortly after a change, and at once
    // when the app is left, which is when the viewer is about to see it.
    LaunchedEffect(homeLoadedFor, continueCards, screen is TvScreen.Player) {
        val id = homeLoadedFor ?: return@LaunchedEffect
        if (screen is TvScreen.Player) return@LaunchedEffect
        delay(1_500)
        watchNext.sync(id, continueCards)
    }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            val id = homeLoadedFor
            if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP && id != null) {
                val cards = continueCards
                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch { watchNext.sync(id, cards) }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun loadProfiles() = scope.launch {
        error = null
        loading = true
        runCatching { api.profilesPayload() }
            .onSuccess { payload ->
                profiles = payload.profiles
                sourceOptions = payload.sources
                screen = TvScreen.Profiles
            }
            .onFailure { error = it.message ?: "Could not load profiles" }
        loading = false
    }

    fun createProfile(name: String, avatar: String, kids: Boolean) {
        if (profileSaving) return
        profileSaving = true
        scope.launch {
            error = null
            runCatching { api.createProfile(name, avatar, kids) }
                .onSuccess { created ->
                    profiles = profiles + created
                    newProfileId = created.id
                    if (screen is TvScreen.AddProfile) screen = TvScreen.Profiles
                }
                .onFailure { error = it.message ?: "Couldn't add the profile. Try again." }
            profileSaving = false
        }
    }

    /**
     * Save the active profile's preferred source. The server normalises the value
     * and answers with the whole profile, so the response is what lands in state.
     */
    fun savePreferredSource(sourceKey: String) {
        val id = profileId ?: return
        if (sourceSaving) return
        scope.launch {
            error = null
            sourceSaving = true
            runCatching { api.updatePreferredSource(id, sourceKey) }
                .onSuccess { saved ->
                    profiles = profiles.map { if (it.id == id) it.copy(preferredSource = saved) else it }
                }
                .onFailure { error = it.message ?: "Could not save the preferred source" }
            sourceSaving = false
        }
    }
    fun saveReminders(id: String, updated: List<Reminder>) {
        reminderStore.set(id, updated)
        if (profileId == id) reminders = updated
    }
    /** Looks up reminders whose date has come. A date that moved is stored; a title that is out is announced. */
    fun checkReminders(id: String) = scope.launch {
        remindersToCheck(reminders).forEach { reminder ->
            val date = runCatching { api.detail(reminder.mediaType, reminder.tmdbId, id) }.getOrNull()?.releaseDate
                ?: return@forEach
            if (profileId != id) return@launch
            if (isNotYetReleased(date)) {
                saveReminders(id, reminders.map { if (it.key == reminder.key) it.copy(releaseDate = date) else it })
            } else if (releasedReminders.none { it.key == reminder.key }) {
                releasedReminders = releasedReminders + reminder.copy(releaseDate = date)
            }
        }
    }
    /** Turns a reminder on or off. The TV's copy changes only once the server has agreed. */
    fun toggleReminder(title: TitleDetail) = scope.launch {
        val id = profileId ?: return@launch
        val reminder = Reminder(title.mediaType, title.tmdbId, title.title, title.releaseDate)
        val wanted = reminders.none { it.key == reminder.key }
        runCatching { api.setReminder(id, title.mediaType, title.tmdbId, wanted) }
            .onSuccess {
                val others = reminderStore.get(id).filterNot { it.key == reminder.key }
                saveReminders(id, if (wanted) others + reminder else others)
            }
            .onFailure { error = it.message ?: "Couldn't change the reminder. Try again." }
    }
    /** An announced reminder has done its job, on this TV and on the server. */
    fun finishReminder(reminder: Reminder) {
        val id = profileId ?: return
        releasedReminders = releasedReminders.filterNot { it.key == reminder.key }
        saveReminders(id, reminders.filterNot { it.key == reminder.key })
        scope.launch { runCatching { api.setReminder(id, reminder.mediaType, reminder.tmdbId, false) } }
    }
    fun saveSearch(term: String) {
        val id = profileId ?: return
        recentSearches = withRecentSearch(recentSearches, term).also { recentStore.set(id, it) }
    }
    fun loadHome(id: String) = scope.launch {
        error = null
        if (homeLoadedFor != id) {
            homeLoadedFor = null
            continueCards = emptyList()
            releasedReminders = emptyList()
            reminders = reminderStore.get(id)
            recentSearches = recentStore.get(id)
        }
        profileId = id; loading = true
        runCatching { api.home(id) }
            .onSuccess { data ->
                rows = data.rows
                billboard = data.billboard
                autoplayPreviews = data.autoplayPreviews
                // Home goes up first; the list state and missing card artwork fill in after.
                screen = TvScreen.Home
                loading = false
                continueCards = data.rows.firstOrNull { it.id == "continue" }?.items.orEmpty()
                homeLoadedFor = id
                checkReminders(id)
                scope.launch {
                    runCatching { api.myList(id) }.onSuccess { list ->
                        myListKeys = list.map { "${it.mediaType}:${it.tmdbId}" }.toSet()
                    }
                }
                val missingContinue = data.rows.firstOrNull { it.id == "continue" }?.items.orEmpty()
                    .filter { it.poster.isNullOrBlank() || it.year.isNullOrBlank() }
                if (missingContinue.isNotEmpty()) {
                    scope.launch {
                        val hydrated = kotlinx.coroutines.coroutineScope {
                            missingContinue.map { card ->
                                async { card to runCatching { api.detail(card.mediaType, card.tmdbId, id) }.getOrNull() }
                            }.awaitAll().toMap()
                        }
                        fun withArtwork(card: MediaCard): MediaCard {
                            val detailCard = hydrated[card] ?: return card
                            return card.copy(
                                poster = card.poster ?: detailCard.poster,
                                backdrop = card.backdrop ?: detailCard.backdrop,
                                year = card.year ?: detailCard.year,
                            )
                        }
                        rows = rows.map { row -> if (row.id != "continue") row else row.copy(items = row.items.map(::withArtwork)) }
                        if (homeLoadedFor == id) continueCards = continueCards.map(::withArtwork)
                    }
                }
                Log.d(
                    "StreammoreHero",
                    "billboard=${data.billboard?.title} type=${data.billboard?.mediaType} " +
                        "trailerKey=${data.billboard?.trailerKey} autoplayPreviews=${data.autoplayPreviews}",
                )
                if (!hints.seen("long_press")) {
                    hints.markSeen("long_press")
                    tip = "Tip: hold OK on any title for more options"
                }
            }
            .onFailure { error = it.message ?: "Could not load Home" }
        loading = false
    }
    fun loadCards(mediaType: String) = scope.launch {
        val id = profileId ?: return@launch
        error = null
        loading = true
        runCatching {
            val page = api.browse(mediaType, id, 1)
            val genres = api.genres(id)[mediaType].orEmpty()
            page to genres
        }.onSuccess { (page, genres) ->
            cards = page.items
            browsePage = page.page
            browseTotalPages = page.totalPages
            browseTotalResults = page.totalResults
            browseGenres = genres
            browseGenreId = null
            screen = TvScreen.Browse(mediaType)
        }.onFailure { error = it.message ?: "Could not load catalogue" }
        loading = false
    }
    fun loadBrowseGenre(mediaType: String, genre: GenreOption?) = scope.launch {
        val id = profileId ?: return@launch
        error = null
        loading = true
        runCatching {
            if (genre == null) api.browse(mediaType, id, 1) else api.genre(mediaType, genre.id, id, 1)
        }.onSuccess { page ->
            cards = page.items
            browsePage = page.page
            browseTotalPages = page.totalPages
            browseTotalResults = page.totalResults
            browseGenreId = genre?.id
        }.onFailure { error = it.message ?: "Could not filter catalogue" }
        loading = false
    }
    fun loadMoreBrowse(mediaType: String) = scope.launch {
        val id = profileId ?: return@launch
        if (browseLoadingMore || browsePage >= browseTotalPages) return@launch
        browseLoadingMore = true
        runCatching {
            val nextPage = browsePage + 1
            if (browseGenreId == null) api.browse(mediaType, id, nextPage)
            else api.genre(mediaType, browseGenreId!!, id, nextPage)
        }.onSuccess { page ->
            cards = cards + page.items
            browsePage = page.page
            browseTotalPages = page.totalPages
            browseTotalResults = page.totalResults
        }.onFailure { error = it.message ?: "Could not load more titles" }
        browseLoadingMore = false
    }
    fun openDetail(card: MediaCard) = scope.launch {
        val id = profileId ?: return@launch
        error = null
        loading = true; detail = null; episodes = emptyList(); detailReturn = screen; screen = TvScreen.Detail(card.mediaType, card.tmdbId)
        runCatching { api.detail(card.mediaType, card.tmdbId, id) }
            .onSuccess { loaded ->
                detail = loaded
                // Open the season containing the saved episode so the detail page
                // and its Play button agree about the resume location.
                val first = loaded.seasons.firstOrNull()
                val resumeSeason = loaded.resumeSeason ?: first?.number
                if (loaded.mediaType == "tv" && resumeSeason != null) {
                    runCatching { api.season(loaded.tmdbId, resumeSeason, id) }.onSuccess { episodes = it }
                }
            }
            .onFailure { error = it.message ?: "Could not load title" }
        loading = false
            }
            fun openCalendarEntry(entry: CalendarEntry) = openDetail(calendarCard(entry))
            fun loadUpcoming() = scope.launch {
                val id = profileId ?: return@launch
                error = null
                screen = TvScreen.Upcoming; loading = true
                runCatching { api.calendar(id) }.onSuccess { upcoming = it }
                    .onFailure { error = it.message ?: "Could not load upcoming episodes" }
                loading = false
            }
            fun loadLiveFavourites() {
                val id = profileId ?: return
                scope.launch {
                    // A 403 or a channel that left the catalogue only costs the star
                    // state; the channel grid must still come up.
                    runCatching { api.liveFavourites(id) }.onSuccess { liveFavouriteIds = it }
                }
            }
            fun toggleLiveFavourite(channel: LiveChannel) {
                val id = profileId ?: return
                val pinned = isFavourite(liveFavouriteIds, channel)
                scope.launch {
                    runCatching {
                        if (pinned) api.removeLiveFavourite(id, channel.channelId)
                        else api.addLiveFavourite(id, channel.channelId)
                    }
                        .onSuccess { liveFavouriteIds = it }
                        .onFailure { error = it.message ?: "Could not update favourites" }
                }
            }
            fun openPerson(card: Person) = scope.launch {
                val id = profileId ?: return@launch
                error = null; person = null; personLoading = true
                personReturn = screen
                screen = TvScreen.Person(card.id)
                runCatching { api.person(card.id, id) }
                    .onSuccess { person = it }
                    .onFailure { error = it.message ?: "Could not load this person" }
                personLoading = false
            }
            fun play(
        mediaType: String,
        tmdbId: Int,
        title: String,
        season: Int? = null,
        episode: Int? = null,
        nextEpisode: NextEpisodeInfo? = null,
        initialPositionMs: Long? = null,
        introEndSeconds: Long? = null,
        recapEndSeconds: Long? = null,
        poster: String? = null,
        backdrop: String? = null,
        year: String? = null,
        retries: Int = 0,
    ) = scope.launch {
        val id = profileId ?: return@launch
        if (mediaType == "tv") recaches.clearWhenWatched(id, tmdbId, season, episode)
        val playbackId = "${System.currentTimeMillis()}-${mediaType}-${tmdbId}"
        val startedFromPlayer = screen is TvScreen.Player
        error = null
        nextEpisodeError = null
        playerReturn = if (startedFromPlayer) playerReturn else screen
        loading = true
        var attempt = 0
        var resolved: TvScreen.Player? = null
        var lastReason: String? = null
        var lastMessage: String? = null
        while (resolved == null) {
            attempt += 1
            runCatching {
                val result = api.resolveStreams(mediaType, tmdbId, id, playbackId, season, episode)
                val source = result.sources.firstOrNull() ?: run {
                    lastReason = result.reason
                    throw IllegalStateException(resolveFailureMessage(result.reason))
                }
                val tvSource = source.tvUrl()
                val subs = runCatching { api.subtitles(mediaType, tmdbId, season, episode) }.getOrDefault(emptyList())
                TvScreen.Player(
                    tvSource,
                    title,
                    subs,
                    nextEpisode?.copy(tmdbId = tmdbId),
                    mediaType,
                    tmdbId,
                    season,
                    episode,
                    initialPositionMs,
                    result.sources,
                    introEndSeconds,
                    recapEndSeconds,
                    poster,
                    backdrop,
                    year,
                    playbackId = playbackId,
                )
            }.onSuccess { resolved = it }
                .onFailure { lastMessage = it.message ?: "Could not resolve playback" }
            // Exhausted Xtream capacity clears within seconds of the previous
            // episode releasing its connection, so an advancing episode gets a
            // couple of spaced retries instead of failing once and going silent.
            val canRetry = resolved == null && attempt <= retries && isRetryableResolveReason(lastReason)
            if (!canRetry) break
            delay(1_500L * attempt)
        }
        val finished = resolved
        if (finished != null) {
            nextEpisodeError = null
            screen = finished
        } else if (startedFromPlayer) {
            // The player keeps its surface, so the failure has to be actionable there.
            nextEpisodeError = lastMessage ?: "Could not start the next episode"
        } else {
            error = lastMessage ?: "Could not resolve playback"
        }
        loading = false
    }
    fun playTrailer(mediaType: String, tmdbId: Int, title: String) = scope.launch {
        error = null
        playerReturn = screen
        loading = true
        runCatching {
            val trailer = api.trailerPlayback(mediaType, tmdbId)
                ?: error("No trailer is available for this title")
            TvScreen.Player(
                source = trailer.videoUrl,
                title = "$title — Trailer",
                mediaType = null,
                tmdbId = null,
                sources = listOf(StreamSource("Trailer", "Trailer", trailer.videoUrl)),
                audioSource = trailer.audioUrl,
            )
        }.onSuccess { screen = it }
            .onFailure { error = it.message ?: "Could not load trailer" }
        loading = false
    }

    /** Plays a title from where this profile left off: what its Play button does. */
    fun playFromDetail(active: TitleDetail) {
        if (active.mediaType == "tv") {
            val resumeSeason = active.resumeSeason ?: 1
            val resumeEpisode = active.resumeEpisode ?: 1
            val completedTarget = if (active.progress >= 0.95 && !active.resumeNext) {
                nextEpisodeAfter(episodes, resumeSeason, resumeEpisode, active.seasons)
            } else {
                null
            }
            if (completedTarget != null) {
                scope.launch {
                    val targetEpisodes = profileId?.let { id ->
                        runCatching { api.season(active.tmdbId, completedTarget.season, id) }.getOrDefault(emptyList())
                    } ?: emptyList()
                    if (targetEpisodes.isNotEmpty()) episodes = targetEpisodes
                    val targetEpisode = targetEpisodes.firstOrNull { it.number == completedTarget.episode }
                    play(
                        "tv",
                        active.tmdbId,
                        active.title,
                        completedTarget.season,
                        completedTarget.episode,
                        nextEpisodeAfter(targetEpisodes, completedTarget.season, completedTarget.episode, active.seasons),
                        targetEpisode?.positionMs,
                        active.introEndSeconds,
                        active.recapEndSeconds,
                        poster = active.poster,
                        backdrop = active.backdrop,
                        year = active.year,
                    )
                }
            } else {
                play(
                    "tv",
                    active.tmdbId,
                    active.title,
                    resumeSeason,
                    resumeEpisode,
                    nextEpisodeAfter(episodes, resumeSeason, resumeEpisode, active.seasons),
                    active.resumePositionMs,
                    active.introEndSeconds,
                    active.recapEndSeconds,
                    poster = active.poster,
                    backdrop = active.backdrop,
                    year = active.year,
                )
            }
        } else {
            play("movie", active.tmdbId, active.title, initialPositionMs = active.resumePositionMs, introEndSeconds = active.introEndSeconds, recapEndSeconds = active.recapEndSeconds, poster = active.poster, backdrop = active.backdrop, year = active.year)
        }
    }
    /** Opens the title's page and starts it, so Back from the player lands on that page. */
    fun openAndPlay(card: MediaCard) = scope.launch {
        // Reached from the TV's home screen, the app may still be in the middle of something else.
        if (screen is TvScreen.Player) screen = playerReturn ?: TvScreen.Home
        openDetail(card).join()
        val loaded = detail?.takeIf { it.mediaType == card.mediaType && it.tmdbId == card.tmdbId } ?: return@launch
        if (screen == TvScreen.Detail(card.mediaType, card.tmdbId) && !isNotYetReleased(loaded.releaseDate)) playFromDetail(loaded)
    }
    fun surpriseMe() = scope.launch {
        val id = profileId ?: return@launch
        if (loading) return@launch
        error = null
        loading = true
        var pick: MediaCard? = null
        var failure: Throwable? = null
        // My List can hold titles that are not out yet, so a few picks may be needed.
        repeat(4) {
            if (pick != null || failure != null) return@repeat
            runCatching { api.random(id) }
                .onSuccess { card -> pick = card.takeUnless { isNotYetReleasedYear(it.year) } }
                .onFailure { failure = it }
        }
        loading = false
        val chosen = pick
        when {
            chosen != null -> openAndPlay(chosen)
            (failure as? ApiException)?.status == 404 || failure == null -> error = "Nothing to pick from yet. Add something to My List first."
            else -> error = failure?.message ?: "Couldn't pick something. Try again."
        }
    }

    // A tile on the TV's home screen was opened. It waits for sign-in, then for that
    // profile's Home, asking for the PIN where the profile picker would.
    LaunchedEffect(resumeLink, profiles, homeLoadedFor) {
        val link = resumeLink ?: return@LaunchedEffect
        val profile = profiles.firstOrNull { it.id == link.profileId }
        when {
            profiles.isEmpty() -> Unit
            profile == null -> onResumeLinkUsed()
            homeLoadedFor == link.profileId -> {
                openAndPlay(MediaCard(link.mediaType, link.tmdbId, ""))
                onResumeLinkUsed()
            }
            profile.kids && profile.hasPin -> {
                pendingProfile = profile
                screen = TvScreen.ProfilePin(profile.id)
            }
            else -> loadHome(profile.id)
        }
    }

    fun loadLive() = scope.launch {
        if (!liveTvEnabled) {
            screen = TvScreen.Home
            return@launch
        }
        val id = profileId ?: return@launch
        error = null
        screen = TvScreen.Live; loading = true
        runCatching { api.liveChannels(id) }.onSuccess { liveChannels = it }
                    .onFailure { error = it.message ?: "Could not load Live TV" }
                loadLiveFavourites()
                loading = false
    }
    fun playLive(channel: LiveChannel) = scope.launch {
        if (!liveTvEnabled) {
            screen = TvScreen.Home
            return@launch
        }
        val id = profileId
        val playbackId = "${System.currentTimeMillis()}-live-${channel.channelId}"
        playerReturn = screen
        error = null; loading = true
        runCatching { api.liveStreams(channel.channelId, id, playbackId).firstOrNull() ?: error("This channel is temporarily unavailable") }
            .onSuccess {
                screen = TvScreen.Player(
                    it.url,
                    channel.name,
                    playbackId = playbackId,
                    liveProgramTitle = channel.nowPlaying?.title,
                    liveNextProgramTitle = channel.nextPlaying?.title,
                    liveNextProgramStartMs = channel.nextPlaying?.startMs,
                    liveChannelId = channel.channelId,
                )
            }
            .onFailure { error = it.message ?: "This channel is temporarily unavailable" }
        loading = false
    }
    fun loadMyList() = scope.launch {
        profileId?.let { id -> loading = true; runCatching { api.myList(id) }.onSuccess { cards = it; myListKeys = it.map { card -> "${card.mediaType}:${card.tmdbId}" }.toSet(); screen = TvScreen.MyList }.onFailure { error = it.message }; loading = false }
    }
    fun loadNewHot() = scope.launch {
        val id = profileId ?: return@launch
        val cachedTrending = rows.filter { it.id == "trending" }
        error = null
        loading = true
        runCatching {
            val newHotRows = api.newHot(id)
            val homeRows = cachedTrending.ifEmpty { api.home(id).rows.filter { it.id == "trending" } }
            newHotRowsWithTrending(newHotRows, homeRows)
        }
            .onSuccess {
                rows = it
                screen = TvScreen.NewHot
                saveReminders(id, mergeServerReminders(reminders, it.flatMap { row -> row.items }))
            }
            .onFailure { error = it.message ?: "Could not load New & Hot" }
        loading = false
    }

    fun cardKey(card: MediaCard): String = "${card.mediaType}:${card.tmdbId}"
    fun toggleCardList(card: MediaCard) = scope.launch {
        val id = profileId ?: return@launch
        runCatching { api.toggleList(id, card) }
            .onSuccess { added ->
                val key = cardKey(card)
                myListKeys = if (added) myListKeys + key else myListKeys - key
                if (!added && screen is TvScreen.MyList) cards = cards.filterNot { cardKey(it) == key }
                contextCard = null
            }
            .onFailure { error = it.message ?: "Could not update My List" }
    }
    fun removeCardProgress(card: MediaCard) = scope.launch {
        val id = profileId ?: return@launch
        runCatching { api.removeProgress(id, card.mediaType, card.tmdbId) }
            .onSuccess {
                rows = rows.map { row ->
                    if (row.id == "continue") row.copy(items = row.items.filterNot { cardKey(it) == cardKey(card) }) else row
                }.filter { it.items.isNotEmpty() }
                detail = detail?.takeIf { it.mediaType == card.mediaType && it.tmdbId == card.tmdbId }
                    ?.copy(progress = 0.0, resumePositionMs = null, resumeSeason = null, resumeEpisode = null, resumeNext = false)
                    ?: detail
                continueCards = continueCards.filterNot { cardKey(it) == cardKey(card) }
                contextCard = null
            }
            .onFailure { error = it.message ?: "Could not remove viewing progress" }
    }
    fun markCardWatched(card: MediaCard) = scope.launch {
        val id = profileId ?: return@launch
        runCatching { api.markWatched(id, card) }
            .onSuccess {
                // A finished title leaves Continue Watching, same as one watched to the end.
                rows = rows.map { row ->
                    if (row.id == "continue") row.copy(items = row.items.filterNot { cardKey(it) == cardKey(card) }) else row
                }.filter { it.items.isNotEmpty() }
                detail = detail?.takeIf { it.mediaType == card.mediaType && it.tmdbId == card.tmdbId }
                    ?.copy(progress = 1.0, resumePositionMs = null)
                    ?: detail
                continueCards = continueCards.filterNot { cardKey(it) == cardKey(card) }
                contextCard = null
            }
            .onFailure { error = it.message ?: "Could not mark as watched" }
    }

    fun startUpdate() {
        val update = availableUpdate ?: return
        if (updateBusy) return
        scope.launch {
            updateBusy = true
            updateError = null
            runCatching { downloadAndInstallUpdate(context, update) }
                .onFailure { updateError = it.message ?: "Could not start the update" }
            updateBusy = false
        }
    }
    fun checkForUpdateNow() {
        if (updateChecking) return
        scope.launch {
            updateChecking = true
            updateCheckMessage = null
            runCatching { checkForAppUpdate() }
                .onSuccess {
                    availableUpdate = it
                    updateDismissed = false
                    updateCheckMessage = if (it == null) "You're on the latest version" else null
                }
                .onFailure { updateCheckMessage = it.message ?: "Could not check for updates" }
            updateChecking = false
        }
    }

    fun updatePlaybackUi(current: TvScreen.Player, position: Long, duration: Long) {
        if (duration <= 0L || current.mediaType == null || current.tmdbId == null) return
        val percent = (position.toDouble() / duration.toDouble()).coerceIn(0.0, 1.0)
        if (current.mediaType == "tv" && current.season != null && current.episode != null) {
            episodes = episodes.map { item ->
                if (item.number == current.episode) item.copy(
                    progress = percent,
                    watched = percent >= 0.95,
                    positionMs = position,
                ) else item
            }
            detail?.takeIf { it.tmdbId == current.tmdbId }?.let { loaded ->
                detail = loaded.copy(
                    progress = percent,
                    resumePositionMs = position.takeIf { percent > 0.02 && percent < 0.95 },
                    resumeSeason = current.season,
                    resumeEpisode = current.episode,
                )
            }
        }
        val baseCard = MediaCard(
            mediaType = current.mediaType,
            tmdbId = current.tmdbId,
            title = current.title,
            poster = current.poster,
            backdrop = current.backdrop,
            year = current.year,
            percent = percent,
            season = current.season,
            episode = current.episode,
        )
        val card = if (percent >= 0.95 && current.nextEpisode != null) {
            baseCard.copy(
                percent = 0.0,
                season = current.nextEpisode.season,
                episode = current.nextEpisode.episode,
                sub = current.nextEpisode.title,
            )
        } else {
            baseCard
        }
        val startsNext = card !== baseCard
        continueCards = withContinueCard(
            continueCards,
            card.copy(
                title = detail?.takeIf { it.tmdbId == current.tmdbId && it.mediaType == current.mediaType }?.title ?: card.title,
                episodeTitle = if (startsNext) current.nextEpisode?.title else episodes.firstOrNull { it.number == current.episode }?.name,
                positionSeconds = if (startsNext) 0.0 else position / 1000.0,
                durationSeconds = if (startsNext) null else duration / 1000.0,
                updatedAtMs = System.currentTimeMillis(),
            ),
        )
        val key = cardKey(card)
        val continueRow = rows.firstOrNull { it.id == "continue" }
        rows = if (continueRow == null) {
            listOf(HomeRow("continue", "Continue Watching", listOf(card))) + rows
        } else {
            rows.map { row ->
                if (row.id == "continue") row.copy(items = listOf(card) + row.items.filterNot { cardKey(it) == key }) else row
            }
        }
    }

    fun navigate(target: TvScreen) {
        error = null
        when (target) {
            TvScreen.Home -> profileId?.let { loadHome(it) }
            is TvScreen.Browse -> loadCards(target.mediaType)
            TvScreen.MyList -> loadMyList()
            TvScreen.NewHot -> loadNewHot()
            TvScreen.Upcoming -> loadUpcoming()
            TvScreen.Surprise -> surpriseMe()

            TvScreen.Live -> loadLive()
            TvScreen.Search, TvScreen.Profiles -> screen = target
            else -> screen = target
        }
    }

    LaunchedEffect(Unit) {
        runCatching { api.me() }.onSuccess { response ->
            liveTvEnabled = accountHasLiveTvAccess(response)
            loadProfiles()
        }.onFailure {
            // Signed out: the TV's home screen must not keep showing what was watched here.
            if ((it as? ApiException)?.status == 401) watchNext.clear()
        }
        runCatching { checkForAppUpdate() }
            .onSuccess { availableUpdate = it }
    }

    MaterialTheme(colorScheme = StreammoreScheme) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            Box(Modifier.fillMaxSize()) {
                routeStateHolder.SaveableStateProvider(routeStateKey(screen)) {
                    when (val current = screen) {
                    TvScreen.Login -> LoginFlow(loading, error,
                        start = api::startDeviceLogin, poll = api::pollDeviceLogin, cancel = api::cancelDeviceLogin,
                        onApproved = { response ->
                            liveTvEnabled = accountHasLiveTvAccess(response)
                            screen = TvScreen.Profiles
                            loadProfiles()
                        },
                        onLogin = { email, password -> scope.launch { error = null; loading = true; runCatching { api.login(email, password) }.onSuccess { response ->
                            liveTvEnabled = accountHasLiveTvAccess(response)
                            loadProfiles()
                        }.onFailure { error = it.message ?: "Sign-in failed" }; loading = false } },
                    )
                    TvScreen.Profiles -> ProfileScreen(
                        profiles,
                        error,
                        focusProfileId = newProfileId,
                        onAdd = { error = null; screen = TvScreen.AddProfile },
                    ) { profile ->
                        newProfileId = null
                        if (profile.kids && profile.hasPin) {
                            pendingProfile = profile
                            screen = TvScreen.ProfilePin(profile.id)
                        } else loadHome(profile.id)
                    }
                    TvScreen.AddProfile -> AddProfileScreen(
                        // Not recomputed when the new profile joins the list.
                        initialAvatar = remember { suggestedAvatar(profiles) },
                        saving = profileSaving,
                        error = error,
                        onCancel = { error = null; screen = TvScreen.Profiles },
                        onCreate = ::createProfile,
                    )
                    is TvScreen.ProfilePin -> {
                        val profile = pendingProfile ?: profiles.firstOrNull { it.id == current.profileId }
                        if (profile == null) ProfileScreen(profiles, error) { loadHome(it.id) }
                        else ProfilePinScreen(profile, error) { pin ->
                            scope.launch {
                                loading = true
                                runCatching { api.unlockProfile(profile.id, pin) }
                                    .onSuccess { pendingProfile = null; loadHome(profile.id) }
                                    .onFailure { error = it.message ?: "Incorrect profile PIN" }
                                loading = false
                            }
                        }
                    }
                    TvScreen.Home -> AppShell(screen, ::navigate, profiles.firstOrNull { it.id == profileId }, showLiveTv = liveTvEnabled) {
                        HomeScreen(
                            rows = rows,
                            billboard = billboard,
                            autoplayPreviews = autoplayPreviews,
                            onCard = ::openDetail,
                            onLongCard = { contextCard = it },
                            onPlayBillboard = { hero ->
                                // Movies play straight away; a series needs an episode
                                // choice, so it opens its detail page (as the browser does).
                                if (hero.mediaType == "movie") play("movie", hero.tmdbId, hero.title)
                                else openDetail(hero.toCard())
                            },
                            loadTrailer = { hero ->
                                runCatching { api.trailer(hero.mediaType, hero.tmdbId) }.getOrNull()
                            },
                        )
                    }
                    is TvScreen.Browse -> AppShell(screen, ::navigate, profiles.firstOrNull { it.id == profileId }, showLiveTv = liveTvEnabled) {
                        BrowseScreen(
                            title = if (current.mediaType == "tv") "TV Shows" else "Movies",
                            cards = cards,
                            genres = browseGenres,
                            selectedGenreId = browseGenreId,
                            page = browsePage,
                            totalPages = browseTotalPages,
                            totalResults = browseTotalResults,
                            loadingMore = browseLoadingMore,
                            onGenre = { loadBrowseGenre(current.mediaType, it) },
                            onLoadMore = { loadMoreBrowse(current.mediaType) },
                            onCard = ::openDetail,
                            onLongCard = { contextCard = it },
                        )
                    }
                    TvScreen.Search -> AppShell(screen, ::navigate, profiles.firstOrNull { it.id == profileId }, showLiveTv = liveTvEnabled) {
                        SearchScreen(
                            onCard = ::openDetail,
                            onLongCard = { contextCard = it },
                            onSearch = { query -> profileId?.let { id -> api.search(query, id) } ?: emptyList() },
                            recentSearches = recentSearches,
                            onSearchUsed = ::saveSearch,
                            onClearRecent = {
                                recentSearches = emptyList()
                                profileId?.let { recentStore.set(it, emptyList()) }
                            },
                        )
                    }
                    TvScreen.Updates -> AppShell(screen, ::navigate, profiles.firstOrNull { it.id == profileId }, showLiveTv = liveTvEnabled) {
                        val activeProfile = profiles.firstOrNull { it.id == profileId }
                        UpdatesScreen(
                            currentVersion = BuildConfig.VERSION_NAME,
                            available = availableUpdate,
                            checking = updateChecking,
                            checkMessage = updateCheckMessage,
                            busy = updateBusy,
                            error = updateError,
                            onCheck = ::checkForUpdateNow,
                            onInstall = ::startUpdate,
                            profileName = activeProfile?.name,
                            preferredSource = activeProfile?.preferredSource ?: "auto",
                            sourceOptions = sourceOptions,
                            saving = sourceSaving,
                            onSelectSource = ::savePreferredSource,
                        )
                    }
                    TvScreen.NewHot -> AppShell(screen, ::navigate, profiles.firstOrNull { it.id == profileId }, showLiveTv = liveTvEnabled) { NewHotScreen(rows, ::openDetail, { contextCard = it }) }
                    TvScreen.MyList -> AppShell(screen, ::navigate, profiles.firstOrNull { it.id == profileId }, showLiveTv = liveTvEnabled) { GridScreen("My List", cards, ::openDetail, { contextCard = it }) }

                    TvScreen.Live -> AppShell(screen, ::navigate, profiles.firstOrNull { it.id == profileId }, showLiveTv = liveTvEnabled) {
                        LiveScreen(
                            liveChannels, error, ::playLive, ::loadLive,
                            favouriteIds = liveFavouriteIds,
                            onToggleFavourite = ::toggleLiveFavourite,
                        )
                    }
                    TvScreen.Surprise -> Unit
                    TvScreen.Upcoming -> AppShell(screen, ::navigate, profiles.firstOrNull { it.id == profileId }, showLiveTv = liveTvEnabled) {
                        UpcomingScreen(upcoming, error, ::openCalendarEntry)
                    }
                    is TvScreen.Person -> AppShell(screen, ::navigate, profiles.firstOrNull { it.id == profileId }, showLiveTv = liveTvEnabled) {
                        when {
                            personLoading && person == null -> LoadingScreen(error)
                            person == null -> LoadingScreen(error ?: "Could not load this person")
                            else -> PersonScreen(
                                person!!, error,
                                onBack = { screen = personReturn },
                                onCard = ::openDetail,
                            )
                        }
                    }
                    is TvScreen.Detail -> {
                        val active = detail
                        if (active == null) LoadingScreen(error) else DetailScreen(
                            active,
                            episodes,
                            error,
                            { screen = detailReturn ?: TvScreen.Home; detailReturn = null },
                            { playFromDetail(active) },
                            { season -> profileId?.let { id -> scope.launch { runCatching { api.season(active.tmdbId, season, id) }.onSuccess { episodes = it }.onFailure { error = it.message ?: "Could not load episodes" } } } },
                            { season, episode ->
                                play(
                                    "tv",
                                    active.tmdbId,
                                    active.title,
                                    season,
                                    episode,
                                    nextEpisodeAfter(episodes, season, episode, active.seasons),
                                    episodes.firstOrNull { it.number == episode }?.positionMs,
                                    active.introEndSeconds,
                                    active.recapEndSeconds,
                                    poster = active.poster,
                                    backdrop = active.backdrop,
                                    year = active.year,
                                )
                            },
                            { profileId?.let { id -> scope.launch { val added = api.toggleList(id, MediaCard(active.mediaType, active.tmdbId, active.title, active.poster, active.backdrop, active.year, active.rating)); detail = active.copy(inMyList = added) } } },
                            { playTrailer(active.mediaType, active.tmdbId, active.title) },
                            { value -> profileId?.let { id -> scope.launch { detail = active.copy(myRating = api.rate(id, active.mediaType, active.tmdbId, value)) } } },
                                                        onPerson = ::openPerson,
                                                        onCollectionPart = ::openDetail,
                                                        recacheStatus = { season, episode -> recaches.status(profileId, active.tmdbId, season, episode) },
                                                        onRecache = { season, episode ->
                                                            val id = profileId
                                                            if (id != null) scope.launch {
                                                                val key = recacheKey(id, active.tmdbId, season, episode)
                                                                runCatching { api.recacheEpisode(id, active.tmdbId, season, episode) }
                                                                    .onSuccess { job -> recaches.put(key, RecacheStatus(job, RecacheState.Running, stage = "resolving")) }
                                                                    .onFailure { error = it.message ?: "Couldn't start the recache. Try again." }
                                                            }
                                                        },
                            reminded = reminders.any { it.key == "${active.mediaType}:${active.tmdbId}" },
                            onRemind = { toggleReminder(active) },
                                                    )
                    }
                    is TvScreen.Player -> PlayerScreen(
                        current.source,
                        current.title,
                        current.season,
                        current.episode,
                        current.subtitles,
                        api.sessionCookie(),
                        current.nextEpisode,
                        current.sources,
                        episodes,
                        { selected, position ->
                            screen = current.copy(source = selected.tvUrl(), initialPositionMs = position)
                        },
                        { selectedEpisode ->
                            if (current.season != null) {
                                play("tv", current.tmdbId ?: 0, current.title, current.season, selectedEpisode.number, nextEpisodeAfter(episodes, current.season, selectedEpisode.number, detail?.seasons.orEmpty()), selectedEpisode.positionMs, poster = current.poster, backdrop = current.backdrop, year = current.year, retries = 2)
                            }
                        },
                        current.initialPositionMs,
                        current.introEndSeconds,
                        current.recapEndSeconds,
                        current.tmdbId,
                        current.audioSource,
                        { position, duration ->
                            updatePlaybackUi(current, position, duration)
                            val profile = profileId
                            val mediaType = current.mediaType
                            val tmdbId = current.tmdbId
                            if (profile != null && mediaType != null && tmdbId != null) {
                                scope.launch {
                                    runCatching {
                                        api.saveProgress(
                                            profileId = profile,
                                            mediaType = mediaType,
                                            tmdbId = tmdbId,
                                            title = current.title,
                                            position = position,
                                            duration = duration,
                                            season = current.season,
                                            episode = current.episode,
                                            upNext = current.nextEpisode,
                                            poster = current.poster,
                                            backdrop = current.backdrop,
                                            year = current.year,
                                            playbackId = current.playbackId,
                                        )
                                    }
                                }
                            }
                        },
                        { next ->
                            scope.launch {
                                val crossesSeason = next.season != current.season
                                val nextSeasonEpisodes = if (crossesSeason) {
                                    profileId?.let { id -> runCatching { api.season(next.tmdbId, next.season, id) }.getOrDefault(emptyList()) }
                                        ?: emptyList()
                                } else {
                                    emptyList()
                                }
                                if (nextSeasonEpisodes.isNotEmpty()) episodes = nextSeasonEpisodes
                                val activeEpisodes = if (crossesSeason) nextSeasonEpisodes else episodes
                                val nextEpisode = activeEpisodes.firstOrNull { it.number == next.episode }
                                play(
                                    "tv",
                                    next.tmdbId,
                                    nextEpisode?.name ?: next.title,
                                    next.season,
                                    next.episode,
                                    nextEpisodeAfter(activeEpisodes, next.season, next.episode, detail?.seasons.orEmpty()),
                                    nextEpisode?.positionMs,
                                    poster = current.poster,
                                    backdrop = current.backdrop,
                                    year = current.year,
                                    // Advancing right after an episode ends is when
                                    // Xtream accounts are most likely to be full.
                                    retries = 2,
                                )
                            }
                        },
                        onBack = {
                            unattendedEpisodes = 0
                            screen = playerReturn ?: TvScreen.Home
                            playerReturn = null
                            nextEpisodeError = null
                        },
                        liveProgramTitle = current.liveProgramTitle,
                        liveNextProgramTitle = current.liveNextProgramTitle,
                        liveNextProgramStartMs = current.liveNextProgramStartMs,
                        nextEpisodeError = nextEpisodeError,
                        // Nothing follows a movie, or a series' last episode, so the
                        // player returns to this detail page when it ends. Trailers and
                        // Live TV carry no media type and keep the player.
                        autoExitWhenFinished = shouldExitWhenFinished(current.mediaType, current.nextEpisode != null),
                        preferredAudioLanguage = profileId?.let { playbackPrefs.get(it).audioLanguage },
                        preferredSubtitleLanguage = profileId?.let { playbackPrefs.get(it).subtitleLanguage },
                        onAudioLanguageChosen = { language -> profileId?.let { playbackPrefs.setAudioLanguage(it, language) } },
                        onSubtitleChosen = { language -> profileId?.let { playbackPrefs.setSubtitleLanguage(it, language) } },
                        unattendedEpisodes = unattendedEpisodes,
                        onUnattendedEpisodes = { unattendedEpisodes = it },
                    )
                }
                }
                if (loading && screen !is TvScreen.Player) CircularProgressIndicator(Modifier.align(Alignment.Center), color = Purple)
                if (error != null && screen !is TvScreen.Login && screen !is TvScreen.AddProfile && screen !is TvScreen.Live && screen !is TvScreen.Detail && screen !is TvScreen.Player && screen !is TvScreen.Upcoming && screen !is TvScreen.Person) {
                    var retry: (() -> Unit)? = null
                    when (val shown = screen) {
                        TvScreen.Home -> profileId?.let { id -> retry = { error = null; loadHome(id) } }
                        is TvScreen.Browse -> retry = { error = null; loadCards(shown.mediaType) }
                        TvScreen.NewHot -> retry = { error = null; loadNewHot() }
                        TvScreen.MyList -> retry = { error = null; loadMyList() }
                        else -> Unit
                    }
                    if (retry != null) BackHandler { error = null }
                    ErrorBanner(error!!, Modifier.align(Alignment.BottomCenter), onRetry = retry)
                }
                tip?.let { shown ->
                    LaunchedEffect(shown) {
                        delay(8_000)
                        tip = null
                    }
                    if (screen is TvScreen.Home && error == null) HintBanner(shown, Modifier.align(Alignment.BottomCenter))
                }
                if (availableUpdate != null && !updateDismissed) {
                    UpdatePrompt(
                        update = availableUpdate!!,
                        modifier = Modifier.align(Alignment.Center),
                        busy = updateBusy,
                        error = updateError,
                        onLater = { updateDismissed = true },
                        onUpdate = ::startUpdate,
                    )
                }
                val released = releasedReminders.firstOrNull()
                if (released != null && screen is TvScreen.Home && contextCard == null && resumeLink == null &&
                    (availableUpdate == null || updateDismissed)
                ) {
                    TvQuestionDialog(
                        title = "Out now",
                        message = "${released.title} was released${formatReleaseDate(released.releaseDate)?.let { " on $it" }.orEmpty()}. You asked to be reminded.",
                        confirm = "View",
                        dismiss = "Close",
                        onConfirm = {
                            finishReminder(released)
                            openDetail(MediaCard(released.mediaType, released.tmdbId, released.title))
                        },
                        onDismiss = { finishReminder(released) },
                    )
                }
                if (contextCard != null && (availableUpdate == null || updateDismissed)) {
                    val selected = contextCard!!
                    CardActionMenu(
                        card = selected,
                        inMyList = myListKeys.contains("${selected.mediaType}:${selected.tmdbId}"),
                        canRemoveProgress = selected.percent > 0.0 || selected.season != null || selected.episode != null,
                        modifier = Modifier.align(Alignment.Center),
                        onDismiss = { contextCard = null },
                        onToggleList = { toggleCardList(selected) },
                        onRemoveProgress = { removeCardProgress(selected) },
                        onMarkWatched = { markCardWatched(selected) },
                    )
                }

            }
        }
    }
}

// ── Shell ────────────────────────────────────────────────────────────────────

@Composable
internal fun AppShell(
    screen: TvScreen,
    navigate: (TvScreen) -> Unit,
    profile: Profile?,
    showLiveTv: Boolean = true,
    content: @Composable () -> Unit,
) {
    var profileMenuOpen by remember { mutableStateOf(false) }
    val switchProfileFocus = remember { FocusRequester() }
    val allDestinations = listOf(
        SideNavDestination("search", "Search", R.drawable.ic_search, TvScreen.Search, screen is TvScreen.Search),
        SideNavDestination("home", "Home", R.drawable.ic_nav_home, TvScreen.Home, screen is TvScreen.Home),
        SideNavDestination("new-hot", "New & Hot", R.drawable.ic_nav_trending, TvScreen.NewHot, screen is TvScreen.NewHot),
        SideNavDestination("upcoming", "Upcoming", R.drawable.ic_calendar, TvScreen.Upcoming, screen is TvScreen.Upcoming),
        SideNavDestination("tv-shows", "TV Shows", R.drawable.ic_nav_tv, TvScreen.Browse("tv"), screen is TvScreen.Browse && screen.mediaType == "tv"),
        SideNavDestination("movies", "Movies", R.drawable.ic_nav_movies, TvScreen.Browse("movie"), screen is TvScreen.Browse && screen.mediaType == "movie"),
        SideNavDestination("live-tv", "Live TV", R.drawable.ic_nav_live_tv, TvScreen.Live, screen is TvScreen.Live),
        SideNavDestination("my-list", "My List", R.drawable.ic_nav_my_list, TvScreen.MyList, screen is TvScreen.MyList),
        SideNavDestination("surprise", "Surprise me", R.drawable.ic_shuffle, TvScreen.Surprise, false),
    )
    val destinations = allDestinations.filter { showLiveTv || it.key != "live-tv" }
    val navFocusRequesters = remember { allDestinations.associate { it.key to FocusRequester() } }
    var lastFocusedNavKey by rememberSaveable {
        mutableStateOf(destinations.firstOrNull { it.active }?.key ?: "home")
    }
    var focusedNavLabel by remember { mutableStateOf<String?>(null) }
    var focusedNavCenterY by remember { mutableStateOf(128.dp) }
    // Keep the provided object stable: replacing a static composition local on
    // each sidebar move invalidates the whole Home subtree, including its video.
    val returnFocusRequester = rememberUpdatedState(
        navFocusRequesters[lastFocusedNavKey] ?: navFocusRequesters.getValue("home"),
    )
    LaunchedEffect(profileMenuOpen) {
        if (profileMenuOpen) {
            repeat(4) {
                withFrameNanos { }
                runCatching { switchProfileFocus.requestFocus() }
            }
        }
    }
    BackHandler(enabled = profileMenuOpen) { profileMenuOpen = false }
    // Back from any section returns Home; only Back from Home leaves the app.
    BackHandler(enabled = screen !is TvScreen.Home && !profileMenuOpen) { navigate(TvScreen.Home) }
    Box(Modifier.fillMaxSize().background(Bg)) {
        Row(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .width(SideNavWidth)
                    .fillMaxHeight()
                    .background(Color(0xFF07050C))
                    .testTag("side-navigation-rail"),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ProfileMenuTrigger(
                    profile = profile,
                    expanded = profileMenuOpen,
                    modifier = Modifier.padding(top = 12.dp),
                ) { profileMenuOpen = true }
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(top = 20.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    destinations.forEach { destination ->
                        SideNavButton(
                            destination = destination,
                            focusRequester = navFocusRequesters.getValue(destination.key),
                            onFocusChange = { hasFocus ->
                                if (hasFocus) {
                                    lastFocusedNavKey = destination.key
                                    focusedNavLabel = destination.label
                                } else if (focusedNavLabel == destination.label) {
                                    focusedNavLabel = null
                                }
                            },
                            onFocusPosition = { focusedNavCenterY = it },
                            onClick = {
                                lastFocusedNavKey = destination.key
                                navigate(destination.route)
                            },
                        )
                    }
                }
                Image(
                    painter = painterResource(R.drawable.streammore_sidebar_logo),
                    contentDescription = "Streammore logo",
                    modifier = Modifier
                        .padding(bottom = 12.dp)
                        .size(44.dp)
                        .testTag("side-nav-brand-logo"),
                    contentScale = ContentScale.Fit,
                )
            }
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("main-app-content"),
            ) {
                CompositionLocalProvider(LocalSideNavReturnFocusRequester provides returnFocusRequester) {
                    content()
                }
            }
        }
        focusedNavLabel?.let { label ->
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = SideNavWidth - 4.dp, y = (focusedNavCenterY - 18.dp).coerceAtLeast(0.dp))
                    .zIndex(2f)
                    .testTag("focused-nav-label"),
                color = Panel,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, SideNavAccent),
                shadowElevation = 8.dp,
            ) {
                Text(
                    label,
                    color = TextPrimary,
                    fontSize = Fs.Body,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }
        if (profileMenuOpen) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = SideNavWidth + 8.dp, top = 12.dp)
                    .widthIn(min = 230.dp, max = 280.dp)
                    .testTag("profile-menu-panel"),
                color = Panel,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Purple),
                shadowElevation = 18.dp,
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(profile?.name ?: "Profile", color = TextPrimary, fontSize = Fs.Subtitle, fontWeight = FontWeight.SemiBold)
                    ProfileMenuItem("Switch profile", Modifier.focusRequester(switchProfileFocus)) {
                        profileMenuOpen = false
                        navigate(TvScreen.Profiles)
                    }
                    ProfileMenuItem("App updates", Modifier) {
                        profileMenuOpen = false
                        navigate(TvScreen.Updates)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileMenuItem(label: String, modifier: Modifier, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused || it.hasFocus }
            .focusable()
            .clickable(onClick = onClick)
            .clip(RoundedCornerShape(8.dp))
            .background(if (focused) PurpleFill else PanelFocused)
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) BorderFocused else Purple,
                shape = RoundedCornerShape(8.dp),
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(label, color = TextPrimary, fontSize = Fs.Body, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SideNavButton(
    destination: SideNavDestination,
    focusRequester: FocusRequester,
    onFocusChange: (Boolean) -> Unit,
    onFocusPosition: (Dp) -> Unit,
    onClick: () -> Unit,
) {
    var focused by remember(destination.key) { mutableStateOf(false) }
    var centerY by remember(destination.key) { mutableStateOf(0.dp) }
    val density = LocalDensity.current
    Box(
        Modifier
            .size(40.dp)
            .testTag("side-nav-item-${destination.key}")
            .focusRequester(focusRequester)
            .onGloballyPositioned { coordinates ->
                centerY = with(density) {
                    coordinates.positionInRoot().y.toDp() + coordinates.size.height.toDp() / 2
                }
                if (focused) onFocusPosition(centerY)
            }
            .onFocusChanged {
                focused = it.isFocused
                onFocusChange(focused)
                if (focused) onFocusPosition(centerY)
            }
            .clip(RoundedCornerShape(8.dp))
            .background(if (destination.active) SideNavAccent.copy(alpha = 0.12f) else Color.Transparent)
            .border(
                width = if (focused) 2.dp else 0.dp,
                color = if (focused) BorderFocused else Color.Transparent,
                shape = RoundedCornerShape(8.dp),
            )
            .semantics { contentDescription = destination.label }
            .focusable()
            .clickable(onClick = onClick)
            .testTag("side-nav-item-${destination.key}"),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(destination.icon),
            contentDescription = null,
            tint = if (destination.active) Color.White else SideNavIdle,
            modifier = Modifier.size(20.dp).testTag("nav-icon-${destination.key}"),
        )
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .width(18.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (destination.active) SideNavAccent else Color.Transparent)
                .then(
                    if (destination.active) Modifier.testTag("active-tab-indicator-${destination.key}")
                    else Modifier
                ),
        )
    }
}

@Composable
private fun ProfileMenuTrigger(
    profile: Profile?,
    expanded: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val avatar = profile?.avatar?.takeIf { it.isNotBlank() }
        ?: profile?.name?.take(1)?.uppercase()
        ?: "P"
    Box(
        modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (expanded) SideNavAccent.copy(alpha = 0.16f) else Panel)
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = when {
                    focused -> BorderFocused
                    expanded -> SideNavAccent
                    else -> BorderIdle
                },
                shape = CircleShape,
            )
            .onFocusChanged { focused = it.isFocused || it.hasFocus }
            .semantics { contentDescription = "Profile menu" }
            .testTag("side-profile-menu-trigger")
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(PanelFocused),
            contentAlignment = Alignment.Center,
        ) {
            Text(avatar, color = TextPrimary, fontSize = Fs.BodyLarge, maxLines = 1)
        }
    }
}

// ── Building blocks ──────────────────────────────────────────────────────────

/**
 * A D-pad focusable tile. On a TV the focus ring *is* the pointer, so the focused
 * tile must be unmistakable: brand-coloured ring, lighter fill, a scale-up and a
 * real shadow that lifts it off the row. Buttons keep the white ring ([BorderFocused]);
 * tiles use the brand ring so a screen full of tiles does not read as a wall of white.
 */
@Composable
internal fun TvCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(8.dp),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    horizontalAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    verticalArrangement: Arrangement.Vertical = Arrangement.Center,
    onLongClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val navReturnFocus = LocalSideNavReturnFocusRequester.current
    var atContentLeftEdge by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    val navReturnModifier = if (navReturnFocus != null) {
        Modifier
            .onGloballyPositioned { coordinates ->
                val leftEdgeLimit = with(density) { (SideNavWidth + Gutter + 12.dp).toPx() }
                atContentLeftEdge = coordinates.positionInRoot().x <= leftEdgeLimit
            }
            .focusProperties {
                if (atContentLeftEdge) left = navReturnFocus.value
            }
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && event.key == Key.DirectionLeft && atContentLeftEdge) {
                    navReturnFocus.value.requestFocus()
                    true
                } else {
                    false
                }
            }
            .focusable()
    } else {
        Modifier
    }
    TvCardSurface(
        focused = focused,
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = modifier
            .onFocusChanged { focused = it.isFocused || it.hasFocus }
            .then(navReturnModifier),
        shape = shape,
        contentPadding = contentPadding,
        horizontalAlignment = horizontalAlignment,
        verticalArrangement = verticalArrangement,
        content = content,
    )
}

/**
 * The pure visual layer of [TvCard]. The focused appearance is a function of the
 * [focused] flag rather than of live focus ownership, so it can be rendered and
 * inspected in isolation.
 */
@Composable
internal fun TvCardSurface(
    focused: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(8.dp),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    horizontalAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    verticalArrangement: Arrangement.Vertical = Arrangement.Center,
    onLongClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scale by animateFloatAsState(if (focused) FocusScale else 1f, label = "focusScale")
    val border by animateColorAsState(if (focused) BrandRing else BorderIdle, label = "focusBorder")
    val elevation by animateDpAsState(if (focused) FocusElevation else 0.dp, label = "focusElevation")

    var centerDownAt by remember { mutableStateOf<Long?>(null) }
    val cardInteractionModifier = modifier
        .shadow(elevation, shape, clip = false)
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .onPreviewKeyEvent { event ->
            if (onLongClick == null || event.key !in setOf(Key.DirectionCenter, Key.Enter)) return@onPreviewKeyEvent false
            when (event.type) {
                KeyEventType.KeyDown -> {
                    if (centerDownAt == null) centerDownAt = event.nativeKeyEvent.eventTime
                    false
                }
                KeyEventType.KeyUp -> {
                    val heldMs = centerDownAt?.let { event.nativeKeyEvent.eventTime - it } ?: 0L
                    centerDownAt = null
                    if (heldMs >= 550L) {
                        onLongClick()
                        true
                    } else {
                        false
                    }
                }
                else -> false
            }
        }
        .clickable(onClick = onClick)

    Card(
        modifier = cardInteractionModifier,
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = if (focused) PanelFocused else Panel),
        border = BorderStroke(if (focused) 3.dp else 1.dp, border),
    ) {
        Column(
            Modifier.padding(contentPadding).fillMaxWidth(),
            horizontalAlignment = horizontalAlignment,
            verticalArrangement = verticalArrangement,
            content = content,
        )
    }
}

@Composable
private fun Ribbon(label: String) {
    Text(
        label,
        color = Color.White,
        fontSize = Fs.Caption,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        modifier = Modifier
            .background(Purple)
            .padding(horizontal = 7.dp, vertical = 4.dp),
    )
}

internal val UnreleasedRed = Color(0xFFD62839)

/** Red tag laid over artwork for titles and episodes that have not come out yet. */
@Composable
internal fun NotReleasedBadge(modifier: Modifier = Modifier) {
    Text(
        "NOT RELEASED YET",
        color = Color.White,
        fontSize = Fs.Caption,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        modifier = modifier
            .testTag("not-released")
            .background(UnreleasedRed, RoundedCornerShape(3.dp))
            .padding(horizontal = 6.dp, vertical = 3.dp),
    )
}

@Composable
private fun WatchProgress(percent: Double) {
    Box(Modifier.fillMaxWidth().height(4.dp).background(Color(0xFF3A3050))) {
        Box(Modifier.fillMaxWidth(percent.coerceIn(0.0, 1.0).toFloat()).height(4.dp).background(Purple))
    }
}

/**
 * How far through the current programme a live channel is. Read at composition
 * time, so it advances whenever the guide refreshes rather than on its own clock.
 */
@Composable
private fun ProgrammeProgress(programme: LiveProgram) {
    val fraction = programmeProgressFraction(programme.startMs, programme.endMs, System.currentTimeMillis())
    if (fraction <= 0.0) return
    Spacer(Modifier.height(5.dp))
    Box(Modifier.fillMaxWidth().height(4.dp).background(Color(0xFF3A3050))) {
        Box(Modifier.fillMaxWidth(fraction.toFloat()).height(4.dp).background(Purple))
    }
}

/** Poster tile: artwork inside the focus ring, caption underneath it. */
@Composable
internal fun MediaCardView(
    card: MediaCard,
    onClick: (MediaCard) -> Unit,
    modifier: Modifier = Modifier,
    onLongPress: (MediaCard) -> Unit = {},
    dimmed: Boolean = false,
    onFocusChange: ((Boolean) -> Unit)? = null,
    // Kept last so existing call sites can still pass a trailing lambda.
    onFocus: (() -> Unit)? = null,
) {
    Column(Modifier.width(PosterWidth).alpha(if (dimmed) 0.92f else 1f)) {
        TvCard(
            onClick = { onClick(card) },
            onLongClick = { onLongPress(card) },
            modifier = modifier
                .fillMaxWidth()
                .onFocusChanged {
                    val focused = it.isFocused || it.hasFocus
                    if (focused) onFocus?.invoke()
                    onFocusChange?.invoke(focused)
                },
        ) {
            Box {
                AsyncImage(
                    model = card.poster ?: card.backdrop,
                    contentDescription = card.title,
                    modifier = Modifier.fillMaxWidth().height(PosterHeight),
                    contentScale = ContentScale.Crop,
                )
                card.ribbon?.let { Box(Modifier.align(Alignment.TopStart)) { Ribbon(it) } }
                if (isNotYetReleasedYear(card.year)) NotReleasedBadge(Modifier.align(Alignment.BottomStart).padding(6.dp))
                if (card.percent > 0.0) Box(Modifier.align(Alignment.BottomCenter)) { WatchProgress(card.percent) }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            card.title,
            color = TextPrimary,
            fontSize = Fs.Body,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        card.sub?.takeIf { it.isNotBlank() }?.let {
            Text(it, color = Purple, fontSize = Fs.Caption, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(
            listOfNotNull(card.year, card.rating?.let { "★ ${"%.1f".format(it)}" }).joinToString(" · "),
            color = Muted,
            fontSize = Fs.Caption,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * The Continue Watching tile: a 16:9 still rather than a poster, because the
 * viewer is choosing between episodes, and the caption says what is left to watch
 * instead of leaving them to guess from a 4dp bar.
 */
@Composable
internal fun WideCardView(
    card: MediaCard,
    onClick: (MediaCard) -> Unit,
    modifier: Modifier = Modifier,
    onLongPress: (MediaCard) -> Unit = {},
    onFocusChange: ((Boolean) -> Unit)? = null,
    dimmed: Boolean = false,
) {
    val remaining = remainingLabel(card.positionSeconds, card.durationSeconds, card.percent)
    val tag = if (card.season != null && card.episode != null) "S${card.season}E${card.episode}" else "FILM"
    Column(Modifier.width(StillWidth).alpha(if (dimmed) 0.92f else 1f)) {
        TvCard(
            onClick = { onClick(card) },
            onLongClick = { onLongPress(card) },
            modifier = modifier
                .fillMaxWidth()
                .onFocusChanged { onFocusChange?.invoke(it.isFocused || it.hasFocus) },
        ) {
            Box {
                AsyncImage(
                    model = card.backdrop ?: card.poster,
                    contentDescription = card.title,
                    modifier = Modifier.fillMaxWidth().height(StillHeight),
                    contentScale = ContentScale.Crop,
                )
                Text(
                    tag,
                    color = Color.White,
                    fontSize = Fs.Caption,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .background(Color(0xCC0A0810), RoundedCornerShape(3.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
                if (card.percent > 0.0) Box(Modifier.align(Alignment.BottomCenter)) { WatchProgress(card.percent) }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            card.title,
            color = TextPrimary,
            fontSize = Fs.Body,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        val secondLine = remaining ?: card.episodeTitle
        secondLine?.takeIf { it.isNotBlank() }?.let { line ->
            Text(
                line,
                color = if (remaining != null) Purple else Muted,
                fontSize = Fs.Caption,
                fontWeight = if (remaining != null) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Screens that load asynchronously lose focus when their content appears, so the
 * first D-pad press lands on the nav bar and pressing OK appears to do nothing.
 * Give each such screen a focus target and claim it once, when content arrives.
 */
@Composable
private fun FocusFirstWhenReady(ready: Boolean, requester: FocusRequester) {
    var claimed by remember { mutableStateOf(false) }
    LaunchedEffect(ready) {
        if (ready && !claimed) {
            claimed = true
            // Wait for a real layout pass. Requesting focus while the tree is still
            // being measured makes the scrollable parent scroll to a stale position,
            // which pushes the hero's title off the top of the screen.
            // The hero and its rows first appear in this very frame; claiming focus
            // before they have been laid out makes the scroller jump to a stale
            // position and clips the hero's title off the top of the screen.
            withFrameNanos { }
            delay(900)
            runCatching { requester.requestFocus() }
        }
    }
}

/**
 * A focus-aware pill button.
 *
 * Material3's Button draws no focus indicator, which on a TV means the remote gives
 * no feedback at all. The focused button therefore gets a bright ring and a small
 * scale-up, matching the poster tiles.
 */
/** An icon followed by its label, sized to the text so the pair reads as one control. */
@Composable
internal fun IconText(
    icon: Int,
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: androidx.compose.ui.unit.TextUnit = Fs.Body,
    fontWeight: FontWeight? = null,
) {
    val tint = if (color == Color.Unspecified) androidx.compose.material3.LocalContentColor.current else color
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(with(LocalDensity.current) { fontSize.toDp() + 4.dp }),
        )
        Text(text, color = tint, fontSize = fontSize, fontWeight = fontWeight, maxLines = 1)
    }
}

@Composable
internal fun TvButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    selected: Boolean = false,
    onFocusGained: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.06f else 1f, label = "buttonFocusScale")
    val ring by animateColorAsState(if (focused) BorderFocused else BorderIdle, label = "buttonFocusRing")
    val focusModifier = modifier
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .onFocusChanged {
            val nowFocused = it.isFocused || it.hasFocus
            if (nowFocused && !focused) onFocusGained?.invoke()
            focused = nowFocused
        }

    if (primary) {
        Button(
            onClick = onClick,
            modifier = focusModifier,
            border = BorderStroke(if (focused) 2.dp else 0.dp, ring),
            content = content,
        )
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = focusModifier,
            border = BorderStroke(
                if (focused) 2.dp else 1.dp,
                when {
                    focused -> ring
                    selected -> Color.White
                    else -> BorderIdle
                },
            ),
            content = content,
        )
    }
}

// ── Screens ──────────────────────────────────────────────────────────────────

@Composable
internal fun LoginScreen(loading: Boolean, error: String?, onCodeLogin: (() -> Unit)? = null, onLogin: (String, String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val fieldWidth = 420.dp
    Column(Modifier.fillMaxSize().padding(horizontal = 64.dp, vertical = 32.dp), Arrangement.Center, Alignment.CenterHorizontally) {
        Image(
            painter = painterResource(R.drawable.streammore_logo),
            contentDescription = "Streammore",
            modifier = Modifier.width(270.dp).height(90.dp),
            contentScale = ContentScale.Fit,
        )
        Spacer(Modifier.height(28.dp))
        OutlinedTextField(
            email, { email = it },
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier.width(fieldWidth),
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            password, { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.width(fieldWidth),
        )
        Spacer(Modifier.height(20.dp))
        Button(
            { onLogin(email.trim(), password) },
            enabled = !loading && email.isNotBlank() && password.isNotBlank(),
            modifier = Modifier.width(fieldWidth),
        ) {
            Text("Sign in", fontSize = Fs.BodyLarge, modifier = Modifier.padding(vertical = 4.dp))
        }
        onCodeLogin?.let { openCode ->
            Spacer(Modifier.height(12.dp))
            TvButton(onClick = { if (!loading) openCode() }, modifier = Modifier.width(fieldWidth)) {
                Text("Sign in with a code", fontSize = Fs.BodyLarge)
            }
        }
        error?.let {
            Text(it, color = ErrorText, fontSize = Fs.Body, modifier = Modifier.padding(top = 18.dp).width(fieldWidth))
        }
    }
}

@Composable
internal fun ProfilePinScreen(profile: Profile, error: String?, onSubmit: (String) -> Unit) {
    var pin by remember(profile.id) { mutableStateOf("") }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Profile locked", color = TextPrimary, fontSize = Fs.Display, fontWeight = FontWeight.Bold)
            Text("Enter the PIN for ${profile.name}", color = Muted, fontSize = Fs.BodyLarge)
            OutlinedTextField(
                value = pin,
                onValueChange = { value -> if (value.length <= 4 && value.all(Char::isDigit)) pin = value },
                label = { Text("4-digit PIN") },
                singleLine = true,
            )
            TvButton(onClick = { if (pin.length == 4) onSubmit(pin) }, primary = true) {
                Text("Unlock", fontSize = Fs.BodyLarge)
            }
            error?.let { Text(it, color = ErrorText, fontSize = Fs.Body) }
        }
    }
}

/** Diameter of a profile avatar on the picker, and when the tiles need two rows. */
private val ProfileAvatarSize = 142.dp
private val ProfileAvatarSizeSmall = 112.dp
private const val ProfilesPerRow = 5

/**
 * How much of the circle a single glyph should occupy. Measured against renders:
 * an emoji's visible art is smaller than its font size, so this sits well above
 * it to fill the disc.
 */
private const val AvatarGlyphRatio = 0.74f

/**
 * The glyph inside a circular profile avatar.
 *
 * A bare `Text` in a fixed-size circle lands in the top half of it with a lot of
 * empty space below: an emoji's line box is far taller than the glyph, and the
 * card's column wraps that height instead of centring it. Collapsing the line box
 * and dropping the font padding makes the glyph the text's real bounds, so it
 * centres in the disc and scales to fill it.
 */
@Composable
internal fun AvatarGlyph(profile: Profile, size: Dp, color: Color = TextPrimary) {
    val glyph = profile.avatar?.takeIf { it.isNotBlank() } ?: profile.name.take(1).uppercase()
    val fontSize = (size.value * AvatarGlyphRatio).sp
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = glyph,
            color = color,
            textAlign = TextAlign.Center,
            style = TextStyle(
                fontSize = fontSize,
                lineHeight = fontSize,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
            modifier = Modifier.fillMaxWidth().wrapContentHeight(Alignment.CenterVertically),
        )
    }
}

@Composable
internal fun ProfileScreen(
    profiles: List<Profile>,
    error: String?,
    /** A profile to put the focus on, such as one that was just added. */
    focusProfileId: String? = null,
    onAdd: (() -> Unit)? = null,
    onSelect: (Profile) -> Unit,
) {
    val canAdd = onAdd != null && profiles.size < MaxProfiles
    // A null tile is "Add profile".
    val tiles: List<Profile?> = if (canAdd) profiles + null else profiles
    val avatarSize = if (tiles.size > ProfilesPerRow) ProfileAvatarSizeSmall else ProfileAvatarSize
    val focus = remember { FocusRequester() }
    LaunchedEffect(focusProfileId) {
        if (focusProfileId != null) {
            delay(80)
            runCatching { focus.requestFocus() }
        }
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Who's watching?", fontSize = Fs.Display, fontWeight = FontWeight.Bold, color = TextPrimary)
            Spacer(Modifier.height(28.dp))
            if (profiles.isEmpty()) {
                Text(
                    if (canAdd) "Add a profile to start watching." else "No profiles are available for this account.",
                    color = Muted,
                )
                Spacer(Modifier.height(20.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                tiles.chunked(ProfilesPerRow).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(28.dp), verticalAlignment = Alignment.Top) {
                        row.forEach { profile ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(154.dp)) {
                                TvCard(
                                    { if (profile != null) onSelect(profile) else onAdd?.invoke() },
                                    Modifier
                                        .size(avatarSize)
                                        .then(if (profile != null && profile.id == focusProfileId) Modifier.focusRequester(focus) else Modifier)
                                        .testTag(if (profile == null) "add-profile" else "profile-${profile.id}"),
                                    shape = CircleShape,
                                ) {
                                    if (profile != null) AvatarGlyph(profile, avatarSize)
                                    else AvatarGlyph(Profile("", "+"), avatarSize, Muted)
                                }
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    profile?.name ?: "Add profile",
                                    color = if (profile == null) Muted else TextPrimary,
                                    fontSize = Fs.BodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (profile?.kids == true) Text("KIDS", color = WarnYellow, fontSize = Fs.Caption, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            error?.let {
                Text(it, color = ErrorText, fontSize = Fs.Body, modifier = Modifier.padding(top = 20.dp))
            }
        }
    }
}

private val HeroHeight = 410.dp

/**
 * A full-bleed TV billboard: dynamic backdrop, cinematic title stack and two
 * remote-focusable actions. The content remains driven by the backend's selected
 * billboard; the screenshot's artwork/title are only the visual reference.
 */
@Composable
internal fun BillboardHero(
    billboard: Billboard,
    autoplayPreviews: Boolean,
    playFocus: FocusRequester? = null,
    trailerEnabled: Boolean = true,
    onHeroFocus: (() -> Unit)? = null,
    onPlay: (Billboard) -> Unit,
    onMoreInfo: (Billboard) -> Unit,
    loadTrailer: suspend (Billboard) -> String? = { null },
) {
    var trailerUrl by remember(billboard.tmdbId) { mutableStateOf<String?>(null) }
    LaunchedEffect(billboard.tmdbId, autoplayPreviews, trailerEnabled) {
        trailerUrl = null
        if (trailerEnabled && autoplayPreviews && !billboard.trailerKey.isNullOrBlank()) {
            delay(2600)
            trailerUrl = loadTrailer(billboard)
        }
    }

    Box(Modifier.fillMaxWidth().height(HeroHeight).testTag("featured-hero")) {
        AsyncImage(
            model = billboard.backdrop ?: billboard.poster,
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
        )
        trailerUrl?.let { url -> HeroTrailer(url, Modifier.matchParentSize()) }
        Box(
            Modifier.matchParentSize().background(
                Brush.horizontalGradient(
                    0.0f to Bg.copy(alpha = 0.94f),
                    0.42f to Bg.copy(alpha = 0.62f),
                    0.76f to Color.Transparent,
                ),
            ),
        )
        Box(
            Modifier.matchParentSize().background(
                Brush.verticalGradient(0.82f to Color.Transparent, 1.0f to Bg),
            ),
        )

        billboard.rating?.let { rating ->
            Column(
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = Gutter, bottom = 28.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color.Black.copy(alpha = 0.72f))
                    .border(1.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(3.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.Start,
            ) {
                Text("RATING", color = Muted, fontSize = Fs.Caption, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("${rating}/10", color = Color.White, fontSize = Fs.Subtitle, fontWeight = FontWeight.Bold)
            }
        }

        Column(
            Modifier
                .align(Alignment.BottomStart)
                .padding(start = 32.dp, end = Gutter, bottom = 28.dp)
                .widthIn(max = 610.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("S", color = SideNavAccent, fontSize = Fs.Title, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.height(2.dp))
            Text(
                billboard.title,
                color = Color.White,
                fontFamily = FontFamily.Serif,
                fontSize = Fs.Hero,
                lineHeight = 50.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                billboard.year?.let { Text(it, color = Color.White, fontSize = Fs.Body) }
                Text(
                    "HD",
                    color = Color.White,
                    fontSize = Fs.Caption,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(2.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                )
                Text(if (billboard.mediaType == "tv") "TV Series" else "Movie", color = Color.White, fontSize = Fs.Body)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                billboard.overview,
                color = Color.White.copy(alpha = 0.94f),
                fontSize = Fs.BodyLarge,
                lineHeight = 21.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                HeroActionButton(
                    label = "Play",
                    primary = true,
                    modifier = if (playFocus != null) Modifier.focusRequester(playFocus) else Modifier,
                    onFocusGained = onHeroFocus,
                    onClick = { onPlay(billboard) },
                )
                HeroActionButton(
                    label = "More info",
                    primary = false,
                    onFocusGained = onHeroFocus,
                    onClick = { onMoreInfo(billboard) },
                )
            }
        }
    }
}

@Composable
private fun HeroActionButton(
    label: String,
    primary: Boolean,
    modifier: Modifier = Modifier,
    onFocusGained: (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    var focused by remember(label) { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.05f else 1f, label = "heroButtonScale")
    Box(
        modifier
            .height(42.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .onFocusChanged {
                val nowFocused = it.isFocused || it.hasFocus
                if (nowFocused && !focused) onFocusGained?.invoke()
                focused = nowFocused
            }
            .clip(RoundedCornerShape(4.dp))
            .background(if (primary) Color.White else Color(0xFF3A3050))
            .border(
                width = if (focused) 2.dp else 0.dp,
                color = if (focused) Color.White else Color.Transparent,
                shape = RoundedCornerShape(4.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (primary) {
            IconText(R.drawable.ic_play, label, color = Color(0xFF111111), fontSize = Fs.BodyLarge, fontWeight = FontWeight.Bold)
        } else {
            Text(label, color = Color.White, fontSize = Fs.BodyLarge, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

/**
 * The hero trailer: a muted, looping native player, scaled 1.35x to crop the
 * letterboxing exactly as the browser's embed does.
 *
 * Deliberately never focusable — on a TV the D-pad has to pass straight through to
 * Play / More Info rather than getting trapped in the player.
 */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
private fun HeroTrailer(url: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val player = remember(url) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.parse(url)))
            volume = 0f
            repeatMode = Player.REPEAT_MODE_ONE
            playWhenReady = true
            prepare()
        }
    }
    DisposableEffect(url) {
        onDispose {
            Log.d("StreammoreHero", "trailer player released")
            player.release()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            HeroTextureSurface(ctx).also { surface ->
                surface.bind(player)
            }
        },
        onRelease = { surface ->
            surface.unbind(player)
        },
    )
}

/**
 * Full-bleed hero surface for Xiaomi Android TV.
 *
 * PlayerView/SurfaceView kept laying out the decoded frame at its own aspect ratio,
 * leaving a visible lower rectangle in the billboard. TextureView lets us own the
 * transform: preserve the video aspect ratio, center-crop it, and cover every pixel
 * of the hero box.
 */
private class HeroTextureSurface(context: android.content.Context) : FrameLayout(context) {
    private val texture = TextureView(context)
    private var videoWidth = 0
    private var videoHeight = 0
    private var pixelRatio = 1f

    init {
        setBackgroundColor(android.graphics.Color.TRANSPARENT)
        addView(
            texture,
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT),
        )
        texture.isFocusable = false
        texture.isFocusableInTouchMode = false
        texture.isClickable = false
        texture.setOnTouchListener { _, _ -> true }
    }

    fun bind(player: ExoPlayer) {
        player.setVideoTextureView(texture)
        player.addListener(listener)
        applyCrop()
    }

    fun unbind(player: ExoPlayer) {
        player.removeListener(listener)
        player.clearVideoTextureView(texture)
    }

    private val listener = object : Player.Listener {
        override fun onVideoSizeChanged(videoSize: androidx.media3.common.VideoSize) {
            videoWidth = videoSize.width
            videoHeight = videoSize.height
            pixelRatio = videoSize.pixelWidthHeightRatio
            applyCrop()
        }
    }

    override fun onSizeChanged(width: Int, height: Int, oldWidth: Int, oldHeight: Int) {
        super.onSizeChanged(width, height, oldWidth, oldHeight)
        applyCrop()
    }

    private fun applyCrop() {
        if (width <= 0 || height <= 0 || videoWidth <= 0 || videoHeight <= 0) return
        val videoAspect = videoWidth * pixelRatio / videoHeight.toFloat()
        val viewAspect = width / height.toFloat()
        val scaleX: Float
        val scaleY: Float
        if (videoAspect > viewAspect) {
            // Video is wider: crop its sides.
            scaleX = videoAspect / viewAspect
            scaleY = 1f
        } else {
            // Video is taller: crop its top/bottom.
            scaleX = 1f
            scaleY = viewAspect / videoAspect
        }
        texture.setTransform(Matrix().apply {
            setScale(scaleX, scaleY, width / 2f, height / 2f)
        })
    }
}


@Composable
internal fun HomeScreen(
    rows: List<HomeRow>,
    billboard: Billboard? = null,
    autoplayPreviews: Boolean = true,
    onCard: (MediaCard) -> Unit,
    onLongCard: (MediaCard) -> Unit = {},
    onPlayBillboard: (Billboard) -> Unit = {},
    loadTrailer: suspend (Billboard) -> String? = { null },
) {
    // Deliberately no auto-focus on this screen. Compose scrolls a scrollable parent
    // to the focused node, and claiming focus while the hero is still settling makes
    // the list jump 250-500px, which clips the hero's title off the top of the
    // screen. The first D-pad press lands on the nav bar instead, and the hero is one
    // press away from there.
    //
    // A plain scrolling Column rather than a LazyColumn for the same reason, and
    // because the rows are lazy horizontally anyway - which is where the item count
    // actually is.
    val scrollState = rememberScrollState()
    val homeScope = rememberCoroutineScope()
    val heroPlayFocus = remember { FocusRequester() }
    val heroOnScreen by remember { derivedStateOf { scrollState.value < 80 } }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
    ) {
        billboard?.let { hero ->
            BillboardHero(
                billboard = hero,
                autoplayPreviews = autoplayPreviews,
                playFocus = heroPlayFocus,
                trailerEnabled = heroOnScreen,
                onHeroFocus = {
                    homeScope.launch {
                        // Compose may run bring-into-view after focus changes;
                        // reset after that pass so the complete hero is visible.
                        delay(220)
                        scrollState.animateScrollTo(0)
                    }
                },
                onPlay = onPlayBillboard,
                onMoreInfo = { onCard(it.toCard()) },
                loadTrailer = loadTrailer,
            )
        }
        rows.forEachIndexed { index, row ->
            RowSection(
                title = row.title,
                items = row.items,
                onCard = onCard,
                onLongCard = onLongCard,
                firstCardRequester = if (index == 0 && billboard != null) heroPlayFocus else null,
                // The backend marks the resume row with id "continue"; its items
                // carry a 16:9 backdrop and a position, so they render as stills.
                wide = row.id == "continue",
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
internal fun RowSection(
    title: String,
    items: List<MediaCard>,
    onCard: (MediaCard) -> Unit,
    onLongCard: (MediaCard) -> Unit = {},
    firstCardRequester: FocusRequester? = null,
    /** Continue Watching style rows use 16:9 stills instead of posters. */
    wide: Boolean = false,
    /** Initial focus belongs to a real card, independently of an optional UP target. */
    initialCardRequester: FocusRequester? = null,
) {
    // Which tile owns focus in this row, so its siblings can step back slightly.
    // A focused card surrounded by equally bright cards is much harder to find.
    var focusedIndex by remember { mutableStateOf<Int?>(null) }
    Column(Modifier.fillMaxWidth()) {
        Text(title, color = TextPrimary, fontSize = Fs.Title, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp))
        LazyRow(
            modifier = Modifier.fillMaxWidth().testTag("shelf-viewport-$title"),
            // Content padding stays INSIDE the scrolling viewport, so enlarged
            // first/last cards retain their rings without a fixed side gutter.
            contentPadding = PaddingValues(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(TileGap),
        ) {
            itemsIndexed(items) { index, item ->
                val initialFocusModifier = if (index == 0 && initialCardRequester != null) {
                    Modifier.focusRequester(initialCardRequester)
                } else Modifier
                val modifier = if (firstCardRequester != null) {
                    Modifier
                        .focusProperties { up = firstCardRequester }
                        .onPreviewKeyEvent { event ->
                            if (event.type == KeyEventType.KeyDown && event.key == Key.DirectionUp) {
                                firstCardRequester.requestFocus()
                                true
                            } else {
                                false
                            }
                        }
                } else {
                    Modifier
                }
                val cardModifier = initialFocusModifier.then(modifier)
                val reportFocus: (Boolean) -> Unit = { focused ->
                    focusedIndex = when {
                        focused -> index
                        focusedIndex == index -> null
                        else -> focusedIndex
                    }
                }
                val dimmed = focusedIndex != null && focusedIndex != index
                if (wide) {
                    WideCardView(item, onCard, cardModifier, onLongCard, onFocusChange = reportFocus, dimmed = dimmed)
                } else {
                    MediaCardView(item, onCard, cardModifier, onLongCard, onFocusChange = reportFocus, dimmed = dimmed)
                }
            }
        }
    }
}

@Composable
internal fun BrowseScreen(
    title: String,
    cards: List<MediaCard>,
    genres: List<GenreOption>,
    selectedGenreId: Int?,
    page: Int,
    totalPages: Int,
    totalResults: Int,
    loadingMore: Boolean,
    onGenre: (GenreOption?) -> Unit,
    onLoadMore: () -> Unit,
    onCard: (MediaCard) -> Unit,
    onLongCard: (MediaCard) -> Unit = {},
) {
    val gridState = rememberLazyGridState()
    var focusedCardKey by rememberSaveable(title) { mutableStateOf<String?>(null) }
    val restoreFocus = remember(focusedCardKey) { FocusRequester() }
    LaunchedEffect(focusedCardKey, cards) {
        val target = focusedCardKey
        if (target != null && cards.any { "${it.mediaType}:${it.tmdbId}" == target }) {
            withFrameNanos { }
            runCatching { restoreFocus.requestFocus() }
        }
    }
    LaunchedEffect(gridState, cards.size, page, totalPages, selectedGenreId) {
        snapshotFlow { gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1 }
            .collect { lastIndex ->
                if (lastIndex >= cards.size - 5 && page < totalPages) onLoadMore()
            }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = Gutter)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 16.dp)) {
            Text(title, color = TextPrimary, fontSize = Fs.Headline, fontWeight = FontWeight.Bold)
            if (totalResults > 0) {
                Text("${cards.size} of $totalResults", color = Muted, fontSize = Fs.Body, modifier = Modifier.padding(start = 14.dp))
            }
        }
        if (genres.isNotEmpty()) {
            Text("Filter by genre", color = Muted, fontSize = Fs.Caption, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))
            LazyRow(
                contentPadding = PaddingValues(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    TvButton(onClick = { onGenre(null) }, selected = selectedGenreId == null) {
                        Text("All", color = TextPrimary, fontSize = Fs.Body)
                    }
                }
                items(genres) { genre ->
                    TvButton(onClick = { onGenre(genre) }, selected = selectedGenreId == genre.id) {
                        Text(genre.name, color = TextPrimary, fontSize = Fs.Body)
                    }
                }
            }
        }
        if (cards.isEmpty() && !loadingMore) {
            Text("Nothing here yet.", color = Muted, modifier = Modifier.padding(top = 18.dp))
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = PosterWidth),
            state = gridState,
            contentPadding = PaddingValues(vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(TileGap),
            verticalArrangement = Arrangement.spacedBy(TileGap),
        ) {
            items(cards) { card ->
                val key = "${card.mediaType}:${card.tmdbId}"
                val cardModifier = if (key == focusedCardKey) Modifier.focusRequester(restoreFocus) else Modifier
                MediaCardView(card, onCard, cardModifier, onLongCard) { focusedCardKey = key }
            }
            if (loadingMore) {
                item { CircularProgressIndicator(color = Purple, modifier = Modifier.padding(24.dp)) }
            }
        }
    }
}

@Composable
internal fun GridScreen(
    title: String,
    cards: List<MediaCard>,
    onCard: (MediaCard) -> Unit,
    onLongCard: (MediaCard) -> Unit = {},
) {
    val firstCard = remember { FocusRequester() }
    val gridState = rememberLazyGridState()
    var focusedCardKey by rememberSaveable(title) { mutableStateOf<String?>(null) }
    val restoreFocus = remember(focusedCardKey) { FocusRequester() }
    LaunchedEffect(focusedCardKey, cards) {
        val target = focusedCardKey
        if (target != null && cards.any { "${it.mediaType}:${it.tmdbId}" == target }) {
            withFrameNanos { }
            runCatching { restoreFocus.requestFocus() }
        }
    }
    FocusFirstWhenReady(cards.isNotEmpty() && focusedCardKey == null, firstCard)
    Column(Modifier.fillMaxSize().padding(horizontal = Gutter)) {
        Text(title, color = TextPrimary, fontSize = Fs.Headline, fontWeight = FontWeight.Bold)
        if (cards.isEmpty()) {
            Text("Nothing here yet.", color = Muted, modifier = Modifier.padding(top = 18.dp))
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = PosterWidth),
            state = gridState,
            contentPadding = PaddingValues(vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(TileGap),
            verticalArrangement = Arrangement.spacedBy(TileGap),
        ) {
            itemsIndexed(cards) { index, card ->
                val key = "${card.mediaType}:${card.tmdbId}"
                val cardModifier = when {
                    key == focusedCardKey -> Modifier.focusRequester(restoreFocus)
                    index == 0 -> Modifier.focusRequester(firstCard)
                    else -> Modifier
                }
                MediaCardView(card, onCard, cardModifier, onLongCard) { focusedCardKey = key }
            }
        }
    }
}

@Composable
internal fun SearchScreen(
    onCard: (MediaCard) -> Unit,
    onLongCard: (MediaCard) -> Unit = {},
    recentSearches: List<String> = emptyList(),
    /** A search that led somewhere, not every half-typed word. */
    onSearchUsed: (String) -> Unit = {},
    onClearRecent: () -> Unit = {},
    voiceSearch: @Composable (onText: (String) -> Unit, onError: (String) -> Unit) -> VoiceSearch? = { onText, onError ->
        rememberVoiceSearch(onText, onError)
    },
    onSearch: suspend (String) -> List<MediaCard>,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var results by remember { mutableStateOf<List<MediaCard>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    var debouncing by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf<String?>(null) }
    val searchFocus = remember { FocusRequester() }
    val currentSearch by rememberUpdatedState(onSearch)

    LaunchedEffect(searchFocus) {
        withFrameNanos { }
        runCatching { searchFocus.requestFocus() }
    }
    LaunchedEffect(query) {
        val term = query.trim()
        results = emptyList()
        searching = false
        searchError = null
        if (term.isEmpty()) {
            debouncing = false
            return@LaunchedEffect
        }

        debouncing = true
        delay(300)
        debouncing = false
        searching = true
        try {
            results = currentSearch(term)
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            searchError = failure.message ?: "Search failed. Try again."
        }
        searching = false
    }

    val movies = results.filter { it.mediaType.equals("movie", ignoreCase = true) }
    val shows = results.filter {
        it.mediaType.equals("tv", ignoreCase = true) || it.mediaType.equals("series", ignoreCase = true)
    }
    val searchingNow = searching || debouncing
    var voiceError by remember { mutableStateOf<String?>(null) }
    val voice = voiceSearch(
        { spoken -> voiceError = null; query = spoken; onSearchUsed(spoken) },
        { voiceError = it },
    )
    val openResult: (MediaCard) -> Unit = { card -> onSearchUsed(query); onCard(card) }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.padding(start = Gutter, top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            OutlinedTextField(
                query,
                { query = it; voiceError = null },
                label = { Text("Search titles") },
                singleLine = true,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Search),
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(onSearch = {
                    onSearchUsed(query)
                    defaultKeyboardAction(androidx.compose.ui.text.input.ImeAction.Done)
                }),
                modifier = Modifier
                    .width(420.dp)
                    .focusRequester(searchFocus)
                    .testTag("search-input"),
            )
            if (voice != null) {
                TvButton(onClick = { voiceError = null; voice.start() }, selected = voice.listening) {
                    IconText(R.drawable.ic_mic, if (voice.listening) "Listening…" else "Speak", color = TextPrimary, fontSize = Fs.BodyLarge)
                }
            }
            voiceError?.let { Text(it, color = ErrorText, fontSize = Fs.Body) }
        }
        if (query.isBlank() && recentSearches.isNotEmpty()) {
            Column(
                Modifier.padding(start = Gutter, top = 20.dp).width(420.dp).verticalScroll(rememberScrollState()).testTag("recent-searches"),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("Recent searches", color = TextPrimary, fontSize = Fs.Subtitle, fontWeight = FontWeight.Bold)
                recentSearches.forEach { term ->
                    TvButton(onClick = { query = term; onSearchUsed(term) }, modifier = Modifier.fillMaxWidth()) {
                        IconText(R.drawable.ic_history, term, color = TextPrimary, fontSize = Fs.Body)
                    }
                }
                TvButton(onClick = {
                    // The list is about to go, and focus with it.
                    runCatching { searchFocus.requestFocus() }
                    onClearRecent()
                }) { Text("Clear recent searches", color = Muted, fontSize = Fs.Body) }
            }
        }
        if (query.isNotBlank()) {
            if (searchError != null) {
                Text(searchError!!, color = Muted, modifier = Modifier.padding(horizontal = Gutter, vertical = 8.dp))
            }
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f).testTag("search-results"),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "search-movies") {
                    SearchResultsRow("Movies", movies, searchingNow, openResult, onLongCard)
                }
                item(key = "search-shows") {
                    SearchResultsRow("TV Shows", shows, searchingNow, openResult, onLongCard)
                }
            }
        }
    }
}

@Composable
private fun SearchResultsRow(
    title: String,
    cards: List<MediaCard>,
    searching: Boolean,
    onCard: (MediaCard) -> Unit,
    onLongCard: (MediaCard) -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = Gutter)) {
        Text(title, color = TextPrimary, fontSize = Fs.Title, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        if (cards.isEmpty()) {
            Text(
                if (searching) "Searching…" else "No matches. Try a different title.",
                color = Muted,
                modifier = Modifier.padding(vertical = 12.dp),
            )
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(TileGap)) {
                items(cards, key = { "${it.mediaType}:${it.tmdbId}" }) { card ->
                    SearchSuggestionCard(card, onCard, onLongCard)
                }
            }
        }
    }
}

@Composable
private fun SearchSuggestionCard(
    card: MediaCard,
    onCard: (MediaCard) -> Unit,
    onLongCard: (MediaCard) -> Unit,
) {
    Column(Modifier.width(SearchPosterWidth)) {
        TvCard(
            onClick = { onCard(card) },
            modifier = Modifier.fillMaxWidth(),
            onLongClick = { onLongCard(card) },
        ) {
            Box {
                AsyncImage(
                    model = card.poster ?: card.backdrop,
                    contentDescription = card.title,
                    modifier = Modifier.fillMaxWidth().height(SearchPosterHeight),
                    contentScale = ContentScale.Crop,
                )
                card.ribbon?.let { Box(Modifier.align(Alignment.TopStart)) { Ribbon(it) } }
                if (card.percent > 0.0) {
                    Box(Modifier.align(Alignment.BottomCenter)) { WatchProgress(card.percent) }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            card.title,
            color = TextPrimary,
            fontSize = Fs.Body,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        val subtitle = card.sub?.takeIf { it.isNotBlank() }
            ?: listOfNotNull(card.year, card.rating?.let { "★ ${"%.1f".format(it)}" }).joinToString(" · ")
        if (subtitle.isNotBlank()) {
            Text(subtitle, color = Muted, fontSize = Fs.Caption, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

internal fun newHotRowsWithTrending(newHotRows: List<HomeRow>, homeRows: List<HomeRow>): List<HomeRow> =
    newHotRows.filterNot { it.id == "trending" } + homeRows.filter { it.id == "trending" }

internal fun organizeNewHotRows(rows: List<HomeRow>): List<HomeRow> {
    fun categoryKey(row: HomeRow): String = "${row.id} ${row.title}".lowercase()
    val trending = rows.filter { categoryKey(it).contains("trend") }
    val explicitlyShows = trending.filter {
        val key = categoryKey(it)
        key.contains("show") || key.contains("series") || key.contains("tv")
    }
    val explicitlyMovies = trending.filter {
        val key = categoryKey(it)
        key.contains("movie") || key.contains("film")
    }
    val combinedTrending = trending.filterNot { it in explicitlyShows || it in explicitlyMovies }
    fun uniqueCards(cards: List<MediaCard>) = cards.distinctBy { "${it.mediaType}:${it.tmdbId}" }

    val shows = uniqueCards(
        explicitlyShows.flatMap { it.items } + combinedTrending.flatMap { row -> row.items.filter { it.mediaType == "tv" } },
    )
    val movies = uniqueCards(
        explicitlyMovies.flatMap { it.items } + combinedTrending.flatMap { row -> row.items.filter { it.mediaType == "movie" } },
    )
    val nonTrending = rows.filterNot { it in trending }
    val releases = nonTrending.filter {
        val key = categoryKey(it)
        key.contains("new") || key.contains("release")
    }.flatMap { it.items }
    val comingSoon = nonTrending.filter {
        val key = categoryKey(it)
        key.contains("coming") || key.contains("soon")
    }.flatMap { it.items }

    return listOf(
        HomeRow("trending-shows", "Trending Shows", shows),
        HomeRow("trending-movies", "Trending Movies", movies),
        HomeRow("new-releases", "New Releases", uniqueCards(releases)),
        HomeRow("coming-soon", "Coming Soon", uniqueCards(comingSoon)),
    )
}

@Composable
internal fun NewHotScreen(
    rows: List<HomeRow>,
    onCard: (MediaCard) -> Unit,
    onLongCard: (MediaCard) -> Unit = {},
) {
    val firstCard = remember { FocusRequester() }
    val sections = remember(rows) { organizeNewHotRows(rows) }
    val firstPopulatedSection = sections.indexOfFirst { it.items.isNotEmpty() }
    FocusFirstWhenReady(sections.any { it.items.isNotEmpty() }, firstCard)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        sections.forEachIndexed { index, row ->
            RowSection(
                row.title,
                row.items,
                onCard,
                onLongCard,
                initialCardRequester = if (index == firstPopulatedSection) firstCard else null,
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
internal fun LiveScreen(
    channels: List<LiveChannel>,
    error: String?,
    onPlay: (LiveChannel) -> Unit,
    onRefresh: () -> Unit,
    favouriteIds: List<String> = emptyList(),
    onToggleFavourite: (LiveChannel) -> Unit = {},
) {
    var search by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    var focusChannelsAfterCategoryChange by rememberSaveable { mutableStateOf(false) }
    val categories = remember(channels) { liveCategories(channels) }
        val activeCategory = selectedCategory.takeIf { it in categories } ?: "All"
        val activeCategoryIndex = categories.indexOf(activeCategory).coerceAtLeast(0)
        val filteredChannels = liveFilteredChannels(channels, activeCategory, search, favouriteIds)
    val firstChannel = remember { FocusRequester() }
    val gridState = rememberLazyGridState()
    var focusedChannelId by rememberSaveable { mutableStateOf<String?>(null) }
    val restoreFocus = remember(focusedChannelId) { FocusRequester() }
    val categoryRequesters = remember(categories) { List(categories.size) { FocusRequester() } }

    LaunchedEffect(focusedChannelId, filteredChannels) {
        val target = focusedChannelId
        if (target != null && filteredChannels.any { it.channelId == target }) {
            withFrameNanos { }
            runCatching { restoreFocus.requestFocus() }
        }
    }
    LaunchedEffect(focusChannelsAfterCategoryChange, filteredChannels) {
        if (focusChannelsAfterCategoryChange) {
            withFrameNanos { }
            runCatching { firstChannel.requestFocus() }
            focusChannelsAfterCategoryChange = false
        }
    }
    FocusFirstWhenReady(
        categories.isNotEmpty() && focusedChannelId == null && !focusChannelsAfterCategoryChange,
        categoryRequesters.getOrNull(activeCategoryIndex) ?: firstChannel,
    )

    Column(Modifier.fillMaxSize().padding(horizontal = Gutter)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 16.dp)) {
            Text("Live TV", color = TextPrimary, fontSize = Fs.Headline, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(20.dp))
            TvButton(onRefresh) { Text("Refresh", color = TextPrimary) }
        }
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            // The category rail is deliberately outside the channel grid. This
            // gives the TV focus system a stable left-side destination regardless
            // of the channel row/column currently selected.
            Column(
                modifier = Modifier.width(220.dp).fillMaxSize().padding(end = 18.dp),
            ) {
                Text("Categories", color = TextPrimary, fontSize = Fs.Subtitle, fontWeight = FontWeight.Bold)
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    itemsIndexed(categories) { index, category ->
                        TvButton(
                            onClick = {
                                selectedCategory = category
                                focusedChannelId = null
                                focusChannelsAfterCategoryChange = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(categoryRequesters[index]),
                            selected = category == activeCategory,
                        ) {
                            Text(category, color = TextPrimary, fontSize = Fs.Body, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            Column(Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        singleLine = true,
                        label = { Text("Search channels") },
                        modifier = Modifier.width(360.dp),
                    )
                    Text("${filteredChannels.size} channels", color = Muted, fontSize = Fs.Body)
                }
                error?.let { Text(it, color = ErrorText, fontSize = Fs.Body, modifier = Modifier.padding(top = 8.dp)) }
                if (filteredChannels.isEmpty()) {
                    Text("No channels match this search or category.", color = Muted, modifier = Modifier.padding(top = 20.dp))
                }
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 190.dp),
                    state = gridState,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(TileGap),
                    verticalArrangement = Arrangement.spacedBy(TileGap),
                ) {
                    itemsIndexed(filteredChannels) { index, channel ->
                        val tileModifier = when {
                            channel.channelId == focusedChannelId -> Modifier.height(158.dp).focusRequester(restoreFocus)
                            index == 0 -> Modifier.height(158.dp).focusRequester(firstChannel)
                            else -> Modifier.height(158.dp)
                        }
                            .onPreviewKeyEvent { event ->
                                if (event.type != KeyEventType.KeyDown || event.key != Key.DirectionLeft) return@onPreviewKeyEvent false
                                // Allow normal left movement within a row. Once the
                                // focused tile is at the grid's left edge, route
                                // left explicitly to the active category.
                                val item = gridState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
                                val leftEdge = item != null && item.offset.x <= (gridState.layoutInfo.visibleItemsInfo.minOfOrNull { it.offset.x } ?: item.offset.x) + 8
                                if (leftEdge) {
                                    runCatching { categoryRequesters[activeCategoryIndex].requestFocus() }
                                    true
                                } else false
                            }
                            .onFocusChanged { if (it.isFocused) focusedChannelId = channel.channelId }
                        Column {
                        TvCard({ onPlay(channel) }, tileModifier, contentPadding = PaddingValues(10.dp)) {
                                                    Icon(painterResource(R.drawable.ic_nav_live_tv), contentDescription = null, tint = Purple, modifier = Modifier.size(28.dp))
                                                    Spacer(Modifier.height(4.dp))
                                                    Text(channel.name, color = TextPrimary, fontSize = Fs.BodyLarge, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    channel.nowPlaying?.let { programme ->
                                                        Text(
                                                            "NOW ${programme.title}",
                                                            color = Purple,
                                                            fontSize = Fs.Body,
                                                            fontWeight = FontWeight.SemiBold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                        ProgrammeProgress(programme)
                                                    }
                                                    channel.nextPlaying?.title?.takeIf { it.isNotBlank() }?.let { next ->
                                                        Text("NEXT $next", color = Muted, fontSize = Fs.Caption, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    }
                                                    Text("${channel.genre} · ${channel.country}", color = Muted, fontSize = Fs.Caption, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                                val pinned = isFavourite(favouriteIds, channel)
                                                TvButton(
                                                    onClick = { onToggleFavourite(channel) },
                                                    modifier = Modifier
                                                        .padding(top = 4.dp)
                                                        .semantics {
                                                            contentDescription = if (pinned) "Remove from favourites" else "Add to favourites"
                                                        },
                                                ) {
                                                    IconText(
                                                        if (pinned) R.drawable.ic_star else R.drawable.ic_star_border,
                                                        "Favourite",
                                                        color = if (pinned) Purple else Muted,
                                                        fontSize = Fs.Caption,
                                                    )
                                                                                                        }
                                                                                }
                    }
                }
            }
        }
    }
}

@Composable
internal fun DetailScreen(
    detail: TitleDetail,
    episodes: List<Episode>,
    error: String?,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onSeason: (Int) -> Unit,
    onEpisode: (Int, Int) -> Unit,
    onList: () -> Unit,
    onTrailer: () -> Unit,
    onRate: (String?) -> Unit,
        onPerson: (Person) -> Unit = {},
        onCollectionPart: (MediaCard) -> Unit = {},
        recacheStatus: (season: Int, episode: Int) -> RecacheStatus? = { _, _ -> null },
        onRecache: (season: Int, episode: Int) -> Unit = { _, _ -> },
        reminded: Boolean = false,
        onRemind: () -> Unit = {},
    ) {
    // The episode the viewer held OK on, waiting for them to confirm the recache.
    var recacheAsk by remember(detail.tmdbId) { mutableStateOf<Pair<Int, Episode>?>(null) }
    recacheAsk?.let { (season, episode) ->
        RecacheDialog(
            season = season,
            episode = episode,
            onConfirm = { onRecache(season, episode.number); recacheAsk = null },
            onDismiss = { recacheAsk = null },
        )
    }
    var selectedSeason by remember(detail.tmdbId) { mutableStateOf(detail.resumeSeason ?: detail.seasons.firstOrNull()?.number ?: 1) }
    // Opening a title otherwise leaves nothing focused, so the first D-pad press
    // lands on "Back" and pressing OK appears to do nothing. Start on Play.
    val playFocus = remember(detail.tmdbId) { FocusRequester() }
    LaunchedEffect(detail.tmdbId) { runCatching { playFocus.requestFocus() } }
    BackHandler(onBack = onBack)

    Box(Modifier.fillMaxSize()) {
        // Backdrop hero behind the metadata, faded into the page background.
        AsyncImage(
            model = detail.backdrop ?: detail.poster,
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().height(430.dp),
            contentScale = ContentScale.Crop,
        )
        Box(
            Modifier.fillMaxWidth().height(430.dp).background(
                Brush.verticalGradient(
                    0.0f to Bg.copy(alpha = 0.35f),
                    0.6f to Bg.copy(alpha = 0.85f),
                    1.0f to Bg,
                ),
            ),
        )

        LazyColumn(
                    modifier = Modifier.testTag("detail-content"),
                    contentPadding = PaddingValues(horizontal = 60.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column {
                    TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
                        IconText(R.drawable.ic_arrow_back, "Back", color = TextPrimary, fontSize = Fs.BodyLarge)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(detail.title, color = TextPrimary, fontSize = Fs.Hero, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    detail.tagline?.takeIf { it.isNotBlank() }?.let {
                        Text(it, color = Muted, fontSize = Fs.BodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        listOfNotNull(
                            detail.year,
                            detail.runtime?.let { "${it}m" },
                            detail.releaseDate?.let { formatReleaseDate(it)?.let { date -> "Released $date" } },
                            detail.rating?.let { "${(it * 10).toInt()}% Match" },
                        ).joinToString(" · "),
                        color = Muted, fontSize = Fs.Body,
                    )
                    if (isNotYetReleased(detail.releaseDate)) {
                        Spacer(Modifier.height(6.dp))
                        NotReleasedBadge()
                    }
                    if (detail.genres.isNotEmpty()) {
                        Text(
                            "Genre · ${detail.genres.joinToString(" · ")}",
                            color = Purple,
                            fontSize = Fs.Body,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(detail.overview, color = TextPrimary.copy(alpha = 0.85f), fontSize = Fs.BodyLarge, modifier = Modifier.width(820.dp), maxLines = 4, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        TvButton(onPlay, Modifier.focusRequester(playFocus), primary = true) {
                            IconText(
                                R.drawable.ic_play,
                                if (detail.mediaType == "tv" && detail.resumeSeason != null && detail.resumeEpisode != null)
                                    "Resume S${detail.resumeSeason}E${detail.resumeEpisode}"
                                else "Play",
                                fontSize = Fs.BodyLarge,
                            )
                        }
                        TvButton(onList) {
                            IconText(if (detail.inMyList) R.drawable.ic_check else R.drawable.ic_add, "My List", color = TextPrimary, fontSize = Fs.BodyLarge)
                        }
                        if (isNotYetReleased(detail.releaseDate)) {
                            TvButton(onRemind, selected = reminded) {
                                IconText(if (reminded) R.drawable.ic_check else R.drawable.ic_bell, if (reminded) "Reminder set" else "Remind me", color = TextPrimary, fontSize = Fs.BodyLarge)
                            }
                        }
                        TvButton(onTrailer) {
                            IconText(R.drawable.ic_play, "Trailer", color = TextPrimary, fontSize = Fs.BodyLarge)
                        }
                        TvButton({ onRate(if (detail.myRating == "up") null else "up") }, Modifier.semantics { contentDescription = "Like" }, selected = detail.myRating == "up") {
                            Icon(painterResource(R.drawable.ic_thumb_up), contentDescription = null, tint = TextPrimary, modifier = Modifier.size(20.dp))
                        }
                        TvButton({ onRate(if (detail.myRating == "down") null else "down") }, Modifier.semantics { contentDescription = "Dislike" }, selected = detail.myRating == "down") {
                            Icon(painterResource(R.drawable.ic_thumb_down), contentDescription = null, tint = TextPrimary, modifier = Modifier.size(20.dp))
                        }
                    }
                    // What a viewer wants before committing: the time this is over,
                    // from the saved position, or the episode Resume/Play would open.
                    // Absent when no runtime is published rather than a placeholder.
                    val nowMs = rememberWallClockMs()
                    detailFinishCaption(detail, episodes, selectedSeason, nowMs)?.let { caption ->
                        Spacer(Modifier.height(12.dp))
                        Text(
                            caption,
                            color = TextPrimary,
                            fontSize = Fs.BodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    error?.let {
                        Text(it, color = ErrorText, fontSize = Fs.Body, modifier = Modifier.padding(top = 12.dp))
                    }
                }
            }

                        val franchise = collectionParts(detail.collection)
                        if (franchise.isNotEmpty()) {
                            item {
                                CollectionRow(
                                    title = detail.collection?.name.orEmpty(),
                                    parts = franchise,
                                    currentId = detail.tmdbId,
                                    onPart = onCollectionPart,
                                )
                            }
                        }

                        if (detail.mediaType == "tv" && detail.seasons.isNotEmpty()) {
                item {
                    Column {
                        Text("Episodes", color = TextPrimary, fontSize = Fs.Title, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(detail.seasons) { season ->
                                val isSelected = season.number == selectedSeason
                                TvButton(
                                    onClick = {
                                        selectedSeason = season.number
                                        onSeason(season.number)
                                    },
                                    selected = isSelected,
                                ) {
                                    Text(
                                        "Season ${season.number}",
                                        color = if (isSelected) Color.White else Muted,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    )
                                }
                            }
                        }
                    }
                }
                items(episodes) { episode ->
                    EpisodeRow(
                        episode,
                        recache = recacheStatus(selectedSeason, episode.number),
                        onLongClick = { recacheAsk = selectedSeason to episode },
                    ) { onEpisode(selectedSeason, episode.number) }
                }
            }

            if (detail.cast.isNotEmpty()) {
                item {
                    Column {
                        Text("Cast", color = TextPrimary, fontSize = Fs.Title, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            items(detail.cast) { person -> CastCard(person) { onPerson(person) } }
                        }
                    }
                }
            }
        }

        // Top-right clock, mirroring the Back affordance on the left.
        Text(
            rememberWallClock(),
            color = TextPrimary,
            fontSize = Fs.BodyLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 26.dp, end = 60.dp),
        )
    }
}

@Composable
internal fun EpisodeRow(
    episode: Episode,
    recache: RecacheStatus? = null,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    TvCard(
        onClick,
        Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.Start,
        onLongClick = onLongClick,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(Modifier.width(112.dp).height(82.dp)) {
                AsyncImage(
                    episode.still, episode.name,
                    Modifier.fillMaxWidth().height(63.dp).clip(RoundedCornerShape(4.dp)),
                    contentScale = ContentScale.Crop,
                )
                if (episode.progress > 0.0) {
                    Box(
                        Modifier
                            .align(Alignment.TopStart)
                            .padding(top = 64.dp)
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(Panel.copy(alpha = 0.95f))
                            .clip(RoundedCornerShape(2.dp)),
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(episode.progress.toFloat())
                                .height(4.dp)
                                .background(if (episode.watched) Purple else Purple.copy(alpha = 0.9f)),
                        )
                    }
                }
                if (isNotYetReleased(episode.airDate)) {
                    NotReleasedBadge(Modifier.align(Alignment.TopStart).padding(4.dp))
                }
                if (recache?.state == RecacheState.Ready) {
                    Text(
                        "READY",
                        color = Color.White,
                        fontSize = Fs.Caption,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .testTag("recache-ready")
                            .background(ReadyGreen, RoundedCornerShape(3.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                    )
                }
                if (episode.watched) {
                    Surface(
                        Modifier.align(Alignment.TopStart).padding(5.dp),
                        color = Color.Black.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(3.dp),
                    ) {
                        Text("WATCHED", color = Color.White, fontSize = Fs.Caption, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp))
                    }
                }
            }
            Column(Modifier.padding(start = 16.dp).weight(1f)) {
                Text(
                    "${episode.number}. ${episode.name}",
                    color = TextPrimary, fontSize = Fs.BodyLarge, fontWeight = FontWeight.SemiBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                episode.airDate?.let { date ->
                    Text("Release date: ${formatReleaseDate(date) ?: date}", color = Purple, fontSize = Fs.Caption, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                recache?.let { status -> RecacheProgress(status) }
                episode.overview?.takeIf { it.isNotBlank() }?.let {
                    Spacer(Modifier.height(4.dp))
                    Text(it, color = Muted, fontSize = Fs.Caption, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

internal val ReadyGreen = Color(0xFF1E8E4E)

/** The recache line on an episode row: a bar while it downloads, then Ready or a failure. */
@Composable
private fun RecacheProgress(status: RecacheStatus) {
    Spacer(Modifier.height(6.dp))
    if (status.state == RecacheState.Running) {
        Box(
            Modifier
                .fillMaxWidth(0.6f)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0xFF3A3050))
                .testTag("recache-progress"),
        ) {
            Box(Modifier.fillMaxWidth(((status.percent ?: 0) / 100f).coerceIn(0.02f, 1f)).height(4.dp).background(Purple))
        }
        Spacer(Modifier.height(4.dp))
    }
    Text(
        recacheLabel(status),
        color = when (status.state) {
            RecacheState.Ready -> Color(0xFF6FD69B)
            RecacheState.Failed -> ErrorText
            RecacheState.Running -> TextPrimary
        },
        fontSize = Fs.Caption,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/** Asked after holding OK on an episode. Cancel is focused first, so a long press is never destructive by itself. */
@Composable
private fun RecacheDialog(season: Int, episode: Episode, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val cancelFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(80)
        runCatching { cancelFocus.requestFocus() }
    }
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = Panel,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(2.dp, Purple),
            modifier = Modifier.widthIn(max = 460.dp).testTag("recache-dialog"),
        ) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Recache S${season}E${episode.number}?", color = TextPrimary, fontSize = Fs.Title, fontWeight = FontWeight.Bold)
                Text(
                    "Deletes the stored copy of \"${episode.name}\" and downloads it again. Use this when the episode won't play or looks wrong. It can take a few minutes.",
                    color = Muted,
                    fontSize = Fs.Body,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TvButton(onClick = onDismiss, modifier = Modifier.focusRequester(cancelFocus)) {
                        Text("Cancel", color = TextPrimary)
                    }
                    TvButton(onClick = onConfirm, primary = true) {
                        Text("Recache", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun CastCard(person: Person, onClick: () -> Unit = {}) {
    TvCard(
        onClick = onClick,
        modifier = Modifier.width(116.dp).testTag("cast-card-${person.id}"),
        contentPadding = PaddingValues(8.dp),
    ) {
        AsyncImage(
            person.profile, person.name,
            Modifier.size(88.dp).clip(CircleShape).background(Panel),
            contentScale = ContentScale.Crop,
        )
        Spacer(Modifier.height(8.dp))
        Text(person.name, color = TextPrimary, fontSize = Fs.Caption, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (person.character.isNotBlank()) {
            Text(person.character, color = Muted, fontSize = Fs.Caption, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun CardActionMenu(
    card: MediaCard,
    inMyList: Boolean,
    canRemoveProgress: Boolean,
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit,
    onToggleList: () -> Unit,
    onRemoveProgress: () -> Unit,
    onMarkWatched: () -> Unit = {},
) {
    val isMovie = card.mediaType.equals("movie", ignoreCase = true)
    val firstFocus = remember(card.mediaType, card.tmdbId) { FocusRequester() }
    LaunchedEffect(card.mediaType, card.tmdbId) {
        delay(80)
        runCatching { firstFocus.requestFocus() }
    }
    BackHandler(onBack = onDismiss)
    Surface(
        modifier = modifier.widthIn(min = 300.dp, max = 430.dp),
        color = Panel.copy(alpha = 0.99f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(2.dp, Purple),
        shadowElevation = 18.dp,
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(card.title, color = TextPrimary, fontSize = Fs.Subtitle, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            TvButton(
                onClick = onToggleList,
                primary = true,
                modifier = Modifier.fillMaxWidth().focusRequester(firstFocus),
            ) {
                Text(if (inMyList) "Remove from My List" else "Add to My List", fontSize = Fs.Body)
            }
            if (isMovie) {
                TvButton(onClick = onMarkWatched, modifier = Modifier.fillMaxWidth()) {
                    Text("Mark as watched", color = TextPrimary, fontSize = Fs.Body)
                }
                TvButton(onClick = onRemoveProgress, modifier = Modifier.fillMaxWidth()) {
                    Text("Mark as unwatched", color = TextPrimary, fontSize = Fs.Body)
                }
            } else if (canRemoveProgress) {
                TvButton(onClick = onRemoveProgress, modifier = Modifier.fillMaxWidth()) {
                    Text("Mark show as unwatched", color = TextPrimary, fontSize = Fs.Body)
                }
            }
            TvButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel", color = TextPrimary, fontSize = Fs.Body)
            }
        }
    }
}

@Composable
internal fun UpdatesScreen(
    currentVersion: String,
    available: AppUpdate?,
    checking: Boolean,
    checkMessage: String?,
    busy: Boolean,
    error: String?,
    onCheck: () -> Unit,
    onInstall: () -> Unit,
    /** Name of the active profile, used in the Preferred source heading. */
    profileName: String? = null,
    /** The active profile's prefs.source, or "auto" while the list is still loading. */
    preferredSource: String = "auto",
    /** The streaming backends this deployment offers, as the server described them. */
    sourceOptions: List<SourceOption> = emptyList(),
    saving: Boolean = false,
    onSelectSource: (String) -> Unit = {},
) {
    val context = LocalContext.current
    val storage = remember(busy, checking, available) {
        runCatching { android.os.StatFs(context.cacheDir.path) }.getOrNull()?.let { it.availableBytes to it.totalBytes }
    }
    val low = storage?.let { isStorageLow(it.first, it.second) } == true
    val primaryFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(120)
        runCatching { primaryFocus.requestFocus() }
    }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Gutter, vertical = 40.dp)
            .testTag("updates-content"),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("App updates", color = TextPrimary, fontSize = Fs.Display, fontWeight = FontWeight.Bold)
        Text("Installed version $currentVersion", color = Muted, fontSize = Fs.BodyLarge)
        if (storage != null) {
            Text(
                "Storage: ${formatStorageSize(storage.first)} free of ${formatStorageSize(storage.second)}",
                color = if (low) ErrorText else Muted,
                fontSize = Fs.BodyLarge,
            )
            if (low) {
                Text(
                    "Storage is nearly full, so Android may refuse to install an update. " +
                        "Uninstall an unused app or clear its data first.",
                    color = ErrorText,
                    fontSize = Fs.Body,
                    modifier = Modifier.widthIn(max = 620.dp),
                )
            }
        }
        when {
            available != null -> {
                Text("Version ${available.versionName} is available", color = TextPrimary, fontSize = Fs.Title, fontWeight = FontWeight.SemiBold)
                if (available.releaseNotes.isNotBlank()) {
                    Text(available.releaseNotes.take(600), color = Muted, fontSize = Fs.Body, maxLines = 8, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 620.dp))
                }
            }
            checkMessage != null -> Text(checkMessage, color = Muted, fontSize = Fs.BodyLarge)
        }
        if (error != null) Text(error, color = ErrorText, fontSize = Fs.Body, maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 620.dp))
        if (busy || checking) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator(Modifier.size(22.dp), color = Purple, strokeWidth = 2.dp)
                Text(if (busy) "Downloading update…" else "Checking for updates…", color = Muted, fontSize = Fs.Body)
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (available != null) {
                    TvButton(onClick = onInstall, primary = true, modifier = Modifier.focusRequester(primaryFocus)) {
                        Text("Install ${available.versionName}", fontSize = Fs.Body)
                    }
                    TvButton(onClick = onCheck) { Text("Check again", color = TextPrimary, fontSize = Fs.Body) }
                } else {
                    TvButton(onClick = onCheck, primary = true, modifier = Modifier.focusRequester(primaryFocus)) {
                        Text("Check for updates", fontSize = Fs.Body)
                    }
                }
            }
        }

        val sourceRows = remember(sourceOptions, preferredSource) { preferredSourceRows(sourceOptions, preferredSource) }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                if (profileName.isNullOrBlank()) "Preferred source" else "Preferred source for $profileName",
                color = TextPrimary,
                fontSize = Fs.Title,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                "Pick which source this profile tries first. Automatic lets Streammore choose.",
                color = Muted,
                fontSize = Fs.Body,
                modifier = Modifier.widthIn(max = 620.dp),
            )
            if (sourceRows.isEmpty()) {
                Text("This server did not offer any sources.", color = Muted, fontSize = Fs.Body)
            } else {
                sourceRows.forEach { row ->
                    PreferredSourceRowItem(row = row, enabled = !saving, onSelect = { onSelectSource(row.key) })
                }
            }
        }
    }
}

/** One row of UpdatesScreen's Preferred source list. */
@Composable
private fun PreferredSourceRowItem(row: PreferredSourceRow, enabled: Boolean, onSelect: () -> Unit) {
    var focused by remember(row.key) { mutableStateOf(false) }
    // A backend the deployment switched off stays listed but cannot be picked.
    val selectable = enabled && !row.disabled
    Row(
        Modifier
            .fillMaxWidth()
            .widthIn(max = 620.dp)
            .testTag("preferred-source-${row.key}")
            .onFocusChanged { focused = it.isFocused || it.hasFocus }
            .focusable(enabled = selectable)
            .clickable(enabled = selectable, onClick = onSelect)
            .clip(RoundedCornerShape(8.dp))
            .background(if (focused) PanelFocused else Panel)
            .border(
                width = if (row.selected || focused) 2.dp else 1.dp,
                color = when {
                    focused -> BorderFocused
                    row.selected -> Purple
                    else -> BorderIdle
                },
                shape = RoundedCornerShape(8.dp),
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            row.label,
            color = if (row.disabled) Muted.copy(alpha = 0.55f) else TextPrimary,
            fontSize = Fs.BodyLarge,
            fontWeight = if (row.selected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.weight(1f),
        )
        row.note?.let { Text(it, color = Muted, fontSize = Fs.Caption) }
        if (row.selected) Text("Current", color = Purple, fontSize = Fs.Caption, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun UpdatePrompt(
    update: AppUpdate,
    modifier: Modifier = Modifier,
    busy: Boolean,
    error: String?,
    onLater: () -> Unit,
    onUpdate: () -> Unit,
) {
    val updateFocus = remember(update.versionName) { FocusRequester() }
    LaunchedEffect(update.versionName, busy, error) {
        if (!busy) {
            delay(80)
            runCatching { updateFocus.requestFocus() }
        }
    }

    Surface(
        modifier = modifier
            .padding(28.dp)
            .widthIn(max = 520.dp),
        color = Panel,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(2.dp, Purple),
        shadowElevation = 18.dp,
    ) {
        Column(Modifier.padding(26.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Version ${update.versionName} is available", color = TextPrimary, fontSize = Fs.Headline, fontWeight = FontWeight.SemiBold)
            if (update.releaseNotes.isNotBlank()) {
                Text(update.releaseNotes.take(500), color = Muted, fontSize = Fs.Body, maxLines = 6, overflow = TextOverflow.Ellipsis)
            }
            if (error != null) Text(error, color = ErrorText, fontSize = Fs.Body, maxLines = 3, overflow = TextOverflow.Ellipsis)
            if (busy) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator(Modifier.size(22.dp), color = Purple, strokeWidth = 2.dp)
                    Text("Downloading update…", color = Muted, fontSize = Fs.Body)
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TvButton(
                        onClick = onUpdate,
                        primary = true,
                        modifier = Modifier.focusRequester(updateFocus),
                    ) { Text("Update now", fontSize = Fs.Body) }
                    TvButton(onClick = onLater) { Text("Later", color = TextPrimary, fontSize = Fs.Body) }
                }
            }
        }
    }
}

@Composable
internal fun ErrorBanner(message: String, modifier: Modifier = Modifier, onRetry: (() -> Unit)? = null) {
    val retryFocus = remember { FocusRequester() }
    LaunchedEffect(message, onRetry != null) {
        if (onRetry != null) {
            delay(150)
            runCatching { retryFocus.requestFocus() }
        }
    }
    Surface(modifier.padding(28.dp), color = ErrorFill, shape = RoundedCornerShape(8.dp)) {
        Row(
            Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                message,
                color = Color.White,
                fontSize = Fs.Body,
                modifier = Modifier.weight(1f, fill = false),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            if (onRetry != null) {
                TvButton(onClick = onRetry, primary = true, modifier = Modifier.focusRequester(retryFocus)) {
                    Text("Retry", fontSize = Fs.Body)
                }
            }
        }
    }
}

/** A short, non-focusable tip. Dismisses itself, so it never steals the D-pad. */
@Composable
internal fun HintBanner(message: String, modifier: Modifier = Modifier) {
    Surface(modifier.padding(28.dp), color = Panel, shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, BorderIdle)) {
        Text(message, color = TextPrimary, fontSize = Fs.Body, modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp))
    }
}

@Composable
internal fun LoadingScreen(error: String?) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (error == null) CircularProgressIndicator(color = Purple)
        else Text(error, color = ErrorText, fontSize = Fs.BodyLarge)
    }
}

/** White text with a black outline and nothing behind it, so subtitles never cover the picture. */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
internal val PlainSubtitleStyle = androidx.media3.ui.CaptionStyleCompat(
    android.graphics.Color.WHITE,
    android.graphics.Color.TRANSPARENT,
    android.graphics.Color.TRANSPARENT,
    androidx.media3.ui.CaptionStyleCompat.EDGE_TYPE_OUTLINE,
    android.graphics.Color.BLACK,
    null,
)

// Media3's DefaultHttpDataSource/DefaultMediaSourceFactory are marked @UnstableApi.
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
internal fun PlayerScreen(
    source: String,
    title: String,
    season: Int? = null,
    episode: Int? = null,
    subtitles: List<SubtitleTrack>,
    cookie: String?,
    nextEpisode: NextEpisodeInfo? = null,
    sources: List<StreamSource> = emptyList(),
    episodeList: List<Episode> = emptyList(),
    onSelectSource: (StreamSource, Long) -> Unit = { _, _ -> },
    onSelectEpisode: (Episode) -> Unit = {},
    initialPositionMs: Long? = null,
    introEndSeconds: Long? = null,
    recapEndSeconds: Long? = null,
    tmdbId: Int? = null,
    audioSource: String? = null,
    onProgress: (position: Long, duration: Long) -> Unit = { _, _ -> },
    onPlayNext: (NextEpisodeInfo) -> Unit = {},
    onBack: () -> Unit,
    liveProgramTitle: String? = null,
    liveNextProgramTitle: String? = null,
    liveNextProgramStartMs: Long? = null,
    nextEpisodeError: String? = null,
    /**
     * True when nothing follows this stream — a movie, or a series' last episode.
     * The player then hands the viewer back to the page that started it instead of
     * leaving them on a finished frame.
     */
    autoExitWhenFinished: Boolean = false,
    /** What this profile picked last time; applied before the viewer touches a menu. */
    preferredAudioLanguage: String? = null,
    preferredSubtitleLanguage: String? = null,
    onAudioLanguageChosen: (String) -> Unit = {},
    onSubtitleChosen: (String?) -> Unit = {},
    /** Episodes that started by themselves since a button was last pressed, across episodes. */
    unattendedEpisodes: Int = 0,
    onUnattendedEpisodes: (Int) -> Unit = {},
) {
    val context = LocalContext.current
    val activity = context as? Activity
    // The next episode, held back until the viewer says they are still there.
    var stillWatchingFor by remember(source) { mutableStateOf<NextEpisodeInfo?>(null) }
    // While that question is up the TV may go to sleep as usual.
    DisposableEffect(stillWatchingFor != null) {
        if (stillWatchingFor == null) activity?.window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            activity?.window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    var playerError by remember(source) { mutableStateOf<String?>(null) }
    var chromeVisible by remember(source) { mutableStateOf(false) }
    // The name of the control the D-pad is on, shown beside the icon-only buttons.
    var focusedControl by remember(source) { mutableStateOf<String?>(null) }
    // Paused by the viewer (not merely buffering): the controls stay up while paused.
    var paused by remember(source) { mutableStateOf(false) }
    var interactionTick by remember(source) { mutableStateOf(0) }
    var qualityMenuOpen by remember(source) { mutableStateOf(false) }
    var subtitleMenuOpen by remember(source) { mutableStateOf(false) }
    var audioTrackMenuOpen by remember(source) { mutableStateOf(false) }
    var sourceMenuOpen by remember(source) { mutableStateOf(false) }
    var episodeMenuOpen by remember(source) { mutableStateOf(false) }
    var settingsMenuOpen by remember(source) { mutableStateOf(false) }
    var autoNextEnabled by remember(source) { mutableStateOf(true) }
    val restoredSubtitle = remember(source) { resolveSubtitlePreference(preferredSubtitleLanguage, subtitles) }
    var selectedSubtitle by remember(source) { mutableStateOf(restoredSubtitle) }
    var selectedQualityLabel by remember(source) { mutableStateOf("Auto") }
    var availableQualities by remember(source) { mutableStateOf<List<AvailableVideoQuality>>(emptyList()) }
    var audioTracks by remember(source) { mutableStateOf<List<AvailableAudioTrack>>(emptyList()) }
    var audioTracksDiscovered by remember(source) { mutableStateOf(false) }
    var selectedAudioTrackKey by remember(source) { mutableStateOf<String?>(null) }
    var nextPromptVisible by remember(source, nextEpisode) { mutableStateOf(false) }
    var nextPromptDismissed by remember(source, nextEpisode) { mutableStateOf(false) }
    var countdownSeconds by remember(source, nextEpisode) { mutableStateOf(30) }
    var nextStarted by remember(source, nextEpisode) { mutableStateOf(false) }
    // The last known position of a finished episode. player.stop() releases the
    // upstream connection but must never let a later progress write slip back to 0.
    var finishingPositionMs by remember(source) { mutableStateOf(0L) }
    // Set by the player listener when the episode ends, either cleanly or because
    // the provider closed the file early.
    var endOfMediaReached by remember(source) { mutableStateOf(false) }
    // True when that end came from an early provider close rather than STATE_ENDED,
    // so the auto-next preference can still be honoured.
    var endOfMediaError by remember(source) { mutableStateOf(false) }
    var nextActionFocused by remember(source, nextEpisode) { mutableStateOf("play") }
    var playbackPosition by remember(source) { mutableStateOf(0L) }
    var playbackDuration by remember(source) { mutableStateOf(0L) }
    var isPlaying by remember(source) { mutableStateOf(true) }
    // Whether this source ever reached playing. Once true it stays true, so a pause
    // later on is not mistaken for a source that never started.
    var playbackStarted by remember(source) { mutableStateOf(false) }
    // True once an Ownstream source has been waiting long enough that it is not a cached title.
    var preparingWaitPassed by remember(source) { mutableStateOf(false) }
    LaunchedEffect(source) {
        if (isOwnstreamUrl(source)) {
            delay(PREPARING_VIDEO_DELAY_MS)
            preparingWaitPassed = true
        }
    }
    var introDbTimings by remember(tmdbId, season, episode) { mutableStateOf(IntroDbTimings()) }
    var skipTarget by remember(source) { mutableStateOf<SkipTarget?>(null) }
    var dismissedSkipTarget by remember(source) { mutableStateOf<SkipTarget?>(null) }
    var skipButtonFocused by remember(source) { mutableStateOf(false) }
    val qualityFocus = remember(source) { FocusRequester() }
    val qualityOptionFocus = remember(source) { FocusRequester() }
    val audioTrackFocus = remember(source) { FocusRequester() }
    val audioTrackOptionFocus = remember(source) { FocusRequester() }
    val nextFocus = remember(source, nextEpisode) { FocusRequester() }
    val nextCloseFocus = remember(source, nextEpisode) { FocusRequester() }
    val skipActionFocus = remember(source) { FocusRequester() }
    val skipPromptTarget = skipTarget.takeIf {
        shouldShowSkipPrompt(it, dismissedSkipTarget, nextPromptVisible)
    }
    val chromeSkipTarget = skipTarget?.takeIf {
        it != dismissedSkipTarget && it != skipPromptTarget && !nextPromptVisible
    }
    val playerFocus = remember(source) { FocusRequester() }
    val playFocus = remember(source) { FocusRequester() }
    val seekFocus = remember(source) { FocusRequester() }
    val episodeFocus = remember(source) { FocusRequester() }
    val episodesButtonFocus = remember(source) { FocusRequester() }
    val subtitleFocus = remember(source) { FocusRequester() }
    val subtitleOptionFocus = remember(source) { FocusRequester() }
    val sourceFocus = remember(source) { FocusRequester() }
    val sourceOptionFocus = remember(source) { FocusRequester() }
    val settingsFocus = remember(source) { FocusRequester() }
    val settingsOptionFocus = remember(source) { FocusRequester() }
    val trackSelector = remember(source, audioSource) {
        DefaultTrackSelector(context).apply {
            // Xtream MKV files may list Russian/Ukrainian before English. Prefer
            // English automatically while leaving the other tracks available to
            // Media3's track selector.
            parameters = buildUponParameters()
                .setPreferredAudioLanguage(normalizedLanguage(preferredAudioLanguage) ?: "en")
                .apply { restoredSubtitle?.let { setPreferredTextLanguage(it) } }
                .build()
        }
    }
    val player = remember(source, audioSource, trackSelector) {
        // Subtitle files come from the authenticated /api/subtitles/file route, so
        // ExoPlayer's own requests have to carry the session cookie.
        // Only the Streammore host gets it: stream URLs can point at third-party hosts.
        val httpFactory = DefaultHttpDataSource.Factory().apply {
            // An uncached Ownstream title keeps the first request open while it is fetched.
            if (isOwnstreamUrl(source)) {
                setConnectTimeoutMs(OWNSTREAM_CONNECT_TIMEOUT_MS)
                setReadTimeoutMs(OWNSTREAM_READ_TIMEOUT_MS)
            }
        }
        val dataSourceFactory: androidx.media3.datasource.DataSource.Factory =
            if (cookie.isNullOrBlank()) httpFactory else androidx.media3.datasource.ResolvingDataSource.Factory(httpFactory) { dataSpec ->
                if (shouldSendSessionCookie(dataSpec.uri.toString(), BuildConfig.STREAMMORE_BASE_URL)) {
                    dataSpec.withAdditionalHeaders(mapOf("Cookie" to cookie))
                } else {
                    dataSpec
                }
            }
        val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory)
        val loadControl = if (source.contains("/api/livetv/xtream/") && source.contains(".remux.ts")) {
            // Xtream remux sessions replay a rolling ten-second history to every
            // viewer, including viewers joining an already-running channel.
            DefaultLoadControl.Builder()
                .setBufferDurationsMs(10_000, 30_000, 1_000, 2_000)
                .build()
        } else {
            DefaultLoadControl.Builder().build()
        }
        ExoPlayer.Builder(context)
            .setLoadControl(loadControl)
            .setTrackSelector(trackSelector)
            .setMediaSourceFactory(mediaSourceFactory)
            .build()
            .apply {
                // The listener cannot reference the `player` val that this block
                // produces, so it captures the instance being configured instead.
                val self = this
                addListener(object : Player.Listener {
                    override fun onTracksChanged(tracks: Tracks) {
                        availableQualities = availableVideoQualities(tracks)
                        audioTracks = availableAudioTracks(tracks)
                        audioTracksDiscovered = true
                        if (selectedAudioTrackKey != null && audioTracks.none { it.key == selectedAudioTrackKey }) {
                            selectedAudioTrackKey = null
                        }
                    }
                    override fun onPlayerError(error: PlaybackException) {
                        val duration = self.duration.takeIf { it > 0L } ?: playbackDuration
                        val position = self.currentPosition.coerceAtLeast(0L)
                        if (isEndOfMediaFailure(error.errorCode, position, duration)) {
                            // Xtream hosts close a finished MKV a few seconds early and
                            // Media3 reports that as a network/container error. Treating
                            // it as a failure leaves the viewer on a stuck countdown, so
                            // it counts as the episode ending instead.
                            Log.w("StreammorePlayer", "playback ended early at ${position}ms of ${duration}ms (${error.errorCodeName})")
                            endOfMediaError = true
                            endOfMediaReached = true
                            return
                        }
                        // A source that fails outright gets no start window: the next
                        // source the server ranked takes over at once, resuming where
                        // this one stopped. Only the last source is left to report the
                        // error, because there is nothing else to try.
                        val next = nextSourceAfter(sources, source)
                        if (next != null) {
                            Log.w(
                                "StreammorePlayer",
                                "source failed (${error.errorCodeName}) at ${position}ms — trying ${next.name}",
                            )
                            onSelectSource(next, resumePositionForFallback(position, initialPositionMs))
                            return
                        }
                        playerError = "Playback stopped. Check your connection and press OK to retry."
                        Log.e("StreammorePlayer", "Playback failed for ${Uri.parse(source).host}:${Uri.parse(source).port}", error)
                    }
                    override fun onIsPlayingChanged(playing: Boolean) {
                        isPlaying = playing
                        if (playing) playbackStarted = true
                    }
                    override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                        paused = !playWhenReady
                        if (!playWhenReady) chromeVisible = true
                    }
                })
                val tracks = subtitles.map { item ->
                    MediaItem.SubtitleConfiguration.Builder(Uri.parse(item.url))
                        .setMimeType(MimeTypes.TEXT_VTT)
                        .setLanguage(item.language)
                        .setLabel(item.label)
                        .setSelectionFlags(C.SELECTION_FLAG_AUTOSELECT)
                        .build()
                }
                val videoItem = MediaItem.Builder()
                    .setUri(Uri.parse(source))
                    .setSubtitleConfigurations(tracks)
                    .build()
                if (!audioSource.isNullOrBlank()) {
                    val videoMediaSource = mediaSourceFactory.createMediaSource(videoItem)
                    val audioMediaSource = mediaSourceFactory.createMediaSource(MediaItem.fromUri(Uri.parse(audioSource)))
                    setMediaSource(MergingMediaSource(videoMediaSource, audioMediaSource))
                } else {
                    setMediaItem(videoItem)
                }
                initialPositionMs?.takeIf { it > 0L }?.let { seekTo(it) }
                prepare()
                playWhenReady = true
            }
    }

    // A source that never starts playing is not worth waiting on: after the start
    // window the player hands over to the next source the server ranked, which is
    // how a profile's preferred backend failing still ends in playback instead of an
    // error banner. The chain is bounded by the list — the last source keeps the
    // screen rather than looping back onto one that already failed.
    LaunchedEffect(source, sources.size) {
        val next = nextSourceAfter(sources, source) ?: return@LaunchedEffect
        val startedAt = System.currentTimeMillis()
        val startWindow = playbackStartTimeoutMs(source)
        delay(startWindow)
        val elapsed = System.currentTimeMillis() - startedAt
        val paused = runCatching { !player.playWhenReady }.getOrDefault(false)
        if (shouldTryNextSource(elapsed, playbackStarted, paused, next != null, startWindow)) {
            Log.w(
                "StreammorePlayer",
                "no playback after ${elapsed}ms on ${Uri.parse(source).host} — trying ${next.name}",
            )
            onSelectSource(next, initialPositionMs ?: 0L)
        }
    }

    LaunchedEffect(source) {
        withFrameNanos { }
        delay(150)
        runCatching { playerFocus.requestFocus() }
    }

    // Every advance to the next episode goes through here. The player is stopped
    // first so this episode's Xtream connection is released before the next source
    // is resolved: these accounts are commonly max_connections=1 and the account
    // carrying the episode that just finished is usually also a candidate for the
    // next one, so resolving while it is still held fails with
    // all-accounts-at-capacity and the next episode never starts.
    fun handOffToNext(next: NextEpisodeInfo, automatic: Boolean = false) {
        if (nextStarted || stillWatchingFor != null) return
        nextPromptVisible = false
        val duration = player.duration.takeIf { it > 0L } ?: playbackDuration
        val position = player.currentPosition.coerceAtLeast(0L)
        if (duration > 0L) {
            finishingPositionMs = maxOf(finishingPositionMs, position)
            onProgress(position, duration)
        }
        runCatching { player.stop() }
        if (automatic && shouldAskStillWatching(unattendedEpisodes)) {
            chromeVisible = false
            stillWatchingFor = next
            return
        }
        nextStarted = true
        if (automatic) onUnattendedEpisodes(unattendedEpisodes + 1)
        onPlayNext(next)
    }

    // The prompt's Play action also serves as the retry after a failed resolve.
    fun requestNextEpisode() {
        val next = nextEpisode ?: return
        if (nextEpisodeError != null) nextStarted = false
        handOffToNext(next)
    }

    LaunchedEffect(endOfMediaReached, endOfMediaError, nextEpisode, nextPromptDismissed, autoNextEnabled) {
        val next = nextEpisode ?: return@LaunchedEffect
        if (!endOfMediaReached || nextPromptDismissed) return@LaunchedEffect
        // An early close is only auto-advanced when the viewer left auto-next on;
        // otherwise the prompt offers the next episode instead.
        if (endOfMediaError && !autoNextEnabled) {
            nextPromptVisible = true
            return@LaunchedEffect
        }
        handOffToNext(next, automatic = true)
    }

    // A movie, or a series with nothing left after this episode, has no next episode
    // to offer: ending on a frozen frame is a dead end, so return to the page that
    // started playback. An early provider close counts as the end too, otherwise the
    // viewer is left staring at a network error when the file really is over.
    LaunchedEffect(endOfMediaReached, autoExitWhenFinished) {
        if (!endOfMediaReached || !autoExitWhenFinished) return@LaunchedEffect
        delay(AutoExitAfterEndMs)
        onBack()
    }

    // A failure to start the next episode must be visible even when the prompt was
    // not on screen yet, because that failure is what leaves the viewer stuck.
    LaunchedEffect(nextEpisodeError) {
        if (nextEpisodeError != null && nextEpisode != null && !nextPromptDismissed) {
            nextPromptVisible = true
        }
    }

    fun applyQuality(quality: AvailableVideoQuality?) {
        val parameters = trackSelector.buildUponParameters()
            .clearVideoSizeConstraints()
            .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
            .setForceLowestBitrate(false)
            .setForceHighestSupportedBitrate(false)
        if (quality != null) {
            parameters.addOverride(TrackSelectionOverride(quality.group, quality.trackIndices))
            selectedQualityLabel = quality.label
        } else {
            selectedQualityLabel = "Auto"
        }
        trackSelector.parameters = parameters.build()
        qualityMenuOpen = false
    }

    fun applyAudioTrack(track: AvailableAudioTrack?) {
        val parameters = trackSelector.buildUponParameters()
            .clearOverridesOfType(C.TRACK_TYPE_AUDIO)
        if (track != null) {
            parameters.addOverride(TrackSelectionOverride(track.group, listOf(track.trackIndex)))
            selectedAudioTrackKey = track.key
            normalizedLanguage(track.language)?.let(onAudioLanguageChosen)
        } else {
            selectedAudioTrackKey = null
        }
        trackSelector.parameters = parameters.build()
        audioTrackMenuOpen = false
    }

    fun applySubtitle(language: String?) {
        val parameters = trackSelector.buildUponParameters()
            .setRendererDisabled(C.TRACK_TYPE_TEXT, language == null)
            .setPreferredTextLanguage(language)
            .build()
        trackSelector.parameters = parameters
        selectedSubtitle = language
        onSubtitleChosen(language)
        subtitleMenuOpen = false
    }

    fun seekToPosition(positionMs: Long) {
        val duration = player.duration.takeIf { it > 0L } ?: playbackDuration
        if (duration <= 0L) return
        val target = positionMs.coerceIn(0L, duration)
        player.seekTo(target)
        playbackPosition = target
        chromeVisible = true
        interactionTick++
    }

    // Where a held left or right key has got to. The player seeks there on release.
    val scrubber = remember(source) { SeekScrubber() }
    var scrubMs by remember(source) { mutableStateOf<Long?>(null) }
    var openOnSeekBar by remember(source) { mutableStateOf(false) }
    val shownPosition = scrubMs ?: playbackPosition

    fun scrub(direction: Int, event: androidx.compose.ui.input.key.KeyEvent) {
        val duration = player.duration.takeIf { it > 0L } ?: playbackDuration
        val key = event.nativeKeyEvent
        scrubMs = scrubber.press(direction, key.eventTime, key.downTime, player.currentPosition, duration)
        if (scrubMs != null) playbackDuration = duration
        if (!chromeVisible) {
            // Focus lands on the seek bar, so the next press carries on seeking.
            openOnSeekBar = scrubMs != null
            chromeVisible = true
        }
        interactionTick++
    }

    fun finishScrub() {
        scrubber.release()?.let { seekToPosition(it) }
        scrubMs = null
    }

    // The release can go missing, for example when a dialog takes over the remote.
    LaunchedEffect(scrubMs, interactionTick) {
        if (scrubMs != null) {
            delay(700)
            finishScrub()
        }
    }

    LaunchedEffect(player, nextEpisode, nextPromptDismissed) {
        if (nextEpisode == null || nextPromptDismissed) return@LaunchedEffect
        while (true) {
            val duration = player.duration
            val position = player.currentPosition
            if (duration > 0 && duration - position <= 30_000) {
                val remaining = (duration - position).coerceAtLeast(0)
                countdownSeconds = ((remaining + 999) / 1_000).toInt()
                nextPromptVisible = true
                if (remaining <= 0 && autoNextEnabled && !nextStarted) {
                    handOffToNext(nextEpisode, automatic = true)
                    break
                }
            }
            delay(500)
        }
    }

    LaunchedEffect(source) {
        delay(700)
        if (chromeVisible) playFocus.requestFocus()
    }

    LaunchedEffect(chromeVisible) {
        if (chromeVisible) {
            delay(80)
            val onSeekBar = openOnSeekBar && runCatching { seekFocus.requestFocus() }.isSuccess
            openOnSeekBar = false
            if (!onSeekBar) playFocus.requestFocus()
        }
    }

    // Opening a menu moves focus into it; closing one hands focus back to the button
    // that opened it. Another menu opening at the same moment keeps the focus it took.
    fun anyMenuOpen() = qualityMenuOpen || audioTrackMenuOpen || subtitleMenuOpen ||
        sourceMenuOpen || episodeMenuOpen || settingsMenuOpen

    LaunchedEffect(episodeMenuOpen) {
        delay(80)
        runCatching {
            if (episodeMenuOpen) {
                if (episodeList.isNotEmpty()) episodeFocus.requestFocus()
            } else if (!anyMenuOpen()) {
                episodesButtonFocus.requestFocus()
            }
        }
    }

    LaunchedEffect(qualityMenuOpen) {
        delay(80)
        runCatching {
            if (qualityMenuOpen) qualityOptionFocus.requestFocus() else if (!anyMenuOpen()) qualityFocus.requestFocus()
        }
    }

    LaunchedEffect(audioTrackMenuOpen) {
        delay(80)
        runCatching {
            if (audioTrackMenuOpen) audioTrackOptionFocus.requestFocus() else if (!anyMenuOpen()) audioTrackFocus.requestFocus()
        }
    }

    LaunchedEffect(subtitleMenuOpen) {
        delay(80)
        runCatching {
            if (subtitleMenuOpen) subtitleOptionFocus.requestFocus() else if (!anyMenuOpen()) subtitleFocus.requestFocus()
        }
    }

    LaunchedEffect(sourceMenuOpen) {
        delay(80)
        runCatching {
            if (sourceMenuOpen) sourceOptionFocus.requestFocus() else if (!anyMenuOpen()) sourceFocus.requestFocus()
        }
    }

    LaunchedEffect(settingsMenuOpen) {
        delay(80)
        runCatching {
            if (settingsMenuOpen) settingsOptionFocus.requestFocus() else if (!anyMenuOpen()) settingsFocus.requestFocus()
        }
    }

    LaunchedEffect(tmdbId, season, episode) {
        // IntroDB exposes public, read-only timings; a miss or network failure is
        // deliberately treated as no metadata so playback is never blocked.
        introDbTimings = fetchIntroDbTimings(tmdbId, season, episode)
    }

    LaunchedEffect(player, chromeVisible, introDbTimings, introEndSeconds, recapEndSeconds) {
        while (true) {
            val position = player.currentPosition.coerceAtLeast(0L)
            val target = chooseSkipTarget(
                positionMs = position,
                timings = introDbTimings,
                customIntroEndSeconds = introEndSeconds,
                customRecapEndSeconds = recapEndSeconds,
            )
            if (target != skipTarget) {
                if (target == null) dismissedSkipTarget = null
                skipTarget = target
            }
            if (chromeVisible) {
                playbackPosition = position
                playbackDuration = player.duration.coerceAtLeast(0L)
                isPlaying = player.isPlaying
            }
            delay(250)
        }
    }

    LaunchedEffect(interactionTick, chromeVisible, paused, qualityMenuOpen, subtitleMenuOpen, audioTrackMenuOpen, sourceMenuOpen, episodeMenuOpen, settingsMenuOpen) {
        if (chromeVisible && !paused && !qualityMenuOpen && !subtitleMenuOpen && !audioTrackMenuOpen && !sourceMenuOpen && !episodeMenuOpen && !settingsMenuOpen) {
            delay(5_000)
            chromeVisible = false
        }
    }

    LaunchedEffect(player) {
        while (true) {
            delay(10_000)
            val duration = player.duration
            val position = maxOf(player.currentPosition, finishingPositionMs)
            if (duration > 0L && position > 0L) {
                onProgress(position, duration)
            }
        }
    }

    LaunchedEffect(skipPromptTarget) {
        skipButtonFocused = false
        if (skipPromptTarget == null) return@LaunchedEffect
        // The popup is composed above PlayerView; retry after frames until the
        // button reports actual focus, rather than assuming requestFocus succeeded.
        repeat(5) {
            withFrameNanos { }
            runCatching { skipActionFocus.requestFocus() }
            withFrameNanos { }
            if (skipButtonFocused) return@LaunchedEffect
            delay(80)
        }
    }

    LaunchedEffect(nextPromptVisible, nextEpisode) {
        if (nextPromptVisible && nextEpisode != null && !nextPromptDismissed) {
            nextActionFocused = "play"
            repeat(4) {
                withFrameNanos { }
                delay(80)
                val focused = runCatching { nextFocus.requestFocus(); true }.getOrDefault(false)
                if (focused) return@LaunchedEffect
            }
        }
    }

    fun skipActiveSegment(target: SkipTarget) {
        dismissedSkipTarget = target
        runCatching { player.seekTo(target.targetMs) }
        chromeVisible = true
        interactionTick++
    }

    DisposableEffect(player, nextEpisode) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                // The hand-off (releasing this stream before resolving the next
                // episode) runs in composition, where it can reach the player. A
                // stream with nothing after it is caught by the auto-exit effect
                // instead, which is why this is set unconditionally.
                if (playbackState == Player.STATE_ENDED) {
                    endOfMediaReached = true
                }
            }
        }
        player.addListener(listener)
        onDispose {
            val duration = player.duration
            // A finished episode has been handed off, which stops the player: fall
            // back to the position captured then so progress cannot regress to 0.
            val position = maxOf(player.currentPosition, finishingPositionMs)
            if (duration > 0L && position > 0L) {
                onProgress(position, duration)
            }
            player.removeListener(listener)
            player.release()
        }
    }
    BackHandler {
        when {
            nextPromptVisible && !nextPromptDismissed -> {
                nextPromptDismissed = true
                nextPromptVisible = false
            }
            skipPromptTarget != null -> {
                dismissedSkipTarget = skipPromptTarget
                chromeVisible = true
                interactionTick++
            }
            qualityMenuOpen -> qualityMenuOpen = false
            subtitleMenuOpen -> subtitleMenuOpen = false
            audioTrackMenuOpen -> audioTrackMenuOpen = false
            sourceMenuOpen -> sourceMenuOpen = false
            episodeMenuOpen -> episodeMenuOpen = false
            settingsMenuOpen -> settingsMenuOpen = false
            else -> onBack()
        }
    }

    fun keepControlsVisible(modifier: Modifier = Modifier, label: String? = null): Modifier = modifier.onFocusChanged {
        if (it.isFocused) {
            chromeVisible = true
            interactionTick++
            if (label != null) focusedControl = label
        } else if (label != null && focusedControl == label) {
            focusedControl = null
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .focusRequester(playerFocus)
            .focusable()
            .background(Color.Black)
            .onPreviewKeyEvent { event ->
                val seekDirection = when (event.key) {
                    Key.DirectionLeft -> -1
                    Key.DirectionRight -> 1
                    else -> 0
                }
                if (event.type == KeyEventType.KeyDown && unattendedEpisodes > 0) onUnattendedEpisodes(0)
                if (seekDirection != 0 && scrubMs != null) {
                    if (event.type == KeyEventType.KeyDown) scrub(seekDirection, event) else finishScrub()
                    true
                } else if (event.type == KeyEventType.KeyDown && nextPromptVisible && nextEpisode != null && !nextPromptDismissed && event.key in setOf(Key.DirectionCenter, Key.Enter)) {
                    if (nextActionFocused == "close") {
                        nextPromptDismissed = true
                        nextPromptVisible = false
                    } else {
                        requestNextEpisode()
                    }
                    true
                } else if (event.type == KeyEventType.KeyDown && skipPromptTarget != null) {
                    when (event.key) {
                        Key.DirectionCenter, Key.Enter -> {
                            skipActiveSegment(skipPromptTarget)
                            true
                        }
                        Key.DirectionUp, Key.DirectionDown, Key.DirectionLeft, Key.DirectionRight -> true
                        else -> false
                    }
                } else if (event.type == KeyEventType.KeyDown && !chromeVisible && seekDirection != 0) {
                    scrub(seekDirection, event)
                    true
                } else if (event.type == KeyEventType.KeyDown && event.key in setOf(
                        Key.DirectionUp,
                        Key.DirectionDown,
                        Key.DirectionCenter,
                        Key.Enter,
                    )) {
                    chromeVisible = true
                    interactionTick++
                    false
                } else {
                    false
                }
            },
    ) {
        AndroidView(
            { PlayerView(it).apply {
                this.player = player
                isFocusable = false
                isFocusableInTouchMode = false
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                setEnableComposeSurfaceSyncWorkaround(true)
                setKeepContentOnPlayerReset(true)
                setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                useController = false
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                subtitleView?.setStyle(PlainSubtitleStyle)
            } },
            update = { view ->
                if (view.player !== player) view.player = player
            },
            modifier = Modifier.fillMaxSize(),
        )
        androidx.compose.animation.AnimatedVisibility(
            visible = shouldShowPreparingVideo(
                source,
                hasStartedPlayback = playbackStarted,
                failed = playerError != null,
                waitedMs = if (preparingWaitPassed) PREPARING_VIDEO_DELAY_MS else 0L,
            ),
            modifier = Modifier.fillMaxSize(),
            enter = androidx.compose.animation.EnterTransition.None,
            exit = androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(300)),
        ) {
            PreparingStreamOverlay(Modifier.fillMaxSize())
        }
        if (chromeVisible) {
            // The clock is part of the playback UI and hides with the controls.
            val clockMs = rememberWallClockMs()
            Text(
                formatWallClock(clockMs),
                color = Color.White,
                fontSize = Fs.BodyLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                style = TextStyle(shadow = Shadow(color = Color.Black, blurRadius = 8f)),
                modifier = Modifier.align(Alignment.TopEnd).padding(end = 28.dp, top = 20.dp),
            )
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.72f),
                        0.42f to Color.Transparent,
                        0.70f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.90f),
                    ),
                ),
            )
            Row(
                // The row stops 96dp short of the right edge — the clock's 28dp margin
                // plus its ~43dp of text and a gap — so a long title ellipsises in front
                // of the clock instead of running underneath it.
                Modifier.align(Alignment.TopStart).fillMaxWidth().padding(start = 24.dp, top = 20.dp, end = 96.dp),
                verticalAlignment = Alignment.Top,
            ) {
                TextButton(onClick = onBack, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) {
                    Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Back", tint = Color.White, modifier = Modifier.size(28.dp))
                }
                Column(Modifier.padding(start = 12.dp).weight(1f)) {
                    // The row reserves the clock's corner on its right, so a long title
                    // ellipsises instead of running underneath it.
                    Text(title, color = Color.White, fontSize = Fs.Subtitle, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (season != null && episode != null) {
                        Text("Season $season · Episode $episode", color = Muted, fontSize = Fs.Body)
                    }
                }
            }

            Column(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 28.dp, vertical = 22.dp),
            ) {
                if (chromeSkipTarget != null) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TvButton(onClick = { skipActiveSegment(chromeSkipTarget) }) {
                            Text(chromeSkipTarget.label, color = TextPrimary, fontSize = Fs.Body)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                liveProgramTitle?.takeIf { it.isNotBlank() }?.let {
                    Text("ON NOW · $it", color = Purple, fontSize = Fs.Body, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(4.dp))
                }
                liveNextProgramTitle?.takeIf { it.isNotBlank() }?.let { next ->
                    val scheduled = liveNextProgramStartMs?.let(::formatLiveProgrammeTime)
                    Text(
                        "UP NEXT · $next${scheduled?.let { " · $it" } ?: ""}",
                        color = Muted,
                        fontSize = Fs.Body,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(8.dp))
                }
                if (playbackDuration > 0L) {
                    // Directly above the seek bar: what time this is over from where
                    // the viewer is now, so they can decide whether to finish it.
                    playbackFinishCaption(clockMs, shownPosition, playbackDuration)?.let { caption ->
                        Text(caption, color = TextPrimary, fontSize = Fs.Body, maxLines = 1)
                        Spacer(Modifier.height(2.dp))
                    }
                    Slider(
                        value = (shownPosition.toFloat() / playbackDuration.toFloat()).coerceIn(0f, 1f),
                        onValueChange = { fraction ->
                            seekToPosition((fraction * playbackDuration).toLong())
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = Purple,
                            activeTrackColor = Purple,
                            inactiveTrackColor = Color.White.copy(alpha = 0.28f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                            .focusRequester(seekFocus)
                            .focusable()
                            .onPreviewKeyEvent { event ->
                                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                                when (event.key) {
                                    Key.DirectionLeft -> { scrub(-1, event); true }
                                    Key.DirectionRight -> { scrub(1, event); true }
                                    Key.DirectionCenter, Key.Enter -> { player.playWhenReady = !player.isPlaying; true }
                                    else -> false
                                }
                            }
                            .focusProperties { down = playFocus }
                            .onFocusChanged { if (it.isFocused) { chromeVisible = true; interactionTick++ } },
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = { player.playWhenReady = !player.isPlaying },
                        modifier = Modifier
                            .focusRequester(playFocus)
                            .focusProperties { up = seekFocus }
                            .onFocusChanged { if (it.isFocused) { chromeVisible = true; interactionTick++ } },
                    ) {
                        Icon(
                            painterResource(if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play),
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                    TextButton(onClick = { player.seekTo((player.currentPosition - 10_000L).coerceAtLeast(0L)) }, modifier = keepControlsVisible()) {
                        IconText(R.drawable.ic_replay, "10", modifier = Modifier.semantics { contentDescription = "Back 10 seconds" }, color = Color.White, fontSize = Fs.BodyLarge)
                    }
                    TextButton(onClick = { player.seekTo((player.currentPosition + 10_000L).coerceAtMost(player.duration.coerceAtLeast(0L))) }, modifier = keepControlsVisible()) {
                        IconText(R.drawable.ic_forward, "10", modifier = Modifier.semantics { contentDescription = "Forward 10 seconds" }, color = Color.White, fontSize = Fs.BodyLarge)
                    }
                    if (nextEpisode != null) {
                        NextEpisodeButton(onClick = { requestNextEpisode() }, modifier = keepControlsVisible(label = "Next episode"))
                    }
                    Text(
                        "${formatPlayerTime(shownPosition)} / ${formatPlayerTime(playbackDuration)}",
                        color = TextPrimary,
                        fontSize = Fs.Body,
                    )
                    Box(Modifier.weight(1f).padding(horizontal = 12.dp), contentAlignment = Alignment.CenterEnd) {
                        focusedControl?.let { Text(it, color = Muted, fontSize = Fs.Body, maxLines = 1) }
                    }
                    if (subtitles.isNotEmpty()) {
                        TextButton(onClick = {
                            subtitleMenuOpen = !subtitleMenuOpen
                            audioTrackMenuOpen = false
                            settingsMenuOpen = false
                            qualityMenuOpen = false
                            sourceMenuOpen = false
                            episodeMenuOpen = false
                        }, modifier = keepControlsVisible(Modifier.focusRequester(subtitleFocus), label = if (selectedSubtitle == null) "Subtitles" else "Subtitles: $selectedSubtitle")) {
                            Icon(
                                painterResource(R.drawable.ic_captions),
                                contentDescription = "Subtitles",
                                tint = if (selectedSubtitle == null) Color.White else Purple,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                    AudioTrackSelectorButton(
                        onClick = {
                            audioTrackMenuOpen = !audioTrackMenuOpen
                            qualityMenuOpen = false
                            subtitleMenuOpen = false
                            sourceMenuOpen = false
                            episodeMenuOpen = false
                            settingsMenuOpen = false
                        },
                        modifier = keepControlsVisible(Modifier.focusRequester(audioTrackFocus), label = "Audio"),
                    )
                    if (sources.size > 1) {
                        TextButton(onClick = {
                            sourceMenuOpen = !sourceMenuOpen
                            audioTrackMenuOpen = false
                            settingsMenuOpen = false
                            qualityMenuOpen = false
                            subtitleMenuOpen = false
                            episodeMenuOpen = false
                        }, modifier = keepControlsVisible(Modifier.focusRequester(sourceFocus), label = "Sources")) {
                            Icon(painterResource(R.drawable.ic_sources), contentDescription = "Sources", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                    }
                    if (episodeList.isNotEmpty()) {
                        TextButton(onClick = {
                            episodeMenuOpen = !episodeMenuOpen
                            audioTrackMenuOpen = false
                            settingsMenuOpen = false
                            qualityMenuOpen = false
                            subtitleMenuOpen = false
                            sourceMenuOpen = false
                        }, modifier = keepControlsVisible(Modifier.focusRequester(episodesButtonFocus), label = "Episodes")) {
                            Icon(painterResource(R.drawable.ic_episodes), contentDescription = "Episodes", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                    }
                    TvButton(
                        onClick = {
                            qualityMenuOpen = !qualityMenuOpen
                            audioTrackMenuOpen = false
                            subtitleMenuOpen = false
                            sourceMenuOpen = false
                            episodeMenuOpen = false
                            settingsMenuOpen = false
                        },
                        modifier = keepControlsVisible(Modifier.focusRequester(qualityFocus), label = "Video quality"),
                    ) { IconText(R.drawable.ic_tune, selectedQualityLabel, color = TextPrimary, fontSize = Fs.Body) }
                    TvButton(
                        onClick = {
                            settingsMenuOpen = !settingsMenuOpen
                            audioTrackMenuOpen = false
                            qualityMenuOpen = false
                            subtitleMenuOpen = false
                            sourceMenuOpen = false
                            episodeMenuOpen = false
                        },
                        modifier = keepControlsVisible(Modifier.focusRequester(settingsFocus), label = "Player settings"),
                    ) {
                        Icon(painterResource(R.drawable.ic_settings), contentDescription = "Player settings", tint = TextPrimary, modifier = Modifier.size(20.dp))
                    }
                }
            }
            if (qualityMenuOpen) {
                Surface(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(end = 28.dp, bottom = 92.dp).widthIn(min = 180.dp),
                    color = Panel.copy(alpha = 0.98f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BorderIdle),
                ) {
                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("Video quality", color = Muted, fontSize = Fs.Caption, fontWeight = FontWeight.Bold)
                        TvButton(
                            onClick = { applyQuality(null) },
                            selected = selectedQualityLabel == "Auto",
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(qualityOptionFocus)
                                .focusProperties { up = qualityFocus },
                        ) {
                            Text("Auto", color = TextPrimary, fontSize = Fs.Body)
                        }
                        if (availableQualities.isEmpty()) {
                            Text("Loading quality options…", color = Muted, fontSize = Fs.Caption)
                        } else {
                            availableQualities.forEachIndexed { index, quality ->
                                TvButton(
                                    onClick = { applyQuality(quality) },
                                    selected = quality.label == selectedQualityLabel,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .focusProperties { if (index == availableQualities.lastIndex) down = qualityFocus },
                                ) {
                                    Text(quality.label, color = TextPrimary, fontSize = Fs.Body)
                                }
                            }
                        }
                    }
                }
            }
            if (settingsMenuOpen) {
                Surface(Modifier.align(Alignment.BottomEnd).padding(end = 28.dp, bottom = 92.dp).widthIn(min = 240.dp), color = Panel.copy(alpha = 0.98f), shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, BorderIdle)) {
                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("Player settings", color = Muted, fontSize = Fs.Caption, fontWeight = FontWeight.Bold)
                        TvButton(onClick = { autoNextEnabled = !autoNextEnabled }, selected = autoNextEnabled, modifier = Modifier.fillMaxWidth().focusRequester(settingsOptionFocus)) {
                            Text("Auto-play next episode: ${if (autoNextEnabled) "On" else "Off"}", color = TextPrimary, fontSize = Fs.Body)
                        }
                    }
                }
            }
            if (audioTrackMenuOpen) {
                AudioTrackSelectionMenu(
                    options = audioTracks.map { AudioTrackMenuOption(it.key, it.label) },
                    selectedKey = selectedAudioTrackKey,
                    autoLabel = "Auto · ${languageDisplayName(normalizedLanguage(preferredAudioLanguage) ?: "en")} preferred",
                    tracksDiscovered = audioTracksDiscovered,
                    onSelect = { key -> applyAudioTrack(key?.let { selected -> audioTracks.firstOrNull { it.key == selected } }) },
                    buttonFocusRequester = audioTrackFocus,
                    optionFocusRequester = audioTrackOptionFocus,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(end = 28.dp, bottom = 92.dp),
                )
            }
            if (subtitleMenuOpen) {
                Surface(Modifier.align(Alignment.BottomEnd).padding(end = 28.dp, bottom = 92.dp).widthIn(min = 230.dp), color = Panel.copy(alpha = 0.98f), shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, BorderIdle)) {
                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("Subtitles", color = Muted, fontSize = Fs.Caption, fontWeight = FontWeight.Bold)
                        TvButton(onClick = { applySubtitle(null) }, selected = selectedSubtitle == null, modifier = Modifier.fillMaxWidth().then(if (selectedSubtitle == null) Modifier.focusRequester(subtitleOptionFocus) else Modifier)) { Text("Off", color = TextPrimary, fontSize = Fs.Body) }
                        subtitles.forEach { track ->
                            TvButton(onClick = { applySubtitle(track.language) }, selected = selectedSubtitle == track.language, modifier = Modifier.fillMaxWidth().then(if (selectedSubtitle == track.language) Modifier.focusRequester(subtitleOptionFocus) else Modifier)) { Text(track.label, color = TextPrimary, fontSize = Fs.Body) }
                        }
                    }
                }
            }
            if (sourceMenuOpen) {
                Surface(Modifier.align(Alignment.BottomEnd).padding(end = 28.dp, bottom = 92.dp).widthIn(min = 280.dp), color = Panel.copy(alpha = 0.98f), shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, BorderIdle)) {
                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("Sources", color = Muted, fontSize = Fs.Caption, fontWeight = FontWeight.Bold)
                        sources.forEachIndexed { index, sourceItem ->
                            TvButton(onClick = { onSelectSource(sourceItem, player.currentPosition); sourceMenuOpen = false }, selected = sourceItem.url == source, modifier = Modifier.fillMaxWidth().then(if (sourceItem.url == source || (sources.none { it.url == source } && index == 0)) Modifier.focusRequester(sourceOptionFocus) else Modifier)) {
                                Text("${sourceItem.quality.ifBlank { "Source ${index + 1}" }} · ${sourceItem.name}", color = TextPrimary, fontSize = Fs.Body, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
            if (episodeMenuOpen) {
                Surface(Modifier.align(Alignment.BottomEnd).padding(end = 28.dp, bottom = 92.dp).widthIn(min = 330.dp), color = Panel.copy(alpha = 0.98f), shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, BorderIdle)) {
                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("Episodes", color = Muted, fontSize = Fs.Caption, fontWeight = FontWeight.Bold)
                        val currentIndex = episodeList.indexOfFirst { it.number == episode }.coerceAtLeast(0)
                        val episodeListState = androidx.compose.foundation.lazy.rememberLazyListState(initialFirstVisibleItemIndex = currentIndex)
                        LazyColumn(Modifier.heightIn(max = 360.dp), state = episodeListState) {
                            itemsIndexed(episodeList) { index, item ->
                                TvButton(
                                    onClick = { onSelectEpisode(item); episodeMenuOpen = false },
                                    selected = item.number == episode,
                                    modifier = keepControlsVisible(Modifier.then(if (index == currentIndex) Modifier.focusRequester(episodeFocus) else Modifier)).fillMaxWidth(),
                                ) {
                                    Text(
                                        "${item.number}. ${item.name}${item.airDate?.let { " · ${formatReleaseDate(it) ?: it}" } ?: ""}${if (item.watched) " · WATCHED" else if (item.progress > 0) " · ${(item.progress * 100).toInt()}%" else ""}",
                                        color = TextPrimary,
                                        fontSize = Fs.Body,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (nextPromptVisible && nextEpisode != null && !nextPromptDismissed) {
            Surface(
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 34.dp, bottom = 42.dp).widthIn(max = 360.dp),
                color = Color(0xF21A1425),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderIdle),
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("UP NEXT", color = Purple, fontSize = Fs.Caption, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Text("${nextEpisode.season}x${nextEpisode.episode}  ${nextEpisode.title}", color = Color.White, fontSize = Fs.Subtitle, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (nextEpisodeError != null) {
                        // Once the resolve has failed the countdown is meaningless,
                        // so the reason replaces it and Play next becomes the retry.
                        Text(nextEpisodeError, color = ErrorText, fontSize = Fs.Body, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    } else {
                        Text("Playing next in ${countdownSeconds.coerceAtLeast(0)}…", color = Muted, fontSize = Fs.Body)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TvButton(
                            onClick = { requestNextEpisode() },
                            primary = true,
                            modifier = Modifier
                                .focusRequester(nextFocus)
                                .focusProperties { right = nextCloseFocus },
                            onFocusGained = { nextActionFocused = "play" },
                        ) {
                            IconText(R.drawable.ic_play, "Play next", fontSize = Fs.Body)
                        }
                        TvButton(
                            onClick = {
                                nextPromptDismissed = true
                                nextPromptVisible = false
                            },
                            modifier = Modifier
                                .focusRequester(nextCloseFocus)
                                .focusProperties { left = nextFocus },
                            onFocusGained = { nextActionFocused = "close" },
                        ) {
                            Text("Close", color = TextPrimary, fontSize = Fs.Body)
                        }
                    }
                }
            }
        }
        if (skipPromptTarget != null) {
            SkipSegmentPrompt(
                target = skipPromptTarget,
                focusRequester = skipActionFocus,
                onSkip = { skipActiveSegment(skipPromptTarget) },
                onFocusGained = { skipButtonFocused = true },
                modifier = Modifier.align(Alignment.BottomEnd)
                    .padding(end = 34.dp, bottom = 42.dp)
                    .widthIn(max = 360.dp),
            )
        }
        playerError?.let { ErrorBanner(it, Modifier.align(Alignment.BottomCenter)) }
        stillWatchingFor?.let { next ->
            StillWatchingDialog(
                next,
                onContinue = {
                    stillWatchingFor = null
                    onUnattendedEpisodes(0)
                    handOffToNext(next)
                },
                onStop = onBack,
            )
        }
    }
}

/**
 * The looping "Preparing your stream" clip shown while Ownstream fetches a title that
 * is not cached yet. People who turned animations off get the same words as text.
 */
@Composable
internal fun PreparingStreamOverlay(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val reduceMotion = remember {
        android.provider.Settings.Global.getFloat(
            context.contentResolver,
            android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }
    Box(modifier.background(Color.Black).testTag("preparing-stream"), contentAlignment = Alignment.Center) {
        if (reduceMotion) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Preparing your stream", color = TextPrimary, fontSize = Fs.Title, fontWeight = FontWeight.SemiBold)
                Text("The first play of a new title can take up to a minute.", color = Muted, fontSize = Fs.Body)
            }
        } else {
            HeroTrailer("android.resource://${context.packageName}/${R.raw.preparing_stream}", Modifier.fillMaxSize())
        }
    }
}

/** Jumps straight to the next episode without waiting for the end of this one. */
@Composable
internal fun NextEpisodeButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(onClick = onClick, modifier = modifier) {
        Icon(painterResource(R.drawable.ic_skip_next), contentDescription = "Next episode", tint = Color.White, modifier = Modifier.size(32.dp))
    }
}

@Composable
internal fun AudioTrackSelectorButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextButton(onClick = onClick, modifier = modifier) {
        Icon(painterResource(R.drawable.ic_audio), contentDescription = "Audio tracks", tint = Color.White, modifier = Modifier.size(28.dp))
    }
}

@Composable
internal fun AudioTrackSelectionMenu(
    options: List<AudioTrackMenuOption>,
    selectedKey: String?,
    tracksDiscovered: Boolean = true,
    onSelect: (String?) -> Unit,
    buttonFocusRequester: FocusRequester,
    optionFocusRequester: FocusRequester,
    modifier: Modifier = Modifier,
    autoLabel: String = "Auto · English preferred",
) {
    Surface(
        modifier = modifier.widthIn(min = 260.dp, max = 420.dp),
        color = Panel.copy(alpha = 0.98f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, BorderIdle),
    ) {
        Column(
            Modifier.padding(10.dp).heightIn(max = 360.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text("Audio tracks", color = Muted, fontSize = Fs.Caption, fontWeight = FontWeight.Bold)
            TvButton(
                onClick = { onSelect(null) },
                selected = selectedKey == null,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(optionFocusRequester)
                    .focusProperties { up = buttonFocusRequester },
            ) {
                Text(autoLabel, color = TextPrimary, fontSize = Fs.Body)
            }
            if (!tracksDiscovered) {
                Text("Detecting available audio tracks…", color = Muted, fontSize = Fs.Caption)
            } else if (options.size <= 1) {
                Text("No alternate audio tracks detected for this stream.", color = Muted, fontSize = Fs.Caption)
            }
            options.forEachIndexed { index, option ->
                TvButton(
                    onClick = { onSelect(option.key) },
                    selected = option.key == selectedKey,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusProperties { if (index == options.lastIndex) down = buttonFocusRequester },
                ) {
                    Text(option.label, color = TextPrimary, fontSize = Fs.Body, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
internal fun SkipSegmentPrompt(
    target: SkipTarget,
    focusRequester: FocusRequester,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
    onFocusGained: (() -> Unit)? = null,
) {
    Surface(
        modifier = modifier,
        color = Color(0xF21A1425),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderIdle),
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TvButton(
                onClick = onSkip,
                primary = true,
                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                onFocusGained = onFocusGained,
            ) {
                Text(target.label, fontSize = Fs.Body)
            }
        }
    }
}

internal fun listOfNotNull(vararg values: Any?): List<String> = values.filterNotNull().map { it.toString() }

// ── Upcoming ────────────────────────────────────────────────────────────────

@Composable
internal fun UpcomingScreen(data: CalendarData?, error: String?, onEntry: (CalendarEntry) -> Unit) {
    val sections = remember(data) { upcomingSections(data) }
    val firstEntry = remember { FocusRequester() }
    LaunchedEffect(sections.size) {
        if (sections.isNotEmpty()) runCatching { firstEntry.requestFocus() }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Gutter),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Upcoming", color = TextPrimary, fontSize = Fs.Display, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(18.dp))
            Text(calendarTotalLabel(data?.counts?.upcoming ?: 0), color = Muted, fontSize = Fs.BodyLarge)
        }
        Spacer(Modifier.height(6.dp))
        data?.let {
            Text(
                "${it.followed} shows you follow",
                color = Muted,
                fontSize = Fs.Body,
            )
        }
        if (error != null) {
            Spacer(Modifier.height(10.dp))
            Text(error, color = ErrorText, fontSize = Fs.Body)
        }
        Spacer(Modifier.height(18.dp))

        if (sections.isEmpty()) {
            Text(
                upcomingEmptyMessage(data?.followed ?: 0),
                color = Muted,
                fontSize = Fs.BodyLarge,
                modifier = Modifier.padding(vertical = 40.dp).testTag("upcoming-empty"),
            )
            return@Column
        }

        var first = true
        sections.forEach { section ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(section.title, color = TextPrimary, fontSize = Fs.Title, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(10.dp))
                Text(calendarTotalLabel(section.count), color = Muted, fontSize = Fs.Body)
            }
            Spacer(Modifier.height(8.dp))
            section.entries.forEach { entry ->
                UpcomingEntryCard(entry, section.aired, if (first) firstEntry else null, onEntry)
                first = false
                Spacer(Modifier.height(10.dp))
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun UpcomingEntryCard(
    entry: CalendarEntry,
    aired: Boolean,
    focusRequester: FocusRequester?,
    onEntry: (CalendarEntry) -> Unit,
) {
    var modifier = Modifier.fillMaxWidth().testTag("upcoming-entry-${entry.tmdbId}")
    if (focusRequester != null) modifier = modifier.focusRequester(focusRequester)
    TvCard(
        onClick = { onEntry(entry) },
        modifier = modifier,
        contentPadding = PaddingValues(10.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                entry.poster, entry.title,
                Modifier
                    .width(52.dp)
                    .height(74.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Panel),
                contentScale = ContentScale.Crop,
            )
            Column(Modifier.padding(start = 14.dp).weight(1f)) {
                Text(
                    entry.title,
                    color = TextPrimary,
                    fontSize = Fs.BodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val code = episodeCode(entry.episode)
                val episodeName = entry.episode?.name.orEmpty()
                val line = listOf(code, episodeName).filter { it.isNotBlank() }.joinToString(" · ")
                if (line.isNotBlank()) {
                    Text(line, color = TextPrimary, fontSize = Fs.Body, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(
                    "${calendarDayLabel(entry.episode?.airDate, entry.episode?.dayIndex ?: 0)} · ${entry.episode?.airDate.orEmpty()}",
                    color = if (aired) Muted else Purple,
                    fontSize = Fs.Caption,
                )
            }
        }
    }
}

// ── Person ──────────────────────────────────────────────────────────────────

@Composable
internal fun PersonScreen(
    person: PersonDetail,
    error: String?,
    onBack: () -> Unit,
    onCard: (MediaCard) -> Unit,
) {
    var expanded by remember(person.personId) { mutableStateOf(false) }
    BackHandler(onBack = onBack)

    Column(Modifier.fillMaxSize().padding(horizontal = Gutter)) {
        TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
            IconText(R.drawable.ic_arrow_back, "Back", color = Muted, fontSize = Fs.Body)
        }
        LazyColumn(Modifier.testTag("person-content")) {
            item {
                Row {
                    AsyncImage(
                        person.photo, person.name,
                        Modifier
                            .size(150.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Panel),
                        contentScale = ContentScale.Crop,
                    )
                    Column(Modifier.padding(start = 22.dp)) {
                        Text(person.name, color = TextPrimary, fontSize = Fs.Display, fontWeight = FontWeight.Bold)
                        val facts = personFacts(person)
                        if (facts.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(facts, color = Muted, fontSize = Fs.Body)
                        }
                        if (person.biography.isNotBlank()) {
                                        Spacer(Modifier.height(10.dp))
                                        Text(
                                            clampBiography(person.biography, expanded),
                                            color = TextPrimary,
                                            fontSize = Fs.Body,
                                            maxLines = if (expanded) Int.MAX_VALUE else 6,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (person.biography.length > BiographyClamp) {
                                            Spacer(Modifier.height(6.dp))
                                            TvButton(onClick = { expanded = !expanded }) {
                                                Text(if (expanded) "Show less" else "Read more", fontSize = Fs.Caption)
                                            }
                                        }
                                    }
                    }
                }
            }
            if (error != null) {
                item { Text(error, color = ErrorText, fontSize = Fs.Body) }
            }
            if (person.movies.isNotEmpty()) {
                item {
                    Column {
                        Spacer(Modifier.height(20.dp))
                        Text("Movies (${person.movies.size})", color = TextPrimary, fontSize = Fs.Title, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        PersonCreditGrid(person.movies, onCard)
                    }
                }
            }
            if (person.shows.isNotEmpty()) {
                item {
                    Column {
                        Spacer(Modifier.height(20.dp))
                        Text("TV Shows (${person.shows.size})", color = TextPrimary, fontSize = Fs.Title, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        PersonCreditGrid(person.shows, onCard)
                    }
                }
            }
            item { Spacer(Modifier.height(30.dp)) }
        }
    }
}

@Composable
private fun PersonCreditGrid(cards: List<MediaCard>, onCard: (MediaCard) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        cards.chunked(5).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                row.forEach { card ->
                    MediaCardView(
                        card = card,
                        onClick = onCard,
                        modifier = Modifier.testTag("person-card-${card.tmdbId}"),
                    )
                }
            }
        }
    }
}

// ── Franchise row on the movie detail screen ────────────────────────────────

@Composable
private fun CollectionRow(
    title: String,
    parts: List<MediaCard>,
    currentId: Int,
    onPart: (MediaCard) -> Unit,
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                title.ifBlank { "Collection" },
                color = TextPrimary,
                fontSize = Fs.Title,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.width(12.dp))
            Text("${parts.size} films", color = Muted, fontSize = Fs.Body)
        }
        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            items(parts) { part ->
                Column {
                    MediaCardView(
                        card = part,
                        onClick = onPart,
                        modifier = Modifier.testTag("collection-part-${part.tmdbId}"),
                    )
                    val current = part.tmdbId == currentId
                    Text(
                        if (current) "You are here" else collectionMeta(part),
                        color = if (current) Purple else Muted,
                        fontSize = Fs.Caption,
                        fontWeight = if (current) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }
    }
}
