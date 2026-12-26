package com.example.gameapp.data

data class Game(
    val id: Long,
    val title: String,
    val rating: Double,
    val ratingCount: String,
    val category: String,
    val shortDescription: String,
    val features: List<String>,
    val gameplay: String,
    val url: String,
    val imageKey: String,
    val updatedAt: Long
)

data class User(
    val id: Long,
    val displayName: String,
    val email: String,
    val lastLoginAt: Long,
    val createdAt: Long
)

data class CommentItem(
    val id: Long,
    val userId: Long,
    val authorName: String,
    val gameId: Long,
    val gameTitle: String,
    val content: String,
    val createdAt: Long
)

data class LoginRecord(
    val id: Long,
    val userId: Long,
    val loginAt: Long,
    val logoutAt: Long
)

data class PageDurationSummary(
    val pageName: String,
    val totalSeconds: Long
)

enum class AppTab(val routeKey: String, val label: String) {
    HOME("home", "首頁"),
    FAVORITES("favorites", "收藏"),
    COMMENTS("comments", "留言"),
    PROFILE("profile", "我的")
}

data class NetworkStatus(
    val isConnected: Boolean = true,
    val transportLabel: String = "已連線",
    val justChanged: Boolean = false
)

data class SyncStatus(
    val isSyncing: Boolean = false,
    val lastSyncedAt: Long = 0L,
    val lastMessage: String = "尚未同步"
)
