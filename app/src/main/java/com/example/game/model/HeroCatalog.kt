package com.example.game.model

import androidx.compose.ui.graphics.Color
import com.example.R

object HeroCatalog {
    val all: List<HeroDef> = listOf(
        HeroDef(
            id = "aldric",
            name = "Sir Aldric",
            title = "Vanguard Knight",
            portraitRes = R.drawable.img_hero_aldric,
            accentColor = Color(0xFFA6342D),
            unlockLevel = 0,
            unlockStars = 0,
            baseHp = 540f,
            baseAttack = 36f,
            attackRate = 1.15f,
            range = 105f,
            armor = 0.38f,
            speed = 235f,
            respawnSeconds = 12f,
            isRanged = false,
            blocksCount = 3,
            abilityName = "Shield Slam",
            abilityDesc = "Stuns nearby foes for 2.2s and deals heavy AoE damage.",
            abilityCooldown = 14f
        ),
        HeroDef(
            id = "lyra",
            name = "Lyra Windbow",
            title = "Emerald Ranger",
            portraitRes = R.drawable.img_hero_lyra,
            accentColor = Color(0xFF3E7A48),
            unlockLevel = 10,
            unlockStars = 15,
            baseHp = 330f,
            baseAttack = 44f,
            attackRate = 1.95f,
            range = 290f,
            armor = 0.14f,
            speed = 285f,
            respawnSeconds = 10f,
            isRanged = true,
            blocksCount = 1,
            abilityName = "Arrow Rain",
            abilityDesc = "Volleys 8 rapid piercing arrows onto the lead cluster.",
            abilityCooldown = 13f
        ),
        HeroDef(
            id = "kaelen",
            name = "Kaelen Pyre",
            title = "Arcane Magister",
            portraitRes = R.drawable.img_hero_kaelen,
            accentColor = Color(0xFF2D5F96),
            unlockLevel = 25,
            unlockStars = 36,
            baseHp = 310f,
            baseAttack = 62f,
            attackRate = 1.1f,
            range = 265f,
            armor = 0.12f,
            speed = 250f,
            respawnSeconds = 12f,
            isRanged = true,
            blocksCount = 1,
            abilityName = "Arcane Nova",
            abilityDesc = "Blasts a wide zone with pure magic & shreds 35% armor.",
            abilityCooldown = 15f
        )
    )

    private val byId = all.associateBy { it.id }

    fun get(id: String): HeroDef = byId[id] ?: all.first()

    fun isUnlocked(hero: HeroDef, highestClearedLevel: Int, totalStars: Int): Boolean {
        return hero.unlockLevel == 0 ||
            highestClearedLevel >= hero.unlockLevel ||
            totalStars >= hero.unlockStars
    }
}
