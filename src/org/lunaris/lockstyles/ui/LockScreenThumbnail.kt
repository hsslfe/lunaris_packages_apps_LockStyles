package org.lunaris.lockstyles.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import android.util.LruCache
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import kotlin.coroutines.cancellation.CancellationException
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.lunaris.lockstyles.LockScreen

internal class Thumbnail(val bitmap: ImageBitmap, val minute: Long)

internal val LocalThumbnailIdle = compositionLocalOf<() -> Boolean> { { true } }

internal object LockScreenThumbnails {
    private const val TAG = "LockScreenThumbnails"
    private const val MAX_BYTES = 64 * 1024 * 1024
    private const val DIRECTORY = "lock_thumbnails_v1"
    private const val EXTENSION = ".webp"

    private val io = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val cache = object : LruCache<LockScreen, Thumbnail>(MAX_BYTES) {
        override fun sizeOf(key: LockScreen, value: Thumbnail) =
            value.bitmap.width * value.bitmap.height * 4
    }

    fun latest(lockScreen: LockScreen): Thumbnail? = cache.get(lockScreen.thumbnailKey())

    fun has(lockScreen: LockScreen, minute: Long, width: Int): Boolean =
        cache.get(lockScreen.thumbnailKey())?.let { it.minute == minute && it.bitmap.width * 4 >= width * 3 } == true

    fun put(context: Context, lockScreen: LockScreen, bitmap: ImageBitmap, persist: Boolean): Thumbnail {
        val minute = nowMinute()
        val old = cache.get(lockScreen.thumbnailKey())
        if (old != null && old.minute == minute && old.bitmap.width > bitmap.width) return old
        val thumbnail = Thumbnail(bitmap, minute)
        cache.put(lockScreen.thumbnailKey(), thumbnail)
        if (persist) {
            val app = context.applicationContext
            io.launch { write(app, lockScreen, bitmap) }
        }
        return thumbnail
    }

    suspend fun load(context: Context, lockScreen: LockScreen): Thumbnail? {
        cache.get(lockScreen.thumbnailKey())?.let { return it }
        return withContext(Dispatchers.IO) {
            val read = read(File(directory(context), fileName(lockScreen))) ?: return@withContext null
            val current = cache.get(lockScreen.thumbnailKey())
            if (current != null) current else read.also { cache.put(lockScreen.thumbnailKey(), it) }
        }
    }

    suspend fun preload(context: Context, lockScreens: List<LockScreen>) {
        withContext(Dispatchers.IO) {
            val directory = directory(context)
            val wanted = lockScreens.associateBy(::fileName)
            directory.listFiles()?.forEach { file ->
                if (file.name.endsWith(EXTENSION) && file.name !in wanted) file.delete()
            }
            wanted.forEach { (name, lockScreen) ->
                if (cache.get(lockScreen.thumbnailKey()) == null) {
                    read(File(directory, name))?.let { thumbnail ->
                        if (cache.get(lockScreen.thumbnailKey()) == null) cache.put(lockScreen.thumbnailKey(), thumbnail)
                    }
                }
            }
        }
    }

    private fun LockScreen.thumbnailKey() = if (name == null) this else copy(name = null)

    private fun directory(context: Context) =
        File(context.applicationContext.cacheDir, DIRECTORY).apply { mkdirs() }

    private fun fileName(lockScreen: LockScreen): String {
        val digest = MessageDigest.getInstance("SHA-1")
            .digest(lockScreen.thumbnailKey().toJson().toString().toByteArray())
        return digest.joinToString("") { "%02x".format(it) } + EXTENSION
    }

    private fun read(file: File): Thumbnail? {
        if (!file.isFile) return null
        return try {
            val bitmap = BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }) ?: return null
            bitmap.prepareToDraw()
            Thumbnail(bitmap.asImageBitmap(), file.lastModified() / 60_000L)
        } catch (e: Exception) {
            Log.w(TAG, "Could not read a lock screen thumbnail", e)
            file.delete()
            null
        }
    }

    private fun write(context: Context, lockScreen: LockScreen, bitmap: ImageBitmap) {
        var copy: Bitmap? = null
        val directory = directory(context)
        val target = File(directory, fileName(lockScreen))
        val temp = File(directory, "${target.name}.${System.nanoTime()}.tmp")
        try {
            val source = bitmap.asAndroidBitmap()
            val software = if (source.config == Bitmap.Config.HARDWARE) {
                source.copy(Bitmap.Config.ARGB_8888, false).also { copy = it }
            } else source
            FileOutputStream(temp).use {
                check(software.compress(Bitmap.CompressFormat.WEBP_LOSSY, 90, it))
            }
            if (!temp.renameTo(target)) temp.delete()
        } catch (e: Exception) {
            Log.w(TAG, "Could not save a lock screen thumbnail", e)
            temp.delete()
        } finally {
            copy?.recycle()
        }
    }
}

private const val FIRST_CAPTURE_MS = 1200L
private const val FINAL_CAPTURE_MS = 3000L
private const val REFRESH_SPREAD_MS = 1500L
private const val FADE_MS = 220
private const val COVER_HOLD_MS = 900L
private const val PLACEHOLDER_HOLD_MS = 1300L
private const val CAPTURE_START_MS = 500L

private fun nowMinute() = System.currentTimeMillis() / 60_000L

@Composable
internal fun currentMinute(): Long {
    val minute by produceState(nowMinute()) {
        while (true) {
            val now = System.currentTimeMillis()
            value = now / 60_000L
            delay(60_000L - now % 60_000L)
        }
    }
    return minute
}

internal fun Modifier.recordInto(layer: GraphicsLayer): Modifier = drawWithContent {
    layer.record { this@drawWithContent.drawContent() }
    drawLayer(layer)
}

private suspend fun captureAfter(layer: GraphicsLayer, delayMs: Long): ImageBitmap? {
    delay(delayMs)
    if (layer.size.width <= 0 || layer.size.height <= 0) return null
    return try {
        layer.toImageBitmap()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }
}

@Composable
internal fun LockScreenThumbnail(
    lockScreen: LockScreen,
    corner: Dp,
    modifier: Modifier = Modifier,
    onAttempted: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val idle = LocalThumbnailIdle.current
    val minute = currentMinute()
    val shape = RoundedCornerShape(corner)
    BoxWithConstraints(modifier) {
        val width = constraints.maxWidth
        val cached = remember(lockScreen) { LockScreenThumbnails.latest(lockScreen) }
        var image by remember(lockScreen) { mutableStateOf(cached) }
        var looked by remember(lockScreen) { mutableStateOf(cached != null) }
        var rendering by remember(lockScreen) { mutableStateOf(false) }
        val fade = remember(lockScreen) { Animatable(if (cached != null) 1f else 0f) }
        val active by remember(idle) { derivedStateOf { idle() } }
        val shown = image
        val needsRender = looked && (shown == null || shown.minute != minute ||
            shown.bitmap.width * 4 < width * 3)

        LaunchedEffect(lockScreen) {
            if (!looked) {
                val loaded = LockScreenThumbnails.load(context, lockScreen)
                if (loaded != null) fade.snapTo(1f)
                image = loaded
                looked = true
            }
        }
        LaunchedEffect(needsRender) {
            if (needsRender && !rendering) {
                if (shown != null) delay(Random.nextLong(REFRESH_SPREAD_MS))
                snapshotFlow { idle() }.first { it }
                rendering = true
            }
        }
        LaunchedEffect(shown != null) {
            if (shown != null) fade.animateTo(1f, tween(FADE_MS))
        }

        if (rendering && active) {
            val layer = rememberGraphicsLayer()
            LockScreenCard(
                wallpaper = lockScreen.wallpaper,
                clock = lockScreen.dynamicClock?.takeIf { it.enabled }?.large ?: lockScreen.clock,
                dynamicClock = lockScreen.dynamicClock?.enabled == true,
                extraInfo = lockScreen.extraInfo,
                depthSubject = lockScreen.depthSubject,
                presetSettings = lockScreen.settings,
                live = false,
                fixedTime = false,
                corner = corner,
                modifier = Modifier.fillMaxSize().recordInto(layer),
            )
            LaunchedEffect(layer) {
                val first = captureAfter(layer, FIRST_CAPTURE_MS)
                if (first != null) {
                    image = LockScreenThumbnails.put(context, lockScreen, first, persist = false)
                }
                onAttempted?.invoke()
                val final = captureAfter(layer, FINAL_CAPTURE_MS - FIRST_CAPTURE_MS)
                if (final != null) {
                    image = LockScreenThumbnails.put(context, lockScreen, final, persist = true)
                }
                if (image != null) rendering = false
            }
        }
        if (looked && !rendering && fade.value < 1f) {
            Box(Modifier.fillMaxSize().clip(shape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh))
        }
        if (shown != null) {
            Image(shown.bitmap, null, Modifier.fillMaxSize().graphicsLayer { alpha = fade.value },
                contentScale = ContentScale.FillBounds)
        }
    }
}

@Composable
internal fun CaptureThumbnail(lockScreen: LockScreen, layer: GraphicsLayer) {
    val context = LocalContext.current
    LaunchedEffect(lockScreen, layer) {
        captureAfter(layer, FIRST_CAPTURE_MS)
            ?.let { LockScreenThumbnails.put(context, lockScreen, it, persist = false) }
        captureAfter(layer, FINAL_CAPTURE_MS - FIRST_CAPTURE_MS)
            ?.let { LockScreenThumbnails.put(context, lockScreen, it, persist = true) }
    }
}

@Composable
internal fun rememberThumbnail(lockScreen: LockScreen, captures: Int): ImageBitmap? {
    val context = LocalContext.current
    var image by remember(lockScreen.id) {
        mutableStateOf(LockScreenThumbnails.latest(lockScreen)?.bitmap)
    }
    LaunchedEffect(lockScreen, captures) {
        LockScreenThumbnails.load(context, lockScreen)?.let { image = it.bitmap }
    }
    return image
}

@Composable
internal fun ThumbnailCapturer(
    near: List<LockScreen>,
    others: List<LockScreen>,
    width: Dp,
    height: Dp,
    corner: Dp,
    offscreenX: Int,
    idle: () -> Boolean,
    onCaptured: () -> Unit,
) {
    val context = LocalContext.current
    val minute by rememberUpdatedState(currentMinute())
    val finished = remember { mutableStateMapOf<LockScreen, Long>() }
    val partial = remember { mutableSetOf<LockScreen>() }
    val isIdle by remember(idle) { derivedStateOf { idle() } }
    var ready by remember { mutableStateOf(false) }
    LaunchedEffect(isIdle) {
        ready = false
        if (isIdle) {
            delay(CAPTURE_START_MS)
            ready = true
        }
    }
    if (!isIdle || !ready) return
    val next = near.firstOrNull { finished[it] != minute }
        ?: others.firstOrNull {
            finished[it] == null && (it in partial || LockScreenThumbnails.latest(it) == null)
        }
        ?: return
    key(next) {
        val layer = rememberGraphicsLayer()
        LockScreenCard(
            wallpaper = next.wallpaper,
            clock = next.dynamicClock?.takeIf { it.enabled }?.large ?: next.clock,
            dynamicClock = next.dynamicClock?.enabled == true,
            extraInfo = next.extraInfo,
            depthSubject = next.depthSubject,
            presetSettings = next.settings,
            live = false,
            fixedTime = false,
            corner = corner,
            modifier = Modifier
                .offset { IntOffset(offscreenX, 0) }
                .size(width, height)
                .recordInto(layer),
        )
        LaunchedEffect(layer) {
            captureAfter(layer, FIRST_CAPTURE_MS)?.let {
                partial += next
                LockScreenThumbnails.put(context, next, it, persist = false)
                onCaptured()
            }
            captureAfter(layer, FINAL_CAPTURE_MS - FIRST_CAPTURE_MS)?.let {
                LockScreenThumbnails.put(context, next, it, persist = true)
                onCaptured()
            }
            partial -= next
            finished[next] = minute
        }
    }
}

@Composable
internal fun ThumbnailCover(lockScreen: LockScreen, modifier: Modifier) {
    val cover = remember(lockScreen) { LockScreenThumbnails.latest(lockScreen) } ?: return
    val alpha = remember(lockScreen) { Animatable(1f) }
    LaunchedEffect(lockScreen) {
        delay(COVER_HOLD_MS)
        alpha.animateTo(0f, tween(FADE_MS))
    }
    if (alpha.value > 0f) {
        Image(cover.bitmap, null, modifier.graphicsLayer { this.alpha = alpha.value },
            contentScale = ContentScale.FillBounds)
    }
}
