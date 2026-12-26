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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.gameapp.data.Game
import com.example.gameapp.data.NetworkStatus
import com.example.gameapp.ui.components.AppIcons
import com.example.gameapp.ui.components.GameCard
import com.example.gameapp.ui.components.GameLogoBadge
import com.example.gameapp.ui.components.NetworkStatusBanner
import com.example.gameapp.ui.components.SectionEmptyState
import com.example.gameapp.ui.components.StarryGradientBox
import com.example.gameapp.ui.components.formatRelativeTime
import com.example.gameapp.ui.components.searchGameOnWeb
import com.example.gameapp.ui.theme.SurfaceLight
import com.example.gameapp.ui.theme.TextMuted
import com.example.gameapp.ui.theme.TextPrimary
import com.example.gameapp.ui.theme.TextSecondary
import com.example.gameapp.ui.theme.VioletButton

@Composable
fun HomeScreen(
    games: List<Game>,
    categories: List<String>,
    searchQuery: String,
    selectedCategory: String,
    favoriteIds: Set<Long>,
    lastSyncedAt: Long,
    networkStatus: NetworkStatus,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onGameClick: (Game) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onDismissNetworkAlert: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var dropdownExpanded by remember { mutableStateOf(false) }

    val filteredGames = remember(games, searchQuery, selectedCategory) {
        games.filter { game ->
            val matchesCategory = selectedCategory == "全部分類" || game.category == selectedCategory
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                game.title.contains(q, ignoreCase = true) ||
                game.category.contains(q, ignoreCase = true) ||
                game.shortDescription.contains(q, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceLight),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Purple starry header matching Page 3 Mockup #1
        item {
            StarryGradientBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp)
                        .padding(top = 18.dp, bottom = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GameLogoBadge()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Web Game Hub",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "發現更多有趣的網頁遊戲！",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.86f)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Search bar Text Input
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                text = "搜尋遊戲...",
                                color = TextMuted
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = AppIcons.Search,
                                contentDescription = "搜尋",
                                tint = VioletButton,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchQueryChange("") }) {
                                        Icon(
                                            imageVector = AppIcons.Close,
                                            contentDescription = "清除搜尋",
                                            tint = TextMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                IconButton(onClick = { searchGameOnWeb(context, searchQuery) }) {
                                    Icon(
                                        imageVector = AppIcons.Globe,
                                        contentDescription = "網路搜尋遊戲",
                                        tint = VioletButton,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                if (filteredGames.isEmpty() && searchQuery.isNotBlank()) {
                                    searchGameOnWeb(context, searchQuery)
                                }
                            }
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Category Dropdown List Menu matching mockup
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { dropdownExpanded = true },
                            color = Color.White.copy(alpha = 0.20f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = AppIcons.Grid,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = selectedCategory,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = AppIcons.ArrowDropDown,
                                    contentDescription = "展開分類選單",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false },
                            modifier = Modifier.background(Color.White)
                        ) {
                            categories.forEach { category ->
                                val isSelected = category == selectedCategory
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = category,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) VioletButton else TextPrimary
                                            )
                                            if (isSelected) {
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Icon(
                                                    imageVector = AppIcons.Check,
                                                    contentDescription = null,
                                                    tint = VioletButton,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    },
                                    onClick = {
                                        onCategorySelected(category)
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // BroadcastReceiver network status banner
        item {
            NetworkStatusBanner(
                networkStatus = networkStatus,
                onDismiss = onDismissNetworkAlert,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        // Section Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (selectedCategory == "全部分類") "精選網頁遊戲" else "$selectedCategory 遊戲",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = "更新於 ${formatRelativeTime(lastSyncedAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }

        // 2-column game grid
        if (filteredGames.isEmpty()) {
            item {
                SectionEmptyState(
                    icon = AppIcons.Search,
                    title = "找不到符合的遊戲",
                    subtitle = "試著更換關鍵字或分類，也可以直接進行網路搜尋。",
                    actionLabel = if (searchQuery.isNotBlank()) "網路搜尋「$searchQuery」" else "顯示全部遊戲",
                    onAction = {
                        if (searchQuery.isNotBlank()) {
                            searchGameOnWeb(context, searchQuery)
                        } else {
                            onCategorySelected("全部分類")
                        }
                    }
                )
            }
        } else {
            val rows = filteredGames.chunked(2)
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
                            isFavorite = game.id in favoriteIds,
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

        // Footer quick web search hint
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "想找更多網頁遊戲？",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                TextButton(onClick = { searchGameOnWeb(context, searchQuery) }) {
                    Icon(
                        imageVector = AppIcons.Globe,
                        contentDescription = null,
                        tint = VioletButton,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "前往網路搜尋",
                        color = VioletButton,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
