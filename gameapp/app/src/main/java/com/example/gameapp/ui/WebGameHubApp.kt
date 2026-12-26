package com.example.gameapp.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.gameapp.data.AppTab
import com.example.gameapp.data.AuthResult
import com.example.gameapp.data.Game
import com.example.gameapp.data.GameRepository
import com.example.gameapp.data.SyncStatus
import com.example.gameapp.system.GameDataSyncService
import com.example.gameapp.system.NetworkStatusReceiver
import com.example.gameapp.ui.components.WebGameBottomBar
import com.example.gameapp.ui.screens.CommentsScreen
import com.example.gameapp.ui.screens.FavoritesScreen
import com.example.gameapp.ui.screens.GameDetailScreen
import com.example.gameapp.ui.screens.HomeScreen
import com.example.gameapp.ui.screens.ProfileAuthScreen

private sealed class AppRoute {
    data class Tab(val tab: AppTab) : AppRoute()
    data class Detail(val gameId: Long) : AppRoute()
}

@Composable
fun WebGameHubApp() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val repository = remember { GameRepository(context) }

    var games by remember { mutableStateOf(repository.getAllGames()) }
    val categories = remember(games) { repository.getGameCategories(games) }

    var currentUser by remember { mutableStateOf(repository.getCurrentUser()) }
    var favoriteIds by remember(currentUser) {
        mutableStateOf(
            currentUser?.let { repository.getFavoriteGameIds(it.id) } ?: emptySet()
        )
    }
    var comments by remember(games) { mutableStateOf(repository.getAllComments(games)) }
    var pageDurations by remember(currentUser) {
        mutableStateOf(
            currentUser?.let { repository.getPageDurationSummaries(it.id) } ?: emptyList()
        )
    }
    var loginHistory by remember(currentUser) {
        mutableStateOf(
            currentUser?.let { repository.getLoginHistory(it.id) } ?: emptyList()
        )
    }

    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var selectedGameId by remember { mutableStateOf<Long?>(null) }
    var commentInitialGameId by remember { mutableLongStateOf(0L) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("全部分類") }
    var authError by remember { mutableStateOf<String?>(null) }

    val networkStatus by NetworkStatusReceiver.networkStatus.collectAsState()
    var syncStatus by remember {
        mutableStateOf(
            SyncStatus(
                isSyncing = false,
                lastSyncedAt = repository.getLastSyncTime(),
                lastMessage = if (repository.getLastSyncTime() > 0L) "資料已是最新狀態" else "準備同步背景資料"
            )
        )
    }

    fun startBackgroundSync() {
        syncStatus = syncStatus.copy(isSyncing = true, lastMessage = "背景服務正在更新文章資料...")
        val intent = Intent(context, GameDataSyncService::class.java)
        runCatching { context.startService(intent) }
    }

    fun refreshProfileStats() {
        currentUser?.let { user ->
            pageDurations = repository.getPageDurationSummaries(user.id)
            loginHistory = repository.getLoginHistory(user.id)
        }
    }

    // Listen to local broadcast from GameDataSyncService
    DisposableEffect(context) {
        val syncReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent?) {
                if (intent?.action == GameDataSyncService.ACTION_DATA_UPDATED) {
                    games = repository.getAllGames()
                    comments = repository.getAllComments(games)
                    val syncedAt = intent.getLongExtra(
                        GameDataSyncService.EXTRA_SYNCED_AT,
                        System.currentTimeMillis()
                    )
                    val msg = intent.getStringExtra(GameDataSyncService.EXTRA_MESSAGE) ?: "背景更新完成"
                    syncStatus = SyncStatus(
                        isSyncing = false,
                        lastSyncedAt = syncedAt,
                        lastMessage = msg
                    )
                }
            }
        }
        ContextCompat.registerReceiver(
            context,
            syncReceiver,
            IntentFilter(GameDataSyncService.ACTION_DATA_UPDATED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        onDispose {
            runCatching { context.unregisterReceiver(syncReceiver) }
        }
    }

    // Trigger initial background sync on first launch
    LaunchedEffect(Unit) {
        startBackgroundSync()
    }

    // Track per-page dwell time and persist to SQLite via ContentProvider
    val activePageLabel = remember(currentTab, selectedGameId, games) {
        val detailId = selectedGameId
        if (detailId != null) {
            val gameName = games.find { it.id == detailId }?.title ?: "遊戲詳情"
            "詳情：$gameName"
        } else {
            currentTab.label
        }
    }
    var activePageStartedAt by remember { mutableLongStateOf(System.currentTimeMillis()) }

    fun flushCurrentPageDuration() {
        val now = System.currentTimeMillis()
        val elapsedSec = ((now - activePageStartedAt) / 1000L).coerceAtLeast(0L)
        activePageStartedAt = now
        val user = currentUser
        if (user != null && elapsedSec > 0L) {
            repository.recordPageVisit(user.id, activePageLabel, elapsedSec)
            pageDurations = repository.getPageDurationSummaries(user.id)
        }
    }

    // Record duration when switching away from a page
    DisposableEffect(activePageLabel, currentUser?.id) {
        val startedAt = System.currentTimeMillis()
        activePageStartedAt = startedAt
        onDispose {
            val user = currentUser
            val elapsedSec = ((System.currentTimeMillis() - activePageStartedAt) / 1000L).coerceAtLeast(0L)
            if (user != null && elapsedSec > 0L) {
                repository.recordPageVisit(user.id, activePageLabel, elapsedSec)
            }
        }
    }

    // Refresh stats whenever user opens Profile tab or app resumes
    LaunchedEffect(currentTab, currentUser) {
        if (currentTab == AppTab.PROFILE) {
            refreshProfileStats()
        }
    }

    DisposableEffect(lifecycleOwner, currentUser?.id) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    activePageStartedAt = System.currentTimeMillis()
                    refreshProfileStats()
                }
                Lifecycle.Event.ON_PAUSE -> flushCurrentPageDuration()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun handleToggleFavorite(gameId: Long) {
        val user = currentUser
        if (user == null) {
            Toast.makeText(context, "請先登入後再收藏遊戲", Toast.LENGTH_SHORT).show()
            selectedGameId = null
            currentTab = AppTab.PROFILE
            return
        }
        val added = repository.toggleFavorite(user.id, gameId)
        favoriteIds = repository.getFavoriteGameIds(user.id)
        Toast.makeText(
            context,
            if (added) "已加入收藏" else "已移除收藏",
            Toast.LENGTH_SHORT
        ).show()
    }

    val currentRoute: AppRoute = selectedGameId?.let { AppRoute.Detail(it) } ?: AppRoute.Tab(currentTab)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (selectedGameId == null) {
                WebGameBottomBar(
                    currentTab = currentTab,
                    favoriteCount = favoriteIds.size,
                    onSelectTab = { newTab ->
                        if (newTab != AppTab.COMMENTS) {
                            commentInitialGameId = 0L
                        }
                        currentTab = newTab
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            // Scale + Alpha page transition animation (Proposal Section 5)
            AnimatedContent(
                targetState = currentRoute,
                transitionSpec = {
                    (fadeIn(tween(260)) + scaleIn(initialScale = 0.94f, animationSpec = tween(260))) togetherWith
                        (fadeOut(tween(180)) + scaleOut(targetScale = 0.96f, animationSpec = tween(180)))
                },
                label = "mainPageScaleAlphaTransition"
            ) { route ->
                when (route) {
                    is AppRoute.Detail -> {
                        val game: Game? = games.find { it.id == route.gameId }
                        if (game != null) {
                            val gameComments = comments.filter { it.gameId == game.id }
                            GameDetailScreen(
                                game = game,
                                isFavorite = game.id in favoriteIds,
                                comments = gameComments,
                                onBack = { selectedGameId = null },
                                onToggleFavorite = { handleToggleFavorite(game.id) },
                                onOpenComments = {
                                    commentInitialGameId = game.id
                                    selectedGameId = null
                                    currentTab = AppTab.COMMENTS
                                }
                            )
                        } else {
                            selectedGameId = null
                        }
                    }

                    is AppRoute.Tab -> when (route.tab) {
                        AppTab.HOME -> HomeScreen(
                            games = games,
                            categories = categories,
                            searchQuery = searchQuery,
                            selectedCategory = selectedCategory,
                            favoriteIds = favoriteIds,
                            lastSyncedAt = syncStatus.lastSyncedAt,
                            networkStatus = networkStatus,
                            onSearchQueryChange = { searchQuery = it },
                            onCategorySelected = { selectedCategory = it },
                            onGameClick = { selectedGameId = it.id },
                            onToggleFavorite = ::handleToggleFavorite,
                            onDismissNetworkAlert = { NetworkStatusReceiver.dismissChangeAlert() }
                        )

                        AppTab.FAVORITES -> FavoritesScreen(
                            currentUser = currentUser,
                            favoriteGames = games.filter { it.id in favoriteIds },
                            onGameClick = { selectedGameId = it.id },
                            onToggleFavorite = ::handleToggleFavorite,
                            onGoHome = { currentTab = AppTab.HOME },
                            onGoLogin = { currentTab = AppTab.PROFILE }
                        )

                        AppTab.COMMENTS -> CommentsScreen(
                            currentUser = currentUser,
                            games = games,
                            comments = comments,
                            initialGameId = commentInitialGameId,
                            onAddComment = { gameId, content ->
                                val user = currentUser
                                if (user != null) {
                                    if (repository.addComment(user, gameId, content)) {
                                        comments = repository.getAllComments(games)
                                        Toast.makeText(context, "留言已送出！", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            onDeleteComment = { commentId ->
                                if (repository.deleteComment(commentId)) {
                                    comments = repository.getAllComments(games)
                                    Toast.makeText(context, "已刪除留言", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onGoLogin = { currentTab = AppTab.PROFILE }
                        )

                        AppTab.PROFILE -> ProfileAuthScreen(
                            currentUser = currentUser,
                            favoriteCount = favoriteIds.size,
                            commentCount = comments.size,
                            pageDurations = pageDurations,
                            loginHistory = loginHistory,
                            networkStatus = networkStatus,
                            syncStatus = syncStatus,
                            authError = authError,
                            onClearAuthError = { authError = null },
                            onLogin = { email, password ->
                                when (val result = repository.login(email, password)) {
                                    is AuthResult.Success -> {
                                        authError = null
                                        currentUser = result.user
                                        favoriteIds = repository.getFavoriteGameIds(result.user.id)
                                        pageDurations = repository.getPageDurationSummaries(result.user.id)
                                        loginHistory = repository.getLoginHistory(result.user.id)
                                        Toast.makeText(context, "歡迎回來，${result.user.displayName}！", Toast.LENGTH_SHORT).show()
                                    }
                                    is AuthResult.Error -> authError = result.message
                                }
                            },
                            onRegister = { name, email, password ->
                                when (val result = repository.register(name, email, password)) {
                                    is AuthResult.Success -> {
                                        authError = null
                                        currentUser = result.user
                                        favoriteIds = emptySet()
                                        pageDurations = emptyList()
                                        loginHistory = repository.getLoginHistory(result.user.id)
                                        Toast.makeText(context, "註冊成功，已自動登入！", Toast.LENGTH_SHORT).show()
                                    }
                                    is AuthResult.Error -> authError = result.message
                                }
                            },
                            onDemoGoogleLogin = {
                                when (val result = repository.loginWithLocalDemoProfile("示範玩家", "demo@webgamehub.tw")) {
                                    is AuthResult.Success -> {
                                        authError = null
                                        currentUser = result.user
                                        favoriteIds = repository.getFavoriteGameIds(result.user.id)
                                        pageDurations = repository.getPageDurationSummaries(result.user.id)
                                        loginHistory = repository.getLoginHistory(result.user.id)
                                        Toast.makeText(context, "已使用示範 Google 帳號登入", Toast.LENGTH_SHORT).show()
                                    }
                                    is AuthResult.Error -> authError = result.message
                                }
                            },
                            onResetPassword = { email, newPassword ->
                                val result = repository.resetPassword(email, newPassword)
                                if (result is AuthResult.Success) {
                                    Toast.makeText(context, "密碼已重設，請使用新密碼登入", Toast.LENGTH_SHORT).show()
                                    true
                                } else {
                                    false
                                }
                            },
                            onLogout = {
                                flushCurrentPageDuration()
                                repository.logout()
                                currentUser = null
                                favoriteIds = emptySet()
                                pageDurations = emptyList()
                                loginHistory = emptyList()
                                Toast.makeText(context, "已安全登出", Toast.LENGTH_SHORT).show()
                            },
                            onTriggerSync = { startBackgroundSync() }
                        )
                    }
                }
            }
        }
    }
}
