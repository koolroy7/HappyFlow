package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room table where every sensitive health attribute (flow, moods, symptoms, wellness metrics,
 * and private notes) is stored exclusively as AES-256-GCM Base64 ciphertext.
 */
@Entity(tableName = "encrypted_daily_logs")
data class DailyLogEntity(
    @PrimaryKey val epochDay: Long,
    val flowCipher: String,
    val moodsCipher: String,
    val symptomsCipher: String,
    val wellnessCipher: String,
    val notesCipher: String,
    val updatedAtMillis: Long
)
