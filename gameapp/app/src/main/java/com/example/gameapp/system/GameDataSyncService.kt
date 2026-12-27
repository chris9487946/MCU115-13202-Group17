package com.example.gameapp.system

import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import com.example.gameapp.data.GameRepository
import java.util.concurrent.Executors

/**
 * Background Service that refreshes game article records through the ContentProvider
 * on a worker thread and notifies active screens via a local broadcast.
 */
class GameDataSyncService : Service() {

    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        executor.execute {
            val now = System.currentTimeMillis()
            val network = NetworkStatusReceiver.queryCurrentStatus(this)
            val repo = GameRepository(this)
            val updatedRows = repo.refreshGamesTimestamp(now)

            // Brief delay so the background sync indicator is perceptible during demos
            Thread.sleep(600L)

            val message = if (network.isConnected) {
                "已透過背景服務更新 $updatedRows 筆遊戲資料"
            } else {
                "目前離線，已快取並標記 $updatedRows 筆本機遊戲資料"
            }

            mainHandler.post {
                val broadcast = Intent(ACTION_DATA_UPDATED).apply {
                    setPackage(packageName)
                    putExtra(EXTRA_SYNCED_AT, now)
                    putExtra(EXTRA_MESSAGE, message)
                    putExtra(EXTRA_UPDATED_COUNT, updatedRows)
                }
                sendBroadcast(broadcast)
                stopSelf(startId)
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_DATA_UPDATED = "com.example.gameapp.ACTION_DATA_UPDATED"
        const val EXTRA_SYNCED_AT = "extra_synced_at"
        const val EXTRA_MESSAGE = "extra_message"
        const val EXTRA_UPDATED_COUNT = "extra_updated_count"
    }
}
