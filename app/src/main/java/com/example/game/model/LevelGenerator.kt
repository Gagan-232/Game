package com.example.game.model

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * Deterministic generator producing all 110 levels (100 campaign + 10 bonus trials)
 * with balanced mathematical scaling for HP, waves, spawn intervals, gold, dual lanes,
 * hazard zones, and multi-phase bosses.
 */
object LevelGenerator {
    private val cache = mutableMapOf<Int, LevelDef>()

    private val emeraldNames = listOf(
        "Greenbrier Crossing", "Miller's Bend", "Oakhaven Road", "Pinewatch Ridge",
        "Mossgate Bridge", "Thistle Hollow", "Meadow Fork", "Briarwood Turn",
        "Sunfield Keep", "Tusk Vanguard", "Fernhill Pass", "Cairnwood Ford",
        "Bramble Curve", "Alder Terrace", "Stonebrook Vale", "Hawthorn Gate",
        "Willow Sweep", "Highland Rampart", "Crown Meadow", "Ironclad Grove"
    )
    private val wasteNames = listOf(
        "Dustfall Entry", "Red Mesa Trail", "Mirage Basin", "Twin Arroyos",
        "Sunbleached Ford", "Jackal Bend", "Scorpion Arch", "Ochre Switchback",
        "Amber Dunes", "Ravager's Pit", "Dustdevil Split", "Solar Obelisk",
        "Sandveil Pass", "Sirocco Gate", "Gilded Ruin", "Saltflat Crossing",
        "Canyon Pincer", "Drywind Spire", "Pyre Oasis", "Sphinx Sanctuary"
    )
    private val frostNames = listOf(
        "Rimegate Trail", "Frostpine Drift", "Icicle Bend", "Silver Glade",
        "Snowblind Fork", "Glacier Step", "Hailstone Pass", "Chillwind Ford",
        "Frozen Causeway", "Jarl's Rampart", "Whiteout Curve", "Crystal Hollow",
        "Shivering Arch", "Frostfang Ridge", "Boreal Keep", "Shattered Tarn",
        "Pale Watch", "Rimewall Gate", "Permafrost Split", "Wyrm's Perch"
    )
    private val fungalNames = listOf(
        "Sporewell Entry", "Capshadow Bend", "Glowing Arch", "Mycelium Fork",
        "Lumen Sink", "Dewdrop Tunnel", "Violet Drift", "Mosslamp Hollow",
        "Chime Grotto", "Bloom Throne", "Hyphae Crossing", "Mistcap Turn",
        "Phosphor Step", "Truffle Pit", "Gloomveil Split", "Toadstool Bridge",
        "Sporeburst Gate", "Amber Underdeep", "Prism Cavern", "Sovereign Vault"
    )
    private val obsidianNames = listOf(
        "Ashfall Gate", "Cinder Ridge", "Basalt Bend", "Magma Split",
        "Scorched Steps", "Sulfur Crossing", "Brimstone Turn", "Ember Causeway",
        "Slagford Keep", "Warden's Breach", "Pyroclast Fork", "Ignis Spire",
        "Sootveil Road", "Obsidian Arch", "Caldera Curve", "Crucible Pass",
        "Ashen Citadel", "Doomgate Run", "Throne Approach", "Cinder Sanctum"
    )
    private val bonusNames = listOf(
        "Trial I: Swarm Tide", "Trial II: Iron March", "Trial III: Mirage Rush",
        "Trial IV: Sky Armada", "Trial V: Twin Siege", "Trial VI: Frozen Gauntlet",
        "Trial VII: Plague Nest", "Trial VIII: Starved Gold", "Trial IX: Boss Parade",
        "Trial X: Sovereign Ascent"
    )

    fun getLevel(id: Int): LevelDef {
        val clamped = id.coerceIn(1, 110)
        return cache.getOrPut(clamped) { generateLevel(clamped) }
    }

    fun getAllLevels(): List<LevelDef> = (1..110).map { getLevel(it) }

    fun getBiomeForLevel(id: Int): BiomeType = when {
        id in 1..20 -> BiomeType.EMERALD_HIGHLANDS
        id in 21..40 -> BiomeType.SUNSCORCH_WASTES
        id in 41..60 -> BiomeType.FROSTPEAK_CITADEL
        id in 61..80 -> BiomeType.FUNGAL_CAVERN
        id in 81..100 -> BiomeType.OBSIDIAN_SANCTUM
        else -> BiomeType.BONUS_ISLES
    }

    /**
     * Exact mathematical HP multiplier matching smooth campaign progression:
     * gentle ramp in Emerald Highlands, steeper scaling across late biomes and bonus trials.
     */
    fun hpScaleForLevel(id: Int): Float {
        return if (id <= 100) {
            1f + (id - 1) * 0.055f + (id / 100f).pow(2.05f) * 2.15f
        } else {
            val b = id - 100
            3.35f + b * 0.28f
        }
    }

    private fun generateLevel(id: Int): LevelDef {
        val rng = Random(id * 7919 + 42)
        val biome = getBiomeForLevel(id)
        val isBonus = id > 100
        val localIdx = if (isBonus) (id - 101) else ((id - 1) % 20)
        val name = when (biome) {
            BiomeType.EMERALD_HIGHLANDS -> emeraldNames[localIdx]
            BiomeType.SUNSCORCH_WASTES -> wasteNames[localIdx]
            BiomeType.FROSTPEAK_CITADEL -> frostNames[localIdx]
            BiomeType.FUNGAL_CAVERN -> fungalNames[localIdx]
            BiomeType.OBSIDIAN_SANCTUM -> obsidianNames[localIdx]
            BiomeType.BONUS_ISLES -> bonusNames[localIdx]
        }

        val bossId = when (id) {
            10 -> "boss_elder_boar"
            20 -> "boss_treant"
            30 -> "boss_scorpion"
            40 -> "boss_sphinx"
            50 -> "boss_yeti"
            60 -> "boss_wyrm"
            70 -> "boss_matriarch"
            80 -> "boss_spore_lord"
            90 -> "boss_titan"
            100 -> "boss_archon"
            109 -> "boss_wyrm"
            110 -> "boss_archon"
            else -> null
        }

        val dualLane = when {
            isBonus -> id in listOf(101, 104, 105, 107, 109, 110)
            id <= 20 -> id >= 15
            id <= 40 -> id % 2 == 0 || id >= 28
            else -> id % 3 != 1
        }

        val lanes = buildLanes(id, dualLane, rng)
        val padCount = if (dualLane) 12 else 10 + (localIdx % 3)
        val buildPads = placeBuildPads(lanes, padCount, rng)
        val hazards = buildHazards(biome, lanes, id, rng)
        val props = buildDecorProps(lanes, buildPads, biome, rng)

        val waveCount = when {
            isBonus -> 10 + (localIdx / 2)
            id <= 10 -> 6 + (id / 3)
            id <= 40 -> 8 + ((id - 1) % 20) / 5
            id <= 80 -> 10 + ((id - 1) % 20) / 6
            else -> 12 + ((id - 1) % 20) / 5
        }

        val modifierLabel = when (id) {
            101 -> "Swarm Tide"
            102 -> "Armored Legion"
            103 -> "Stealth & Speed"
            104 -> "Sky Armada"
            105 -> "Dual Siege"
            106 -> "Frozen Gauntlet"
            107 -> "Plague Hive"
            108 -> "Tight Treasury"
            109 -> "Boss Parade"
            110 -> "Final Gauntlet"
            in 41..60 -> "Frost Drift"
            in 61..80 -> "Spore Mist"
            in 81..100 -> "Ember Vents"
            else -> null
        }

        val startingGold = when {
            id == 108 -> 260
            isBonus -> 520 + localIdx * 32
            else -> 250 + id * 4 + (if (bossId != null) 70 else 0) + (if (dualLane) 40 else 0)
        }

        val startingLives = if (id == 108 || id == 110) 15 else 20
        val waves = buildWaves(id, biome, waveCount, lanes.size, bossId, rng)

        return LevelDef(
            id = id,
            name = name,
            biome = biome,
            isBonus = isBonus,
            isBossLevel = bossId != null,
            bossId = bossId,
            startingGold = startingGold,
            startingLives = startingLives,
            lanes = lanes,
            buildPads = buildPads,
            hazards = hazards,
            props = props,
            waves = waves,
            modifierLabel = modifierLabel
        )
    }

    private fun buildLanes(id: Int, dualLane: Boolean, rng: Random): List<List<Vec2>> {
        val pattern = id % 5
        val main = when (pattern) {
            0 -> listOf(
                Vec2(-40f, 360f), Vec2(320f, 360f), Vec2(480f, 650f), Vec2(880f, 650f),
                Vec2(1020f, 340f), Vec2(1420f, 340f), Vec2(1560f, 620f), Vec2(1960f, 620f)
            )
            1 -> listOf(
                Vec2(-40f, 520f), Vec2(310f, 520f), Vec2(470f, 285f), Vec2(960f, 285f),
                Vec2(1140f, 700f), Vec2(1560f, 700f), Vec2(1690f, 470f), Vec2(1960f, 470f)
            )
            2 -> listOf(
                Vec2(-40f, 290f), Vec2(420f, 290f), Vec2(620f, 530f), Vec2(410f, 730f),
                Vec2(980f, 730f), Vec2(1160f, 380f), Vec2(1540f, 380f), Vec2(1690f, 560f), Vec2(1960f, 560f)
            )
            3 -> listOf(
                Vec2(-40f, 700f), Vec2(360f, 700f), Vec2(500f, 340f), Vec2(840f, 340f),
                Vec2(980f, 680f), Vec2(1380f, 680f), Vec2(1520f, 340f), Vec2(1960f, 340f)
            )
            else -> listOf(
                Vec2(-40f, 460f), Vec2(280f, 460f), Vec2(480f, 270f), Vec2(800f, 480f),
                Vec2(1060f, 710f), Vec2(1390f, 520f), Vec2(1630f, 310f), Vec2(1960f, 440f)
            )
        }.mapIndexed { idx, p ->
            if (idx == 0 || idx == 7 || idx == 8) p
            else Vec2(
                (p.x + rng.nextFloat() * 56f - 28f).coerceIn(220f, 1700f),
                (p.y + rng.nextFloat() * 52f - 26f).coerceIn(245f, 765f)
            )
        }

        if (!dualLane) return listOf(smoothPath(main))

        // Secondary lane merges smoothly with final choke near the bastion gate
        val merge = main.takeLast(3)
        val secondaryStartY = if (main.first().y > 500f) 290f else 710f
        val secondaryMidY = if (secondaryStartY > 500f) 710f else 310f
        val secondary = listOf(
            Vec2(-40f, secondaryStartY),
            Vec2(320f, secondaryStartY + rng.nextFloat() * 40f - 20f),
            Vec2(660f, secondaryMidY),
            Vec2(1040f, (secondaryMidY + merge.first().y) * 0.5f)
        ) + merge

        return listOf(smoothPath(main), smoothPath(secondary))
    }

    private fun smoothPath(points: List<Vec2>): List<Vec2> {
        val result = mutableListOf<Vec2>()
        for (i in 0 until points.lastIndex) {
            val p0 = points[(i - 1).coerceAtLeast(0)]
            val p1 = points[i]
            val p2 = points[i + 1]
            val p3 = points[(i + 2).coerceAtMost(points.lastIndex)]
            val steps = 8
            for (s in 0 until steps) {
                val t = s.toFloat() / steps
                result += catmullRom(p0, p1, p2, p3, t)
            }
        }
        result += points.last()
        return result
    }

    private fun catmullRom(p0: Vec2, p1: Vec2, p2: Vec2, p3: Vec2, t: Float): Vec2 {
        val t2 = t * t
        val t3 = t2 * t
        val x = 0.5f * ((2f * p1.x) + (-p0.x + p2.x) * t +
            (2f * p0.x - 5f * p1.x + 4f * p2.x - p3.x) * t2 +
            (-p0.x + 3f * p1.x - 3f * p2.x + p3.x) * t3)
        val y = 0.5f * ((2f * p1.y) + (-p0.y + p2.y) * t +
            (2f * p0.y - 5f * p1.y + 4f * p2.y - p3.y) * t2 +
            (-p0.y + 3f * p1.y - 3f * p2.y + p3.y) * t3)
        return Vec2(x, y)
    }

    private fun placeBuildPads(lanes: List<List<Vec2>>, targetCount: Int, rng: Random): List<Vec2> {
        val pads = mutableListOf<Vec2>()
        val candidates = mutableListOf<Vec2>()

        // Harvest tactical spots flanking path curves
        for (lane in lanes) {
            for (i in 5 until lane.size - 5 step 3) {
                val p = lane[i]
                val prev = lane[(i - 2).coerceAtLeast(0)]
                val next = lane[(i + 2).coerceAtMost(lane.lastIndex)]
                val dx = next.x - prev.x
                val dy = next.y - prev.y
                val len = hypot(dx, dy).coerceAtLeast(1f)
                val nx = -dy / len
                val ny = dx / len
                for (side in listOf(-1f, 1f)) {
                    val dist = 94f + rng.nextFloat() * 34f
                    val c = Vec2(p.x + nx * side * dist, p.y + ny * side * dist)
                    if (c.x in 175f..1740f && c.y in 205f..825f) {
                        candidates += c
                    }
                }
            }
        }
        candidates.shuffle(rng)

        for (c in candidates) {
            if (pads.size >= targetCount) break
            val farFromRoads = lanes.all { lane -> lane.all { it.distanceTo(c) > 74f } }
            val farFromPads = pads.all { it.distanceTo(c) > 130f }
            if (farFromRoads && farFromPads) {
                pads += c
            }
        }
        // Fallback grid fill if road curvature restricted candidates
        if (pads.size < 8) {
            for (gx in 260..1640 step 190) {
                for (gy in 240..790 step 145) {
                    if (pads.size >= targetCount) break
                    val c = Vec2(gx.toFloat(), gy.toFloat())
                    val farFromRoads = lanes.all { lane -> lane.all { it.distanceTo(c) > 72f } }
                    val farFromPads = pads.all { it.distanceTo(c) > 125f }
                    if (farFromRoads && farFromPads) pads += c
                }
            }
        }
        return pads
    }

    private fun buildHazards(biome: BiomeType, lanes: List<List<Vec2>>, id: Int, rng: Random): List<HazardZone> {
        val type = when {
            id == 106 -> HazardType.FROST_DRIFT
            biome == BiomeType.FROSTPEAK_CITADEL -> HazardType.FROST_DRIFT
            biome == BiomeType.FUNGAL_CAVERN -> HazardType.SPORE_MIST
            biome == BiomeType.OBSIDIAN_SANCTUM -> HazardType.EMBER_VENT
            else -> HazardType.NONE
        }
        if (type == HazardType.NONE) return emptyList()
        val count = if (biome == BiomeType.OBSIDIAN_SANCTUM) 2 else 1 + (id % 2)
        val lane = lanes.first()
        return (0 until count).map { idx ->
            val ptIdx = ((idx + 1) * lane.size / (count + 1)).coerceIn(6, lane.lastIndex - 6)
            val base = lane[ptIdx]
            HazardZone(
                center = Vec2(base.x + rng.nextFloat() * 30f - 15f, base.y + rng.nextFloat() * 30f - 15f),
                radius = 78f + rng.nextFloat() * 24f,
                type = type
            )
        }
    }

    private fun buildDecorProps(
        lanes: List<List<Vec2>>,
        pads: List<Vec2>,
        biome: BiomeType,
        rng: Random
    ): List<DecorProp> {
        val props = mutableListOf<DecorProp>()
        var attempts = 0
        while (props.size < 34 && attempts < 220) {
            attempts++
            val p = Vec2(
                60f + rng.nextFloat() * (LOGICAL_WIDTH - 120f),
                90f + rng.nextFloat() * (LOGICAL_HEIGHT - 170f)
            )
            val clearRoad = lanes.all { lane -> lane.all { it.distanceTo(p) > 78f } }
            val clearPads = pads.all { it.distanceTo(p) > 78f }
            val clearProps = props.all { it.position.distanceTo(p) > 68f }
            if (clearRoad && clearPads && clearProps) {
                val kind = when {
                    rng.nextFloat() < 0.6f -> 0
                    rng.nextFloat() < 0.85f -> 1
                    else -> 2
                }
                val scale = 0.72f + rng.nextFloat() * 0.68f + if (biome == BiomeType.FUNGAL_CAVERN) 0.1f else 0f
                props += DecorProp(p, scale, kind, rng.nextFloat())
            }
        }
        return props
    }

    private fun buildWaves(
        id: Int,
        biome: BiomeType,
        waveCount: Int,
        laneCount: Int,
        bossId: String?,
        rng: Random
    ): List<WaveDef> {
        val pool: List<String> = when (id) {
            101 -> listOf("goblin_scout", "scarab_swarm", "sporeling", "ember_imp")
            102 -> listOf("orc_brute", "frost_reaver", "glacial_knight", "magma_golem")
            103 -> listOf("dire_wolf", "sand_stalker", "veil_creeper", "hex_archon")
            104 -> listOf("sky_harpy", "ice_wisp", "glow_moth", "ash_drake")
            else -> when (biome) {
                BiomeType.EMERALD_HIGHLANDS -> listOf("goblin_scout", "brigand", "dire_wolf", "orc_brute", "forest_shaman", "slime_giant")
                BiomeType.SUNSCORCH_WASTES -> listOf("dune_raider", "sand_stalker", "sky_harpy", "scarab_swarm", "sun_acolyte", "orc_brute")
                BiomeType.FROSTPEAK_CITADEL -> listOf("frost_reaver", "ice_wisp", "snow_troll", "cryo_saboteur", "glacial_knight", "sand_stalker")
                BiomeType.FUNGAL_CAVERN -> listOf("sporeling", "myco_healer", "glow_moth", "puff_hulk", "veil_creeper", "frost_reaver")
                BiomeType.OBSIDIAN_SANCTUM -> listOf("ember_imp", "magma_golem", "ash_drake", "hex_archon", "glacial_knight", "puff_hulk")
                BiomeType.BONUS_ISLES -> listOf("scarab_swarm", "sand_stalker", "ash_drake", "magma_golem", "myco_healer", "hex_archon")
            }
        }

        val spawnDecay = (0.98f - (id.coerceAtMost(100) * 0.0042f)).coerceAtLeast(0.45f)
        return (1..waveCount).map { w ->
            val progress = w.toFloat() / waveCount.toFloat()
            val groups = mutableListOf<WaveGroup>()
            val numGroups = if (w <= 2) 1 else (1 + (w / 3).coerceAtMost(2) + (if (laneCount > 1) 1 else 0)).coerceAtMost(4)

            for (g in 0 until numGroups) {
                val unlockTier = ((progress * pool.size) + 0.65f).toInt().coerceIn(1, pool.size)
                val enemyId = pool[rng.nextInt(unlockTier)]
                val baseDef = EnemyCatalog.get(enemyId)
                val isSwarm = EnemyTrait.SWARM in baseDef.traits
                val rawCount = (if (isSwarm) 8 else 4) + (w * 0.7f).roundToInt() + (if (id > 100) 3 else 0)
                val count = (rawCount / if (numGroups > 2) 1.6f else 1f).roundToInt().coerceAtLeast(2)
                val interval = (if (isSwarm) 0.55f else 1.05f) * spawnDecay
                groups += WaveGroup(
                    enemyId = enemyId,
                    laneIndex = if (laneCount > 1) g % laneCount else 0,
                    count = count,
                    interval = interval.coerceAtLeast(0.28f),
                    startDelay = g * 2.1f
                )
            }

            // Multi-boss gauntlet in late Obsidian & Boss Parade Trial IX
            if (id == 109 && w == waveCount / 2) {
                groups += WaveGroup("boss_elder_boar", 0, 1, 1f, 1.5f)
                groups += WaveGroup("boss_scorpion", (laneCount - 1).coerceAtLeast(0), 1, 1f, 3.5f)
            }
            if (id in 91..99 && w == waveCount) {
                groups += WaveGroup(if (id % 2 == 0) "boss_titan" else "boss_yeti", 0, 1, 1f, 1.2f)
            }
            if (bossId != null && w == waveCount) {
                groups += WaveGroup(bossId, 0, 1, 1f, 1.8f)
                if (id == 100 || id == 110) {
                    groups += WaveGroup("boss_titan", (laneCount - 1).coerceAtLeast(0), 1, 1f, 5.5f)
                }
            }

            val bonusGold = 18 + (id * 0.45f).roundToInt() + w * 4
            val prep = if (w == 1) 14f else 12f
            WaveDef(waveNumber = w, groups = groups, bonusGold = bonusGold, prepSeconds = prep)
        }
    }

    // Small helper to keep sine wave variance deterministic if needed later
    @Suppress("unused")
    private fun orbitAngle(idx: Int, total: Int): Float = ((2.0 * PI * idx) / total.coerceAtLeast(1)).toFloat()
        .let { cos(it) + sin(it) }
}
