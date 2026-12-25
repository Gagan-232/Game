package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "level_progress")
data class LevelProgressEntity(
    @PrimaryKey val levelId: Int,
    val unlocked: Boolean,
    val stars: Int,
    val bestScore: Int,
    val bestLives: Int,
    val clears: Int
)

@Entity(tableName = "skill_upgrades")
data class SkillUpgradeEntity(
    @PrimaryKey val skillId: String,
    val rank: Int
)

@Entity(tableName = "player_settings")
data class PlayerSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val selectedHeroId: String = "aldric",
    val sfxEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val showDamageNumbers: Boolean = true
)
