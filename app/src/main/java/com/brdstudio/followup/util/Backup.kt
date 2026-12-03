package com.brdstudio.followup.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns

object Backup {

    /** Keep read and write access to the chosen file across restarts. */
    fun remember(context: Context, uri: Uri) {
        try {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
        } catch (_: Throwable) {
        }
    }

    fun write(context: Context, uri: Uri, text: String): Boolean {
        return try {
            val stream = context.contentResolver.openOutputStream(uri, "wt") ?: return false
            stream.use { out ->
                out.write(text.toByteArray())
                out.flush()
            }
            true
        } catch (t: Throwable) {
            false
        }
    }

    fun read(context: Context, uri: Uri): String? = try {
        context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
    } catch (t: Throwable) {
        null
    }

    fun nameOf(context: Context, uri: Uri): String {
        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                val i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (i >= 0 && c.moveToFirst()) return c.getString(i) ?: "backup.json"
            }
        } catch (_: Throwable) {
        }
        return uri.lastPathSegment ?: "backup.json"
    }

    fun suggestedFileName(): String = "FollowUP-backup.json"
}
