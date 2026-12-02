package com.example.autoclicker

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.annotation.SuppressLint
import android.graphics.Path
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.TextView

class ClickService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var clicking = false
    private var tapX = 540f
    private var tapY = 1000f
    private var windowManager: WindowManager? = null
    private var overlay: TextView? = null

    private val tapRunnable = object : Runnable {
        override fun run() {
            if (!clicking) return
            tap()
            handler.postDelayed(this, INTERVAL_MS)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        addOverlay()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Olayları kullanmıyoruz
    }

    override fun onInterrupt() {
        stopClicking()
    }

    override fun onDestroy() {
        stopClicking()
        removeOverlay()
        super.onDestroy()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun addOverlay() {
        val view = TextView(this).apply {
            text = "BAS"
            gravity = Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(0xCC333333.toInt())
            setTextSize(16f)
            setPadding(40, 30, 40, 30)
            setOnTouchListener { _, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> startClicking()
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> stopClicking()
                }
                true
            }
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 20
            y = 200
        }

        windowManager?.addView(view, params)
        overlay = view
    }

    private fun removeOverlay() {
        overlay?.let { view -> runCatching { windowManager?.removeView(view) } }
        overlay = null
    }

    private fun startClicking() {
        if (clicking) return
        val prefs = getSharedPreferences(MainActivity.PREFS, MODE_PRIVATE)
        tapX = prefs.getInt(MainActivity.KEY_X, 540).toFloat()
        tapY = prefs.getInt(MainActivity.KEY_Y, 1000).toFloat()
        clicking = true
        handler.post(tapRunnable)
    }

    private fun stopClicking() {
        clicking = false
        handler.removeCallbacks(tapRunnable)
    }

    private fun tap() {
        val path = Path().apply { moveTo(tapX, tapY) }
        val stroke = GestureDescription.StrokeDescription(path, 0L, 10L)
        dispatchGesture(GestureDescription.Builder().addStroke(stroke).build(), null, null)
    }

    companion object {
        // 50 ms aralık = saniyede en fazla 20 tıklama
        private const val INTERVAL_MS = 50L
    }
}
