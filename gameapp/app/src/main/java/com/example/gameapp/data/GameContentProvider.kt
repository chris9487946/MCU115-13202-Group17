package com.example.gameapp.data

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.SQLException
import android.net.Uri

/**
 * Content Provider exposing game articles, favorites, comments,
 * page visit logs, and login history stored in SQLite.
 */
class GameContentProvider : ContentProvider() {

    private lateinit var dbHelper: GameDatabaseHelper

    override fun onCreate(): Boolean {
        val ctx = context ?: return false
        dbHelper = GameDatabaseHelper.getInstance(ctx)
        return true
    }

    override fun getType(uri: Uri): String? = when (uriMatcher.match(uri)) {
        CODE_GAMES -> GameContract.Games.CONTENT_TYPE
        CODE_GAME_ID -> GameContract.Games.CONTENT_ITEM_TYPE
        CODE_FAVORITES -> GameContract.Favorites.CONTENT_TYPE
        CODE_COMMENTS -> GameContract.Comments.CONTENT_TYPE
        CODE_COMMENT_ID -> GameContract.Comments.CONTENT_ITEM_TYPE
        CODE_PAGE_LOGS -> GameContract.PageLogs.CONTENT_TYPE
        CODE_LOGIN_HISTORY -> GameContract.LoginHistory.CONTENT_TYPE
        else -> throw IllegalArgumentException("Unknown URI: $uri")
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        val db = dbHelper.readableDatabase
        val cursor: Cursor = when (uriMatcher.match(uri)) {
            CODE_GAMES -> db.query(
                GameContract.Games.TABLE_NAME,
                projection,
                selection,
                selectionArgs,
                null,
                null,
                sortOrder ?: "${GameContract.Games.COL_ID} ASC"
            )

            CODE_GAME_ID -> {
                val id = ContentUris.parseId(uri).toString()
                db.query(
                    GameContract.Games.TABLE_NAME,
                    projection,
                    "${GameContract.Games.COL_ID} = ?",
                    arrayOf(id),
                    null,
                    null,
                    sortOrder
                )
            }

            CODE_FAVORITES -> db.query(
                GameContract.Favorites.TABLE_NAME,
                projection,
                selection,
                selectionArgs,
                null,
                null,
                sortOrder ?: "${GameContract.Favorites.COL_CREATED_AT} DESC"
            )

            CODE_COMMENTS -> db.query(
                GameContract.Comments.TABLE_NAME,
                projection,
                selection,
                selectionArgs,
                null,
                null,
                sortOrder ?: "${GameContract.Comments.COL_CREATED_AT} DESC"
            )

            CODE_COMMENT_ID -> {
                val id = ContentUris.parseId(uri).toString()
                db.query(
                    GameContract.Comments.TABLE_NAME,
                    projection,
                    "${GameContract.Comments.COL_ID} = ?",
                    arrayOf(id),
                    null,
                    null,
                    sortOrder
                )
            }

            CODE_PAGE_LOGS -> db.query(
                GameContract.PageLogs.TABLE_NAME,
                projection,
                selection,
                selectionArgs,
                null,
                null,
                sortOrder ?: "${GameContract.PageLogs.COL_VISITED_AT} DESC"
            )

            CODE_LOGIN_HISTORY -> db.query(
                GameContract.LoginHistory.TABLE_NAME,
                projection,
                selection,
                selectionArgs,
                null,
                null,
                sortOrder ?: "${GameContract.LoginHistory.COL_LOGIN_AT} DESC"
            )

            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }

        context?.contentResolver?.let { resolver ->
            cursor.setNotificationUri(resolver, uri)
        }
        return cursor
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        val cv = values ?: throw IllegalArgumentException("ContentValues must not be null")
        val db = dbHelper.writableDatabase
        val (table, baseUri) = when (uriMatcher.match(uri)) {
            CODE_GAMES -> GameContract.Games.TABLE_NAME to GameContract.Games.CONTENT_URI
            CODE_FAVORITES -> GameContract.Favorites.TABLE_NAME to GameContract.Favorites.CONTENT_URI
            CODE_COMMENTS -> GameContract.Comments.TABLE_NAME to GameContract.Comments.CONTENT_URI
            CODE_PAGE_LOGS -> GameContract.PageLogs.TABLE_NAME to GameContract.PageLogs.CONTENT_URI
            CODE_LOGIN_HISTORY -> GameContract.LoginHistory.TABLE_NAME to GameContract.LoginHistory.CONTENT_URI
            else -> throw IllegalArgumentException("Insert not supported for URI: $uri")
        }

        val rowId = db.insert(table, null, cv)
        if (rowId <= 0L) {
            throw SQLException("Failed to insert row into $uri")
        }
        val insertedUri = ContentUris.withAppendedId(baseUri, rowId)
        context?.contentResolver?.notifyChange(uri, null)
        return insertedUri
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        val cv = values ?: throw IllegalArgumentException("ContentValues must not be null")
        val db = dbHelper.writableDatabase
        val updatedCount = when (uriMatcher.match(uri)) {
            CODE_GAMES -> db.update(GameContract.Games.TABLE_NAME, cv, selection, selectionArgs)
            CODE_GAME_ID -> {
                val id = ContentUris.parseId(uri).toString()
                db.update(
                    GameContract.Games.TABLE_NAME,
                    cv,
                    "${GameContract.Games.COL_ID} = ?",
                    arrayOf(id)
                )
            }
            CODE_LOGIN_HISTORY -> db.update(
                GameContract.LoginHistory.TABLE_NAME,
                cv,
                selection,
                selectionArgs
            )
            else -> throw IllegalArgumentException("Update not supported for URI: $uri")
        }
        if (updatedCount > 0) {
            context?.contentResolver?.notifyChange(uri, null)
        }
        return updatedCount
    }

    override fun delete(
        uri: Uri,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        val db = dbHelper.writableDatabase
        val deletedCount = when (uriMatcher.match(uri)) {
            CODE_FAVORITES -> db.delete(GameContract.Favorites.TABLE_NAME, selection, selectionArgs)
            CODE_COMMENTS -> db.delete(GameContract.Comments.TABLE_NAME, selection, selectionArgs)
            CODE_COMMENT_ID -> {
                val id = ContentUris.parseId(uri).toString()
                db.delete(
                    GameContract.Comments.TABLE_NAME,
                    "${GameContract.Comments.COL_ID} = ?",
                    arrayOf(id)
                )
            }
            else -> throw IllegalArgumentException("Delete not supported for URI: $uri")
        }
        if (deletedCount > 0) {
            context?.contentResolver?.notifyChange(uri, null)
        }
        return deletedCount
    }

    companion object {
        private const val CODE_GAMES = 100
        private const val CODE_GAME_ID = 101
        private const val CODE_FAVORITES = 200
        private const val CODE_COMMENTS = 300
        private const val CODE_COMMENT_ID = 301
        private const val CODE_PAGE_LOGS = 400
        private const val CODE_LOGIN_HISTORY = 500

        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(GameContract.AUTHORITY, GameContract.Games.PATH, CODE_GAMES)
            addURI(GameContract.AUTHORITY, "${GameContract.Games.PATH}/#", CODE_GAME_ID)
            addURI(GameContract.AUTHORITY, GameContract.Favorites.PATH, CODE_FAVORITES)
            addURI(GameContract.AUTHORITY, GameContract.Comments.PATH, CODE_COMMENTS)
            addURI(GameContract.AUTHORITY, "${GameContract.Comments.PATH}/#", CODE_COMMENT_ID)
            addURI(GameContract.AUTHORITY, GameContract.PageLogs.PATH, CODE_PAGE_LOGS)
            addURI(GameContract.AUTHORITY, GameContract.LoginHistory.PATH, CODE_LOGIN_HISTORY)
        }
    }
}
