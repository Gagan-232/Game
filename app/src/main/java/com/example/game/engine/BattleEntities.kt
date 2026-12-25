package com.example.game.engine

import androidx.compose.ui.graphics.Color
import com.example.game.model.DamageType
import com.example.game.model.EnemyDef
import com.example.game.model.EnemyTrait
import com.example.game.model.HeroDef
import com.example.game.model.TargetPriority
import com.example.game.model.TowerType
import com.example.game.model.Vec2

enum class BattlePhase { PLAYING, PAUSED, VICTORY, DEFEAT }

enum class InputMode {
    NONE,
    HERO_MOVE,
    CAST_METEOR,
    CAST_REINFORCEMENTS,
    CAST_FREEZE
}

class PooledEnemy {
    var active: Boolean = false
    var uid: Int = 0
    lateinit var def: EnemyDef
    var laneIndex: Int = 0
    var pathDist: Float = 0f
    var x: Float = 0f
    var y: Float = 0f
    var maxHp: Float = 100f
    var hp: Float = 100f
    var shield: Float = 0f
    var maxShield: Float = 0f
    var armor: Float = 0f
    var magicResist: Float = 0f
    var baseSpeed: Float = 80f

    // Status effects
    var slowFactor: Float = 0f
    var slowTimer: Float = 0f
    var stunTimer: Float = 0f
    var poisonDps: Float = 0f
    var poisonTimer: Float = 0f
    var armorShred: Float = 0f
    var shredTimer: Float = 0f
    var hitFlashTimer: Float = 0f
    var spawnScaleTimer: Float = 0f
    var revealedTimer: Float = 0f
    var phaseTime: Float = 0f

    // Traits state
    var blockedById: Int = -1
    var healCooldown: Float = 0f
    var disableCooldown: Float = 4f
    var bossPhase: Int = 0 // 0=100-66, 1=66-33, 2=<33
    var walkAnim: Float = 0f
    var goldBonusMult: Float = 1f

    val isStealthed: Boolean
        get() = EnemyTrait.STEALTH in def.traits && revealedTimer <= 0f && blockedById == -1
}

class PooledProjectile {
    var active: Boolean = false
    var kind: TowerType = TowerType.ARROW
    var x: Float = 0f
    var y: Float = 0f
    var startX: Float = 0f
    var startY: Float = 0f
    var targetX: Float = 0f
    var targetY: Float = 0f
    var targetUid: Int = -1
    var progress: Float = 0f
    var speed: Float = 620f
    var damage: Float = 10f
    var damageType: DamageType = DamageType.PHYSICAL
    var splashRadius: Float = 0f
    var slowFactor: Float = 0f
    var slowDuration: Float = 0f
    var stunDuration: Float = 0f
    var poisonDps: Float = 0f
    var poisonDuration: Float = 0f
    var armorShred: Float = 0f
    var armorPierce: Float = 0f
    var goldBonusRatio: Float = 0f
    var revealStealth: Boolean = false
    var isBallistic: Boolean = false
    var color: Color = Color.White
    var fromHero: Boolean = false
}

class PooledParticle {
    var active: Boolean = false
    var x: Float = 0f
    var y: Float = 0f
    var vx: Float = 0f
    var vy: Float = 0f
    var size: Float = 6f
    var life: Float = 0f
    var maxLife: Float = 0.5f
    var color: Color = Color.White
    var ringMode: Boolean = false
}

class PooledDamageNumber {
    var active: Boolean = false
    var x: Float = 0f
    var y: Float = 0f
    var vy: Float = -55f
    var text: String = ""
    var color: Color = Color.White
    var life: Float = 0f
    var maxLife: Float = 0.7f
    var isCrit: Boolean = false
}

class LightningArc(
    var x1: Float,
    var y1: Float,
    var x2: Float,
    var y2: Float,
    var color: Color,
    var life: Float = 0.22f
)

class TowerInstance(
    val padIndex: Int,
    val type: TowerType,
    val x: Float,
    val y: Float,
    var tier: Int = 1,
    var branch: String? = null,
    var priority: TargetPriority = TargetPriority.FIRST,
    var totalSpent: Int = 0
) {
    var cooldown: Float = 0f
    var recoil: Float = 0f // 0..1 squash & stretch animation
    var spawnPop: Float = 1f
    var angle: Float = 0f
    var disabledTimer: Float = 0f

    // Aura-buffed runtime caches
    var auraDamageBonus: Float = 0f
    var auraRateBonus: Float = 0f
    var auraGoldBonus: Float = 0f
    var auraReveal: Boolean = false
}

class GuardUnit(
    val uid: Int,
    val isReinforcement: Boolean,
    val ownerPadIndex: Int,
    var homeX: Float,
    var homeY: Float,
    var x: Float,
    var y: Float,
    var maxHp: Float,
    var hp: Float,
    var attack: Float,
    var lifeTimer: Float = Float.MAX_VALUE
) {
    var attackCooldown: Float = 0f
    var respawnTimer: Float = 0f
    var targetEnemyUid: Int = -1
    var hitFlash: Float = 0f
}

class HeroInstance(val def: HeroDef, var x: Float, var y: Float) {
    var targetX: Float = x
    var targetY: Float = y
    var level: Int = 1
    var xp: Int = 0
    var xpToNext: Int = 100
    var maxHp: Float = def.baseHp
    var hp: Float = def.baseHp
    var attack: Float = def.baseAttack
    var attackCooldown: Float = 0f
    var abilityCooldown: Float = 0f
    var respawnTimer: Float = 0f
    var hitFlash: Float = 0f
    var animTime: Float = 0f

    val isAlive: Boolean get() = respawnTimer <= 0f
}

data class BattleHudSnapshot(
    val levelId: Int,
    val levelName: String,
    val biomeTitle: String,
    val phase: BattlePhase,
    val gold: Int,
    val lives: Int,
    val maxLives: Int,
    val currentWave: Int,
    val totalWaves: Int,
    val nextWaveCountdown: Float,
    val canCallEarly: Boolean,
    val earlyBonusGold: Int,
    val gameSpeed: Int,
    val score: Int,
    val kills: Int,
    val selectedPadIndex: Int?,
    val selectedTowerType: TowerType?,
    val selectedTowerTier: Int,
    val selectedTowerBranch: String?,
    val selectedTowerPriority: TargetPriority,
    val selectedTowerSpent: Int,
    val selectedTowerName: String?,
    val sellRefund: Int,
    val inputMode: InputMode,
    val spellCooldowns: Map<com.example.game.model.SpellType, Float>,
    val spellMaxCooldowns: Map<com.example.game.model.SpellType, Float>,
    val heroName: String,
    val heroLevel: Int,
    val heroHpRatio: Float,
    val heroRespawn: Float,
    val heroAbilityCooldown: Float,
    val heroAbilityMaxCooldown: Float,
    val heroAbilityName: String,
    val activeBossName: String?,
    val activeBossHpRatio: Float,
    val activeBossShieldRatio: Float,
    val bossBannerText: String?,
    val earnedStars: Int,
    val secondWindAvailable: Boolean,
    val secondWindUsed: Boolean,
    val modifierLabel: String?
)

class SplineLUT(val points: List<Vec2>) {
    private val cumDist = FloatArray(points.size)
    val totalLength: Float

    init {
        var acc = 0f
        cumDist[0] = 0f
        for (i in 1 until points.size) {
            acc += points[i - 1].distanceTo(points[i])
            cumDist[i] = acc
        }
        totalLength = acc.coerceAtLeast(1f)
    }

    fun sampleAt(dist: Float): Vec2 {
        val d = dist.coerceIn(0f, totalLength)
        var lo = 0
        var hi = cumDist.lastIndex
        while (lo < hi - 1) {
            val mid = (lo + hi) ushr 1
            if (cumDist[mid] <= d) lo = mid else hi = mid
        }
        val segLen = (cumDist[hi] - cumDist[lo]).coerceAtLeast(0.001f)
        val t = ((d - cumDist[lo]) / segLen).coerceIn(0f, 1f)
        return points[lo].lerp(points[hi], t)
    }
}
