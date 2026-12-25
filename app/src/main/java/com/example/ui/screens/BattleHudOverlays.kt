package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.engine.BattleHudSnapshot
import com.example.game.engine.BattlePhase
import com.example.game.engine.InputMode
import com.example.game.model.HeroDef
import com.example.game.model.SpellType
import com.example.ui.components.BrassActionButton
import com.example.ui.components.HeroPortraitImage
import com.example.ui.components.ParchmentCard
import com.example.ui.components.ResourcePill
import com.example.ui.components.StarRow
import com.example.ui.theme.ArcaneCobalt
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDark
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBanner
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.InkUmber
import com.example.ui.theme.MossEmerald
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.PureWhite
import kotlin.math.ceil

@Composable
fun BattleHudOverlays(
    hud: BattleHudSnapshot,
    heroDef: HeroDef,
    onCallEarlyWave: () -> Unit,
    onToggleSpeed: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onOpenSettings: () -> Unit,
    onArmSpell: (SpellType) -> Unit,
    onArmHeroMove: () -> Unit,
    onTriggerHeroAbility: () -> Unit,
    onSecondWind: () -> Unit,
    onRetry: () -> Unit,
    onNextLevel: () -> Unit,
    onExitToMap: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        // ---- TOP BAR ----
        Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                ResourcePill(Icons.Filled.Paid, "${hud.gold}", BrassBright)
                ResourcePill(Icons.Filled.Favorite, "${hud.lives}/${hud.maxLives}", CrimsonBright)
                ResourcePill(Icons.Filled.Waves, "W ${hud.currentWave}/${hud.totalWaves}", ParchmentLight)
            }

            // Early Wave Call button in top center
            if (hud.canCallEarly && hud.phase == BattlePhase.PLAYING) {
                val secs = ceil(hud.nextWaveCountdown).toInt().coerceAtLeast(0)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF9C5E1A),
                    border = BorderStroke(1.5.dp, BrassBright),
                    modifier = Modifier
                        .testTag("call_wave_button")
                        .clickable(onClick = onCallEarlyWave)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = "Call wave", tint = BrassBright, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (hud.earlyBonusGold > 0) "WAVE +${hud.earlyBonusGold}g (${secs}s)" else "NEXT WAVE",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite,
                            maxLines = 1
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = InkEspresso.copy(alpha = 0.85f),
                    border = BorderStroke(1.5.dp, if (hud.gameSpeed > 1) BrassBright else BrassGold),
                    modifier = Modifier
                        .testTag("speed_toggle_button")
                        .clickable(onClick = onToggleSpeed)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.FastForward, contentDescription = "Toggle game speed", tint = BrassBright, modifier = Modifier.size(16.dp))
                        Text("${hud.gameSpeed}x", style = MaterialTheme.typography.labelLarge, color = ParchmentLight)
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = InkEspresso.copy(alpha = 0.85f),
                    border = BorderStroke(1.5.dp, BrassGold)
                ) {
                    IconButton(onClick = onPause, modifier = Modifier.testTag("battle_pause_button")) {
                        Icon(Icons.Filled.Pause, contentDescription = "Pause", tint = ParchmentLight, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // ---- ACTIVE BOSS HEALTH BAR ----
        if (hud.activeBossName != null) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 48.dp)
                    .widthIn(max = 360.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(InkEspresso.copy(alpha = 0.86f))
                    .border(BorderStroke(1.5.dp, CrimsonBright), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(hud.activeBossName, style = MaterialTheme.typography.labelLarge, color = BrassBright, maxLines = 1)
                Spacer(Modifier.height(3.dp))
                LinearProgressIndicator(
                    progress = { hud.activeBossHpRatio },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = CrimsonBright,
                    trackColor = Color(0xFF3D221D)
                )
            }
        }

        // ---- ACTIVE TARGETING MODE HINT ----
        if (hud.inputMode != InputMode.NONE && hud.phase == BattlePhase.PLAYING) {
            val hint = when (hud.inputMode) {
                InputMode.HERO_MOVE -> "Tap battlefield to move ${hud.heroName}"
                InputMode.CAST_METEOR -> "Tap lane to drop Meteor Strike"
                InputMode.CAST_REINFORCEMENTS -> "Tap lane to deploy Guards"
                InputMode.CAST_FREEZE -> "Tap anywhere to freeze time"
                InputMode.NONE -> ""
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ArcaneCobalt.copy(alpha = 0.92f),
                border = BorderStroke(1.5.dp, BrassBright),
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 52.dp)
            ) {
                Text(hint, style = MaterialTheme.typography.labelLarge, color = PureWhite, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
            }
        }

        // ---- BOTTOM LEFT: HERO PORTRAIT + ABILITY ----
        Row(
            modifier = Modifier.align(Alignment.BottomStart),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .testTag("hero_move_button")
                    .clickable(enabled = hud.heroRespawn <= 0f, onClick = onArmHeroMove)
            ) {
                HeroPortraitImage(
                    resId = heroDef.portraitRes,
                    contentDescription = "Select hero to move",
                    borderColor = if (hud.inputMode == InputMode.HERO_MOVE) BrassBright else heroDef.accentColor,
                    modifier = Modifier.fillMaxSize()
                )
                if (hud.heroRespawn > 0f) {
                    Box(
                        modifier = Modifier.fillMaxSize().clip(CircleShape).background(Color(0xB818100A)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${ceil(hud.heroRespawn).toInt()}s", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                    }
                } else {
                    Surface(
                        color = InkEspresso,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, BrassGold),
                        modifier = Modifier.align(Alignment.BottomCenter)
                    ) {
                        Text("L${hud.heroLevel}", style = MaterialTheme.typography.labelSmall, color = BrassBright, modifier = Modifier.padding(horizontal = 4.dp))
                    }
                }
            }

            SpellMedallion(
                icon = Icons.Filled.AutoAwesome,
                label = "Skill",
                accent = heroDef.accentColor,
                cooldown = hud.heroAbilityCooldown,
                maxCooldown = hud.heroAbilityMaxCooldown,
                active = false,
                testTag = "hero_ability_button",
                onClick = onTriggerHeroAbility
            )
        }

        // ---- BOTTOM RIGHT: 3 GLOBAL SPELLS ----
        Row(
            modifier = Modifier.align(Alignment.BottomEnd),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SpellMedallion(
                icon = Icons.Filled.LocalFireDepartment,
                label = SpellType.METEOR.label,
                accent = SpellType.METEOR.accent,
                cooldown = hud.spellCooldowns[SpellType.METEOR] ?: 0f,
                maxCooldown = hud.spellMaxCooldowns[SpellType.METEOR] ?: 24f,
                active = hud.inputMode == InputMode.CAST_METEOR,
                testTag = "spell_meteor_button",
                onClick = { onArmSpell(SpellType.METEOR) }
            )
            SpellMedallion(
                icon = Icons.Filled.Groups,
                label = SpellType.REINFORCEMENTS.label,
                accent = SpellType.REINFORCEMENTS.accent,
                cooldown = hud.spellCooldowns[SpellType.REINFORCEMENTS] ?: 0f,
                maxCooldown = hud.spellMaxCooldowns[SpellType.REINFORCEMENTS] ?: 18f,
                active = hud.inputMode == InputMode.CAST_REINFORCEMENTS,
                testTag = "spell_guards_button",
                onClick = { onArmSpell(SpellType.REINFORCEMENTS) }
            )
            SpellMedallion(
                icon = Icons.Filled.AcUnit,
                label = SpellType.TIME_FREEZE.label,
                accent = SpellType.TIME_FREEZE.accent,
                cooldown = hud.spellCooldowns[SpellType.TIME_FREEZE] ?: 0f,
                maxCooldown = hud.spellMaxCooldowns[SpellType.TIME_FREEZE] ?: 30f,
                active = hud.inputMode == InputMode.CAST_FREEZE,
                testTag = "spell_freeze_button",
                onClick = { onArmSpell(SpellType.TIME_FREEZE) }
            )
        }

        // ---- BOSS BANNER TOAST ----
        if (hud.bossBannerText != null && hud.phase == BattlePhase.PLAYING) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CrimsonBanner.copy(alpha = 0.94f),
                border = BorderStroke(2.dp, BrassBright),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Text(
                    text = hud.bossBannerText,
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
                )
            }
        }

        // ---- PAUSE / VICTORY / DEFEAT OVERLAYS ----
        if (hud.phase == BattlePhase.PAUSED) {
            DimOverlay {
                ParchmentCard(modifier = Modifier.widthIn(max = 380.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("PAUSED", style = MaterialTheme.typography.headlineLarge, color = InkEspresso)
                        Text("Level ${hud.levelId} • ${hud.levelName}", style = MaterialTheme.typography.bodyMedium, color = InkUmber)
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BrassActionButton("RESUME", onResume, icon = Icons.Filled.PlayArrow, accentColor = MossEmerald, testTag = "pause_resume_button")
                            BrassActionButton("SETTINGS", onOpenSettings, icon = Icons.Filled.Settings, accentColor = Color(0xFF35699E))
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BrassActionButton("RETRY", onRetry, icon = Icons.Filled.Refresh, accentColor = Color(0xFF9C6C22))
                            BrassActionButton("MAP", onExitToMap, icon = Icons.Filled.Shield, accentColor = CrimsonBanner)
                        }
                    }
                }
            }
        }

        if (hud.phase == BattlePhase.VICTORY) {
            DimOverlay {
                ParchmentCard(modifier = Modifier.widthIn(max = 400.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("VICTORY!", style = MaterialTheme.typography.displayMedium, color = MossEmerald)
                        StarRow(stars = hud.earnedStars, starSize = 34.dp, modifier = Modifier.padding(vertical = 8.dp))
                        Text("Score: ${hud.score}  •  Kills: ${hud.kills}  •  Lives: ${hud.lives}", style = MaterialTheme.typography.labelLarge, color = InkEspresso)
                        if (hud.secondWindUsed) {
                            Text("Second Wind used (max 2 stars)", style = MaterialTheme.typography.labelMedium, color = CrimsonBanner)
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (hud.levelId < 110) {
                                BrassActionButton("NEXT LEVEL", onNextLevel, icon = Icons.Filled.PlayArrow, accentColor = MossEmerald, testTag = "victory_next_button")
                            }
                            BrassActionButton("MAP", onExitToMap, accentColor = Color(0xFF9C6C22), testTag = "victory_map_button")
                        }
                    }
                }
            }
        }

        if (hud.phase == BattlePhase.DEFEAT) {
            DimOverlay {
                ParchmentCard(modifier = Modifier.widthIn(max = 420.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("DEFEAT", style = MaterialTheme.typography.displayMedium, color = CrimsonBanner)
                        Spacer(Modifier.height(4.dp))
                        Text("Wave ${hud.currentWave}/${hud.totalWaves}  •  Kills: ${hud.kills}", style = MaterialTheme.typography.labelLarge, color = InkEspresso)
                        Spacer(Modifier.height(14.dp))
                        if (hud.secondWindAvailable) {
                            BrassActionButton(
                                label = "SECOND WIND (+5 LIVES)",
                                icon = Icons.Filled.Favorite,
                                accentColor = Color(0xFF9C6C22),
                                testTag = "second_wind_button",
                                onClick = onSecondWind,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BrassActionButton("RETRY", onRetry, icon = Icons.Filled.Refresh, accentColor = MossEmerald, testTag = "defeat_retry_button")
                            BrassActionButton("MAP", onExitToMap, accentColor = CrimsonBanner, testTag = "defeat_map_button")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DimOverlay(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x99120B07)),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun SpellMedallion(
    icon: ImageVector,
    label: String,
    accent: Color,
    cooldown: Float,
    maxCooldown: Float,
    active: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val ready = cooldown <= 0f
    val ratio = if (maxCooldown > 0f) (cooldown / maxCooldown).coerceIn(0f, 1f) else 0f

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(if (ready) accent else Color(0xFF3E3631))
                .border(BorderStroke(if (active) 3.dp else 2.dp, if (active || ready) BrassBright else BrassDark), CircleShape)
                .testTag(testTag)
                .clickable(enabled = ready, onClick = onClick)
        ) {
            Icon(icon, contentDescription = label, tint = if (ready) PureWhite else ParchmentLight.copy(alpha = 0.45f), modifier = Modifier.size(24.dp))
            if (!ready) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = Color(0xB3140E0A),
                        startAngle = -90f,
                        sweepAngle = 360f * ratio,
                        useCenter = true
                    )
                }
                Text(
                    text = "${ceil(cooldown).toInt()}",
                    style = MaterialTheme.typography.labelLarge,
                    color = PureWhite,
                    fontSize = 12.sp
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ParchmentLight,
            fontSize = 9.sp
        )
    }
}
