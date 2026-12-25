package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.db.LevelProgressEntity
import com.example.game.model.BiomeType
import com.example.game.model.LevelGenerator
import com.example.ui.components.BrassActionButton
import com.example.ui.components.ResourcePill
import com.example.ui.components.StarRow
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDark
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBanner
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.InkUmber
import com.example.ui.theme.MossEmerald
import com.example.ui.theme.ParchmentDark
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentMid
import com.example.ui.theme.PureWhite
import kotlin.math.sin

@Composable
fun CampaignMapScreen(
    selectedBiome: BiomeType,
    selectedLevelId: Int,
    progressMap: Map<Int, LevelProgressEntity>,
    totalStars: Int,
    onSelectBiome: (BiomeType) -> Unit,
    onSelectLevel: (Int) -> Unit,
    onPlayLevel: (Int) -> Unit,
    onBack: () -> Unit
) {
    val levelsInBiome = when (selectedBiome) {
        BiomeType.EMERALD_HIGHLANDS -> (1..20).toList()
        BiomeType.SUNSCORCH_WASTES -> (21..40).toList()
        BiomeType.FROSTPEAK_CITADEL -> (41..60).toList()
        BiomeType.FUNGAL_CAVERN -> (61..80).toList()
        BiomeType.OBSIDIAN_SANCTUM -> (81..100).toList()
        BiomeType.BONUS_ISLES -> (101..110).toList()
    }

    val chosenLevel = LevelGenerator.getLevel(selectedLevelId)
    val chosenProgress = progressMap[selectedLevelId]
    val chosenUnlocked = selectedLevelId == 1 || chosenProgress?.unlocked == true

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(selectedBiome.groundTop.copy(alpha = 0.92f), selectedBiome.groundBottom)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            // Top bar: back + biome title + total stars
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = InkEspresso.copy(alpha = 0.85f),
                        border = BorderStroke(1.5.dp, BrassGold)
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("map_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ParchmentLight)
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(selectedBiome.title, style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                        Text(selectedBiome.rangeLabel + " • " + selectedBiome.subtitle, style = MaterialTheme.typography.bodyMedium, color = ParchmentLight.copy(alpha = 0.9f))
                    }
                }
                ResourcePill(icon = Icons.Filled.Star, text = "$totalStars / 330", iconTint = BrassBright)
            }

            Spacer(Modifier.height(6.dp))

            // Biome tab selector strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (biome in BiomeType.entries) {
                    val active = biome == selectedBiome
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) ParchmentLight else InkEspresso.copy(alpha = 0.72f),
                        border = BorderStroke(1.5.dp, if (active) BrassBright else BrassDark.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .testTag("biome_tab_${biome.name.lowercase()}")
                            .clickable { onSelectBiome(biome) }
                    ) {
                        Text(
                            text = if (biome == BiomeType.BONUS_ISLES) "Bonus (10)" else biome.title.split(" ").first(),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) InkEspresso else ParchmentLight,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            maxLines = 1
                        )
                    }
                }
            }

            // Winding scrollable level map track
            val nodeSpacing = 112.dp
            val trackWidth: Dp = nodeSpacing * levelsInBiome.size + 80.dp
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                Box(modifier = Modifier.width(trackWidth).height(190.dp).align(Alignment.CenterStart)) {
                    // Dotted winding cartographic trail connecting every level node
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val path = Path()
                        levelsInBiome.forEachIndexed { i, _ ->
                            val x = (54 + i * 112).dp.toPx()
                            val y = (92f + sin(i * 0.95f) * 44f).dp.toPx()
                            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        drawPath(
                            path,
                            color = InkEspresso.copy(alpha = 0.45f),
                            style = Stroke(width = 10f)
                        )
                        drawPath(
                            path,
                            color = ParchmentLight.copy(alpha = 0.85f),
                            style = Stroke(width = 5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f)))
                        )
                    }

                    // Level node pins
                    levelsInBiome.forEachIndexed { i, levelId ->
                        val prog = progressMap[levelId]
                        val unlocked = levelId == 1 || prog?.unlocked == true
                        val stars = prog?.stars ?: 0
                        val lvl = LevelGenerator.getLevel(levelId)
                        val isSelected = levelId == selectedLevelId
                        val xDp = (26 + i * 112).dp
                        val yDp = (64f + sin(i * 0.95f) * 44f).dp

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .offset(x = xDp, y = yDp)
                                .testTag("level_node_$levelId")
                                .clickable { onSelectLevel(levelId) }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(if (lvl.isBossLevel) 56.dp else 50.dp)
                                    .shadow(if (isSelected) 10.dp else 4.dp, CircleShape)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            !unlocked -> Color(0xFF47403B)
                                            lvl.isBossLevel -> CrimsonBanner
                                            stars == 3 -> MossEmerald
                                            else -> ParchmentLight
                                        }
                                    )
                                    .border(
                                        BorderStroke(
                                            if (isSelected) 3.5.dp else 2.dp,
                                            if (isSelected) BrassBright else BrassDark
                                        ),
                                        CircleShape
                                    )
                            ) {
                                if (!unlocked) {
                                    Icon(Icons.Filled.Lock, contentDescription = "Locked level $levelId", tint = ParchmentLight.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
                                } else {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        if (lvl.isBossLevel) {
                                            Icon(Icons.Filled.WorkspacePremium, contentDescription = "Boss level", tint = BrassBright, modifier = Modifier.size(15.dp))
                                        }
                                        Text(
                                            text = if (lvl.isBonus) "B${levelId - 100}" else "$levelId",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = if (lvl.isBossLevel || stars == 3) PureWhite else InkEspresso
                                        )
                                    }
                                }
                            }
                            if (unlocked) {
                                Spacer(Modifier.height(2.dp))
                                StarRow(stars = stars, starSize = 13.dp)
                            }
                        }
                    }
                }
            }

            // Bottom parchment level preview ribbon
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = ParchmentMid,
                border = BorderStroke(2.dp, BrassDark),
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "${if (chosenLevel.isBonus) "Bonus ${chosenLevel.id - 100}" else "Level ${chosenLevel.id}"}: ${chosenLevel.name}",
                                style = MaterialTheme.typography.titleLarge,
                                color = InkEspresso,
                                maxLines = 1
                            )
                            if (chosenLevel.isBossLevel) {
                                Surface(color = CrimsonBanner, shape = RoundedCornerShape(6.dp)) {
                                    Row(modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Warning, contentDescription = null, tint = BrassBright, modifier = Modifier.size(12.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text("BOSS", style = MaterialTheme.typography.labelSmall, color = PureWhite)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${chosenLevel.waves.size} Waves  •  ${chosenLevel.lanes.size} Lane${if (chosenLevel.lanes.size > 1) "s" else ""}  •  ${chosenLevel.startingGold}g Start" +
                                (chosenLevel.modifierLabel?.let { "  •  $it" } ?: ""),
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkUmber,
                            maxLines = 1
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    BrassActionButton(
                        label = if (chosenUnlocked) "BATTLE" else "LOCKED",
                        icon = if (chosenUnlocked) Icons.Filled.PlayArrow else Icons.Filled.Lock,
                        enabled = chosenUnlocked,
                        accentColor = MossEmerald,
                        testTag = "map_battle_button",
                        onClick = { onPlayLevel(chosenLevel.id) }
                    )
                }
            }
        }
    }
}
