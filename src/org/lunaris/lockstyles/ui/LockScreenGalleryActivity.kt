@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package org.lunaris.lockstyles.ui

import android.Manifest
import android.app.KeyguardManager
import android.app.WallpaperManager
import android.content.ContentUris
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import android.view.ViewTreeObserver
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.lunaris.lockstyles.ClockStyle
import org.lunaris.lockstyles.CustomClocks
import org.lunaris.lockstyles.DepthSubject
import org.lunaris.lockstyles.DepthSubjects
import org.lunaris.clockmaker.DynamicClockSettings
import org.lunaris.lockstyles.DynamicClockConfiguration
import org.lunaris.lockstyles.DynamicClocks
import org.lunaris.lockstyles.GalleryApplier
import org.lunaris.lockstyles.GalleryStore
import org.lunaris.lockstyles.GalleryWallpaper
import org.lunaris.lockstyles.GalleryWallpaper.Kind
import org.lunaris.lockstyles.HomeClockLayout
import org.lunaris.lockstyles.LockScreen
import org.lunaris.lockstyles.R
import org.lunaris.lockstyles.SharedGallery
import org.lunaris.lockstyles.Shortcuts
import org.lunaris.lockstyles.StockClock
import org.lunaris.lockstyles.wantsDepth
import org.lunaris.lockstyles.settings.ExtraInfoSettings
import org.lunaris.lockstyles.settings.Keys
import org.lunaris.lockstyles.settings.PresetSettings
import org.lunaris.lockstyles.settings.ui.LockStylesTheme
import java.io.File

class LockScreenGalleryActivity : ComponentActivity() {

    private val shortcuts by lazy { Shortcuts(this) }
    private val keyguardManager by lazy {
        checkNotNull(getSystemService(KeyguardManager::class.java))
    }
    private var launchGeneration = 0
    private var launchRequest by mutableStateOf(LaunchRequest(false, false, false, 0))
    private var deviceLocked by mutableStateOf(false)
    private var initializing by mutableStateOf(true)
    private var firstPreviewComposed = false
    private var previewCache by mutableStateOf(GalleryPreviewCache())

    private data class LaunchRequest(
        val fromLockScreen: Boolean,
        val startInGallery: Boolean,
        val startInClock: Boolean,
        val generation: Int,
    )

    private sealed interface Screen {
        data class Wheel(
            val spin: Boolean = false,
            val expanded: Boolean = false,
            val focusId: String? = null,
        ) : Screen
        data class Switcher(val zoomIn: Boolean, val focusId: String? = null) : Screen
        data object Gallery : Screen
        data object Shared : Screen
        data class Customise(
            val lockScreen: LockScreen,
            val isNew: Boolean,
            val openClock: Boolean = false,
            val fromWheel: Boolean = false,
        ) : Screen {
            fun origin(): Screen = if (fromWheel) Wheel(expanded = true, focusId = lockScreen.id)
                else Switcher(zoomIn = true)
        }
    }

    private class PhotoPickTarget(
        val screen: Screen,
        val replaceWallpaper: ((GalleryWallpaper) -> Unit)?,
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, 0, 0)
        overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, android.R.anim.fade_in,
            android.R.anim.fade_out)
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        drawBehindSystemBars()
        launchRequest = requestFor(intent, 0)
        updateWindowForEntry()
        val store = GalleryStore.get(this)
        val generation = launchGeneration
        if (!launchRequest.startInGallery && !launchRequest.startInClock) {
            lifecycleScope.launch(Dispatchers.IO) { warmWheel(this@LockScreenGalleryActivity, store) }
        }
        val cache = previewCache
        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    applyMutex.withLock {
                        CustomClocks.refreshPreviewGeometry(this@LockScreenGalleryActivity)
                        adoptCurrentWallpaper(store)
                        store.syncCurrentSettings()
                        prepareGalleryPreview(this@LockScreenGalleryActivity, store, cache)
                    }
                }
            } finally {
                if (launchGeneration == generation) initializing = false
            }
        }
        if (launchRequest.fromLockScreen) deferInitialPreviewDraw()
        setContent {
            if (initializing) {
                LockStylesTheme { GalleryStartupProgress() }
                return@setContent
            }
            val request = launchRequest
            SideEffect { firstPreviewComposed = true }
            // A new singleTask intent must discard the previous editor immediately. In
            // particular, do not animate an old photo-backed editor into a locked entry.
            key(request.generation) {
                GalleryPreviewScope(previewCache) {
                LockStylesTheme {
                    var screen by remember {
                        val current = store.lockScreens.firstOrNull { it.id == store.currentId }
                        mutableStateOf<Screen>(
                            when {
                                request.startInClock && current != null ->
                                    Screen.Customise(current, isNew = false, openClock = true)
                                request.startInGallery -> Screen.Gallery
                                else -> Screen.Wheel(spin = true)
                            })
                    }
                var version by remember { mutableStateOf(0) }
                val morph = remember { CardMorph() }
                val shared = remember {
                    lazy { SharedGalleryState(SharedGallery.get(this@LockScreenGalleryActivity), lifecycleScope) }
                }
                val scope = rememberCoroutineScope()
                val allowPhotoPicking = !deviceLocked
                var importing by remember { mutableStateOf(false) }
                var wallpaperPicker by remember(screen) {
                    mutableStateOf<((GalleryWallpaper) -> Unit)?>(null)
                }
                var photoPickTarget by remember(screen) { mutableStateOf<PhotoPickTarget?>(null) }
                val draftPhotos = remember(screen) {
                    ((screen as? Screen.Customise)?.takeIf { it.isNew }
                        ?.lockScreen?.wallpaper?.photos ?: emptyList()).toMutableSet()
                }

                DisposableEffect(screen) {
                    onDispose {
                        val photos = draftPhotos.toList()
                        if (photos.isNotEmpty()) {
                            lifecycleScope.launch(NonCancellable + Dispatchers.IO) {
                                store.discardImportedPhotos(photos)
                            }
                        }
                    }
                }

                fun openWallpaper(wallpaper: GalleryWallpaper) {
                    if (importing || applying) return
                    if (screen != Screen.Gallery && wallpaperPicker == null) return
                    val replaceWallpaper = wallpaperPicker
                    fun open(importedWallpaper: GalleryWallpaper, imported: List<String> = emptyList()) {
                        if (replaceWallpaper != null) {
                            draftPhotos.addAll(imported)
                            replaceWallpaper(importedWallpaper)
                            wallpaperPicker = null
                        } else {
                            screen = Screen.Customise(newLockScreen(store, importedWallpaper), isNew = true)
                        }
                    }
                    val hasExternalPhoto = wallpaper.photos.any { it.startsWith("content:") }
                    if (!hasExternalPhoto) {
                        open(wallpaper)
                        return
                    }
                    if (!allowPhotoPicking || !canUsePrivatePhotos()) return
                    importing = true
                    scope.launch {
                        val imported = mutableListOf<String>()
                        var opened = false
                        try {
                            val photos = withContext(Dispatchers.IO) {
                                wallpaper.photos.map { path ->
                                    coroutineContext.ensureActive()
                                    if (path.startsWith("content:")) {
                                        val copy = store.importPhoto(Uri.parse(path))
                                            ?: return@withContext null
                                        imported += copy
                                        copy
                                    } else path
                                }
                            }
                            if (!canUsePrivatePhotos()) return@launch
                            if (photos == null) {
                                Toast.makeText(this@LockScreenGalleryActivity,
                                    R.string.gallery_import_failed, Toast.LENGTH_LONG).show()
                                return@launch
                            }
                            open(wallpaper.copy(photos = photos), imported)
                            opened = true
                        } finally {
                            if (!opened) {
                                withContext(NonCancellable + Dispatchers.IO) {
                                    store.discardImportedPhotos(imported)
                                }
                            }
                            importing = false
                        }
                    }
                }

                fun consumePhotoPick(): Boolean {
                    val target = photoPickTarget
                    photoPickTarget = null
                    return target != null && target.screen === screen &&
                        target.replaceWallpaper === wallpaperPicker &&
                        allowPhotoPicking && canUsePrivatePhotos()
                }

                val pickPhoto = rememberLauncherForActivityResult(OpenImageDocument) { uri ->
                    if (!consumePhotoPick() || uri == null) {
                        return@rememberLauncherForActivityResult
                    }
                    openWallpaper(GalleryWallpaper(Kind.PHOTO, photos = listOf(uri.toString())))
                }
                val pickKaleidoscope = rememberLauncherForActivityResult(OpenImageDocument) { uri ->
                    if (!consumePhotoPick() || uri == null) {
                        return@rememberLauncherForActivityResult
                    }
                    openWallpaper(GalleryWallpaper(Kind.KALEIDOSCOPE,
                        photos = listOf(uri.toString())))
                }
                val pickShuffle = rememberLauncherForActivityResult(OpenImageDocuments) { uris ->
                    if (!consumePhotoPick() || uris.isEmpty())
                        return@rememberLauncherForActivityResult
                    if (uris.size > MAX_SHUFFLE) {
                        Toast.makeText(this@LockScreenGalleryActivity,
                            getString(R.string.gallery_shuffle_limit, MAX_SHUFFLE),
                            Toast.LENGTH_LONG).show()
                    } else {
                        openWallpaper(GalleryWallpaper(Kind.SHUFFLE,
                            photos = uris.map { it.toString() }))
                    }
                }
                val requestPhotos = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()) { version++ }

                fun closeGallery() {
                    if (importing || applying) return
                    if (wallpaperPicker != null) wallpaperPicker = null
                    else if (request.startInGallery || request.fromLockScreen) finish()
                    else screen = Screen.Switcher(false)
                }

                @Composable
                fun WallpaperGallery(isReplacing: Boolean = false) {
                    val featured by produceState<List<Pair<String, Long>>>(emptyList(),
                        version, allowPhotoPicking) {
                        value = withContext(Dispatchers.IO) {
                            featuredPhotos(allowPhotoPicking)
                        }
                    }
                    GalleryScreen(
                        featured = if (allowPhotoPicking) featured else emptyList(),
                        hasPhotoAccess = allowPhotoPicking && hasPhotoAccess(),
                        allowPhotoPicking = allowPhotoPicking,
                        onRequestPhotoAccess = {
                            if (allowPhotoPicking && canUsePrivatePhotos()) {
                                requestPhotos.launch(Manifest.permission.READ_MEDIA_IMAGES)
                            }
                        },
                        onCancel = ::closeGallery,
                        onPick = ::openWallpaper,
                        onPickPhoto = {
                            if (allowPhotoPicking && canUsePrivatePhotos()) {
                                photoPickTarget = PhotoPickTarget(screen, wallpaperPicker)
                                pickPhoto.launch(arrayOf("image/*"))
                            }
                        },
                        onPickShuffle = {
                            if (allowPhotoPicking && canUsePrivatePhotos()) {
                                photoPickTarget = PhotoPickTarget(screen, wallpaperPicker)
                                pickShuffle.launch(arrayOf("image/*"))
                            }
                        },
                        onPickKaleidoscope = {
                            if (allowPhotoPicking && canUsePrivatePhotos()) {
                                photoPickTarget = PhotoPickTarget(screen, wallpaperPicker)
                                pickKaleidoscope.launch(arrayOf("image/*"))
                            }
                        },
                        isReplacing = isReplacing,
                    )
                }

                BackHandler {
                    if (importing || applying) return@BackHandler
                    if (wallpaperPicker != null) {
                        wallpaperPicker = null
                        return@BackHandler
                    }
                    when (val shown = screen) {
                        is Screen.Wheel -> finish()
                        is Screen.Switcher -> if (request.startInClock || store.lockScreens.isEmpty()) {
                            finish()
                        } else {
                            val focusId = morph.departureId?.invoke()
                            morph.start(morph.departure?.invoke())
                            screen = Screen.Wheel(focusId = focusId)
                        }
                        Screen.Gallery -> closeGallery()
                        Screen.Shared -> screen = Screen.Switcher(false)
                        is Screen.Customise -> screen = shown.origin()
                    }
                }

                val onWheel = screen is Screen.Wheel
                DisposableEffect(onWheel) {
                    val controller = androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)
                    val lightStatus = controller.isAppearanceLightStatusBars
                    val lightNavigation = controller.isAppearanceLightNavigationBars
                    if (onWheel) {
                        controller.isAppearanceLightStatusBars = false
                        controller.isAppearanceLightNavigationBars = false
                    }
                    onDispose {
                        if (onWheel) {
                            controller.isAppearanceLightStatusBars = lightStatus
                            controller.isAppearanceLightNavigationBars = lightNavigation
                        }
                    }
                }

                val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<androidx.compose.ui.unit.IntOffset>()
                val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
                val scale = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
                AnimatedContent(
                    targetState = screen,
                    transitionSpec = {
                        val from = initialState
                        val to = targetState
                        when {
                            from is Screen.Switcher && to is Screen.Customise ||
                                from is Screen.Customise && to is Screen.Switcher ||
                                from is Screen.Wheel && to is Screen.Customise ||
                                from is Screen.Customise && to is Screen.Wheel ->
                                EnterTransition.None togetherWith ExitTransition.None
                            from is Screen.Wheel && to is Screen.Switcher ||
                                from is Screen.Switcher && to is Screen.Wheel ->
                                fadeIn(effects) togetherWith fadeOut(effects)
                            to == Screen.Gallery || to == Screen.Shared ->
                                (slideInVertically(spatial) { it / 3 } +
                                    fadeIn(effects)) togetherWith fadeOut(effects)
                            (from == Screen.Gallery || from == Screen.Shared) && to is Screen.Switcher ->
                                fadeIn(effects) togetherWith
                                    (slideOutVertically(spatial) { it / 3 } +
                                        fadeOut(effects))
                            else -> (fadeIn(effects) + scaleIn(scale,
                                initialScale = 0.94f)) togetherWith fadeOut(effects)
                        }
                    },
                    label = "screen",
                ) { current ->
                    when (current) {
                        is Screen.Wheel -> WheelScreen(
                            store = store,
                            version = version,
                            spin = current.spin,
                            startExpanded = current.expanded,
                            focusId = current.focusId,
                            morph = morph,
                            onHome = { pose ->
                                if (!importing && !applying && screen == current) {
                                    morph.start(pose)
                                    screen = Screen.Switcher(zoomIn = false, focusId = pose?.focusId)
                                }
                            },
                            onApply = { lockScreen ->
                                apply(lockScreen, fromSwitcher = true,
                                    closeWhenApplied = request.fromLockScreen,
                                    onFinished = { version++ })
                            },
                            onCustomise = {
                                screen = Screen.Customise(it, isNew = false, fromWheel = true)
                            },
                        )
                        is Screen.Switcher -> SwitcherScreen(
                            store = store,
                            version = version,
                            zoomIn = current.zoomIn,
                            focusId = current.focusId,
                            morph = morph,
                            onApply = { lockScreen ->
                                apply(lockScreen, fromSwitcher = true,
                                    closeWhenApplied = request.fromLockScreen,
                                    onFinished = { version++ })
                            },
                            onCustomise = { screen = Screen.Customise(it, isNew = false) },
                            onAdd = { screen = Screen.Gallery },
                            onDelete = {
                                if (!applying) {
                                    store.delete(it.id)
                                    version++
                                    scope.launch(Dispatchers.IO) { store.pruneImportedPhotos() }
                                }
                            },
                            onClock = { lockScreen ->
                                screen = Screen.Customise(lockScreen, isNew = false, openClock = true)
                            },
                            onExit = { if (!importing && !applying) finish() },
                            onExplore = { if (!importing && !applying) screen = Screen.Shared },
                            canTransfer = !deviceLocked,
                        )
                        Screen.Gallery -> WallpaperGallery()
                        Screen.Shared -> SharedGalleryScreen(
                            state = shared.value,
                            canAdd = !deviceLocked,
                            onClose = { if (screen == current) screen = Screen.Switcher(false) },
                            onView = { id ->
                                if (screen == current) {
                                    version++
                                    screen = Screen.Switcher(false, focusId = id)
                                }
                            },
                        )
                        is Screen.Customise -> CustomiseScreen(
                            initial = current.lockScreen,
                            isNew = current.isNew,
                            isCurrent = !current.isNew && current.lockScreen.id == store.currentId,
                            openClock = current.openClock,
                            allowPhotoPicking = allowPhotoPicking,
                            shortcuts = shortcuts,
                            onCancel = {
                                screen = if (current.isNew) Screen.Gallery
                                else current.origin()
                            },
                            onChangeWallpaper = { onPick ->
                                if (!importing && !applying && screen == current) {
                                    wallpaperPicker = onPick
                                }
                            },
                            onDone = { lockScreen, tuning, depthSubjectCleared ->
                                val updateWallpaper = current.isNew ||
                                    lockScreen.id != store.currentId ||
                                    lockScreen.wallpaper != current.lockScreen.wallpaper ||
                                    lockScreen.home != current.lockScreen.home ||
                                    lockScreen.depthSubject != current.lockScreen.depthSubject ||
                                    depthSubjectCleared
                                val before = current.lockScreen.clock.copy(tuning = current.lockScreen.clock.tuning
                                    ?: CustomClocks.Tuning.load(this@LockScreenGalleryActivity))
                                val after = lockScreen.clock.copy(tuning = tuning)
                                val updateBaseClock = current.isNew || lockScreen.id != store.currentId || before != after
                                apply(lockScreen, tuning, updateWallpaper, updateBaseClock = updateBaseClock,
                                    closeWhenApplied = request.fromLockScreen,
                                    depthSubjectCleared = depthSubjectCleared) {
                                    version++
                                    screen = current.origin()
                                }
                            },
                        )
                    }
                }
                CardMorphOverlay(morph)
                if (wallpaperPicker != null) {
                    Dialog(onDismissRequest = ::closeGallery,
                        properties = DialogProperties(usePlatformDefaultWidth = false,
                            decorFitsSystemWindows = false)) {
                        WallpaperGallery(isReplacing = true)
                    }
                }
                if (importing || applying) {
                    GalleryProgress(if (importing) R.string.gallery_loading
                        else R.string.gallery_saving)
                }
            }
        }
    }
    }
    }

    override fun onStart() {
        super.onStart()
        refreshDeviceLocked()
    }

    override fun onResume() {
        super.onResume()
        refreshDeviceLocked()
        if (!initializing && !applying) lifecycleScope.launch(Dispatchers.IO) {
            applyMutex.withLock {
                CustomClocks.refreshPreviewGeometry(this@LockScreenGalleryActivity)
                GalleryStore.get(this@LockScreenGalleryActivity).syncCurrentSettings()
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        refreshDeviceLocked()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        launchRequest = requestFor(intent, ++launchGeneration)
        updateWindowForEntry()
        initializing = true
        previewCache = GalleryPreviewCache()
        val generation = launchGeneration
        val cache = previewCache
        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    applyMutex.withLock {
                        CustomClocks.refreshPreviewGeometry(this@LockScreenGalleryActivity)
                        val store = GalleryStore.get(this@LockScreenGalleryActivity)
                        store.syncCurrentSettings()
                        prepareGalleryPreview(this@LockScreenGalleryActivity, store, cache)
                    }
                }
            } finally {
                if (launchGeneration == generation) initializing = false
            }
        }
    }

    private fun requestFor(intent: Intent, generation: Int) = LaunchRequest(
        fromLockScreen = intent.action == ACTION_LOCK_SCREENS,
        startInGallery = intent.getBooleanExtra(EXTRA_GALLERY, false),
        startInClock = intent.action == ACTION_LOCK_SCREEN_CLOCK,
        generation = generation,
    )

    // Keep the first window buffer from being the loading screen during a cold
    // locked launch. WM can then hand off to the actual preview in one transition.
    // Bound the gate so a slow or failed preview never blocks window drawing indefinitely.
    private fun deferInitialPreviewDraw() {
        val decor = window.decorView
        val deadline = SystemClock.uptimeMillis() + 700L
        val listener = object : ViewTreeObserver.OnPreDrawListener {
            override fun onPreDraw(): Boolean {
                if (firstPreviewComposed || SystemClock.uptimeMillis() >= deadline ||
                    isFinishing || isDestroyed) {
                    if (decor.viewTreeObserver.isAlive) {
                        decor.viewTreeObserver.removeOnPreDrawListener(this)
                    }
                    return true
                }
                decor.postInvalidateOnAnimation()
                return false
            }
        }
        decor.viewTreeObserver.addOnPreDrawListener(listener)
    }

    private fun drawBehindSystemBars() {
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)
        window.attributes = window.attributes.apply {
            layoutInDisplayCutoutMode =
                android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
        }
        window.isStatusBarContrastEnforced = false
        window.isNavigationBarContrastEnforced = false
    }

    private fun updateWindowForEntry() {
        setShowWhenLocked(launchRequest.fromLockScreen)
        refreshDeviceLocked()
    }

    private fun refreshDeviceLocked() {
        deviceLocked = keyguardManager.isDeviceLocked
    }

    private fun canUsePrivatePhotos() = !keyguardManager.isDeviceLocked

    private fun newLockScreen(store: GalleryStore, wallpaper: GalleryWallpaper) =
        LockScreen(store.newId(), wallpaper, clock = ClockStyle(preset = 5))

    private fun hasPhotoAccess() =
        checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES) ==
            PackageManager.PERMISSION_GRANTED

    private fun featuredPhotos(allowPhotoPicking: Boolean): List<Pair<String, Long>> {
        if (!allowPhotoPicking || !canUsePrivatePhotos() || !hasPhotoAccess()) return emptyList()
        val photos = mutableListOf<Pair<String, Long>>()
        runCatching {
            contentResolver.query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                arrayOf(MediaStore.Images.Media._ID, MediaStore.Images.Media.DATE_TAKEN,
                    MediaStore.Images.Media.WIDTH, MediaStore.Images.Media.HEIGHT,
                    MediaStore.Images.Media.ORIENTATION),
                "${MediaStore.Images.Media.RELATIVE_PATH} LIKE ?", arrayOf("DCIM/%"),
                "${MediaStore.Images.Media.DATE_TAKEN} DESC")?.use { c ->
                while (c.moveToNext() && photos.size < FEATURED) {
                    val rotated = c.getInt(4) % 180 != 0
                    val w = if (rotated) c.getInt(3) else c.getInt(2)
                    val h = if (rotated) c.getInt(2) else c.getInt(3)
                    if (h <= w) continue
                    val uri = ContentUris.withAppendedId(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI, c.getLong(0))
                    photos += uri.toString() to c.getLong(1)
                }
            }
        }
        return if (canUsePrivatePhotos()) photos else emptyList()
    }

    private var applying by mutableStateOf(false)

    private fun apply(lockScreen: LockScreen, tuning: CustomClocks.Tuning? = null,
            updateWallpaper: Boolean = true, closeWhenApplied: Boolean = launchRequest.fromLockScreen,
            updateBaseClock: Boolean = true,
            fromSwitcher: Boolean = false,
            depthSubjectCleared: Boolean = false,
            onFinished: () -> Unit = {},
            onApplied: () -> Unit = {}) {
        if (applying) return
        applying = true
        val generation = launchRequest.generation
        val store = GalleryStore.get(this)
        val retained = (lockScreen.wallpaper.photos + listOfNotNull(lockScreen.depthSubject?.path)).toMutableList()
        store.retainImportedPhotos(retained)
        lifecycleScope.launch {
            try {
                val result = withContext(NonCancellable) {
                    applyMutex.withLock {
                        val (wasCurrent, target, needsWallpaperApply) = withContext(Dispatchers.IO) {
                            store.syncCurrentSettings()
                            val isCurrent = lockScreen.id == store.currentId
                            val stored = store.lockScreens.firstOrNull { it.id == lockScreen.id }
                            val resolved = if (fromSwitcher) {
                                stored ?: lockScreen
                            } else {
                                val sameWallpaper = stored != null &&
                                    DepthSubject.key(lockScreen.wallpaper) == DepthSubject.key(stored.wallpaper)
                                val subject = when {
                                    depthSubjectCleared -> null
                                    isCurrent && sameWallpaper && lockScreen.wallpaper.wantsDepth -> {
                                        val base = lockScreen.depthSubject?.takeIf {
                                            it.matchesWallpaper(this@LockScreenGalleryActivity, lockScreen.wallpaper)
                                        } ?: stored.depthSubject
                                        val captured = store.captureSubjectFor(lockScreen.wallpaper, base)
                                        if (captured != null && captured.path != base?.path) {
                                            retained += captured.path
                                        }
                                        captured
                                    }
                                    lockScreen.depthSubject?.matchesWallpaper(
                                        this@LockScreenGalleryActivity, lockScreen.wallpaper) == true ->
                                        lockScreen.depthSubject
                                    stored?.depthSubject?.matchesWallpaper(
                                        this@LockScreenGalleryActivity, lockScreen.wallpaper) == true ->
                                        stored.depthSubject
                                    else -> null
                                }
                                lockScreen.copy(depthSubject = subject)
                            }
                            val shouldApplyWallpaper = if (!updateWallpaper) {
                                false
                            } else if (!fromSwitcher && isCurrent && stored != null &&
                                    resolved.home == stored.home &&
                                    resolved.wallpaper.copy(depth = stored.wallpaper.depth) == stored.wallpaper) {
                                val liveDepth = Keys.DEPTH.read(this@LockScreenGalleryActivity)
                                val livePath = Keys.DEPTH_SUBJECT.read(this@LockScreenGalleryActivity)
                                if (resolved.wallpaper.wantsDepth) {
                                    val liveMatches = liveDepth && (
                                        (depthSubjectCleared && livePath.isNullOrEmpty()) ||
                                            (!livePath.isNullOrEmpty() && (resolved.depthSubject == null ||
                                                DepthSubjects.isPublishedFor(livePath, resolved.depthSubject) ||
                                                resolved.depthSubject.matchesSource(File(livePath))))
                                    )
                                    if (liveMatches) {
                                        false
                                    } else if (resolved.depthSubject?.matches(
                                            this@LockScreenGalleryActivity, resolved.wallpaper) == true &&
                                            DepthSubjects.publish(this@LockScreenGalleryActivity, resolved.depthSubject)) {
                                        Keys.DEPTH.write(this@LockScreenGalleryActivity, true)
                                        Keys.DEPTH_AUTO_SUBJECT.write(this@LockScreenGalleryActivity, false)
                                        false
                                    } else {
                                        true
                                    }
                                } else {
                                    if (liveDepth || !livePath.isNullOrEmpty()) {
                                        Keys.DEPTH.write(this@LockScreenGalleryActivity, false)
                                        Keys.DEPTH_AUTO_SUBJECT.write(this@LockScreenGalleryActivity, false)
                                        Keys.DEPTH_SUBJECT.write(this@LockScreenGalleryActivity, null)
                                    }
                                    false
                                }
                            } else {
                                true
                            }
                            Triple(isCurrent, resolved, shouldApplyWallpaper)
                        }
                        if (needsWallpaperApply && target.wallpaper.wantsDepth && withContext(Dispatchers.IO) {
                                target.depthSubject?.matches(this@LockScreenGalleryActivity, target.wallpaper) != true
                            }) {
                            withContext(Dispatchers.Main) {
                                Toast.makeText(this@LockScreenGalleryActivity,
                                    R.string.depthwall_extracting_toast, Toast.LENGTH_LONG).show()
                            }
                        }
                        val applied = if (needsWallpaperApply) {
                            withContext(Dispatchers.IO) {
                                GalleryApplier.apply(this@LockScreenGalleryActivity, target)
                            }
                        } else GalleryApplier.Result.APPLIED
                        if (applied != GalleryApplier.Result.FAILED) {
                            applyClock(target.clock, tuning ?: target.clock.tuning, target.dynamicClock, updateBaseClock)
                            withContext(Dispatchers.IO) {
                                target.extraInfo.apply(this@LockScreenGalleryActivity)
                                val saved = if (wasCurrent) {
                                    target.copy(settings = PresetSettings.load(this@LockScreenGalleryActivity))
                                } else {
                                    target.settings?.apply(this@LockScreenGalleryActivity)
                                    target
                                }
                                store.save(saved, makeCurrent = true)
                                store.captureDepthSubject()
                                store.pruneImportedPhotos()
                            }
                        }
                        applied
                    }
                }
                coroutineContext.ensureActive()
                if (result == GalleryApplier.Result.FAILED) {
                    Toast.makeText(this@LockScreenGalleryActivity, R.string.gallery_apply_failed,
                        Toast.LENGTH_LONG).show()
                    return@launch
                }
                if (generation != launchRequest.generation) return@launch
                if (result == GalleryApplier.Result.DEPTH_FAILED) {
                    Toast.makeText(this@LockScreenGalleryActivity, R.string.depthwall_apply_failed,
                        Toast.LENGTH_LONG).show()
                }
                if (closeWhenApplied) {
                    finish()
                } else {
                    if (result == GalleryApplier.Result.APPLIED) {
                        Toast.makeText(this@LockScreenGalleryActivity, R.string.gallery_applied,
                            Toast.LENGTH_SHORT).show()
                    }
                    onApplied()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("LockScreenGallery", "Could not save the lock screen", e)
                Toast.makeText(this@LockScreenGalleryActivity, R.string.gallery_apply_failed,
                    Toast.LENGTH_LONG).show()
            } finally {
                withContext(NonCancellable + Dispatchers.IO) {
                    store.discardImportedPhotos(retained)
                }
                applying = false
                if (generation == launchRequest.generation) onFinished()
            }
        }
    }

    private suspend fun applyClock(style: ClockStyle, tuning: CustomClocks.Tuning?,
        dynamicClock: DynamicClockConfiguration?, updateBaseClock: Boolean) {
        withContext(Dispatchers.IO) {
            DynamicClocks.apply(this@LockScreenGalleryActivity,
                dynamicClock ?: DynamicClocks.defaults(style.copy(tuning = tuning ?: style.tuning)))
        }
        if (!updateBaseClock) return
        if (style.face == 0) applyStockClock(style)
        withContext(Dispatchers.IO) {
            Settings.Secure.putString(contentResolver, HomeClockLayout.SIZE_SETTING,
                style.homeLayout?.scale?.toString())
            Settings.Secure.putString(contentResolver, HomeClockLayout.TOP_SETTING,
                style.homeLayout?.marginTop?.toString())
            Settings.Secure.putString(contentResolver, HomeClockLayout.START_SETTING,
                style.homeLayout?.marginStart?.toString())
            Settings.Secure.putInt(contentResolver, DynamicClockSettings.HOME_SMALL,
                if (style.useSmallHomeClock) 1 else 0)
            Settings.Secure.putInt(contentResolver, HomeClockLayout.MAIN_PAGE_ONLY_SETTING,
                if (style.homeClockMainPageOnly) 1 else 0)
            Settings.Secure.putInt(contentResolver, "lock_screen_home_clock_enabled",
                if (style.showOnHomeScreen && (style.face > 0 || dynamicClock?.enabled == true)) 1 else 0)
            CustomClocks.apply(this@LockScreenGalleryActivity, style.face, style.color, tuning, style.design)
        }
    }

    private suspend fun applyStockClock(style: ClockStyle) {
        val axes = style.preset?.let {
            val (weight, width) = CLOCK_PRESETS[it.coerceIn(0, CLOCK_PRESETS.size - 1)]
            mapOf("wght" to weight, "wdth" to width,
                "ROND" to if (style.rounded) 100f else 0f, "slnt" to 0f)
        } ?: style.stockAxes?.plus("ROND" to if (style.rounded) 100f else 0f)
        withContext(Dispatchers.IO) {
            runCatching {
                StockClock.apply(this@LockScreenGalleryActivity, style.small, style.color, axes)
            }
        }
    }

    private fun adoptCurrentWallpaper(store: GalleryStore) {
        if (store.lockScreens.isNotEmpty()) return
        val wm = WallpaperManager.getInstance(this)
        val drawable = runCatching { wm.getDrawable(WallpaperManager.FLAG_LOCK) }.getOrNull()
            ?: runCatching { wm.builtInDrawable }.getOrNull() ?: return
        val (w, h) = GalleryApplier.screenSize(this)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        try {
            drawable.setBounds(0, 0, w, h)
            drawable.draw(Canvas(bitmap))
            val path = store.importBitmap(bitmap) ?: return
            try {
                store.saveInitial(LockScreen(store.newId(),
                    GalleryWallpaper(Kind.PHOTO, photos = listOf(path), depth = Keys.DEPTH.read(this)),
                    clock = CustomClocks.appliedStyle(this, ClockStyle()),
                    dynamicClock = DynamicClocks.load(this),
                    extraInfo = ExtraInfoSettings.load(this)))
            } finally {
                store.discardImportedPhotos(listOf(path))
            }
        } catch (e: Exception) {
            Log.w("LockScreenGallery", "Could not import the current wallpaper", e)
        } finally {
            bitmap.recycle()
        }
    }

    companion object {
        const val EXTRA_GALLERY = "gallery"
        private const val ACTION_LOCK_SCREENS = "com.android.wallpaper.action.LOCK_SCREENS"
        private const val ACTION_LOCK_SCREEN_CLOCK =
            "org.lunaris.lockstyles.action.LOCK_SCREEN_CLOCK"
        private const val MAX_SHUFFLE = 30
        private const val LOADING_DELAY_MS = 500L
        private const val FEATURED = 6
        private val applyMutex = Mutex()
    }
}

// Keep launch loading inside the activity window. A dimming dialog creates a
// second window transition while keyguard is being occluded.
@Composable
private fun GalleryStartupProgress() {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Box(contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)) {
                ExpressiveLoadingIndicator()
                Text(stringResource(R.string.gallery_loading), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun GalleryProgress(message: Int) {
    Dialog(onDismissRequest = {}, properties = DialogProperties(
        dismissOnBackPress = false, dismissOnClickOutside = false)) {
        Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Column(Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)) {
                ExpressiveLoadingIndicator()
                Text(stringResource(message), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
