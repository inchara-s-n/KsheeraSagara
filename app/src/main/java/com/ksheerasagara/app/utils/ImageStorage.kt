package com.ksheerasagara.app.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImageStorage @Inject constructor() {
    fun compressIntoAppStorage(context: Context, uri: Uri, prefix: String): String? {
        val resolver = context.contentResolver
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        val original = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
        val scale = (1280f / maxOf(original.width, original.height)).coerceAtMost(1f)
        val bitmap = if (scale < 1f) Bitmap.createScaledBitmap(
            original,
            (original.width * scale).toInt(),
            (original.height * scale).toInt(),
            true
        ) else original
        val dir = File(context.filesDir, "images").apply { mkdirs() }
        val file = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 78, it) }
        if (bitmap !== original) bitmap.recycle()
        original.recycle()
        return file.absolutePath
    }

    fun delete(path: String?) {
        if (!path.isNullOrBlank()) File(path).delete()
    }
}
