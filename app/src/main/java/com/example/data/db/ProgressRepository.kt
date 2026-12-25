package com.example.data.db

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProgressRepository(private val dao: BastionDao) {
    val levelProgressFlow: Flow<Map<Int, LevelProgressEntity>> =
        dao.observeAllLevels().map { list -> list.associateBy { it.levelId } }

    val skillsFlow: Flow<Map<String, Int>> =
        dao.observeSkills().map { list -> list.associate { it.skillId to it.rank } }

    val settingsFlow: Flow<PlayerSettingsEntity> =
        dao.observeSettings().map { it ?: PlayerSettingsEntity() }

    suspend fun ensureInitialized() {
        if (dao.getLevel(1) == null) {
            dao.upsertLevel(
                LevelProgressEntity(
                    levelId = 1,
                    unlocked = true,
                    stars = 0,
                    bestScore = 0,
                    bestLives = 0,
                    clears = 0
                )
            )
            dao.upsertSettings(PlayerSettingsEntity())
        }
    }

    suspend fun recordVictory(levelId: Int, stars: Int, score: Int, livesRemaining: Int) {
        val current = dao.getLevel(levelId)
        dao.upsertLevel(
            LevelProgressEntity(
                levelId = levelId,
                unlocked = true,
                stars = maxOf(current?.stars ?: 0, stars),
                bestScore = maxOf(current?.bestScore ?: 0, score),
                bestLives = maxOf(current?.bestLives ?: 0, livesRemaining),
                clears = (current?.clears ?: 0) + 1
            )
        )

        val toUnlock = mutableListOf<Int>()
        if (levelId < 100) toUnlock += levelId + 1
        when (levelId) {
            20 -> { toUnlock += 101; toUnlock += 102 }
            40 -> { toUnlock += 103; toUnlock += 104 }
            60 -> { toUnlock += 105; toUnlock += 106 }
            80 -> { toUnlock += 107; toUnlock += 108 }
            100 -> { toUnlock += 109; toUnlock += 110 }
        }
        if (levelId in 101..109) {
            toUnlock += levelId + 1
        }
        for (id in toUnlock) {
            val existing = dao.getLevel(id)
            if (existing == null || !existing.unlocked) {
                dao.upsertLevel(
                    LevelProgressEntity(
                        levelId = id,
                        unlocked = true,
                        stars = existing?.stars ?: 0,
                        bestScore = existing?.bestScore ?: 0,
                        bestLives = existing?.bestLives ?: 0,
                        clears = existing?.clears ?: 0
                    )
                )
            }
        }
    }

    suspend fun setSkillRank(skillId: String, rank: Int) {
        dao.upsertSkill(SkillUpgradeEntity(skillId = skillId, rank = rank))
    }

    suspend fun resetSkills() {
        dao.clearSkills()
    }

    suspend fun updateSettings(settings: PlayerSettingsEntity) {
        dao.upsertSettings(settings)
    }

    suspend fun resetAllProgress() {
        dao.clearAllLevels()
        dao.clearSkills()
        dao.upsertLevel(
            LevelProgressEntity(
                levelId = 1,
                unlocked = true,
                stars = 0,
                bestScore = 0,
                bestLives = 0,
                clears = 0
            )
        )
        dao.upsertSettings(PlayerSettingsEntity())
    }
}
