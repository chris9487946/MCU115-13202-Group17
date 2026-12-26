package com.example.smartpomodoro

object TimerContract {
    const val ACTION_TIMER_UPDATE = "com.example.smartpomodoro.TIMER_UPDATE"
    const val ACTION_STOP_TIMER = "com.example.smartpomodoro.STOP_TIMER"
    const val EXTRA_REMAINING_MILLIS = "remaining_millis"
    const val DEFAULT_DURATION_MILLIS = 25 * 60 * 1000L
}
