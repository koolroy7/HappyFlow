package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyLogDao {
    @Query("SELECT * FROM encrypted_daily_logs ORDER BY epochDay ASC")
    fun observeAll(): Flow<List<DailyLogEntity>>

    @Query("SELECT * FROM encrypted_daily_logs WHERE epochDay = :epochDay LIMIT 1")
    suspend fun getByEpochDay(epochDay: Long): DailyLogEntity?

    @Query("SELECT * FROM encrypted_daily_logs ORDER BY epochDay ASC")
    suspend fun getAllOnce(): List<DailyLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DailyLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<DailyLogEntity>)

    @Query("DELETE FROM encrypted_daily_logs WHERE epochDay = :epochDay")
    suspend fun deleteByEpochDay(epochDay: Long)

    @Query("DELETE FROM encrypted_daily_logs")
    suspend fun deleteAll()
}
