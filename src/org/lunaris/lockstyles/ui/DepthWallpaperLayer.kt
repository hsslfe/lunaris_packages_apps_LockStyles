/*
 * SPDX-FileCopyrightText: 2026 Lunaris AOSP
 * SPDX-License-Identifier: Apache-2.0
 */
package org.lunaris.lockstyles.ui

import android.app.WallpaperManager
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.mutableIntStateOf
import android.os.PowerManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.util.LruCache
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.lunaris.clockmaker.ClockPreviewGeometry
import org.lunaris.clockmaker.spatial.SpatialWallpaperDrawable
import org.lunaris.clockmaker.spatial.SpatialWallpaperMotion
import org.lunaris.clockmaker.spatial.SpatialWallpaperScene
import org.lunaris.lockstyles.ClockStyle
import org.lunaris.lockstyles.CustomClocks
import org.lunaris.lockstyles.DepthSubject
import org.lunaris.lockstyles.DynamicClocks
import org.lunaris.lockstyles.GalleryStore
import org.lunaris.lockstyles.GalleryWallpaper
import org.lunaris.lockstyles.supportsDepth
import org.lunaris.lockstyles.wantsDepth
import org.lunaris.lockstyles.settings.Keys
import org.lunaris.lockstyles.settings.PresetSettings
import org.lunaris.lockstyles.settings.state
import org.lunaris.lockstyles.settings.ui.rememberWidgetLifecycle
import kotlin.math.roundToInt

internal class DepthPreviewMotion(context: Context) {
    var horizontal by mutableFloatStateOf(0f)
    var vertical by mutableFloatStateOf(0f)
    var scale by mutableFloatStateOf(1f)
    val motion = SpatialWallpaperMotion(context) { x, y, zoom ->
        horizontal = x
        vertical = y
        scale = zoom
    }
}

// The switcher card, zooming copy and editor all represent the same installed
// depth wallpaper. Share its motion state across those composition boundaries.
private class GalleryDepthMotion(context: Context) {
    val driver = DepthPreviewMotion(context)
    var consumers by mutableIntStateOf(0)
        private set

    fun acquire() { consumers++ }
    fun release() { consumers-- }
}

private val LocalGalleryDepthMotion = staticCompositionLocalOf<GalleryDepthMotion?> { null }

@Composable
internal fun GalleryPreviewScope(cache: GalleryPreviewCache, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val shared = remember(context) { GalleryDepthMotion(context) }
    val sensitivity by Keys.DEPTH_SPATIAL_SENSITIVITY.state()
    SideEffect { shared.driver.motion.setSensitivity(sensitivity) }
    BindDepthMotion(shared.driver, shared.consumers > 0)
    CompositionLocalProvider(
        LocalGalleryPreviewCache provides cache,
        LocalGalleryDepthMotion provides shared,
    ) {
        LockscreenStatusPreviewScope(content)
    }
}

/** Keep one sensor listener for the shared scene and stop it as soon as it is no longer visible. */
@Composable
private fun BindDepthMotion(driver: DepthPreviewMotion, moving: Boolean) {
    val context = LocalContext.current
    val lifecycle = rememberWidgetLifecycle()
    val power = remember(context) { context.getSystemService(PowerManager::class.java) }
    val wantsMotion by rememberUpdatedState(moving)

    fun refresh(animate: Boolean) {
        driver.motion.setActive(
            wantsMotion && power?.isInteractive == true &&
                lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED),
            animate,
        )
    }

    DisposableEffect(driver, lifecycle, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refresh(false)
            else if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP)
                driver.motion.setActive(false, false)
        }
        val screen = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == Intent.ACTION_SCREEN_OFF) driver.motion.setActive(false, false)
                else refresh(false)
            }
        }
        lifecycle.addObserver(observer)
        context.registerReceiver(screen, IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
        }, Context.RECEIVER_NOT_EXPORTED)
        onDispose {
            context.unregisterReceiver(screen)
            lifecycle.removeObserver(observer)
            driver.motion.destroy()
        }
    }
    LaunchedEffect(driver, lifecycle, moving) {
        // The outgoing preview may release just before the incoming preview
        // acquires. Do not reset the spatial zoom during that single frame.
        if (!moving) withFrameNanos { }
        // The gallery transition already animates the scene. Start at full
        // spatial overscan instead of adding a second, tilt-attenuating ramp.
        refresh(false)
    }
}

internal data class PreparedDepthScene(val scene: SpatialWallpaperScene, val offsetX: Int, val offsetY: Int)
internal class DepthPreviewSession(
    val geometry: ClockPreviewGeometry,
    val driver: DepthPreviewMotion,
    val prepared: PreparedDepthScene?,
    val subjectBitmap: Bitmap,
    val foreground: SpatialWallpaperDrawable,
    val background: SpatialWallpaperDrawable?,
    val appliedPhoto: Bitmap?,
    val isLive: Boolean,
    val cached: Boolean,
)
internal val LocalDepthPreview = staticCompositionLocalOf<DepthPreviewSession?> { null }

private object DepthSubjectBitmapCache {
    private data class Key(val path: String, val revision: Long, val width: Int, val height: Int)
    private const val MAX_BYTES = 24 * 1024 * 1024

    private val cache = object : LruCache<Key, Bitmap>(MAX_BYTES) {
        override fun sizeOf(key: Key, value: Bitmap): Int = value.allocationByteCount
    }

    fun get(path: String, revision: Long, width: Int, height: Int): Bitmap? =
        cache.get(Key(path, revision, width, height))?.takeUnless { it.isRecycled }

    fun put(path: String, revision: Long, width: Int, height: Int, bitmap: Bitmap) {
        cache.put(Key(path, revision, width, height), bitmap)
    }
}

private object DepthPreviewCache {
    private data class Key(val uri: Uri, val revision: Long)
    private val guard = Any()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val completed = LinkedHashMap<Key, SpatialWallpaperScene>(4, 0.75f, true)
    private val pending = mutableMapOf<Key, Deferred<SpatialWallpaperScene?>>()

    suspend fun load(context: Context, uri: Uri, revision: Long): SpatialWallpaperScene? {
        val key = Key(uri, revision)
        val work = synchronized(guard) {
            completed[key]?.let { return it }
            pending[key] ?: scope.async(start = CoroutineStart.LAZY) {
                var result: SpatialWallpaperScene? = null
                try {
                    result = runCatching {
                        context.contentResolver.openFileDescriptor(uri, "r")
                            ?.let { SpatialWallpaperScene.read(it) }
                    }.getOrNull()
                    result
                } finally {
                    synchronized(guard) {
                        pending.remove(key)
                        result?.let { completed[key] = it }
                        while (completed.size > 2) completed.remove(completed.keys.first())
                    }
                }
            }.also {
                pending[key] = it
                it.start()
            }
        }
        return work.await()
    }
}

private fun matchesDepthWallpaper(context: Context, wallpaper: GalleryWallpaper?): Boolean {
    if (wallpaper == null) return true
    if (!wallpaper.supportsDepth) return false
    val store = GalleryStore.get(context)
    val current = store.lockScreens.firstOrNull { it.id == store.currentId }?.wallpaper ?: return false
    return DepthSubject.key(current) == DepthSubject.key(wallpaper)
}

@Composable
internal fun rememberDepthPreview(
    wallpaper: GalleryWallpaper?,
    enabled: Boolean,
    depthSubject: DepthSubject? = null,
): DepthPreviewSession? {
    val context = LocalContext.current
    val liveDepth by Keys.DEPTH.state()
    val livePath by Keys.DEPTH_SUBJECT.state()
    if (!enabled) return null
    val isLiveMatch = remember(context, wallpaper, liveDepth, livePath) {
        when {
            wallpaper == null -> true
            !wallpaper.wantsDepth || !liveDepth || livePath.isNullOrEmpty() -> false
            else -> matchesDepthWallpaper(context, wallpaper)
        }
    }
    val subjectPath = remember(context, wallpaper, depthSubject, isLiveMatch, liveDepth, livePath) {
        when {
            wallpaper == null -> if (liveDepth) livePath?.takeIf { it.isNotEmpty() } else null
            !wallpaper.wantsDepth -> null
            isLiveMatch && liveDepth && !livePath.isNullOrEmpty() -> livePath
            depthSubject?.matches(context, wallpaper) == true -> depthSubject.path
            else -> null
        }
    } ?: return null
    val isLiveSubject = subjectPath == livePath && liveDepth && isLiveMatch
    val spatial by Keys.DEPTH_SPATIAL.state()
    val sensitivity by Keys.DEPTH_SPATIAL_SENSITIVITY.state()
    val offsetX by Keys.DEPTH_OFFSET_X.state()
    val offsetY by Keys.DEPTH_OFFSET_Y.state()
    val geometry = CustomClocks.geometry(context)
    // Share aligned bitmap assets between the moving card and the editor,
    // while retaining the prepared spatial scene and saved-subject support.
    val cache = LocalGalleryPreviewCache.current
    val assetKey = depthPreviewKey(context, subjectPath, geometry,
        isLiveSubject && (wallpaper == null || !wallpaper.kind.live))
    val revision = assetKey.revision
    val cachedBitmap = remember(assetKey) {
        if (assetKey.flag == 0) DepthSubjectBitmapCache.get(subjectPath, revision,
            geometry.screenWidth, geometry.screenHeight) else null
    }
    val cachedAssets = remember(assetKey, cache) {
        cache?.get(assetKey) ?: cachedBitmap?.let { PreviewBitmaps(null, it) }
    }
    val assets by key(assetKey, cache) {
        produceState<PreviewBitmaps?>(cachedAssets) {
            if (value == null) {
                val loaded = withContext(Dispatchers.IO) { loadDepthPreview(context, assetKey, cache) }
                loaded.foreground?.let {
                    if (assetKey.flag == 0) DepthSubjectBitmapCache.put(subjectPath, revision,
                        geometry.screenWidth, geometry.screenHeight, it)
                }
                value = loaded
            }
        }
    }
    val raw = assets?.foreground
    val appliedPhoto = assets?.background
    val wm = remember(context) { WallpaperManager.getInstance(context) }
    val wallpaperId = remember(wm, isLiveSubject, spatial, subjectPath, revision) {
        if (!isLiveSubject || !spatial) 0
        else wm.getWallpaperId(WallpaperManager.FLAG_LOCK).takeIf { it > 0 }
            ?: wm.getWallpaperId(WallpaperManager.FLAG_SYSTEM)
    }
    val uri = remember(subjectPath, wallpaperId, geometry.screenWidth, geometry.screenHeight,
        geometry.density, offsetX, offsetY, isLiveSubject, spatial) {
        if (!isLiveSubject || !spatial) null
        else SpatialWallpaperScene.request(subjectPath, wallpaperId, geometry.screenWidth,
            geometry.screenHeight, geometry.density, offsetX, offsetY)
    }
    val prepared by key(subjectPath, revision, wallpaperId, spatial, isLiveSubject, geometry.screenWidth, geometry.screenHeight) {
        produceState<PreparedDepthScene?>(null, uri) {
            val request = uri ?: return@produceState
            delay(150)
            DepthPreviewCache.load(context.applicationContext, request, revision)?.let {
                value = PreparedDepthScene(it, offsetX, offsetY)
            }
        }
    }
    val shared = LocalGalleryDepthMotion.current
    val moving = spatial && prepared != null && raw != null
    val driver = if (shared != null) {
        DisposableEffect(shared, moving) {
            if (moving) shared.acquire()
            onDispose { if (moving) shared.release() }
        }
        shared.driver
    } else {
        val local = remember(context, subjectPath) { DepthPreviewMotion(context) }
        SideEffect { local.motion.setSensitivity(sensitivity) }
        BindDepthMotion(local, moving)
        local
    }
    return remember(raw, prepared, driver, geometry, isLiveSubject, cachedAssets, appliedPhoto) {
        val bitmap = raw ?: return@remember null
        val scene = prepared?.scene
        val foreground = SpatialWallpaperDrawable(bitmap, scene?.subjectDepth,
            scene?.depthWidth ?: 0, scene?.depthHeight ?: 0)
        val background = scene?.let {
            SpatialWallpaperDrawable(it.background, it.backgroundDepth, it.depthWidth, it.depthHeight).apply {
                setSubjectUnderlay(bitmap, it.subjectDepth, it.depthWidth, it.depthHeight)
            }
        }
        DepthPreviewSession(geometry, driver, prepared, bitmap, foreground, background, appliedPhoto,
            isLive = isLiveSubject, cached = cachedAssets?.foreground != null)
    }
}

@Composable
internal fun DepthPreviewProvider(wallpaper: GalleryWallpaper?, enabled: Boolean,
    content: @Composable () -> Unit) {
    val session = rememberDepthPreview(wallpaper, enabled)
    CompositionLocalProvider(LocalDepthPreview provides session, content = content)
}

internal fun Modifier.depthTransform(
    geometry: ClockPreviewGeometry,
    session: DepthPreviewSession?,
): Modifier = graphicsLayer {
    // Match the same geometry and centered overscan in both preview layers.
    // SpatialWallpaperDrawable already applies depth tilt and subject offsets.
    val frame = session?.geometry ?: geometry
    val pivotX = frame.wallpaperPivotX / frame.screenWidth
    val pivotY = frame.wallpaperPivotY / frame.screenHeight
    transformOrigin = TransformOrigin(pivotX, pivotY)
    val driver = session?.takeIf { it.prepared != null }?.driver
    val spatialScale = driver?.scale ?: 1f
    scaleX = frame.wallpaperScale * spatialScale
    scaleY = scaleX
    val compensation = frame.wallpaperScale * (1f - spatialScale)
    translationX = compensation * size.width * (0.5f - pivotX)
    translationY = compensation * size.height * (0.5f - pivotY)
}

@Composable
internal fun AppliedDepthPhoto(bitmap: Bitmap, modifier: Modifier) {
    val paint = remember { Paint(Paint.FILTER_BITMAP_FLAG) }
    val matrix = remember { Matrix() }
    Canvas(modifier) {
        // Match FadeBottomDrawable's cover transform exactly. An integer
        // source crop shifts or stretches the photo relative to its cutout.
        val scale = maxOf(size.width / bitmap.width, size.height / bitmap.height)
        matrix.setScale(scale, scale)
        matrix.postTranslate(
            (size.width - bitmap.width * scale) / 2f,
            (size.height - bitmap.height * scale) / 2f,
        )
        drawIntoCanvas {
            val canvas = it.nativeCanvas
            val saved = canvas.save()
            canvas.clipRect(0f, 0f, size.width, size.height)
            try {
                canvas.drawBitmap(bitmap, matrix, paint)
            } finally {
                canvas.restoreToCount(saved)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun DepthWallpaperLayer(
    wallpaper: GalleryWallpaper? = null,
    presetSettings: PresetSettings? = null,
) {
    val session = LocalDepthPreview.current ?: return
    val geometry = session.geometry
    val liveOpacity by Keys.DEPTH_OPACITY.state()
    val liveOffsetX by Keys.DEPTH_OFFSET_X.state()
    val liveOffsetY by Keys.DEPTH_OFFSET_Y.state()
    val liveFade by Keys.DEPTH_BOTTOM_FADE.state()
    val liveInset by Keys.DEPTH_BOTTOM_INSET.state()
    val liveCurve by Keys.DEPTH_FADE_CURVE.state()
    val saved = if (session.isLive) null else presetSettings
    val opacity = saved?.int(Keys.DEPTH_OPACITY) ?: liveOpacity
    val offsetX = saved?.int(Keys.DEPTH_OFFSET_X) ?: liveOffsetX
    val offsetY = saved?.int(Keys.DEPTH_OFFSET_Y) ?: liveOffsetY
    val fade = saved?.int(Keys.DEPTH_BOTTOM_FADE) ?: liveFade
    val inset = saved?.int(Keys.DEPTH_BOTTOM_INSET) ?: liveInset
    val curve = saved?.int(Keys.DEPTH_FADE_CURVE) ?: liveCurve
    val appear = remember(session.subjectBitmap) { Animatable(if (session.cached) 1f else 0f) }
    val appearSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    LaunchedEffect(appear) {
        if (appear.value < 1f) appear.animateTo(1f, appearSpec)
    }
    Canvas(Modifier.fillMaxSize().depthTransform(geometry, session).graphicsLayer {
        alpha = appear.value
    }) {
        val drawable = session.foreground
        drawable.setBounds(0, 0, size.width.toInt(), size.height.toInt())
        drawable.setImagePlacement(offsetX * geometry.density, offsetY * geometry.density, true)
        drawable.setDepthOffset((offsetX - (session.prepared?.offsetX ?: offsetX)) * geometry.density / size.width,
            (offsetY - (session.prepared?.offsetY ?: offsetY)) * geometry.density / size.height)
        drawable.setFadeHeightPx((fade.coerceAtLeast(0) * geometry.density).roundToInt())
        drawable.setBottomInsetPx((inset.coerceAtLeast(0) * geometry.density).roundToInt())
        drawable.setFadeCurveExponent(0.2f + curve.coerceIn(0, 100) / 100f * 0.8f)
        drawable.alpha = (opacity.coerceIn(0, 100) * 2.55f).roundToInt().coerceIn(0, 255)
        drawable.setTilt(if (session.prepared != null) session.driver.horizontal else 0f,
            if (session.prepared != null) session.driver.vertical else 0f)
        drawIntoCanvas { drawable.draw(it.nativeCanvas) }
    }
}

@Composable
internal fun DepthWallpaperBackground(modifier: Modifier) {
    val session = LocalDepthPreview.current ?: return
    val drawable = session.background ?: return
    val offsetX by Keys.DEPTH_OFFSET_X.state()
    val offsetY by Keys.DEPTH_OFFSET_Y.state()
    Canvas(modifier) {
        drawable.setBounds(0, 0, size.width.toInt(), size.height.toInt())
        drawable.subjectUnderlay?.apply {
            setImagePlacement(offsetX * session.geometry.density, offsetY * session.geometry.density, true)
            setDepthOffset((offsetX - (session.prepared?.offsetX ?: offsetX)) * session.geometry.density / size.width,
                (offsetY - (session.prepared?.offsetY ?: offsetY)) * session.geometry.density / size.height)
        }
        drawable.setTilt(if (session.prepared != null) session.driver.horizontal else 0f,
            if (session.prepared != null) session.driver.vertical else 0f)
        drawIntoCanvas { drawable.draw(it.nativeCanvas) }
    }
}

@Composable
internal fun DepthWallpaperPreview() {
    val context = LocalContext.current
    val geometry = CustomClocks.geometry(context)
    val subjectPath by Keys.DEPTH_SUBJECT.state()
    val wm = remember(context) { WallpaperManager.getInstance(context) }
    val wallpaperId = wm.getWallpaperId(WallpaperManager.FLAG_LOCK).takeIf { it > 0 }
        ?: wm.getWallpaperId(WallpaperManager.FLAG_SYSTEM)
    val bitmap by produceState<Bitmap?>(null, wallpaperId, subjectPath) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                var loaded: Bitmap? = null
                for (flag in intArrayOf(WallpaperManager.FLAG_LOCK, WallpaperManager.FLAG_SYSTEM)) {
                    wm.getWallpaperFile(flag)?.use { descriptor ->
                        loaded = BitmapFactory.decodeFileDescriptor(descriptor.fileDescriptor)
                    }
                    if (loaded != null) break
                }
                loaded
            }.getOrNull()
        }
    }
    val store = remember(context) { GalleryStore.get(context) }
    val active = store.lockScreens.firstOrNull { it.id == store.currentId }
    val dynamic = DynamicClocks.load(context)
    val clock = if (dynamic.enabled) dynamic.large
        else CustomClocks.appliedStyle(context, active?.clock ?: ClockStyle())
    Box(Modifier.fillMaxWidth().height(320.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.aspectRatio(geometry.aspect, matchHeightConstraintsFirst = true)
            .clip(MaterialTheme.shapes.extraLarge).background(Color.Black)) {
            LockScreenPreviewLayout(Modifier.fillMaxSize(), showDepth = true) {
                val session = LocalDepthPreview.current
                val background = Modifier.fillMaxSize().depthTransform(geometry, session)
                val appliedPhoto = session?.appliedPhoto
                if (session?.background != null) DepthWallpaperBackground(background)
                else if (appliedPhoto != null) AppliedDepthPhoto(appliedPhoto, background)
                else bitmap?.let { Image(it.asImageBitmap(), null, background, contentScale = ContentScale.Crop) }
                if (geometry.wallpaperDimAmount > 0f)
                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = geometry.wallpaperDimAmount)))
                Box(Modifier.fillMaxSize().background(Color(geometry.wallpaperScrimColor)))
                CustomClockLayer(clock, wallpaper = active?.wallpaper)
                DepthWallpaperLayer()
            }
        }
    }
}
