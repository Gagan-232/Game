package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BastionDao {
    @Query("SELECT * FROM level_progress ORDER BY levelId ASC")
    fun observeAllLevels(): Flow<List<LevelProgressEntity>>

    @Query("SELECT * FROM level_progress WHERE levelId = :levelId")
    suspend fun getLevel(levelId: Int): LevelProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLevel(entity: LevelProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLevels(entities: List<LevelProgressEntity>)

    @Query("SELECT * FROM skill_upgrades")
    fun observeSkills(): Flow<List<SkillUpgradeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSkill(entity: SkillUpgradeEntity)

    @Query("DELETE FROM skill_upgrades")
    suspend fun clearSkills()

    @Query("SELECT * FROM player_settings WHERE id = 1")
    fun observeSettings(): Flow<PlayerSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(entity: PlayerSettingsEntity)

    @Query("DELETE FROM level_progress")
    suspend fun clearAllLevels()
}
