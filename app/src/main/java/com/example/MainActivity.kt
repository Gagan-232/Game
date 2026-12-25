package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.ui.screens.BattleScreen
import com.example.ui.screens.CampaignMapScreen
import com.example.ui.screens.HeroHallScreen
import com.example.ui.screens.SettingsDialog
import com.example.ui.screens.SkillTreeScreen
import com.example.ui.screens.TitleScreen
import com.example.ui.theme.BastionValeTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Immersive sticky bars for landscape mobile gaming
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())

        setContent {
            BastionValeTheme {
                val screen by viewModel.screen.collectAsState()
                val progress by viewModel.levelProgress.collectAsState()
                val skills by viewModel.skillRanks.collectAsState()
                val settings by viewModel.settings.collectAsState()
                val selectedBiome by viewModel.selectedBiome.collectAsState()
                val selectedMapLevelId by viewModel.selectedMapLevelId.collectAsState()
                val activeEngine by viewModel.activeEngine.collectAsState()
                val showSettings by viewModel.showSettings.collectAsState()

                val totalStars = progress.values.sumOf { it.stars }
                val availableStars = (totalStars - com.example.game.model.SkillCatalog.spentStars(skills)).coerceAtLeast(0)
                val highestUnlocked = progress.values.filter { it.unlocked && it.levelId <= 100 }.maxOfOrNull { it.levelId } ?: 1
                val highestCleared = progress.values.filter { it.clears > 0 }.maxOfOrNull { it.levelId } ?: 0

                BackHandler(enabled = screen != AppScreen.TITLE || showSettings) {
                    if (showSettings) viewModel.setShowSettings(false)
                    else viewModel.goBack()
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    when (screen) {
                        AppScreen.TITLE -> TitleScreen(
                            totalStars = totalStars,
                            highestLevel = highestUnlocked,
                            onPlayCampaign = { viewModel.playHighestUnlocked() },
                            onOpenMap = { viewModel.navigate(AppScreen.MAP) },
                            onOpenHeroes = { viewModel.navigate(AppScreen.HEROES) },
                            onOpenSkills = { viewModel.navigate(AppScreen.SKILLS) },
                            onOpenSettings = { viewModel.setShowSettings(true) }
                        )
                        AppScreen.MAP -> CampaignMapScreen(
                            selectedBiome = selectedBiome,
                            selectedLevelId = selectedMapLevelId,
                            progressMap = progress,
                            totalStars = totalStars,
                            onSelectBiome = { viewModel.selectBiome(it) },
                            onSelectLevel = { viewModel.selectMapLevel(it) },
                            onPlayLevel = { viewModel.startLevel(it) },
                            onBack = { viewModel.navigate(AppScreen.TITLE) }
                        )
                        AppScreen.BATTLE -> {
                            val eng = activeEngine
                            if (eng != null) {
                                BattleScreen(
                                    engine = eng,
                                    onOpenSettings = { viewModel.setShowSettings(true) },
                                    onRetry = { viewModel.retryLevel() },
                                    onNextLevel = { viewModel.nextLevel() },
                                    onExitToMap = { viewModel.exitBattleToMap() }
                                )
                            }
                        }
                        AppScreen.HEROES -> HeroHallScreen(
                            selectedHeroId = settings.selectedHeroId,
                            highestClearedLevel = highestCleared,
                            totalStars = totalStars,
                            onSelectHero = { viewModel.selectHero(it) },
                            onBack = { viewModel.navigate(AppScreen.TITLE) }
                        )
                        AppScreen.SKILLS -> SkillTreeScreen(
                            skillRanks = skills,
                            availableStars = availableStars,
                            onUpgradeSkill = { viewModel.upgradeSkill(it) },
                            onRespec = { viewModel.respecSkills() },
                            onBack = { viewModel.navigate(AppScreen.TITLE) }
                        )
                    }

                    if (showSettings) {
                        SettingsDialog(
                            settings = settings,
                            onUpdate = { transform -> viewModel.updateSettings(transform) },
                            onResetProgress = { viewModel.resetAllProgress() },
                            onDismiss = { viewModel.setShowSettings(false) }
                        )
                    }
                }
            }
        }
    }
}
