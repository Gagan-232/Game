package com.example.game.engine

import androidx.compose.ui.graphics.Color
import com.example.game.model.DamageType
import com.example.game.model.EnemyCatalog
import com.example.game.model.EnemyDef
import com.example.game.model.EnemyTrait
import com.example.game.model.GlobalSkillBonuses
import com.example.game.model.HazardType
import com.example.game.model.HeroDef
import com.example.game.model.LOGICAL_HEIGHT
import com.example.game.model.LOGICAL_WIDTH
import com.example.game.model.LevelDef
import com.example.game.model.LevelGenerator
import com.example.game.model.SpellType
import com.example.game.model.TargetPriority
import com.example.game.model.TowerCatalog
import com.example.game.model.TowerType
import com.example.game.model.Vec2
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private class PendingSpawn(
    val enemyId: String,
    val laneIndex: Int,
    var timeUntilSpawn: Float
)

/**
 * Fixed-timestep 2D Tower Defense engine using pre-allocated entity pools for locked 60 FPS.
 */
class BattleEngine(
    val level: LevelDef,
    heroDef: HeroDef,
    val bonuses: GlobalSkillBonuses,
    private val audio: AudioHapticsEngine,
    var showDamageNumbers: Boolean = true
) {
    // Pre-allocated zero-allocation pools
    val enemyPool = Array(180) { PooledEnemy() }
    val projectilePool = Array(140) { PooledProjectile() }
    val particlePool = Array(260) { PooledParticle() }
    val damagePool = Array(90) { PooledDamageNumber() }

    val lightningArcs = mutableListOf<LightningArc>()
    val towers = mutableListOf<TowerInstance>()
    val guards = mutableListOf<GuardUnit>()
    val laneLUTs: List<SplineLUT> = level.lanes.map { SplineLUT(it) }

    val hero: HeroInstance = run {
        val anchor = laneLUTs.first().sampleAt(laneLUTs.first().totalLength * 0.62f)
        HeroInstance(heroDef, anchor.x, anchor.y).also {
            it.maxHp = heroDef.baseHp * bonuses.heroPowerMult
            it.hp = it.maxHp
            it.attack = heroDef.baseAttack * bonuses.heroPowerMult
        }
    }

    // Core simulation state
    var phase: BattlePhase = BattlePhase.PLAYING
    var gold: Int = level.startingGold + bonuses.startingGoldBonus
    var lives: Int = level.startingLives
    var currentWaveIndex: Int = -1 // -1 means waiting for Wave 1
    var nextWaveTimer: Float = level.waves.firstOrNull()?.prepSeconds ?: 10f
    var gameSpeed: Int = 1
    var score: Int = 0
    var kills: Int = 0
    var elapsedTime: Float = 0f
    var shakeTimer: Float = 0f
    var shakeStrength: Float = 0f
    var freezeGlobalTimer: Float = 0f
    var bossBannerText: String? = null
    var bossBannerTimer: Float = 0f

    var selectedPadIndex: Int? = null
    var inputMode: InputMode = InputMode.NONE
    var secondWindUsed: Boolean = false
    private var nextUid = 1
    private val hpScale: Float = LevelGenerator.hpScaleForLevel(level.id)
    private val pendingSpawns = mutableListOf<PendingSpawn>()

    private val spellCooldowns = mutableMapOf(
        SpellType.METEOR to 0f,
        SpellType.REINFORCEMENTS to 0f,
        SpellType.TIME_FREEZE to 0f
    )
    private val spellMaxCooldowns = SpellType.entries.associateWith {
        it.cooldown * bonuses.spellCooldownMult
    }

    private val _hudState = MutableStateFlow(buildHudSnapshot())
    val hudState: StateFlow<BattleHudSnapshot> = _hudState.asStateFlow()

    private var hudAccum = 0f
    var onVictoryCallback: ((stars: Int, score: Int, livesLeft: Int) -> Unit)? = null

    fun step(rawDt: Float) {
        val clamped = rawDt.coerceIn(0f, 0.05f)
        if (phase != BattlePhase.PLAYING) {
            updateEffectsOnly(clamped)
            return
        }

        val dt = clamped * gameSpeed
        elapsedTime += dt

        if (shakeTimer > 0f) shakeTimer = (shakeTimer - clamped).coerceAtLeast(0f)
        if (bossBannerTimer > 0f) {
            bossBannerTimer -= clamped
            if (bossBannerTimer <= 0f) bossBannerText = null
        }
        if (freezeGlobalTimer > 0f) freezeGlobalTimer = (freezeGlobalTimer - dt).coerceAtLeast(0f)

        // Cooldowns
        for (spell in SpellType.entries) {
            val c = spellCooldowns[spell] ?: 0f
            if (c > 0f) spellCooldowns[spell] = (c - dt).coerceAtLeast(0f)
        }

        updateWaves(dt)
        updateEnemies(dt)
        updateGuards(dt)
        updateHero(dt)
        updateTowers(dt)
        updateProjectiles(dt)
        updateParticlesAndNumbers(clamped)
        updateLightning(clamped)
        checkVictoryOrDefeat()

        hudAccum += clamped
        if (hudAccum >= 0.08f) {
            hudAccum = 0f
            _hudState.value = buildHudSnapshot()
        }
    }

    private fun updateEffectsOnly(dt: Float) {
        if (shakeTimer > 0f) shakeTimer = (shakeTimer - dt).coerceAtLeast(0f)
        updateParticlesAndNumbers(dt)
        updateLightning(dt)
    }

    fun callNextWaveEarly() {
        if (phase != BattlePhase.PLAYING) return
        if (currentWaveIndex >= level.waves.lastIndex) return
        val bonus = computeEarlyBonus()
        if (bonus > 0) {
            gold += bonus
            val entrance = laneLUTs.first().sampleAt(60f)
            spawnFloatingText(entrance.x + 30f, entrance.y - 30f, "+${bonus}g", Color(0xFFF2C94C), true)
            audio.playSfx(SfxType.GOLD)
        }
        startNextWave()
        _hudState.value = buildHudSnapshot()
    }

    private fun computeEarlyBonus(): Int {
        if (currentWaveIndex >= level.waves.lastIndex) return 0
        if (nextWaveTimer <= 0.5f) return 0
        val wave = level.waves[currentWaveIndex + 1]
        return ((nextWaveTimer / wave.prepSeconds) * (wave.bonusGold + 18)).roundToInt().coerceAtLeast(5)
    }

    private fun startNextWave() {
        if (currentWaveIndex >= level.waves.lastIndex) return
        currentWaveIndex++
        val wave = level.waves[currentWaveIndex]
        for (g in wave.groups) {
            for (i in 0 until g.count) {
                pendingSpawns += PendingSpawn(
                    enemyId = g.enemyId,
                    laneIndex = g.laneIndex.coerceIn(0, laneLUTs.lastIndex),
                    timeUntilSpawn = g.startDelay + i * g.interval
                )
            }
        }
        val hasBoss = wave.groups.any { EnemyCatalog.get(it.enemyId).isBoss }
        if (hasBoss) {
            val bossDef = wave.groups.map { EnemyCatalog.get(it.enemyId) }.first { it.isBoss }
            bossBannerText = bossDef.bossTitle ?: bossDef.name
            bossBannerTimer = 3.6f
            triggerShake(0.45f, 14f)
            audio.playSfx(SfxType.BOSS_ROAR)
            audio.vibrateHeavy()
        } else {
            audio.playSfx(SfxType.WAVE_HORN)
            audio.vibrateLight()
        }
        nextWaveTimer = if (currentWaveIndex < level.waves.lastIndex) {
            level.waves[currentWaveIndex + 1].prepSeconds
        } else {
            0f
        }
    }

    private fun updateWaves(dt: Float) {
        // Spawn pending enemies
        val it = pendingSpawns.iterator()
        while (it.hasNext()) {
            val s = it.next()
            s.timeUntilSpawn -= dt
            if (s.timeUntilSpawn <= 0f) {
                spawnEnemy(s.enemyId, s.laneIndex, 0f)
                it.remove()
            }
        }

        // Countdown to next wave once current spawns are out (or steady pressure)
        if (currentWaveIndex < level.waves.lastIndex) {
            if (currentWaveIndex == -1 || pendingSpawns.isEmpty() || activeEnemyCount() <= 2) {
                nextWaveTimer -= dt
                if (nextWaveTimer <= 0f) {
                    if (currentWaveIndex >= 0) {
                        val clearGold = level.waves[currentWaveIndex].bonusGold
                        gold += clearGold
                    }
                    startNextWave()
                }
            }
        }
    }

    private fun activeEnemyCount(): Int {
        var c = 0
        for (e in enemyPool) if (e.active) c++
        return c
    }

    private fun spawnEnemy(enemyId: String, laneIndex: Int, startDist: Float): PooledEnemy? {
        val slot = enemyPool.firstOrNull { !it.active } ?: return null
        val def = EnemyCatalog.get(enemyId)
        val lane = laneLUTs[laneIndex.coerceIn(0, laneLUTs.lastIndex)]
        val pos = lane.sampleAt(startDist)
        val waveMult = if (currentWaveIndex >= 0) 1f + currentWaveIndex * 0.08f else 1f
        val hp = def.baseHp * hpScale * waveMult

        slot.active = true
        slot.uid = nextUid++
        slot.def = def
        slot.laneIndex = laneIndex.coerceIn(0, laneLUTs.lastIndex)
        slot.pathDist = startDist
        slot.x = pos.x
        slot.y = pos.y
        slot.maxHp = hp
        slot.hp = hp
        slot.maxShield = if (def.shieldRatio > 0f) hp * def.shieldRatio else 0f
        slot.shield = slot.maxShield
        slot.armor = def.armor
        slot.magicResist = def.magicResist
        slot.baseSpeed = def.speed
        slot.slowFactor = 0f
        slot.slowTimer = 0f
        slot.stunTimer = 0f
        slot.poisonDps = 0f
        slot.poisonTimer = 0f
        slot.armorShred = 0f
        slot.shredTimer = 0f
        slot.hitFlashTimer = 0f
        slot.spawnScaleTimer = 0.25f
        slot.revealedTimer = 0f
        slot.phaseTime = 0f
        slot.blockedById = -1
        slot.healCooldown = 1.5f
        slot.disableCooldown = 4.5f
        slot.bossPhase = 0
        slot.walkAnim = Random.nextFloat() * 6.28f
        slot.goldBonusMult = 1f
        return slot
    }

    private fun updateEnemies(dt: Float) {
        for (e in enemyPool) {
            if (!e.active) continue
            e.phaseTime += dt
            if (e.hitFlashTimer > 0f) e.hitFlashTimer -= dt
            if (e.spawnScaleTimer > 0f) e.spawnScaleTimer -= dt
            if (e.revealedTimer > 0f) e.revealedTimer -= dt
            if (e.slowTimer > 0f) {
                e.slowTimer -= dt
                if (e.slowTimer <= 0f) e.slowFactor = 0f
            }
            if (e.shredTimer > 0f) {
                e.shredTimer -= dt
                if (e.shredTimer <= 0f) e.armorShred = 0f
            }
            if (e.stunTimer > 0f) e.stunTimer -= dt

            // Poison tick
            if (e.poisonTimer > 0f) {
                e.poisonTimer -= dt
                damageEnemy(e, e.poisonDps * dt, DamageType.PURE, 1f, 0f, false, showNumber = false)
                if (!e.active) continue
            }

            // Regeneration trait
            if (EnemyTrait.REGEN in e.def.traits && e.hp < e.maxHp) {
                e.hp = (e.hp + e.maxHp * 0.018f * dt).coerceAtMost(e.maxHp)
            }

            // Healer aura trait
            if (EnemyTrait.HEALER in e.def.traits && e.def.healPerSec > 0f) {
                e.healCooldown -= dt
                if (e.healCooldown <= 0f) {
                    e.healCooldown = 1.4f
                    spawnRingParticle(e.x, e.y, 130f, Color(0xFF7AF0B0))
                    for (ally in enemyPool) {
                        if (!ally.active) continue
                        if (hypot(ally.x - e.x, ally.y - e.y) <= 135f) {
                            ally.hp = (ally.hp + e.def.healPerSec).coerceAtMost(ally.maxHp)
                        }
                    }
                }
            }

            // Disabler pulse trait
            if (EnemyTrait.DISABLER in e.def.traits) {
                e.disableCooldown -= dt
                if (e.disableCooldown <= 0f) {
                    e.disableCooldown = if (e.def.isBoss) 7.5f else 6.0f
                    val victim = towers.filter { it.disabledTimer <= 0f }
                        .minByOrNull { hypot(it.x - e.x, it.y - e.y) }
                    if (victim != null && hypot(victim.x - e.x, victim.y - e.y) <= 270f) {
                        victim.disabledTimer = 2.4f
                        lightningArcs += LightningArc(e.x, e.y, victim.x, victim.y, Color(0xFFFF66A8), 0.35f)
                        spawnRingParticle(victim.x, victim.y, 52f, Color(0xFFFF66A8))
                    }
                }
            }

            // Biome hazard interaction
            var hazardSlow = 0f
            for (hz in level.hazards) {
                if (hypot(e.x - hz.center.x, e.y - hz.center.y) <= hz.radius) {
                    when (hz.type) {
                        HazardType.FROST_DRIFT -> hazardSlow = maxOf(hazardSlow, 0.24f)
                        HazardType.SPORE_MIST -> if (EnemyTrait.FLYING !in e.def.traits) {
                            e.hp = (e.hp + e.maxHp * 0.008f * dt).coerceAtMost(e.maxHp)
                        }
                        HazardType.EMBER_VENT -> if (e.def.isBoss.not()) {
                            e.baseSpeed = e.def.speed * 1.12f
                        }
                        HazardType.NONE -> Unit
                    }
                }
            }

            // Move along spline if not stunned, frozen, or blocked
            val globalFreeze = freezeGlobalTimer > 0f
            val isBlocked = e.blockedById != -1 && isBlockerStillAlive(e.blockedById)
            if (!isBlocked) e.blockedById = -1

            if (e.stunTimer <= 0f && !globalFreeze && !isBlocked) {
                val slow = maxOf(e.slowFactor, hazardSlow).coerceAtMost(0.75f)
                val speed = e.baseSpeed * (1f - slow)
                e.pathDist += speed * dt
                e.walkAnim += dt * (4f + speed * 0.05f)
                val lane = laneLUTs[e.laneIndex]
                if (e.pathDist >= lane.totalLength) {
                    lives = (lives - e.def.livesCost).coerceAtLeast(0)
                    e.active = false
                    triggerShake(0.28f, 10f)
                    audio.playSfx(SfxType.LEAK)
                    audio.vibrateMedium()
                } else {
                    val p = lane.sampleAt(e.pathDist)
                    e.x = p.x
                    e.y = p.y
                }
            }
        }
    }

    private fun isBlockerStillAlive(blockerId: Int): Boolean {
        if (blockerId == -100) return hero.isAlive
        val g = guards.firstOrNull { it.uid == blockerId }
        return g != null && g.respawnTimer <= 0f
    }

    private fun damageEnemy(
        e: PooledEnemy,
        rawDamage: Float,
        damageType: DamageType,
        armorPierce: Float,
        goldBonusRatio: Float,
        fromHero: Boolean,
        showNumber: Boolean = true
    ) {
        if (!e.active) return
        val effArmor = (e.armor - e.armorShred).coerceAtLeast(0f) * (1f - armorPierce)
        val effMr = (e.magicResist - e.armorShred * 0.5f).coerceAtLeast(0f) * (1f - armorPierce * 0.5f)
        val mult = when (damageType) {
            DamageType.PHYSICAL -> 1f - effArmor.coerceIn(0f, 0.85f)
            DamageType.MAGIC -> 1f - effMr.coerceIn(0f, 0.85f)
            DamageType.PURE -> 1f
        }
        val finalDmg = (rawDamage * mult).coerceAtLeast(1f)
        e.hitFlashTimer = 0.08f
        e.revealedTimer = maxOf(e.revealedTimer, 1.5f)
        if (goldBonusRatio > 0f) e.goldBonusMult = maxOf(e.goldBonusMult, 1f + goldBonusRatio)

        var rem = finalDmg
        if (e.shield > 0f) {
            val absorbed = minOf(e.shield, rem)
            e.shield -= absorbed
            rem -= absorbed
        }
        e.hp -= rem

        if (showNumber && showDamageNumbers && finalDmg >= 6f) {
            val col = when (damageType) {
                DamageType.PHYSICAL -> Color(0xFFFFF4DC)
                DamageType.MAGIC -> Color(0xFF8CD2FF)
                DamageType.PURE -> Color(0xFFFFD15C)
            }
            spawnFloatingText(
                e.x + (Random.nextFloat() * 18f - 9f),
                e.y - e.def.radius - 10f,
                finalDmg.roundToInt().toString(),
                col,
                isCrit = finalDmg >= 110f
            )
        }

        // Boss multi-phase thresholds at 66% and 33% HP
        if (e.def.isBoss && e.hp > 0f) {
            val ratio = e.hp / e.maxHp
            if (e.bossPhase == 0 && ratio <= 0.66f) {
                e.bossPhase = 1
                triggerBossPhase(e)
            } else if (e.bossPhase == 1 && ratio <= 0.33f) {
                e.bossPhase = 2
                triggerBossPhase(e)
            }
        }

        if (e.hp <= 0f) {
            killEnemy(e, fromHero)
        }
    }

    private fun triggerBossPhase(boss: PooledEnemy) {
        triggerShake(0.38f, 13f)
        audio.playSfx(SfxType.BOSS_ROAR)
        audio.vibrateHeavy()
        bossBannerText = "${boss.def.name} — Phase ${boss.bossPhase + 1}!"
        bossBannerTimer = 2.4f
        boss.shield = maxOf(boss.shield, boss.maxHp * 0.16f)
        boss.maxShield = maxOf(boss.maxShield, boss.shield)
        spawnRingParticle(boss.x, boss.y, 140f, boss.def.accentColor)
        val summonId = boss.def.bossPhaseSummonId
        if (summonId != null) {
            for (i in 0 until 3) {
                val child = spawnEnemy(summonId, boss.laneIndex, (boss.pathDist - 35f + i * 28f).coerceAtLeast(0f))
                child?.spawnScaleTimer = 0.35f
            }
        }
    }

    private fun killEnemy(e: PooledEnemy, fromHero: Boolean) {
        e.active = false
        kills++
        val bounty = (e.def.goldBounty * e.goldBonusMult).roundToInt()
        gold += bounty
        score += bounty * 10 + if (e.def.isBoss) 2500 else 0

        if (bounty >= 10) {
            spawnFloatingText(e.x, e.y - 18f, "+${bounty}g", Color(0xFFF5CA4C), e.def.isBoss)
        }
        spawnBurst(e.x, e.y, e.def.bodyColor, if (e.def.isBoss) 26 else 9)

        // Hero XP gain from nearby kills
        val heroDist = hypot(hero.x - e.x, hero.y - e.y)
        if (fromHero || heroDist <= 340f) {
            grantHeroXp(if (e.def.isBoss) 180 else 18)
        }

        // Splitter trait spawns minions at death location
        if (EnemyTrait.SPLITTER in e.def.traits && e.def.splitChildId != null) {
            for (i in 0 until e.def.splitCount) {
                spawnEnemy(
                    e.def.splitChildId!!,
                    e.laneIndex,
                    (e.pathDist + (i - 1) * 18f).coerceAtLeast(0f)
                )
            }
        }
    }

    private fun grantHeroXp(amount: Int) {
        if (hero.level >= 10) return
        hero.xp += (amount * bonuses.heroPowerMult).roundToInt()
        while (hero.xp >= hero.xpToNext && hero.level < 10) {
            hero.xp -= hero.xpToNext
            hero.level++
            hero.xpToNext = (hero.xpToNext * 1.35f).roundToInt()
            hero.maxHp *= 1.14f
            hero.hp = hero.maxHp
            hero.attack *= 1.15f
            spawnRingParticle(hero.x, hero.y, 75f, Color(0xFFFFD864))
            spawnFloatingText(hero.x, hero.y - 42f, "LVL ${hero.level}!", Color(0xFFFFE07A), true)
            audio.playSfx(SfxType.UPGRADE)
        }
    }

    private fun updateGuards(dt: Float) {
        val iter = guards.iterator()
        while (iter.hasNext()) {
            val g = iter.next()
            if (g.isReinforcement) {
                g.lifeTimer -= dt
                if (g.lifeTimer <= 0f) {
                    iter.remove()
                    continue
                }
            }
            if (g.hitFlash > 0f) g.hitFlash -= dt
            if (g.respawnTimer > 0f) {
                g.respawnTimer -= dt
                if (g.respawnTimer <= 0f) {
                    g.hp = g.maxHp
                    g.x = g.homeX
                    g.y = g.homeY
                }
                continue
            }

            if (g.attackCooldown > 0f) g.attackCooldown -= dt
            val target = findGroundEnemyNear(g.homeX, g.homeY, 115f, g.uid)
            if (target != null) {
                target.blockedById = g.uid
                target.revealedTimer = maxOf(target.revealedTimer, 1.2f)
                moveTowards(g, target.x - 18f, target.y, 190f * dt)
                if (g.attackCooldown <= 0f) {
                    g.attackCooldown = 1.0f
                    damageEnemy(target, g.attack, DamageType.PHYSICAL, 0.1f, 0f, false, false)
                    g.hp -= (target.def.livesCost * 14f + 8f)
                    g.hitFlash = 0.08f
                    if (g.hp <= 0f) {
                        target.blockedById = -1
                        if (g.isReinforcement) {
                            iter.remove()
                        } else {
                            g.respawnTimer = 8f
                        }
                    }
                }
            } else {
                moveTowards(g, g.homeX, g.homeY, 160f * dt)
                g.hp = (g.hp + g.maxHp * 0.05f * dt).coerceAtMost(g.maxHp)
            }
        }
    }

    private fun moveTowards(g: GuardUnit, tx: Float, ty: Float, stepDist: Float) {
        val dx = tx - g.x
        val dy = ty - g.y
        val d = hypot(dx, dy)
        if (d > 2f) {
            val s = minOf(stepDist, d)
            g.x += (dx / d) * s
            g.y += (dy / d) * s
        }
    }

    private fun updateHero(dt: Float) {
        hero.animTime += dt
        if (hero.hitFlash > 0f) hero.hitFlash -= dt
        if (hero.abilityCooldown > 0f) hero.abilityCooldown = (hero.abilityCooldown - dt).coerceAtLeast(0f)

        if (!hero.isAlive) {
            hero.respawnTimer = (hero.respawnTimer - dt).coerceAtLeast(0f)
            if (hero.respawnTimer <= 0f) {
                hero.hp = hero.maxHp
                spawnRingParticle(hero.x, hero.y, 68f, hero.def.accentColor)
            }
            return
        }

        val dx = hero.targetX - hero.x
        val dy = hero.targetY - hero.y
        val dist = hypot(dx, dy)
        if (dist > 6f) {
            val move = minOf(hero.def.speed * dt, dist)
            hero.x += (dx / dist) * move
            hero.y += (dy / dist) * move
        } else {
            hero.hp = (hero.hp + hero.maxHp * 0.045f * dt).coerceAtMost(hero.maxHp)
        }

        if (hero.attackCooldown > 0f) hero.attackCooldown -= dt
        val target = findHeroTarget()
        if (target != null) {
            target.revealedTimer = maxOf(target.revealedTimer, 1.5f)
            if (!hero.def.isRanged && EnemyTrait.FLYING !in target.def.traits) {
                target.blockedById = -100
            }
            if (hero.attackCooldown <= 0f) {
                hero.attackCooldown = 1f / hero.def.attackRate
                if (hero.def.isRanged) {
                    spawnProjectile(
                        kind = if (hero.def.id == "kaelen") TowerType.ARCANE else TowerType.ARROW,
                        sx = hero.x, sy = hero.y - 12f,
                        target = target,
                        damage = hero.attack,
                        damageType = if (hero.def.id == "kaelen") DamageType.MAGIC else DamageType.PHYSICAL,
                        splash = if (hero.def.id == "kaelen") 52f else 0f,
                        color = hero.def.accentColor,
                        fromHero = true
                    )
                } else {
                    damageEnemy(target, hero.attack, DamageType.PHYSICAL, 0.2f, 0f, true)
                    spawnBurst(target.x, target.y, hero.def.accentColor, 4)
                    val incoming = (target.def.livesCost * 16f + 10f) * (1f - hero.def.armor)
                    hero.hp -= incoming
                    hero.hitFlash = 0.09f
                    if (hero.hp <= 0f) {
                        hero.respawnTimer = hero.def.respawnSeconds
                        target.blockedById = -1
                        spawnFloatingText(hero.x, hero.y - 30f, "KO!", Color(0xFFFF6666), true)
                    }
                }
            }
        }
    }

    private fun findHeroTarget(): PooledEnemy? {
        var best: PooledEnemy? = null
        var bestDist = hero.def.range
        for (e in enemyPool) {
            if (!e.active) continue
            if (!hero.def.isRanged && EnemyTrait.FLYING in e.def.traits) continue
            val d = hypot(e.x - hero.x, e.y - hero.y)
            if (d <= bestDist) {
                bestDist = d
                best = e
            }
        }
        return best
    }

    fun triggerHeroAbility() {
        if (phase != BattlePhase.PLAYING || !hero.isAlive || hero.abilityCooldown > 0f) return
        hero.abilityCooldown = hero.def.abilityCooldown * bonuses.spellCooldownMult
        audio.playSfx(SfxType.HERO_SKILL)
        audio.vibrateMedium()

        when (hero.def.id) {
            "aldric" -> {
                triggerShake(0.28f, 10f)
                spawnRingParticle(hero.x, hero.y, 175f, Color(0xFFE8B44A))
                for (e in enemyPool) {
                    if (!e.active || EnemyTrait.FLYING in e.def.traits) continue
                    if (hypot(e.x - hero.x, e.y - hero.y) <= 175f) {
                        e.stunTimer = maxOf(e.stunTimer, 2.2f * bonuses.slowDurationMult)
                        damageEnemy(e, hero.attack * 3.1f, DamageType.PHYSICAL, 0.3f, 0f, true)
                    }
                }
            }
            "lyra" -> {
                val lead = enemyPool.filter { it.active }.maxByOrNull { it.pathDist } ?: return
                spawnRingParticle(lead.x, lead.y, 150f, Color(0xFF7DE07A))
                for (e in enemyPool) {
                    if (!e.active) continue
                    if (hypot(e.x - lead.x, e.y - lead.y) <= 155f) {
                        damageEnemy(e, hero.attack * 2.8f, DamageType.PHYSICAL, 0.4f, 0f, true)
                    }
                }
                for (i in 0 until 8) {
                    spawnBurst(
                        lead.x + Random.nextFloat() * 110f - 55f,
                        lead.y + Random.nextFloat() * 110f - 55f,
                        Color(0xFFA8F296), 3
                    )
                }
            }
            else -> {
                val lead = enemyPool.filter { it.active }.maxByOrNull { it.pathDist } ?: return
                triggerShake(0.25f, 8f)
                spawnRingParticle(lead.x, lead.y, 185f, Color(0xFF5FB8FF))
                for (e in enemyPool) {
                    if (!e.active) continue
                    if (hypot(e.x - lead.x, e.y - lead.y) <= 185f) {
                        e.armorShred = maxOf(e.armorShred, 0.35f)
                        e.shredTimer = 5f
                        damageEnemy(e, hero.attack * 3.6f, DamageType.PURE, 1f, 0f, true)
                    }
                }
            }
        }
        _hudState.value = buildHudSnapshot()
    }

    private fun updateTowers(dt: Float) {
        recomputeAuras()
        for (t in towers) {
            if (t.recoil > 0f) t.recoil = (t.recoil - dt * 5f).coerceAtLeast(0f)
            if (t.spawnPop > 0f) t.spawnPop = (t.spawnPop - dt * 4f).coerceAtLeast(0f)
            if (t.disabledTimer > 0f) {
                t.disabledTimer = (t.disabledTimer - dt).coerceAtLeast(0f)
                continue
            }
            if (t.cooldown > 0f) t.cooldown -= dt
            if (t.cooldown > 0f) continue

            val stats = TowerCatalog.resolve(t.type, t.tier, t.branch)
            val spec = stats.spec
            val canReveal = spec.revealStealth || t.auraReveal
            val targets = selectTargets(t, spec.range, spec.antiAir, canReveal, spec.multiShot)
            if (targets.isEmpty()) continue

            val dmgMult = (1f + t.auraDamageBonus) * when (stats.damageType) {
                DamageType.PHYSICAL -> bonuses.physicalDamageMult
                DamageType.MAGIC, DamageType.PURE -> bonuses.magicDamageMult
            }
            val dmg = spec.damage * dmgMult
            val rate = spec.fireRate * (1f + t.auraRateBonus)
            t.cooldown = 1f / rate
            t.recoil = 1f

            val lead = targets.first()
            t.angle = atan2(lead.y - t.y, lead.x - t.x)

            if (t.type == TowerType.STORM) {
                fireChainLightning(t, lead, dmg, stats.damageType, spec.chainCount, spec.stunDuration, spec.armorShred, spec.armorPierce, t.auraGoldBonus + spec.goldBonusPerKill)
                audio.playSfx(SfxType.STORM)
            } else {
                for (enemy in targets) {
                    spawnProjectile(
                        kind = t.type,
                        sx = t.x,
                        sy = t.y - 26f,
                        target = enemy,
                        damage = dmg,
                        damageType = stats.damageType,
                        splash = spec.splashRadius * bonuses.splashRadiusMult,
                        slowFactor = spec.slowFactor,
                        slowDuration = spec.slowDuration * bonuses.slowDurationMult,
                        stunDuration = spec.stunDuration * bonuses.slowDurationMult,
                        poisonDps = spec.poisonDps * dmgMult,
                        poisonDuration = spec.poisonDuration,
                        armorShred = spec.armorShred,
                        armorPierce = spec.armorPierce,
                        goldBonusRatio = t.auraGoldBonus + spec.goldBonusPerKill,
                        revealStealth = canReveal,
                        color = t.type.accent,
                        fromHero = false
                    )
                }
                when (t.type) {
                    TowerType.ARROW, TowerType.GARRISON -> audio.playSfx(SfxType.ARROW)
                    TowerType.MORTAR -> audio.playSfx(SfxType.MORTAR)
                    TowerType.ARCANE, TowerType.BEACON -> audio.playSfx(SfxType.ARCANE)
                    TowerType.FROST -> audio.playSfx(SfxType.FROST)
                    TowerType.ALCHEMIST -> audio.playSfx(SfxType.ALCHEMIST)
                    TowerType.STORM -> Unit
                }
            }
        }
    }

    private fun recomputeAuras() {
        for (t in towers) {
            t.auraDamageBonus = 0f
            t.auraRateBonus = 0f
            t.auraGoldBonus = 0f
            t.auraReveal = false
        }
        for (src in towers) {
            val s = TowerCatalog.resolve(src.type, src.tier, src.branch).spec
            if (s.auraDamageMult <= 0f && s.auraRateMult <= 0f && s.goldBonusPerKill <= 0f && !s.revealStealth) continue
            for (dst in towers) {
                if (hypot(dst.x - src.x, dst.y - src.y) <= s.range) {
                    dst.auraDamageBonus = maxOf(dst.auraDamageBonus, s.auraDamageMult)
                    dst.auraRateBonus = maxOf(dst.auraRateBonus, s.auraRateMult)
                    dst.auraGoldBonus = maxOf(dst.auraGoldBonus, s.goldBonusPerKill)
                    if (s.revealStealth) dst.auraReveal = true
                }
            }
        }
    }

    private fun fireChainLightning(
        tower: TowerInstance,
        first: PooledEnemy,
        dmg: Float,
        dmgType: DamageType,
        chainCount: Int,
        stunDuration: Float,
        armorShred: Float,
        armorPierce: Float,
        goldBonus: Float
    ) {
        val hit = mutableSetOf<Int>()
        var cur: PooledEnemy? = first
        var px = tower.x
        var py = tower.y - 28f
        var curDmg = dmg
        repeat(chainCount.coerceAtLeast(1)) {
            val target = cur ?: return
            hit += target.uid
            lightningArcs += LightningArc(px, py, target.x, target.y, Color(0xFFA28CFF), 0.22f)
            if (stunDuration > 0f) target.stunTimer = maxOf(target.stunTimer, stunDuration)
            if (armorShred > 0f) {
                target.armorShred = maxOf(target.armorShred, armorShred)
                target.shredTimer = 4f
            }
            damageEnemy(target, curDmg, dmgType, armorPierce, goldBonus, false)
            px = target.x
            py = target.y
            curDmg *= 0.82f
            cur = enemyPool.filter { it.active && it.uid !in hit && hypot(it.x - px, it.y - py) <= 185f }
                .minByOrNull { hypot(it.x - px, it.y - py) }
        }
    }

    private fun selectTargets(
        t: TowerInstance,
        range: Float,
        antiAir: Boolean,
        canReveal: Boolean,
        count: Int
    ): List<PooledEnemy> {
        val candidates = mutableListOf<PooledEnemy>()
        for (e in enemyPool) {
            if (!e.active) continue
            if (!antiAir && EnemyTrait.FLYING in e.def.traits) continue
            val d = hypot(e.x - t.x, e.y - t.y)
            if (d > range) continue
            if (e.isStealthed) {
                if (canReveal) e.revealedTimer = maxOf(e.revealedTimer, 1.5f) else continue
            }
            candidates += e
        }
        if (candidates.isEmpty()) return emptyList()
        val comparator = when (t.priority) {
            TargetPriority.FIRST -> compareByDescending<PooledEnemy> { it.pathDist }
            TargetPriority.LAST -> compareBy<PooledEnemy> { it.pathDist }
            TargetPriority.STRONG -> compareByDescending<PooledEnemy> { it.hp + it.shield }
            TargetPriority.CLOSE -> compareBy<PooledEnemy> { hypot(it.x - t.x, it.y - t.y) }
        }
        candidates.sortWith(comparator)
        return candidates.take(count.coerceAtLeast(1))
    }

    private fun spawnProjectile(
        kind: TowerType,
        sx: Float,
        sy: Float,
        target: PooledEnemy,
        damage: Float,
        damageType: DamageType,
        splash: Float = 0f,
        slowFactor: Float = 0f,
        slowDuration: Float = 0f,
        stunDuration: Float = 0f,
        poisonDps: Float = 0f,
        poisonDuration: Float = 0f,
        armorShred: Float = 0f,
        armorPierce: Float = 0f,
        goldBonusRatio: Float = 0f,
        revealStealth: Boolean = false,
        color: Color,
        fromHero: Boolean
    ) {
        val p = projectilePool.firstOrNull { !it.active } ?: return
        p.active = true
        p.kind = kind
        p.startX = sx
        p.startY = sy
        p.x = sx
        p.y = sy
        p.targetX = target.x
        p.targetY = target.y
        p.targetUid = target.uid
        p.progress = 0f
        p.isBallistic = kind == TowerType.MORTAR || kind == TowerType.ALCHEMIST
        p.speed = when (kind) {
            TowerType.MORTAR -> 330f
            TowerType.ALCHEMIST -> 400f
            TowerType.ARROW -> 760f
            else -> 640f
        }
        p.damage = damage
        p.damageType = damageType
        p.splashRadius = splash
        p.slowFactor = slowFactor
        p.slowDuration = slowDuration
        p.stunDuration = stunDuration
        p.poisonDps = poisonDps
        p.poisonDuration = poisonDuration
        p.armorShred = armorShred
        p.armorPierce = armorPierce
        p.goldBonusRatio = goldBonusRatio
        p.revealStealth = revealStealth
        p.color = color
        p.fromHero = fromHero
    }

    private fun updateProjectiles(dt: Float) {
        for (p in projectilePool) {
            if (!p.active) continue
            if (!p.isBallistic && p.targetUid != -1) {
                val t = enemyPool.firstOrNull { it.active && it.uid == p.targetUid }
                if (t != null) {
                    p.targetX = t.x
                    p.targetY = t.y
                }
            }
            val dist = hypot(p.targetX - p.startX, p.targetY - p.startY).coerceAtLeast(1f)
            val dur = (dist / p.speed).coerceAtLeast(0.11f)
            p.progress += dt / dur
            val t = p.progress.coerceIn(0f, 1f)
            val arcHeight = if (p.isBallistic) 125f * sin(t * PI).toFloat() else 0f
            p.x = p.startX + (p.targetX - p.startX) * t
            p.y = p.startY + (p.targetY - p.startY) * t - arcHeight

            if (p.progress >= 1f) {
                p.active = false
                impactProjectile(p)
            }
        }
    }

    private fun impactProjectile(p: PooledProjectile) {
        if (p.splashRadius > 0f) {
            if (p.kind == TowerType.MORTAR) {
                triggerShake(0.12f, 4.5f)
            }
            spawnRingParticle(p.targetX, p.targetY, p.splashRadius, p.color)
            spawnBurst(p.targetX, p.targetY, p.color, 7)
            for (e in enemyPool) {
                if (!e.active) continue
                if (p.kind == TowerType.MORTAR && EnemyTrait.FLYING in e.def.traits) continue
                if (hypot(e.x - p.targetX, e.y - p.targetY) <= p.splashRadius + e.def.radius) {
                    applyProjectileEffects(e, p)
                }
            }
        } else {
            val target = enemyPool.firstOrNull { it.active && it.uid == p.targetUid }
                ?: enemyPool.firstOrNull { it.active && hypot(it.x - p.targetX, it.y - p.targetY) <= 44f }
            if (target != null) {
                applyProjectileEffects(target, p)
                spawnBurst(target.x, target.y, p.color, 3)
            }
        }
    }

    private fun applyProjectileEffects(e: PooledEnemy, p: PooledProjectile) {
        if (p.slowFactor > 0f) {
            e.slowFactor = maxOf(e.slowFactor, p.slowFactor)
            e.slowTimer = maxOf(e.slowTimer, p.slowDuration)
        }
        if (p.stunDuration > 0f) {
            e.stunTimer = maxOf(e.stunTimer, p.stunDuration)
        }
        if (p.poisonDps > 0f) {
            e.poisonDps = maxOf(e.poisonDps, p.poisonDps)
            e.poisonTimer = maxOf(e.poisonTimer, p.poisonDuration)
        }
        if (p.armorShred > 0f) {
            e.armorShred = maxOf(e.armorShred, p.armorShred)
            e.shredTimer = maxOf(e.shredTimer, 4.5f)
        }
        if (p.revealStealth) e.revealedTimer = maxOf(e.revealedTimer, 2.2f)
        damageEnemy(e, p.damage, p.damageType, p.armorPierce, p.goldBonusRatio, p.fromHero)
    }

    // ---------- Interaction API ----------

    fun handleTap(lx: Float, ly: Float) {
        if (phase != BattlePhase.PLAYING) return

        // 1. Active targeting mode (spell or hero reposition)
        when (inputMode) {
            InputMode.HERO_MOVE -> {
                hero.targetX = lx.coerceIn(90f, LOGICAL_WIDTH - 90f)
                hero.targetY = ly.coerceIn(145f, LOGICAL_HEIGHT - 125f)
                spawnRingParticle(hero.targetX, hero.targetY, 44f, hero.def.accentColor)
                inputMode = InputMode.NONE
                audio.playSfx(SfxType.BUTTON)
                _hudState.value = buildHudSnapshot()
                return
            }
            InputMode.CAST_METEOR -> {
                castMeteorAt(lx, ly)
                inputMode = InputMode.NONE
                _hudState.value = buildHudSnapshot()
                return
            }
            InputMode.CAST_REINFORCEMENTS -> {
                castReinforcementsAt(lx, ly)
                inputMode = InputMode.NONE
                _hudState.value = buildHudSnapshot()
                return
            }
            InputMode.CAST_FREEZE -> {
                castTimeFreeze()
                inputMode = InputMode.NONE
                _hudState.value = buildHudSnapshot()
                return
            }
            InputMode.NONE -> Unit
        }

        // 2. Tap on hero selects move mode directly
        if (hero.isAlive && hypot(lx - hero.x, ly - hero.y) <= 58f) {
            selectedPadIndex = null
            inputMode = InputMode.HERO_MOVE
            audio.playSfx(SfxType.BUTTON)
            _hudState.value = buildHudSnapshot()
            return
        }

        // 3. Tap on any build pad opens RadialBuildMenu
        val hitPad = level.buildPads.indexOfFirst { hypot(it.x - lx, it.y - ly) <= 58f }
        if (hitPad != -1) {
            selectedPadIndex = if (selectedPadIndex == hitPad) null else hitPad
            audio.playSfx(SfxType.BUTTON)
            audio.vibrateLight()
            _hudState.value = buildHudSnapshot()
            return
        }

        selectedPadIndex = null
        _hudState.value = buildHudSnapshot()
    }

    fun armSpell(spell: SpellType) {
        if (phase != BattlePhase.PLAYING) return
        if ((spellCooldowns[spell] ?: 0f) > 0f) return
        selectedPadIndex = null
        if (spell == SpellType.TIME_FREEZE) {
            castTimeFreeze()
            inputMode = InputMode.NONE
        } else {
            val targetMode = if (spell == SpellType.METEOR) InputMode.CAST_METEOR else InputMode.CAST_REINFORCEMENTS
            inputMode = if (inputMode == targetMode) InputMode.NONE else targetMode
            audio.playSfx(SfxType.BUTTON)
        }
        _hudState.value = buildHudSnapshot()
    }

    fun armHeroMove() {
        if (phase != BattlePhase.PLAYING || !hero.isAlive) return
        selectedPadIndex = null
        inputMode = if (inputMode == InputMode.HERO_MOVE) InputMode.NONE else InputMode.HERO_MOVE
        audio.playSfx(SfxType.BUTTON)
        _hudState.value = buildHudSnapshot()
    }

    private fun castMeteorAt(x: Float, y: Float) {
        spellCooldowns[SpellType.METEOR] = spellMaxCooldowns.getValue(SpellType.METEOR)
        val radius = 195f * bonuses.splashRadiusMult
        triggerShake(0.45f, 15f)
        spawnRingParticle(x, y, radius, Color(0xFFFF6E2A))
        spawnBurst(x, y, Color(0xFFFF9B2E), 28)
        audio.playSfx(SfxType.SPELL_METEOR)
        audio.vibrateHeavy()
        val dmg = 230f * hpScale.coerceAtMost(3.2f) * bonuses.magicDamageMult
        for (e in enemyPool) {
            if (!e.active) continue
            if (hypot(e.x - x, e.y - y) <= radius) {
                damageEnemy(e, dmg, DamageType.PURE, 1f, 0f, false)
            }
        }
    }

    private fun castReinforcementsAt(x: Float, y: Float) {
        spellCooldowns[SpellType.REINFORCEMENTS] = spellMaxCooldowns.getValue(SpellType.REINFORCEMENTS)
        spawnRingParticle(x, y, 72f, Color(0xFF6DD474))
        audio.playSfx(SfxType.BUILD)
        audio.vibrateLight()
        val hp = 260f * bonuses.heroPowerMult
        for (i in 0 until 2) {
            guards += GuardUnit(
                uid = nextUid++,
                isReinforcement = true,
                ownerPadIndex = -1,
                homeX = x + (i * 38f - 19f),
                homeY = y + (i * 10f - 5f),
                x = x + (i * 38f - 19f),
                y = y + (i * 10f - 5f),
                maxHp = hp,
                hp = hp,
                attack = 26f * bonuses.heroPowerMult,
                lifeTimer = 15f
            )
        }
    }

    private fun castTimeFreeze() {
        spellCooldowns[SpellType.TIME_FREEZE] = spellMaxCooldowns.getValue(SpellType.TIME_FREEZE)
        freezeGlobalTimer = 4.6f * bonuses.slowDurationMult
        spawnRingParticle(LOGICAL_WIDTH * 0.5f, LOGICAL_HEIGHT * 0.5f, 760f, Color(0xFF7AD9FF))
        audio.playSfx(SfxType.SPELL_FREEZE)
        audio.vibrateMedium()
    }

    fun buildTower(padIndex: Int, type: TowerType): Boolean {
        if (towers.any { it.padIndex == padIndex }) return false
        val def = TowerCatalog.get(type)
        val cost = def.tiers.first().cost
        if (gold < cost) return false
        gold -= cost
        val pad = level.buildPads[padIndex]
        val tower = TowerInstance(padIndex, type, pad.x, pad.y, tier = 1, totalSpent = cost)
        towers += tower
        if (type == TowerType.GARRISON) syncGarrisonGuards(tower)
        spawnBurst(pad.x, pad.y, type.accent, 12)
        spawnRingParticle(pad.x, pad.y, 75f, type.accent)
        audio.playSfx(SfxType.BUILD)
        audio.vibrateLight()
        selectedPadIndex = null
        _hudState.value = buildHudSnapshot()
        return true
    }

    fun upgradeTower(padIndex: Int): Boolean {
        val tower = towers.firstOrNull { it.padIndex == padIndex } ?: return false
        val cost = TowerCatalog.upgradeCost(tower.type, tower.tier) ?: return false
        if (gold < cost) return false
        gold -= cost
        tower.tier++
        tower.totalSpent += cost
        tower.spawnPop = 1f
        if (tower.type == TowerType.GARRISON) syncGarrisonGuards(tower)
        spawnRingParticle(tower.x, tower.y, 85f, tower.type.accent)
        audio.playSfx(SfxType.UPGRADE)
        audio.vibrateMedium()
        _hudState.value = buildHudSnapshot()
        return true
    }

    fun evolveTower(padIndex: Int, branch: String): Boolean {
        val tower = towers.firstOrNull { it.padIndex == padIndex } ?: return false
        if (tower.tier != 3) return false
        val def = TowerCatalog.get(tower.type)
        val ult = if (branch == "B") def.branchB else def.branchA
        if (gold < ult.spec.cost) return false
        gold -= ult.spec.cost
        tower.tier = 4
        tower.branch = branch
        tower.totalSpent += ult.spec.cost
        tower.spawnPop = 1.25f
        if (tower.type == TowerType.GARRISON) syncGarrisonGuards(tower)
        triggerShake(0.18f, 6f)
        spawnRingParticle(tower.x, tower.y, 120f, Color(0xFFFFD45E))
        spawnBurst(tower.x, tower.y, tower.type.accent, 18)
        audio.playSfx(SfxType.UPGRADE)
        audio.vibrateHeavy()
        selectedPadIndex = null
        _hudState.value = buildHudSnapshot()
        return true
    }

    fun cycleTowerPriority(padIndex: Int) {
        val tower = towers.firstOrNull { it.padIndex == padIndex } ?: return
        tower.priority = tower.priority.next()
        audio.playSfx(SfxType.BUTTON)
        _hudState.value = buildHudSnapshot()
    }

    fun sellTower(padIndex: Int) {
        val idx = towers.indexOfFirst { it.padIndex == padIndex }
        if (idx == -1) return
        val tower = towers.removeAt(idx)
        val refund = (tower.totalSpent * bonuses.sellRefundRatio).roundToInt()
        gold += refund
        guards.removeAll { !it.isReinforcement && it.ownerPadIndex == padIndex }
        spawnFloatingText(tower.x, tower.y - 24f, "+${refund}g", Color(0xFFF5CA4C), true)
        spawnBurst(tower.x, tower.y, Color(0xFFD2B986), 10)
        audio.playSfx(SfxType.SELL)
        audio.vibrateLight()
        selectedPadIndex = null
        _hudState.value = buildHudSnapshot()
    }

    private fun syncGarrisonGuards(tower: TowerInstance) {
        guards.removeAll { !it.isReinforcement && it.ownerPadIndex == tower.padIndex }
        val spec = TowerCatalog.resolve(tower.type, tower.tier, tower.branch).spec
        val anchor = findNearestRoadPoint(tower.x, tower.y)
        for (i in 0 until spec.guardCount) {
            val offset = (i - (spec.guardCount - 1) * 0.5f) * 30f
            guards += GuardUnit(
                uid = nextUid++,
                isReinforcement = false,
                ownerPadIndex = tower.padIndex,
                homeX = anchor.x + offset,
                homeY = anchor.y + (if (i % 2 == 0) -8f else 8f),
                x = tower.x,
                y = tower.y,
                maxHp = spec.guardHp,
                hp = spec.guardHp,
                attack = spec.damage
            )
        }
    }

    private fun findNearestRoadPoint(x: Float, y: Float): Vec2 {
        var best = Vec2(x, y)
        var bestD = Float.MAX_VALUE
        for (lane in level.lanes) {
            for (pt in lane) {
                val d = hypot(pt.x - x, pt.y - y)
                if (d < bestD) {
                    bestD = d
                    best = pt
                }
            }
        }
        return best
    }

    private fun findGroundEnemyNear(x: Float, y: Float, maxDist: Float, blockerUid: Int): PooledEnemy? {
        return enemyPool.firstOrNull {
            it.active && EnemyTrait.FLYING !in it.def.traits &&
                (it.blockedById == -1 || it.blockedById == blockerUid) &&
                hypot(it.x - x, it.y - y) <= maxDist
        }
    }

    fun toggleSpeed() {
        gameSpeed = when (gameSpeed) {
            1 -> 2
            2 -> 3
            else -> 1
        }
        audio.playSfx(SfxType.BUTTON)
        _hudState.value = buildHudSnapshot()
    }

    fun setPaused(paused: Boolean) {
        if (paused && phase == BattlePhase.PLAYING) phase = BattlePhase.PAUSED
        else if (!paused && phase == BattlePhase.PAUSED) phase = BattlePhase.PLAYING
        _hudState.value = buildHudSnapshot()
    }

    fun useSecondWind() {
        if (phase != BattlePhase.DEFEAT || secondWindUsed) return
        secondWindUsed = true
        lives = 5
        phase = BattlePhase.PLAYING
        // Knock back & clear nearest leakers so player has breathing room
        for (e in enemyPool) {
            if (!e.active) continue
            val lane = laneLUTs[e.laneIndex]
            if (e.pathDist / lane.totalLength > 0.72f) {
                e.pathDist = lane.totalLength * 0.55f
                val p = lane.sampleAt(e.pathDist)
                e.x = p.x
                e.y = p.y
                e.stunTimer = 2.5f
            }
        }
        spawnRingParticle(LOGICAL_WIDTH * 0.5f, LOGICAL_HEIGHT * 0.5f, 650f, Color(0xFFFFD864))
        audio.playSfx(SfxType.HERO_SKILL)
        audio.vibrateHeavy()
        _hudState.value = buildHudSnapshot()
    }

    private fun checkVictoryOrDefeat() {
        if (lives <= 0) {
            phase = BattlePhase.DEFEAT
            audio.playSfx(SfxType.DEFEAT)
            audio.vibrateHeavy()
            _hudState.value = buildHudSnapshot()
            return
        }
        val allSpawned = currentWaveIndex >= level.waves.lastIndex && pendingSpawns.isEmpty()
        if (allSpawned && activeEnemyCount() == 0) {
            phase = BattlePhase.VICTORY
            val maxPossibleStars = if (secondWindUsed) 2 else 3
            val stars = when {
                lives >= (level.startingLives * 0.85f).roundToInt() -> 3
                lives >= (level.startingLives * 0.5f).roundToInt() -> 2
                else -> 1
            }.coerceAtMost(maxPossibleStars)
            score += lives * 150 + gold * 2
            audio.playSfx(SfxType.VICTORY)
            audio.vibrateMedium()
            onVictoryCallback?.invoke(stars, score, lives)
            _hudState.value = buildHudSnapshot()
        }
    }

    private fun triggerShake(duration: Float, strength: Float) {
        shakeTimer = maxOf(shakeTimer, duration)
        shakeStrength = maxOf(shakeStrength, strength)
    }

    private fun spawnBurst(x: Float, y: Float, color: Color, count: Int) {
        repeat(count) {
            val p = particlePool.firstOrNull { !it.active } ?: return
            val ang = Random.nextFloat() * 2f * PI.toFloat()
            val spd = 45f + Random.nextFloat() * 145f
            p.active = true
            p.ringMode = false
            p.x = x
            p.y = y
            p.vx = cos(ang) * spd
            p.vy = sin(ang) * spd
            p.size = 4f + Random.nextFloat() * 6f
            p.life = 0f
            p.maxLife = 0.28f + Random.nextFloat() * 0.28f
            p.color = color
        }
    }

    private fun spawnRingParticle(x: Float, y: Float, maxRadius: Float, color: Color) {
        val p = particlePool.firstOrNull { !it.active } ?: return
        p.active = true
        p.ringMode = true
        p.x = x
        p.y = y
        p.vx = maxRadius
        p.vy = 0f
        p.size = 10f
        p.life = 0f
        p.maxLife = 0.42f
        p.color = color
    }

    private fun spawnFloatingText(x: Float, y: Float, text: String, color: Color, isCrit: Boolean) {
        val d = damagePool.firstOrNull { !it.active } ?: return
        d.active = true
        d.x = x
        d.y = y
        d.vy = if (isCrit) -70f else -52f
        d.text = text
        d.color = color
        d.life = 0f
        d.maxLife = if (isCrit) 0.95f else 0.65f
        d.isCrit = isCrit
    }

    private fun updateParticlesAndNumbers(dt: Float) {
        for (p in particlePool) {
            if (!p.active) continue
            p.life += dt
            if (p.life >= p.maxLife) {
                p.active = false
            } else if (!p.ringMode) {
                p.x += p.vx * dt
                p.y += p.vy * dt
                p.vx *= 0.93f
                p.vy *= 0.93f
            }
        }
        for (d in damagePool) {
            if (!d.active) continue
            d.life += dt
            if (d.life >= d.maxLife) {
                d.active = false
            } else {
                d.y += d.vy * dt
                d.vy *= 0.94f
            }
        }
    }

    private fun updateLightning(dt: Float) {
        val it = lightningArcs.iterator()
        while (it.hasNext()) {
            val arc = it.next()
            arc.life -= dt
            if (arc.life <= 0f) it.remove()
        }
    }

    fun clearSelection() {
        selectedPadIndex = null
        _hudState.value = buildHudSnapshot()
    }

    fun getTowerAtPad(padIndex: Int): TowerInstance? = towers.firstOrNull { it.padIndex == padIndex }

    private fun buildHudSnapshot(): BattleHudSnapshot {
        val selectedTower = selectedPadIndex?.let { getTowerAtPad(it) }
        val resolvedName = selectedTower?.let { TowerCatalog.resolve(it.type, it.tier, it.branch).name }
        val activeBoss = enemyPool.firstOrNull { it.active && it.def.isBoss }
        val maxPossibleStars = if (secondWindUsed) 2 else 3
        val stars = if (phase == BattlePhase.VICTORY) {
            when {
                lives >= (level.startingLives * 0.85f).roundToInt() -> 3
                lives >= (level.startingLives * 0.5f).roundToInt() -> 2
                else -> 1
            }.coerceAtMost(maxPossibleStars)
        } else 0

        return BattleHudSnapshot(
            levelId = level.id,
            levelName = level.name,
            biomeTitle = level.biome.title,
            phase = phase,
            gold = gold,
            lives = lives,
            maxLives = level.startingLives,
            currentWave = (currentWaveIndex + 1).coerceAtLeast(0),
            totalWaves = level.waves.size,
            nextWaveCountdown = nextWaveTimer,
            canCallEarly = currentWaveIndex < level.waves.lastIndex,
            earlyBonusGold = computeEarlyBonus(),
            gameSpeed = gameSpeed,
            score = score,
            kills = kills,
            selectedPadIndex = selectedPadIndex,
            selectedTowerType = selectedTower?.type,
            selectedTowerTier = selectedTower?.tier ?: 0,
            selectedTowerBranch = selectedTower?.branch,
            selectedTowerPriority = selectedTower?.priority ?: TargetPriority.FIRST,
            selectedTowerSpent = selectedTower?.totalSpent ?: 0,
            selectedTowerName = resolvedName,
            sellRefund = selectedTower?.let { (it.totalSpent * bonuses.sellRefundRatio).roundToInt() } ?: 0,
            inputMode = inputMode,
            spellCooldowns = spellCooldowns.toMap(),
            spellMaxCooldowns = spellMaxCooldowns,
            heroName = hero.def.name,
            heroLevel = hero.level,
            heroHpRatio = (hero.hp / hero.maxHp).coerceIn(0f, 1f),
            heroRespawn = hero.respawnTimer,
            heroAbilityCooldown = hero.abilityCooldown,
            heroAbilityMaxCooldown = hero.def.abilityCooldown * bonuses.spellCooldownMult,
            heroAbilityName = hero.def.abilityName,
            activeBossName = activeBoss?.let { it.def.bossTitle ?: it.def.name },
            activeBossHpRatio = activeBoss?.let { (it.hp / it.maxHp).coerceIn(0f, 1f) } ?: 0f,
            activeBossShieldRatio = activeBoss?.let {
                if (it.maxShield > 0f) (it.shield / it.maxShield).coerceIn(0f, 1f) else 0f
            } ?: 0f,
            bossBannerText = bossBannerText,
            earnedStars = stars,
            secondWindAvailable = phase == BattlePhase.DEFEAT && !secondWindUsed,
            secondWindUsed = secondWindUsed,
            modifierLabel = level.modifierLabel
        )
    }
}
