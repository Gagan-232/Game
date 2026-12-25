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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.model.HeroCatalog
import com.example.ui.components.BrassActionButton
import com.example.ui.components.HeroPortraitImage
import com.example.ui.components.ParchmentCard
import com.example.ui.components.ResourcePill
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassGold
import com.example.ui.theme.ForestWood
import com.example.ui.theme.ForestWoodDark
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.InkUmber
import com.example.ui.theme.MossEmerald
import com.example.ui.theme.ParchmentLight

@Composable
fun HeroHallScreen(
    selectedHeroId: String,
    highestClearedLevel: Int,
    totalStars: Int,
    onSelectHero: (String) -> Unit,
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
                        IconButton(onClick = onBack, modifier = Modifier.testTag("hero_hall_back")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ParchmentLight)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Text("HERO HALL", style = MaterialTheme.typography.headlineLarge, color = ParchmentLight)
                }
                ResourcePill(Icons.Filled.Star, "$totalStars Stars", BrassBright)
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (hero in HeroCatalog.all) {
                    val unlocked = HeroCatalog.isUnlocked(hero, highestClearedLevel, totalStars)
                    val equipped = hero.id == selectedHeroId

                    ParchmentCard(
                        modifier = Modifier.weight(1f),
                        borderColor = if (equipped) BrassBright else hero.accentColor
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            HeroPortraitImage(
                                resId = hero.portraitRes,
                                contentDescription = hero.name,
                                borderColor = if (equipped) BrassBright else hero.accentColor,
                                modifier = Modifier.size(86.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(hero.name, style = MaterialTheme.typography.titleLarge, color = InkEspresso, maxLines = 1)
                            Text(hero.title, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = hero.accentColor)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "HP ${hero.baseHp.toInt()} • ATK ${hero.baseAttack.toInt()} • ${if (hero.isRanged) "Ranged" else "Melee"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkUmber
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${hero.abilityName}: ${hero.abilityDesc}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkEspresso,
                                maxLines = 2
                            )
                            Spacer(Modifier.height(10.dp))
                            BrassActionButton(
                                label = when {
                                    equipped -> "EQUIPPED"
                                    unlocked -> "SELECT"
                                    else -> "L${hero.unlockLevel} / ${hero.unlockStars}★"
                                },
                                icon = when {
                                    equipped -> Icons.Filled.Check
                                    unlocked -> null
                                    else -> Icons.Filled.Lock
                                },
                                enabled = unlocked && !equipped,
                                accentColor = if (equipped) MossEmerald else hero.accentColor,
                                testTag = "select_hero_${hero.id}",
                                onClick = { onSelectHero(hero.id) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
