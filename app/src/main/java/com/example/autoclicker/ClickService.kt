package com.example.autoclicker

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

class ClickService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Kullanılmıyor
    }

    override fun onInterrupt() {
        // Kullanılmıyor
    }

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    // 3 saniye sonra ekranın ortasına tek dokunuş gönderir
    fun testTapAfterDelay() {
        toast("3 saniye içinde hedef uygulamaya geçin")
        handler.postDelayed({ testTap() }, 3000L)
    }

    private fun testTap() {
        val metrics = resources.displayMetrics
        val x = metrics.widthPixels / 2f
        val y = metrics.heightPixels / 2f
        val path = Path().apply { moveTo(x, y) }
        val stroke = GestureDescription.StrokeDescription(path, 0L, 50L)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()

        val accepted = dispatchGesture(gesture, object : AccessibilityService.GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) {
                toast("Test: tıklama tamamlandı")
            }

            override fun onCancelled(gestureDescription: GestureDescription?) {
                toast("Test: tıklama iptal edildi")
            }
        }, null)

        toast("Test: sistem gönderimi kabul etti mi = $accepted")
    }

    private fun toast(message: String) {
        handler.post {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        }
    }

    companion object {
        var instance: ClickService? = null
    }
}
