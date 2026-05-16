package com.example.myapp

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri

class WorksProvider : ContentProvider() {

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        val context = context ?: return null

        // 1. K-n-jibou instance dyal l-Base Room
        val db = AppDatabase.getInstance(context)

        // 2. K-n-rej3ou l-Cursor nichan mn l-table "local_reports"
        // Hna khass t-koun l-query b SQL nichan bach t-jawbi l-Terminal
        return db.query("SELECT * FROM local_reports", null)
    }

    override fun getType(uri: Uri): String? {
        return "vnd.android.cursor.dir/vnd.com.example.myapp.provider.local_reports"
    }

    // Hado ghadi n-khlliwhom b7al hakda hit l-test ghir 3la l-Lecture (query)
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0
}