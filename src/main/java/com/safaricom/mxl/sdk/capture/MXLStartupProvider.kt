package com.safaricom.mxl.sdk.capture

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.SystemClock
import com.safaricom.mxl.sdk.di.MXLServiceLocator

class MXLStartupProvider : ContentProvider() {

    companion object {
        private var startupTime = SystemClock.elapsedRealtime()
    }

    override fun onCreate(): Boolean {
        // This runs very early in the app lifecycle
        // We can't use MXLMonitor yet as it might not be initialized
        // But we can record the time
        return true
    }

    // Other ContentProvider methods are not used
    override fun query(uri: Uri, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor? = null
    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0
}
