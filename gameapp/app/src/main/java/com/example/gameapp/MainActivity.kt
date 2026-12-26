package com.example.gameapp

import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import com.example.gameapp.system.NetworkStatusReceiver
import com.example.gameapp.ui.WebGameHubApp
import com.example.gameapp.ui.theme.GameappTheme

class MainActivity : ComponentActivity() {

    private val networkReceiver = NetworkStatusReceiver()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.WHITE,
                android.graphics.Color.WHITE
            )
        )

        ContextCompat.registerReceiver(
            this,
            networkReceiver,
            IntentFilter(NetworkStatusReceiver.ACTION_NETWORK_STATE_REFRESH),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        NetworkStatusReceiver.startMonitoring(this)

        setContent {
            GameappTheme {
                WebGameHubApp()
            }
        }
    }

    override fun onDestroy() {
        NetworkStatusReceiver.stopMonitoring(this)
        runCatching { unregisterReceiver(networkReceiver) }
        super.onDestroy()
    }
}
