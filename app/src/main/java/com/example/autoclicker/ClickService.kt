package com.example.autoclicker

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.annotation.SuppressLint
import android.graphics.Path
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.InputDevice
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.TextView

class ClickService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var windowManager: WindowManager? = null
    private var toggleButton: TextView? = null
    private var buttonParams: WindowManager.LayoutParams? = null
    private var captureView: View? = null

    private var modeOn = false      // tam ekran modu açık mı
    private var pressing = false    // fare sol tuşu basılı mı
    private var tapX = 0f
    private var tapY = 0f

    private val tapRunnable = object : Runnable {
        override fun run() {
            if (!pressing) return
            tap()
            handler.postDelayed(this, INTERVAL_MS)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        addToggleButton()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Olayları kullanmıyoruz
    }

    override fun onInterrupt() {
        stopPressing()
    }

    override fun onDestroy() {
        stopPressing()
        removeCapture()
        toggleButton?.let { runCatching { windowManager?.removeView(it) } }
        toggleButton = null
        super.onDestroy()
    }

    // Ekranın sol üstündeki düğme: her zaman en üstte kalır
    private fun addToggleButton() {
        val button = TextView(this).apply {
            text = "BAŞLAT"
            gravity = Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(0xCC333333.toInt())
            setTextSize(16f)
            setPadding(40, 30, 40, 30)
            setOnClickListener { toggleMode() }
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
        buttonParams = params
        windowManager?.addView(button, params)
        toggleButton = button
    }

    private fun toggleMode() {
        modeOn = !modeOn
        if (modeOn) {
            addCapture()
        } else {
            stopPressing()
            removeCapture()
        }
        toggleButton?.text = if (modeOn) "DURDUR" else "BAŞLAT"
    }

    // Tam ekran şeffaf katman: fare sol tuşunun basıldığı yeri yakalar
    @SuppressLint("ClickableViewAccessibility")
    private fun addCapture() {
        if (captureView != null) return
        val view = View(this).apply {
            setOnTouchListener { _, event ->
                // Sadece gerçek fare tıklamalarını dikkate al
                if (event.isFromSource(InputDevice.SOURCE_MOUSE)) {
                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN -> {
                            tapX = event.rawX
                            tapY = event.rawY
                            startPressing()
                        }
                        MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> stopPressing()
                    }
                }
                true
            }
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )
        windowManager?.addView(view, params)
        captureView = view

        // Düğmeyi tam ekran katmanın üstüne taşı ki hâlâ dokunulabilsin
        val button = toggleButton
        val bp = buttonParams
        if (button != null && bp != null) {
            windowManager?.removeView(button)
            windowManager?.addView(button, bp)
        }
    }

    private fun removeCapture() {
        captureView?.let { runCatching { windowManager?.removeView(it) } }
        captureView = null
    }

    private fun startPressing() {
        if (pressing) return
        pressing = true
        handler.post(tapRunnable)
    }

    private fun stopPressing() {
        pressing = false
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
