package com.daz.missedcallscheduler

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.telecom.TelecomManager

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val prefs = context.getSharedPreferences("schedule", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("enabled", false)) return
        val number = prefs.getString("number", null) ?: return
        val hour = prefs.getInt("hour", 4)
        val minute = prefs.getInt("minute", 0)
        AlarmScheduler.scheduleNext(context, hour, minute)
        if (context.checkSelfPermission(Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) return
        try {
            val telecom = context.getSystemService(Context.TELECOM_SERVICE) as TelecomManager
            telecom.placeCall(Uri.fromParts("tel", number, null), null)
        } catch (_: Exception) {
            // Device/OS restrictions may block background call initiation; tomorrow's alarm remains scheduled.
        }
    }
}
