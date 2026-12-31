package com.example.backup

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class GoogleUserInfo(
    val email: String?,
    val displayName: String?,
    val photoUrl: String?
)

sealed interface DriveAuthOutcome {
    data class Authorized(val accessToken: String, val accountEmail: String?) : DriveAuthOutcome
    data class NeedsConsent(val pendingIntent: PendingIntent) : DriveAuthOutcome
    data class NeedsConsoleSetup(val rawMessage: String) : DriveAuthOutcome
    data class Cancelled(val detail: String?) : DriveAuthOutcome
    data class Error(val message: String) : DriveAuthOutcome
}

/**
 * Handles Google Play Services OAuth authorization for the hidden appDataFolder scope
 * and encrypted file sync over the Google Drive v3 REST API.
 *
 * All uploaded files are already encrypted client-side with [BackupCrypto] (AES-256-GCM).
 * Requires the app package name + signing SHA-1 to be registered in Google Cloud Console
 * with the Google Drive API enabled (no client secret or google-services.json embedded).
 */
class GoogleDriveBackupClient(private val context: Context) {

    private val authClient get() = Identity.getAuthorizationClient(context)

    suspend fun authorize(): DriveAuthOutcome = withContext(Dispatchers.IO) {
        runCatching {
            val request = AuthorizationRequest.builder()
                .setRequestedScopes(listOf(Scope(DRIVE_APPDATA_SCOPE)))
                .build()
            val result = authClient.authorize(request).awaitResult()
            mapAuthResult(result)
        }.getOrElse { error ->
            classifyAuthError(error)
        }
    }

    /**
     * Parses the Intent returned by Google Play Services' consent/resolution PendingIntent.
     * Note: Play Services sometimes returns Activity.RESULT_CANCELED WITH an error Status
     * payload inside [data]; always pass non-null [data] here before treating as cancelled.
     */
    fun handleAuthorizationIntent(data: Intent?): DriveAuthOutcome {
        if (data == null) {
            return DriveAuthOutcome.Cancelled(null)
        }
        return runCatching {
            val result = authClient.getAuthorizationResultFromIntent(data)
            mapAuthResult(result)
        }.getOrElse { error ->
            classifyAuthError(error)
        }
    }

    private fun classifyAuthError(error: Throwable): DriveAuthOutcome {
        val raw = error.localizedMessage.orEmpty()
        val isCancelled = raw.contains("RESULT_CANCELED", ignoreCase = true) ||
            raw.contains("16:", ignoreCase = true) ||
            raw.contains("12501:", ignoreCase = true)
        if (isCancelled) {
            return DriveAuthOutcome.Cancelled(raw.takeIf { it.isNotBlank() })
        }
        val isUnregistered = raw.contains("UNREGISTERED_ON_API_CONSOLE", ignoreCase = true) ||
            raw.contains("DEVELOPER_ERROR", ignoreCase = true) ||
            raw.contains("status=10", ignoreCase = true) ||
            raw.contains("10:", ignoreCase = true) ||
            raw.contains("12500:", ignoreCase = true)
        if (isUnregistered) {
            return DriveAuthOutcome.NeedsConsoleSetup(raw)
        }
        val friendly = when {
            raw.contains("NETWORK", ignoreCase = true) ||
                raw.contains("7:", ignoreCase = true) ->
                "No internet connection. Please try again."
            raw.contains("SERVICE_MISSING", ignoreCase = true) ||
                raw.contains("SERVICE_DISABLED", ignoreCase = true) ||
                raw.contains("SERVICE_INVALID", ignoreCase = true) ->
                "Google Play Services isn't available on this device."
            raw.contains("API_NOT_CONNECTED", ignoreCase = true) ->
                "Couldn't reach Google right now. Please try again."
            else -> "Couldn't connect to Google right now. Please try again later."
        }
        return DriveAuthOutcome.Error(friendly)
    }

    private fun mapAuthResult(result: AuthorizationResult): DriveAuthOutcome {
        if (result.hasResolution()) {
            val pending = result.pendingIntent
                ?: return DriveAuthOutcome.Error("Missing Google consent prompt.")
            return DriveAuthOutcome.NeedsConsent(pending)
        }
        val token = result.accessToken
        if (token.isNullOrBlank()) {
            return DriveAuthOutcome.Error("Could not obtain Google Drive backup permission.")
        }
        return DriveAuthOutcome.Authorized(
            accessToken = token,
            accountEmail = result.toGoogleSignInAccount()?.email
        )
    }

    /**
     * Fetches the signed-in Google account email, display name, and profile photo URL
     * via Drive v3 about endpoint — requires no extra OAuth scopes beyond drive.appdata.
     */
    suspend fun fetchGoogleUserInfo(accessToken: String): GoogleUserInfo? = withContext(Dispatchers.IO) {
        runCatching {
            val endpoint = "$DRIVE_API_BASE/about?fields=user(emailAddress,displayName,photoLink)"
            val conn = openAuthorizedConnection(endpoint, "GET", accessToken)
            try {
                if (conn.responseCode !in 200..299) return@withContext null
                val body = conn.inputStream.bufferedReader(StandardCharsets.UTF_8).readText()
                val user = JSONObject(body).optJSONObject("user") ?: return@withContext null
                GoogleUserInfo(
                    email = user.optString("emailAddress").takeIf { it.isNotBlank() },
                    displayName = user.optString("displayName").takeIf { it.isNotBlank() },
                    photoUrl = user.optString("photoLink").takeIf { it.isNotBlank() }
                )
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    suspend fun findLatestBackup(accessToken: String): RemoteBackupInfo? = withContext(Dispatchers.IO) {
        // List this app's isolated appDataFolder directly (no q= filter or orderBy edge cases)
        // and pick the newest non-trashed backup locally, preferring the canonical filename.
        val endpoint = "$DRIVE_API_BASE/files?spaces=appDataFolder&fields=files(id,name,modifiedTime,size,trashed)&pageSize=50"
        val conn = openAuthorizedConnection(endpoint, "GET", accessToken)
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException(readErrorMessage(conn, "Couldn't check your Google backup right now."))
            }
            val body = conn.inputStream.bufferedReader(StandardCharsets.UTF_8).readText()
            val files = JSONObject(body).optJSONArray("files") ?: return@withContext null
            if (files.length() == 0) return@withContext null

            val candidates = buildList {
                for (i in 0 until files.length()) {
                    val obj = files.optJSONObject(i) ?: continue
                    val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
                    val trashed = obj.optBoolean("trashed", false)
                    val name = obj.optString("name", BACKUP_FILE_NAME)
                    val modified = parseIsoTimestamp(obj.optString("modifiedTime"))
                    val size = obj.optString("size").toLongOrNull() ?: 0L
                    add(Triple(RemoteBackupInfo(id, name, modified, size), trashed, name))
                }
            }.filter { !it.second }
            if (candidates.isEmpty()) return@withContext null

            val best = candidates.sortedWith(
                compareByDescending<Triple<RemoteBackupInfo, Boolean, String>> {
                    it.third.equals(BACKUP_FILE_NAME, ignoreCase = true)
                }.thenByDescending {
                    it.third.endsWith(".json", ignoreCase = true)
                }.thenByDescending {
                    it.first.modifiedAtMillis
                }
            ).firstOrNull()?.first

            best
        } finally {
            conn.disconnect()
        }
    }

    suspend fun downloadBackup(accessToken: String, fileId: String): String = withContext(Dispatchers.IO) {
        val endpoint = "$DRIVE_API_BASE/files/${URLEncoder.encode(fileId, "UTF-8")}?alt=media"
        val conn = openAuthorizedConnection(endpoint, "GET", accessToken)
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException(readErrorMessage(conn, "Could not download backup right now."))
            }
            conn.inputStream.bufferedReader(StandardCharsets.UTF_8).readText()
        } finally {
            conn.disconnect()
        }
    }

    /**
     * Uploads the latest encrypted backup envelope. If [existingFileId] is provided (or an
     * existing backup file is discovered), it updates that file in place instead of creating duplicates.
     */
    suspend fun uploadBackup(
        accessToken: String,
        encryptedEnvelopeJson: String,
        existingFileId: String? = null
    ): RemoteBackupInfo = withContext(Dispatchers.IO) {
        val targetFileId = existingFileId ?: findLatestBackup(accessToken)?.fileId
        val payloadBytes = encryptedEnvelopeJson.toByteArray(StandardCharsets.UTF_8)

        if (!targetFileId.isNullOrBlank()) {
            val endpoint = "$DRIVE_UPLOAD_BASE/files/${URLEncoder.encode(targetFileId, "UTF-8")}?uploadType=media&fields=id,name,modifiedTime,size"
            val conn = openAuthorizedConnection(endpoint, "PATCH", accessToken).apply {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setFixedLengthStreamingMode(payloadBytes.size)
            }
            try {
                BufferedOutputStream(conn.outputStream).use { it.write(payloadBytes) }
                val code = conn.responseCode
                if (code == 404) {
                    conn.disconnect()
                    return@withContext createBackupFile(accessToken, payloadBytes)
                }
                if (code !in 200..299) {
                    throw IllegalStateException(readErrorMessage(conn, "Could not update Google backup right now."))
                }
                val body = conn.inputStream.bufferedReader(StandardCharsets.UTF_8).readText()
                parseRemoteFileResponse(body, payloadBytes.size.toLong())
            } finally {
                conn.disconnect()
            }
        } else {
            createBackupFile(accessToken, payloadBytes)
        }
    }

    private fun createBackupFile(accessToken: String, payloadBytes: ByteArray): RemoteBackupInfo {
        val boundary = "MoonPhaseBoundary${System.currentTimeMillis()}"
        val metadataJson = JSONObject().apply {
            put("name", BACKUP_FILE_NAME)
            put("parents", JSONArray().put("appDataFolder"))
            put("mimeType", "application/json")
        }.toString()

        val prefix = buildString {
            append("--").append(boundary).append("\r\n")
            append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
            append(metadataJson).append("\r\n")
            append("--").append(boundary).append("\r\n")
            append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
        }.toByteArray(StandardCharsets.UTF_8)
        val suffix = "\r\n--$boundary--\r\n".toByteArray(StandardCharsets.UTF_8)
        val totalLen = prefix.size + payloadBytes.size + suffix.size

        val endpoint = "$DRIVE_UPLOAD_BASE/files?uploadType=multipart&fields=id,name,modifiedTime,size"
        val conn = openAuthorizedConnection(endpoint, "POST", accessToken).apply {
            doOutput = true
            setRequestProperty("Content-Type", "multipart/related; boundary=$boundary")
            setFixedLengthStreamingMode(totalLen)
        }
        return try {
            BufferedOutputStream(conn.outputStream).use { out ->
                out.write(prefix)
                out.write(payloadBytes)
                out.write(suffix)
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException(readErrorMessage(conn, "Could not create Google backup right now."))
            }
            val body = conn.inputStream.bufferedReader(StandardCharsets.UTF_8).readText()
            parseRemoteFileResponse(body, payloadBytes.size.toLong())
        } finally {
            conn.disconnect()
        }
    }

    suspend fun deleteBackup(accessToken: String, fileId: String) = withContext(Dispatchers.IO) {
        val endpoint = "$DRIVE_API_BASE/files/${URLEncoder.encode(fileId, "UTF-8")}"
        val conn = openAuthorizedConnection(endpoint, "DELETE", accessToken)
        try {
            val code = conn.responseCode
            if (code !in 200..299 && code != 404) {
                throw IllegalStateException(readErrorMessage(conn, "Could not delete backup right now."))
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun parseRemoteFileResponse(body: String, fallbackSize: Long): RemoteBackupInfo {
        val obj = JSONObject(body)
        return RemoteBackupInfo(
            fileId = obj.getString("id"),
            name = obj.optString("name", BACKUP_FILE_NAME),
            modifiedAtMillis = parseIsoTimestamp(obj.optString("modifiedTime"))
                .takeIf { it > 0L } ?: System.currentTimeMillis(),
            sizeBytes = obj.optString("size").toLongOrNull() ?: fallbackSize
        )
    }

    private fun openAuthorizedConnection(
        endpoint: String,
        method: String,
        accessToken: String
    ): HttpURLConnection {
        return (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 15_000
            readTimeout = 20_000
            setRequestProperty("Authorization", "Bearer $accessToken")
            setRequestProperty("Accept", "application/json")
        }
    }

    private fun readErrorMessage(conn: HttpURLConnection, fallback: String): String {
        val code = runCatching { conn.responseCode }.getOrDefault(0)
        return when (code) {
            401 -> "Please reconnect your Google account."
            403 -> "Google backup isn't ready for this account right now."
            404 -> "No backup was found on your Google account."
            429, in 500..599 -> "Google backup is busy right now. Please try again soon."
            else -> fallback
        }
    }

    private fun parseIsoTimestamp(raw: String): Long {
        if (raw.isBlank()) return 0L
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'"
        )
        for (pattern in patterns) {
            val parsed = runCatching {
                SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }.parse(raw)?.time
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return 0L
    }

    private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { value ->
            if (cont.isActive) cont.resume(value)
        }
        addOnFailureListener { exc ->
            if (cont.isActive) cont.resumeWithException(exc)
        }
        addOnCanceledListener {
            cont.cancel()
        }
    }

    companion object {
        const val DRIVE_APPDATA_SCOPE = "https://www.googleapis.com/auth/drive.appdata"
        const val BACKUP_FILE_NAME = "moonphase-backup.enc.json"
        private const val DRIVE_API_BASE = "https://www.googleapis.com/drive/v3"
        private const val DRIVE_UPLOAD_BASE = "https://www.googleapis.com/upload/drive/v3"
    }
}
