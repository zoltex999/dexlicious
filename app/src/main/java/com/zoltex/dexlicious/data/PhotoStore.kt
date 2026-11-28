package com.zoltex.dexlicious.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.core.graphics.scale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

class PhotoStore(context: Context) {
    private val photosDir = File(context.filesDir, "photos")
    private val pendingDir = File(context.cacheDir, "pending")

    private val _version = MutableStateFlow(0)
    val version: StateFlow<Int> = _version.asStateFlow()

    suspend fun pendingFromBytes(bytes: ByteArray): File? = withContext(Dispatchers.IO) {
        val bitmap = decodeScaled(bytes) ?: return@withContext null
        writeJpeg(bitmap, newPendingFile())
    }

    suspend fun pendingFromBitmap(bitmap: Bitmap): File? = withContext(Dispatchers.IO) {
        writeJpeg(scaleDown(bitmap), newPendingFile())
    }

    suspend fun commit(pending: File, id: Long): String? = withContext(Dispatchers.IO) {
        photosDir.mkdirs()
        val target = File(photosDir, "$id.jpg")
        val moved = pending.renameTo(target) || runCatching {
            pending.copyTo(target, overwrite = true)
            pending.delete()
        }.isSuccess
        if (moved) {
            _version.update { it + 1 }
            target.absolutePath
        } else {
            null
        }
    }

    suspend fun delete(id: Long) = withContext(Dispatchers.IO) {
        File(photosDir, "$id.jpg").delete()
        _version.update { it + 1 }
    }

    suspend fun discard(pending: File?) = withContext(Dispatchers.IO) {
        pending?.delete()
    }

    suspend fun clearAll() = withContext(Dispatchers.IO) {
        photosDir.deleteRecursively()
        pendingDir.deleteRecursively()
        _version.update { it + 1 }
    }

    suspend fun prune(validIds: Set<Long>) = withContext(Dispatchers.IO) {
        pendingDir.deleteRecursively()
        photosDir.listFiles()?.forEach { file ->
            val id = file.nameWithoutExtension.toLongOrNull()
            if (id == null || id !in validIds) file.delete()
        }
    }

    private fun newPendingFile(): File {
        pendingDir.mkdirs()
        return File(pendingDir, UUID.randomUUID().toString() + ".jpg")
    }

    private fun decodeScaled(bytes: ByteArray): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX_SIZE) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options) ?: return null
        return scaleDown(bitmap)
    }

    private fun scaleDown(bitmap: Bitmap): Bitmap {
        val longest = max(bitmap.width, bitmap.height)
        if (longest <= MAX_SIZE) return bitmap
        val ratio = MAX_SIZE.toFloat() / longest
        return bitmap.scale(
            (bitmap.width * ratio).roundToInt().coerceAtLeast(1),
            (bitmap.height * ratio).roundToInt().coerceAtLeast(1),
        )
    }

    private fun writeJpeg(bitmap: Bitmap, file: File): File? = runCatching {
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, QUALITY, it) }
        file
    }.getOrNull()

    private companion object {
        const val MAX_SIZE = 1024
        const val QUALITY = 85
    }
}
