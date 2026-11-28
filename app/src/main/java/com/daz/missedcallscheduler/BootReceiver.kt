package com.daz.missedcallscheduler

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val prefs = context.getSharedPreferences("schedule", Context.MODE_PRIVATE)
        if (prefs.getBoolean("enabled", false)) {
            AlarmScheduler.scheduleNext(context, prefs.getInt("hour", 4), prefs.getInt("minute", 0))
        }
    }
}
