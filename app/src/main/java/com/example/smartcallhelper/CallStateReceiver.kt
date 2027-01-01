package com.example.smartcallhelper

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.TelephonyManager

class CallStateReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != TelephonyManager.ACTION_PHONE_STATE_CHANGED) return

        val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE) ?: return

        // Stop only a recording that the user has already started.
        if (state == TelephonyManager.EXTRA_STATE_IDLE && HelperRecordingService.isRecording) {
            val stopIntent = Intent(context, HelperRecordingService::class.java).apply {
                action = HelperRecordingService.ACTION_STOP
            }
            context.startService(stopIntent)
        }
    }
}
