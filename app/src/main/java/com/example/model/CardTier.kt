package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BrightRed
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.DeepRed
import com.example.ui.theme.RacingRed

enum class CardTier(
    val letter: String,
    val title: String,
    val badgeColor: Color,
    val bgGlow: Color
) {
    S(
        letter = "S",
        title = "Tier S • Pinnacle",
        badgeColor = BrightRed,
        bgGlow = Color(0x33FF2E4C)
    ),
    A(
        letter = "A",
        title = "Tier A • Elite",
        badgeColor = RacingRed,
        bgGlow = Color(0x33EF4444)
    ),
    B(
        letter = "B",
        title = "Tier B • Performance",
        badgeColor = CrimsonRed,
        bgGlow = Color(0x33DC2626)
    ),
    C(
        letter = "C",
        title = "Tier C • Sport",
        badgeColor = Color(0xFFE11D48),
        bgGlow = Color(0x33E11D48)
    ),
    D(
        letter = "D",
        title = "Tier D • Entry",
        badgeColor = Color(0xFF991B1B),
        bgGlow = Color(0x33991B1B)
    );

    companion object {
        fun fromRating(rating: Int): CardTier = when {
            rating >= 880 -> S
            rating >= 780 -> A
            rating >= 680 -> B
            rating >= 580 -> C
            else -> D
        }
    }
}
