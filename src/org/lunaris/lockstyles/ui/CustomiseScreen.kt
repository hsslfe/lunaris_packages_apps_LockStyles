package org.lunaris.lockstyles.ui

import android.os.SystemClock
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.material.icons.rounded.Block
import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.lunaris.clockmaker.ClockDesign
import org.lunaris.clockmaker.ClockDigitAlignment
import org.lunaris.clockmaker.ClockViewTransform
import org.lunaris.clockmaker.DynamicClockSettings
import org.lunaris.lockstyles.ClockMakerStore
import org.lunaris.lockstyles.LockscreenApps
import org.lunaris.lockstyles.ClockStyle
import org.lunaris.lockstyles.CustomClocks
import org.lunaris.lockstyles.DepthSubject
import org.lunaris.lockstyles.DynamicClockConfiguration
import org.lunaris.lockstyles.DynamicClocks
import org.lunaris.lockstyles.GalleryRenderer
import org.lunaris.lockstyles.GalleryStore
import org.lunaris.lockstyles.GalleryWallpaper
import org.lunaris.lockstyles.GalleryWallpaper.Kind
import org.lunaris.lockstyles.GalleryWallpaper.Shuffle
import org.lunaris.lockstyles.HomeStyle
import org.lunaris.lockstyles.HomeClockLayout
import org.lunaris.lockstyles.LockScreen
import org.lunaris.lockstyles.R
import org.lunaris.lockstyles.Shortcuts
import org.lunaris.lockstyles.supportsDepth
import org.lunaris.lockstyles.settings.DepthWallpaper
import org.lunaris.lockstyles.settings.ExtraInfoSettingsProvider
import org.lunaris.lockstyles.settings.Keys
import org.lunaris.lockstyles.settings.LunarisImages
import org.lunaris.lockstyles.settings.PresetSettings
import org.lunaris.lockstyles.settings.state
import org.lunaris.lockstyles.settings.ui.AodAvatarSettings
import org.lunaris.lockstyles.settings.ui.AppWidgetsBottomSheet
import org.lunaris.lockstyles.settings.ui.ClockFontPicker
import org.lunaris.lockstyles.settings.ui.DepthDraft
import org.lunaris.lockstyles.settings.ui.DepthPage
import org.lunaris.lockstyles.settings.ui.SettingsPage
import org.lunaris.lockstyles.settings.ui.WidgetsPage
import org.lunaris.lockstyles.settings.ui.components.squishable
import org.lunaris.lockstyles.settings.ui.pickTile

private val CLOCK_COLOURS = listOf(null, 0xFFFFFFFF.toInt(), 0xFFFFD60A.toInt(),
    0xFFFF9F0A.toInt(), 0xFFFF6482.toInt(), 0xFFBF5AF2.toInt(), 0xFF64D2FF.toInt(),
    0xFF30D158.toInt(), 0xFF8E8E93.toInt(), 0xFF1C1C1E.toInt())
private val ACCENT: Color
    @Composable get() = MaterialTheme.colorScheme.primary

internal val LocalCardInset = compositionLocalOf { 16.dp }

private val wallpaperSaver = Saver<GalleryWallpaper, String>(
    save = { it.toJson().toString() },
    restore = { runCatching { GalleryWallpaper.fromJson(JSONObject(it)) }.getOrNull() },
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CustomiseScreen(
    initial: LockScreen,
    isNew: Boolean,
    isCurrent: Boolean = false,
    openClock: Boolean = false,
    allowPhotoPicking: Boolean = true,
    shortcuts: Shortcuts,
    onCancel: () -> Unit,
    onChangeWallpaper: ((GalleryWallpaper) -> Unit) -> Unit,
    onDone: (LockScreen, CustomClocks.Tuning, Boolean) -> Unit,
) {
    var extraInfo by remember(initial.id) { mutableStateOf(initial.extraInfo) }
    val context = LocalContext.current
    val settingsBefore = rememberSaveable(initial.id) { PresetSettings.load(context).toJson().toString() }
    ExtraInfoSettingsProvider(extraInfo, onChange = { extraInfo = it }) {
        CustomiseContent(initial, isNew, isCurrent, openClock, allowPhotoPicking, shortcuts,
            onCancel, onChangeWallpaper, onDone = { screen, tuning, depthSubjectCleared ->
                val changed = PresetSettings.changes(PresetSettings.fromJson(JSONObject(settingsBefore)),
                    PresetSettings.load(context))
                val settings = if (changed.isEmpty) screen.settings
                    else (screen.settings ?: PresetSettings()).mergedWith(changed)
                onDone(screen.copy(extraInfo = extraInfo, settings = settings), tuning, depthSubjectCleared)
            })
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CustomiseContent(
    initial: LockScreen,
    isNew: Boolean,
    isCurrent: Boolean,
    openClock: Boolean,
    allowPhotoPicking: Boolean,
    shortcuts: Shortcuts,
    onCancel: () -> Unit,
    onChangeWallpaper: ((GalleryWallpaper) -> Unit) -> Unit,
    onDone: (LockScreen, CustomClocks.Tuning, Boolean) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val editClockLabel = stringResource(R.string.gallery_clock)
    var wallpaper by rememberSaveable(initial.id, stateSaver = wallpaperSaver) {
        val liveDepth = isCurrent && initial.wallpaper.supportsDepth && Keys.DEPTH.read(context)
        mutableStateOf(initial.wallpaper.copy(depth = initial.wallpaper.depth || liveDepth))
    }
    var draftSubjectJson by rememberSaveable(initial.id) {
        mutableStateOf(initial.depthSubject?.toJson()?.toString())
    }
    val draftSubject = remember(draftSubjectJson) {
        draftSubjectJson?.let { runCatching { DepthSubject.fromJson(JSONObject(it)) }.getOrNull() }
    }
    var depthSubjectCleared by rememberSaveable(initial.id) { mutableStateOf(false) }
    val importedDraftSubjects = remember(initial.id) { mutableSetOf<String>() }
    DisposableEffect(initial.id) {
        onDispose {
            val paths = importedDraftSubjects.toList()
            if (paths.isNotEmpty()) {
                val app = context.applicationContext
                kotlinx.coroutines.CoroutineScope(NonCancellable + Dispatchers.IO).launch {
                    GalleryStore.get(app).discardImportedPhotos(paths)
                }
            }
        }
    }
    val liveSubject by Keys.DEPTH_SUBJECT.state()
    val sameWallpaperImage = wallpaper.supportsDepth &&
        DepthSubject.key(wallpaper) == DepthSubject.key(initial.wallpaper)
    val liveDepthCurrent = isCurrent && sameWallpaperImage
    val effectiveDraftSubject = if (depthSubjectCleared) null
        else draftSubject?.takeIf { it.matchesWallpaper(context, wallpaper) }
    val shownSubjectPath = if (depthSubjectCleared) null else when {
        liveDepthCurrent -> liveSubject?.takeIf { it.isNotEmpty() } ?: effectiveDraftSubject?.path
        else -> effectiveDraftSubject?.path
    }
    var clock by rememberSaveable(initial.id, stateSaver = clockLayoutSaver) {
        mutableStateOf(initial.clock.copy(tuning = initial.clock.tuning ?: CustomClocks.Tuning.load(context)))
    }
    val tuning = clock.tuning ?: CustomClocks.Tuning()
    var dynamicClock by rememberSaveable(initial.id, stateSaver = dynamicClockSaver) {
        mutableStateOf(initial.dynamicClock ?: if (isCurrent) DynamicClocks.load(context)
            else DynamicClocks.defaults(initial.clock.copy(tuning = tuning)))
    }
    var showDynamicClock by rememberSaveable(initial.id) { mutableStateOf(false) }
    var showMaker by remember { mutableStateOf(false) }
    var panelOpen by remember { mutableStateOf(openClock) }
    var tab by remember { mutableStateOf(if (openClock) CustomizerTab.CLOCK else CustomizerTab.WALLPAPER) }
    var appWidgets by remember { mutableStateOf(false) }
    var fullScreen by remember { mutableStateOf(false) }
    var previewSmall by rememberSaveable(initial.id) { mutableStateOf(false) }
    var previewAod by rememberSaveable(initial.id) { mutableStateOf(false) }
    var previewNotifications by rememberSaveable(initial.id) { mutableStateOf(false) }
    var autoSmallForNotifications by rememberSaveable(initial.id) { mutableStateOf(false) }
    fun openPanel(target: CustomizerTab) { tab = target; panelOpen = true }
    androidx.activity.compose.BackHandler(enabled = fullScreen) { fullScreen = false }
    androidx.activity.compose.BackHandler(enabled = panelOpen && !fullScreen) { panelOpen = false }
    ImmersiveEffect(fullScreen)
    var askHome by remember { mutableStateOf(false) }
    if (showDynamicClock) {
        DynamicClockScreen(dynamicClock, wallpaper, initial.id, allowPhotoPicking,
            onCancel = { showDynamicClock = false }, onSave = {
                if (it.selectsLargeMakerClock(dynamicClock)) {
                    clock = it.largeAsMainClock(clock)
                    ClockMakerStore(context).clearDraft(initial.id)
                }
                dynamicClock = it
                showDynamicClock = false
                panelOpen = false
            })
        return
    }
    if (showMaker) {
        ClockMakerScreen(clock.copy(face = ClockDesign.STYLE, tuning = tuning), wallpaper,
            initial.id, allowPhotoPicking, onCancel = { showMaker = false }, onSave = {
                clock = it.copy(tuning = it.tuning ?: tuning)
                panelOpen = false
                showMaker = false
            }, dynamicClock = dynamicClock)
        return
    }
    val appear = remember { Animatable(0f) }
    val appearSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    LaunchedEffect(Unit) { appear.animateTo(1f, appearSpec) }

    val showAod = previewAod && !(panelOpen && (tab == CustomizerTab.WALLPAPER || tab == CustomizerTab.DEPTH))
    val showNotifications = previewNotifications &&
        !(panelOpen && (tab == CustomizerTab.WALLPAPER || tab == CustomizerTab.DEPTH))
    val aodProgress by animateFloatAsState(
        targetValue = if (showAod) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (showAod) ClockViewTransform.AOD_ANIM_OUT_MS.toInt()
            else ClockViewTransform.AOD_ANIM_IN_MS.toInt(),
            easing = FastOutSlowInEasing,
        ),
        label = "previewAod",
    )

    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black)) {
        LockScreenPreviewLayout(Modifier.fillMaxSize(), depthWallpaper = wallpaper,
            depthSubject = effectiveDraftSubject, showDepth = true) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                LockScreenWallpaper(
                    wallpaper,
                    Modifier.fillMaxSize().graphicsLayer { alpha = 1f - aodProgress },
                )
                val onLight = rememberTopLight(wallpaper)
                val previewDynamic = dynamicClock.enabled && !(panelOpen && tab == CustomizerTab.CLOCK)
                val showSmall = previewSmall && !showAod && canPreviewSmall(dynamicClock, clock) &&
                    !(panelOpen && tab == CustomizerTab.CLOCK)
                fun previewClockFor(small: Boolean) = when {
                    previewDynamic -> if (small) dynamicClock.small else dynamicClock.large
                    small -> clock.copy(small = true)
                    else -> clock
                }
                val previewClock = previewClockFor(showSmall)
                val lockscreenWeather = rememberLockscreenWeather()
                val fallbackWeather by Keys.CUSTOM_CLOCK_WEATHER.state()
                val selectedTuning = if (previewDynamic) previewClock.tuning ?: tuning else tuning
                val embeddedWeather = if (previewClock.face == 0) fallbackWeather
                    else selectedTuning.weather
                val (clockBottom, onClockBottomChanged) = rememberClockPreviewBounds(
                    previewClock, selectedTuning, previewDynamic, embeddedWeather && !showAod)
                Crossfade(
                    targetState = showSmall,
                    modifier = Modifier.fillMaxSize(),
                    animationSpec = tween(DynamicClockSettings.TRANSITION_DURATION.toInt(),
                        easing = FastOutSlowInEasing),
                    label = "previewClockSize",
                ) { small ->
                    val stateClock = previewClockFor(small)
                    val previewTuning = if (previewDynamic) stateClock.tuning ?: tuning else tuning
                    val reportBottom: (ClockPreviewBounds) -> Unit = { if (small == showSmall) onClockBottomChanged(it) }
                    Box(Modifier.fillMaxSize()) {
                        if (stateClock.face > 0 || previewDynamic) {
                            CustomClockLayer(stateClock, tuning = previewTuning, wallpaper = wallpaper,
                                onBottomChanged = reportBottom, dozing = showAod, immediatePreview = true,
                                lockscreenWeather = lockscreenWeather.takeIf {
                                    !showAod && (if (stateClock.face == 0) fallbackWeather else previewTuning.weather)
                                })
                            Box(Modifier.fillMaxWidth().fillMaxHeight(0.3f)
                                .semantics { contentDescription = editClockLabel }
                                .clickable(onClickLabel = editClockLabel) { openPanel(CustomizerTab.CLOCK) })
                        } else BoxWithConstraints(Modifier.fillMaxSize()) {
                            val screenHeight = maxHeight
                            val dateSize = (maxWidth.value * 0.055f).sp
                            val lockChrome = 1f - aodProgress
                            val dateColor = lerp(if (onLight) Color(0xFF1C1C1E) else Color.White,
                                Color.White, aodProgress)
                            Column(
                                Modifier.fillMaxWidth().onSizeChanged {
                                    reportBottom(ClockPreviewBounds(it.height.toFloat(), it.height.toFloat()))
                                }
                                    .padding(top = maxHeight * 0.1f)
                                    .graphicsLayer { alpha = ClockViewTransform.alpha(100, aodProgress) },
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(dateString(), color = dateColor,
                                    fontSize = dateSize, fontWeight = FontWeight.Medium)
                                Box(
                                    Modifier.clip(RoundedCornerShape(16.dp))
                                        .border(1.dp, Color(0x66FFFFFF).copy(alpha = 0.4f * appear.value * lockChrome),
                                            RoundedCornerShape(16.dp))
                                        .background(Color(0x14FFFFFF).copy(alpha = 0.08f * appear.value * lockChrome))
                                        .clickable(onClickLabel = editClockLabel) { openPanel(CustomizerTab.CLOCK) }
                                        .padding(horizontal = 16.dp),
                                ) {
                                    ClockText(stateClock, screenHeight * if (stateClock.small) 0.06f else 0.24f,
                                        fixedTime = false, onLight = onLight && !showAod)
                                }
                            }
                        }
                    }
                }

                val shownBottom = animatedClockBounds(clockBottom, showSmall)
                var legacyBottom = shownBottom?.layoutBottom
                Box(Modifier.fillMaxSize().graphicsLayer { alpha = 1f - aodProgress }) {
                    val weatherBottom = WeatherWallpaperLayer(shownBottom?.layoutBottom,
                        lockscreenWeather, embeddedWeather)
                    legacyBottom = DeviceInfoWallpaperLayer(weatherBottom)
                }
                var extraInfoBottom: Float? = null
                Box(Modifier.fillMaxSize().graphicsLayer { alpha = 1f - aodProgress }) {
                    val computedBottom = ExtraInfoWallpaperLayer(legacyBottom, wallpaper)
                    extraInfoBottom = computedBottom
                    AppWidgetWallpaperLayer(wallpaper, computedBottom, shownBottom)
                    IndependentInfoWallpaperLayer(wallpaper, fullScreen && !showAod,
                        small = previewClock.small && (previewDynamic || previewClock.face == 0))
                    DepthWallpaperLayer(wallpaper, initial.settings)
                }
                val aodClockBottom = shownBottom?.visualBottom ?: shownBottom?.layoutBottom
                AodAvatarPreviewLayer(
                    active = showAod,
                    aodProgress = { aodProgress },
                    clockBottom = aodClockBottom,
                )
                SampleNotificationsLayer(
                    visible = showNotifications,
                    aodProgress = { aodProgress },
                    clockBottom = aodClockBottom,
                    contentBottom = extraInfoBottom ?: aodClockBottom,
                    hasCustomOrDynamicClock = previewClock.face > 0 || previewDynamic,
                )
            }
        }

        if (!fullScreen) Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp,
                vertical = 12.dp).alpha(appear.value),
        ) {
            Pill(stringResource(android.R.string.cancel), primary = false, onCancel)
            Spacer(Modifier.weight(1f))
            ExpressiveIconButton(Icons.Rounded.Fullscreen,
                stringResource(R.string.clock_maker_editor_fullscreen),
                onClick = { panelOpen = false; fullScreen = true })
            Pill(stringResource(if (isNew) R.string.gallery_add else R.string.gallery_done),
                primary = true) {
                val sameWallpaper = wallpaper.copy(depth = initial.wallpaper.depth) == initial.wallpaper
                if (isCurrent && sameWallpaper) {
                    onDone(initial.copy(wallpaper = wallpaper, clock = clock.copy(tuning = tuning),
                        dynamicClock = dynamicClock, depthSubject = effectiveDraftSubject),
                        tuning, depthSubjectCleared)
                } else {
                    askHome = true
                }
            }
        }

        val fabSpatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
        val fabEffects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
        AnimatedVisibility(
            visible = !panelOpen && !fullScreen,
            modifier = Modifier.align(Alignment.BottomStart).navigationBarsPadding()
                .padding(start = 16.dp, end = 88.dp, bottom = 16.dp).alpha(appear.value),
            enter = scaleIn(fabSpatial, initialScale = 0.7f) + fadeIn(fabEffects),
            exit = scaleOut(fabSpatial, targetScale = 0.7f) + fadeOut(fabEffects),
        ) {
            PreviewModeToolbar(
                aod = previewAod,
                onToggleAod = { previewAod = !previewAod },
                notifications = previewNotifications,
                onToggleNotifications = {
                    val next = !previewNotifications
                    previewNotifications = next
                    if (next) {
                        if (!previewSmall && canPreviewSmall(dynamicClock, clock)) {
                            previewSmall = true
                            autoSmallForNotifications = true
                        }
                    } else if (autoSmallForNotifications) {
                        previewSmall = false
                        autoSmallForNotifications = false
                    }
                },
                showClockSize = !previewAod && canPreviewSmall(dynamicClock, clock),
                smallClock = previewSmall,
                onSelectSmallClock = {
                    previewSmall = it
                    autoSmallForNotifications = false
                },
            )
        }
        AnimatedVisibility(
            visible = fullScreen,
            modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(16.dp),
            enter = scaleIn(fabSpatial, initialScale = 0.7f) + fadeIn(fabEffects),
            exit = scaleOut(fabSpatial, targetScale = 0.7f) + fadeOut(fabEffects),
        ) {
            FloatingActionButton(
                onClick = { fullScreen = false },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = MaterialTheme.shapes.large,
            ) { Icon(Icons.Rounded.FullscreenExit, stringResource(R.string.clock_maker_editor_split)) }
        }
        AnimatedVisibility(
            visible = !panelOpen && !fullScreen,
            modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(16.dp)
                .alpha(appear.value),
            enter = scaleIn(fabSpatial, initialScale = 0.7f) + fadeIn(fabEffects),
            exit = scaleOut(fabSpatial, targetScale = 0.7f) + fadeOut(fabEffects),
        ) {
            FloatingActionButton(
                onClick = { panelOpen = true },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = MaterialTheme.shapes.large,
            ) { Icon(Icons.Rounded.Settings, stringResource(R.string.lock_settings)) }
        }

        val tabs = listOf(
            CustomizerTabSpec(CustomizerTab.WALLPAPER, Icons.Rounded.Wallpaper, stringResource(wallpaperLabel(wallpaper))),
            CustomizerTabSpec(CustomizerTab.CLOCK, Icons.Rounded.Schedule, stringResource(R.string.gallery_clock)),
            CustomizerTabSpec(CustomizerTab.SHORTCUTS, Icons.Rounded.Bolt, stringResource(R.string.gallery_shortcuts)),
            CustomizerTabSpec(CustomizerTab.DEPTH, Icons.Rounded.Layers, stringResource(R.string.gallery_depth)),
            CustomizerTabSpec(CustomizerTab.WIDGETS, Icons.Rounded.Widgets, stringResource(R.string.gallery_widgets)),
            CustomizerTabSpec(CustomizerTab.AVATAR, Icons.Rounded.AccountCircle, stringResource(R.string.aod_avatar_title)),
        )
        LockscreenConfigPanel(
            visible = panelOpen && !fullScreen,
            tabs = tabs,
            selectedTab = tab,
            onTabChange = { tab = it },
            onDismiss = { panelOpen = false },
            selfScrolling = { it == CustomizerTab.SHORTCUTS || it == CustomizerTab.DEPTH ||
                it == CustomizerTab.WIDGETS || it == CustomizerTab.AVATAR },
        ) { current ->
            CompositionLocalProvider(LocalCardInset provides 0.dp) {
                when (current) {
                    CustomizerTab.WALLPAPER -> {
                        ExpressiveButton(
                            label = stringResource(R.string.gallery_change_wallpaper),
                            primary = false,
                            icon = Icons.Rounded.Wallpaper,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                onChangeWallpaper { selected ->
                                    val next = if (selected.kind == wallpaper.kind && selected.photos.isNotEmpty()) {
                                        wallpaper.copy(photos = selected.photos)
                                    } else selected
                                    if (DepthSubject.key(next) != DepthSubject.key(wallpaper)) {
                                        depthSubjectCleared = false
                                    }
                                    wallpaper = next
                                }
                            },
                        )
                        KindControls(wallpaper) { wallpaper = it }
                    }
                    CustomizerTab.CLOCK -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ExpressiveButton(stringResource(R.string.dynamic_clock_title),
                            onClick = { showDynamicClock = true }, modifier = Modifier.fillMaxWidth(),
                            icon = Icons.Rounded.Schedule)
                        if (dynamicClock.enabled) Text(stringResource(R.string.dynamic_clock_base_title),
                            style = MaterialTheme.typography.titleMedium)
                        ClockSheet(clock, tuning, wallpaper, allowPhotoPicking,
                            { clock = it.copy(tuning = tuning) }, { clock = clock.copy(tuning = it) }, onMaker = { showMaker = true }, inPanel = true,
                            dynamicClock = dynamicClock)
                    }
                    CustomizerTab.SHORTCUTS -> CompositionLocalProvider(LocalCardInset provides 20.dp) {
                        ShortcutsSheet(shortcuts)
                    }
                    CustomizerTab.DEPTH -> DepthPage(
                        back = { panelOpen = false },
                        inSheet = true,
                        allowPhotoPicking = allowPhotoPicking,
                        draft = DepthDraft(
                            supported = wallpaper.supportsDepth,
                            liveCurrent = liveDepthCurrent,
                            enabled = wallpaper.depth,
                            subjectPath = shownSubjectPath,
                            onToggle = { enabled ->
                                wallpaper = wallpaper.copy(depth = enabled)
                                if (liveDepthCurrent) {
                                    Keys.DEPTH.write(context, enabled)
                                    scope.launch(Dispatchers.IO) {
                                        GalleryStore.get(context).syncCurrentDepth()
                                    }
                                }
                            },
                            onPickSubject = { uri ->
                                if (liveDepthCurrent) {
                                    val saved = LunarisImages.save(context, uri, "depthwallpaper",
                                        "DEPTH_WALLPAPER_SUBJECT") {
                                        Settings.System.putString(context.contentResolver, Keys.DEPTH_SUBJECT.key, it)
                                    }
                                    if (saved) {
                                        Keys.DEPTH.write(context, true)
                                        Keys.DEPTH_AUTO_SUBJECT.write(context, false)
                                        val store = GalleryStore.get(context)
                                        store.syncCurrentDepth()
                                        val synced = store.lockScreens.firstOrNull { it.id == initial.id }?.depthSubject
                                        withContext(Dispatchers.Main) {
                                            wallpaper = wallpaper.copy(depth = true)
                                            draftSubjectJson = synced?.toJson()?.toString()
                                            depthSubjectCleared = false
                                        }
                                    }
                                    saved
                                } else {
                                    val store = GalleryStore.get(context)
                                    val path = store.importSubjectUri(uri)
                                    if (path != null) {
                                        withContext(Dispatchers.Main) {
                                            importedDraftSubjects += path
                                            val nextWallpaper = wallpaper.copy(depth = true)
                                            wallpaper = nextWallpaper
                                            draftSubjectJson = DepthSubject(path, null, DepthSubject.key(nextWallpaper))
                                                .toJson().toString()
                                            depthSubjectCleared = false
                                        }
                                        true
                                    } else false
                                }
                            },
                            onClearSubject = {
                                draftSubjectJson = null
                                depthSubjectCleared = true
                                if (liveDepthCurrent) {
                                    DepthWallpaper.clearSubject(context)
                                    scope.launch(Dispatchers.IO) {
                                        GalleryStore.get(context).syncCurrentDepth()
                                    }
                                }
                            },
                        ),
                    )
                    CustomizerTab.WIDGETS -> WidgetsPage(back = { panelOpen = false }, inSheet = true,
                        preview = initial.copy(wallpaper = wallpaper, clock = clock.copy(tuning = tuning)),
                        onAppWidgets = { appWidgets = true })
                    CustomizerTab.AVATAR -> SettingsPage(stringResource(R.string.aod_avatar_title),
                        { panelOpen = false }, inSheet = true) {
                        item { AodAvatarSettings(allowPhotoPicking = allowPhotoPicking) }
                    }
                }
            }
        }
    }

    if (appWidgets) AppWidgetsBottomSheet(onDismiss = { appWidgets = false })
    if (askHome) {
        HomeDialog(wallpaper, onDismiss = { askHome = false }, onSkip = {
            askHome = false
            onDone(initial.copy(wallpaper = wallpaper, clock = clock.copy(tuning = tuning),
                dynamicClock = dynamicClock, home = HomeStyle.KEEP,
                depthSubject = effectiveDraftSubject), tuning, depthSubjectCleared)
        }) { home ->
            askHome = false
            onDone(initial.copy(wallpaper = wallpaper, clock = clock.copy(tuning = tuning),
                dynamicClock = dynamicClock, home = home,
                depthSubject = effectiveDraftSubject), tuning, depthSubjectCleared)
        }
    }
}

@Composable
private fun Pill(text: String, primary: Boolean, onClick: () -> Unit) {
    ExpressiveButton(text, onClick, primary = primary,
        icon = if (primary) Icons.Rounded.Check else null)
}

@Composable
private fun Chips(labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Box(Modifier.padding(horizontal = LocalCardInset.current)) {
        ChoiceCard(labels, selected, onSelect = onSelect)
    }
}

@Composable
private fun Swatches(colors: List<Int?>, selected: Int?, onSelect: (Int?) -> Unit) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup()
        .padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        colors.forEach { color ->
            ColorSwatch(color, color == selected, onClick = { onSelect(color) })
        }
    }
}

@Composable
private fun WallpaperColourControl(value: Int, onChange: (Int) -> Unit) {
    var showPicker by rememberSaveable { mutableStateOf(false) }
    val presets = GalleryRenderer.COLOURS.toList()
    Swatches(if (value in presets) presets else listOf(value) + presets, value) {
        it?.let(onChange)
    }
    ExpressiveButton(stringResource(R.string.custom_color), primary = false,
        modifier = Modifier.padding(horizontal = LocalCardInset.current),
        onClick = { showPicker = true })
    if (showPicker) {
        ColorPickerDialog(value, onDismiss = { showPicker = false }, allowOpacity = false) {
            onChange(it)
            showPicker = false
        }
    }
}

@Composable
private fun ShuffleControls(wallpaper: GalleryWallpaper, onChange: (GalleryWallpaper) -> Unit) {
    val modes = listOf(Shuffle.ON_TAP, Shuffle.ON_LOCK, Shuffle.TIMER, Shuffle.DAILY)
    Chips(listOf(stringResource(R.string.gallery_shuffle_tap),
        stringResource(R.string.gallery_shuffle_lock),
        stringResource(R.string.gallery_shuffle_timer),
        stringResource(R.string.gallery_shuffle_daily)), modes.indexOf(wallpaper.shuffle)) {
        onChange(wallpaper.copy(shuffle = modes[it]))
    }
    if (wallpaper.shuffle == Shuffle.TIMER) {
        val intervals = GalleryWallpaper.INTERVALS
        SheetLabel(stringResource(R.string.gallery_shuffle_interval))
        Chips(intervals.map { minutes ->
            if (minutes < 60) stringResource(R.string.gallery_shuffle_minutes, minutes)
            else stringResource(R.string.gallery_shuffle_hours, minutes / 60)
        }, intervals.indexOf(wallpaper.interval)) {
            onChange(wallpaper.copy(interval = intervals[it]))
        }
    }
}

@Composable
private fun KindControls(wallpaper: GalleryWallpaper, onChange: (GalleryWallpaper) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        when (wallpaper.kind) {
            Kind.PHOTO -> {
                Chips(listOf(stringResource(R.string.gallery_filter_natural),
                    stringResource(R.string.gallery_filter_mono),
                    stringResource(R.string.gallery_filter_duotone),
                    stringResource(R.string.gallery_filter_wash)), wallpaper.variant) {
                    onChange(wallpaper.copy(variant = it))
                }
                SwitchCard(
                    title = stringResource(R.string.gallery_depth),
                    subtitle = stringResource(R.string.gallery_depth_summary),
                    checked = wallpaper.depth,
                    onChange = { onChange(wallpaper.copy(depth = it)) },
                    icon = Icons.Rounded.Layers,
                )
            }
            Kind.SHUFFLE, Kind.WEB -> ShuffleControls(wallpaper, onChange)
            Kind.COLOUR -> {
                val gradient = wallpaper.variant == GalleryWallpaper.COLOUR_GRADIENT
                Chips(listOf(stringResource(R.string.gallery_colour_vibrant),
                    stringResource(R.string.gallery_colour_tone),
                    stringResource(R.string.gallery_colour_deep),
                    stringResource(R.string.gallery_colour_solid),
                    stringResource(R.string.gallery_home_gradient)), wallpaper.variant) { variant ->
                    val next = wallpaper.copy(variant = variant)
                    onChange(if (variant == GalleryWallpaper.COLOUR_GRADIENT)
                        next.copy(colors = GalleryRenderer.colourStops(next).toList()) else next)
                }
                val base = wallpaper.colors.firstOrNull() ?: GalleryRenderer.COLOURS[0]
                val end = if (gradient) GalleryRenderer.colourStops(wallpaper).last()
                    else wallpaper.colors.getOrNull(1)
                if (gradient) SheetLabel(stringResource(R.string.gallery_clock_gradient_start))
                WallpaperColourControl(base) { color ->
                    onChange(wallpaper.copy(colors = listOfNotNull(color, end)))
                }
                if (gradient && end != null) {
                    SheetLabel(stringResource(R.string.gallery_clock_gradient_end))
                    WallpaperColourControl(end) { color ->
                        onChange(wallpaper.copy(colors = listOf(base, color)))
                    }
                }
            }
            Kind.EMOJI -> {
                Box(
                    Modifier.padding(horizontal = LocalCardInset.current).fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    BasicTextField(
                        value = wallpaper.emojis,
                        onValueChange = { text ->
                            val emojis = GalleryRenderer.splitEmoji(text).take(6)
                            onChange(wallpaper.copy(emojis = emojis.joinToString("")))
                        },
                        textStyle = TextStyle(fontSize = 26.sp, color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Chips(listOf(stringResource(R.string.gallery_emoji_small),
                    stringResource(R.string.gallery_emoji_medium),
                    stringResource(R.string.gallery_emoji_large),
                    stringResource(R.string.gallery_emoji_rings),
                    stringResource(R.string.gallery_emoji_spiral)), wallpaper.variant) {
                    onChange(wallpaper.copy(variant = it))
                }
                Swatches(listOf(0xFFBFE3F2.toInt(), 0xFFF6D7E0.toInt(), 0xFFF3D36B.toInt(),
                    0xFFC8E6C9.toInt(), 0xFFE1D5F5.toInt(), 0xFF1D3B5A.toInt(),
                    0xFF2B2B2B.toInt(), 0xFFFFFFFF.toInt()), wallpaper.colors.firstOrNull()) {
                    onChange(wallpaper.copy(colors = listOfNotNull(it)))
                }
            }
            Kind.KALEIDOSCOPE -> Chips(listOf("6", "8", "12"), wallpaper.variant) {
                onChange(wallpaper.copy(variant = it))
            }
            Kind.PETALS -> VariantStrip(wallpaper, (0 until GalleryRenderer.PETAL_VARIANTS).toList(), onChange)
            Kind.PAPER -> {
                val collection = GalleryRenderer.isCollectionPaper(wallpaper.variant)
                val variants =
                    if (collection) 0 until GalleryRenderer.PAPER_COLLECTIONS
                    else GalleryRenderer.PAPER_COLLECTIONS until GalleryRenderer.PAPERS.size
                VariantStrip(wallpaper, variants.toList(), onChange)
            }
        }
    }
}

/**
 * The wallpaper's variants as a strip that scrolls and snaps to the middle. Like a picker
 * wheel, whichever is in the middle is the chosen one, so the preview follows the scroll;
 * tapping one brings it to the middle. The edges fade to show there's more.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun VariantStrip(
    wallpaper: GalleryWallpaper,
    variants: List<Int>,
    onChange: (GalleryWallpaper) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val state = rememberLazyListState(
        initialFirstVisibleItemIndex = variants.indexOf(wallpaper.variant).coerceAtLeast(0))
    val fling = rememberSnapFlingBehavior(state, SnapPosition.Center)
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val current by rememberUpdatedState(wallpaper)
    val pickedByScroll = remember { booleanArrayOf(false) }
    LaunchedEffect(state, variants) {
        snapshotFlow {
            val info = state.layoutInfo
            val middle = (info.viewportStartOffset + info.viewportEndOffset) / 2
            info.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2 - middle) }?.index
        }.distinctUntilChanged().collect { index ->
            val variant = index?.let(variants::getOrNull) ?: return@collect
            if (state.isScrollInProgress && variant != current.variant) {
                pickedByScroll[0] = true
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onChange(current.copy(variant = variant))
            }
        }
    }
    LaunchedEffect(wallpaper.variant) {
        if (pickedByScroll[0]) {
            pickedByScroll[0] = false
            return@LaunchedEffect
        }
        val index = variants.indexOf(wallpaper.variant)
        if (index < 0) return@LaunchedEffect
        val info = state.layoutInfo
        val item = info.visibleItemsInfo.firstOrNull { it.index == index }
        if (item == null) {
            state.animateScrollToItem(index)
        } else {
            val middle = (info.viewportStartOffset + info.viewportEndOffset) / 2
            state.animateScrollBy((item.offset + item.size / 2 - middle).toFloat(),
                spatial)
        }
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val side = (maxWidth - VARIANT_WIDTH) / 2
        LazyRow(
            state = state,
            flingBehavior = fling,
            contentPadding = PaddingValues(horizontal = side),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth().height(VARIANT_WIDTH * 2 + 16.dp)
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    drawRect(Brush.horizontalGradient(
                        0f to Color.Transparent, 0.12f to Color.Black,
                        0.88f to Color.Black, 1f to Color.Transparent),
                        blendMode = BlendMode.DstIn)
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(variants, key = { it }) { i ->
                val on = i == wallpaper.variant
                val label = stringResource(R.string.gallery_wallpaper_option,
                    stringResource(wallpaperLabel(wallpaper)), i + 1)
                val scale by animateFloatAsState(if (on) 1.12f else 0.94f,
                    spatial, label = "variant")
                Box(
                    Modifier.width(VARIANT_WIDTH).aspectRatio(0.5f)
                        .graphicsLayer { scaleX = scale; scaleY = scale }
                        .clip(RoundedCornerShape(12.dp))
                        .border(if (on) 2.dp else 1.dp,
                            if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                        .alpha(if (on) 1f else 0.75f)
                        .semantics { contentDescription = label }
                        .selectable(on, role = Role.RadioButton, onClick = {
                            if (!on) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onChange(wallpaper.copy(variant = i))
                            }
                        }),
                ) {
                    WallpaperImage(wallpaper.copy(variant = i), Modifier.fillMaxSize())
                    if (on) SelectionBadge(Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp))
                }
            }
        }
    }
}

private val VARIANT_WIDTH = 52.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ClockSheet(
    clock: ClockStyle,
    tuning: CustomClocks.Tuning,
    wallpaper: GalleryWallpaper,
    allowPhotoPicking: Boolean,
    onChange: (ClockStyle) -> Unit,
    onTuning: (CustomClocks.Tuning) -> Unit,
    onMaker: (() -> Unit)? = null,
    showStyles: Boolean = true,
    inPanel: Boolean = false,
    layoutSize: Boolean? = null,
    dynamicClock: DynamicClockConfiguration? = null,
) {
    val context = LocalContext.current
    val onLight = rememberTopLight(wallpaper)
    val styles by produceState(emptyList<String>()) {
        value = withContext(Dispatchers.IO) { CustomClocks.names(context) }
    }
    val maxHeight = (LocalConfiguration.current.screenHeightDp * 0.5f).dp
    val outer = if (inPanel) Modifier.fillMaxWidth() else Modifier.fillMaxWidth().heightIn(max = maxHeight)
        .verticalScroll(rememberScrollState()).navigationBarsPadding().padding(bottom = 24.dp)
    CompositionLocalProvider(LocalCardInset provides (if (inPanel) 0.dp else LocalCardInset.current)) {
    Column(outer, verticalArrangement = Arrangement.spacedBy(if (inPanel) 12.dp else 14.dp)) {
        if ((clock.face > 0 || dynamicClock?.enabled == true) && layoutSize == null) {
            Box(Modifier.padding(horizontal = LocalCardInset.current)) {
                SwitchCard(stringResource(R.string.home_clock_title), clock.showOnHomeScreen,
                    { onChange(clock.copy(showOnHomeScreen = it)) },
                    subtitle = stringResource(R.string.home_clock_summary), icon = Icons.Rounded.Home)
            }
            if (clock.showOnHomeScreen) {
                Box(Modifier.padding(horizontal = LocalCardInset.current)) {
                    SwitchCard(stringResource(R.string.home_clock_main_page_only), clock.homeClockMainPageOnly,
                        { onChange(clock.copy(homeClockMainPageOnly = it)) },
                        subtitle = stringResource(R.string.home_clock_main_page_only_summary),
                        icon = Icons.Rounded.Layers)
                }
                if (dynamicClock?.enabled == true) {
                    Box(Modifier.padding(horizontal = LocalCardInset.current)) {
                        SwitchCard(stringResource(R.string.home_clock_use_small), clock.useSmallHomeClock,
                            { onChange(clock.copy(useSmallHomeClock = it)) },
                            subtitle = stringResource(R.string.home_clock_use_small_summary),
                            icon = Icons.Rounded.Schedule)
                    }
                }
                val homeClock = if (clock.useSmallHomeClock && dynamicClock?.enabled == true)
                    dynamicClock.small else clock
                val homeTuning = if (homeClock === clock) tuning else homeClock.tuning ?: CustomClocks.Tuning()
                val layout = clock.homeLayout ?: HomeClockLayout.fromTuning(homeTuning, homeClock.face)
                val configuration = LocalConfiguration.current
                val height = configuration.screenHeightDp.coerceIn(200, 2000)
                val width = configuration.screenWidthDp.coerceIn(200, 2000)
                Box(Modifier.padding(horizontal = LocalCardInset.current)) {
                    SectionHeader(stringResource(R.string.home_clock_adjust))
                }
                var editing by rememberSaveable { mutableStateOf(false) }
                val editLabel = stringResource(R.string.home_clock_edit_fullscreen)
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.height(240.dp).aspectRatio(CustomClocks.geometry(context, true).aspect)
                        .clip(MaterialTheme.shapes.large)
                        .clickable(onClickLabel = editLabel, role = Role.Button) { editing = true }) {
                        LockScreenPreviewLayout(Modifier.fillMaxSize(), homeScreen = true) {
                            WallpaperImage(wallpaper, Modifier.fillMaxSize())
                            CustomClockLayer(homeClock, tuning = layout.applyTo(homeTuning),
                                wallpaper = wallpaper, homeScreen = true)
                        }
                        Surface(Modifier.align(Alignment.BottomEnd).padding(8.dp), shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.9f)) {
                            Icon(Icons.Rounded.OpenInFull, null, Modifier.padding(6.dp).size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                    Text(editLabel, style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (editing) {
                    HomeClockEditor(homeClock, homeTuning, layout, customised = clock.homeLayout != null,
                        wallpaper = wallpaper,
                        onChange = { onChange(clock.copy(homeLayout = it)) },
                        onDismiss = { editing = false })
                }
                TuningSlider(stringResource(R.string.home_clock_size), layout.scale, 25..150,
                    "%", homeTuning.scale) { onChange(clock.copy(homeLayout = layout.copy(scale = it))) }
                TuningSlider(stringResource(R.string.home_clock_vertical), layout.marginTop,
                    0..height, " dp", homeTuning.marginTop) {
                    onChange(clock.copy(homeLayout = layout.copy(marginTop = it)))
                }
                TuningSlider(stringResource(R.string.home_clock_horizontal), layout.marginStart,
                    -width..width, " dp", 0) {
                    onChange(clock.copy(homeLayout = layout.copy(marginStart = it)))
                }
                TextButton(onClick = { onChange(clock.copy(homeLayout = null)) },
                    enabled = clock.homeLayout != null,
                    modifier = Modifier.padding(horizontal = LocalCardInset.current)) {
                    Text(stringResource(R.string.home_clock_match_lock))
                }
            }
        }
        if (onMaker != null) {
            ExpressiveButton(stringResource(R.string.clock_maker_title), onMaker,
                modifier = Modifier.fillMaxWidth().padding(horizontal = LocalCardInset.current), icon = Icons.Rounded.Edit)
        }
        if (showStyles && styles.size > 1) {
            Box(Modifier.padding(horizontal = LocalCardInset.current)) { SectionHeader(stringResource(R.string.gallery_clock_style)) }
            LazyRow(
                contentPadding = PaddingValues(horizontal = LocalCardInset.current),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                itemsIndexed(styles) { face, name ->
                    val on = clock.face == face
                    Column(horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(120.dp).clip(MaterialTheme.shapes.large)
                            .selectable(on, role = Role.RadioButton, onClick = { onChange(clock.copy(face = face)) })) {
                        Box(
                            Modifier.fillMaxWidth().height(96.dp)
                                .pickTile(on),
                            contentAlignment = Alignment.Center,
                        ) {
                            WallpaperImage(wallpaper, Modifier.fillMaxSize().padding(3.dp).clip(MaterialTheme.shapes.large))
                            LockClock(clock.copy(face = face, small = face == 0, tuning = tuning),
                                if (face == 0) 30.dp else 84.dp, 92.dp, fixedTime = face == 0, onLight = onLight)
                            if (on) SelectionBadge(Modifier.align(Alignment.TopEnd).padding(8.dp))
                        }
                        Text(name, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelMedium, maxLines = 2,
                            modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }
        if (clock.face == 0) {
            Box(Modifier.padding(horizontal = LocalCardInset.current)) { SectionHeader(stringResource(R.string.gallery_clock_font)) }
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                    .padding(horizontal = LocalCardInset.current),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CLOCK_PRESETS.indices.forEach { i ->
                    val on = (clock.preset ?: 3) == i
                    val label = stringResource(R.string.gallery_font_preset, i + 1)
                    Box(
                        Modifier.size(width = 72.dp, height = 80.dp).pickTile(on)
                            .selectable(on, role = Role.RadioButton, onClick = { onChange(clock.copy(preset = i)) })
                            .semantics { contentDescription = label },
                        contentAlignment = Alignment.Center,
                    ) {
                        ClockText(ClockStyle(preset = i, rounded = clock.rounded, small = true,
                            color = MaterialTheme.colorScheme.onSurface.toArgb()),
                            30.dp, fixedTime = true)
                        if (on) SelectionBadge(Modifier.align(Alignment.TopEnd).padding(4.dp))
                    }
                }
            }
            TuningSwitch(stringResource(R.string.gallery_clock_rounded), clock.rounded) {
                onChange(clock.copy(rounded = it))
            }
        }
        if (clock.face in 1..92 && layoutSize != null) {
            ClockLayoutFontPicker(clock, allowPhotoPicking, onChange)
        } else if (clock.face in 0..44) {
            Box(Modifier.fillMaxWidth().padding(horizontal = LocalCardInset.current)) {
                ClockFontPicker()
            }
        }
        if (CustomClocks.supportsDigitAlignment(clock.face)) {
            Box(Modifier.padding(horizontal = LocalCardInset.current)) {
                SectionHeader(stringResource(R.string.clock_digit_alignment_title))
            }
            Chips(listOf(stringResource(R.string.clock_digit_alignment_font),
                stringResource(R.string.clock_digit_alignment_center),
                stringResource(R.string.clock_digit_alignment_edges)), tuning.digitAlignment.ordinal) {
                onTuning(tuning.copy(digitAlignment = ClockDigitAlignment.entries[it]))
            }
        }
        if (clock.face == 0 || CustomClocks.isColourable(clock.face)) {
            Box(Modifier.padding(horizontal = LocalCardInset.current)) { SectionHeader(stringResource(R.string.gallery_clock_colour)) }
            if (clock.face > 0) {
                val mode = when {
                    tuning.gradient -> 2
                    tuning.accent -> 1
                    else -> 0
                }
                Chips(listOf(stringResource(R.string.gallery_clock_colour_custom),
                    stringResource(R.string.gallery_clock_colour_accent),
                    stringResource(R.string.gallery_clock_colour_gradient)), mode) {
                    onTuning(tuning.copy(accent = it == 1, gradient = it == 2,
                        textGlass = if (CustomClocks.supportsTextGlass(clock.face)) false else tuning.textGlass))
                }
            }
            if (clock.face == 0 || (!tuning.accent && !tuning.gradient)) {
               ClockColourPicker(CLOCK_COLOURS, clock.color, wallpaper, allowPhotoPicking) {
		    onChange(clock.copy(color = it))
                }
	    }
            val layoutSpatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
            val layoutEffects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
            AnimatedVisibility(
                visible = clock.face > 0 && tuning.gradient,
                enter = fadeIn(layoutEffects) + expandVertically(layoutSpatial),
                exit = fadeOut(layoutEffects) + shrinkVertically(layoutSpatial),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SheetLabel(stringResource(R.string.gallery_clock_gradient_start))
                    ClockColourPicker(GRADIENT_COLOURS, tuning.gradientStart, wallpaper, allowPhotoPicking) {
                        onTuning(tuning.copy(gradientStart = it ?: tuning.gradientStart))
                    }
                    SheetLabel(stringResource(R.string.gallery_clock_gradient_end))
                    ClockColourPicker(GRADIENT_COLOURS, tuning.gradientEnd, wallpaper, allowPhotoPicking) {
                        onTuning(tuning.copy(gradientEnd = it ?: tuning.gradientEnd))
                    }
                    TuningSlider(stringResource(R.string.gallery_clock_gradient_position),
                        tuning.gradientAnchorY, 0..100, "%", CustomClocks.Tuning().gradientAnchorY) {
                        onTuning(tuning.copy(gradientAnchorY = it))
                    }
                    TuningSlider(stringResource(R.string.gallery_clock_gradient_spread),
                        tuning.gradientRadius, 25..200, "%", CustomClocks.Tuning().gradientRadius) {
                        onTuning(tuning.copy(gradientRadius = it))
                    }
                }
            }
        }
        if (clock.face > 0 || layoutSize != null) {
            val sectionSpatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
            val sectionEffects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
            TuningSwitch(stringResource(R.string.gallery_clock_shadow), tuning.shadowEnabled) {
                onTuning(tuning.copy(shadowEnabled = it))
            }
            AnimatedVisibility(
                visible = tuning.shadowEnabled,
                enter = fadeIn(sectionEffects) + expandVertically(sectionSpatial),
                exit = fadeOut(sectionEffects) + shrinkVertically(sectionSpatial),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SheetLabel(stringResource(R.string.gallery_clock_shadow_colour))
                    ClockColourPicker(SHADOW_COLOURS, tuning.shadowColor, wallpaper, allowPhotoPicking) {
                        onTuning(tuning.copy(shadowColor = it ?: CustomClocks.Tuning().shadowColor))
                    }
                    TuningSlider(stringResource(R.string.gallery_clock_shadow_softness),
                        tuning.shadowSoftness, 0..30, " dp", CustomClocks.Tuning().shadowSoftness) {
                        onTuning(tuning.copy(shadowSoftness = it))
                    }
                    TuningSlider(stringResource(R.string.gallery_clock_shadow_opacity),
                        tuning.shadowOpacity, 0..100, "%", CustomClocks.Tuning().shadowOpacity) {
                        onTuning(tuning.copy(shadowOpacity = it))
                    }
                }
            }
            Box(Modifier.padding(horizontal = LocalCardInset.current)) { SectionHeader(stringResource(R.string.gallery_clock_adjust)) }
            TuningSlider(stringResource(R.string.gallery_clock_size), tuning.scale, 50..150, "%",
                CustomClocks.Tuning().scale) {
                onTuning(tuning.copy(scale = it))
            }
            TuningSlider(stringResource(R.string.gallery_clock_opacity), tuning.opacity, 10..100,
                "%", CustomClocks.Tuning().opacity) { onTuning(tuning.copy(opacity = it)) }
            TuningSlider(stringResource(R.string.gallery_clock_margin_top), tuning.marginTop,
                0..200, " dp", CustomClocks.Tuning().marginTop) { onTuning(tuning.copy(marginTop = it)) }
            if (CustomClocks.supportsHorizontalMargin(clock.face)) {
                TuningSlider(stringResource(R.string.gallery_clock_margin_start), tuning.marginStart,
                    -200..200, " dp", CustomClocks.Tuning().marginStart) {
                    onTuning(tuning.copy(marginStart = it))
                }
            }
            TuningSlider(stringResource(R.string.custom_clock_rotation_title), tuning.rotation,
                -180..180, "°", CustomClocks.Tuning().rotation) { onTuning(tuning.copy(rotation = it)) }
            TuningSwitch(stringResource(R.string.clock_parallax_title), tuning.parallaxEnabled) {
                onTuning(tuning.copy(parallaxEnabled = it))
            }
            if (tuning.parallaxEnabled) {
                SheetLabel(stringResource(R.string.clock_parallax_summary))
                TuningSlider(stringResource(R.string.clock_parallax_intensity_title), tuning.parallaxIntensity,
                    0..100, "%", CustomClocks.Tuning().parallaxIntensity) {
                    onTuning(tuning.copy(parallaxIntensity = it))
                }
            } else {
                TuningSlider(stringResource(R.string.clock_tilt_x_title), tuning.tiltX,
                    -75..75, "°", CustomClocks.Tuning().tiltX) { onTuning(tuning.copy(tiltX = it)) }
                TuningSlider(stringResource(R.string.clock_tilt_y_title), tuning.tiltY,
                    -75..75, "°", CustomClocks.Tuning().tiltY) { onTuning(tuning.copy(tiltY = it)) }
            }
            if (CustomClocks.supportsTextGlass(clock.face)) {
                TuningSwitch(stringResource(R.string.clock_text_glass), tuning.textGlass) {
                    onTuning(tuning.copy(textGlass = it, gradient = if (it) false else tuning.gradient))
                }
                if (tuning.textGlass) {
                    ClockGlassControls(tuning.glassStyle) { onTuning(tuning.copy(glassStyle = it)) }
                    TuningSwitch(stringResource(R.string.clock_glass_separate_date), tuning.separateDateGlass) {
                        onTuning(tuning.copy(separateDateGlass = it))
                    }
                    if (tuning.separateDateGlass) {
                        ClockGlassControls(tuning.dateGlassStyle, date = true) {
                            onTuning(tuning.copy(dateGlassStyle = it))
                        }
                    }
                }
            }
            if (CustomClocks.supportsHyperBlur(clock.face) && !tuning.gradient) {
                TuningSwitch(stringResource(R.string.lock_screen_custom_clock_hyper_blur_title),
                    tuning.hyperBlur) { onTuning(tuning.copy(hyperBlur = it)) }
            }
            TuningSwitch(stringResource(R.string.gallery_clock_album_art),
                tuning.albumArtColour) { onTuning(tuning.copy(albumArtColour = it)) }
            if (layoutSize == null) TuningSwitch(stringResource(R.string.gallery_clock_aod_animation),
                tuning.aodAnimation) { onTuning(tuning.copy(aodAnimation = it)) }
            TuningSwitch(stringResource(R.string.gallery_clock_wobble), tuning.wobbleOnCharge) {
                onTuning(tuning.copy(wobbleOnCharge = it))
            }
            TuningSwitch(stringResource(R.string.gallery_clock_weather), tuning.weather) {
                onTuning(tuning.copy(weather = it))
            }
            if (tuning.weather) {
                TuningSwitch(stringResource(R.string.gallery_clock_weather_condition),
                    tuning.weatherCondition) { onTuning(tuning.copy(weatherCondition = it)) }
            }
        }
        if (clock.face == 0 && layoutSize == null) {
            Chips(listOf(stringResource(R.string.gallery_clock_large),
                stringResource(R.string.gallery_clock_small)), if (clock.small) 1 else 0) {
                onChange(clock.copy(small = it == 1))
            }
        }
    }
    }
}

private val GRADIENT_COLOURS = listOf(0xFF00E5FF.toInt(), 0xFFFF2DAA.toInt(),
    0xFFFFD60A.toInt(), 0xFFFF9F0A.toInt(), 0xFF30D158.toInt(), 0xFFBF5AF2.toInt(),
    0xFF0A84FF.toInt(), 0xFFFFFFFF.toInt())

private val SHADOW_COLOURS = listOf(0xFF000000.toInt()) + CLOCK_COLOURS.filterNotNull()

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ClockColourPicker(colors: List<Int?>, value: Int?, wallpaper: GalleryWallpaper,
        allowPhotoPicking: Boolean, onChange: (Int?) -> Unit) {
    var showPicker by remember { mutableStateOf(false) }
    var showWallpaper by remember { mutableStateOf(false) }
    Swatches(colors, value, onChange)
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilledTonalButton(onClick = { showPicker = true }, shapes = ButtonDefaults.shapes()) {
            Text(stringResource(R.string.custom_color))
        }
        FilledTonalButton(onClick = { showWallpaper = true }, shapes = ButtonDefaults.shapes()) {
            Text(stringResource(R.string.color_picker_wallpaper))
        }
    }
    if (showWallpaper) {
        WallpaperColorPickerDialog(
            wallpaper = wallpaper,
            allowPhotoPicking = allowPhotoPicking,
            onDismiss = { showWallpaper = false },
            onColorSelected = {
                onChange(it)
                showWallpaper = false
            },
        )
    }
    if (showPicker) {
        ColorPickerDialog(value ?: 0xFFFFFFFF.toInt(), onDismiss = { showPicker = false }) {
            onChange(it)
            showPicker = false
        }
    }
}

@Composable
private fun SheetLabel(text: String) {
    Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.padding(horizontal = LocalCardInset.current + 4.dp))
}

@Composable
internal fun TuningSlider(
    label: String,
    value: Int,
    range: IntRange,
    unit: String,
    defaultValue: Int,
    displayValue: String? = null,
    onChange: (Int) -> Unit,
) {
    Box(Modifier.padding(horizontal = LocalCardInset.current)) {
        SliderCard(label, value, range, unit, defaultValue, displayValue, onChange = onChange)
    }
}

@Composable
internal fun TuningSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Box(Modifier.padding(horizontal = LocalCardInset.current)) {
        SwitchCard(label, checked, onChange)
    }
}

private data class ShortcutsState(
    val slots: List<Shortcuts.Slot> = emptyList(),
    val affordances: List<Shortcuts.Affordance> = emptyList(),
    val selections: List<Shortcuts.Selection> = emptyList(),
    val chosenApps: Map<LockscreenApps.Slot, String?> = emptyMap(),
    val apps: Map<LockscreenApps.Slot, LockscreenAppEntry?> = emptyMap(),
    val glyphs: Map<LockscreenApps.Slot, ImageBitmap?> = emptyMap(),
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ShortcutsSheet(shortcuts: Shortcuts) {
    val context = LocalContext.current
    val lockscreenApps = remember(context) { LockscreenApps(context.applicationContext) }
    val scope = rememberCoroutineScope()
    var version by remember { mutableStateOf(0) }
    var pickingSlot by remember { mutableStateOf<LockscreenApps.Slot?>(null) }
    LaunchedEffect(lockscreenApps) {
        lockscreenApps.lockStateChanges().collect { version++ }
    }
    val state by produceState(ShortcutsState(), version) {
        value = withContext(Dispatchers.IO) {
            val chosen = LockscreenApps.Slot.entries.associateWith { lockscreenApps.chosen(it) }
            val apps = chosen.mapValues { (_, pkg) ->
                pkg?.let(lockscreenApps::app)?.let(lockscreenApps::entry)
            }
            ShortcutsState(
                shortcuts.slots(),
                shortcuts.affordances(),
                shortcuts.selections(),
                chosen,
                apps,
                apps.mapValues { (_, entry) ->
                    entry?.let { lockscreenApps.genericIcon(it.app.packageName) }
                        ?.let { runCatching { it.toBitmap(96, 96).asImageBitmap() }.getOrNull() }
                },
            )
        }
    }
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
        .navigationBarsPadding().padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            stringResource(R.string.gallery_shortcuts),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = LocalCardInset.current, end = LocalCardInset.current, top = 24.dp),
        )
        state.slots.forEachIndexed { index, slot ->
            Text(stringResource(if (index == 0) R.string.gallery_shortcut_left
                else R.string.gallery_shortcut_right),
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = LocalCardInset.current))
            val appSlot = LockscreenApps.Slot.forSlot(slot.id)
            val chosen = state.selections.firstOrNull { it.slotId == slot.id }?.affordanceId
            val options: List<Shortcuts.Affordance?> = listOf<Shortcuts.Affordance?>(null) +
                state.affordances.filter {
                    it.isEnabled && (it.id !in LockscreenApps.Slot.affordanceIds || it.id == appSlot?.affordanceId)
                }
            val appIcon = appSlot?.let { state.apps[it]?.icon }
            val appGlyph = appSlot?.let { state.glyphs[it] }
            ShortcutIcons(
                options,
                options.indexOfFirst { it?.id == chosen }.coerceAtLeast(0),
                iconOverride = { if (appSlot != null && it.id == appSlot.affordanceId) appIcon else null },
                glyphOverride = { if (appSlot != null && it.id == appSlot.affordanceId) appGlyph else null },
                labelOverride = { if (appSlot != null && it.id == appSlot.affordanceId)
                    state.apps[appSlot]?.app?.label ?: context.getString(R.string.gallery_shortcut_app) else null },
            ) { i ->
                val id = options[i]?.id
                if (appSlot != null && id == appSlot.affordanceId &&
                    (state.apps[appSlot] == null || chosen == id)) {
                    pickingSlot = appSlot
                    return@ShortcutIcons
                }
                scope.launch {
                    withContext(Dispatchers.IO) {
                        if (id == null) shortcuts.unselectAll(slot.id)
                        else shortcuts.select(slot.id, id)
                    }
                    version++
                }
            }
            AnimatedVisibility(
                visible = appSlot != null && chosen == appSlot.affordanceId,
                enter = expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) +
                    fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
                exit = shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec()) +
                    fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()),
            ) {
                if (appSlot != null) {
                    LockscreenAppCard(
                        entry = state.apps[appSlot],
                        hasChoice = state.chosenApps[appSlot] != null,
                        onChange = { pickingSlot = appSlot },
                        modifier = Modifier.padding(horizontal = LocalCardInset.current),
                    )
                }
            }
        }
    }
    pickingSlot?.let { slot ->
        LockscreenAppPickerSheet(
            apps = lockscreenApps,
            selected = state.chosenApps[slot],
            onDismiss = { pickingSlot = null },
        ) { entry ->
            pickingSlot = null
            scope.launch {
                withContext(Dispatchers.IO) {
                    lockscreenApps.choose(slot, entry.app.packageName)
                    shortcuts.select(slot.slotId, slot.affordanceId)
                }
                version++
            }
        }
    }
}

private fun affordanceIcon(
    context: android.content.Context,
    affordance: Shortcuts.Affordance
): android.graphics.drawable.Drawable? {
    return runCatching {
        if (affordance.iconResourceId == 0) {
            return@runCatching null
        }

        val resources = context.packageManager.getResourcesForApplication(
            "com.android.systemui"
        )

        resources.getDrawable(
            affordance.iconResourceId,
            context.theme
        )
    }.onFailure {
        android.util.Log.w(
            "LockscreenShortcuts",
            "Could not load icon for ${affordance.id}",
            it
        )
    }.getOrNull()
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ShortcutIcons(
    options: List<Shortcuts.Affordance?>,
    selected: Int,
    iconOverride: (Shortcuts.Affordance) -> ImageBitmap? = { null },
    glyphOverride: (Shortcuts.Affordance) -> ImageBitmap? = { null },
    labelOverride: (Shortcuts.Affordance) -> String? = { null },
    onSelect: (Int) -> Unit
) {
    val context = LocalContext.current
    val none = stringResource(R.string.gallery_shortcut_none)
    val colors = MaterialTheme.colorScheme
    val spatialDp = MaterialTheme.motionScheme.fastSpatialSpec<Dp>()
    val effectsColor = MaterialTheme.motionScheme.fastEffectsSpec<Color>()

    Row(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .selectableGroup()
            .padding(horizontal = LocalCardInset.current),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        options.forEachIndexed { index, affordance ->
            val on = index == selected
            val label = affordance?.let { labelOverride(it) ?: it.name } ?: none
            val appGlyph = affordance?.let(glyphOverride)
            val appBitmap = affordance?.let(iconOverride)
            val interactions = remember { MutableInteractionSource() }
            val corner by animateDpAsState(if (on) 18.dp else 30.dp, spatialDp, label = "shortcut_corner")
            val container by animateColorAsState(
                if (on) colors.primaryContainer else colors.surfaceContainerHigh,
                effectsColor,
                label = "shortcut_container",
            )
            val tint by animateColorAsState(
                if (on) colors.onPrimaryContainer else colors.onSurfaceVariant,
                effectsColor,
                label = "shortcut_tint",
            )
            val borderColor by animateColorAsState(
                if (on) colors.primary else Color.Transparent,
                effectsColor,
                label = "shortcut_border",
            )
            val borderWidth by animateDpAsState(if (on) 2.dp else 0.dp, spatialDp, label = "shortcut_border_width")

            Surface(
                onClick = { onSelect(index) },
                shape = RoundedCornerShape(corner),
                interactionSource = interactions,
                modifier = Modifier
                    .size(60.dp)
                    .squishable(interactions, scaleDown = 0.92f)
                    .semantics {
                        contentDescription = label
                        this.selected = on
                        role = Role.RadioButton
                    },
                color = container,
                border = if (borderWidth > 0.dp) BorderStroke(borderWidth, borderColor) else null,
            ) {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    val bitmap = remember(
                        affordance?.id,
                        affordance?.iconResourceId
                    ) {
                        affordance
                            ?.let { affordanceIcon(context, it) }
                            ?.toBitmap(96, 96)
                            ?.asImageBitmap()
                    }

                    when {
                        appGlyph != null -> {
                            Image(
                                bitmap = appGlyph,
                                contentDescription = label,
                                modifier = Modifier.size(28.dp),
                                colorFilter = ColorFilter.tint(tint)
                            )
                        }

                        appBitmap != null -> {
                            Image(
                                bitmap = appBitmap,
                                contentDescription = label,
                                modifier = Modifier.size(34.dp),
                            )
                        }

                        affordance == null -> {
                            Icon(
                                Icons.Rounded.Block,
                                label,
                                Modifier.size(26.dp),
                                tint = tint
                            )
                        }

                        bitmap != null -> {
                            Image(
                                bitmap = bitmap,
                                contentDescription = label,
                                modifier = Modifier.size(28.dp),
                                colorFilter = ColorFilter.tint(tint)
                            )
                        }

                        else -> {
                            Text(
                                label.take(2),
                                color = tint,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeDialog(
    wallpaper: GalleryWallpaper,
    onDismiss: () -> Unit,
    onSkip: () -> Unit,
    onPick: (HomeStyle) -> Unit,
) {
    val context = LocalContext.current
    var dominant by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(wallpaper) {
        dominant = withContext(Dispatchers.Default) {
            GalleryRenderer.dominantColor(context, wallpaper)
        }
    }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp,
        ) {
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(stringResource(R.string.gallery_home_title), color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                Text(stringResource(R.string.gallery_home_summary), color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp, bottom = 20.dp))
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf(HomeStyle.PAIR, HomeStyle.BLUR, HomeStyle.COLOUR, HomeStyle.GRADIENT)
                        .forEach { style ->
                            val interactions = remember { MutableInteractionSource() }
                            Surface(
                                onClick = { onPick(style) },
                                interactionSource = interactions,
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                modifier = Modifier.width(96.dp).squishable(interactions, scaleDown = 0.94f),
                            ) {
                                Column(
                                    Modifier.padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    val shape = MaterialTheme.shapes.medium
                                    val base = Color(dominant ?: 0xFF444444.toInt())
                                    Box(Modifier.fillMaxWidth().aspectRatio(CustomClocks.geometry(context, true).aspect).clip(shape)
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)) {
                                        when (style) {
                                            HomeStyle.PAIR -> WallpaperImage(wallpaper, Modifier.fillMaxSize())
                                            HomeStyle.BLUR -> WallpaperImage(wallpaper,
                                                Modifier.fillMaxSize().blur(8.dp))
                                            HomeStyle.COLOUR -> Box(Modifier.fillMaxSize().background(base))
                                            HomeStyle.GRADIENT -> Box(Modifier.fillMaxSize().background(
                                                Brush.verticalGradient(listOf(
                                                    Color(GalleryRenderer.blend(base.toArgb(),
                                                        0xFFFFFFFF.toInt(), 0.3f)),
                                                    Color(GalleryRenderer.blend(base.toArgb(),
                                                        0xFF000000.toInt(), 0.45f))))))
                                            HomeStyle.KEEP -> Unit
                                        }
                                    }
                                    Text(stringResource(when (style) {
                                        HomeStyle.PAIR -> R.string.gallery_home_pair
                                        HomeStyle.BLUR -> R.string.gallery_home_blur
                                        HomeStyle.COLOUR -> R.string.gallery_colour
                                        HomeStyle.GRADIENT -> R.string.gallery_home_gradient
                                        HomeStyle.KEEP -> R.string.gallery_home_skip
                                    }), color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
                                }
                            }
                        }
                }
                Spacer(Modifier.height(16.dp))
                ExpressiveButton(
                    label = stringResource(R.string.gallery_home_skip),
                    onClick = onSkip,
                    primary = false,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

private class ClockSizeSwitch(var small: Boolean) {
    var until = 0L
    var ready = false
}

@Composable
private fun animatedClockBounds(bounds: ClockPreviewBounds?, small: Boolean): ClockPreviewBounds? {
    val layoutBottom = remember { Animatable(0f) }
    val visualBottom = remember { Animatable(0f) }
    val switch = remember { ClockSizeSwitch(small) }
    if (switch.small != small) {
        switch.small = small
        switch.until = SystemClock.uptimeMillis() + DynamicClockSettings.TRANSITION_DURATION * 2
    }
    LaunchedEffect(bounds) {
        val target = bounds ?: return@LaunchedEffect
        if (switch.ready && SystemClock.uptimeMillis() < switch.until) {
            val spec = tween<Float>(DynamicClockSettings.TRANSITION_DURATION.toInt(), easing = FastOutSlowInEasing)
            launch { layoutBottom.animateTo(target.layoutBottom, spec) }
            launch { visualBottom.animateTo(target.visualBottom, spec) }
        } else {
            layoutBottom.snapTo(target.layoutBottom)
            visualBottom.snapTo(target.visualBottom)
        }
        switch.ready = true
    }
    val animating = switch.ready && SystemClock.uptimeMillis() < switch.until ||
        layoutBottom.isRunning || visualBottom.isRunning
    return if (bounds != null && animating)
        bounds.copy(layoutBottom = layoutBottom.value, visualBottom = visualBottom.value)
    else bounds
}

private fun canPreviewSmall(dynamicClock: DynamicClockConfiguration, clock: ClockStyle) =
    dynamicClock.enabled || clock.face == 0 && !clock.small
