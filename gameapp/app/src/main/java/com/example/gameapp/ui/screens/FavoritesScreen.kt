package com.example.gameapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.gameapp.data.Game
import com.example.gameapp.data.User
import com.example.gameapp.ui.components.AppIcons
import com.example.gameapp.ui.components.GameCard
import com.example.gameapp.ui.components.SectionEmptyState
import com.example.gameapp.ui.components.StarryGradientBox
import com.example.gameapp.ui.theme.SurfaceLight

@Composable
fun FavoritesScreen(
    currentUser: User?,
    favoriteGames: List<Game>,
    onGameClick: (Game) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onGoHome: () -> Unit,
    onGoLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceLight),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            StarryGradientBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "我的收藏",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (currentUser != null) {
                            "${currentUser.displayName} 已收藏 ${favoriteGames.size} 款遊戲"
                        } else {
                            "登入後即可同步並管理你的專屬收藏清單"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        if (currentUser == null) {
            item {
                SectionEmptyState(
                    icon = AppIcons.Person,
                    title = "尚未登入帳號",
                    subtitle = "登入 Web Game Hub 後即可收藏喜歡的網頁遊戲並保留紀錄。",
                    actionLabel = "前往登入 / 註冊",
                    onAction = onGoLogin
                )
            }
        } else if (favoriteGames.isEmpty()) {
            item {
                SectionEmptyState(
                    icon = AppIcons.StarOutline,
                    title = "收藏清單是空的",
                    subtitle = "到首頁逛逛，點擊遊戲右上角的愛心即可加入收藏！",
                    actionLabel = "返回首頁探索",
                    onAction = onGoHome
                )
            }
        } else {
            item { Spacer(modifier = Modifier.height(12.dp)) }
            val rows = favoriteGames.chunked(2)
            items(rows.size) { rowIndex ->
                val rowGames = rows[rowIndex]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    rowGames.forEach { game ->
                        GameCard(
                            game = game,
                            isFavorite = true,
                            onClick = { onGameClick(game) },
                            onToggleFavorite = { onToggleFavorite(game.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowGames.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
