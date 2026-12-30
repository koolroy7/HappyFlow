package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [DailyLogEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MoonPhaseDatabase : RoomDatabase() {
    abstract fun dailyLogDao(): DailyLogDao

    companion object {
        @Volatile
        private var INSTANCE: MoonPhaseDatabase? = null

        fun getInstance(context: Context): MoonPhaseDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MoonPhaseDatabase::class.java,
                    "moonphase_vault.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
