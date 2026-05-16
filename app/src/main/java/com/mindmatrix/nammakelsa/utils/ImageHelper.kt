package com.mindmatrix.nammakelsa.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ImageHelper {
    fun createCameraUri(context: Context): Uri {
        val file = createImageFile(context, "camera")
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun compressImage(context: Context, imageUri: Uri, prefix: String = "work"): String? {
        return runCatching {
            val bitmap = decodeBitmap(context, imageUri)
            val scaled = scaleBitmap(bitmap, 1280)
            val file = createImageFile(context, prefix)
            FileOutputStream(file).use { stream ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 78, stream)
            }
            if (scaled !== bitmap) bitmap.recycle()
            file.absolutePath
        }.getOrNull()
    }

    fun deleteImage(path: String): Boolean {
        val file = File(path)
        return file.exists() && file.delete()
    }

    private fun decodeBitmap(context: Context, uri: Uri): Bitmap {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, _, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
    }

    private fun scaleBitmap(bitmap: Bitmap, maxSide: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxSide && height <= maxSide) return bitmap
        val ratio = maxSide.toFloat() / maxOf(width, height).toFloat()
        return Bitmap.createScaledBitmap(bitmap, (width * ratio).toInt(), (height * ratio).toInt(), true)
    }

    private fun createImageFile(context: Context, prefix: String): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.getDefault()).format(Date())
        val storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            ?: File(context.filesDir, "images").also { it.mkdirs() }
        return File.createTempFile("NK_${prefix}_${timeStamp}_", ".jpg", storageDir)
    }

    fun isReadableImage(path: String): Boolean = BitmapFactory.decodeFile(path) != null
}
