package com.example.smartpomodoro

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {
    private lateinit var timeText: TextView
    private lateinit var statusText: TextView
    private lateinit var startButton: Button
    private lateinit var stopButton: Button
    private var receiverRegistered = false

    private val timerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val remaining = intent?.getLongExtra(TimerContract.EXTRA_REMAINING_MILLIS, 0L) ?: 0L
            showTime(remaining)
            showRunningState(remaining > 0)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        timeText = findViewById(R.id.timeText)
        statusText = findViewById(R.id.statusText)
        startButton = findViewById(R.id.startButton)
        stopButton = findViewById(R.id.stopButton)

        showTime(TimerContract.DEFAULT_DURATION_MILLIS)
        showRunningState(false)
        requestNotificationPermission()

        startButton.setOnClickListener {
            val serviceIntent = Intent(this, TimerService::class.java).apply {
                putExtra(TimerContract.EXTRA_REMAINING_MILLIS, TimerContract.DEFAULT_DURATION_MILLIS)
            }
            ContextCompat.startForegroundService(this, serviceIntent)
            showRunningState(true)
        }
        stopButton.setOnClickListener {
            stopService(Intent(this, TimerService::class.java))
            showTime(TimerContract.DEFAULT_DURATION_MILLIS)
            showRunningState(false)
        }
    }

    override fun onStart() {
        super.onStart()
        val filter = IntentFilter(TimerContract.ACTION_TIMER_UPDATE)
        ContextCompat.registerReceiver(this, timerReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        receiverRegistered = true
    }

    override fun onStop() {
        if (receiverRegistered) {
            unregisterReceiver(timerReceiver)
            receiverRegistered = false
        }
        super.onStop()
    }

    private fun showTime(millis: Long) {
        val seconds = (millis.coerceAtLeast(0L) + 999L) / 1000L
        timeText.text = getString(R.string.time_format, seconds / 60, seconds % 60)
    }

    private fun showRunningState(running: Boolean) {
        statusText.setText(if (running) R.string.focusing else R.string.ready)
        statusText.setTextColor(ContextCompat.getColor(this, if (running) R.color.red else R.color.green))
        startButton.isEnabled = !running
        stopButton.isEnabled = running
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
        }
    }
}
