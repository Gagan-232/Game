package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.engine.BattleHudSnapshot
import com.example.game.model.TowerCatalog
import com.example.game.model.TowerType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDark
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBanner
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.MossEmerald
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.PureWhite

private fun towerIcon(type: TowerType): ImageVector = when (type) {
    TowerType.ARROW -> Icons.Filled.TrackChanges
    TowerType.MORTAR -> Icons.Filled.LocalFireDepartment
    TowerType.ARCANE -> Icons.Filled.AutoAwesome
    TowerType.FROST -> Icons.Filled.AcUnit
    TowerType.STORM -> Icons.Filled.Bolt
    TowerType.ALCHEMIST -> Icons.Filled.Science
    TowerType.BEACON -> Icons.Filled.WbSunny
    TowerType.GARRISON -> Icons.Filled.Shield
}

@Composable
fun RadialBuildMenu(
    anchorPx: Offset,
    containerWidthPx: Float,
    containerHeightPx: Float,
    hud: BattleHudSnapshot,
    onBuild: (TowerType) -> Unit,
    onUpgrade: () -> Unit,
    onEvolve: (String) -> Unit,
    onCyclePriority: () -> Unit,
    onSell: () -> Unit,
    onDismiss: () -> Unit
) {
    val density = LocalDensity.current
    val radiusPx = with(density) { 102.dp.toPx() }
    val safeMarginPx = with(density) { 138.dp.toPx() }
    val topSafePx = with(density) { 172.dp.toPx() }
    val bottomSafePx = with(density) { 155.dp.toPx() }

    val cx = anchorPx.x.coerceIn(safeMarginPx, (containerWidthPx - safeMarginPx).coerceAtLeast(safeMarginPx))
    val cy = anchorPx.y.coerceIn(topSafePx, (containerHeightPx - bottomSafePx).coerceAtLeast(topSafePx))

    val scaleAnim by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "radial_scale"
    )

    val existingType = hud.selectedTowerType

    Box(modifier = Modifier.offset { IntOffset(cx.roundToInt(), cy.roundToInt()) }.scale(scaleAnim)) {
        // Center hub info / dismiss chip
        Surface(
            modifier = Modifier
                .offset(x = (-32).dp, y = (-32).dp)
                .size(64.dp)
                .shadow(6.dp, CircleShape)
                .testTag("radial_close_button")
                .clickable(onClick = onDismiss),
            shape = CircleShape,
            color = InkEspresso.copy(alpha = 0.9f),
            border = BorderStroke(2.dp, BrassGold)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(4.dp)
            ) {
                if (existingType == null) {
                    Icon(Icons.Filled.Close, contentDescription = "Close build menu", tint = ParchmentLight, modifier = Modifier.size(22.dp))
                    Text("BUILD", style = MaterialTheme.typography.labelSmall, color = BrassBright, fontSize = 8.sp)
                } else {
                    Text(
                        text = "T${hud.selectedTowerTier}${hud.selectedTowerBranch ?: ""}",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrassBright
                    )
                    Text(
                        text = existingType.shortName,
                        style = MaterialTheme.typography.labelSmall,
                        color = ParchmentLight,
                        fontSize = 8.sp,
                        maxLines = 1
                    )
                }
            }
        }

        if (existingType == null) {
            // 8-tower radial build ring
            val types = TowerType.entries
            types.forEachIndexed { idx, type ->
                val angle = -PI / 2.0 + (2.0 * PI * idx / types.size)
                val ox = (cos(angle) * radiusPx).roundToInt()
                val oy = (sin(angle) * radiusPx).roundToInt()
                val cost = TowerCatalog.get(type).tiers.first().cost
                val canAfford = hud.gold >= cost

                RadialNodeButton(
                    offsetX = ox,
                    offsetY = oy,
                    icon = towerIcon(type),
                    label = type.shortName,
                    subLabel = "${cost}g",
                    accentColor = type.accent,
                    enabled = canAfford,
                    testTag = "build_${type.name.lowercase()}",
                    onClick = { onBuild(type) }
                )
            }
        } else {
            val def = TowerCatalog.get(existingType)
            val upgCost = TowerCatalog.upgradeCost(existingType, hud.selectedTowerTier)

            // Top: Upgrade OR Branch A / B Tier-4 ultimates
            when {
                upgCost != null -> {
                    RadialNodeButton(
                        offsetX = 0,
                        offsetY = (-radiusPx * 0.94f).roundToInt(),
                        icon = Icons.Filled.Upgrade,
                        label = "Tier ${hud.selectedTowerTier + 1}",
                        subLabel = "${upgCost}g",
                        accentColor = MossEmerald,
                        enabled = hud.gold >= upgCost,
                        testTag = "tower_upgrade_button",
                        onClick = onUpgrade
                    )
                }
                hud.selectedTowerTier == 3 -> {
                    val ultA = def.branchA
                    val ultB = def.branchB
                    RadialNodeButton(
                        offsetX = (-radiusPx * 0.85f).roundToInt(),
                        offsetY = (-radiusPx * 0.65f).roundToInt(),
                        icon = Icons.Filled.AutoAwesome,
                        label = ultA.name.split(" ").first(),
                        subLabel = "${ultA.spec.cost}g",
                        accentColor = BrassGold,
                        enabled = hud.gold >= ultA.spec.cost,
                        testTag = "tower_branch_a",
                        onClick = { onEvolve("A") }
                    )
                    RadialNodeButton(
                        offsetX = (radiusPx * 0.85f).roundToInt(),
                        offsetY = (-radiusPx * 0.65f).roundToInt(),
                        icon = Icons.Filled.Bolt,
                        label = ultB.name.split(" ").first(),
                        subLabel = "${ultB.spec.cost}g",
                        accentColor = existingType.accent,
                        enabled = hud.gold >= ultB.spec.cost,
                        testTag = "tower_branch_b",
                        onClick = { onEvolve("B") }
                    )
                }
            }

            // Left: Priority Cycle
            RadialNodeButton(
                offsetX = (-radiusPx * 0.92f).roundToInt(),
                offsetY = (radiusPx * 0.42f).roundToInt(),
                icon = Icons.Filled.TrackChanges,
                label = "Aim",
                subLabel = hud.selectedTowerPriority.shortLabel,
                accentColor = Color(0xFF35699E),
                enabled = true,
                testTag = "tower_priority_button",
                onClick = onCyclePriority
            )

            // Right: Sell for refund
            RadialNodeButton(
                offsetX = (radiusPx * 0.92f).roundToInt(),
                offsetY = (radiusPx * 0.42f).roundToInt(),
                icon = Icons.Filled.Paid,
                label = "Sell",
                subLabel = "+${hud.sellRefund}g",
                accentColor = CrimsonBanner,
                enabled = true,
                testTag = "tower_sell_button",
                onClick = onSell
            )

            // Bottom: Compact tower title/status tag
            if (hud.selectedTowerName != null) {
                Surface(
                    modifier = Modifier
                        .offset { IntOffset(0, (radiusPx * 0.9f).roundToInt()) }
                        .offset(x = (-78).dp, y = (-14).dp),
                    shape = RoundedCornerShape(10.dp),
                    color = InkEspresso.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, BrassDark)
                ) {
                    Text(
                        text = hud.selectedTowerName,
                        style = MaterialTheme.typography.labelMedium,
                        color = ParchmentLight,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RadialNodeButton(
    offsetX: Int,
    offsetY: Int,
    icon: ImageVector,
    label: String,
    subLabel: String,
    accentColor: Color,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .offset { IntOffset(offsetX, offsetY) }
            .offset(x = (-29).dp, y = (-29).dp)
            .size(width = 58.dp, height = 66.dp)
            .testTag(testTag)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .shadow(5.dp, CircleShape)
                .clip(CircleShape)
                .background(if (enabled) accentColor else Color(0xFF4A423C))
                .border(
                    BorderStroke(2.dp, if (enabled) BrassBright else Color(0xFF73675E)),
                    CircleShape
                )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) PureWhite else ParchmentLight.copy(alpha = 0.45f),
                modifier = Modifier.size(22.dp)
            )
        }
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = InkEspresso.copy(alpha = 0.9f),
            modifier = Modifier.offset(y = (-6).dp)
        ) {
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (enabled) BrassBright else Color(0xFFE07D73),
                fontSize = 9.sp,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                maxLines = 1
            )
        }
    }
}
