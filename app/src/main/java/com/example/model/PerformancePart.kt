package com.example.model

enum class PerformancePart(
    val title: String,
    val description: String,
    val maxLevel: Int,
    val hpBonusPerLevel: Int,
    val topSpeedBonusPerLevel: Int,
    val zeroToSixtyReductionPerLevel: Float,
    val handlingBonusPerLevel: Float
) {
    ECU_TUNING(
        title = "ECU Stage Flash",
        description = "Remaps fuel injection and boost curves for explosive torque",
        maxLevel = 5,
        hpBonusPerLevel = 25,
        topSpeedBonusPerLevel = 4,
        zeroToSixtyReductionPerLevel = 0.08f,
        handlingBonusPerLevel = 0.01f
    ),
    TURBO_INDUCTION(
        title = "Twin Turbo / Induction",
        description = "Forced induction kit increasing high-RPM top-end thrust",
        maxLevel = 5,
        hpBonusPerLevel = 45,
        topSpeedBonusPerLevel = 8,
        zeroToSixtyReductionPerLevel = 0.12f,
        handlingBonusPerLevel = 0.00f
    ),
    RACING_TIRES(
        title = "Competition Slicks",
        description = "Sticky soft-compound rubber for instantaneous launch and grip",
        maxLevel = 5,
        hpBonusPerLevel = 0,
        topSpeedBonusPerLevel = 1,
        zeroToSixtyReductionPerLevel = 0.15f,
        handlingBonusPerLevel = 0.06f
    ),
    AERO_PACKAGE(
        title = "Carbon Aero & Wing",
        description = "Front splitters and active rear spoiler maximizing lateral G-force",
        maxLevel = 5,
        hpBonusPerLevel = 5,
        topSpeedBonusPerLevel = -2,
        zeroToSixtyReductionPerLevel = 0.02f,
        handlingBonusPerLevel = 0.08f
    ),
    WEIGHT_REDUCTION(
        title = "Chassis Lightening",
        description = "Carbon body panels and stripped interior improving power-to-weight",
        maxLevel = 5,
        hpBonusPerLevel = 0,
        topSpeedBonusPerLevel = 3,
        zeroToSixtyReductionPerLevel = 0.10f,
        handlingBonusPerLevel = 0.04f
    )
}
