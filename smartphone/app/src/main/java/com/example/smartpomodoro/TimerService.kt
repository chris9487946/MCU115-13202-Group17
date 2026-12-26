package com.example.smartpomodoro

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.CountDownTimer
import android.os.IBinder
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

class TimerService : Service() {
    private var timer: CountDownTimer? = null
    private var remainingMillis = TimerContract.DEFAULT_DURATION_MILLIS
    private var systemReceiverRegistered = false

    private val systemReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_ON -> Toast.makeText(
                    this@TimerService,
                    getString(R.string.focus_reminder, formatMinutes(remainingMillis)),
                    Toast.LENGTH_SHORT
                ).show()
                Intent.ACTION_HEADSET_PLUG -> {
                    val connected = intent.getIntExtra("state", 0) == 1
                    Toast.makeText(this@TimerService, if (connected) R.string.headset_on else R.string.headset_off, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        ContextCompat.registerReceiver(
            this,
            systemReceiver,
            IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_HEADSET_PLUG)
            },
            ContextCompat.RECEIVER_EXPORTED
        )
        systemReceiverRegistered = true
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == TimerContract.ACTION_STOP_TIMER) {
            stopSelf()
            return START_NOT_STICKY
        }
        remainingMillis = intent?.getLongExtra(
            TimerContract.EXTRA_REMAINING_MILLIS,
            TimerContract.DEFAULT_DURATION_MILLIS
        ) ?: TimerContract.DEFAULT_DURATION_MILLIS
        startForeground(NOTIFICATION_ID, buildNotification(remainingMillis))
        startTimer()
        return START_NOT_STICKY
    }

    private fun startTimer() {
        timer?.cancel()
        timer = object : CountDownTimer(remainingMillis, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                remainingMillis = millisUntilFinished
                sendTimerUpdate()
                getSystemService(NotificationManager::class.java)
                    .notify(NOTIFICATION_ID, buildNotification(millisUntilFinished))
            }

            override fun onFinish() {
                remainingMillis = 0L
                sendTimerUpdate()
                startActivity(Intent(this@TimerService, FinishActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                })
                stopSelf()
            }
        }.start()
    }

    private fun sendTimerUpdate() {
        sendBroadcast(Intent(TimerContract.ACTION_TIMER_UPDATE).apply {
            setPackage(packageName)
            putExtra(TimerContract.EXTRA_REMAINING_MILLIS, remainingMillis)
        })
    }

    private fun buildNotification(millis: Long) = NotificationCompat.Builder(this, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_timer)
        .setContentTitle(getString(R.string.notification_title))
        .setContentText(getString(R.string.focus_reminder, formatMinutes(millis)))
        .setOngoing(true)
        .setOnlyAlertOnce(true)
        .setContentIntent(PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE))
        .build()

    private fun createNotificationChannel() {
        val channel = NotificationChannel(CHANNEL_ID, getString(R.string.channel_name), NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun formatMinutes(millis: Long) = ((millis.coerceAtLeast(0L) + 59_999L) / 60_000L).toString()
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        timer?.cancel()
        if (systemReceiverRegistered) unregisterReceiver(systemReceiver)
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL_ID = "focus_timer"
        private const val NOTIFICATION_ID = 25
    }
}
