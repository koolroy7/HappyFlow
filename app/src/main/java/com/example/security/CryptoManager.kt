package com.example.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.compose.runtime.Immutable
import java.nio.ByteBuffer
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec

@Immutable
data class EncryptionStatus(
    val algorithm: String = "AES-256-GCM",
    val keyStorage: String = "Android Keystore",
    val pinIterations: Int = 100_000,
    val isKeyPresent: Boolean = false,
    val isHardwareBackedLikely: Boolean = false
)

/**
 * Handles local field-level encryption using a non-exportable 256-bit AES key
 * stored in AndroidKeyStore with AES/GCM/NoPadding and unique 12-byte IVs.
 * Also handles salted PBKDF2-HMAC-SHA256 hashing for the optional app PIN lock.
 */
class CryptoManager {

    private val keyStore: KeyStore by lazy {
        KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
    }
    private val secureRandom = SecureRandom()

    @Volatile
    private var cachedMasterKey: SecretKey? = null

    private fun getOrCreateMasterKey(): SecretKey {
        cachedMasterKey?.let { return it }
        return synchronized(this) {
            cachedMasterKey?.let { return it }
            val existing = keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry
            if (existing != null) {
                cachedMasterKey = existing.secretKey
                return@synchronized existing.secretKey
            }

            val keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                ANDROID_KEYSTORE
            )
            val spec = KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build()
            keyGenerator.init(spec)
            keyGenerator.generateKey().also { cachedMasterKey = it }
        }
    }

    fun getStatus(): EncryptionStatus {
        val keyExists = cachedMasterKey != null ||
            runCatching { keyStore.containsAlias(KEY_ALIAS) }.getOrDefault(false)
        return EncryptionStatus(
            algorithm = "AES-256-GCM",
            keyStorage = "Android Keystore",
            pinIterations = PIN_ITERATIONS,
            isKeyPresent = keyExists,
            isHardwareBackedLikely = keyExists
        )
    }

    /**
     * Encrypts plaintext into Base64( [1-byte ivLen][12-byte IV][ciphertext + 128-bit GCM tag] ).
     * Returns an empty string only if the input is null.
     */
    fun encrypt(plaintext: String): String {
        val key = getOrCreateMasterKey()
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val iv = cipher.iv
        val cipherBytes = cipher.doFinal(plaintext.toByteArray(StandardCharsets.UTF_8))

        val buffer = ByteBuffer.allocate(1 + iv.size + cipherBytes.size)
        buffer.put(iv.size.toByte())
        buffer.put(iv)
        buffer.put(cipherBytes)
        return Base64.encodeToString(buffer.array(), Base64.NO_WRAP)
    }

    /**
     * Decrypts a payload produced by [encrypt]. Returns null on authentication failure
     * or malformed ciphertext (tamper detection via GCM auth tag).
     */
    fun decrypt(encodedPayload: String): String? {
        if (encodedPayload.isEmpty()) return null
        return try {
            val raw = Base64.decode(encodedPayload, Base64.NO_WRAP)
            if (raw.size < 1 + GCM_IV_LENGTH + 16) return null
            val buffer = ByteBuffer.wrap(raw)
            val ivLength = buffer.get().toInt() and 0xFF
            if (ivLength != GCM_IV_LENGTH || buffer.remaining() < ivLength + 16) return null
            val iv = ByteArray(ivLength)
            buffer.get(iv)
            val cipherBytes = ByteArray(buffer.remaining())
            buffer.get(cipherBytes)

            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateMasterKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
            String(cipher.doFinal(cipherBytes), StandardCharsets.UTF_8)
        } catch (e: java.security.InvalidKeyException) {
            cachedMasterKey = null
            null
        } catch (e: java.security.KeyStoreException) {
            cachedMasterKey = null
            null
        } catch (e: java.security.UnrecoverableKeyException) {
            cachedMasterKey = null
            null
        } catch (_: Throwable) {
            null
        }
    }

    /** Cryptographic erasure: deletes the master key from Android Keystore. */
    @Synchronized
    fun destroyKeyAndRegenerate() {
        cachedMasterKey = null
        runCatching {
            if (keyStore.containsAlias(KEY_ALIAS)) {
                keyStore.deleteEntry(KEY_ALIAS)
            }
        }
    }

    fun generateSaltBase64(): String {
        val salt = ByteArray(16)
        secureRandom.nextBytes(salt)
        return Base64.encodeToString(salt, Base64.NO_WRAP)
    }

    fun hashPin(pin: String, saltBase64: String): String {
        val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
        val spec = PBEKeySpec(pin.toCharArray(), salt, PIN_ITERATIONS, 256)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val derived = factory.generateSecret(spec).encoded
        spec.clearPassword()
        return Base64.encodeToString(derived, Base64.NO_WRAP)
    }

    /** Constant-time PIN verification to mitigate timing side-channels. */
    fun verifyPin(enteredPin: String, storedHashBase64: String, storedSaltBase64: String): Boolean {
        if (enteredPin.isBlank() || storedHashBase64.isBlank() || storedSaltBase64.isBlank()) return false
        val candidate = hashPin(enteredPin, storedSaltBase64)
        return MessageDigest.isEqual(
            candidate.toByteArray(StandardCharsets.UTF_8),
            storedHashBase64.toByteArray(StandardCharsets.UTF_8)
        )
    }

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "moonphase_master_aes256_gcm_key"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_IV_LENGTH = 12
        private const val GCM_TAG_BITS = 128
        private const val PIN_ITERATIONS = 100_000
    }
}
