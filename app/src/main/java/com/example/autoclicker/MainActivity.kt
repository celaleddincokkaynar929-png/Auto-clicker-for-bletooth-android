package com.example.autoclicker

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.buttonOpenSettings).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        // Durum yazısına dokununca test tıklaması yapılır
        findViewById<TextView>(R.id.textStatus).setOnClickListener {
            val service = ClickService.instance
            if (service == null) {
                Toast.makeText(this, "Servis açık değil", Toast.LENGTH_SHORT).show()
            } else {
                service.testTapAfterDelay()
                moveTaskToBack(true)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val status = findViewById<TextView>(R.id.textStatus)
        status.text = if (isServiceEnabled()) {
            "Servis açık. Test için buraya dokunun."
        } else {
            "Servis kapalı. Erişilebilirlik ayarlarından açın."
        }
    }

    private fun isServiceEnabled(): Boolean {
        val enabled = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val expected = ComponentName(this, ClickService::class.java).flattenToString()
        return enabled.split(':').any { it.equals(expected, ignoreCase = true) }
    }
}
