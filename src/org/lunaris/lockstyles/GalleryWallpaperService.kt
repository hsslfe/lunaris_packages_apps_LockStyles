package org.lunaris.lockstyles

import android.app.WallpaperManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.service.wallpaper.WallpaperService
import android.util.Log
import android.view.SurfaceHolder
import org.lunaris.lockstyles.GalleryWallpaper.Kind
import org.lunaris.lockstyles.GalleryWallpaper.Shuffle
import java.util.Calendar

class GalleryWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = GalleryEngine()

    private inner class GalleryEngine : Engine() {
        override fun shouldZoomOutWallpaper(): Boolean = true

        private val thread = HandlerThread("GalleryWallpaper").apply { start() }
        private val handler = Handler(thread.looper)
        private val store = GalleryStore.get(this@GalleryWallpaperService)
        private val drawFrame = Runnable { draw() }
        private val onStoreChanged: () -> Unit = { handler.post(drawFrame) }
        private val screenOffReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (!isPreview) maybeAdvanceShuffle(onLock = true)
            }
        }
        private var visible = false
        private var width = 0
        private var height = 0

        private val forLock: Boolean
            get() = (wallpaperFlags and WallpaperManager.FLAG_LOCK) != 0

        private val wallpaper: GalleryWallpaper?
            get() = store.liveWallpaper(forLock) ?: store.liveWallpaper(!forLock)

        override fun onCreate(surfaceHolder: SurfaceHolder) {
            super.onCreate(surfaceHolder)
            store.addListener(onStoreChanged)
            prefetchWeb()
            registerReceiver(screenOffReceiver, IntentFilter(Intent.ACTION_SCREEN_OFF), null, handler)
        }

        override fun onDestroy() {
            unregisterReceiver(screenOffReceiver)
            store.removeListener(onStoreChanged)
            handler.removeCallbacksAndMessages(null)
            thread.quitSafely()
            super.onDestroy()
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, w: Int, h: Int) {
            super.onSurfaceChanged(holder, format, w, h)
            width = w
            height = h
            handler.post(drawFrame)
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            if (visible) {
                prefetchWeb()
                maybeAdvanceShuffle(onLock = false)
                handler.post(drawFrame)
            } else {
                handler.removeCallbacks(drawFrame)
            }
        }

        override fun onCommand(action: String?, x: Int, y: Int, z: Int, extras: Bundle?,
                resultRequested: Boolean): Bundle? {
            val shuffle = wallpaper
            if (action == WallpaperManager.COMMAND_TAP && shuffle?.shuffles == true &&
                    shuffle.shuffle == Shuffle.ON_TAP) {
                advanceShuffle(shuffle)
                handler.post(drawFrame)
            }
            return null
        }

        private fun prefetchWeb() {
            if (wallpaper?.kind == Kind.WEB) WebShuffle.prefetch(this@GalleryWallpaperService)
        }

        private fun maybeAdvanceShuffle(onLock: Boolean) {
            val shuffle = wallpaper?.takeIf { it.shuffles } ?: return
            val now = System.currentTimeMillis()
            val due = when (shuffle.shuffle) {
                Shuffle.ON_LOCK -> onLock
                Shuffle.TIMER -> !onLock && now - store.shuffleChangedAt >= shuffle.intervalMs
                Shuffle.DAILY -> !onLock && dayOf(now) != dayOf(store.shuffleChangedAt)
                Shuffle.ON_TAP -> false
            }
            if (due) advanceShuffle(shuffle)
        }

        private fun advanceShuffle(shuffle: GalleryWallpaper) {
            if (shuffle.kind == Kind.WEB) WebShuffle.advance(this@GalleryWallpaperService)
            store.shuffleIndex = store.shuffleIndex + 1
            store.shuffleChangedAt = System.currentTimeMillis()
        }

        private fun dayOf(ms: Long) =
            Calendar.getInstance().apply { timeInMillis = ms }.get(Calendar.DAY_OF_YEAR)

        private fun draw() {
            handler.removeCallbacks(drawFrame)
            val spec = wallpaper ?: return
            if (width == 0 || height == 0) return
            if (visible) maybeAdvanceShuffle(onLock = false)
            val holder = surfaceHolder
            val canvas = try {
                holder.lockHardwareCanvas()
            } catch (e: IllegalStateException) {
                Log.w(TAG, "Surface not ready", e)
                null
            } ?: return
            try {
                GalleryRenderer.draw(this@GalleryWallpaperService, canvas, spec, width,
                    height, shuffleIndex = store.shuffleIndex)
            } finally {
                holder.unlockCanvasAndPost(canvas)
            }
            ClockGlassWallpaperProvider.notifyFrame(this@GalleryWallpaperService)
            if (!visible) return
            if (spec.shuffles && spec.shuffle == Shuffle.TIMER) {
                val delay = (spec.intervalMs - (System.currentTimeMillis() - store.shuffleChangedAt))
                    .coerceIn(1_000L, spec.intervalMs)
                handler.postDelayed(drawFrame, delay)
            }
        }
    }

    companion object {
        private const val TAG = "GalleryWallpaper"
    }
}
