package com.example.smartcallhelper

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.TelephonyManager

/**
 * Stops an already user-started recording when a cellular call returns to IDLE.
 * This receiver never starts microphone recording.
 */
class CallStateReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != TelephonyManager.ACTION_PHONE_STATE_CHANGED) return

        val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE) ?: return
        if (state == TelephonyManager.EXTRA_STATE_IDLE && HelperRecordingService.isRecording) {
            val stopIntent = Intent(context, HelperRecordingService::class.java).apply {
                action = HelperRecordingService.ACTION_STOP
            }
            context.startService(stopIntent)
        }
    }
}
