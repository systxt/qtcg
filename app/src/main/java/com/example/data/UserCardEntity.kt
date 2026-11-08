package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_cards")
data class UserCardEntity(
    @PrimaryKey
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
    val status: String = "IN_GARAGE", // IN_GARAGE, UNVAULTED_FOR_SALE, TRADED_AWAY
    val transferToken: String? = null,
    val unvaultedTimestamp: Long? = null
)
