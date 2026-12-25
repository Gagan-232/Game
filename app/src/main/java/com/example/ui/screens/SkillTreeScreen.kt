package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.game.model.SkillCatalog
import com.example.ui.components.BrassActionButton
import com.example.ui.components.ParchmentCard
import com.example.ui.components.ResourcePill
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBanner
import com.example.ui.theme.ForestWood
import com.example.ui.theme.ForestWoodDark
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.InkUmber
import com.example.ui.theme.MossEmerald
import com.example.ui.theme.ParchmentLight

@Composable
fun SkillTreeScreen(
    skillRanks: Map<String, Int>,
    availableStars: Int,
    onUpgradeSkill: (String) -> Unit,
    onRespec: () -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ForestWood, ForestWoodDark)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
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
                        IconButton(onClick = onBack, modifier = Modifier.testTag("skills_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ParchmentLight)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Text("SKILL TREE", style = MaterialTheme.typography.headlineLarge, color = ParchmentLight)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    ResourcePill(Icons.Filled.Star, "$availableStars Available", BrassBright)
                    BrassActionButton(
                        label = "RESPEC",
                        icon = Icons.Filled.Refresh,
                        accentColor = CrimsonBanner,
                        testTag = "skills_respec_button",
                        onClick = onRespec
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(SkillCatalog.all) { skill ->
                    val rank = skillRanks[skill.id] ?: 0
                    val maxed = rank >= skill.maxRank
                    val canBuy = !maxed && availableStars >= skill.costPerRank

                    ParchmentCard(borderColor = skill.accentColor) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(skill.name, style = MaterialTheme.typography.titleMedium, color = InkEspresso, maxLines = 1)
                            Surface(color = skill.accentColor, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    "$rank/${skill.maxRank}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ParchmentLight,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(skill.statLabel, style = MaterialTheme.typography.labelMedium, color = skill.accentColor)
                        Spacer(Modifier.height(4.dp))
                        Text(skill.description, style = MaterialTheme.typography.bodyMedium, color = InkUmber, maxLines = 2)
                        Spacer(Modifier.height(10.dp))
                        BrassActionButton(
                            label = if (maxed) "MAXED" else "RANK UP (${skill.costPerRank}★)",
                            icon = if (maxed) null else Icons.Filled.Upgrade,
                            enabled = canBuy,
                            accentColor = if (maxed) MossEmerald else skill.accentColor,
                            testTag = "upgrade_skill_${skill.id}",
                            onClick = { onUpgradeSkill(skill.id) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
