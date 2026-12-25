package com.example.game.model

import androidx.compose.ui.graphics.Color
import kotlin.math.hypot

const val LOGICAL_WIDTH = 1920f
const val LOGICAL_HEIGHT = 1080f

data class Vec2(val x: Float, val y: Float) {
    fun distanceTo(other: Vec2): Float = hypot(x - other.x, y - other.y)
    fun lerp(other: Vec2, t: Float): Vec2 = Vec2(x + (other.x - x) * t, y + (other.y - y) * t)
}

enum class BiomeType(
    val title: String,
    val subtitle: String,
    val rangeLabel: String,
    val groundTop: Color,
    val groundBottom: Color,
    val roadBase: Color,
    val roadEdge: Color,
    val roadHighlight: Color,
    val padBase: Color,
    val padRim: Color,
    val accentColor: Color,
    val foliageDark: Color,
    val foliageLight: Color
) {
    EMERALD_HIGHLANDS(
        title = "Emerald Highlands",
        subtitle = "Sunlit meadows & ancient keeps",
        rangeLabel = "Levels 1–20",
        groundTop = Color(0xFF7FA653),
        groundBottom = Color(0xFF5C823B),
        roadBase = Color(0xFFD1B78B),
        roadEdge = Color(0xFF8E724D),
        roadHighlight = Color(0xFFE6D4B2),
        padBase = Color(0xFFBCB29B),
        padRim = Color(0xFF6F6652),
        accentColor = Color(0xFF4A8C4E),
        foliageDark = Color(0xFF2F5828),
        foliageLight = Color(0xFF588A40)
    ),
    SUNSCORCH_WASTES(
        title = "Sunscorch Wastes",
        subtitle = "Twin canyons & cloaked raiders",
        rangeLabel = "Levels 21–40",
        groundTop = Color(0xFFE0B46E),
        groundBottom = Color(0xFFC48B48),
        roadBase = Color(0xFFA87749),
        roadEdge = Color(0xFF6E4725),
        roadHighlight = Color(0xFFC99D6E),
        padBase = Color(0xFFD4BE99),
        padRim = Color(0xFF7D613B),
        accentColor = Color(0xFFD9822B),
        foliageDark = Color(0xFF8C5324),
        foliageLight = Color(0xFFB87439)
    ),
    FROSTPEAK_CITADEL(
        title = "Frostpeak Citadel",
        subtitle = "Glacial drifts & armored legions",
        rangeLabel = "Levels 41–60",
        groundTop = Color(0xFFDCEBF5),
        groundBottom = Color(0xFFA8C6DB),
        roadBase = Color(0xFF8FA7BA),
        roadEdge = Color(0xFF51687A),
        roadHighlight = Color(0xFFC9DBE8),
        padBase = Color(0xFFB6C5D1),
        padRim = Color(0xFF5D7080),
        accentColor = Color(0xFF3E8EB8),
        foliageDark = Color(0xFF3A5A6D),
        foliageLight = Color(0xFF6A92AB)
    ),
    FUNGAL_CAVERN(
        title = "Fungal Cavern",
        subtitle = "Luminous spores & swarming hives",
        rangeLabel = "Levels 61–80",
        groundTop = Color(0xFF3D5E5C),
        groundBottom = Color(0xFF233B3D),
        roadBase = Color(0xFF7B6978),
        roadEdge = Color(0xFF443545),
        roadHighlight = Color(0xFFAB92A8),
        padBase = Color(0xFF637673),
        padRim = Color(0xFF334240),
        accentColor = Color(0xFF8F6CE8),
        foliageDark = Color(0xFF233A3F),
        foliageLight = Color(0xFF58B09C)
    ),
    OBSIDIAN_SANCTUM(
        title = "Obsidian Sanctum",
        subtitle = "Ember ridges & multi-boss trials",
        rangeLabel = "Levels 81–100",
        groundTop = Color(0xFF463B3F),
        groundBottom = Color(0xFF2A2125),
        roadBase = Color(0xFF735A52),
        roadEdge = Color(0xFF382420),
        roadHighlight = Color(0xFFA8775E),
        padBase = Color(0xFF62575B),
        padRim = Color(0xFF31272B),
        accentColor = Color(0xFFE05232),
        foliageDark = Color(0xFF221A1D),
        foliageLight = Color(0xFFCF4C24)
    ),
    BONUS_ISLES(
        title = "Bonus Isles",
        subtitle = "Gilded gauntlets & extreme rules",
        rangeLabel = "Bonus 101–110",
        groundTop = Color(0xFF59607A),
        groundBottom = Color(0xFF34384E),
        roadBase = Color(0xFFC2A875),
        roadEdge = Color(0xFF6B5733),
        roadHighlight = Color(0xFFE8D3A2),
        padBase = Color(0xFF9C907A),
        padRim = Color(0xFF4E4534),
        accentColor = Color(0xFFF0BE4A),
        foliageDark = Color(0xFF2D314A),
        foliageLight = Color(0xFFD9A73B)
    )
}

enum class DamageType { PHYSICAL, MAGIC, PURE }

enum class TargetPriority(val shortLabel: String) {
    FIRST("First"),
    LAST("Last"),
    STRONG("Strong"),
    CLOSE("Close");

    fun next(): TargetPriority {
        val vals = entries
        return vals[(ordinal + 1) % vals.size]
    }
}

enum class TowerType(val shortName: String, val accent: Color) {
    ARROW("Arrow", Color(0xFF4E8C4A)),
    MORTAR("Mortar", Color(0xFFB3532E)),
    ARCANE("Arcane", Color(0xFF3A73BD)),
    FROST("Frost", Color(0xFF3EAAC2)),
    STORM("Storm", Color(0xFF8354C9)),
    ALCHEMIST("Alchemist", Color(0xFF6BA632)),
    BEACON("Beacon", Color(0xFFD99A26)),
    GARRISON("Garrison", Color(0xFF8C4440))
}

enum class EnemyTrait {
    GROUND,
    FLYING,
    ARMORED,
    MAGIC_RESIST,
    STEALTH,
    HEALER,
    SPLITTER,
    SWARM,
    SHIELDED,
    DISABLER,
    REGEN,
    RUNNER
}

enum class SpellType(val label: String, val cooldown: Float, val accent: Color) {
    METEOR("Meteor", 24f, Color(0xFFD94A2A)),
    REINFORCEMENTS("Guards", 18f, Color(0xFF3E7A48)),
    TIME_FREEZE("Freeze", 30f, Color(0xFF3E98C9))
}

enum class HazardType { NONE, FROST_DRIFT, SPORE_MIST, EMBER_VENT }

data class HazardZone(
    val center: Vec2,
    val radius: Float,
    val type: HazardType
)

data class DecorProp(
    val position: Vec2,
    val scale: Float,
    val kind: Int, // 0=tree/pine/cactus/crystal/shroom/pillar, 1=rock, 2=ruin/shrub
    val tintShift: Float
)

data class WaveGroup(
    val enemyId: String,
    val laneIndex: Int,
    val count: Int,
    val interval: Float,
    val startDelay: Float = 0f
)

data class WaveDef(
    val waveNumber: Int,
    val groups: List<WaveGroup>,
    val bonusGold: Int,
    val prepSeconds: Float
)

data class LevelDef(
    val id: Int,
    val name: String,
    val biome: BiomeType,
    val isBonus: Boolean,
    val isBossLevel: Boolean,
    val bossId: String?,
    val startingGold: Int,
    val startingLives: Int,
    val lanes: List<List<Vec2>>,
    val buildPads: List<Vec2>,
    val hazards: List<HazardZone>,
    val props: List<DecorProp>,
    val waves: List<WaveDef>,
    val modifierLabel: String? = null
)

data class TowerTierSpec(
    val damage: Float,
    val fireRate: Float, // shots per second
    val range: Float,    // logical units (1920x1080 space)
    val cost: Int,       // cost to build or upgrade INTO this tier
    val splashRadius: Float = 0f,
    val slowFactor: Float = 0f,
    val slowDuration: Float = 0f,
    val chainCount: Int = 0,
    val poisonDps: Float = 0f,
    val poisonDuration: Float = 0f,
    val armorShred: Float = 0f,
    val auraDamageMult: Float = 0f,
    val auraRateMult: Float = 0f,
    val goldBonusPerKill: Float = 0f,
    val guardCount: Int = 0,
    val guardHp: Float = 0f,
    val stunDuration: Float = 0f,
    val multiShot: Int = 1,
    val armorPierce: Float = 0f,
    val antiAir: Boolean = true,
    val revealStealth: Boolean = false
)

data class UltimateSpec(
    val branchId: String, // "A" or "B"
    val name: String,
    val tagline: String,
    val spec: TowerTierSpec,
    val damageType: DamageType? = null
)

data class TowerDef(
    val type: TowerType,
    val name: String,
    val damageType: DamageType,
    val description: String,
    val tiers: List<TowerTierSpec>, // index 0=T1, 1=T2, 2=T3
    val branchA: UltimateSpec,
    val branchB: UltimateSpec
)

data class ResolvedTowerStats(
    val name: String,
    val damageType: DamageType,
    val spec: TowerTierSpec
)

data class EnemyDef(
    val id: String,
    val name: String,
    val baseHp: Float,
    val speed: Float, // logical units per second
    val armor: Float, // 0..0.8 physical reduction
    val magicResist: Float, // 0..0.8 magic reduction
    val goldBounty: Int,
    val livesCost: Int,
    val radius: Float,
    val bodyColor: Color,
    val accentColor: Color,
    val traits: Set<EnemyTrait>,
    val isBoss: Boolean = false,
    val splitChildId: String? = null,
    val splitCount: Int = 0,
    val healPerSec: Float = 0f,
    val shieldRatio: Float = 0f,
    val bossTitle: String? = null,
    val bossPhaseSummonId: String? = null
)

data class HeroDef(
    val id: String,
    val name: String,
    val title: String,
    val portraitRes: Int,
    val accentColor: Color,
    val unlockLevel: Int,
    val unlockStars: Int,
    val baseHp: Float,
    val baseAttack: Float,
    val attackRate: Float,
    val range: Float,
    val armor: Float,
    val speed: Float,
    val respawnSeconds: Float,
    val isRanged: Boolean,
    val blocksCount: Int,
    val abilityName: String,
    val abilityDesc: String,
    val abilityCooldown: Float
)

data class SkillDef(
    val id: String,
    val name: String,
    val description: String,
    val maxRank: Int,
    val costPerRank: Int,
    val accentColor: Color,
    val statLabel: String
)

data class GlobalSkillBonuses(
    val physicalDamageMult: Float = 1f,
    val magicDamageMult: Float = 1f,
    val splashRadiusMult: Float = 1f,
    val slowDurationMult: Float = 1f,
    val startingGoldBonus: Int = 0,
    val sellRefundRatio: Float = 0.75f,
    val heroPowerMult: Float = 1f,
    val spellCooldownMult: Float = 1f
)
