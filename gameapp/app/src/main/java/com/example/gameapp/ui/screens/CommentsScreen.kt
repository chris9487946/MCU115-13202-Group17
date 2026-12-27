package com.example.gameapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gameapp.data.CommentItem
import com.example.gameapp.data.Game
import com.example.gameapp.data.User
import com.example.gameapp.ui.components.AppIcons
import com.example.gameapp.ui.components.SectionEmptyState
import com.example.gameapp.ui.components.StarryGradientBox
import com.example.gameapp.ui.components.formatRelativeTime
import com.example.gameapp.ui.theme.DividerLight
import com.example.gameapp.ui.theme.SurfaceLight
import com.example.gameapp.ui.theme.TextMuted
import com.example.gameapp.ui.theme.TextPrimary
import com.example.gameapp.ui.theme.TextSecondary
import com.example.gameapp.ui.theme.VioletButton
import com.example.gameapp.ui.theme.VioletSoft
import com.example.gameapp.ui.theme.WarningRed

@Composable
fun CommentsScreen(
    currentUser: User?,
    games: List<Game>,
    comments: List<CommentItem>,
    initialGameId: Long,
    onAddComment: (gameId: Long, content: String) -> Unit,
    onDeleteComment: (Long) -> Unit,
    onGoLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedGameId by remember(initialGameId) { mutableLongStateOf(initialGameId) }
    var filterDropdownExpanded by remember { mutableStateOf(false) }
    var commentText by remember { mutableStateOf("") }

    val selectedGameTitle = remember(selectedGameId, games) {
        if (selectedGameId == 0L) "全部 / 平台回饋"
        else games.find { it.id == selectedGameId }?.title ?: "全部 / 平台回饋"
    }

    val visibleComments = remember(comments, selectedGameId) {
        if (selectedGameId == 0L) comments else comments.filter { it.gameId == selectedGameId }
    }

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
                        text = "留言回饋",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "分享你的遊戲心得或給我們建議吧！",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.86f)
                    )
                }
            }
        }

        // Composer card with Dropdown Menu + Text Input + Send Button
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                color = Color.White,
                shape = RoundedCornerShape(18.dp),
                shadowElevation = 3.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "選擇討論遊戲",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { filterDropdownExpanded = true },
                            color = VioletSoft,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = selectedGameTitle,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = VioletButton
                                )
                                Icon(
                                    imageVector = AppIcons.ArrowDropDown,
                                    contentDescription = "選擇遊戲分類",
                                    tint = VioletButton
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = filterDropdownExpanded,
                            onDismissRequest = { filterDropdownExpanded = false },
                            modifier = Modifier.background(Color.White)
                        ) {
                            DropdownMenuItem(
                                text = { Text("全部 / 平台回饋") },
                                onClick = {
                                    selectedGameId = 0L
                                    filterDropdownExpanded = false
                                }
                            )
                            games.forEach { game ->
                                DropdownMenuItem(
                                    text = { Text(game.title) },
                                    onClick = {
                                        selectedGameId = game.id
                                        filterDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                text = if (currentUser != null) "輸入你想說的留言..." else "請先登入後發表留言",
                                color = TextMuted
                            )
                        },
                        enabled = currentUser != null,
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VioletButton,
                            unfocusedBorderColor = DividerLight
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        if (currentUser == null) {
                            Button(
                                onClick = onGoLogin,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = VioletButton)
                            ) {
                                Text("登入後留言")
                            }
                        } else {
                            Button(
                                onClick = {
                                    if (commentText.isNotBlank()) {
                                        onAddComment(selectedGameId, commentText)
                                        commentText = ""
                                    }
                                },
                                enabled = commentText.isNotBlank(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = VioletButton)
                            ) {
                                Icon(
                                    imageVector = AppIcons.Send,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("送出留言")
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "最新留言",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = "共 ${visibleComments.size} 則",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }
        }

        if (visibleComments.isEmpty()) {
            item {
                SectionEmptyState(
                    icon = AppIcons.Comment,
                    title = "目前尚無留言",
                    subtitle = "成為第一個分享心得的玩家吧！"
                )
            }
        } else {
            items(visibleComments, key = { it.id }) { item ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 2.dp
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.authorName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = VioletSoft,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = item.gameTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VioletButton,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = formatRelativeTime(item.createdAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                            if (currentUser != null && item.userId == currentUser.id) {
                                IconButton(
                                    onClick = { onDeleteComment(item.id) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = AppIcons.Delete,
                                        contentDescription = "刪除留言",
                                        tint = WarningRed.copy(alpha = 0.8f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = item.content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}
