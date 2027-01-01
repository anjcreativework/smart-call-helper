package com.example.smartcallhelper

import android.accessibilityservice.AccessibilityService
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.view.accessibility.AccessibilityEvent
import androidx.core.app.NotificationCompat

class CallAccessibilityService : AccessibilityService() {

    private val channelId = "CallPromptChannel"
    private val notificationId = 2001
    private var lastPromptPackage: String? = null
    private var lastPromptAt = 0L

    private val targetPackages = setOf(
        "com.whatsapp",
        "com.whatsapp.w4b",
        "com.facebook.orca",
        "org.telegram.messenger",
        "com.viber.voip",
        "com.google.android.dialer",
        "com.samsung.android.incallui"
    )

    override fun onServiceConnected() {
        super.onServiceConnected()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Call Recording Prompts",
                NotificationManager.IMPORTANCE_HIGH
            )
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString() ?: return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        if (pkg !in targetPackages) return

        // Avoid repeatedly posting the same prompt for rapid window events.
        val now = System.currentTimeMillis()
        if (pkg == lastPromptPackage && now - lastPromptAt < 15_000L) return
        lastPromptPackage = pkg
        lastPromptAt = now

        val label = when {
            pkg.contains("whatsapp") -> "WhatsApp"
            pkg.contains("orca") -> "Messenger"
            pkg.contains("telegram") -> "Telegram"
            pkg.contains("viber") -> "Viber"
            else -> "Phone"
        }
        showStartPrompt(label)
    }

    private fun showStartPrompt(label: String) {
        val startIntent = Intent(this, HelperRecordingService::class.java).apply {
            action = HelperRecordingService.ACTION_START
            putExtra(HelperRecordingService.EXTRA_LABEL, label)
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or
            (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        val startPending = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            PendingIntent.getForegroundService(this, 0, startIntent, flags)
        } else {
            PendingIntent.getService(this, 0, startIntent, flags)
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("$label Call Detected")
            .setContentText("Tap Start Recording only if you have permission from everyone involved.")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .addAction(
                android.R.drawable.ic_media_play,
                "Start Recording",
                startPending
            )
            .setAutoCancel(true)
            .build()

        getSystemService(NotificationManager::class.java)
            .notify(notificationId, notification)
    }

    override fun onInterrupt() {}
}
