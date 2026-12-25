package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import com.example.game.engine.BattleEngine
import com.example.game.model.SpellType
import com.example.game.render.computeViewportTransform
import com.example.game.render.renderBattleWorld
import com.example.ui.components.RadialBuildMenu

@Composable
fun BattleScreen(
    engine: BattleEngine,
    onOpenSettings: () -> Unit,
    onRetry: () -> Unit,
    onNextLevel: () -> Unit,
    onExitToMap: () -> Unit
) {
    val hud by engine.hudState.collectAsState()
    var canvasSize by remember { mutableStateOf(IntSize(1920, 1080)) }
    var frameTick by remember { mutableLongStateOf(0L) }
    var renderTime by remember { mutableFloatStateOf(0f) }

    // Fixed-safe frame clock loop driving simulation at display refresh rate
    LaunchedEffect(engine) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    engine.step(dt)
                    renderTime += dt
                }
                lastNanos = now
                frameTick++
            }
        }
    }

    val transform = remember(canvasSize) {
        computeViewportTransform(canvasSize.width.toFloat(), canvasSize.height.toFloat())
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { canvasSize = it }
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(engine, transform) {
                    detectTapGestures { offset ->
                        val logical = transform.toLogical(offset.x, offset.y)
                        engine.handleTap(logical.x, logical.y)
                    }
                }
        ) {
            // Read tick so Compose redraws smoothly each frame without re-laying out HUD
            val ignored = frameTick
            @Suppress("UNUSED_EXPRESSION") ignored
            renderBattleWorld(engine, transform, renderTime)
        }

        // Viewport-clamped RadialBuildMenu anchored on selected build pad
        val padIdx = hud.selectedPadIndex
        if (padIdx != null && padIdx in engine.level.buildPads.indices) {
            val padPos = engine.level.buildPads[padIdx]
            val anchor = transform.toScreen(padPos.x, padPos.y)
            RadialBuildMenu(
                anchorPx = anchor,
                containerWidthPx = canvasSize.width.toFloat(),
                containerHeightPx = canvasSize.height.toFloat(),
                hud = hud,
                onBuild = { type -> engine.buildTower(padIdx, type) },
                onUpgrade = { engine.upgradeTower(padIdx) },
                onEvolve = { branch -> engine.evolveTower(padIdx, branch) },
                onCyclePriority = { engine.cycleTowerPriority(padIdx) },
                onSell = { engine.sellTower(padIdx) },
                onDismiss = { engine.clearSelection() }
            )
        }

        BattleHudOverlays(
            hud = hud,
            heroDef = engine.hero.def,
            onCallEarlyWave = { engine.callNextWaveEarly() },
            onToggleSpeed = { engine.toggleSpeed() },
            onPause = { engine.setPaused(true) },
            onResume = { engine.setPaused(false) },
            onOpenSettings = onOpenSettings,
            onArmSpell = { spell: SpellType -> engine.armSpell(spell) },
            onArmHeroMove = { engine.armHeroMove() },
            onTriggerHeroAbility = { engine.triggerHeroAbility() },
            onSecondWind = { engine.useSecondWind() },
            onRetry = onRetry,
            onNextLevel = onNextLevel,
            onExitToMap = onExitToMap
        )
    }
}
