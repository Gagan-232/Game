package com.example.game.render

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.example.game.engine.BattleEngine
import com.example.game.engine.InputMode
import com.example.game.model.BiomeType
import com.example.game.model.DecorProp
import com.example.game.model.HazardType
import com.example.game.model.LOGICAL_HEIGHT
import com.example.game.model.LOGICAL_WIDTH
import com.example.game.model.TowerCatalog
import com.example.game.model.Vec2
import kotlin.math.sin
import kotlin.random.Random

data class ViewportTransform(
    val scale: Float,
    val offsetX: Float,
    val offsetY: Float
) {
    fun toLogical(sx: Float, sy: Float): Vec2 = Vec2(
        (sx - offsetX) / scale,
        (sy - offsetY) / scale
    )

    fun toScreen(lx: Float, ly: Float): Offset = Offset(
        lx * scale + offsetX,
        ly * scale + offsetY
    )
}

fun computeViewportTransform(width: Float, height: Float): ViewportTransform {
    val sx = width / LOGICAL_WIDTH
    val sy = height / LOGICAL_HEIGHT
    // Fit cleanly so all paths, pads, and HUD-safe zones stay fully visible on every ratio
    val scale = minOf(sx, sy).coerceAtLeast(0.01f)
    val ox = (width - LOGICAL_WIDTH * scale) * 0.5f
    val oy = (height - LOGICAL_HEIGHT * scale) * 0.5f
    return ViewportTransform(scale, ox, oy)
}

private val damageTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    textAlign = Paint.Align.CENTER
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
}

private val damageStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    textAlign = Paint.Align.CENTER
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    style = Paint.Style.STROKE
    strokeWidth = 5f
    color = Color(0xFF21140B).toArgb()
}

fun DrawScope.renderBattleWorld(
    engine: BattleEngine,
    transform: ViewportTransform,
    time: Float
) {
    val level = engine.level
    val biome = level.biome

    // Bleed ground behind letterbox edges so the display always looks full-bleed
    drawRect(
        brush = Brush.verticalGradient(listOf(biome.groundTop, biome.groundBottom))
    )

    val shakeX = if (engine.shakeTimer > 0f) (Random.nextFloat() * 2f - 1f) * engine.shakeStrength else 0f
    val shakeY = if (engine.shakeTimer > 0f) (Random.nextFloat() * 2f - 1f) * engine.shakeStrength else 0f

    withTransform({
        translate(left = transform.offsetX + shakeX * transform.scale, top = transform.offsetY + shakeY * transform.scale)
        scale(scaleX = transform.scale, scaleY = transform.scale, pivot = Offset.Zero)
    }) {
        // 1. Hand-painted rolling hills / contour bands
        drawTerrainContours(biome)

        // 2. Winding stone / dirt roads
        for (lane in level.lanes) {
            drawLaneRoad(lane, biome)
        }

        // 3. Biome hazard zones (Frost Drift / Spore Mist / Ember Vents)
        for (hz in level.hazards) {
            val col = when (hz.type) {
                HazardType.FROST_DRIFT -> Color(0xFF7FD9F5)
                HazardType.SPORE_MIST -> Color(0xFF9E70F0)
                HazardType.EMBER_VENT -> Color(0xFFFF6D2E)
                HazardType.NONE -> Color.Transparent
            }
            val pulse = 0.22f + sin(time * 3f + hz.center.x * 0.01f) * 0.07f
            drawCircle(col.copy(alpha = pulse), hz.radius, Offset(hz.center.x, hz.center.y))
            drawCircle(col.copy(alpha = pulse + 0.16f), hz.radius, Offset(hz.center.x, hz.center.y), style = Stroke(width = 3f))
        }

        // 4. Decorative painted trees, rocks, crystals, mushrooms, obelisks
        for (prop in level.props) {
            drawDecorProp(prop, biome, time)
        }

        // 5. Selected tower range ring beneath towers/units
        val selPad = engine.selectedPadIndex
        if (selPad != null) {
            val t = engine.getTowerAtPad(selPad)
            if (t != null) {
                val range = TowerCatalog.resolve(t.type, t.tier, t.branch).spec.range
                drawCircle(t.type.accent.copy(alpha = 0.14f), range, Offset(t.x, t.y))
                drawCircle(
                    color = t.type.accent.copy(alpha = 0.65f),
                    radius = range,
                    center = Offset(t.x, t.y),
                    style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f)))
                )
            }
        }

        // 6. Build pads (empty ones)
        for ((idx, pad) in level.buildPads.withIndex()) {
            if (engine.getTowerAtPad(idx) == null) {
                drawBuildPad(pad, biome, selPad == idx, time)
            }
        }

        // 7. Entrance portals & Bastion gate markers
        for (lane in level.lanes) {
            val start = lane.first()
            val entry = Offset(start.x.coerceAtLeast(36f), start.y)
            drawCircle(Color(0xFF332018), 30f, entry)
            drawCircle(biome.accentColor.copy(alpha = 0.65f + sin(time * 4f) * 0.2f), 20f, entry)

            val end = lane.last()
            val gate = Offset(end.x.coerceAtMost(LOGICAL_WIDTH - 42f), end.y)
            drawRoundRect(Color(0xFF6B5A45), Offset(gate.x - 24f, gate.y - 44f), Size(48f, 88f))
            drawRoundRect(Color(0xFF281C13), Offset(gate.x - 14f, gate.y - 26f), Size(28f, 52f))
        }

        // 8. Guards & Hero
        for (g in engine.guards) drawGuard(g)
        drawHero(engine.hero, engine.inputMode == InputMode.HERO_MOVE, time)

        // 9. Towers sorted back-to-front by Y
        val sortedTowers = engine.towers.sortedBy { it.y }
        for (t in sortedTowers) drawTower(t, selPad == t.padIndex, time)

        // 10. Ground enemies first, then flying enemies on top
        for (e in engine.enemyPool) {
            if (e.active && com.example.game.model.EnemyTrait.FLYING !in e.def.traits) {
                drawEnemy(e, time)
            }
        }
        for (e in engine.enemyPool) {
            if (e.active && com.example.game.model.EnemyTrait.FLYING in e.def.traits) {
                drawEnemy(e, time)
            }
        }

        // 11. Projectiles & Chain Lightning
        for (p in engine.projectilePool) if (p.active) drawProjectile(p)
        for (arc in engine.lightningArcs) drawLightningArc(arc)

        // 12. Particles & Shockwave rings
        for (pt in engine.particlePool) {
            if (!pt.active) continue
            val t = (pt.life / pt.maxLife).coerceIn(0f, 1f)
            val a = 1f - t
            if (pt.ringMode) {
                drawCircle(
                    color = pt.color.copy(alpha = a * 0.72f),
                    radius = pt.vx * (0.2f + t * 0.8f),
                    center = Offset(pt.x, pt.y),
                    style = Stroke(width = (1f - t) * 7f + 2f)
                )
            } else {
                drawCircle(
                    color = pt.color.copy(alpha = a),
                    radius = pt.size * (1f - t * 0.45f),
                    center = Offset(pt.x, pt.y)
                )
            }
        }

        // 13. Floating damage & gold numbers
        val canvas = drawContext.canvas.nativeCanvas
        for (d in engine.damagePool) {
            if (!d.active) continue
            val a = (1f - d.life / d.maxLife).coerceIn(0f, 1f)
            val alphaInt = (a * 255).toInt().coerceIn(0, 255)
            val sz = if (d.isCrit) 31f else 23f
            damageStrokePaint.textSize = sz
            damageStrokePaint.alpha = alphaInt
            damageTextPaint.textSize = sz
            damageTextPaint.color = d.color.toArgb()
            damageTextPaint.alpha = alphaInt
            canvas.drawText(d.text, d.x, d.y, damageStrokePaint)
            canvas.drawText(d.text, d.x, d.y, damageTextPaint)
        }

        // 14. Global Time Freeze frosty veil
        if (engine.freezeGlobalTimer > 0f) {
            val fa = (engine.freezeGlobalTimer / 1.5f).coerceIn(0f, 0.24f)
            drawRect(Color(0xFF8BE2FF).copy(alpha = fa), Offset.Zero, Size(LOGICAL_WIDTH, LOGICAL_HEIGHT))
        }
    }
}

private fun DrawScope.drawTerrainContours(biome: BiomeType) {
    drawOval(
        color = biome.groundTop.copy(alpha = 0.28f),
        topLeft = Offset(-160f, -120f),
        size = Size(920f, 520f)
    )
    drawOval(
        color = biome.groundBottom.copy(alpha = 0.24f),
        topLeft = Offset(1100f, 540f),
        size = Size(980f, 660f)
    )
    drawOval(
        color = biome.accentColor.copy(alpha = 0.08f),
        topLeft = Offset(480f, 180f),
        size = Size(960f, 620f)
    )
}

private fun DrawScope.drawLaneRoad(points: List<Vec2>, biome: BiomeType) {
    if (points.size < 2) return
    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) {
            lineTo(points[i].x, points[i].y)
        }
    }
    // Outer shadow / dark bank
    drawPath(path, Color(0x40000000), style = Stroke(width = 104f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(path, biome.roadEdge, style = Stroke(width = 92f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(path, biome.roadBase, style = Stroke(width = 76f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(
        path,
        biome.roadHighlight.copy(alpha = 0.55f),
        style = Stroke(
            width = 18f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(28f, 38f))
        )
    )
}

private fun DrawScope.drawDecorProp(prop: DecorProp, biome: BiomeType, time: Float) {
    val x = prop.position.x
    val y = prop.position.y
    val s = prop.scale
    when (prop.kind) {
        0 -> {
            // Biome centerpiece flora
            drawOval(Color(0x38000000), Offset(x - 24f * s, y + 6f * s), Size(48f * s, 20f * s))
            when (biome) {
                BiomeType.FUNGAL_CAVERN -> {
                    // Glowing mushroom
                    drawRect(Color(0xFFCBBBA0), Offset(x - 6f * s, y - 18f * s), Size(12f * s, 28f * s))
                    val glow = 0.72f + sin(time * 2.5f + x * 0.05f) * 0.18f
                    drawOval(biome.foliageLight.copy(alpha = glow), Offset(x - 26f * s, y - 34f * s), Size(52f * s, 28f * s))
                }
                BiomeType.SUNSCORCH_WASTES -> {
                    // Sandstone pillar/cactus
                    drawRoundRect(biome.foliageDark, Offset(x - 9f * s, y - 34f * s), Size(18f * s, 44f * s), androidx.compose.ui.geometry.CornerRadius(9f, 9f))
                    drawRoundRect(biome.foliageLight, Offset(x - 20f * s, y - 22f * s), Size(14f * s, 10f * s), androidx.compose.ui.geometry.CornerRadius(5f, 5f))
                }
                BiomeType.FROSTPEAK_CITADEL -> {
                    // Snow-capped pine
                    val tree = Path().apply {
                        moveTo(x, y - 50f * s)
                        lineTo(x + 25f * s, y + 2f * s)
                        lineTo(x - 25f * s, y + 2f * s)
                        close()
                    }
                    drawPath(tree, biome.foliageDark)
                    val cap = Path().apply {
                        moveTo(x, y - 50f * s)
                        lineTo(x + 13f * s, y - 24f * s)
                        lineTo(x - 13f * s, y - 24f * s)
                        close()
                    }
                    drawPath(cap, Color(0xFFF2F9FF))
                }
                else -> {
                    // Lush painted tree canopy
                    drawCircle(biome.foliageDark, 26f * s, Offset(x, y - 16f * s))
                    drawCircle(biome.foliageLight, 20f * s, Offset(x - 6f * s, y - 22f * s))
                }
            }
        }
        1 -> {
            // Painted boulder
            drawOval(Color(0x35000000), Offset(x - 18f * s, y + 4f * s), Size(36f * s, 16f * s))
            drawOval(biome.padRim, Offset(x - 16f * s, y - 10f * s), Size(32f * s, 22f * s))
            drawOval(biome.padBase, Offset(x - 12f * s, y - 9f * s), Size(20f * s, 12f * s))
        }
        else -> {
            // Shrub / glowing crystal cluster
            drawCircle(biome.foliageLight.copy(alpha = 0.78f), 14f * s, Offset(x, y))
            drawCircle(biome.accentColor.copy(alpha = 0.45f), 8f * s, Offset(x + 6f * s, y - 4f * s))
        }
    }
}
