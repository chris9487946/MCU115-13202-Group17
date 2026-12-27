package com.example.gameapp.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class GameDatabaseHelper(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE ${GameContract.Games.TABLE_NAME} (
                ${GameContract.Games.COL_ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${GameContract.Games.COL_TITLE} TEXT NOT NULL,
                ${GameContract.Games.COL_RATING} REAL NOT NULL,
                ${GameContract.Games.COL_RATING_COUNT} TEXT NOT NULL,
                ${GameContract.Games.COL_CATEGORY} TEXT NOT NULL,
                ${GameContract.Games.COL_DESCRIPTION} TEXT NOT NULL,
                ${GameContract.Games.COL_FEATURES} TEXT NOT NULL,
                ${GameContract.Games.COL_GAMEPLAY} TEXT NOT NULL,
                ${GameContract.Games.COL_URL} TEXT NOT NULL,
                ${GameContract.Games.COL_IMAGE_KEY} TEXT NOT NULL,
                ${GameContract.Games.COL_UPDATED_AT} INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE ${GameContract.Users.TABLE_NAME} (
                ${GameContract.Users.COL_ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${GameContract.Users.COL_DISPLAY_NAME} TEXT NOT NULL,
                ${GameContract.Users.COL_EMAIL} TEXT NOT NULL UNIQUE,
                ${GameContract.Users.COL_PASSWORD_HASH} TEXT NOT NULL,
                ${GameContract.Users.COL_SALT} TEXT NOT NULL,
                ${GameContract.Users.COL_LAST_LOGIN_AT} INTEGER NOT NULL,
                ${GameContract.Users.COL_CREATED_AT} INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE ${GameContract.Favorites.TABLE_NAME} (
                ${GameContract.Favorites.COL_ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${GameContract.Favorites.COL_USER_ID} INTEGER NOT NULL,
                ${GameContract.Favorites.COL_GAME_ID} INTEGER NOT NULL,
                ${GameContract.Favorites.COL_CREATED_AT} INTEGER NOT NULL,
                UNIQUE(${GameContract.Favorites.COL_USER_ID}, ${GameContract.Favorites.COL_GAME_ID})
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE ${GameContract.Comments.TABLE_NAME} (
                ${GameContract.Comments.COL_ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${GameContract.Comments.COL_USER_ID} INTEGER NOT NULL,
                ${GameContract.Comments.COL_AUTHOR_NAME} TEXT NOT NULL,
                ${GameContract.Comments.COL_GAME_ID} INTEGER NOT NULL,
                ${GameContract.Comments.COL_CONTENT} TEXT NOT NULL,
                ${GameContract.Comments.COL_CREATED_AT} INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE ${GameContract.PageLogs.TABLE_NAME} (
                ${GameContract.PageLogs.COL_ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${GameContract.PageLogs.COL_USER_ID} INTEGER NOT NULL,
                ${GameContract.PageLogs.COL_PAGE_NAME} TEXT NOT NULL,
                ${GameContract.PageLogs.COL_DURATION_SECONDS} INTEGER NOT NULL,
                ${GameContract.PageLogs.COL_VISITED_AT} INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE ${GameContract.LoginHistory.TABLE_NAME} (
                ${GameContract.LoginHistory.COL_ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${GameContract.LoginHistory.COL_USER_ID} INTEGER NOT NULL,
                ${GameContract.LoginHistory.COL_LOGIN_AT} INTEGER NOT NULL,
                ${GameContract.LoginHistory.COL_LOGOUT_AT} INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )

        seedInitialGames(db)
        seedInitialComments(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            val now = System.currentTimeMillis()
            listOf(
                "among_us" to URL_AMONG_US,
                "cookie_clicker" to URL_COOKIE_CLICKER,
                "paper_io" to URL_PAPER_IO
            ).forEach { (imageKey, url) ->
                val values = ContentValues().apply {
                    put(GameContract.Games.COL_URL, url)
                    put(GameContract.Games.COL_UPDATED_AT, now)
                }
                db.update(
                    GameContract.Games.TABLE_NAME,
                    values,
                    "${GameContract.Games.COL_IMAGE_KEY} = ?",
                    arrayOf(imageKey)
                )
            }
        }
    }

    private fun seedInitialGames(db: SQLiteDatabase) {
        val now = System.currentTimeMillis()
        val games = listOf(
            ContentValues().apply {
                put(GameContract.Games.COL_TITLE, "Among Us")
                put(GameContract.Games.COL_RATING, 4.7)
                put(GameContract.Games.COL_RATING_COUNT, "120萬評分")
                put(GameContract.Games.COL_CATEGORY, "社交推理")
                put(GameContract.Games.COL_DESCRIPTION, "和朋友一起在太空船中找出內鬼，或是扮演內鬼完成任務！")
                put(GameContract.Games.COL_FEATURES, "多人線上遊玩|簡單易上手|緊張刺激的推理")
                put(GameContract.Games.COL_GAMEPLAY, "玩家分為船員與偽裝者兩個陣營。船員需要完成太空船上的維修任務，並透過緊急會議與討論投票找出內鬼；偽裝者則須破壞設施、利用通風口潛行，並在不被發現的情況下淘汰船員。")
                put(GameContract.Games.COL_URL, URL_AMONG_US)
                put(GameContract.Games.COL_IMAGE_KEY, "among_us")
                put(GameContract.Games.COL_UPDATED_AT, now)
            },
            ContentValues().apply {
                put(GameContract.Games.COL_TITLE, "Slither.io")
                put(GameContract.Games.COL_RATING, 4.5)
                put(GameContract.Games.COL_RATING_COUNT, "85萬評分")
                put(GameContract.Games.COL_CATEGORY, "競技遊戲")
                put(GameContract.Games.COL_DESCRIPTION, "控制小蛇不斷吞食，成為地圖上最大的蛇吧！")
                put(GameContract.Games.COL_FEATURES, "簡單操作|全球排行榜|刺激的生存挑戰")
                put(GameContract.Games.COL_GAMEPLAY, "移動滑鼠或手指控制小蛇方向，吃掉地圖上的發光能量點讓身體變長。長按加速鍵可衝刺包圍對手，只要讓其他蛇的頭部撞上你的身體，就能吞噬牠留下的大量能量球。")
                put(GameContract.Games.COL_URL, "https://slither.io/")
                put(GameContract.Games.COL_IMAGE_KEY, "slither_io")
                put(GameContract.Games.COL_UPDATED_AT, now)
            },
            ContentValues().apply {
                put(GameContract.Games.COL_TITLE, "Cookie Clicker")
                put(GameContract.Games.COL_RATING, 4.6)
                put(GameContract.Games.COL_RATING_COUNT, "70萬評分")
                put(GameContract.Games.COL_CATEGORY, "放置遊戲")
                put(GameContract.Games.COL_DESCRIPTION, "點擊餅乾來賺取更多餅乾吧，升級你的生產效率！")
                put(GameContract.Games.COL_FEATURES, "輕鬆上手|豐富升級系統|無限遊玩樂趣")
                put(GameContract.Games.COL_GAMEPLAY, "點擊中央的大餅乾累積數量，接著購買自動點擊器、阿嬤、農場與工廠等建築，讓系統自動替你烘烤餅乾。別忘了點擊隨機出現的黃金餅乾與解鎖各式科技升級！")
                put(GameContract.Games.COL_URL, URL_COOKIE_CLICKER)
                put(GameContract.Games.COL_IMAGE_KEY, "cookie_clicker")
                put(GameContract.Games.COL_UPDATED_AT, now)
            },
            ContentValues().apply {
                put(GameContract.Games.COL_TITLE, "Paper.io 2")
                put(GameContract.Games.COL_RATING, 4.4)
                put(GameContract.Games.COL_RATING_COUNT, "60萬評分")
                put(GameContract.Games.COL_CATEGORY, "競技遊戲")
                put(GameContract.Games.COL_DESCRIPTION, "控制你的顏色區域，吞併更多地盤，成為地圖上最大的區域！")
                put(GameContract.Games.COL_FEATURES, "簡單好玩|多種地圖主題|與全球玩家競爭")
                put(GameContract.Games.COL_GAMEPLAY, "控制你的方塊離開己方基地，在地圖上畫出封閉曲線並安全返回領地，即可將圈內區域納入自己版圖。同時要小心保護暴露在外的尾巴，並伺機切斷對手的軌跡！")
                put(GameContract.Games.COL_URL, URL_PAPER_IO)
                put(GameContract.Games.COL_IMAGE_KEY, "paper_io")
                put(GameContract.Games.COL_UPDATED_AT, now)
            }
        )

        games.forEach { db.insert(GameContract.Games.TABLE_NAME, null, it) }
    }

    private fun seedInitialComments(db: SQLiteDatabase) {
        val now = System.currentTimeMillis()
        val sampleComments = listOf(
            Triple(1L, "宏迪", "跟同學一起開語音玩 Among Us 超級刺激，每次開會都在互猜！"),
            Triple(2L, "羿翔", "Slither.io 節奏很快，反殺大蛇那一瞬間超有成就感。"),
            Triple(3L, "恆信", "Cookie Clicker 一開就停不下來，掛著不知不覺就破百萬餅乾了。"),
            Triple(4L, "彥融", "Paper.io 2 很適合下課打發時間，配色也很可愛！")
        )
        sampleComments.forEachIndexed { index, (gameId, author, content) ->
            val values = ContentValues().apply {
                put(GameContract.Comments.COL_USER_ID, 0L)
                put(GameContract.Comments.COL_AUTHOR_NAME, author)
                put(GameContract.Comments.COL_GAME_ID, gameId)
                put(GameContract.Comments.COL_CONTENT, content)
                put(GameContract.Comments.COL_CREATED_AT, now - (sampleComments.size - index) * 3_600_000L)
            }
            db.insert(GameContract.Comments.TABLE_NAME, null, values)
        }
    }

    companion object {
        const val DATABASE_NAME = "web_game_hub.db"
        const val DATABASE_VERSION = 2

        private const val URL_AMONG_US = "https://amongus-online.net/game/amongus"
        private const val URL_COOKIE_CLICKER = "https://cookieclicker2.io/"
        private const val URL_PAPER_IO = "https://www.crazygames.com/game/paper-io-2"

        @Volatile
        private var instance: GameDatabaseHelper? = null

        fun getInstance(context: Context): GameDatabaseHelper {
            return instance ?: synchronized(this) {
                instance ?: GameDatabaseHelper(context).also { instance = it }
            }
        }
    }
}
