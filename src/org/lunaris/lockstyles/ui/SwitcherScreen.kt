@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package org.lunaris.lockstyles.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridItemInfo
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.CompositingStrategy
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlin.coroutines.resume
import kotlin.math.abs
import kotlin.math.min
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import org.lunaris.lockstyles.CustomClocks
import org.lunaris.lockstyles.GalleryRenderer
import org.lunaris.lockstyles.GalleryStore
import org.lunaris.lockstyles.GalleryWallpaper
import org.lunaris.lockstyles.GalleryWallpaper.Kind
import org.lunaris.lockstyles.LockScreen
import org.lunaris.lockstyles.R

@Composable
internal fun lockScreenTitle(lockScreen: LockScreen): String =
    lockScreen.name ?: stringResource(wallpaperLabel(lockScreen.wallpaper))

fun wallpaperLabel(wallpaper: GalleryWallpaper): Int = when (wallpaper.kind) {
    Kind.COLOUR -> R.string.gallery_colour
    Kind.PETALS -> R.string.gallery_petals
    Kind.PAPER -> if (GalleryRenderer.isCollectionPaper(wallpaper.variant)) {
        R.string.gallery_wallwidgy
    } else {
        R.string.gallery_lunaris
    }
    Kind.EMOJI -> R.string.gallery_emoji
    Kind.KALEIDOSCOPE -> R.string.gallery_kaleidoscope
    Kind.PHOTO -> R.string.gallery_photo
    Kind.SHUFFLE -> R.string.gallery_photo_shuffle
    Kind.WEB -> R.string.gallery_web_shuffle
}

private val CardCorner = 28.dp
private val CardFrame = 6.dp
private val PageGap = 12.dp
private val OutlineWidth = 3.dp
private const val SideCardScale = 0.84f
private const val TopBarFixedWidth = 280
private const val TopBarLabelWidth = 108
private const val WARM_START_DELAY_MS = 900L

private class CardAnchor {
    var coordinates: LayoutCoordinates? = null
}

@Composable
internal fun SwitcherScreen(
    store: GalleryStore,
    version: Int,
    zoomIn: Boolean,
    onApply: (LockScreen) -> Unit,
    onCustomise: (LockScreen) -> Unit,
    onAdd: () -> Unit,
    onDelete: (LockScreen) -> Unit,
    onClock: (LockScreen) -> Unit,
    onExit: () -> Unit,
    onExplore: () -> Unit,
    canTransfer: Boolean = false,
    focusId: String? = null,
    morph: CardMorph,
) {
    val aspect = CustomClocks.geometry(LocalContext.current).aspect
    val view = LocalView.current
    var changes by remember { mutableIntStateOf(0) }
    DisposableEffect(store) {
        val listener: () -> Unit = { changes++ }
        store.addListener(listener)
        onDispose { store.removeListener(listener) }
    }
    val lockScreens = remember(version, changes) { store.lockScreens }
    val hidden = remember(version, changes) { store.hiddenIds }
    val currentId = remember(version, changes) { store.currentId }
    val carousel = remember(lockScreens, hidden, currentId) {
        lockScreens.filter { it.id !in hidden || it.id == currentId }.ifEmpty { lockScreens }
    }
    val current = remember(carousel, currentId) {
        carousel.indexOfFirst { it.id == currentId }.coerceAtLeast(0)
    }
    val latestCarousel = rememberUpdatedState(carousel)
    val firstPage = remember {
        carousel.indexOfFirst { it.id == focusId }.takeIf { it >= 0 } ?: current
    }
    val pager = rememberPagerState(initialPage = firstPage) { latestCarousel.value.size }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val zoom = remember { Animatable(if (zoomIn) 1f else 0f) }
    var cardBounds by remember { mutableStateOf<Rect?>(null) }
    val cardAnchor = remember { CardAnchor() }
    var zooming by remember { mutableStateOf<LockScreen?>(null) }

    var entering by remember { mutableStateOf(zoomIn) }
    val transitioning = entering || zooming != null
    val entryMotion = remember {
        tween<Float>(durationMillis = 420, easing = CubicBezierEasing(0.2f, 0f, 0f, 1f))
    }

    var editing by remember { mutableStateOf(false) }
    val draft = remember { mutableStateListOf<LockScreen>() }
    var draftHidden by remember { mutableStateOf(emptySet<String>()) }
    var pendingDelete by remember { mutableStateOf<LockScreen?>(null) }
    var renaming by remember { mutableStateOf<LockScreen?>(null) }
    var removingId by remember { mutableStateOf<String?>(null) }
    var scrollToId by remember { mutableStateOf<String?>(null) }
    val transfer = rememberLockScreenTransfer(canTransfer) { scrollToId = it.id }

    val spring = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val fastEffects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val settled by remember {
        derivedStateOf {
            !entering && zoom.value == 0f && zooming == null && !editing && !morph.active &&
                pendingDelete == null && removingId == null
        }
    }
    val hasCardBounds by remember { derivedStateOf { cardBounds != null } }

    fun interactive() = settled && !pager.isScrollInProgress
    fun chrome(): Float {
        val reveal = (1f - zoom.value).coerceIn(0f, 1f)
        if (!entering) return reveal
        val fraction = ((reveal - 0.25f) / 0.75f).coerceIn(0f, 1f)
        return fraction * fraction * (3f - 2f * fraction)
    }

    LaunchedEffect(scrollToId, carousel) {
        val index = carousel.indexOfFirst { it.id == scrollToId }
        if (index >= 0) {
            scrollToId = null
            pager.animateScrollToPage(index)
        }
    }

    LaunchedEffect(lockScreens.isEmpty()) {
        if (lockScreens.isEmpty()) zoom.snapTo(0f)
    }

    val density = LocalDensity.current
    fun pose(): CardPose? {
        if (pager.isScrollInProgress || editing) return null
        val anchor = cardAnchor.coordinates?.takeIf { it.isAttached } ?: return null
        val card = Rect(anchor.positionInRoot(),
            Size(anchor.size.width.toFloat(), anchor.size.height.toFloat()))
        val frame = with(density) { CardFrame.toPx() }
        val spacing = with(density) { PageGap.toPx() }
        val reach = (card.width + frame * 2f) * (1f + SideCardScale) / 2f + spacing
        val sideSize = card.size * SideCardScale
        val page = pager.currentPage
        return CardPose(
            listOf(-1, 0, 1).map { side ->
                val bounds = if (side == 0) card else Rect(
                    Offset(card.center.x + side * reach - sideSize.width / 2f,
                        card.center.y - sideSize.height / 2f), sideSize)
                CardSlot(latestCarousel.value.getOrNull(page + side), bounds)
            },
            with(density) { CardCorner.toPx() } / card.width,
        )
    }
    DisposableEffect(morph) {
        val departure = ::pose
        val departureId = { latestCarousel.value.getOrNull(pager.currentPage)?.id }
        morph.departure = departure
        morph.departureId = departureId
        onDispose {
            if (morph.departure === departure) morph.departure = null
            if (morph.departureId === departureId) morph.departureId = null
        }
    }
    LaunchedEffect(hasCardBounds) {
        if (hasCardBounds) morph.arrive(pose())
    }

    LaunchedEffect(lockScreens.isEmpty(), hasCardBounds) {
        if (lockScreens.isEmpty()) {
            zoom.snapTo(0f)
            entering = false
        } else if (entering && hasCardBounds) {
            // Submit the full-size preview before moving it. Layout readiness alone
            // does not mean the first frame has reached the rendering pipeline.
            if (view.isHardwareAccelerated && view.isAttachedToWindow) {
                withTimeoutOrNull(250L) {
                    suspendCancellableCoroutine<Unit> { continuation ->
                        val observer = view.viewTreeObserver
                        val callback = Runnable {
                            if (continuation.isActive) continuation.resume(Unit)
                        }
                        if (observer.isAlive) {
                            observer.registerFrameCommitCallback(callback)
                            continuation.invokeOnCancellation {
                                if (observer.isAlive) observer.unregisterFrameCommitCallback(callback)
                            }
                            view.postInvalidateOnAnimation()
                        } else {
                            continuation.resume(Unit)
                        }
                    }
                }
            }
            zoom.animateTo(0f, entryMotion)
            entering = false
        }
    }

    LaunchedEffect(version) {
        if (zooming != null) {
            zoom.animateTo(0f, spring)
            zooming = null
        }
    }

    fun zoomOut(lockScreen: LockScreen, then: (LockScreen) -> Unit) {
        if (!interactive()) return
        cardAnchor.coordinates?.takeIf { it.isAttached }?.let { cardBounds = it.boundsInRoot() }
        zooming = lockScreen
        scope.launch {
            zoom.animateTo(1f, spring)
            then(lockScreen)
        }
    }

    fun startEditing() {
        if (!interactive() || lockScreens.isEmpty()) return
        draft.clear()
        draft.addAll(lockScreens)
        draftHidden = hidden.filterTo(mutableSetOf()) { it != currentId }
        editing = true
    }

    fun finishEditing(save: Boolean) {
        if (save) {
            val saved = lockScreens.associate { it.id to it.name }
            store.arrange(draft.map { it.id }, draftHidden,
                names = draft.filter { it.name != saved[it.id] }.associate { it.id to it.name })
        }
        renaming = null
        editing = false
    }

    BackHandler(enabled = editing) { finishEditing(save = false) }

    val context = LocalContext.current
    var preloaded by remember { mutableStateOf(false) }
    LaunchedEffect(lockScreens) {
        LockScreenThumbnails.preload(context, lockScreens)
        preloaded = true
    }
    val thumbnailIdle = remember {
        { !pager.isScrollInProgress && zoom.value == 0f && !morph.active }
    }

    CompositionLocalProvider(LocalThumbnailIdle provides thumbnailIdle) {
        BoxWithConstraints(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
            val fullWidth = constraints.maxWidth.toFloat()
            val fullHeight = constraints.maxHeight.toFloat()
            val peekWidth = (maxWidth * 0.64f).coerceIn(200.dp, 320.dp)
            val warmWidth = maxWidth * 0.64f
            val chromeLayer = Modifier.graphicsLayer { alpha = chrome() }

            Column(Modifier.fillMaxSize()) {
                SwitcherTopBar(
                    editing = editing,
                    canEdit = lockScreens.isNotEmpty(),
                    canApply = carousel.isNotEmpty(),
                    canImport = canTransfer,
                    modifier = chromeLayer,
                    onExit = { if (settled) onExit() },
                    onImport = { if (interactive()) transfer.import() },
                    onExplore = { if (interactive() && !transfer.busy) onExplore() },
                    onEdit = ::startEditing,
                    onApply = { carousel.getOrNull(pager.currentPage)?.let { zoomOut(it, onApply) } },
                    onCancel = { finishEditing(save = false) },
                    onDone = { finishEditing(save = true) },
                )
                AnimatedContent(
                    targetState = editing,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    transitionSpec = {
                        val enterScale = if (targetState) 1.08f else 0.9f
                        val exitScale = if (targetState) 0.9f else 1.08f
                        (fadeIn(effects) + scaleIn(spring, initialScale = enterScale)) togetherWith
                            (fadeOut(fastEffects) + scaleOut(spring, targetScale = exitScale)) using
                            SizeTransform(clip = false)
                    },
                    label = "switcher_mode",
                ) { edit ->
                    if (edit) {
                        EditGrid(
                            draft = draft,
                            hidden = draftHidden,
                            currentId = currentId,
                            aspect = aspect,
                            onToggleHidden = { lockScreen ->
                                draftHidden = if (lockScreen.id in draftHidden) {
                                    draftHidden - lockScreen.id
                                } else {
                                    draftHidden + lockScreen.id
                                }
                            },
                            onDelete = { pendingDelete = it },
                            onRename = { renaming = it },
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                        CarouselTitle(
                            shown = { carousel.getOrNull(pager.currentPage) },
                            currentId = currentId,
                            canSave = canTransfer,
                            modifier = chromeLayer,
                        )
                        if (carousel.isEmpty()) {
                            EmptySwitcher(Modifier.weight(1f).fillMaxWidth())
                        } else BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                            val density = LocalDensity.current
                            val cardWidth = minOf(maxWidth * 0.64f,
                                (maxHeight - CardFrame * 2 - 16.dp) * aspect).coerceAtLeast(64.dp)
                            val cardHeight = cardWidth / aspect
                            val pageWidth = cardWidth + CardFrame * 2
                            val sidePadding = ((maxWidth - pageWidth) / 2).coerceAtLeast(0.dp)
                            val deleteThreshold = with(density) { minOf(120.dp, cardHeight * 0.3f).toPx() }
                            val saveThreshold = deleteThreshold
                            HorizontalPager(
                                state = pager,
                                key = { latestCarousel.value.getOrNull(it)?.id ?: it },
                                contentPadding = PaddingValues(horizontal = sidePadding),
                                pageSize = PageSize.Fixed(pageWidth),
                                pageSpacing = PageGap,
                                verticalAlignment = Alignment.CenterVertically,
                                userScrollEnabled = settled,
                                modifier = Modifier.fillMaxSize().graphicsLayer {
                                    alpha = if (morph.active) 0f else 1f
                                },
                            ) { page ->
                                val lockScreen = latestCarousel.value.getOrNull(page) ?: return@HorizontalPager
                                val isCurrent = page == pager.currentPage
                                val isLive = page == pager.settledPage
                                var dragY by remember(lockScreen.id) { mutableFloatStateOf(0f) }
                                var armed by remember(lockScreen.id) { mutableStateOf(false) }
                                var saveArmed by remember(lockScreen.id) { mutableStateOf(false) }
                                val lift = remember(lockScreen.id) { Animatable(0f) }
                                val awaitingConfirm = pendingDelete?.id == lockScreen.id
                                val removing = removingId == lockScreen.id

                                LaunchedEffect(awaitingConfirm, removing) {
                                    if (removing) {
                                        lift.animateTo(-fullHeight, spring)
                                        onDelete(lockScreen)
                                        removingId = null
                                    } else if (!awaitingConfirm && lift.value != 0f) {
                                        dragY = 0f
                                        armed = false
                                        saveArmed = false
                                        lift.animateTo(0f, spring)
                                    }
                                }
                                LaunchedEffect(isLive) {
                                    if (!isLive && !awaitingConfirm && lift.value != 0f) {
                                        dragY = 0f
                                        armed = false
                                        saveArmed = false
                                        lift.animateTo(0f, spring)
                                    }
                                }

                                fun pageOffset() =
                                    (pager.currentPage - page) + pager.currentPageOffsetFraction
                                fun selection() = 1f - min(1f, abs(pageOffset()))
                                fun reveal() = (-lift.value / deleteThreshold).coerceIn(0f, 1f)
                                fun saveReveal() = (lift.value / saveThreshold).coerceIn(0f, 1f)
                                fun select() {
                                    if (interactive()) scope.launch { pager.animateScrollToPage(page) }
                                }

                                val label = lockScreenTitle(lockScreen)
                                val deleteLabel = stringResource(R.string.gallery_delete)
                                val saveLabel = stringResource(R.string.gallery_save_preset)
                                val outlineColor = MaterialTheme.colorScheme.primary

                                Box(Modifier.width(pageWidth).fillMaxHeight(),
                                    contentAlignment = Alignment.Center) {
                                    if (isLive) {
                                        Box(Modifier.size(cardWidth, cardHeight)) {
                                            SwipeHint(
                                                icon = Icons.Rounded.Delete,
                                                destructive = true,
                                                reveal = ::reveal,
                                                armed = armed,
                                                modifier = Modifier.align(Alignment.BottomCenter)
                                                    .padding(bottom = 20.dp),
                                            )
                                            if (canTransfer) SwipeHint(
                                                icon = Icons.Rounded.SaveAlt,
                                                destructive = false,
                                                reveal = ::saveReveal,
                                                armed = saveArmed,
                                                modifier = Modifier.align(Alignment.TopCenter)
                                                    .padding(top = 20.dp),
                                            )
                                        }
                                    }
                                    Box(
                                        Modifier
                                            .graphicsLayer {
                                                val offset = pageOffset()
                                                val distance = min(1f, abs(offset))
                                                val side = 1f - (1f - SideCardScale) * distance
                                                val lifted = 1f - 0.06f * maxOf(reveal(), saveReveal())
                                                scaleX = side * lifted
                                                scaleY = side * lifted
                                                translationX = offset.coerceIn(-1f, 1f) *
                                                    (1f - side) * size.width / 2f
                                                translationY = lift.value
                                                alpha = (1f + lift.value / (fullHeight * 0.55f))
                                                    .coerceIn(0f, 1f)
                                            }
                                            .drawBehind {
                                                val strength = selection() * chrome() * morph.chrome.value
                                                if (strength <= 0f) return@drawBehind
                                                val stroke = OutlineWidth.toPx()
                                                drawRoundRect(
                                                    color = outlineColor,
                                                    topLeft = Offset(stroke / 2f, stroke / 2f),
                                                    size = Size(size.width - stroke, size.height - stroke),
                                                    cornerRadius = CornerRadius((CardCorner + CardFrame).toPx()),
                                                    style = Stroke(stroke),
                                                    alpha = strength,
                                                )
                                            }
                                            .padding(CardFrame),
                                    ) {
                                        Box(Modifier.graphicsLayer {
                                            alpha = if (isCurrent && transitioning) 0f
                                            else if (isCurrent) 1f else chrome()
                                        }) {
                                            if (isLive) {
                                                val layer = rememberGraphicsLayer().apply {
                                                    compositingStrategy = CompositingStrategy.Offscreen
                                                }
                                                LockScreenCard(
                                                    wallpaper = lockScreen.wallpaper,
                                                    clock = lockScreen.dynamicClock?.takeIf { it.enabled }?.large
                                                        ?: lockScreen.clock,
                                                    dynamicClock = lockScreen.dynamicClock?.enabled == true,
                                                    extraInfo = lockScreen.extraInfo,
                                                    depthSubject = lockScreen.depthSubject,
                                                    presetSettings = lockScreen.settings,
                                                    live = true,
                                                    fixedTime = false,
                                                    corner = CardCorner,
                                                    modifier = Modifier
                                                        .size(cardWidth, cardHeight)
                                                        .recordInto(layer)
                                                        .semantics(mergeDescendants = true) {
                                                            contentDescription = label
                                                            customActions = listOfNotNull(
                                                                CustomAccessibilityAction(deleteLabel) {
                                                                    if (interactive()) {
                                                                        pendingDelete = lockScreen
                                                                        true
                                                                    } else false
                                                                },
                                                                if (canTransfer) CustomAccessibilityAction(saveLabel) {
                                                                    if (interactive()) {
                                                                        transfer.save(lockScreen)
                                                                        true
                                                                    } else false
                                                                } else null)
                                                        }
                                                        .onGloballyPositioned {
                                                            if (dragY == 0f && lift.value == 0f) {
                                                                cardAnchor.coordinates = it
                                                                cardBounds = it.boundsInRoot()
                                                            }
                                                        }
                                                        .pointerInput(lockScreen.id, deleteThreshold, canTransfer) {
                                                            var allowed = false
                                                            fun settleBack() {
                                                                dragY = 0f
                                                                armed = false
                                                                saveArmed = false
                                                                scope.launch { lift.animateTo(0f, spring) }
                                                            }
                                                            detectVerticalDragGestures(
                                                                onDragStart = { allowed = interactive() },
                                                                onDragEnd = {
                                                                    if (!allowed) {
                                                                        Unit
                                                                    } else if (dragY <= -deleteThreshold) {
                                                                        pendingDelete = lockScreen
                                                                        scope.launch {
                                                                            lift.animateTo(-deleteThreshold, spring)
                                                                        }
                                                                    } else if (canTransfer && dragY >= saveThreshold) {
                                                                        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                                                        transfer.save(lockScreen)
                                                                        settleBack()
                                                                    } else settleBack()
                                                                },
                                                                onDragCancel = { if (allowed) settleBack() },
                                                            ) { change, dy ->
                                                                if (allowed) {
                                                                    change.consume()
                                                                    dragY = (dragY + dy).let {
                                                                        if (canTransfer) it else it.coerceAtMost(0f)
                                                                    }
                                                                    val threshold = if (dragY < 0f) deleteThreshold else saveThreshold
                                                                    val travel = abs(dragY)
                                                                    val shownTravel = if (travel <= threshold) travel
                                                                        else threshold + (travel - threshold) * 0.35f
                                                                    val nowArmed = travel >= threshold && dragY < 0f
                                                                    val nowSaveArmed = travel >= threshold && dragY > 0f
                                                                    if (nowArmed != armed || nowSaveArmed != saveArmed) {
                                                                        armed = nowArmed
                                                                        saveArmed = nowSaveArmed
                                                                        haptic.performHapticFeedback(
                                                                            HapticFeedbackType.TextHandleMove)
                                                                    }
                                                                    scope.launch {
                                                                        lift.snapTo(if (dragY < 0f) -shownTravel else shownTravel)
                                                                    }
                                                                }
                                                            }
                                                        },
                                                    onClick = {
                                                        when {
                                                            !interactive() -> Unit
                                                            !isCurrent -> select()
                                                            else -> zoomOut(lockScreen, onApply)
                                                        }
                                                    },
                                                )
                                                CaptureThumbnail(lockScreen, layer)
                                                ThumbnailCover(lockScreen, CardCorner, Modifier.size(cardWidth, cardHeight))
                                            } else {
                                                LockScreenThumbnail(
                                                    lockScreen = lockScreen,
                                                    corner = CardCorner,
                                                    modifier = Modifier
                                                        .size(cardWidth, cardHeight)
                                                        .semantics(mergeDescendants = true) {
                                                            contentDescription = label
                                                        }
                                                        .clickable(onClick = ::select),
                                                )
                                            }
                                            CardActions(
                                                onCustomise = {
                                                    if (isLive && isCurrent) zoomOut(lockScreen, onCustomise)
                                                    else select()
                                                },
                                                onClock = {
                                                    if (isLive && isCurrent && interactive()) onClock(lockScreen)
                                                    else select()
                                                },
                                                modifier = Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .padding(bottom = 16.dp)
                                                    .graphicsLayer {
                                                        alpha = selection() * chrome() * morph.chrome.value *
                                                            (1f - maxOf(reveal(), saveReveal()))
                                                    },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        if (carousel.isNotEmpty()) PageDots(
                            count = carousel.size,
                            currentPage = { pager.currentPage },
                            modifier = Modifier.padding(vertical = 12.dp).then(chromeLayer),
                        )
                    }
                }
                AnimatedVisibility(
                    visible = !editing,
                    enter = expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec(), clip = false) +
                        slideInVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) { it } +
                        fadeIn(effects),
                    exit = shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec(), clip = false) +
                        slideOutVertically(MaterialTheme.motionScheme.fastSpatialSpec()) { it } +
                        fadeOut(fastEffects),
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) {
                    NewLockScreenPeek(
                        width = peekWidth,
                        onAdd = { if (settled) onAdd() },
                        modifier = chromeLayer,
                    )
                }
            }

            if (preloaded && settled && !editing) {
                ThumbnailWarmer(
                    lockScreens = lockScreens,
                    width = warmWidth,
                    aspect = aspect,
                    idle = { !pager.isScrollInProgress && !morph.active },
                    offscreenX = fullWidth.toInt() * 2,
                )
            }

            ZoomingCard(
                progress = { zoom.value },
                bounds = { cardBounds },
                moving = { if (transitioning) zooming ?: carousel.getOrNull(pager.currentPage) else null },
                fullWidth = fullWidth,
                fullHeight = fullHeight,
            )
        }
    }

    LockScreenTransferDialogs(transfer)

    renaming?.let { target ->
        RenameDialog(
            lockScreen = target,
            onDismiss = { renaming = null },
            onConfirm = { name ->
                renaming = null
                val index = draft.indexOfFirst { it.id == target.id }
                if (editing && index >= 0) draft[index] = draft[index].copy(name = name)
            },
        )
    }

    pendingDelete?.let { target ->
        DeleteConfirmation(
            lockScreen = target,
            aspect = aspect,
            onDismiss = { pendingDelete = null },
            onConfirm = {
                pendingDelete = null
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                if (editing) {
                    draft.removeAll { it.id == target.id }
                    draftHidden = draftHidden - target.id
                    val stillCurrent = currentId?.takeUnless { it == target.id }
                    if (draft.none { it.id !in draftHidden || it.id == stillCurrent }) {
                        draftHidden = emptySet()
                    }
                    onDelete(target)
                } else {
                    removingId = target.id
                }
            },
        )
    }
}

@Composable
private fun ZoomingCard(
    progress: () -> Float,
    bounds: () -> Rect?,
    moving: () -> LockScreen?,
    fullWidth: Float,
    fullHeight: Float,
) {
    val t = progress().coerceIn(0f, 1f)
    val lockScreen = moving()
    if (lockScreen != null) {
        val card = bounds() ?: Rect(0f, 0f, fullWidth, fullHeight)
        val left = card.left * (1 - t)
        val top = card.top * (1 - t)
        val width = card.width + (fullWidth - card.width) * t
        val height = card.height + (fullHeight - card.height) * t
        val density = LocalDensity.current
        LockScreenCard(
            wallpaper = lockScreen.wallpaper,
            clock = lockScreen.dynamicClock?.takeIf { it.enabled }?.large ?: lockScreen.clock,
            dynamicClock = lockScreen.dynamicClock?.enabled == true,
            extraInfo = lockScreen.extraInfo,
            depthSubject = lockScreen.depthSubject,
            presetSettings = lockScreen.settings,
            live = true,
            fixedTime = false,
            corner = CardCorner * (1 - t),
            modifier = Modifier
                .offset { IntOffset(left.toInt(), top.toInt()) }
                .size(with(density) { width.toDp() }, with(density) { height.toDp() }),
        )
    }
}

@Composable
private fun ThumbnailWarmer(
    lockScreens: List<LockScreen>,
    width: androidx.compose.ui.unit.Dp,
    aspect: Float,
    idle: () -> Boolean,
    offscreenX: Int,
) {
    val minute = currentMinute()
    val widthPx = with(LocalDensity.current) { width.roundToPx() }
    var round by remember { mutableIntStateOf(0) }
    val attempted = remember(minute) { mutableSetOf<LockScreen>() }
    val next = remember(lockScreens, minute, round) {
        lockScreens.firstOrNull {
            it !in attempted && !LockScreenThumbnails.has(it, minute, widthPx)
        }
    }
    val isIdle = idle()
    var ready by remember { mutableStateOf(false) }
    LaunchedEffect(isIdle) {
        ready = false
        if (isIdle) {
            delay(WARM_START_DELAY_MS)
            ready = true
        }
    }
    if (next != null && ready) {
        key(next) {
            LockScreenThumbnail(
                lockScreen = next,
                corner = CardCorner,
                modifier = Modifier
                    .offset { IntOffset(offscreenX, 0) }
                    .size(width, width / aspect),
                onAttempted = {
                    attempted += next
                    round++
                },
            )
        }
    }
}

@Composable
private fun SwitcherTopBar(
    editing: Boolean,
    canEdit: Boolean,
    canApply: Boolean,
    canImport: Boolean,
    modifier: Modifier,
    onExit: () -> Unit,
    onImport: () -> Unit,
    onExplore: () -> Unit,
    onEdit: () -> Unit,
    onApply: () -> Unit,
    onCancel: () -> Unit,
    onDone: () -> Unit,
) {
    val effects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val configuration = LocalConfiguration.current
    val compact = canImport &&
        configuration.screenWidthDp < TopBarFixedWidth + TopBarLabelWidth * configuration.fontScale
    Row(
        modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnimatedContent(
            targetState = editing,
            transitionSpec = {
                (fadeIn(effects) + scaleIn(spatial, initialScale = 0.85f)) togetherWith
                    (fadeOut(effects) + scaleOut(spatial, targetScale = 0.85f))
            },
            label = "top_bar_start",
        ) { edit ->
            if (edit) PillButton(stringResource(R.string.gallery_cancel), onCancel, primary = false)
            else PillButton(stringResource(R.string.gallery_exit), onExit, primary = false)
        }
        Spacer(Modifier.weight(1f))
        AnimatedVisibility(
            visible = !editing && canImport,
            enter = fadeIn(effects) + scaleIn(spatial, initialScale = 0.85f),
            exit = fadeOut(effects) + scaleOut(spatial, targetScale = 0.85f),
        ) {
            Row {
                FilledTonalIconButton(
                    onClick = onExplore,
                    shapes = IconButtonDefaults.shapes(),
                    modifier = Modifier.padding(end = 8.dp).size(40.dp),
                ) {
                    Icon(Icons.Rounded.Explore, stringResource(R.string.shared_open), Modifier.size(20.dp))
                }
                FilledTonalIconButton(
                    onClick = onImport,
                    shapes = IconButtonDefaults.shapes(),
                    modifier = Modifier.padding(end = 8.dp).size(40.dp),
                ) {
                    Icon(Icons.Rounded.FolderOpen, stringResource(R.string.gallery_import_preset), Modifier.size(20.dp))
                }
            }
        }
        AnimatedVisibility(
            visible = !editing && canEdit,
            enter = fadeIn(effects) + scaleIn(spatial, initialScale = 0.85f),
            exit = fadeOut(effects) + scaleOut(spatial, targetScale = 0.85f),
        ) {
            if (compact) {
                FilledTonalIconButton(
                    onClick = onEdit,
                    shapes = IconButtonDefaults.shapes(),
                    modifier = Modifier.padding(end = 8.dp).size(40.dp),
                ) {
                    Icon(Icons.Rounded.Edit, stringResource(R.string.gallery_edit), Modifier.size(20.dp))
                }
            } else {
                PillButton(stringResource(R.string.gallery_edit), onEdit, primary = false,
                    icon = Icons.Rounded.Edit, modifier = Modifier.padding(end = 8.dp))
            }
        }
        AnimatedContent(
            targetState = editing,
            transitionSpec = {
                (fadeIn(effects) + scaleIn(spatial, initialScale = 0.85f)) togetherWith
                    (fadeOut(effects) + scaleOut(spatial, targetScale = 0.85f))
            },
            label = "top_bar_end",
        ) { edit ->
            when {
                edit -> PillButton(stringResource(R.string.gallery_done), onDone, primary = true,
                    icon = Icons.Rounded.Check)
                canApply -> PillButton(stringResource(R.string.gallery_apply), onApply, primary = true)
                else -> Spacer(Modifier.height(40.dp))
            }
        }
    }
}

@Composable
private fun PillButton(
    label: String,
    onClick: () -> Unit,
    primary: Boolean,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    val padding = PaddingValues(start = if (icon != null) 14.dp else 20.dp, end = 20.dp,
        top = 8.dp, bottom = 8.dp)
    val content: @Composable RowScope.() -> Unit = {
        if (icon != null) {
            Icon(icon, null, Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
    if (primary) {
        Button(onClick, shapes = ButtonDefaults.shapes(), modifier = modifier.heightIn(min = 40.dp),
            contentPadding = padding, content = content)
    } else {
        FilledTonalButton(onClick, shapes = ButtonDefaults.shapes(),
            modifier = modifier.heightIn(min = 40.dp), contentPadding = padding, content = content)
    }
}

@Composable
private fun CarouselTitle(shown: () -> LockScreen?, currentId: String?, canSave: Boolean, modifier: Modifier) {
    val lockScreen = shown()
    val isApplied = lockScreen != null && lockScreen.id == currentId
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.fastSpatialSpec<IntOffset>()
    val scale = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    Column(
        modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AnimatedContent(
            targetState = lockScreen?.let { lockScreenTitle(it) },
            transitionSpec = {
                (fadeIn(effects) + slideInVertically(spatial) { it / 2 }) togetherWith
                    (fadeOut(effects) + slideOutVertically(spatial) { -it / 2 }) using
                    SizeTransform(clip = false)
            },
            label = "carousel_title",
        ) { title ->
            Text(
                title ?: stringResource(R.string.gallery_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
        }
        Box(Modifier.height(32.dp).padding(top = 6.dp), contentAlignment = Alignment.Center) {
            AnimatedContent(
                targetState = isApplied,
                transitionSpec = {
                    (fadeIn(effects) + scaleIn(scale, initialScale = 0.85f)) togetherWith
                        (fadeOut(effects) + scaleOut(scale, targetScale = 0.85f))
                },
                label = "carousel_status",
            ) { applied ->
                if (applied) {
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                        Row(
                            Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Rounded.Check, null, Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSecondaryContainer)
                            Text(stringResource(R.string.gallery_active),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                    }
                } else if (lockScreen != null) {
                    Text(stringResource(if (canSave) R.string.gallery_swipe_hint_save else R.string.gallery_swipe_hint),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 24.dp))
                }
            }
        }
    }
}

@Composable
private fun CardActions(onCustomise: () -> Unit, onClock: () -> Unit, modifier: Modifier) {
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilledTonalButton(
            onClick = onCustomise,
            shapes = ButtonDefaults.shapes(),
            contentPadding = PaddingValues(start = 14.dp, end = 18.dp, top = 6.dp, bottom = 6.dp),
            modifier = Modifier.heightIn(min = 40.dp),
        ) {
            Icon(Icons.Rounded.Edit, null, Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.gallery_customise),
                style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
        FilledTonalIconButton(
            onClick = onClock,
            shapes = IconButtonDefaults.shapes(),
            modifier = Modifier.size(40.dp),
        ) {
            Icon(Icons.Rounded.Schedule, stringResource(R.string.gallery_clock), Modifier.size(20.dp))
        }
    }
}

@Composable
private fun SwipeHint(icon: ImageVector, destructive: Boolean, reveal: () -> Float, armed: Boolean,
        modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val colorSpec = MaterialTheme.motionScheme.fastEffectsSpec<androidx.compose.ui.graphics.Color>()
    val container by animateColorAsState(when {
        destructive -> if (armed) colors.error else colors.errorContainer
        else -> if (armed) colors.primary else colors.primaryContainer
    }, colorSpec, label = "swipe_hint_container")
    val content by animateColorAsState(when {
        destructive -> if (armed) colors.onError else colors.onErrorContainer
        else -> if (armed) colors.onPrimary else colors.onPrimaryContainer
    }, colorSpec, label = "swipe_hint_content")
    val pop by animateFloatAsState(if (armed) 1.15f else 1f,
        MaterialTheme.motionScheme.fastSpatialSpec(), label = "swipe_hint_pop")
    Box(
        modifier
            .size(56.dp)
            .graphicsLayer {
                val r = reveal()
                alpha = r
                val s = (0.6f + 0.4f * r) * pop
                scaleX = s
                scaleY = s
            }
            .background(container, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, Modifier.size(26.dp), tint = content)
    }
}

@Composable
private fun PageDots(count: Int, currentPage: () -> Int, modifier: Modifier) {
    val page = currentPage()
    val spring = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val colorSpec = MaterialTheme.motionScheme.fastEffectsSpec<androidx.compose.ui.graphics.Color>()
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically) {
        val first = (page - 3).coerceIn(0, (count - 7).coerceAtLeast(0))
        repeat(minOf(count, 7)) { index ->
            val selected = first + index == page
            val width by animateFloatAsState(if (selected) 24f else 6f,
                animationSpec = spring, label = "page_indicator")
            val dotColor by animateColorAsState(
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant,
                animationSpec = colorSpec,
                label = "page_indicator_color",
            )
            Box(Modifier.width(width.dp).height(6.dp).clip(CircleShape).background(dotColor))
        }
        Text(stringResource(R.string.gallery_page_position, page + 1, count),
            Modifier.padding(start = 8.dp), style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun NewLockScreenPeek(width: androidx.compose.ui.unit.Dp, onAdd: () -> Unit,
        modifier: Modifier) {
    val density = LocalDensity.current
    val threshold = with(density) { 56.dp.toPx() }
    val overflow = 96.dp
    val overflowPx = with(density) { overflow.roundToPx() }
    val currentOnAdd by rememberUpdatedState(onAdd)
    var pull by remember { mutableFloatStateOf(0f) }
    val shownPull by animateFloatAsState(pull,
        MaterialTheme.motionScheme.fastSpatialSpec(), label = "peek_pull")
    Surface(
        onClick = onAdd,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 2.dp,
        modifier = modifier
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                layout(placeable.width, (placeable.height - overflowPx).coerceAtLeast(0)) {
                    placeable.place(0, 0)
                }
            }
            .graphicsLayer { translationY = shownPull }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        if (pull <= -threshold) currentOnAdd()
                        pull = 0f
                    },
                    onDragCancel = { pull = 0f },
                ) { change, dy ->
                    change.consume()
                    pull = (pull + dy).coerceIn(-threshold * 1.4f, 0f)
                }
            }
            .width(width),
    ) {
        Column(
            Modifier.padding(top = 10.dp)
                .padding(bottom = WindowInsets.navigationBars.asPaddingValues()
                    .calculateBottomPadding() + 16.dp + overflow),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.width(32.dp).height(4.dp).clip(CircleShape)
                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)))
            Row(
                Modifier.fillMaxWidth().padding(top = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            ) {
                Icon(Icons.Rounded.Add, null, Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.primary)
                Text(stringResource(R.string.gallery_new_lock_screen),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun EmptySwitcher(modifier: Modifier) {
    Column(modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(96.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Wallpaper, null, Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
        Text(stringResource(R.string.gallery_empty_title), Modifier.padding(top = 24.dp),
            style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface)
        Text(stringResource(R.string.gallery_empty_summary), Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun EditGrid(
    draft: SnapshotStateList<LockScreen>,
    hidden: Set<String>,
    currentId: String?,
    aspect: Float,
    onToggleHidden: (LockScreen) -> Unit,
    onDelete: (LockScreen) -> Unit,
    onRename: (LockScreen) -> Unit,
    modifier: Modifier,
) {
    val grid = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragOrigin by remember { mutableStateOf(Offset.Zero) }
    var dragDelta by remember { mutableStateOf(Offset.Zero) }
    var moving by remember { mutableStateOf(false) }
    var grip by remember { mutableStateOf(Offset.Zero) }
    var settlingId by remember { mutableStateOf<String?>(null) }
    val settle = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val settleSpec = MaterialTheme.motionScheme.fastSpatialSpec<Offset>()
    var autoScroll by remember { mutableFloatStateOf(0f) }
    val edgeZone = with(LocalDensity.current) { 72.dp.toPx() }
    val maxScrollSpeed = with(LocalDensity.current) { 16.dp.toPx() }
    val gridLayout = remember { CardAnchor() }
    val itemLayouts = remember { mutableMapOf<String, LayoutCoordinates>() }
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) { appear.animateTo(1f, tween(560, easing = LinearEasing)) }
    val visibleCount = draft.count { it.id !in hidden || it.id == currentId }

    fun startDrag(start: Offset) {
        val coordinates = gridLayout.coordinates?.takeIf { it.isAttached } ?: return
        val point = coordinates.localToRoot(start)
        val (id, layout) = itemLayouts.entries.firstOrNull { (_, layout) ->
            layout.isAttached && layout.boundsInRoot().contains(point)
        } ?: return
        val item = grid.layoutInfo.visibleItemsInfo.firstOrNull { it.key == id } ?: return
        draggingId = id
        dragOrigin = Offset(item.offset.x.toFloat(), item.offset.y.toFloat())
        dragDelta = Offset.Zero
        grip = layout.localPositionOf(coordinates, start)
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    fun LazyGridItemInfo.contains(point: Offset) =
        point.x >= offset.x && point.x <= offset.x + size.width &&
            point.y >= offset.y && point.y <= offset.y + size.height

    fun draggedOffset(): Offset {
        val item = grid.layoutInfo.visibleItemsInfo.firstOrNull { it.key == draggingId }
            ?: return Offset.Zero
        return dragOrigin + dragDelta - Offset(item.offset.x.toFloat(), item.offset.y.toFloat())
    }

    fun move(from: Int, to: Int) {
        if (from == to || from !in draft.indices || to !in draft.indices) return
        draft.add(to, draft.removeAt(from))
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun endDrag() {
        val id = draggingId
        val released = draggedOffset()
        draggingId = null
        dragDelta = Offset.Zero
        autoScroll = 0f
        if (id == null) return
        settlingId = id
        scope.launch {
            try {
                settle.snapTo(released)
                settle.animateTo(Offset.Zero, settleSpec)
            } finally {
                if (settlingId == id) settlingId = null
            }
        }
    }

    fun followDrag() {
        val id = draggingId ?: return
        if (moving) return
        val info = grid.layoutInfo
        val items = info.visibleItemsInfo
        val item = items.firstOrNull { it.key == id } ?: return
        val finger = dragOrigin.y + grip.y + dragDelta.y
        val top = info.viewportStartOffset + edgeZone
        val bottom = info.viewportEndOffset - edgeZone
        autoScroll = when {
            finger < top -> -maxScrollSpeed * ((top - finger) / edgeZone).coerceIn(0f, 1f)
            finger > bottom -> maxScrollSpeed * ((finger - bottom) / edgeZone).coerceIn(0f, 1f)
            else -> 0f
        }
        val center = dragOrigin + dragDelta + Offset(item.size.width / 2f, item.size.height / 2f)
        val target = items.firstOrNull { it.key != id && it.contains(center) } ?: return
        val from = draft.indexOfFirst { it.id == id }
        val to = draft.indexOfFirst { it.id == target.key }
        val first = grid.firstVisibleItemIndex
        if (from == first || to == first) {
            moving = true
            scope.launch {
                try {
                    grid.scrollToItem(first, grid.firstVisibleItemScrollOffset)
                    move(from, to)
                } finally {
                    moving = false
                }
            }
        } else {
            move(from, to)
        }
    }

    LaunchedEffect(draggingId) {
        if (draggingId == null) return@LaunchedEffect
        while (true) {
            withFrameNanos { }
            val speed = autoScroll
            if (speed != 0f && !moving) {
                grid.scrollBy(speed)
                followDrag()
            }
        }
    }

    val thumbnailIdle = remember { { !grid.isScrollInProgress && draggingId == null } }
    CompositionLocalProvider(LocalThumbnailIdle provides thumbnailIdle) {
        Column(modifier) {
            Text(stringResource(R.string.gallery_edit_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(top = 8.dp))
            Text(stringResource(R.string.gallery_edit_summary),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 8.dp))
            LazyVerticalGrid(
                columns = GridCells.Adaptive(104.dp),
                state = grid,
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .onGloballyPositioned { gridLayout.coordinates = it }
                    .pointerInput(Unit) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = ::startDrag,
                            onDragEnd = ::endDrag,
                            onDragCancel = ::endDrag,
                        ) { change, amount ->
                            if (draggingId == null) return@detectDragGesturesAfterLongPress
                            change.consume()
                            dragDelta += amount
                            followDrag()
                        }
                    },
            ) {
                itemsIndexed(draft, key = { _, lockScreen -> lockScreen.id }) { index, lockScreen ->
                    val dragging = lockScreen.id == draggingId
                    val isHidden = lockScreen.id in hidden && lockScreen.id != currentId
                    val isCurrent = lockScreen.id == currentId
                    DisposableEffect(lockScreen.id) {
                        onDispose { itemLayouts.remove(lockScreen.id) }
                    }
                    val tracked = Modifier.onGloballyPositioned { itemLayouts[lockScreen.id] = it }
                    val settling = lockScreen.id == settlingId
                    val placement = tracked.then(
                        if (dragging || settling) {
                            Modifier.zIndex(1f).graphicsLayer {
                                val offset = if (dragging) draggedOffset() else settle.value
                                translationX = offset.x
                                translationY = offset.y
                            }
                        } else {
                            Modifier.animateItem()
                        }
                    )
                    EditCard(
                        lockScreen = lockScreen,
                        aspect = aspect,
                        isHidden = isHidden,
                        isCurrent = isCurrent,
                        canToggle = isHidden || (!isCurrent && visibleCount > 1),
                        dragging = dragging,
                        appear = {
                            val step = 0.07f
                            val slot = min(index, 8)
                            val local = (appear.value * (1f + step * 8) - step * slot)
                                .coerceIn(0f, 1f)
                            FastOutSlowInEasing.transform(local)
                        },
                        onToggleHidden = { onToggleHidden(lockScreen) },
                        onDelete = { onDelete(lockScreen) },
                        onRename = { onRename(lockScreen) },
                        onMoveEarlier = if (index > 0) {{ move(index, index - 1) }} else null,
                        onMoveLater = if (index < draft.lastIndex) {{ move(index, index + 1) }} else null,
                        modifier = placement,
                    )
                }
            }
        }
    }
}

@Composable
private fun EditCard(
    lockScreen: LockScreen,
    aspect: Float,
    isHidden: Boolean,
    isCurrent: Boolean,
    canToggle: Boolean,
    dragging: Boolean,
    appear: () -> Float,
    onToggleHidden: () -> Unit,
    onDelete: () -> Unit,
    onRename: () -> Unit,
    onMoveEarlier: (() -> Unit)?,
    onMoveLater: (() -> Unit)?,
    modifier: Modifier,
) {
    val label = lockScreenTitle(lockScreen)
    val renameLabel = stringResource(R.string.gallery_rename)
    val hiddenLabel = stringResource(R.string.gallery_hidden)
    val deleteLabel = stringResource(R.string.gallery_delete)
    val earlierLabel = stringResource(R.string.gallery_move_earlier)
    val laterLabel = stringResource(R.string.gallery_move_later)
    val cardAlpha by animateFloatAsState(if (isHidden) 0.4f else 1f,
        MaterialTheme.motionScheme.defaultEffectsSpec(), label = "edit_card_alpha")
    val lift by animateFloatAsState(if (dragging) 1f else 0f,
        MaterialTheme.motionScheme.fastSpatialSpec(), label = "edit_card_lift")
    val cardShape = RoundedCornerShape(20.dp)
    Column(
        modifier
            .graphicsLayer {
                val a = appear()
                val s = 0.86f + 0.14f * a + 0.06f * lift
                scaleX = s
                scaleY = s
                alpha = a
            }
            .semantics {
                customActions = listOfNotNull(
                    onMoveEarlier?.let { CustomAccessibilityAction(earlierLabel) { it(); true } },
                    onMoveLater?.let { CustomAccessibilityAction(laterLabel) { it(); true } },
                    CustomAccessibilityAction(renameLabel) { onRename(); true },
                    CustomAccessibilityAction(deleteLabel) { onDelete(); true },
                )
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box {
            LockScreenThumbnail(
                lockScreen = lockScreen,
                corner = 20.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(aspect)
                    .graphicsLayer {
                        shadowElevation = 12.dp.toPx() * lift
                        shape = cardShape
                        alpha = cardAlpha
                    }
                    .semantics { contentDescription = if (isHidden) "$label, $hiddenLabel" else label },
            )
            if (isCurrent) SelectionBadge(Modifier.align(Alignment.TopStart).padding(8.dp))
            FilledIconButton(
                onClick = onDelete,
                shapes = IconButtonDefaults.shapes(),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                ),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(32.dp)
                    .graphicsLayer {
                        val a = appear()
                        scaleX = a
                        scaleY = a
                    },
            ) {
                Icon(Icons.Rounded.Delete, deleteLabel, Modifier.size(18.dp))
            }
            FilledIconToggleButton(
                checked = !isHidden,
                onCheckedChange = { onToggleHidden() },
                enabled = canToggle,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(8.dp)
                    .size(36.dp)
                    .graphicsLayer {
                        val a = appear()
                        scaleX = a
                        scaleY = a
                    },
            ) {
                Icon(
                    if (isHidden) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    stringResource(if (isHidden) R.string.gallery_show_in_carousel
                        else R.string.gallery_hide_from_carousel),
                    Modifier.size(18.dp),
                )
            }
        }
        Row(
            Modifier
                .clip(CircleShape)
                .clickable(onClickLabel = renameLabel, onClick = onRename)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = if (isHidden) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            Icon(Icons.Rounded.Edit, null, Modifier.size(14.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun RenameDialog(lockScreen: LockScreen, onDismiss: () -> Unit, onConfirm: (String?) -> Unit) {
    val fallback = stringResource(wallpaperLabel(lockScreen.wallpaper))
    var text by rememberSaveable(lockScreen.id) { mutableStateOf(lockScreen.name.orEmpty()) }
    val focus = remember { FocusRequester() }
    fun confirm() = onConfirm(LockScreen.cleanName(text))
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        icon = { Icon(Icons.Rounded.Edit, null) },
        title = {
            Text(stringResource(R.string.gallery_rename_title),
                style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = LockScreen.limitName(it) },
                singleLine = true,
                placeholder = { Text(fallback, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                supportingText = { Text(stringResource(R.string.gallery_rename_summary)) },
                trailingIcon = if (text.isNotEmpty()) {
                    {
                        IconButton(onClick = { text = "" }) {
                            Icon(Icons.Rounded.Close, stringResource(R.string.gallery_rename_clear))
                        }
                    }
                } else null,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { confirm() }),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth().focusRequester(focus),
            )
            LaunchedEffect(focus) { focus.requestFocus() }
        },
        confirmButton = {
            Button(onClick = { confirm() }, shapes = ButtonDefaults.shapes()) {
                Text(stringResource(R.string.gallery_rename_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
                Text(stringResource(R.string.gallery_cancel))
            }
        },
    )
}

@Composable
private fun DeleteConfirmation(
    lockScreen: LockScreen,
    aspect: Float,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        icon = { Icon(Icons.Rounded.Delete, null) },
        title = {
            Text(stringResource(R.string.gallery_delete_confirm_title),
                style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        },
        text = {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)) {
                LockScreenThumbnail(
                    lockScreen = lockScreen,
                    corner = 14.dp,
                    modifier = Modifier.width(88.dp).aspectRatio(aspect),
                )
                Text(stringResource(R.string.gallery_delete_confirm_summary),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center)
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shapes = ButtonDefaults.shapes(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
            ) {
                Text(stringResource(R.string.gallery_delete_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
                Text(stringResource(R.string.gallery_cancel))
            }
        },
    )
}
