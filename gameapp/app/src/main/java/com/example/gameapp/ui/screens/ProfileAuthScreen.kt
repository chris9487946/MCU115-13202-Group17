package com.example.gameapp.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gameapp.data.LoginRecord
import com.example.gameapp.data.NetworkStatus
import com.example.gameapp.data.PageDurationSummary
import com.example.gameapp.data.SyncStatus
import com.example.gameapp.data.User
import com.example.gameapp.ui.components.AppIcons
import com.example.gameapp.ui.components.GameLogoBadge
import com.example.gameapp.ui.components.StarryGradientBox
import com.example.gameapp.ui.components.formatDuration
import com.example.gameapp.ui.components.formatTimestamp
import com.example.gameapp.ui.theme.DividerLight
import com.example.gameapp.ui.theme.OfflineAmber
import com.example.gameapp.ui.theme.SuccessGreen
import com.example.gameapp.ui.theme.SurfaceLight
import com.example.gameapp.ui.theme.TextMuted
import com.example.gameapp.ui.theme.TextPrimary
import com.example.gameapp.ui.theme.TextSecondary
import com.example.gameapp.ui.theme.VioletButton
import com.example.gameapp.ui.theme.VioletSoft
import com.example.gameapp.ui.theme.WarningRed

@Composable
fun ProfileAuthScreen(
    currentUser: User?,
    favoriteCount: Int,
    commentCount: Int,
    pageDurations: List<PageDurationSummary>,
    loginHistory: List<LoginRecord>,
    networkStatus: NetworkStatus,
    syncStatus: SyncStatus,
    authError: String?,
    onClearAuthError: () -> Unit,
    onLogin: (email: String, password: String) -> Unit,
    onRegister: (displayName: String, email: String, password: String) -> Unit,
    onDemoGoogleLogin: () -> Unit,
    onResetPassword: (email: String, newPassword: String) -> Boolean,
    onLogout: () -> Unit,
    onTriggerSync: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = currentUser,
        transitionSpec = {
            (fadeIn(tween(260)) + scaleIn(initialScale = 0.96f, animationSpec = tween(260))) togetherWith
                (fadeOut(tween(200)) + scaleOut(targetScale = 0.96f, animationSpec = tween(200)))
        },
        label = "profileAuthSwitch",
        modifier = modifier
    ) { user ->
        if (user == null) {
            AuthView(
                authError = authError,
                onClearAuthError = onClearAuthError,
                onLogin = onLogin,
                onRegister = onRegister,
                onDemoGoogleLogin = onDemoGoogleLogin,
                onResetPassword = onResetPassword
            )
        } else {
            ProfileDashboardView(
                user = user,
                favoriteCount = favoriteCount,
                commentCount = commentCount,
                pageDurations = pageDurations,
                loginHistory = loginHistory,
                networkStatus = networkStatus,
                syncStatus = syncStatus,
                onLogout = onLogout,
                onTriggerSync = onTriggerSync
            )
        }
    }
}

@Composable
private fun AuthView(
    authError: String?,
    onClearAuthError: () -> Unit,
    onLogin: (email: String, password: String) -> Unit,
    onRegister: (displayName: String, email: String, password: String) -> Unit,
    onDemoGoogleLogin: () -> Unit,
    onResetPassword: (email: String, newPassword: String) -> Boolean
) {
    var isRegisterMode by remember { mutableStateOf(false) }
    var displayName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var showForgotDialog by remember { mutableStateOf(false) }

    if (showForgotDialog) {
        ForgotPasswordDialog(
            initialEmail = email,
            onDismiss = { showForgotDialog = false },
            onReset = onResetPassword
        )
    }

    StarryGradientBox(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            GameLogoBadge(modifier = Modifier.size(72.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Web Game Hub",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "登入後解鎖更多功能！",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f)
            )

            Spacer(modifier = Modifier.height(26.dp))

            // Segmented tabs: 登入 | 註冊 matching PDF mockup #6
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .padding(4.dp)
            ) {
                AuthModeTab(
                    label = "登入",
                    selected = !isRegisterMode,
                    onClick = {
                        isRegisterMode = false
                        onClearAuthError()
                    },
                    modifier = Modifier.weight(1f)
                )
                AuthModeTab(
                    label = "註冊",
                    selected = isRegisterMode,
                    onClick = {
                        isRegisterMode = true
                        onClearAuthError()
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (isRegisterMode) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = {
                        displayName = it
                        onClearAuthError()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("顯示暱稱", color = TextMuted) },
                    leadingIcon = {
                        Icon(
                            imageVector = AppIcons.Person,
                            contentDescription = null,
                            tint = VioletButton,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    onClearAuthError()
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("電子郵件", color = TextMuted) },
                leadingIcon = {
                    Icon(
                        imageVector = AppIcons.Email,
                        contentDescription = null,
                        tint = VioletButton,
                        modifier = Modifier.size(20.dp)
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    onClearAuthError()
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("密碼", color = TextMuted) },
                leadingIcon = {
                    Icon(
                        imageVector = AppIcons.Lock,
                        contentDescription = null,
                        tint = VioletButton,
                        modifier = Modifier.size(20.dp)
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) AppIcons.EyeOff else AppIcons.Eye,
                            contentDescription = if (passwordVisible) "隱藏密碼" else "顯示密碼",
                            tint = TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            if (authError != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = WarningRed.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = authError,
                        color = Color(0xFFFFD6D6),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = {
                    if (isRegisterMode) {
                        onRegister(displayName, email, password)
                    } else {
                        onLogin(email, password)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VioletButton)
            ) {
                Text(
                    text = if (isRegisterMode) "註冊帳號" else "登入",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(
                    color = Color.White.copy(alpha = 0.3f),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "  或  ",
                    color = Color.White.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.labelMedium
                )
                HorizontalDivider(
                    color = Color.White.copy(alpha = 0.3f),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // White Google Sign-in button matching mockup #6 (uses local demo profile)
            Button(
                onClick = onDemoGoogleLogin,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White)
            ) {
                GoogleGMark(modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "使用 Google 帳號登入 (示範)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            TextButton(onClick = { showForgotDialog = true }) {
                Text(
                    text = "忘記密碼？",
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun AuthModeTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) VioletButton else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = Color.White
        )
    }
}

@Composable
private fun GoogleGMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = size.minDimension * 0.18f, cap = StrokeCap.Butt)
        val inset = stroke.width / 2f
        val arcSize = Size(size.width - stroke.width, size.height - stroke.width)
        val topLeft = Offset(inset, inset)
        drawArc(Color(0xFF4285F4), -45f, 95f, false, topLeft, arcSize, style = stroke)
        drawArc(Color(0xFF34A853), 50f, 95f, false, topLeft, arcSize, style = stroke)
        drawArc(Color(0xFFFBBC05), 145f, 80f, false, topLeft, arcSize, style = stroke)
        drawArc(Color(0xFFEA4335), 225f, 90f, false, topLeft, arcSize, style = stroke)
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.52f, size.height * 0.5f),
            end = Offset(size.width * 0.94f, size.height * 0.5f),
            strokeWidth = stroke.width
        )
    }
}

@Composable
private fun ForgotPasswordDialog(
    initialEmail: String,
    onDismiss: () -> Unit,
    onReset: (email: String, newPassword: String) -> Boolean
) {
    var email by remember { mutableStateOf(initialEmail) }
    var newPassword by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("重設密碼") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "請輸入您註冊的電子郵件與新密碼（至少 6 碼）。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; message = null },
                    label = { Text("電子郵件") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it; message = null },
                    label = { Text("新密碼") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (message != null) {
                    Text(
                        text = message!!,
                        style = MaterialTheme.typography.labelMedium,
                        color = WarningRed
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val ok = onReset(email, newPassword)
                    if (ok) {
                        onDismiss()
                    } else {
                        message = "重設失敗，請確認電子郵件已註冊且密碼滿 6 碼"
                    }
                }
            ) {
                Text("確認重設")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

@Composable
private fun ProfileDashboardView(
    user: User,
    favoriteCount: Int,
    commentCount: Int,
    pageDurations: List<PageDurationSummary>,
    loginHistory: List<LoginRecord>,
    networkStatus: NetworkStatus,
    syncStatus: SyncStatus,
    onLogout: () -> Unit,
    onTriggerSync: () -> Unit
) {
    val totalDwellSeconds = remember(pageDurations) {
        pageDurations.sumOf { it.totalSeconds }
    }
    val maxPageSeconds = remember(pageDurations) {
        (pageDurations.maxOfOrNull { it.totalSeconds } ?: 1L).coerceAtLeast(1L)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceLight),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // User Header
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
                        .padding(horizontal = 20.dp, vertical = 22.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = user.displayName.take(1).uppercase(),
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user.displayName,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = user.email,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.82f)
                            )
                        }
                        IconButton(onClick = onLogout) {
                            Icon(
                                imageVector = AppIcons.Logout,
                                contentDescription = "登出",
                                tint = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileStatItem(value = "$favoriteCount", label = "收藏遊戲")
                        ProfileStatItem(value = "$commentCount", label = "總留言數")
                        ProfileStatItem(value = formatDuration(totalDwellSeconds), label = "累計停留")
                    }
                }
            }
        }

        // Proposal 4C: 登入時間與各頁面停留時間紀錄
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 16.dp),
                color = Color.White,
                shape = RoundedCornerShape(18.dp),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = AppIcons.Clock,
                            contentDescription = null,
                            tint = VioletButton,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "登入時間與各頁面停留時間",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "本次登入：${formatTimestamp(user.lastLoginAt)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                    if (loginHistory.size > 1) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "上次登入：${formatTimestamp(loginHistory[1].loginAt)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = DividerLight)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "各頁面停留統計",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    if (pageDurations.isEmpty()) {
                        Text(
                            text = "瀏覽不同頁面後會自動統計並寫入資料庫。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    } else {
                        pageDurations.forEach { summary ->
                            val fraction = (summary.totalSeconds.toFloat() / maxPageSeconds.toFloat()).coerceIn(0.05f, 1f)
                            Column(modifier = Modifier.padding(vertical = 5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = summary.pageName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = formatDuration(summary.totalSeconds),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = VioletButton
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { fraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = VioletButton,
                                    trackColor = VioletSoft
                                )
                            }
                        }
                    }

                    if (loginHistory.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = DividerLight)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "近期登入紀錄",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        loginHistory.take(3).forEach { record ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = formatTimestamp(record.loginAt),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                                Text(
                                    text = if (record.logoutAt > 0L) "已登出" else "進行中",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (record.logoutAt > 0L) TextMuted else SuccessGreen
                                )
                            }
                        }
                    }
                }
            }
        }

        // Proposal 4D & 5: 背景服務 / 廣播接收器 / ContentProvider 狀態
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 14.dp),
                color = Color.White,
                shape = RoundedCornerShape(18.dp),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = AppIcons.Sync,
                            contentDescription = null,
                            tint = VioletButton,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "資料同步與系統狀態",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (networkStatus.isConnected) AppIcons.Wifi else AppIcons.WifiOff,
                            contentDescription = null,
                            tint = if (networkStatus.isConnected) SuccessGreen else OfflineAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "網路偵測 (BroadcastReceiver)：${networkStatus.transportLabel}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "上次背景同步：${formatTimestamp(syncStatus.lastSyncedAt)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = syncStatus.lastMessage,
                        style = MaterialTheme.typography.labelMedium,
                        color = VioletButton
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onTriggerSync,
                        enabled = !syncStatus.isSyncing,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VioletButton)
                    ) {
                        if (syncStatus.isSyncing) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("背景服務同步中...")
                        } else {
                            Icon(
                                imageVector = AppIcons.Sync,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("立即執行背景更新 (Service)")
                        }
                    }
                }
            }
        }

        // Team / Project Credit Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 14.dp),
                color = Color.White,
                shape = RoundedCornerShape(18.dp),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = AppIcons.Sparkle,
                            contentDescription = null,
                            tint = VioletButton,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "關於專題",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "專題名稱：網頁遊戲介紹平台 (Web Game Hub)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "班級組別：資管二乙 第 17 組",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = "組員：謝宏迪、陳羿翔、徐恆信、陳彥融",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = AppIcons.Logout,
                    contentDescription = null,
                    tint = WarningRed,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "登出帳號", color = WarningRed)
            }
        }
    }
}

@Composable
private fun ProfileStatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = Color.White
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.8f)
        )
    }
}
