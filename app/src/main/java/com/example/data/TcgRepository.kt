package com.example.data

import com.example.model.CardInventoryStatus
import com.example.model.PerformancePart
import com.example.model.UserCard
import com.example.model.VehicleDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class TcgRepository(
    private val cardDao: UserCardDao
) {
    private val dateFormat = SimpleDateFormat("MMM d, yyyy • h:mm:ss a", Locale.US)

    val garageCards: Flow<List<UserCard>> = cardDao.getCardsByStatus("IN_GARAGE").map { list ->
        list.mapNotNull { it.toDomain() }
    }

    val unvaultedCards: Flow<List<UserCard>> = cardDao.getCardsByStatus("UNVAULTED_FOR_SALE").map { list ->
        list.mapNotNull { it.toDomain() }
    }

    val allCards: Flow<List<UserCard>> = cardDao.getAllCards().map { list ->
        list.mapNotNull { it.toDomain() }
    }

    suspend fun getCardById(instanceId: String): UserCard? {
        return cardDao.getCardById(instanceId)?.toDomain()
    }

    suspend fun scanOrRegisterCard(qrPayload: String): Result<UserCard> {
        val parsed = VehicleDatabase.parsePayload(qrPayload)
            ?: return Result.failure(IllegalArgumentException("Unrecognized card QR code format. Please check the code or try manual entry."))

        if (parsed.isTransfer && parsed.transferToken != null) {
            return claimTradeTransfer(parsed.carModel.modelId, parsed.serialNumber, parsed.transferToken)
        }

        val now = System.currentTimeMillis()
        val formattedDate = dateFormat.format(Date(now))

        val existing = cardDao.findCardByModelAndSerial(parsed.carModel.modelId, parsed.serialNumber)
        val entityToSave = if (existing != null) {
            existing.copy(
                scannedAtTimestamp = now,
                formattedScanDate = formattedDate,
                status = "IN_GARAGE",
                transferToken = null
            )
        } else {
            UserCardEntity(
                instanceId = UUID.randomUUID().toString(),
                modelId = parsed.carModel.modelId,
                serialNumber = parsed.serialNumber,
                scannedAtTimestamp = now,
                formattedScanDate = formattedDate,
                upgradeStage = 0,
                ecuLevel = 0,
                turboLevel = 0,
                tireLevel = 0,
                aeroLevel = 0,
                weightReductionLevel = 0,
                status = "IN_GARAGE"
            )
        }

        cardDao.insertCard(entityToSave)
        val domain = entityToSave.toDomain()
            ?: return Result.failure(IllegalStateException("Failed to load vehicle model data."))

        return Result.success(domain)
    }

    suspend fun upgradeCard(instanceId: String, part: PerformancePart): Result<UserCard> {
        val entity = cardDao.getCardById(instanceId)
            ?: return Result.failure(NoSuchElementException("Card not found in garage."))

        val currentLevel = when (part) {
            PerformancePart.ECU_TUNING -> entity.ecuLevel
            PerformancePart.TURBO_INDUCTION -> entity.turboLevel
            PerformancePart.RACING_TIRES -> entity.tireLevel
            PerformancePart.AERO_PACKAGE -> entity.aeroLevel
            PerformancePart.WEIGHT_REDUCTION -> entity.weightReductionLevel
        }

        if (currentLevel >= part.maxLevel) {
            return Result.failure(IllegalStateException("${part.title} is already maxed at Level ${part.maxLevel}."))
        }

        val updatedEntity = when (part) {
            PerformancePart.ECU_TUNING -> entity.copy(ecuLevel = currentLevel + 1, upgradeStage = entity.upgradeStage + 1)
            PerformancePart.TURBO_INDUCTION -> entity.copy(turboLevel = currentLevel + 1, upgradeStage = entity.upgradeStage + 1)
            PerformancePart.RACING_TIRES -> entity.copy(tireLevel = currentLevel + 1, upgradeStage = entity.upgradeStage + 1)
            PerformancePart.AERO_PACKAGE -> entity.copy(aeroLevel = currentLevel + 1, upgradeStage = entity.upgradeStage + 1)
            PerformancePart.WEIGHT_REDUCTION -> entity.copy(weightReductionLevel = currentLevel + 1, upgradeStage = entity.upgradeStage + 1)
        }

        cardDao.updateCard(updatedEntity)
        val domain = updatedEntity.toDomain()
            ?: return Result.failure(IllegalStateException("Failed to map updated vehicle."))

        return Result.success(domain)
    }

    suspend fun unvaultCardForTradeOrSale(instanceId: String): Result<UserCard> {
        val entity = cardDao.getCardById(instanceId)
            ?: return Result.failure(NoSuchElementException("Card not found."))

        val now = System.currentTimeMillis()
        val token = "TX-" + UUID.randomUUID().toString().take(8).uppercase()
        val updated = entity.copy(
            status = "UNVAULTED_FOR_SALE",
            transferToken = token,
            unvaultedTimestamp = now
        )
        cardDao.updateCard(updated)
        val domain = updated.toDomain()
            ?: return Result.failure(IllegalStateException("Failed to unvault card."))
        return Result.success(domain)
    }

    suspend fun revaultCardToGarage(instanceId: String): Result<UserCard> {
        val entity = cardDao.getCardById(instanceId)
            ?: return Result.failure(NoSuchElementException("Card not found."))

        val updated = entity.copy(
            status = "IN_GARAGE",
            transferToken = null,
            unvaultedTimestamp = null
        )
        cardDao.updateCard(updated)
        val domain = updated.toDomain()
            ?: return Result.failure(IllegalStateException("Failed to revault card."))
        return Result.success(domain)
    }

    private suspend fun claimTradeTransfer(modelId: String, serialNumber: String, token: String): Result<UserCard> {
        val now = System.currentTimeMillis()
        val formattedDate = dateFormat.format(Date(now))
        val existing = cardDao.findCardByModelAndSerial(modelId, serialNumber)

        val entityToSave = existing?.copy(
            status = "IN_GARAGE",
            transferToken = null,
            scannedAtTimestamp = now,
            formattedScanDate = "$formattedDate (Traded In)"
        ) ?: UserCardEntity(
            instanceId = UUID.randomUUID().toString(),
            modelId = modelId,
            serialNumber = serialNumber,
            scannedAtTimestamp = now,
            formattedScanDate = "$formattedDate (P2P Trade In)",
            upgradeStage = 1,
            ecuLevel = 1,
            turboLevel = 0,
            tireLevel = 1,
            aeroLevel = 0,
            weightReductionLevel = 0,
            status = "IN_GARAGE",
            transferToken = null
        )

        cardDao.insertCard(entityToSave)
        val domain = entityToSave.toDomain()
            ?: return Result.failure(IllegalStateException("Failed to import traded card."))
        return Result.success(domain)
    }

    suspend fun applyLuckyBoxUpgrade(instanceId: String, part: PerformancePart?): Result<Pair<UserCard, String>> {
        val entity = cardDao.getCardById(instanceId)
            ?: return Result.failure(NoSuchElementException("Card not found in garage."))

        // If part is specified, upgrade that part; otherwise choose lowest level part or ECU
        val targetPart = part ?: PerformancePart.entries.minByOrNull {
            when (it) {
                PerformancePart.ECU_TUNING -> entity.ecuLevel
                PerformancePart.TURBO_INDUCTION -> entity.turboLevel
                PerformancePart.RACING_TIRES -> entity.tireLevel
                PerformancePart.AERO_PACKAGE -> entity.aeroLevel
                PerformancePart.WEIGHT_REDUCTION -> entity.weightReductionLevel
            }
        } ?: PerformancePart.ECU_TUNING

        val currentLevel = when (targetPart) {
            PerformancePart.ECU_TUNING -> entity.ecuLevel
            PerformancePart.TURBO_INDUCTION -> entity.turboLevel
            PerformancePart.RACING_TIRES -> entity.tireLevel
            PerformancePart.AERO_PACKAGE -> entity.aeroLevel
            PerformancePart.WEIGHT_REDUCTION -> entity.weightReductionLevel
        }

        // Lucky box allows bonus overclocking beyond normal limit
        val newLevel = currentLevel + 1

        val updatedEntity = when (targetPart) {
            PerformancePart.ECU_TUNING -> entity.copy(ecuLevel = newLevel, upgradeStage = entity.upgradeStage + 1)
            PerformancePart.TURBO_INDUCTION -> entity.copy(turboLevel = newLevel, upgradeStage = entity.upgradeStage + 1)
            PerformancePart.RACING_TIRES -> entity.copy(tireLevel = newLevel, upgradeStage = entity.upgradeStage + 1)
            PerformancePart.AERO_PACKAGE -> entity.copy(aeroLevel = newLevel, upgradeStage = entity.upgradeStage + 1)
            PerformancePart.WEIGHT_REDUCTION -> entity.copy(weightReductionLevel = newLevel, upgradeStage = entity.upgradeStage + 1)
        }

        cardDao.insertCard(updatedEntity)
        val domain = updatedEntity.toDomain()
            ?: return Result.failure(IllegalStateException("Failed to load vehicle model data."))

        val bonusSummary = if (part == null) "Quantum Overclock applied! ${targetPart.title} boosted to Stage $newLevel!"
                           else "${targetPart.title} upgraded to Stage $newLevel!"

        return Result.success(Pair(domain, bonusSummary))
    }

    suspend fun clearAllCards() {
        cardDao.clearAllCards()
    }

    private fun UserCardEntity.toDomain(): UserCard? {
        val model = VehicleDatabase.findById(modelId) ?: return null
        val statusEnum = when (status) {
            "UNVAULTED_FOR_SALE" -> CardInventoryStatus.UNVAULTED_FOR_SALE
            "TRADED_AWAY" -> CardInventoryStatus.TRADED_AWAY
            else -> CardInventoryStatus.IN_GARAGE
        }
        return UserCard(
            instanceId = instanceId,
            modelId = modelId,
            serialNumber = serialNumber,
            scannedAtTimestamp = scannedAtTimestamp,
            formattedScanDate = formattedScanDate,
            upgradeStage = upgradeStage,
            ecuLevel = ecuLevel,
            turboLevel = turboLevel,
            tireLevel = tireLevel,
            aeroLevel = aeroLevel,
            weightReductionLevel = weightReductionLevel,
            status = statusEnum,
            transferToken = transferToken,
            unvaultedTimestamp = unvaultedTimestamp,
            carModel = model
        )
    }
}
