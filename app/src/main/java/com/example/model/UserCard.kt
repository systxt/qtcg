package com.example.model

enum class CardInventoryStatus(val label: String) {
    IN_GARAGE("In Digital Garage"),
    UNVAULTED_FOR_SALE("Unvaulted (Trade / For Sale)"),
    TRADED_AWAY("Transferred Out")
}

data class UserCard(
    val instanceId: String,
    val modelId: String,
    val serialNumber: String,
    val scannedAtTimestamp: Long,
    val formattedScanDate: String,
    val upgradeStage: Int = 0,
    val ecuLevel: Int = 0,
    val turboLevel: Int = 0,
    val tireLevel: Int = 0,
    val aeroLevel: Int = 0,
    val weightReductionLevel: Int = 0,
    val status: CardInventoryStatus = CardInventoryStatus.IN_GARAGE,
    val transferToken: String? = null,
    val unvaultedTimestamp: Long? = null,
    val carModel: CarModel
) {
    // Dynamic stats incorporating tuning upgrades
    val currentHp: Int
        get() = carModel.baseHp + 
                (ecuLevel * PerformancePart.ECU_TUNING.hpBonusPerLevel) +
                (turboLevel * PerformancePart.TURBO_INDUCTION.hpBonusPerLevel) +
                (aeroLevel * PerformancePart.AERO_PACKAGE.hpBonusPerLevel)

    val currentTopSpeedMph: Int
        get() = carModel.topSpeedMph +
                (ecuLevel * PerformancePart.ECU_TUNING.topSpeedBonusPerLevel) +
                (turboLevel * PerformancePart.TURBO_INDUCTION.topSpeedBonusPerLevel) +
                (aeroLevel * PerformancePart.AERO_PACKAGE.topSpeedBonusPerLevel) +
                (weightReductionLevel * PerformancePart.WEIGHT_REDUCTION.topSpeedBonusPerLevel)

    val currentZeroToSixtySec: Float
        get() {
            val reduction = (ecuLevel * PerformancePart.ECU_TUNING.zeroToSixtyReductionPerLevel) +
                    (turboLevel * PerformancePart.TURBO_INDUCTION.zeroToSixtyReductionPerLevel) +
                    (tireLevel * PerformancePart.RACING_TIRES.zeroToSixtyReductionPerLevel) +
                    (weightReductionLevel * PerformancePart.WEIGHT_REDUCTION.zeroToSixtyReductionPerLevel)
            return (carModel.zeroToSixtySec - reduction).coerceAtLeast(1.4f)
        }

    val currentHandlingG: Float
        get() {
            val boost = (tireLevel * PerformancePart.RACING_TIRES.handlingBonusPerLevel) +
                    (aeroLevel * PerformancePart.AERO_PACKAGE.handlingBonusPerLevel) +
                    (weightReductionLevel * PerformancePart.WEIGHT_REDUCTION.handlingBonusPerLevel)
            return (carModel.handlingG + boost).coerceAtMost(2.5f)
        }

    val totalUpgradeLevels: Int
        get() = ecuLevel + turboLevel + tireLevel + aeroLevel + weightReductionLevel

    val performanceRating: Int
        get() {
            val speedFactor = currentTopSpeedMph * 1.5f
            val hpFactor = currentHp * 0.45f
            val accelFactor = (6.0f - currentZeroToSixtySec.coerceIn(1.4f, 6.0f)) * 80f
            val handlingFactor = currentHandlingG * 155f
            return ((speedFactor + hpFactor + accelFactor + handlingFactor) / 4f).toInt()
        }

    // QR Payload for this physical card
    val physicalQrPayload: String
        get() = "QUANTUMTCG://CARD?id=${carModel.modelId}&serial=$serialNumber&code=${carModel.qrCodeKey}"

    // Exported P2P Trade payload when unvaulted
    val tradeTransferQrPayload: String
        get() = "QUANTUMTCG://TRANSFER?token=${transferToken ?: instanceId}&id=${carModel.modelId}&serial=$serialNumber"
}
