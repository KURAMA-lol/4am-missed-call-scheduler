package com.daz.missedcallscheduler

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.telecom.TelecomManager
import android.widget.Toast
import androidx.core.content.ContextCompat

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val prefs = context.getSharedPreferences("schedule", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("enabled", false)) return
        val number = prefs.getString("number", null) ?: return
        val hour = prefs.getInt("hour", 4)
        val minute = prefs.getInt("minute", 0)
        // Schedule tomorrow before starting the outgoing call, so the recurrence is retained.
        AlarmScheduler.scheduleNext(context, hour, minute)
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) return
        try {
            val telecom = context.getSystemService(Context.TELECOM_SERVICE) as TelecomManager
            telecom.placeCall(Uri.fromParts("tel", number, null), null)
        } catch (_: Exception) {
            // Device/OS call-launch restrictions can prevent background calling; next daily alarm remains scheduled.
        }
    }
}
