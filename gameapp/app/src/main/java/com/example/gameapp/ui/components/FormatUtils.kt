package com.example.gameapp.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.gameapp.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatTimestamp(timestampMs: Long): String {
    if (timestampMs <= 0L) return "尚無紀錄"
    val formatter = SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.TAIWAN)
    return formatter.format(Date(timestampMs))
}

fun formatRelativeTime(timestampMs: Long): String {
    if (timestampMs <= 0L) return "剛剛"
    val diffSec = (System.currentTimeMillis() - timestampMs) / 1000L
    return when {
        diffSec < 60 -> "剛剛"
        diffSec < 3600 -> "${diffSec / 60} 分鐘前"
        diffSec < 86400 -> "${diffSec / 3600} 小時前"
        else -> SimpleDateFormat("MM/dd HH:mm", Locale.TAIWAN).format(Date(timestampMs))
    }
}

fun formatDuration(totalSeconds: Long): String {
    if (totalSeconds <= 0L) return "0 秒"
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return when {
        hours > 0 -> "${hours}時 ${minutes}分 ${seconds}秒"
        minutes > 0 -> "${minutes}分 ${seconds}秒"
        else -> "${seconds}秒"
    }
}

fun gameDrawableRes(imageKey: String): Int = when (imageKey) {
    "among_us" -> R.drawable.game_among_us
    "slither_io" -> R.drawable.game_slither_io
    "cookie_clicker" -> R.drawable.game_cookie_clicker
    "paper_io" -> R.drawable.game_paper_io
    else -> R.drawable.game_among_us
}

fun openUrlInBrowser(context: Context, url: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(context, "無法開啟瀏覽器：$url", Toast.LENGTH_SHORT).show()
    }
}

fun searchGameOnWeb(context: Context, query: String) {
    val cleanQuery = query.trim().ifEmpty { "熱門網頁遊戲" }
    val encoded = Uri.encode("$cleanQuery 網頁遊戲")
    openUrlInBrowser(context, "https://www.google.com/search?q=$encoded")
}
