package com.example.game.model

object TowerCatalog {
    val all: List<TowerDef> = listOf(
        TowerDef(
            type = TowerType.ARROW,
            name = "Arrow Watch",
            damageType = DamageType.PHYSICAL,
            description = "Swift piercing bolts vs ground & air",
            tiers = listOf(
                TowerTierSpec(damage = 18f, fireRate = 1.45f, range = 250f, cost = 70, revealStealth = false),
                TowerTierSpec(damage = 28f, fireRate = 1.75f, range = 280f, cost = 100),
                TowerTierSpec(damage = 42f, fireRate = 2.0f, range = 310f, cost = 145, armorPierce = 0.2f)
            ),
            branchA = UltimateSpec(
                branchId = "A",
                name = "Ranger Volley",
                tagline = "3-arrow rapid burst + stealth reveal",
                spec = TowerTierSpec(damage = 40f, fireRate = 2.35f, range = 335f, cost = 230, multiShot = 3, armorPierce = 0.25f, revealStealth = true)
            ),
            branchB = UltimateSpec(
                branchId = "B",
                name = "Longshot Ballista",
                tagline = "Huge range, heavy armor-piercing crits",
                spec = TowerTierSpec(damage = 155f, fireRate = 0.92f, range = 435f, cost = 240, armorPierce = 0.8f, revealStealth = true)
            )
        ),
        TowerDef(
            type = TowerType.MORTAR,
            name = "Artillery Mortar",
            damageType = DamageType.PHYSICAL,
            description = "Heavy splash shells for dense waves",
            tiers = listOf(
                TowerTierSpec(damage = 34f, fireRate = 0.56f, range = 265f, cost = 110, splashRadius = 85f, antiAir = false),
                TowerTierSpec(damage = 54f, fireRate = 0.62f, range = 290f, cost = 135, splashRadius = 100f, antiAir = false),
                TowerTierSpec(damage = 84f, fireRate = 0.68f, range = 315f, cost = 185, splashRadius = 115f, antiAir = false)
            ),
            branchA = UltimateSpec(
                branchId = "A",
                name = "Seismic Trebuchet",
                tagline = "Stuns crowds in a wide tremor blast",
                spec = TowerTierSpec(damage = 142f, fireRate = 0.58f, range = 365f, cost = 270, splashRadius = 155f, stunDuration = 0.9f, antiAir = false)
            ),
            branchB = UltimateSpec(
                branchId = "B",
                name = "Cluster Howitzer",
                tagline = "Rapid bomblets hitting wider zones",
                spec = TowerTierSpec(damage = 96f, fireRate = 0.92f, range = 345f, cost = 260, splashRadius = 135f, multiShot = 2, armorPierce = 0.3f, antiAir = false)
            )
        ),
        TowerDef(
            type = TowerType.ARCANE,
            name = "Arcane Spire",
            damageType = DamageType.MAGIC,
            description = "Homing bolts melting armored foes",
            tiers = listOf(
                TowerTierSpec(damage = 28f, fireRate = 1.05f, range = 255f, cost = 95, revealStealth = true),
                TowerTierSpec(damage = 46f, fireRate = 1.2f, range = 285f, cost = 125, revealStealth = true),
                TowerTierSpec(damage = 72f, fireRate = 1.32f, range = 315f, cost = 175, revealStealth = true)
            ),
            branchA = UltimateSpec(
                branchId = "A",
                name = "Astral Lance",
                tagline = "Pure damage ignoring all resistances",
                damageType = DamageType.PURE,
                spec = TowerTierSpec(damage = 158f, fireRate = 1.05f, range = 365f, cost = 275, armorPierce = 1f, revealStealth = true)
            ),
            branchB = UltimateSpec(
                branchId = "B",
                name = "Chrono Orb",
                tagline = "Arcane splash that phases & slows",
                spec = TowerTierSpec(damage = 92f, fireRate = 1.3f, range = 340f, cost = 255, splashRadius = 85f, slowFactor = 0.45f, slowDuration = 2.0f, revealStealth = true)
            )
        ),
        TowerDef(
            type = TowerType.FROST,
            name = "Frost Obelisk",
            damageType = DamageType.MAGIC,
            description = "Chilling bolts slow advancing columns",
            tiers = listOf(
                TowerTierSpec(damage = 15f, fireRate = 1.0f, range = 240f, cost = 85, splashRadius = 70f, slowFactor = 0.32f, slowDuration = 2.2f),
                TowerTierSpec(damage = 24f, fireRate = 1.12f, range = 265f, cost = 115, splashRadius = 85f, slowFactor = 0.42f, slowDuration = 2.6f),
                TowerTierSpec(damage = 38f, fireRate = 1.22f, range = 290f, cost = 160, splashRadius = 100f, slowFactor = 0.5f, slowDuration = 3.0f)
            ),
            branchA = UltimateSpec(
                branchId = "A",
                name = "Permafrost Crystal",
                tagline = "Deep freeze immobilizes entire packs",
                spec = TowerTierSpec(damage = 54f, fireRate = 1.15f, range = 320f, cost = 240, splashRadius = 130f, slowFactor = 0.65f, slowDuration = 3.8f, stunDuration = 0.55f, revealStealth = true)
            ),
            branchB = UltimateSpec(
                branchId = "B",
                name = "Shatter Prism",
                tagline = "Piercing ice shards shred chilled foes",
                spec = TowerTierSpec(damage = 94f, fireRate = 1.48f, range = 345f, cost = 245, splashRadius = 75f, slowFactor = 0.42f, slowDuration = 2.4f, multiShot = 2, armorShred = 0.25f)
            )
        ),
        TowerDef(
            type = TowerType.STORM,
            name = "Storm Conduit",
            damageType = DamageType.MAGIC,
            description = "Chain lightning leaps between targets",
            tiers = listOf(
                TowerTierSpec(damage = 24f, fireRate = 0.9f, range = 250f, cost = 105, chainCount = 3),
                TowerTierSpec(damage = 38f, fireRate = 1.0f, range = 275f, cost = 135, chainCount = 4),
                TowerTierSpec(damage = 58f, fireRate = 1.12f, range = 300f, cost = 180, chainCount = 5)
            ),
            branchA = UltimateSpec(
                branchId = "A",
                name = "Tempest Coil",
                tagline = "7-target arcing storm with micro-stun",
                spec = TowerTierSpec(damage = 84f, fireRate = 1.25f, range = 340f, cost = 270, chainCount = 7, stunDuration = 0.3f, revealStealth = true)
            ),
            branchB = UltimateSpec(
                branchId = "B",
                name = "Overload Pylon",
                tagline = "Heavy armor-shredding thunder strikes",
                spec = TowerTierSpec(damage = 112f, fireRate = 1.1f, range = 335f, cost = 265, chainCount = 5, armorShred = 0.4f, armorPierce = 0.5f)
            )
        ),
        TowerDef(
            type = TowerType.ALCHEMIST,
            name = "Alchemist Vat",
            damageType = DamageType.PURE,
            description = "Acid & poison corrode armor over time",
            tiers = listOf(
                TowerTierSpec(damage = 12f, fireRate = 0.85f, range = 235f, cost = 90, splashRadius = 70f, poisonDps = 12f, poisonDuration = 4.0f, armorShred = 0.18f),
                TowerTierSpec(damage = 20f, fireRate = 0.95f, range = 260f, cost = 120, splashRadius = 85f, poisonDps = 22f, poisonDuration = 4.5f, armorShred = 0.28f),
                TowerTierSpec(damage = 32f, fireRate = 1.05f, range = 285f, cost = 165, splashRadius = 100f, poisonDps = 36f, poisonDuration = 5.0f, armorShred = 0.38f)
            ),
            branchA = UltimateSpec(
                branchId = "A",
                name = "Blight Cauldron",
                tagline = "Wide plague cloud melts swarms",
                spec = TowerTierSpec(damage = 44f, fireRate = 1.1f, range = 315f, cost = 250, splashRadius = 145f, poisonDps = 62f, poisonDuration = 6.0f, armorShred = 0.35f, slowFactor = 0.2f, slowDuration = 2.5f)
            ),
            branchB = UltimateSpec(
                branchId = "B",
                name = "Acid Injector",
                tagline = "Single-target boss-melting venom",
                spec = TowerTierSpec(damage = 78f, fireRate = 1.35f, range = 340f, cost = 255, splashRadius = 60f, poisonDps = 96f, poisonDuration = 5.5f, armorShred = 0.65f, revealStealth = true)
            )
        ),
        TowerDef(
            type = TowerType.BEACON,
            name = "Sun Beacon",
            damageType = DamageType.MAGIC,
            description = "Aura boosts nearby towers & reveals stealth",
            tiers = listOf(
                TowerTierSpec(damage = 14f, fireRate = 0.95f, range = 245f, cost = 100, auraDamageMult = 0.14f, auraRateMult = 0.10f, revealStealth = true),
                TowerTierSpec(damage = 22f, fireRate = 1.05f, range = 275f, cost = 130, auraDamageMult = 0.24f, auraRateMult = 0.16f, revealStealth = true),
                TowerTierSpec(damage = 34f, fireRate = 1.15f, range = 305f, cost = 175, auraDamageMult = 0.34f, auraRateMult = 0.24f, revealStealth = true)
            ),
            branchA = UltimateSpec(
                branchId = "A",
                name = "War Banner",
                tagline = "Huge fire-rate & power aura for allies",
                spec = TowerTierSpec(damage = 58f, fireRate = 1.3f, range = 365f, cost = 255, auraDamageMult = 0.50f, auraRateMult = 0.38f, revealStealth = true)
            ),
            branchB = UltimateSpec(
                branchId = "B",
                name = "Golden Treasury",
                tagline = "+40% gold bounty on nearby kills + aura",
                spec = TowerTierSpec(damage = 48f, fireRate = 1.2f, range = 355f, cost = 240, auraDamageMult = 0.32f, auraRateMult = 0.22f, goldBonusPerKill = 0.40f, revealStealth = true)
            )
        ),
        TowerDef(
            type = TowerType.GARRISON,
            name = "Garrison Gate",
            damageType = DamageType.PHYSICAL,
            description = "Holds the line with guards & spears",
            tiers = listOf(
                TowerTierSpec(damage = 16f, fireRate = 1.05f, range = 220f, cost = 85, guardCount = 2, guardHp = 160f),
                TowerTierSpec(damage = 26f, fireRate = 1.2f, range = 245f, cost = 115, guardCount = 2, guardHp = 260f),
                TowerTierSpec(damage = 38f, fireRate = 1.35f, range = 270f, cost = 160, guardCount = 3, guardHp = 380f)
            ),
            branchA = UltimateSpec(
                branchId = "A",
                name = "Paladin Bastion",
                tagline = "3 sturdy knights + healing barrier aura",
                spec = TowerTierSpec(damage = 52f, fireRate = 1.35f, range = 290f, cost = 245, guardCount = 3, guardHp = 640f, auraDamageMult = 0.12f, revealStealth = true)
            ),
            branchB = UltimateSpec(
                branchId = "B",
                name = "Valkyrie Ward",
                tagline = "Twin anti-air spears + fast elite guards",
                spec = TowerTierSpec(damage = 68f, fireRate = 1.85f, range = 345f, cost = 250, guardCount = 3, guardHp = 440f, multiShot = 2, armorPierce = 0.4f, antiAir = true)
            )
        )
    )

    private val byType = all.associateBy { it.type }

    fun get(type: TowerType): TowerDef = byType.getValue(type)

    fun resolve(type: TowerType, tier: Int, branch: String?): ResolvedTowerStats {
        val def = get(type)
        return if (tier >= 4 && branch != null) {
            val ult = if (branch == "B") def.branchB else def.branchA
            ResolvedTowerStats(
                name = ult.name,
                damageType = ult.damageType ?: def.damageType,
                spec = ult.spec
            )
        } else {
            val idx = (tier - 1).coerceIn(0, def.tiers.lastIndex)
            ResolvedTowerStats(
                name = def.name,
                damageType = def.damageType,
                spec = def.tiers[idx]
            )
        }
    }

    fun upgradeCost(type: TowerType, currentTier: Int): Int? {
        val def = get(type)
        return when (currentTier) {
            1 -> def.tiers[1].cost
            2 -> def.tiers[2].cost
            else -> null
        }
    }
}
