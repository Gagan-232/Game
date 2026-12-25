package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LevelProgressEntity::class,
        SkillUpgradeEntity::class,
        PlayerSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BastionDatabase : RoomDatabase() {
    abstract fun bastionDao(): BastionDao

    companion object {
        @Volatile
        private var instance: BastionDatabase? = null

        fun getInstance(context: Context): BastionDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    BastionDatabase::class.java,
                    "bastion_vale.db"
                ).build().also { instance = it }
            }
        }
    }
}
