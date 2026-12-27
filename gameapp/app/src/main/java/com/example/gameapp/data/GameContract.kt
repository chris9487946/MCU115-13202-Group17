package com.example.gameapp.data

import android.net.Uri

object GameContract {
    const val AUTHORITY = "com.example.gameapp.provider"
    val BASE_CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY")

    object Games {
        const val TABLE_NAME = "games"
        const val PATH = "games"
        val CONTENT_URI: Uri = BASE_CONTENT_URI.buildUpon().appendPath(PATH).build()
        const val CONTENT_TYPE = "vnd.android.cursor.dir/vnd.$AUTHORITY.$PATH"
        const val CONTENT_ITEM_TYPE = "vnd.android.cursor.item/vnd.$AUTHORITY.$PATH"

        const val COL_ID = "_id"
        const val COL_TITLE = "title"
        const val COL_RATING = "rating"
        const val COL_RATING_COUNT = "rating_count"
        const val COL_CATEGORY = "category"
        const val COL_DESCRIPTION = "description"
        const val COL_FEATURES = "features"
        const val COL_GAMEPLAY = "gameplay"
        const val COL_URL = "url"
        const val COL_IMAGE_KEY = "image_key"
        const val COL_UPDATED_AT = "updated_at"
    }

    object Users {
        const val TABLE_NAME = "users"
        const val COL_ID = "_id"
        const val COL_DISPLAY_NAME = "display_name"
        const val COL_EMAIL = "email"
        const val COL_PASSWORD_HASH = "password_hash"
        const val COL_SALT = "salt"
        const val COL_LAST_LOGIN_AT = "last_login_at"
        const val COL_CREATED_AT = "created_at"
    }

    object Favorites {
        const val TABLE_NAME = "favorites"
        const val PATH = "favorites"
        val CONTENT_URI: Uri = BASE_CONTENT_URI.buildUpon().appendPath(PATH).build()
        const val CONTENT_TYPE = "vnd.android.cursor.dir/vnd.$AUTHORITY.$PATH"

        const val COL_ID = "_id"
        const val COL_USER_ID = "user_id"
        const val COL_GAME_ID = "game_id"
        const val COL_CREATED_AT = "created_at"
    }

    object Comments {
        const val TABLE_NAME = "comments"
        const val PATH = "comments"
        val CONTENT_URI: Uri = BASE_CONTENT_URI.buildUpon().appendPath(PATH).build()
        const val CONTENT_TYPE = "vnd.android.cursor.dir/vnd.$AUTHORITY.$PATH"
        const val CONTENT_ITEM_TYPE = "vnd.android.cursor.item/vnd.$AUTHORITY.$PATH"

        const val COL_ID = "_id"
        const val COL_USER_ID = "user_id"
        const val COL_AUTHOR_NAME = "author_name"
        const val COL_GAME_ID = "game_id"
        const val COL_CONTENT = "content"
        const val COL_CREATED_AT = "created_at"
    }

    object PageLogs {
        const val TABLE_NAME = "page_logs"
        const val PATH = "page_logs"
        val CONTENT_URI: Uri = BASE_CONTENT_URI.buildUpon().appendPath(PATH).build()
        const val CONTENT_TYPE = "vnd.android.cursor.dir/vnd.$AUTHORITY.$PATH"

        const val COL_ID = "_id"
        const val COL_USER_ID = "user_id"
        const val COL_PAGE_NAME = "page_name"
        const val COL_DURATION_SECONDS = "duration_seconds"
        const val COL_VISITED_AT = "visited_at"
    }

    object LoginHistory {
        const val TABLE_NAME = "login_history"
        const val PATH = "login_history"
        val CONTENT_URI: Uri = BASE_CONTENT_URI.buildUpon().appendPath(PATH).build()
        const val CONTENT_TYPE = "vnd.android.cursor.dir/vnd.$AUTHORITY.$PATH"

        const val COL_ID = "_id"
        const val COL_USER_ID = "user_id"
        const val COL_LOGIN_AT = "login_at"
        const val COL_LOGOUT_AT = "logout_at"
    }
}
