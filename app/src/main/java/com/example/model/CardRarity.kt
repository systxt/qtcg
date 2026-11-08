package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CommonSilver
import com.example.ui.theme.EpicCrimson
import com.example.ui.theme.LegendaryGold
import com.example.ui.theme.MythicScarlet
import com.example.ui.theme.RareSteel

enum class CardRarity(
    val title: String,
    val color: Color,
    val foilStars: Int,
    val powerMultiplier: Float
) {
    COMMON("Common", CommonSilver, 1, 1.0f),
    RARE("Rare", RareSteel, 2, 1.15f),
    EPIC("Epic", EpicCrimson, 3, 1.30f),
    LEGENDARY("Legendary", LegendaryGold, 4, 1.50f),
    MYTHIC("Mythic", MythicScarlet, 5, 1.75f);

    companion object {
        fun fromString(value: String): CardRarity =
            entries.find { it.name.equals(value, ignoreCase = true) } ?: COMMON
    }
}
