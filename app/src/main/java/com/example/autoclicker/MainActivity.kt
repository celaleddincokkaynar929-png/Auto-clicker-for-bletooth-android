package com.example.autoclicker

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val editX = findViewById<EditText>(R.id.editX)
        val editY = findViewById<EditText>(R.id.editY)

        editX.setText(prefs.getInt(KEY_X, 540).toString())
        editY.setText(prefs.getInt(KEY_Y, 1000).toString())

        findViewById<Button>(R.id.buttonOpenSettings).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        findViewById<Button>(R.id.buttonSave).setOnClickListener {
            val x = editX.text.toString().toIntOrNull()
            val y = editY.text.toString().toIntOrNull()
            if (x == null || y == null) {
                Toast.makeText(this, "Geçerli sayılar girin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            prefs.edit().putInt(KEY_X, x).putInt(KEY_Y, y).apply()
            Toast.makeText(this, "Kaydedildi", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        val status = findViewById<TextView>(R.id.textStatus)
        status.text = if (isServiceEnabled()) {
            "Servis açık"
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

    companion object {
        const val PREFS = "autoclicker"
        const val KEY_X = "x"
        const val KEY_Y = "y"
    }
}
