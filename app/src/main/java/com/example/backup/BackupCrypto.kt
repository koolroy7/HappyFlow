package com.example.backup

import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

data class EncryptedBackupMetadata(
    val format: String,
    val version: Int,
    val createdAtMillis: Long,
    val entryCount: Int,
    val iterations: Int,
    val saltBase64: String,
    val ivBase64: String,
    val ciphertextBase64: String
)

/**
 * Pure-Kotlin zero-knowledge backup encryption using PBKDF2-HMAC-SHA256 + AES-256-GCM.
 * Compatible with Android API 24+ and standard JVM unit tests without android.util.Base64
 * or stubbed org.json dependencies.
 */
object BackupCrypto {

    const val BACKUP_FORMAT = "moonphase-encrypted-backup"
    const val BACKUP_VERSION = 1
    const val MIN_PASSPHRASE_LENGTH = 6

    private const val KDF_ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val CIPHER_TRANSFORMATION = "AES/GCM/NoPadding"
    private const val DEFAULT_ITERATIONS = 120_000
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val KEY_BITS = 256
    private const val TAG_BITS = 128

    private val random = SecureRandom()

    fun isEncryptedBackup(rawText: String): Boolean {
        return runCatching {
            parseEnvelope(rawText) != null
        }.getOrDefault(false)
    }

    fun peekMetadata(envelopeJson: String): EncryptedBackupMetadata? {
        return runCatching { parseEnvelope(envelopeJson) }.getOrNull()
    }

    fun encryptBackup(
        plaintextJson: String,
        passphrase: String,
        entryCount: Int,
        createdAtMillis: Long = System.currentTimeMillis(),
        iterations: Int = DEFAULT_ITERATIONS
    ): String {
        require(passphrase.length >= MIN_PASSPHRASE_LENGTH) {
            "Passphrase must be at least $MIN_PASSPHRASE_LENGTH characters"
        }
        val salt = ByteArray(SALT_BYTES).also { random.nextBytes(it) }
        val iv = ByteArray(IV_BYTES).also { random.nextBytes(it) }
        val keyBytes = deriveKey(passphrase, salt, iterations)
        val secretKey = SecretKeySpec(keyBytes, "AES")

        val cipher = Cipher.getInstance(CIPHER_TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(TAG_BITS, iv))
        val ciphertext = cipher.doFinal(plaintextJson.toByteArray(StandardCharsets.UTF_8))
        keyBytes.fill(0)

        val saltB64 = Base64Codec.encode(salt)
        val ivB64 = Base64Codec.encode(iv)
        val ctB64 = Base64Codec.encode(ciphertext)

        return buildString {
            append('{')
            append("\"app\":\"MoonPhase\",")
            append("\"format\":\"").append(BACKUP_FORMAT).append("\",")
            append("\"version\":").append(BACKUP_VERSION).append(',')
            append("\"kdf\":\"").append(KDF_ALGORITHM).append("\",")
            append("\"iterations\":").append(iterations).append(',')
            append("\"salt\":\"").append(saltB64).append("\",")
            append("\"cipher\":\"AES-256-GCM\",")
            append("\"iv\":\"").append(ivB64).append("\",")
            append("\"ciphertext\":\"").append(ctB64).append("\",")
            append("\"createdAtMillis\":").append(createdAtMillis).append(',')
            append("\"entryCount\":").append(entryCount.coerceAtLeast(0))
            append('}')
        }
    }

    fun decryptBackup(envelopeJson: String, passphrase: String): String {
        val meta = parseEnvelope(envelopeJson)
            ?: throw IllegalArgumentException("Unrecognized encrypted backup format")
        require(passphrase.isNotEmpty()) { "Passphrase is required to decrypt backup" }
        require(meta.iterations in 10_000..1_000_000) { "Unsupported key derivation settings" }

        val salt = Base64Codec.decode(meta.saltBase64)
        val iv = Base64Codec.decode(meta.ivBase64)
        val ciphertext = Base64Codec.decode(meta.ciphertextBase64)

        require(salt.size == SALT_BYTES) { "Invalid backup salt" }
        require(iv.size == IV_BYTES) { "Invalid backup IV" }
        require(ciphertext.size >= 16) { "Corrupted backup payload" }

        val keyBytes = deriveKey(passphrase, salt, meta.iterations)
        val secretKey = SecretKeySpec(keyBytes, "AES")

        return try {
            val cipher = Cipher.getInstance(CIPHER_TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(TAG_BITS, iv))
            val plaintext = cipher.doFinal(ciphertext)
            String(plaintext, StandardCharsets.UTF_8)
        } catch (e: Exception) {
            throw IllegalArgumentException("Incorrect passphrase or tampered backup file", e)
        } finally {
            keyBytes.fill(0)
        }
    }

    private fun deriveKey(passphrase: String, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(passphrase.toCharArray(), salt, iterations, KEY_BITS)
        return try {
            SecretKeyFactory.getInstance(KDF_ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun parseEnvelope(json: String): EncryptedBackupMetadata? {
        val trimmed = json.trimStart('\uFEFF').trim()
        if (!trimmed.startsWith("{") || !trimmed.endsWith("}")) return null
        val fields = parseFlatJsonObject(trimmed) ?: return null
        val format = fields["format"] ?: return null
        if (format != BACKUP_FORMAT) return null
        val version = fields["version"]?.toIntOrNull() ?: return null
        if (version != BACKUP_VERSION) return null
        val iterations = fields["iterations"]?.toIntOrNull() ?: return null
        val salt = fields["salt"]?.takeIf { it.isNotBlank() } ?: return null
        val iv = fields["iv"]?.takeIf { it.isNotBlank() } ?: return null
        val ciphertext = fields["ciphertext"]?.takeIf { it.isNotBlank() } ?: return null
        val createdAt = fields["createdAtMillis"]?.toLongOrNull() ?: 0L
        val entryCount = fields["entryCount"]?.toIntOrNull() ?: 0
        return EncryptedBackupMetadata(
            format = format,
            version = version,
            createdAtMillis = createdAt,
            entryCount = entryCount,
            iterations = iterations,
            saltBase64 = salt,
            ivBase64 = iv,
            ciphertextBase64 = ciphertext
        )
    }

    private fun parseFlatJsonObject(input: String): Map<String, String>? {
        val result = mutableMapOf<String, String>()
        var i = 0
        val n = input.length

        fun skipWs() {
            while (i < n && input[i].isWhitespace()) i++
        }

        fun readString(): String? {
            if (i >= n || input[i] != '"') return null
            i++
            val sb = StringBuilder()
            while (i < n) {
                val ch = input[i++]
                when (ch) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (i >= n) return null
                        when (val esc = input[i++]) {
                            '"', '\\', '/' -> sb.append(esc)
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            else -> sb.append(esc)
                        }
                    }
                    else -> sb.append(ch)
                }
            }
            return null
        }

        fun readRawValue(): String? {
            val start = i
            while (i < n && input[i] != ',' && input[i] != '}') i++
            return input.substring(start, i).trim().takeIf { it.isNotEmpty() }
        }

        skipWs()
        if (i >= n || input[i] != '{') return null
        i++
        skipWs()
        if (i < n && input[i] == '}') return result

        while (i < n) {
            skipWs()
            val key = readString() ?: return null
            skipWs()
            if (i >= n || input[i] != ':') return null
            i++
            skipWs()
            val value = if (i < n && input[i] == '"') readString() else readRawValue()
            if (value == null) return null
            result[key] = value
            skipWs()
            if (i >= n) return null
            when (input[i]) {
                ',' -> i++
                '}' -> {
                    i++
                    skipWs()
                    return if (i == n) result else null
                }
                else -> return null
            }
        }
        return null
    }

    /**
     * Minimal RFC 4648 Base64 codec (no line wraps) compatible with API 24+ and JVM tests.
     */
    internal object Base64Codec {
        private const val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
        private val REVERSE = IntArray(128) { -1 }.apply {
            for (idx in ALPHABET.indices) this[ALPHABET[idx].code] = idx
        }

        fun encode(data: ByteArray): String {
            if (data.isEmpty()) return ""
            val out = StringBuilder(((data.size + 2) / 3) * 4)
            var i = 0
            while (i < data.size) {
                val b0 = data[i].toInt() and 0xFF
                val b1 = if (i + 1 < data.size) data[i + 1].toInt() and 0xFF else 0
                val b2 = if (i + 2 < data.size) data[i + 2].toInt() and 0xFF else 0
                val triple = (b0 shl 16) or (b1 shl 8) or b2

                out.append(ALPHABET[(triple ushr 18) and 0x3F])
                out.append(ALPHABET[(triple ushr 12) and 0x3F])
                out.append(if (i + 1 < data.size) ALPHABET[(triple ushr 6) and 0x3F] else '=')
                out.append(if (i + 2 < data.size) ALPHABET[triple and 0x3F] else '=')
                i += 3
            }
            return out.toString()
        }

        fun decode(input: String): ByteArray {
            val clean = input.filterNot { it.isWhitespace() }
            if (clean.isEmpty()) return ByteArray(0)
            require(clean.length % 4 == 0) { "Invalid Base64 length" }
            val padding = when {
                clean.endsWith("==") -> 2
                clean.endsWith("=") -> 1
                else -> 0
            }
            val outLen = (clean.length / 4) * 3 - padding
            val out = ByteArray(outLen)
            var outIdx = 0
            var i = 0
            while (i < clean.length) {
                val c0 = decodeChar(clean[i])
                val c1 = decodeChar(clean[i + 1])
                val c2 = if (clean[i + 2] == '=') 0 else decodeChar(clean[i + 2])
                val c3 = if (clean[i + 3] == '=') 0 else decodeChar(clean[i + 3])
                val triple = (c0 shl 18) or (c1 shl 12) or (c2 shl 6) or c3
                if (outIdx < outLen) out[outIdx++] = ((triple ushr 16) and 0xFF).toByte()
                if (outIdx < outLen) out[outIdx++] = ((triple ushr 8) and 0xFF).toByte()
                if (outIdx < outLen) out[outIdx++] = (triple and 0xFF).toByte()
                i += 4
            }
            return out
        }

        private fun decodeChar(c: Char): Int {
            val code = c.code
            if (code >= 128 || REVERSE[code] == -1) {
                throw IllegalArgumentException("Invalid Base64 character: $c")
            }
            return REVERSE[code]
        }
    }
}
