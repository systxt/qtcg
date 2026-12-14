package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BrightRed
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.LegendaryGold
import com.example.ui.theme.RacingRed

enum class MinigameView(val title: String) {
    MENU("ARCADE MENU"),
    LUCKY_BOX("LUCKY BOX"),
    STAT_BATTLE("STAT BATTLE")
}

enum class MinigameTab(val title: String) {
    LUCKY_BOX("LUCKY BOX"),
    STAT_BATTLE("STAT BATTLE")
}

data class LuckyBoxReward(
    val boxIndex: Int, // 0..5
    val title: String,
    val description: String,
    val part: PerformancePart?,
    val isOverclock: Boolean = false,
    val hpBonusDisplay: String,
    val speedBonusDisplay: String,
    val badgeColor: Color = RacingRed
) {
    companion object {
        fun generateRandomBoxes(): List<LuckyBoxReward> {
            val possibleTemplates = listOf(
                LuckyBoxReward(
                    boxIndex = 0,
                    title = "Stage 2 ECU Remap",
                    description = "High-pressure fuel injection & boost curve tuning",
                    part = PerformancePart.ECU_TUNING,
                    isOverclock = false,
                    hpBonusDisplay = "+25 HP",
                    speedBonusDisplay = "+4 MPH",
                    badgeColor = RacingRed
                ),
                LuckyBoxReward(
                    boxIndex = 1,
                    title = "Twin Turbo Overboost",
                    description = "Forced induction ball-bearing turbo kit upgrade",
                    part = PerformancePart.TURBO_INDUCTION,
                    isOverclock = false,
                    hpBonusDisplay = "+45 HP",
                    speedBonusDisplay = "+8 MPH",
                    badgeColor = CrimsonRed
                ),
                LuckyBoxReward(
                    boxIndex = 2,
                    title = "Competition Slicks",
                    description = "Soft racing compound for instantaneous lateral grip",
                    part = PerformancePart.RACING_TIRES,
                    isOverclock = false,
                    hpBonusDisplay = "-0.15s 0-60",
                    speedBonusDisplay = "+0.06 G",
                    badgeColor = LegendaryGold
                ),
                LuckyBoxReward(
                    boxIndex = 3,
                    title = "Active Carbon Aero Wing",
                    description = "Downforce splitter & drag-reduction active wing",
                    part = PerformancePart.AERO_PACKAGE,
                    isOverclock = false,
                    hpBonusDisplay = "+5 HP",
                    speedBonusDisplay = "+0.08 G",
                    badgeColor = Color(0xFF60A5FA)
                ),
                LuckyBoxReward(
                    boxIndex = 4,
                    title = "Chassis Weight Reduction",
                    description = "Dry carbon body panels & stripped interior lightening",
                    part = PerformancePart.WEIGHT_REDUCTION,
                    isOverclock = false,
                    hpBonusDisplay = "-0.10s 0-60",
                    speedBonusDisplay = "+3 MPH",
                    badgeColor = Color(0xFFA78BFA)
                ),
                LuckyBoxReward(
                    boxIndex = 5,
                    title = "QUANTUM OVERCLOCK",
                    description = "Jackpot supercharge overclocking all vehicle subsystems",
                    part = null,
                    isOverclock = true,
                    hpBonusDisplay = "+50 HP",
                    speedBonusDisplay = "+10 MPH",
                    badgeColor = LegendaryGold
                )
            )

            // Shuffle rewards across the 6 boxes (boxIndex 0..5)
            val shuffled = possibleTemplates.shuffled()
            return shuffled.mapIndexed { idx, item ->
                item.copy(boxIndex = idx)
            }
        }
    }
}

data class RivalSquad(
    val id: String,
    val name: String,
    val subtitle: String,
    val difficulty: String,
    val badgeColor: Color,
    val carModelIds: List<String>
) {
    val carModels: List<CarModel>
        get() = carModelIds.mapNotNull { VehicleDatabase.findById(it) }

    val totalHp: Int
        get() = carModels.sumOf { it.baseHp }

    val totalTopSpeedMph: Int
        get() = carModels.sumOf { it.topSpeedMph }

    val avgZeroToSixtySec: Float
        get() = if (carModels.isEmpty()) 0f else carModels.map { it.zeroToSixtySec }.average().toFloat()

    val avgHandlingG: Float
        get() = if (carModels.isEmpty()) 0f else carModels.map { it.handlingG }.average().toFloat()

    val totalBattleScore: Int
        get() = ((totalTopSpeedMph * 1.2f) + (totalHp * 0.4f) + ((6.0f - avgZeroToSixtySec) * 70f) + (avgHandlingG * 140f)).toInt()

    companion object {
        val ALL_RIVALS: List<RivalSquad> = listOf(
            RivalSquad(
                id = "rookie_syndicate",
                name = "Nightfall Drifters",
                subtitle = "JDM & Muscle street tuning squad",
                difficulty = "Rookie",
                badgeColor = Color(0xFF34D399),
                carModelIds = listOf("mazda-rx7-fd", "toyota-supra-mk4", "ford-bronco-raptor")
            ),
            RivalSquad(
                id = "pro_championship",
                name = "Apex Track Club",
                subtitle = "Precision GT race track team",
                difficulty = "Pro",
                badgeColor = Color(0xFF60A5FA),
                carModelIds = listOf("porsche-911-gt3rs", "chevrolet-corvette-z06", "nissan-skyline-gtr-r34")
            ),
            RivalSquad(
                id = "legendary_hypercar",
                name = "Redline Syndicate",
                subtitle = "Top-tier hypercar vanguard",
                difficulty = "Legendary",
                badgeColor = LegendaryGold,
                carModelIds = listOf("bugatti-chiron-pur-sport", "koenigsegg-jesko-absolut", "ferrari-sf90-stradale")
            )
        )
    }
}

data class StatBattleRound(
    val categoryName: String,
    val playerValueFormatted: String,
    val rivalValueFormatted: String,
    val isPlayerWin: Boolean,
    val isTie: Boolean = false,
    val unit: String
)

data class StatBattleResult(
    val playerWins: Int,
    val rivalWins: Int,
    val rounds: List<StatBattleRound>,
    val isOverallWin: Boolean,
    val playerTotalRating: Int,
    val rivalTotalRating: Int
)
