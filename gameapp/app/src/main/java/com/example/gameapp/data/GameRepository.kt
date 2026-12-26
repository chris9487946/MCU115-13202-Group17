package com.example.gameapp.data

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.core.content.edit

sealed class AuthResult {
    data class Success(val user: User, val loginHistoryId: Long) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

/**
 * Repository coordinating reads/writes through [GameContentProvider]
 * and user account authentication backed by SQLite.
 */
class GameRepository(context: Context) {
    private val appContext = context.applicationContext
    private val resolver = appContext.contentResolver
    private val dbHelper = GameDatabaseHelper.getInstance(appContext)
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // --- Games (via ContentProvider) ---

    fun getAllGames(): List<Game> {
        val list = mutableListOf<Game>()
        resolver.query(
            GameContract.Games.CONTENT_URI,
            null,
            null,
            null,
            "${GameContract.Games.COL_ID} ASC"
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(GameContract.Games.COL_ID)
            val titleIdx = cursor.getColumnIndexOrThrow(GameContract.Games.COL_TITLE)
            val ratingIdx = cursor.getColumnIndexOrThrow(GameContract.Games.COL_RATING)
            val ratingCountIdx = cursor.getColumnIndexOrThrow(GameContract.Games.COL_RATING_COUNT)
            val categoryIdx = cursor.getColumnIndexOrThrow(GameContract.Games.COL_CATEGORY)
            val descIdx = cursor.getColumnIndexOrThrow(GameContract.Games.COL_DESCRIPTION)
            val featuresIdx = cursor.getColumnIndexOrThrow(GameContract.Games.COL_FEATURES)
            val gameplayIdx = cursor.getColumnIndexOrThrow(GameContract.Games.COL_GAMEPLAY)
            val urlIdx = cursor.getColumnIndexOrThrow(GameContract.Games.COL_URL)
            val imageKeyIdx = cursor.getColumnIndexOrThrow(GameContract.Games.COL_IMAGE_KEY)
            val updatedAtIdx = cursor.getColumnIndexOrThrow(GameContract.Games.COL_UPDATED_AT)

            while (cursor.moveToNext()) {
                list.add(
                    Game(
                        id = cursor.getLong(idIdx),
                        title = cursor.getString(titleIdx),
                        rating = cursor.getDouble(ratingIdx),
                        ratingCount = cursor.getString(ratingCountIdx),
                        category = cursor.getString(categoryIdx),
                        shortDescription = cursor.getString(descIdx),
                        features = cursor.getString(featuresIdx)
                            .split("|")
                            .filter { it.isNotBlank() },
                        gameplay = cursor.getString(gameplayIdx),
                        url = cursor.getString(urlIdx),
                        imageKey = cursor.getString(imageKeyIdx),
                        updatedAt = cursor.getLong(updatedAtIdx)
                    )
                )
            }
        }
        return list
    }

    fun getGameCategories(games: List<Game>): List<String> {
        return listOf("全部分類") + games.map { it.category }.distinct()
    }

    fun refreshGamesTimestamp(timestamp: Long = System.currentTimeMillis()): Int {
        val values = ContentValues().apply {
            put(GameContract.Games.COL_UPDATED_AT, timestamp)
        }
        val count = resolver.update(GameContract.Games.CONTENT_URI, values, null, null)
        prefs.edit { putLong(KEY_LAST_SYNC_AT, timestamp) }
        return count
    }

    fun getLastSyncTime(): Long = prefs.getLong(KEY_LAST_SYNC_AT, 0L)

    // --- Favorites (via ContentProvider) ---

    fun getFavoriteGameIds(userId: Long): Set<Long> {
        val ids = mutableSetOf<Long>()
        resolver.query(
            GameContract.Favorites.CONTENT_URI,
            arrayOf(GameContract.Favorites.COL_GAME_ID),
            "${GameContract.Favorites.COL_USER_ID} = ?",
            arrayOf(userId.toString()),
            null
        )?.use { cursor ->
            val gameIdIdx = cursor.getColumnIndexOrThrow(GameContract.Favorites.COL_GAME_ID)
            while (cursor.moveToNext()) {
                ids.add(cursor.getLong(gameIdIdx))
            }
        }
        return ids
    }

    fun toggleFavorite(userId: Long, gameId: Long): Boolean {
        val existing = getFavoriteGameIds(userId)
        return if (gameId in existing) {
            resolver.delete(
                GameContract.Favorites.CONTENT_URI,
                "${GameContract.Favorites.COL_USER_ID} = ? AND ${GameContract.Favorites.COL_GAME_ID} = ?",
                arrayOf(userId.toString(), gameId.toString())
            )
            false
        } else {
            val values = ContentValues().apply {
                put(GameContract.Favorites.COL_USER_ID, userId)
                put(GameContract.Favorites.COL_GAME_ID, gameId)
                put(GameContract.Favorites.COL_CREATED_AT, System.currentTimeMillis())
            }
            resolver.insert(GameContract.Favorites.CONTENT_URI, values)
            true
        }
    }

    // --- Comments (via ContentProvider) ---

    fun getAllComments(games: List<Game>): List<CommentItem> {
        val gameTitleMap = games.associate { it.id to it.title }
        val comments = mutableListOf<CommentItem>()
        resolver.query(
            GameContract.Comments.CONTENT_URI,
            null,
            null,
            null,
            "${GameContract.Comments.COL_CREATED_AT} DESC"
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(GameContract.Comments.COL_ID)
            val userIdIdx = cursor.getColumnIndexOrThrow(GameContract.Comments.COL_USER_ID)
            val authorIdx = cursor.getColumnIndexOrThrow(GameContract.Comments.COL_AUTHOR_NAME)
            val gameIdIdx = cursor.getColumnIndexOrThrow(GameContract.Comments.COL_GAME_ID)
            val contentIdx = cursor.getColumnIndexOrThrow(GameContract.Comments.COL_CONTENT)
            val createdIdx = cursor.getColumnIndexOrThrow(GameContract.Comments.COL_CREATED_AT)
            while (cursor.moveToNext()) {
                val gameId = cursor.getLong(gameIdIdx)
                comments.add(
                    CommentItem(
                        id = cursor.getLong(idIdx),
                        userId = cursor.getLong(userIdIdx),
                        authorName = cursor.getString(authorIdx),
                        gameId = gameId,
                        gameTitle = if (gameId == 0L) "平台回饋" else (gameTitleMap[gameId] ?: "網頁遊戲"),
                        content = cursor.getString(contentIdx),
                        createdAt = cursor.getLong(createdIdx)
                    )
                )
            }
        }
        return comments
    }

    fun addComment(user: User, gameId: Long, content: String): Boolean {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) return false
        val values = ContentValues().apply {
            put(GameContract.Comments.COL_USER_ID, user.id)
            put(GameContract.Comments.COL_AUTHOR_NAME, user.displayName)
            put(GameContract.Comments.COL_GAME_ID, gameId)
            put(GameContract.Comments.COL_CONTENT, trimmed)
            put(GameContract.Comments.COL_CREATED_AT, System.currentTimeMillis())
        }
        return resolver.insert(GameContract.Comments.CONTENT_URI, values) != null
    }

    fun deleteComment(commentId: Long): Boolean {
        val uri = ContentUris.withAppendedId(GameContract.Comments.CONTENT_URI, commentId)
        return resolver.delete(uri, null, null) > 0
    }

    // --- Page dwell time & Login history (via ContentProvider) ---

    fun recordPageVisit(userId: Long, pageName: String, durationSeconds: Long) {
        if (durationSeconds <= 0L) return
        val values = ContentValues().apply {
            put(GameContract.PageLogs.COL_USER_ID, userId)
            put(GameContract.PageLogs.COL_PAGE_NAME, pageName)
            put(GameContract.PageLogs.COL_DURATION_SECONDS, durationSeconds)
            put(GameContract.PageLogs.COL_VISITED_AT, System.currentTimeMillis())
        }
        resolver.insert(GameContract.PageLogs.CONTENT_URI, values)
    }

    fun getPageDurationSummaries(userId: Long): List<PageDurationSummary> {
        val totals = linkedMapOf<String, Long>()
        resolver.query(
            GameContract.PageLogs.CONTENT_URI,
            arrayOf(GameContract.PageLogs.COL_PAGE_NAME, GameContract.PageLogs.COL_DURATION_SECONDS),
            "${GameContract.PageLogs.COL_USER_ID} = ?",
            arrayOf(userId.toString()),
            null
        )?.use { cursor ->
            val pageIdx = cursor.getColumnIndexOrThrow(GameContract.PageLogs.COL_PAGE_NAME)
            val durationIdx = cursor.getColumnIndexOrThrow(GameContract.PageLogs.COL_DURATION_SECONDS)
            while (cursor.moveToNext()) {
                val page = cursor.getString(pageIdx)
                val sec = cursor.getLong(durationIdx)
                totals[page] = (totals[page] ?: 0L) + sec
            }
        }
        return totals.entries
            .map { PageDurationSummary(it.key, it.value) }
            .sortedByDescending { it.totalSeconds }
    }

    fun getLoginHistory(userId: Long, limit: Int = 5): List<LoginRecord> {
        val records = mutableListOf<LoginRecord>()
        resolver.query(
            GameContract.LoginHistory.CONTENT_URI,
            null,
            "${GameContract.LoginHistory.COL_USER_ID} = ?",
            arrayOf(userId.toString()),
            "${GameContract.LoginHistory.COL_LOGIN_AT} DESC"
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(GameContract.LoginHistory.COL_ID)
            val userIdIdx = cursor.getColumnIndexOrThrow(GameContract.LoginHistory.COL_USER_ID)
            val loginIdx = cursor.getColumnIndexOrThrow(GameContract.LoginHistory.COL_LOGIN_AT)
            val logoutIdx = cursor.getColumnIndexOrThrow(GameContract.LoginHistory.COL_LOGOUT_AT)
            while (cursor.moveToNext() && records.size < limit) {
                records.add(
                    LoginRecord(
                        id = cursor.getLong(idIdx),
                        userId = cursor.getLong(userIdIdx),
                        loginAt = cursor.getLong(loginIdx),
                        logoutAt = cursor.getLong(logoutIdx)
                    )
                )
            }
        }
        return records
    }

    private fun recordLoginSession(userId: Long, loginAt: Long): Long {
        val values = ContentValues().apply {
            put(GameContract.LoginHistory.COL_USER_ID, userId)
            put(GameContract.LoginHistory.COL_LOGIN_AT, loginAt)
            put(GameContract.LoginHistory.COL_LOGOUT_AT, 0L)
        }
        val uri = resolver.insert(GameContract.LoginHistory.CONTENT_URI, values)
        val historyId = uri?.let { ContentUris.parseId(it) } ?: -1L
        prefs.edit {
            putLong(KEY_CURRENT_USER_ID, userId)
            putLong(KEY_CURRENT_LOGIN_HISTORY_ID, historyId)
        }
        return historyId
    }

    // --- Authentication (SQLite with salted SHA-256) ---

    fun register(displayName: String, email: String, password: String): AuthResult {
        val cleanName = displayName.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.isEmpty()) return AuthResult.Error("請輸入顯示暱稱")
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return AuthResult.Error("請輸入有效的電子郵件地址")
        }
        if (password.length < 6) return AuthResult.Error("密碼長度至少需要 6 個字元")

        val now = System.currentTimeMillis()
        val salt = SecurityUtils.generateSalt()
        val hash = SecurityUtils.hashPassword(password, salt)
        val db = dbHelper.writableDatabase
        return try {
            val values = ContentValues().apply {
                put(GameContract.Users.COL_DISPLAY_NAME, cleanName)
                put(GameContract.Users.COL_EMAIL, cleanEmail)
                put(GameContract.Users.COL_PASSWORD_HASH, hash)
                put(GameContract.Users.COL_SALT, salt)
                put(GameContract.Users.COL_LAST_LOGIN_AT, now)
                put(GameContract.Users.COL_CREATED_AT, now)
            }
            val userId = db.insertOrThrow(GameContract.Users.TABLE_NAME, null, values)
            val user = User(userId, cleanName, cleanEmail, now, now)
            val historyId = recordLoginSession(userId, now)
            AuthResult.Success(user, historyId)
        } catch (_: SQLiteConstraintException) {
            AuthResult.Error("此電子郵件已被註冊，請改用登入")
        }
    }

    fun login(email: String, password: String): AuthResult {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isEmpty() || password.isEmpty()) {
            return AuthResult.Error("請輸入電子郵件與密碼")
        }
        val db = dbHelper.writableDatabase
        db.query(
            GameContract.Users.TABLE_NAME,
            null,
            "${GameContract.Users.COL_EMAIL} = ?",
            arrayOf(cleanEmail),
            null,
            null,
            null
        ).use { cursor ->
            if (!cursor.moveToFirst()) {
                return AuthResult.Error("找不到此電子郵件帳號")
            }
            val id = cursor.getLong(cursor.getColumnIndexOrThrow(GameContract.Users.COL_ID))
            val name = cursor.getString(cursor.getColumnIndexOrThrow(GameContract.Users.COL_DISPLAY_NAME))
            val salt = cursor.getString(cursor.getColumnIndexOrThrow(GameContract.Users.COL_SALT))
            val expectedHash = cursor.getString(cursor.getColumnIndexOrThrow(GameContract.Users.COL_PASSWORD_HASH))
            val createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(GameContract.Users.COL_CREATED_AT))

            if (!SecurityUtils.verifyPassword(password, salt, expectedHash)) {
                return AuthResult.Error("密碼不正確，請重新輸入")
            }

            val now = System.currentTimeMillis()
            val updateValues = ContentValues().apply {
                put(GameContract.Users.COL_LAST_LOGIN_AT, now)
            }
            db.update(
                GameContract.Users.TABLE_NAME,
                updateValues,
                "${GameContract.Users.COL_ID} = ?",
                arrayOf(id.toString())
            )
            val user = User(id, name, cleanEmail, now, createdAt)
            val historyId = recordLoginSession(id, now)
            return AuthResult.Success(user, historyId)
        }
    }

    /**
     * Quick local account sign-in for demoing the Google sign-in button
     * without requiring external OAuth server credentials.
     */
    fun loginWithLocalDemoProfile(displayName: String, email: String): AuthResult {
        val cleanEmail = email.trim().lowercase()
        val db = dbHelper.writableDatabase
        val now = System.currentTimeMillis()
        db.query(
            GameContract.Users.TABLE_NAME,
            null,
            "${GameContract.Users.COL_EMAIL} = ?",
            arrayOf(cleanEmail),
            null,
            null,
            null
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(GameContract.Users.COL_ID))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(GameContract.Users.COL_DISPLAY_NAME))
                val createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(GameContract.Users.COL_CREATED_AT))
                val updateValues = ContentValues().apply {
                    put(GameContract.Users.COL_LAST_LOGIN_AT, now)
                }
                db.update(
                    GameContract.Users.TABLE_NAME,
                    updateValues,
                    "${GameContract.Users.COL_ID} = ?",
                    arrayOf(id.toString())
                )
                val historyId = recordLoginSession(id, now)
                return AuthResult.Success(User(id, name, cleanEmail, now, createdAt), historyId)
            }
        }
        val salt = SecurityUtils.generateSalt()
        val hash = SecurityUtils.hashPassword(SecurityUtils.generateSalt(), salt)
        val values = ContentValues().apply {
            put(GameContract.Users.COL_DISPLAY_NAME, displayName)
            put(GameContract.Users.COL_EMAIL, cleanEmail)
            put(GameContract.Users.COL_PASSWORD_HASH, hash)
            put(GameContract.Users.COL_SALT, salt)
            put(GameContract.Users.COL_LAST_LOGIN_AT, now)
            put(GameContract.Users.COL_CREATED_AT, now)
        }
        val userId = db.insert(GameContract.Users.TABLE_NAME, null, values)
        val historyId = recordLoginSession(userId, now)
        return AuthResult.Success(User(userId, displayName, cleanEmail, now, now), historyId)
    }

    fun resetPassword(email: String, newPassword: String): AuthResult {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isEmpty()) return AuthResult.Error("請輸入註冊的電子郵件")
        if (newPassword.length < 6) return AuthResult.Error("新密碼長度至少需要 6 個字元")

        val salt = SecurityUtils.generateSalt()
        val hash = SecurityUtils.hashPassword(newPassword, salt)
        val values = ContentValues().apply {
            put(GameContract.Users.COL_SALT, salt)
            put(GameContract.Users.COL_PASSWORD_HASH, hash)
        }
        val updated = dbHelper.writableDatabase.update(
            GameContract.Users.TABLE_NAME,
            values,
            "${GameContract.Users.COL_EMAIL} = ?",
            arrayOf(cleanEmail)
        )
        return if (updated > 0) {
            val user = getUserByEmail(cleanEmail)!!
            AuthResult.Success(user, -1L)
        } else {
            AuthResult.Error("找不到此電子郵件帳號")
        }
    }

    fun getCurrentUser(): User? {
        val userId = prefs.getLong(KEY_CURRENT_USER_ID, -1L)
        if (userId <= 0L) return null
        return getUserById(userId)
    }

    fun getCurrentLoginHistoryId(): Long = prefs.getLong(KEY_CURRENT_LOGIN_HISTORY_ID, -1L)

    fun logout() {
        val historyId = prefs.getLong(KEY_CURRENT_LOGIN_HISTORY_ID, -1L)
        if (historyId > 0L) {
            val values = ContentValues().apply {
                put(GameContract.LoginHistory.COL_LOGOUT_AT, System.currentTimeMillis())
            }
            resolver.update(
                GameContract.LoginHistory.CONTENT_URI,
                values,
                "${GameContract.LoginHistory.COL_ID} = ?",
                arrayOf(historyId.toString())
            )
        }
        prefs.edit {
            remove(KEY_CURRENT_USER_ID)
            remove(KEY_CURRENT_LOGIN_HISTORY_ID)
        }
    }

    private fun getUserById(userId: Long): User? {
        dbHelper.readableDatabase.query(
            GameContract.Users.TABLE_NAME,
            null,
            "${GameContract.Users.COL_ID} = ?",
            arrayOf(userId.toString()),
            null,
            null,
            null
        ).use { cursor ->
            if (!cursor.moveToFirst()) return null
            return User(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(GameContract.Users.COL_ID)),
                displayName = cursor.getString(cursor.getColumnIndexOrThrow(GameContract.Users.COL_DISPLAY_NAME)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(GameContract.Users.COL_EMAIL)),
                lastLoginAt = cursor.getLong(cursor.getColumnIndexOrThrow(GameContract.Users.COL_LAST_LOGIN_AT)),
                createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(GameContract.Users.COL_CREATED_AT))
            )
        }
    }

    private fun getUserByEmail(email: String): User? {
        dbHelper.readableDatabase.query(
            GameContract.Users.TABLE_NAME,
            null,
            "${GameContract.Users.COL_EMAIL} = ?",
            arrayOf(email),
            null,
            null,
            null
        ).use { cursor ->
            if (!cursor.moveToFirst()) return null
            return User(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(GameContract.Users.COL_ID)),
                displayName = cursor.getString(cursor.getColumnIndexOrThrow(GameContract.Users.COL_DISPLAY_NAME)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(GameContract.Users.COL_EMAIL)),
                lastLoginAt = cursor.getLong(cursor.getColumnIndexOrThrow(GameContract.Users.COL_LAST_LOGIN_AT)),
                createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(GameContract.Users.COL_CREATED_AT))
            )
        }
    }

    companion object {
        private const val PREFS_NAME = "web_game_hub_prefs"
        private const val KEY_CURRENT_USER_ID = "current_user_id"
        private const val KEY_CURRENT_LOGIN_HISTORY_ID = "current_login_history_id"
        private const val KEY_LAST_SYNC_AT = "last_sync_at"
    }
}
