package com.example.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Stores user profile avatars strictly in app-private internal storage so no
 * storage permissions are required and images work offline after caching.
 */
object ProfilePhotoStore {

    private const val CUSTOM_PHOTO_NAME = "profile_custom_avatar.jpg"
    private const val GOOGLE_PHOTO_NAME = "profile_google_avatar.jpg"

    fun customPhotoFile(context: Context): File = File(context.filesDir, CUSTOM_PHOTO_NAME)

    fun googlePhotoFile(context: Context): File = File(context.filesDir, GOOGLE_PHOTO_NAME)

    suspend fun saveCustomPhotoFromUri(context: Context, uri: Uri): Long = withContext(Dispatchers.IO) {
        val target = customPhotoFile(context)
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IllegalStateException("Could not open selected image")
        input.use { stream ->
            target.outputStream().use { out ->
                stream.copyTo(out)
            }
        }
        System.currentTimeMillis()
    }

    suspend fun downloadGooglePhoto(context: Context, photoUrl: String): Long? = withContext(Dispatchers.IO) {
        if (photoUrl.isBlank()) return@withContext null
        runCatching {
            val conn = (URL(photoUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 15_000
                instanceFollowRedirects = true
            }
            try {
                if (conn.responseCode !in 200..299) return@withContext null
                val target = googlePhotoFile(context)
                conn.inputStream.use { stream ->
                    target.outputStream().use { out ->
                        stream.copyTo(out)
                    }
                }
                System.currentTimeMillis()
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    fun deleteCustomPhoto(context: Context) {
        runCatching { customPhotoFile(context).delete() }
    }

    fun deleteGooglePhoto(context: Context) {
        runCatching { googlePhotoFile(context).delete() }
    }

    fun clearAll(context: Context) {
        deleteCustomPhoto(context)
        deleteGooglePhoto(context)
    }
}
