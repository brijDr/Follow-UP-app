package com.brdstudio.followup.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max

/** About-page pictures, kept as small JPEGs in the app's own storage. */
object Images {

    private const val MAX_SIDE = 1280
    private const val QUALITY = 80

    /** Copies the picked picture into [dir], scaled down. Returns the new file name. */
    fun save(context: Context, dir: File, uri: Uri): String? {
        return try {
            dir.mkdirs()
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            val longest = max(bounds.outWidth, bounds.outHeight)
            if (longest <= 0) return null

            var sample = 1
            while (longest / (sample * 2) >= MAX_SIDE) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            val decoded = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            } ?: return null

            val side = max(decoded.width, decoded.height)
            val bmp = if (side > MAX_SIDE) {
                val k = MAX_SIDE.toFloat() / side
                Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * k).toInt().coerceAtLeast(1),
                    (decoded.height * k).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                decoded
            }

            val name = UUID.randomUUID().toString() + ".jpg"
            FileOutputStream(File(dir, name)).use { out ->
                bmp.compress(Bitmap.CompressFormat.JPEG, QUALITY, out)
            }
            name
        } catch (t: Throwable) {
            null
        }
    }

    fun load(dir: File, name: String): ImageBitmap? {
        if (name.isEmpty()) return null
        return try {
            val f = File(dir, File(name).name)
            if (!f.exists()) null else BitmapFactory.decodeFile(f.path)?.asImageBitmap()
        } catch (t: Throwable) {
            null
        }
    }
}
