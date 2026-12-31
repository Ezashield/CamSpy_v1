package com.example.camspy

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private val perms = listOf(
        Manifest.permission.CAMERA
    ) + if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
        listOf(Manifest.permission.POST_NOTIFICATIONS) else emptyList()

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        setContentView(R.layout.activity_main)

        val etUrl = findViewById<EditText>(R.id.etUrl)
        val btnStart = findViewById<Button>(R.id.btnStart)
        val btnStop = findViewById<Button>(R.id.btnStop)
        val tvInfo = findViewById<TextView>(R.id.tvInfo)

        val prefs = getSharedPreferences("cfg", MODE_PRIVATE)
        etUrl.setText(prefs.getString("base_url", "http://127.0.0.1:8080"))

        btnStart.setOnClickListener {
            prefs.edit().putString("base_url", etUrl.text.toString().trim()).apply()
            if (!hasPerms()) {
                ActivityCompat.requestPermissions(this, perms.toTypedArray(), 1)
                return@setOnClickListener
            }
            ContextCompat.startForegroundService(this, Intent(this, CameraService::class.java))
            tvInfo.text = "▶️ Service jalan — cek notifikasi"
        }

        btnStop.setOnClickListener {
            stopService(Intent(this, CameraService::class.java))
            tvInfo.text = "⏹️ Stop"
        }

        val info = DeviceInfo.snapshot(this)
        tvInfo.text = "Device: ${info.optString("model")}\n" +
                      "ID: ${info.optString("device_id")}\n" +
                      "Battery: ${info.optInt("battery")}%"
    }

    private fun hasPerms() = perms.all {
        ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
    }
}
