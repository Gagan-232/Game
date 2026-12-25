package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.BastionDatabase
import com.example.data.db.LevelProgressEntity
import com.example.data.db.PlayerSettingsEntity
import com.example.data.db.ProgressRepository
import com.example.game.engine.AudioHapticsEngine
import com.example.game.engine.BattleEngine
import com.example.game.engine.SfxType
import com.example.game.model.BiomeType
import com.example.game.model.HeroCatalog
import com.example.game.model.LevelGenerator
import com.example.game.model.SkillCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppScreen { TITLE, MAP, BATTLE, HEROES, SKILLS }

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = BastionDatabase.getInstance(application).bastionDao()
    private val repo = ProgressRepository(dao)
    val audio = AudioHapticsEngine(application)

    val levelProgress: StateFlow<Map<Int, LevelProgressEntity>> =
        repo.levelProgressFlow.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val skillRanks: StateFlow<Map<String, Int>> =
        repo.skillsFlow.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val settings: StateFlow<PlayerSettingsEntity> =
        repo.settingsFlow.stateIn(viewModelScope, SharingStarted.Eagerly, PlayerSettingsEntity())

    private val _screen = MutableStateFlow(AppScreen.TITLE)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _selectedBiome = MutableStateFlow(BiomeType.EMERALD_HIGHLANDS)
    val selectedBiome: StateFlow<BiomeType> = _selectedBiome.asStateFlow()

    private val _selectedMapLevelId = MutableStateFlow(1)
    val selectedMapLevelId: StateFlow<Int> = _selectedMapLevelId.asStateFlow()

    private val _activeEngine = MutableStateFlow<BattleEngine?>(null)
    val activeEngine: StateFlow<BattleEngine?> = _activeEngine.asStateFlow()

    private val _showSettings = MutableStateFlow(false)
    val showSettings: StateFlow<Boolean> = _showSettings.asStateFlow()

    init {
        viewModelScope.launch {
            repo.ensureInitialized()
        }
        viewModelScope.launch {
            settings.collect { s ->
                audio.sfxEnabled = s.sfxEnabled
                audio.musicEnabled = s.musicEnabled
                audio.hapticsEnabled = s.hapticsEnabled
                _activeEngine.value?.showDamageNumbers = s.showDamageNumbers
            }
        }
    }

    fun navigate(target: AppScreen) {
        audio.playSfx(SfxType.BUTTON)
        _screen.value = target
    }

    fun goBack() {
        when (_screen.value) {
            AppScreen.BATTLE -> {
                _activeEngine.value?.setPaused(true)
            }
            AppScreen.MAP, AppScreen.HEROES, AppScreen.SKILLS -> navigate(AppScreen.TITLE)
            AppScreen.TITLE -> Unit
        }
    }

    fun selectBiome(biome: BiomeType) {
        audio.playSfx(SfxType.BUTTON)
        _selectedBiome.value = biome
        val firstInBiome = when (biome) {
            BiomeType.EMERALD_HIGHLANDS -> 1
            BiomeType.SUNSCORCH_WASTES -> 21
            BiomeType.FROSTPEAK_CITADEL -> 41
            BiomeType.FUNGAL_CAVERN -> 61
            BiomeType.OBSIDIAN_SANCTUM -> 81
            BiomeType.BONUS_ISLES -> 101
        }
        _selectedMapLevelId.value = firstInBiome
    }

    fun selectMapLevel(levelId: Int) {
        audio.playSfx(SfxType.BUTTON)
        _selectedMapLevelId.value = levelId
    }

    fun highestUnlockedCampaignLevel(): Int {
        val unlocked = levelProgress.value.values.filter { it.unlocked && it.levelId <= 100 }.map { it.levelId }
        return unlocked.maxOrNull() ?: 1
    }

    fun highestClearedLevel(): Int {
        val cleared = levelProgress.value.values.filter { it.clears > 0 }.map { it.levelId }
        return cleared.maxOrNull() ?: 0
    }

    fun totalStars(): Int = levelProgress.value.values.sumOf { it.stars }

    fun availableStars(): Int = (totalStars() - SkillCatalog.spentStars(skillRanks.value)).coerceAtLeast(0)

    fun isLevelUnlocked(levelId: Int): Boolean {
        if (levelId == 1) return true
        return levelProgress.value[levelId]?.unlocked == true
    }

    fun playHighestUnlocked() {
        val id = highestUnlockedCampaignLevel()
        startLevel(id)
    }

    fun startLevel(levelId: Int) {
        val level = LevelGenerator.getLevel(levelId)
        val curSettings = settings.value
        val heroDef = HeroCatalog.get(curSettings.selectedHeroId)
        val bonuses = SkillCatalog.computeBonuses(skillRanks.value)
        val engine = BattleEngine(
            level = level,
            heroDef = heroDef,
            bonuses = bonuses,
            audio = audio,
            showDamageNumbers = curSettings.showDamageNumbers
        )
        engine.onVictoryCallback = { stars, score, livesLeft ->
            viewModelScope.launch {
                repo.recordVictory(levelId, stars, score, livesLeft)
            }
        }
        _activeEngine.value = engine
        _selectedBiome.value = level.biome
        _selectedMapLevelId.value = level.id
        _screen.value = AppScreen.BATTLE
        audio.playSfx(SfxType.WAVE_HORN)
    }

    fun exitBattleToMap() {
        _activeEngine.value = null
        _screen.value = AppScreen.MAP
        audio.playSfx(SfxType.BUTTON)
    }

    fun retryLevel() {
        val curId = _activeEngine.value?.level?.id ?: return
        startLevel(curId)
    }

    fun nextLevel() {
        val curId = _activeEngine.value?.level?.id ?: return
        val next = (curId + 1).coerceAtMost(110)
        startLevel(next)
    }

    fun selectHero(heroId: String) {
        val hero = HeroCatalog.get(heroId)
        if (!HeroCatalog.isUnlocked(hero, highestClearedLevel(), totalStars())) return
        audio.playSfx(SfxType.UPGRADE)
        viewModelScope.launch {
            repo.updateSettings(settings.value.copy(selectedHeroId = heroId))
        }
    }

    fun upgradeSkill(skillId: String) {
        val def = SkillCatalog.all.firstOrNull { it.id == skillId } ?: return
        val currentRank = skillRanks.value[skillId] ?: 0
        if (currentRank >= def.maxRank) return
        if (availableStars() < def.costPerRank) return
        audio.playSfx(SfxType.UPGRADE)
        viewModelScope.launch {
            repo.setSkillRank(skillId, currentRank + 1)
        }
    }

    fun respecSkills() {
        audio.playSfx(SfxType.SELL)
        viewModelScope.launch {
            repo.resetSkills()
        }
    }

    fun setShowSettings(show: Boolean) {
        audio.playSfx(SfxType.BUTTON)
        _showSettings.value = show
    }

    fun updateSettings(transform: (PlayerSettingsEntity) -> PlayerSettingsEntity) {
        val next = transform(settings.value)
        audio.sfxEnabled = next.sfxEnabled
        audio.musicEnabled = next.musicEnabled
        audio.hapticsEnabled = next.hapticsEnabled
        _activeEngine.value?.showDamageNumbers = next.showDamageNumbers
        viewModelScope.launch {
            repo.updateSettings(next)
        }
    }

    fun resetAllProgress() {
        audio.playSfx(SfxType.DEFEAT)
        viewModelScope.launch {
            repo.resetAllProgress()
            _selectedBiome.value = BiomeType.EMERALD_HIGHLANDS
            _selectedMapLevelId.value = 1
        }
    }

    override fun onCleared() {
        super.onCleared()
        audio.release()
    }
}
