package com.example.game.render

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import com.example.game.engine.GuardUnit
import com.example.game.engine.HeroInstance
import com.example.game.engine.LightningArc
import com.example.game.engine.PooledEnemy
import com.example.game.engine.PooledProjectile
import com.example.game.engine.TowerInstance
import com.example.game.model.BiomeType
import com.example.game.model.EnemyTrait
import com.example.game.model.TowerType
import com.example.game.model.Vec2
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val InkOutline = Color(0xFF281C13)

internal fun DrawScope.drawBuildPad(
    pos: Vec2,
    biome: BiomeType,
    isSelected: Boolean,
    time: Float
) {
    val cx = pos.x
    val cy = pos.y
    val pulse = if (isSelected) 1f + sin(time * 7f) * 0.06f else 1f
    val r = 43f * pulse

    // Soft ambient shadow
    drawOval(
        color = Color(0x45000000),
        topLeft = Offset(cx - r * 1.05f, cy - r * 0.62f + 10f),
        size = Size(r * 2.1f, r * 1.38f)
    )

    // Outer stone foundation
    drawOval(
        color = biome.padRim,
        topLeft = Offset(cx - r, cy - r * 0.72f),
        size = Size(r * 2f, r * 1.44f)
    )
    drawOval(
        color = if (isSelected) Color(0xFFF7E2A6) else biome.padBase,
        topLeft = Offset(cx - r * 0.86f, cy - r * 0.6f),
        size = Size(r * 1.72f, r * 1.2f)
    )
    drawOval(
        color = if (isSelected) Color(0xFFE09F24) else InkOutline.copy(alpha = 0.55f),
        topLeft = Offset(cx - r, cy - r * 0.72f),
        size = Size(r * 2f, r * 1.44f),
        style = Stroke(width = if (isSelected) 5f else 2.5f)
    )
    // Subtle hammer/plus mark signaling buildable pad
    val plusColor = if (isSelected) Color(0xFF8C5A14) else InkOutline.copy(alpha = 0.45f)
    drawLine(plusColor, Offset(cx - 12f, cy), Offset(cx + 12f, cy), strokeWidth = 4f)
    drawLine(plusColor, Offset(cx, cy - 10f), Offset(cx, cy + 10f), strokeWidth = 4f)
}

internal fun DrawScope.drawTower(
    tower: TowerInstance,
    isSelected: Boolean,
    time: Float
) {
    val cx = tower.x
    val cy = tower.y
    val popScale = if (tower.spawnPop > 0f) 1f + sin(tower.spawnPop * PI).toFloat() * 0.16f else 1f
    val recoilX = 1f + tower.recoil * 0.11f
    val recoilY = 1f - tower.recoil * 0.13f

    // Aura shimmer for Sun Beacon
    if (tower.type == TowerType.BEACON) {
        val pulse = (time * 0.5f) % 1f
        drawCircle(
            color = Color(0xFFF0C65A).copy(alpha = (1f - pulse) * 0.25f),
            radius = 55f + pulse * 140f,
            center = Offset(cx, cy),
            style = Stroke(width = 3f)
        )
    }

    // Drop shadow
    drawOval(
        color = Color(0x55000000),
        topLeft = Offset(cx - 46f, cy - 14f),
        size = Size(92f, 44f)
    )

    scale(scaleX = popScale * recoilX, scaleY = popScale * recoilY, pivot = Offset(cx, cy + 10f)) {
        // Tier-4 Golden Halo Base
        if (tower.tier >= 4) {
            drawOval(
                color = Color(0xFFF7C948).copy(alpha = 0.42f + sin(time * 4f) * 0.12f),
                topLeft = Offset(cx - 52f, cy - 30f),
                size = Size(104f, 64f)
            )
            drawOval(
                color = Color(0xFFF5B72E),
                topLeft = Offset(cx - 46f, cy - 26f),
                size = Size(92f, 56f),
                style = Stroke(width = 3.5f)
            )
        }

        // Stone base plinth
        drawRoundRect(
            color = Color(0xFF8C806E),
            topLeft = Offset(cx - 34f, cy - 18f),
            size = Size(68f, 36f),
            cornerRadius = CornerRadius(12f, 12f)
        )
        drawRoundRect(
            color = InkOutline,
            topLeft = Offset(cx - 34f, cy - 18f),
            size = Size(68f, 36f),
            cornerRadius = CornerRadius(12f, 12f),
            style = Stroke(width = 3f)
        )

        val primary = tower.type.accent
        val topY = cy - 28f - (tower.tier - 1) * 5f

        when (tower.type) {
            TowerType.ARROW -> {
                // Wooden watchtower turret
                drawRoundRect(Color(0xFF7D5430), Offset(cx - 26f, topY - 8f), Size(52f, 34f), CornerRadius(6f, 6f))
                drawRoundRect(InkOutline, Offset(cx - 26f, topY - 8f), Size(52f, 34f), CornerRadius(6f, 6f), style = Stroke(3f))
                val roof = Path().apply {
                    moveTo(cx - 34f, topY - 4f)
                    lineTo(cx, topY - 32f)
                    lineTo(cx + 34f, topY - 4f)
                    close()
                }
                drawPath(roof, primary)
                drawPath(roof, InkOutline, style = Stroke(3f))
            }
            TowerType.MORTAR -> {
                // Heavy iron cannon barrel
                drawCircle(Color(0xFF524B47), 26f, Offset(cx, topY + 8f))
                drawCircle(InkOutline, 26f, Offset(cx, topY + 8f), style = Stroke(3f))
                rotate(degrees = Math.toDegrees(tower.angle.toDouble()).toFloat(), pivot = Offset(cx, topY + 4f)) {
                    drawRoundRect(Color(0xFF3A3532), Offset(cx - 8f, topY - 8f), Size(38f, 20f), CornerRadius(6f, 6f))
                    drawRoundRect(primary, Offset(cx + 18f, topY - 10f), Size(10f, 24f), CornerRadius(3f, 3f))
                    drawRoundRect(InkOutline, Offset(cx - 8f, topY - 8f), Size(38f, 20f), CornerRadius(6f, 6f), style = Stroke(2.5f))
                }
            }
            TowerType.ARCANE -> {
                // Tapered wizard spire with hovering orb
                val spire = Path().apply {
                    moveTo(cx - 22f, cy - 6f)
                    lineTo(cx - 12f, topY - 10f)
                    lineTo(cx + 12f, topY - 10f)
                    lineTo(cx + 22f, cy - 6f)
                    close()
                }
                drawPath(spire, Color(0xFF364F78))
                drawPath(spire, InkOutline, style = Stroke(3f))
                val floatY = sin(time * 4.5f + tower.padIndex) * 4f
                drawCircle(Color(0x667EC2FF), 20f, Offset(cx, topY - 22f + floatY))
                drawCircle(Color(0xFF8CD2FF), 12f, Offset(cx, topY - 22f + floatY))
                drawCircle(Color.White, 5f, Offset(cx - 3f, topY - 25f + floatY))
            }
            TowerType.FROST -> {
                // Faceted ice crystal
                val crystal = Path().apply {
                    moveTo(cx, topY - 38f)
                    lineTo(cx + 20f, topY - 4f)
                    lineTo(cx + 14f, cy - 4f)
                    lineTo(cx - 14f, cy - 4f)
                    lineTo(cx - 20f, topY - 4f)
                    close()
                }
                drawPath(crystal, Color(0xFF56C9E0))
                drawPath(crystal, Color(0xFFD8F7FF), style = Stroke(2.5f))
                drawLine(Color.White.copy(alpha = 0.7f), Offset(cx - 4f, topY - 28f), Offset(cx - 10f, topY - 4f), strokeWidth = 3f)
            }
            TowerType.STORM -> {
                // Brass Tesla coil with crackling top
                drawRoundRect(Color(0xFF56426E), Offset(cx - 14f, topY - 14f), Size(28f, 38f), CornerRadius(6f, 6f))
                drawRoundRect(InkOutline, Offset(cx - 14f, topY - 14f), Size(28f, 38f), CornerRadius(6f, 6f), style = Stroke(2.5f))
                drawCircle(Color(0xFFB388FF), 14f, Offset(cx, topY - 22f))
                drawCircle(Color(0xFFEDE2FF), 7f, Offset(cx, topY - 22f))
                drawLine(Color(0xFFD9BAFF), Offset(cx - 20f, topY - 2f), Offset(cx + 20f, topY - 2f), strokeWidth = 4f)
            }
            TowerType.ALCHEMIST -> {
                // Bubbling cauldron
                drawOval(Color(0xFF3E453B), Offset(cx - 25f, topY - 8f), Size(50f, 36f))
                drawOval(InkOutline, Offset(cx - 25f, topY - 8f), Size(50f, 36f), style = Stroke(3f))
                drawOval(Color(0xFF83D93B), Offset(cx - 18f, topY - 10f), Size(36f, 16f))
                val b = sin(time * 6f + tower.padIndex) * 4f
                drawCircle(Color(0xFFD8FF7D), 5f, Offset(cx - 6f, topY - 14f - b))
                drawCircle(Color(0xFFD8FF7D), 4f, Offset(cx + 8f, topY - 10f + b * 0.6f))
            }
            TowerType.BEACON -> {
                // Solar lantern obelisk
                drawRoundRect(Color(0xFF9C7222), Offset(cx - 16f, topY - 12f), Size(32f, 38f), CornerRadius(6f, 6f))
                drawRoundRect(InkOutline, Offset(cx - 16f, topY - 12f), Size(32f, 38f), CornerRadius(6f, 6f), style = Stroke(2.5f))
                drawCircle(Color(0x66FFE27A), 22f, Offset(cx, topY - 22f))
                drawCircle(Color(0xFFFFD84D), 13f, Offset(cx, topY - 22f))
            }
            TowerType.GARRISON -> {
                // Crenellated stone keep
                drawRoundRect(Color(0xFFA89F8F), Offset(cx - 28f, topY - 14f), Size(56f, 40f), CornerRadius(4f, 4f))
                drawRoundRect(primary, Offset(cx - 14f, cy - 12f), Size(28f, 26f), CornerRadius(12f, 12f))
                for (i in -1..1) {
                    drawRect(Color(0xFFC7BEAD), Offset(cx + i * 20f - 6f, topY - 22f), Size(12f, 10f))
                    drawRect(InkOutline, Offset(cx + i * 20f - 6f, topY - 22f), Size(12f, 10f), style = Stroke(2f))
                }
                drawRoundRect(InkOutline, Offset(cx - 28f, topY - 14f), Size(56f, 40f), CornerRadius(4f, 4f), style = Stroke(3f))
            }
        }

        // Tier pips (1..3 stars, or glowing crest for T4 ultimate)
        val pipCount = if (tower.tier >= 4) 4 else tower.tier
        for (i in 0 until pipCount) {
            val px = cx + (i - (pipCount - 1) * 0.5f) * 12f
            val py = cy + 20f
            drawCircle(if (tower.tier >= 4) Color(0xFFFFD84A) else Color(0xFFF5E6B8), 4.5f, Offset(px, py))
            drawCircle(InkOutline, 4.5f, Offset(px, py), style = Stroke(1.5f))
        }
    }

    // Aura buff indicator dot
    if (tower.auraDamageBonus > 0f && tower.type != TowerType.BEACON) {
        drawCircle(Color(0xFFFFD447), 6f, Offset(cx + 28f, cy - 22f))
        drawCircle(InkOutline, 6f, Offset(cx + 28f, cy - 22f), style = Stroke(1.5f))
    }

    // Disabled / jammed effect
    if (tower.disabledTimer > 0f) {
        drawCircle(
            color = Color(0xFFFF4D9E).copy(alpha = 0.65f + sin(time * 18f) * 0.25f),
            radius = 38f,
            center = Offset(cx, cy - 10f),
            style = Stroke(width = 4f)
        )
    }

    if (isSelected) {
        drawCircle(Color(0xFFFFDF7A), 50f, Offset(cx, cy), style = Stroke(width = 3.5f))
    }
}

internal fun DrawScope.drawEnemy(e: PooledEnemy, time: Float) {
    val def = e.def
    val r = def.radius
    val isFlying = EnemyTrait.FLYING in def.traits
    val bob = sin(e.walkAnim) * (if (isFlying) 7f else 3f)
    val ex = e.x
    val ey = e.y - (if (isFlying) 24f else 0f) + bob
    val spawnS = if (e.spawnScaleTimer > 0f) (1f - e.spawnScaleTimer * 2.2f).coerceIn(0.3f, 1.15f) else 1f

    // Stealth shimmer alpha
    val alpha = if (e.isStealthed) 0.30f + sin(time * 9f + e.uid) * 0.12f else 1f

    // Drop shadow (offset lower for flying units)
    drawOval(
        color = Color(if (isFlying) 0x35000000 else 0x50000000),
        topLeft = Offset(e.x - r * 0.9f, e.y + r * 0.28f),
        size = Size(r * 1.8f, r * 0.7f)
    )

    scale(spawnS, spawnS, Offset(ex, ey)) {
        val bodyCol = when {
            e.hitFlashTimer > 0f -> Color.White
            e.slowTimer > 0f -> Color(0xFF7CD9F5)
            e.poisonTimer > 0f -> Color(0xFF9BE048)
            else -> def.bodyColor
        }.copy(alpha = alpha)

        if (def.isBoss) {
            // Boss ground halo
            drawCircle(
                color = def.accentColor.copy(alpha = 0.28f + sin(time * 5f) * 0.1f),
                radius = r * 1.25f,
                center = Offset(ex, ey),
                style = Stroke(width = 4f)
            )
            // Broad horned boss body
            drawCircle(bodyCol, r, Offset(ex, ey))
            drawCircle(InkOutline.copy(alpha = alpha), r, Offset(ex, ey), style = Stroke(4f))
            // Crown/horns
            val crown = Path().apply {
                moveTo(ex - r * 0.65f, ey - r * 0.6f)
                lineTo(ex - r * 0.85f, ey - r * 1.22f)
                lineTo(ex - r * 0.28f, ey - r * 0.82f)
                lineTo(ex, ey - r * 1.32f)
                lineTo(ex + r * 0.28f, ey - r * 0.82f)
                lineTo(ex + r * 0.85f, ey - r * 1.22f)
                lineTo(ex + r * 0.65f, ey - r * 0.6f)
                close()
            }
            drawPath(crown, def.accentColor.copy(alpha = alpha))
            drawPath(crown, InkOutline.copy(alpha = alpha), style = Stroke(3f))
        } else if (isFlying) {
            // Winged silhouette
            val flap = sin(time * 16f + e.uid) * 10f
            val lw = Path().apply {
                moveTo(ex, ey)
                lineTo(ex - r * 1.45f, ey - r * 0.7f + flap)
                lineTo(ex - r * 0.8f, ey + r * 0.35f)
                close()
            }
            val rw = Path().apply {
                moveTo(ex, ey)
                lineTo(ex + r * 1.45f, ey - r * 0.7f + flap)
                lineTo(ex + r * 0.8f, ey + r * 0.35f)
                close()
            }
            drawPath(lw, def.accentColor.copy(alpha = alpha))
            drawPath(rw, def.accentColor.copy(alpha = alpha))
            drawCircle(bodyCol, r * 0.82f, Offset(ex, ey))
            drawCircle(InkOutline.copy(alpha = alpha), r * 0.82f, Offset(ex, ey), style = Stroke(2.5f))
        } else if (EnemyTrait.ARMORED in def.traits) {
            // Heavy armored hexagonal silhouette
            drawRoundRect(bodyCol, Offset(ex - r, ey - r * 0.92f), Size(r * 2f, r * 1.84f), CornerRadius(9f, 9f))
            drawRoundRect(def.accentColor.copy(alpha = alpha), Offset(ex - r * 0.55f, ey - r * 0.5f), Size(r * 1.1f, r * 1.0f), CornerRadius(5f, 5f))
            drawRoundRect(InkOutline.copy(alpha = alpha), Offset(ex - r, ey - r * 0.92f), Size(r * 2f, r * 1.84f), CornerRadius(9f, 9f), style = Stroke(3f))
        } else {
            drawCircle(bodyCol, r, Offset(ex, ey))
            drawCircle(InkOutline.copy(alpha = alpha), r, Offset(ex, ey), style = Stroke(2.6f))
        }

        // Glowing eyes
        if (!e.isStealthed) {
            val eyeColor = if (def.isBoss) Color(0xFFFFE566) else Color(0xFFFFF6DE)
            drawCircle(eyeColor, r * 0.14f, Offset(ex - r * 0.25f, ey - r * 0.1f))
            drawCircle(eyeColor, r * 0.14f, Offset(ex + r * 0.25f, ey - r * 0.1f))
        }

        // Shield bubble
        if (e.shield > 0f) {
            drawCircle(
                color = Color(0xFF8BE2FF).copy(alpha = 0.55f),
                radius = r + 6f,
                center = Offset(ex, ey),
                style = Stroke(width = 3f)
            )
        }

        // Stun halo
        if (e.stunTimer > 0f) {
            drawOval(
                color = Color(0xFFFFE04A),
                topLeft = Offset(ex - r * 0.85f, ey - r - 12f),
                size = Size(r * 1.7f, 10f),
                style = Stroke(width = 3f)
            )
        }
    }

    // Health bar (compact & sharp)
    if (e.hp < e.maxHp || def.isBoss) {
        val bw = if (def.isBoss) r * 2.2f else r * 2.0f
        val bh = if (def.isBoss) 9f else 6f
        val bx = ex - bw * 0.5f
        val by = ey - r - (if (def.isBoss) 26f else 14f)
        drawRoundRect(Color(0xCC1E140E), Offset(bx - 1f, by - 1f), Size(bw + 2f, bh + 2f), CornerRadius(3f, 3f))
        val ratio = (e.hp / e.maxHp).coerceIn(0f, 1f)
        val hpCol = when {
            def.isBoss -> Color(0xFFE84A3C)
            ratio > 0.5f -> Color(0xFF63C95B)
            ratio > 0.25f -> Color(0xFFF0B83E)
            else -> Color(0xFFE0483B)
        }
        drawRoundRect(hpCol, Offset(bx, by), Size(bw * ratio, bh), CornerRadius(2f, 2f))
        if (e.shield > 0f && e.maxShield > 0f) {
            val sr = (e.shield / e.maxShield).coerceIn(0f, 1f)
            drawRoundRect(Color(0xFF8BE2FF), Offset(bx, by - 4f), Size(bw * sr, 3f), CornerRadius(2f, 2f))
        }
    }
}

internal fun DrawScope.drawHero(hero: HeroInstance, isMoveArmed: Boolean, time: Float) {
    if (!hero.isAlive) {
        drawCircle(
            color = hero.def.accentColor.copy(alpha = 0.35f),
            radius = 22f,
            center = Offset(hero.x, hero.y),
            style = Stroke(width = 3f)
        )
        return
    }
    val bob = sin(hero.animTime * 4f) * 2.5f
    val hx = hero.x
    val hy = hero.y + bob

    // Pulsing selection / hero ring
    val ringR = if (isMoveArmed) 38f + sin(time * 9f) * 4f else 28f
    drawOval(
        color = if (isMoveArmed) Color(0xFFFFD84A) else hero.def.accentColor.copy(alpha = 0.7f),
        topLeft = Offset(hx - ringR, hy - ringR * 0.45f + 12f),
        size = Size(ringR * 2f, ringR * 0.9f),
        style = Stroke(width = if (isMoveArmed) 4.5f else 3f)
    )

    // Shadow
    drawOval(Color(0x55000000), Offset(hx - 20f, hy + 8f), Size(40f, 18f))

    // Cape / body
    val bodyCol = if (hero.hitFlash > 0f) Color.White else hero.def.accentColor
    drawRoundRect(bodyCol, Offset(hx - 15f, hy - 14f), Size(30f, 30f), CornerRadius(10f, 10f))
    drawRoundRect(InkOutline, Offset(hx - 15f, hy - 14f), Size(30f, 30f), CornerRadius(10f, 10f), style = Stroke(2.8f))

    // Head & helm/hood
    drawCircle(Color(0xFFF2D2B1), 11f, Offset(hx, hy - 22f))
    drawArc(
        color = Color(0xFFD9AE48),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(hx - 12f, hy - 34f),
        size = Size(24f, 18f)
    )
    drawCircle(InkOutline, 11f, Offset(hx, hy - 22f), style = Stroke(2.4f))

    // HP bar
    val bw = 44f
    val ratio = (hero.hp / hero.maxHp).coerceIn(0f, 1f)
    drawRoundRect(Color(0xCC1E140E), Offset(hx - bw * 0.5f, hy - 44f), Size(bw, 6f), CornerRadius(3f, 3f))
    drawRoundRect(Color(0xFF5CE07E), Offset(hx - bw * 0.5f + 1f, hy - 43f), Size((bw - 2f) * ratio, 4f), CornerRadius(2f, 2f))
}

internal fun DrawScope.drawGuard(g: GuardUnit) {
    if (g.respawnTimer > 0f) return
    val col = if (g.hitFlash > 0f) Color.White else if (g.isReinforcement) Color(0xFF4B9E56) else Color(0xFF7B9EB8)
    drawOval(Color(0x40000000), Offset(g.x - 12f, g.y + 5f), Size(24f, 11f))
    drawCircle(col, 11f, Offset(g.x, g.y - 4f))
    drawCircle(InkOutline, 11f, Offset(g.x, g.y - 4f), style = Stroke(2f))
    // Shield rim
    drawCircle(Color(0xFFD9BA7A), 5f, Offset(g.x + 8f, g.y - 2f))
}

internal fun DrawScope.drawProjectile(p: PooledProjectile) {
    if (p.isBallistic) {
        val t = p.progress.coerceIn(0f, 1f)
        val sx = p.startX + (p.targetX - p.startX) * t
        val sy = p.startY + (p.targetY - p.startY) * t
        drawOval(Color(0x44000000), Offset(sx - 9f, sy - 4f), Size(18f, 9f))
        drawCircle(p.color, 9.5f, Offset(p.x, p.y))
        drawCircle(InkOutline, 9.5f, Offset(p.x, p.y), style = Stroke(2f))
    } else if (p.kind == TowerType.ARROW || p.kind == TowerType.GARRISON) {
        val dx = p.targetX - p.startX
        val dy = p.targetY - p.startY
        val len = kotlin.math.hypot(dx, dy).coerceAtLeast(1f)
        val nx = dx / len
        val ny = dy / len
        drawLine(
            color = Color(0xFF3A2414),
            start = Offset(p.x - nx * 12f, p.y - ny * 12f),
            end = Offset(p.x + nx * 10f, p.y + ny * 10f),
            strokeWidth = 3.5f
        )
        drawCircle(Color(0xFFF5E6C4), 3.2f, Offset(p.x + nx * 10f, p.y + ny * 10f))
    } else {
        drawCircle(p.color.copy(alpha = 0.4f), 13f, Offset(p.x, p.y))
        drawCircle(Color.White.copy(alpha = 0.9f), 6.5f, Offset(p.x, p.y))
    }
}

internal fun DrawScope.drawLightningArc(arc: LightningArc) {
    val alpha = (arc.life / 0.22f).coerceIn(0f, 1f)
    val segs = 5
    val path = Path()
    path.moveTo(arc.x1, arc.y1)
    for (i in 1 until segs) {
        val t = i.toFloat() / segs
        val jx = (sin(i * 19.3f + arc.life * 90f) * 14f)
        val jy = (cos(i * 14.7f + arc.life * 90f) * 14f)
        path.lineTo(arc.x1 + (arc.x2 - arc.x1) * t + jx, arc.y1 + (arc.y2 - arc.y1) * t + jy)
    }
    path.lineTo(arc.x2, arc.y2)
    drawPath(path, arc.color.copy(alpha = alpha * 0.7f), style = Stroke(width = 9f))
    drawPath(path, Color.White.copy(alpha = alpha), style = Stroke(width = 3f))
}
