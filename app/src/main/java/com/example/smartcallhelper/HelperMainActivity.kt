package com.example.smartcallhelper

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

class HelperMainActivity : ComponentActivity() {

    companion object {
        const val ACTION_START_RECORDING = "com.example.smartcallhelper.START_RECORDING"
    }

    private var pendingRecordingLabel: String? = null

    private val permissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results[Manifest.permission.RECORD_AUDIO] == true) {
            pendingRecordingLabel?.let { startUserRequestedRecording(it) }
        }
        pendingRecordingLabel = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (intent?.action == ACTION_START_RECORDING) {
            val label = intent.getStringExtra(HelperRecordingService.EXTRA_LABEL) ?: "Call"
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED
            ) {
                startUserRequestedRecording(label)
            } else {
                pendingRecordingLabel = label
                requestNeededPermissions()
            }
        } else {
            requestNeededPermissions()
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(64, 120, 64, 64)
        }

        val title = TextView(this).apply {
            text = "Smart Call Helper"
            textSize = 24f
        }

        val info = TextView(this).apply {
            text = "\nEnable Accessibility Service to receive reminders when WhatsApp, Messenger, Telegram, Viber, or Phone is opened.\n\nRecording starts only after you tap Start Recording. The app records microphone input; Android may not provide the other caller's audio. Get consent from everyone involved.\n"
            textSize = 15f
        }

        val openButton = Button(this).apply {
            text = "Enable Accessibility Service"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        layout.addView(title)
        layout.addView(info)
        layout.addView(openButton)
        setContentView(layout)
    }

    private fun requestNeededPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.READ_PHONE_STATE
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions += Manifest.permission.POST_NOTIFICATIONS
        }
        permissionsLauncher.launch(permissions.toTypedArray())
    }

    private fun startUserRequestedRecording(label: String) {
        val serviceIntent = Intent(this, HelperRecordingService::class.java).apply {
            action = HelperRecordingService.ACTION_START
            putExtra(HelperRecordingService.EXTRA_LABEL, label)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            ContextCompat.startForegroundService(this, serviceIntent)
        } else {
            startService(serviceIntent)
        }
    }
}
