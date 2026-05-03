package com.example.module5_2

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class PhotoRepository(private val context: Context) {

    private val photosDir: File
        get() = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            ?: context.filesDir

    fun createTempPhotoFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "IMG_${timeStamp}.jpg"
        return File(photosDir, fileName)
    }

    fun getUriForFile(file: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    suspend fun loadAllPhotos(): List<File> = withContext(Dispatchers.IO) {
        photosDir.listFiles()?.filter { file ->
            file.isFile && file.name.matches(Regex("IMG_\\d{8}_\\d{6}\\.jpg"))
        }?.sortedByDescending { it.lastModified() } ?: emptyList()
    }

    suspend fun loadPhotoBitmap(file: File, targetWidth: Int = 300): Bitmap? =
        withContext(Dispatchers.IO) {
            try {
                val options = BitmapFactory.Options().apply {
                    inJustDecodeBounds = true
                }
                BitmapFactory.decodeFile(file.absolutePath, options)

                var sampleSize = 1
                while (options.outWidth / sampleSize > targetWidth) {
                    sampleSize *= 2
                }

                BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                }.let {
                    BitmapFactory.decodeFile(file.absolutePath, it)
                }
            } catch (e: Exception) {
                null
            }
        }
}