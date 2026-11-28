package com.daz.missedcallscheduler

import android.Manifest
import android.app.AlarmManager
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.telecom.TelecomManager
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.core.app.ActivityCompat
import java.util.Calendar

class MainActivity : ComponentActivity() {
    private val prefs by lazy { getSharedPreferences("schedule", Context.MODE_PRIVATE) }
    private var hour = 4
    private var minute = 0
    private lateinit var numberInput: EditText
    private lateinit var timeLabel: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hour = prefs.getInt("hour", 4)
        minute = prefs.getInt("minute", 0)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 36, 28, 24)
        }
        root.addView(TextView(this).apply { text = "Daily Missed Call Scheduler"; textSize = 22f })
        root.addView(TextView(this).apply { text = "Offline test prototype • local daily alarm"; textSize = 14f })
        numberInput = EditText(this).apply {
            hint = "Phone number (with country code)"
            inputType = android.text.InputType.TYPE_CLASS_PHONE
            setText(prefs.getString("number", ""))
        }
        root.addView(numberInput, LinearLayout.LayoutParams(-1, -2))
        timeLabel = TextView(this).apply { textSize = 20f; setPadding(0, 24, 0, 16) }
        updateTimeLabel()
        root.addView(timeLabel)
        root.addView(Button(this).apply {
            text = "Choose time"
            setOnClickListener {
                TimePickerDialog(this@MainActivity, { _, h, m -> hour = h; minute = m; updateTimeLabel() }, hour, minute, false).show()
            }
        })
        root.addView(Button(this).apply {
            text = "Save daily schedule"
            setOnClickListener { saveSchedule() }
        })
        root.addView(Button(this).apply {
            text = "Cancel schedule"
            setOnClickListener { AlarmScheduler.cancel(this@MainActivity); prefs.edit().putBoolean("enabled", false).apply(); toast("Daily schedule cancelled") }
        })
        root.addView(TextView(this).apply {
            text = "Note: this test version starts the call but cannot safely auto-hang-up. Test with a number you control first."
            textSize = 14f
            setPadding(0, 24, 0, 0)
        })
        setContentView(root)
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CALL_PHONE), 12)
        }
    }

    private fun saveSchedule() {
        val number = numberInput.text.toString().trim()
        if (number.isBlank()) { toast("Enter a phone number"); return }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = getSystemService(AlarmManager::class.java)
            if (!manager.canScheduleExactAlarms()) {
                startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName")))
                toast("Allow exact alarms, then tap Save again")
                return
            }
        }
        prefs.edit().putString("number", number).putInt("hour", hour).putInt("minute", minute).putBoolean("enabled", true).apply()
        AlarmScheduler.scheduleNext(this, hour, minute)
        toast("Daily alarm saved for %02d:%02d".format(hour, minute))
    }

    private fun updateTimeLabel() { timeLabel.text = "Daily time: %02d:%02d".format(hour, minute) }
    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_LONG).show()
}
