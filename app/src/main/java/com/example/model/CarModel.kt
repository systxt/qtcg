package com.example.model

data class CarModel(
    val modelId: String,
    val make: String,
    val model: String,
    val year: Int,
    val category: CarCategory,
    val tier: CardTier,
    val baseHp: Int,
    val topSpeedMph: Int,
    val zeroToSixtySec: Float,
    val handlingG: Float,
    val weightLbs: Int,
    val drivetrain: String,
    val engineType: String,
    val rarity: CardRarity,
    val accentHex: String,
    val description: String,
    val qrCodeKey: String,
    val serialPrefix: String,
    val editionTotal: Int,
    val baseMarketValueUsd: Double
) {
    val fullName: String get() = "$year $make $model"
    
    // Overall performance index rating (0 - 999)
    val baseRating: Int
        get() {
            val speedFactor = topSpeedMph * 1.5f
            val hpFactor = baseHp * 0.45f
            val accelFactor = (6.0f - zeroToSixtySec.coerceIn(1.8f, 6.0f)) * 75f
            val handlingFactor = handlingG * 150f
            return ((speedFactor + hpFactor + accelFactor + handlingFactor) / 4f).toInt()
        }
}
