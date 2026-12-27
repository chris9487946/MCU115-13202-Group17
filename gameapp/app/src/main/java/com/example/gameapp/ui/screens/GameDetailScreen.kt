package com.example.gameapp.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.gameapp.data.CommentItem
import com.example.gameapp.data.Game
import com.example.gameapp.ui.components.AppIcons
import com.example.gameapp.ui.components.StarryGradientBox
import com.example.gameapp.ui.components.formatRelativeTime
import com.example.gameapp.ui.components.formatTimestamp
import com.example.gameapp.ui.components.gameDrawableRes
import com.example.gameapp.ui.components.openUrlInBrowser
import com.example.gameapp.ui.components.searchGameOnWeb
import com.example.gameapp.ui.theme.DividerLight
import com.example.gameapp.ui.theme.FavoriteHeartRed
import com.example.gameapp.ui.theme.FeatureCheckBlue
import com.example.gameapp.ui.theme.StarGold
import com.example.gameapp.ui.theme.SurfaceLight
import com.example.gameapp.ui.theme.TextMuted
import com.example.gameapp.ui.theme.TextPrimary
import com.example.gameapp.ui.theme.TextSecondary
import com.example.gameapp.ui.theme.VioletButton
import java.util.Locale

@Composable
fun GameDetailScreen(
    game: Game,
    isFavorite: Boolean,
    comments: List<CommentItem>,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenComments: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val heartScale by animateFloatAsState(
        targetValue = if (isFavorite) 1.2f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "detailHeartScale"
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = SurfaceLight,
        topBar = {
            StarryGradientBox(
                modifier = Modifier.fillMaxWidth(),
                showSparkles = false
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .height(58.dp)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = AppIcons.Back,
                            contentDescription = "返回首頁",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                    )
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) AppIcons.Heart else AppIcons.HeartOutline,
                            contentDescription = if (isFavorite) "取消收藏" else "收藏遊戲",
                            tint = if (isFavorite) FavoriteHeartRed else Color.White,
                            modifier = Modifier
                                .size(24.dp)
                                .scale(heartScale)
                        )
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shadowElevation = 10.dp
            ) {
                Column(modifier = Modifier.navigationBarsPadding()) {
                    HorizontalDivider(color = DividerLight)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onToggleFavorite() }
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = if (isFavorite) AppIcons.Star else AppIcons.StarOutline,
                                contentDescription = "收藏",
                                tint = if (isFavorite) StarGold else TextMuted,
                                modifier = Modifier
                                    .size(22.dp)
                                    .scale(heartScale)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isFavorite) "已收藏" else "收藏",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isFavorite) VioletButton else TextSecondary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(30.dp)
                                .background(DividerLight)
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onOpenComments() }
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = AppIcons.Comment,
                                contentDescription = "留言",
                                tint = TextMuted,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "留言 (${comments.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Hero image banner
            item {
                Image(
                    painter = painterResource(id = gameDrawableRes(game.imageKey)),
                    contentDescription = game.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.48f)
                )
            }

            // Main info card matching PDF Page 3 mockup
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White,
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp)
                    ) {
                        Text(
                            text = game.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = AppIcons.Star,
                                contentDescription = null,
                                tint = StarGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = String.format(Locale.US, "%.1f", game.rating),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "(${game.ratingCount})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = game.shortDescription,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // 遊戲特色
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = AppIcons.Gamepad,
                                contentDescription = null,
                                tint = VioletButton,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "遊戲特色",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        game.features.forEach { feature ->
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = AppIcons.Check,
                                    contentDescription = null,
                                    tint = FeatureCheckBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = feature,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextPrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // CTA button: 開始遊戲
                        Button(
                            onClick = { openUrlInBrowser(context, game.url) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = VioletButton)
                        ) {
                            Icon(
                                imageVector = AppIcons.Play,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "開始遊戲",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                        HorizontalDivider(color = DividerLight)
                        Spacer(modifier = Modifier.height(16.dp))

                        // 玩法說明 (Proposal 4A / Section 6)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = AppIcons.Info,
                                contentDescription = null,
                                tint = VioletButton,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "玩法說明",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = Color(0xFFF6F5FF),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = game.gameplay,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                                modifier = Modifier.padding(14.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // 相關資訊 matching mockup
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = AppIcons.Clock,
                                contentDescription = null,
                                tint = VioletButton,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "相關資訊",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        InfoRow(
                            icon = AppIcons.Info,
                            label = "遊戲類型：",
                            value = game.category
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        InfoRow(
                            icon = AppIcons.Globe,
                            label = "遊戲網址：",
                            value = "點擊前往",
                            isLink = true,
                            onValueClick = { openUrlInBrowser(context, game.url) }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        InfoRow(
                            icon = AppIcons.Search,
                            label = "網路搜尋：",
                            value = "搜尋攻略與玩家評價",
                            isLink = true,
                            onValueClick = { searchGameOnWeb(context, "${game.title} 攻略") }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        InfoRow(
                            icon = AppIcons.Sync,
                            label = "資料更新：",
                            value = formatTimestamp(game.updatedAt)
                        )
                    }
                }
            }

            // Recent comments preview for this game
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "玩家留言 (${comments.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = "我要留言 →",
                        style = MaterialTheme.typography.labelLarge,
                        color = VioletButton,
                        modifier = Modifier.clickable { onOpenComments() }
                    )
                }
            }

            if (comments.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        color = Color.White,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = "目前還沒有關於這款遊戲的留言，快來搶頭香吧！",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(comments.take(3), key = { it.id }) { comment ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 5.dp),
                        color = Color.White,
                        shape = RoundedCornerShape(14.dp),
                        shadowElevation = 1.dp
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = comment.authorName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = VioletButton
                                )
                                Text(
                                    text = formatRelativeTime(comment.createdAt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = comment.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    isLink: Boolean = false,
    onValueClick: (() -> Unit)? = null
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (isLink) FontWeight.SemiBold else FontWeight.Normal,
                textDecoration = if (isLink) TextDecoration.Underline else TextDecoration.None
            ),
            color = if (isLink) VioletButton else TextPrimary,
            modifier = if (onValueClick != null) {
                Modifier.clickable { onValueClick() }
            } else {
                Modifier
            }
        )
    }
}
