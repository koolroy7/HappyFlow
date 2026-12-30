package com.example

import com.example.backup.BackupCrypto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupCryptoTest {

    private val samplePlaintext = """
        {"app":"MoonPhase","schemaVersion":2,"displayName":"Ananya","logs":[{"date":"2026-12-21","flow":"MEDIUM","notes":"Cozy evening"}]}
    """.trimIndent()

    @Test
    fun encryptAndDecrypt_roundTripsPlaintextAndMetadata() {
        val envelope = BackupCrypto.encryptBackup(
            plaintextJson = samplePlaintext,
            passphrase = "moon-cat-passphrase",
            entryCount = 14,
            createdAtMillis = 1798000000000L,
            iterations = 20_000
        )

        assertTrue(BackupCrypto.isEncryptedBackup(envelope))
        assertFalse(envelope.contains("Ananya"))
        assertFalse(envelope.contains("Cozy evening"))

        val meta = BackupCrypto.peekMetadata(envelope)
        assertNotNull(meta)
        assertEquals(14, meta?.entryCount)
        assertEquals(1798000000000L, meta?.createdAtMillis)
        assertEquals(BackupCrypto.BACKUP_VERSION, meta?.version)

        val decrypted = BackupCrypto.decryptBackup(envelope, "moon-cat-passphrase")
        assertEquals(samplePlaintext, decrypted)
    }

    @Test
    fun encrypt_usesUniqueSaltAndIvEachTime() {
        val e1 = BackupCrypto.encryptBackup(samplePlaintext, "same-pass", 5, iterations = 20_000)
        val e2 = BackupCrypto.encryptBackup(samplePlaintext, "same-pass", 5, iterations = 20_000)
        val m1 = BackupCrypto.peekMetadata(e1)!!
        val m2 = BackupCrypto.peekMetadata(e2)!!

        assertNotEquals(m1.saltBase64, m2.saltBase64)
        assertNotEquals(m1.ivBase64, m2.ivBase64)
        assertNotEquals(m1.ciphertextBase64, m2.ciphertextBase64)
    }

    @Test(expected = IllegalArgumentException::class)
    fun decrypt_withWrongPassphrase_throws() {
        val envelope = BackupCrypto.encryptBackup(samplePlaintext, "correct-pass", 1, iterations = 20_000)
        BackupCrypto.decryptBackup(envelope, "wrong-pass")
    }

    @Test(expected = IllegalArgumentException::class)
    fun decrypt_withTamperedCiphertext_throws() {
        val envelope = BackupCrypto.encryptBackup(samplePlaintext, "correct-pass", 1, iterations = 20_000)
        val meta = BackupCrypto.peekMetadata(envelope)!!
        val flipped = if (meta.ciphertextBase64.first() == 'A') 'B' else 'A'
        val tamperedCipher = flipped + meta.ciphertextBase64.drop(1)
        val tampered = envelope.replace(meta.ciphertextBase64, tamperedCipher)
        BackupCrypto.decryptBackup(tampered, "correct-pass")
    }

    @Test(expected = IllegalArgumentException::class)
    fun encrypt_shortPassphrase_rejected() {
        BackupCrypto.encryptBackup(samplePlaintext, "123", 1, iterations = 20_000)
    }

    @Test
    fun peekMetadata_nonEncryptedJson_returnsNull() {
        assertFalse(BackupCrypto.isEncryptedBackup(samplePlaintext))
        assertNull(BackupCrypto.peekMetadata(samplePlaintext))
    }

    @Test
    fun encryptAndDecrypt_handlesUtf8BomAndPrettyWhitespace() {
        val envelope = BackupCrypto.encryptBackup(
            plaintextJson = samplePlaintext,
            passphrase = "moon-cat-passphrase",
            entryCount = 3,
            createdAtMillis = 1798000000000L,
            iterations = 20_000
        )
        val withBomAndWhitespace = "\uFEFF  \n$envelope\n  "

        assertTrue(BackupCrypto.isEncryptedBackup(withBomAndWhitespace))
        val meta = BackupCrypto.peekMetadata(withBomAndWhitespace)
        assertNotNull(meta)
        assertEquals(3, meta?.entryCount)

        val decrypted = BackupCrypto.decryptBackup(withBomAndWhitespace, "moon-cat-passphrase")
        assertEquals(samplePlaintext, decrypted)
    }
}
