package com.example.game.model

import androidx.compose.ui.graphics.Color

object SkillCatalog {
    val all: List<SkillDef> = listOf(
        SkillDef(
            id = "archer_mastery",
            name = "Steel & Fletcher",
            description = "+8% physical damage for Arrow, Mortar & Garrison towers per rank.",
            maxRank = 5,
            costPerRank = 3,
            accentColor = Color(0xFF4E8C4A),
            statLabel = "+8% Phys DMG"
        ),
        SkillDef(
            id = "arcane_flow",
            name = "Runic Resonance",
            description = "+8% magic & pure damage for Arcane, Frost, Storm & Alchemist per rank.",
            maxRank = 5,
            costPerRank = 3,
            accentColor = Color(0xFF3A73BD),
            statLabel = "+8% Magic DMG"
        ),
        SkillDef(
            id = "artillery_blast",
            name = "Powder Kegs",
            description = "+10% splash radius on Mortar, Frost, Alchemist & Meteor blasts per rank.",
            maxRank = 4,
            costPerRank = 4,
            accentColor = Color(0xFFB3532E),
            statLabel = "+10% Splash"
        ),
        SkillDef(
            id = "royal_treasury",
            name = "Royal Treasury",
            description = "+35 starting gold and +3% tower sell refund per rank.",
            maxRank = 5,
            costPerRank = 3,
            accentColor = Color(0xFFC9922A),
            statLabel = "+35 Gold"
        ),
        SkillDef(
            id = "frost_tether",
            name = "Glacial Tether",
            description = "+12% slow & stun duration and -6% spell cooldowns per rank.",
            maxRank = 4,
            costPerRank = 4,
            accentColor = Color(0xFF3EAAC2),
            statLabel = "+12% Control"
        ),
        SkillDef(
            id = "hero_fortitude",
            name = "Champion's Oath",
            description = "+14% hero HP, attack power, and faster leveling per rank.",
            maxRank = 5,
            costPerRank = 3,
            accentColor = Color(0xFFA6342D),
            statLabel = "+14% Hero"
        )
    )

    fun computeBonuses(ranks: Map<String, Int>): GlobalSkillBonuses {
        val arch = ranks["archer_mastery"] ?: 0
        val arc = ranks["arcane_flow"] ?: 0
        val blast = ranks["artillery_blast"] ?: 0
        val gold = ranks["royal_treasury"] ?: 0
        val frost = ranks["frost_tether"] ?: 0
        val hero = ranks["hero_fortitude"] ?: 0
        return GlobalSkillBonuses(
            physicalDamageMult = 1f + arch * 0.08f,
            magicDamageMult = 1f + arc * 0.08f,
            splashRadiusMult = 1f + blast * 0.10f,
            slowDurationMult = 1f + frost * 0.12f,
            startingGoldBonus = gold * 35,
            sellRefundRatio = (0.75f + gold * 0.03f).coerceAtMost(0.92f),
            heroPowerMult = 1f + hero * 0.14f,
            spellCooldownMult = (1f - frost * 0.06f).coerceAtLeast(0.70f)
        )
    }

    fun spentStars(ranks: Map<String, Int>): Int {
        return all.sumOf { def -> (ranks[def.id] ?: 0) * def.costPerRank }
    }
}
