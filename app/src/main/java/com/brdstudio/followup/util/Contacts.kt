package com.brdstudio.followup.util

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract

object Contacts {

    /**
     * Reads the number of the contact row the user picked. The picker hands this app
     * a temporary right to read just that row, so no contacts permission is needed.
     */
    fun numberFrom(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.query(
                uri,
                arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                null,
                null,
                null
            )?.use { c ->
                if (c.moveToFirst()) clean(c.getString(0).orEmpty()).ifBlank { null } else null
            }
        } catch (t: Throwable) {
            null
        }
    }

    /** "+91 98765-43210" -> "9876543210". Other countries keep their + number. */
    fun clean(raw: String): String {
        var digits = raw.filter { it.isDigit() }
        if (digits.length == 12 && digits.startsWith("91")) {
            digits = digits.substring(2)
        } else if (digits.length == 11 && digits.startsWith("0")) {
            digits = digits.substring(1)
        }
        return if (digits.length == 10) digits else raw.filter { it.isDigit() || it == '+' }
    }
}
