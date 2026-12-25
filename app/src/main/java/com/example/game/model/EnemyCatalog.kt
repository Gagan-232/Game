package com.example.game.model

import androidx.compose.ui.graphics.Color

object EnemyCatalog {
    val all: List<EnemyDef> = listOf(
        // Emerald Highlands & Core Archetypes (1-10)
        EnemyDef("goblin_scout", "Goblin Scout", 58f, 92f, 0f, 0f, 7, 1, 16f, Color(0xFF5D8C3F), Color(0xFF2B421D), setOf(EnemyTrait.GROUND, EnemyTrait.SWARM)),
        EnemyDef("brigand", "Road Brigand", 105f, 72f, 0.1f, 0f, 10, 1, 18f, Color(0xFF8C5332), Color(0xFF422212), setOf(EnemyTrait.GROUND)),
        EnemyDef("dire_wolf", "Dire Wolf", 82f, 128f, 0f, 0f, 11, 1, 16f, Color(0xFF6B6A68), Color(0xFF363433), setOf(EnemyTrait.GROUND, EnemyTrait.RUNNER)),
        EnemyDef("orc_brute", "Iron Brute", 240f, 52f, 0.42f, 0f, 18, 2, 24f, Color(0xFF4F6B48), Color(0xFF878F94), setOf(EnemyTrait.GROUND, EnemyTrait.ARMORED)),
        EnemyDef("forest_shaman", "Moss Shaman", 145f, 64f, 0.05f, 0.35f, 18, 1, 19f, Color(0xFF3A7A68), Color(0xFF9EE079), setOf(EnemyTrait.GROUND, EnemyTrait.HEALER, EnemyTrait.MAGIC_RESIST), healPerSec = 14f),
        EnemyDef("slime_giant", "Amber Slime", 190f, 50f, 0.05f, 0.2f, 16, 1, 23f, Color(0xFFC98B2B), Color(0xFFF5CA6B), setOf(EnemyTrait.GROUND, EnemyTrait.SPLITTER), splitChildId = "slime_mini", splitCount = 2),
        EnemyDef("slime_mini", "Slimelet", 62f, 84f, 0f, 0f, 5, 1, 13f, Color(0xFFE0A743), Color(0xFFFCE29D), setOf(EnemyTrait.GROUND, EnemyTrait.SWARM)),

        // Sunscorch Wastes Archetypes (8-13)
        EnemyDef("dune_raider", "Dune Raider", 140f, 94f, 0.1f, 0.15f, 14, 1, 18f, Color(0xFFC27C3A), Color(0xFF543013), setOf(EnemyTrait.GROUND, EnemyTrait.RUNNER)),
        EnemyDef("sand_stalker", "Mirage Stalker", 160f, 82f, 0.1f, 0.2f, 18, 1, 18f, Color(0xFF9E8A64), Color(0xFFE6CFA3), setOf(EnemyTrait.GROUND, EnemyTrait.STEALTH)),
        EnemyDef("sky_harpy", "Canyon Harpy", 128f, 96f, 0.05f, 0.15f, 16, 1, 18f, Color(0xFFB35D3E), Color(0xFFF2BE7E), setOf(EnemyTrait.FLYING)),
        EnemyDef("scarab_swarm", "Gilded Scarab", 74f, 106f, 0.28f, 0.1f, 8, 1, 14f, Color(0xFFD19A2E), Color(0xFF4F3710), setOf(EnemyTrait.GROUND, EnemyTrait.SWARM, EnemyTrait.ARMORED)),
        EnemyDef("sun_acolyte", "Sun Warder", 210f, 60f, 0.12f, 0.45f, 22, 1, 20f, Color(0xFFD99E30), Color(0xFFFAF0B4), setOf(EnemyTrait.GROUND, EnemyTrait.SHIELDED, EnemyTrait.MAGIC_RESIST), shieldRatio = 0.35f),

        // Frostpeak Citadel Archetypes (13-18)
        EnemyDef("frost_reaver", "Frost Reaver", 290f, 62f, 0.48f, 0.15f, 24, 2, 23f, Color(0xFF597A94), Color(0xFFCBE7FA), setOf(EnemyTrait.GROUND, EnemyTrait.ARMORED)),
        EnemyDef("ice_wisp", "Glacial Wisp", 145f, 90f, 0.1f, 0.52f, 18, 1, 17f, Color(0xFF6CC4E0), Color(0xFFE3F7FF), setOf(EnemyTrait.FLYING, EnemyTrait.MAGIC_RESIST)),
        EnemyDef("snow_troll", "Rime Troll", 360f, 48f, 0.22f, 0.1f, 28, 2, 26f, Color(0xFF7B9BA8), Color(0xFF3E5663), setOf(EnemyTrait.GROUND, EnemyTrait.REGEN)),
        EnemyDef("cryo_saboteur", "Frost Jammer", 215f, 70f, 0.15f, 0.35f, 26, 2, 20f, Color(0xFF3B668F), Color(0xFF9EE8FF), setOf(EnemyTrait.GROUND, EnemyTrait.DISABLER)),
        EnemyDef("glacial_knight", "Citadel Guard", 410f, 46f, 0.62f, 0.25f, 34, 2, 25f, Color(0xFF42596E), Color(0xFF9AC2E0), setOf(EnemyTrait.GROUND, EnemyTrait.ARMORED, EnemyTrait.SHIELDED), shieldRatio = 0.30f),

        // Fungal Cavern Archetypes (18-22)
        EnemyDef("sporeling", "Sporeling", 96f, 108f, 0f, 0.15f, 9, 1, 14f, Color(0xFF735699), Color(0xFFBB99ED), setOf(EnemyTrait.GROUND, EnemyTrait.SWARM)),
        EnemyDef("myco_healer", "Bloom Tender", 240f, 62f, 0.15f, 0.45f, 28, 1, 21f, Color(0xFF3C8C78), Color(0xFF9EFFE3), setOf(EnemyTrait.GROUND, EnemyTrait.HEALER, EnemyTrait.MAGIC_RESIST), healPerSec = 24f),
        EnemyDef("glow_moth", "Lumen Moth", 185f, 92f, 0.1f, 0.4f, 22, 1, 19f, Color(0xFF996CE0), Color(0xFF75F5D4), setOf(EnemyTrait.FLYING, EnemyTrait.STEALTH)),
        EnemyDef("puff_hulk", "Cap Colossus", 440f, 44f, 0.25f, 0.25f, 34, 2, 27f, Color(0xFF6B4270), Color(0xFFD99562), setOf(EnemyTrait.GROUND, EnemyTrait.SPLITTER), splitChildId = "sporeling", splitCount = 3),
        EnemyDef("veil_creeper", "Shade Creeper", 250f, 84f, 0.2f, 0.3f, 26, 1, 19f, Color(0xFF34474D), Color(0xFF8FF5C5), setOf(EnemyTrait.GROUND, EnemyTrait.STEALTH, EnemyTrait.REGEN)),

        // Obsidian Sanctum Archetypes (23-26)
        EnemyDef("ember_imp", "Ember Imp", 130f, 118f, 0.1f, 0.25f, 13, 1, 15f, Color(0xFFD14526), Color(0xFFFFB44A), setOf(EnemyTrait.GROUND, EnemyTrait.SWARM, EnemyTrait.RUNNER)),
        EnemyDef("magma_golem", "Basalt Golem", 540f, 42f, 0.58f, 0.3f, 42, 3, 28f, Color(0xFF47373B), Color(0xFFFF6D2E), setOf(EnemyTrait.GROUND, EnemyTrait.ARMORED, EnemyTrait.REGEN)),
        EnemyDef("ash_drake", "Ash Drake", 295f, 88f, 0.25f, 0.42f, 34, 2, 22f, Color(0xFF5C2E2B), Color(0xFFFF8833), setOf(EnemyTrait.FLYING, EnemyTrait.SHIELDED), shieldRatio = 0.28f),
        EnemyDef("hex_archon", "Rift Disabler", 340f, 66f, 0.22f, 0.5f, 40, 2, 21f, Color(0xFF592B6E), Color(0xFFFF599E), setOf(EnemyTrait.GROUND, EnemyTrait.DISABLER, EnemyTrait.STEALTH)),

        // 10 Multi-Phase Bosses
        EnemyDef("boss_elder_boar", "Tusk Warlord", 1350f, 44f, 0.32f, 0.15f, 120, 6, 36f, Color(0xFF6B4229), Color(0xFFF2BE54), setOf(EnemyTrait.GROUND, EnemyTrait.ARMORED), isBoss = true, bossTitle = "Iron Tusk Warlord", bossPhaseSummonId = "goblin_scout"),
        EnemyDef("boss_treant", "Ironclad Treant", 2400f, 34f, 0.38f, 0.25f, 220, 10, 44f, Color(0xFF3E5E30), Color(0xFFA8D964), setOf(EnemyTrait.GROUND, EnemyTrait.ARMORED, EnemyTrait.REGEN), isBoss = true, bossTitle = "Elder Ironclad Treant", bossPhaseSummonId = "slime_mini"),
        EnemyDef("boss_scorpion", "Dune Ravager", 2900f, 42f, 0.35f, 0.3f, 200, 8, 40f, Color(0xFF8F4E24), Color(0xFFF5B841), setOf(EnemyTrait.GROUND, EnemyTrait.SHIELDED, EnemyTrait.STEALTH), isBoss = true, shieldRatio = 0.25f, bossTitle = "Scorpion Sovereign", bossPhaseSummonId = "scarab_swarm"),
        EnemyDef("boss_sphinx", "Sandstorm Sphinx", 4200f, 36f, 0.3f, 0.42f, 300, 10, 45f, Color(0xFFB5803A), Color(0xFFFFDE7D), setOf(EnemyTrait.GROUND, EnemyTrait.SHIELDED, EnemyTrait.MAGIC_RESIST, EnemyTrait.DISABLER), isBoss = true, shieldRatio = 0.32f, bossTitle = "The Sandstorm Sphinx", bossPhaseSummonId = "sky_harpy"),
        EnemyDef("boss_yeti", "Frostbite Jarl", 4900f, 38f, 0.46f, 0.25f, 260, 8, 42f, Color(0xFF56798F), Color(0xFFD9F3FF), setOf(EnemyTrait.GROUND, EnemyTrait.ARMORED, EnemyTrait.REGEN), isBoss = true, bossTitle = "Frostbite Jarl", bossPhaseSummonId = "frost_reaver"),
        EnemyDef("boss_wyrm", "Glacial Wyrm", 6800f, 35f, 0.45f, 0.42f, 360, 12, 47f, Color(0xFF2B6082), Color(0xFF8CE6FF), setOf(EnemyTrait.GROUND, EnemyTrait.ARMORED, EnemyTrait.SHIELDED, EnemyTrait.DISABLER), isBoss = true, shieldRatio = 0.30f, bossTitle = "Veyr, Glacial Wyrm", bossPhaseSummonId = "ice_wisp"),
        EnemyDef("boss_matriarch", "Bloom Matriarch", 7600f, 36f, 0.28f, 0.46f, 320, 8, 43f, Color(0xFF4D2F69), Color(0xFF7CF5CC), setOf(EnemyTrait.GROUND, EnemyTrait.HEALER, EnemyTrait.REGEN), isBoss = true, healPerSec = 45f, bossTitle = "Mycelial Matriarch", bossPhaseSummonId = "sporeling"),
        EnemyDef("boss_spore_lord", "Spore Sovereign", 10400f, 32f, 0.35f, 0.5f, 440, 12, 48f, Color(0xFF3E2252), Color(0xFFB378FF), setOf(EnemyTrait.GROUND, EnemyTrait.HEALER, EnemyTrait.SPLITTER, EnemyTrait.STEALTH), isBoss = true, healPerSec = 55f, splitChildId = "puff_hulk", splitCount = 2, bossTitle = "The Spore Sovereign", bossPhaseSummonId = "glow_moth"),
        EnemyDef("boss_titan", "Obsidian Warden", 12500f, 34f, 0.52f, 0.45f, 420, 10, 46f, Color(0xFF362426), Color(0xFFFF6D2E), setOf(EnemyTrait.GROUND, EnemyTrait.ARMORED, EnemyTrait.DISABLER), isBoss = true, bossTitle = "Obsidian Warden", bossPhaseSummonId = "magma_golem"),
        EnemyDef("boss_archon", "Cinder Archon", 18500f, 32f, 0.46f, 0.48f, 700, 15, 52f, Color(0xFF211216), Color(0xFFFFA930), setOf(EnemyTrait.GROUND, EnemyTrait.ARMORED, EnemyTrait.MAGIC_RESIST, EnemyTrait.SHIELDED, EnemyTrait.DISABLER, EnemyTrait.REGEN), isBoss = true, shieldRatio = 0.35f, bossTitle = "Malakor, Cinder Archon", bossPhaseSummonId = "ember_imp")
    )

    private val byId = all.associateBy { it.id }

    fun get(id: String): EnemyDef = byId[id] ?: byId.getValue("goblin_scout")
}
