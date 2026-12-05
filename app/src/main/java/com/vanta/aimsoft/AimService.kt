package com.vanta.aimsoft

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Context
import android.graphics.Path
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import java.util.concurrent.atomic.AtomicBoolean

class AimService : AccessibilityService() {

    companion object {
        @Volatile var instance: AimService? = null
        private const val FF_PKG = "com.dts.freefireth"
        private const val FF_MAX_PKG = "com.dts.freefiremax"
        private const val DRAG_MS = 120L
        private const val PUSH_MS = 90L
    }

    private val main = Handler(Looper.getMainLooper())
    private val busy = AtomicBoolean(false)
    private var overlayView: TouchOverlay? = null
    private val wm by lazy { getSystemService(Context.WINDOW_SERVICE) as WindowManager }
    private var gameForeground = false

    override fun onServiceConnected() {
        instance = this
        attachOverlay()
    }

    private fun attachOverlay() {
        if (overlayView != null) return
        if (!android.provider.Settings.canDrawOverlays(this)) return

        val dm = resources.displayMetrics
        val w = (dm.widthPixels * 0.22f).toInt().coerceAtLeast(180)
        val h = (dm.heightPixels * 0.22f).toInt().coerceAtLeast(300)

        val view = TouchOverlay(this)
        val params = WindowManager.LayoutParams(
            w, h,
            if (Build.VERSION.SDK_INT >= 26)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.END
            x = 60
            y = 260
        }

        view.onDrag = { sx, sy, ex, ey -> handleDrag(sx, sy, ex, ey) }
        view.onTap = { x, y -> handleTap(x, y) }

        wm.addView(view, params)
        overlayView = view
        view.visibility = if (gameForeground) android.view.View.VISIBLE else android.view.View.GONE
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        val isGame = pkg == FF_PKG || pkg == FF_MAX_PKG
        if (isGame != gameForeground) {
            gameForeground = isGame
            overlayView?.visibility = if (isGame) android.view.View.VISIBLE else android.view.View.GONE
        }
    }

    // Dj kéo trong vùng overlay → app cộng thêm lực đẩy phụ theo boost
    private fun handleDrag(sx: Float, sy: Float, ex: Float, ey: Float) {
        if (!gameForeground) return
        if (!busy.compareAndSet(false, true)) return

        val boost = Prefs.boost(this)
        val dy = ey - sy
        val push = (dy * boost).coerceIn(-320f, 320f)
        val finalY = ey + push

        val path = Path().apply {
            moveTo(sx, sy)
            lineTo(ex, finalY)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, DRAG_MS))
            .build()

        dispatchGesture(gesture, callback(), main)
    }

    // Dj chạm nhẹ (không kéo) → đẩy tâm lên ngực
    private fun handleTap(x: Float, y: Float) {
        if (!gameForeground) return
        if (!busy.compareAndSet(false, true)) return

        val dm = resources.displayMetrics
        val screenH = dm.heightPixels.toFloat()
        val chestY = screenH * Prefs.chestRatio(this)

        val fromY = y.coerceAtLeast(chestY + 40f)
        val path = Path().apply {
            moveTo(x, fromY)
            lineTo(x, chestY)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, PUSH_MS))
            .build()

        dispatchGesture(gesture, callback(), main)
    }

    private fun callback() = object : GestureResultCallback() {
        override fun onCompleted(g: GestureDescription?) { busy.set(false) }
        override fun onCancelled(g: GestureDescription?) { busy.set(false) }
    }

    override fun onInterrupt() { busy.set(false) }

    override fun onDestroy() {
        instance = null
        overlayView?.let {
            try { wm.removeView(it) } catch (_: Exception) {}
        }
        overlayView = null
        super.onDestroy()
    }
}
