package com.example.data

import android.util.Log
import com.example.model.CardInventoryStatus
import com.example.model.PerformancePart
import com.example.model.UserAccount
import com.example.model.UserCard
import com.example.model.VehicleDatabase
import io.appwrite.ID
import io.appwrite.Permission
import io.appwrite.Query
import io.appwrite.Role
import io.appwrite.exceptions.AppwriteException
import io.appwrite.models.Document
import io.appwrite.services.Databases
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class AppwriteTcgRepository(
    private val databases: Databases,
    private val authUser: AppwriteAuthUser
) {
    private val databaseId: String get() = AppwriteClientProvider.databaseId
    private val profilesCollectionId: String get() = AppwriteClientProvider.profilesCollectionId
    private val cardsCollectionId: String get() = AppwriteClientProvider.cardsCollectionId

    private val dateFormat = SimpleDateFormat("MMM d, yyyy • h:mm:ss a", Locale.US)

    private fun ownerPermissions(): List<String> = listOf(
        Permission.read(Role.user(authUser.uid)),
        Permission.update(Role.user(authUser.uid)),
        Permission.delete(Role.user(authUser.uid))
    )

    private val defaultAccount = UserAccount(
        userId = authUser.uid,
        email = authUser.email,
        username = authUser.name.trim().takeIf { it.length >= 2 }?.take(30)
            ?: authUser.email.substringBefore("@").takeIf { it.length >= 2 }?.take(30)
            ?: "Driver",
        isCloudSynced = true,
        authProvider = authUser.provider
    )

    private val _userAccount = MutableStateFlow<UserAccount?>(defaultAccount)
    val userAccount: StateFlow<UserAccount?> = _userAccount.asStateFlow()

    private val _cards = MutableStateFlow<List<UserCard>>(emptyList())
    val cards: StateFlow<List<UserCard>> = _cards.asStateFlow()

    private val _luckyBoxesOpened = MutableStateFlow(0)
    val luckyBoxesOpened: StateFlow<Int> = _luckyBoxesOpened.asStateFlow()

    private val _statBattlesWon = MutableStateFlow(0)
    val statBattlesWon: StateFlow<Int> = _statBattlesWon.asStateFlow()

    private val _statBattlesPlayed = MutableStateFlow(0)
    val statBattlesPlayed: StateFlow<Int> = _statBattlesPlayed.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _cloudError = MutableStateFlow<String?>(null)
    val cloudError: StateFlow<String?> = _cloudError.asStateFlow()

    suspend fun initializeUserData(): Result<Unit> {
        _isLoading.value = true
        _cloudError.value = null
        return try {
            ensureUserProfile()
            refreshCards()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load Appwrite user data: ${e.message}", e)
            val msg = e.message ?: "Unable to sync with Appwrite Database."
            _cloudError.value = msg
            Result.failure(e)
        } finally {
            _isLoading.value = false
        }
    }

    private suspend fun ensureUserProfile() {
        val doc = try {
            databases.getDocument(
                databaseId = databaseId,
                collectionId = profilesCollectionId,
                documentId = authUser.uid
            )
        } catch (e: AppwriteException) {
            if (e.code == 404) {
                val cleanName = defaultAccount.username
                databases.createDocument(
                    databaseId = databaseId,
                    collectionId = profilesCollectionId,
                    documentId = authUser.uid,
                    data = mapOf(
                        "userId" to authUser.uid,
                        "username" to cleanName,
                        "authProvider" to authUser.provider.take(30),
                        "luckyBoxesOpened" to 0,
                        "statBattlesWon" to 0,
                        "statBattlesPlayed" to 0
                    ),
                    permissions = ownerPermissions()
                )
            } else {
                throw e
            }
        }
        applyProfileDocument(doc)
    }

    suspend fun refreshCards() {
        val response = databases.listDocuments(
            databaseId = databaseId,
            collectionId = cardsCollectionId,
            queries = listOf(
                Query.equal("userId", authUser.uid),
                Query.orderDesc("scannedAtTimestamp"),
                Query.limit(100)
            )
        )
        _cards.value = response.documents.mapNotNull { it.toUserCard() }
    }

    suspend fun updateUsername(newUsername: String): Result<String> {
        val cleaned = newUsername.trim()
        if (cleaned.length < 2 || cleaned.length > 30) {
            return Result.failure(IllegalArgumentException("Username must be between 2 and 30 characters."))
        }
        return try {
            val updated = databases.updateDocument(
                databaseId = databaseId,
                collectionId = profilesCollectionId,
                documentId = authUser.uid,
                data = mapOf("username" to cleaned)
            )
            applyProfileDocument(updated)
            Result.success(cleaned)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update username: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun triggerBackupSync(): Result<Unit> {
        return try {
            ensureUserProfile()
            refreshCards()
            _userAccount.value = _userAccount.value?.copy(lastBackupTimestamp = System.currentTimeMillis())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Cloud sync failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun recordLuckyBoxOpened(newTotal: Int): Result<Unit> {
        val bounded = newTotal.coerceIn(0, 1_000_000)
        return try {
            val updated = databases.updateDocument(
                databaseId = databaseId,
                collectionId = profilesCollectionId,
                documentId = authUser.uid,
                data = mapOf("luckyBoxesOpened" to bounded)
            )
            applyProfileDocument(updated)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to record Lucky Box count: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun recordStatBattleResult(newWon: Int, newPlayed: Int): Result<Unit> {
        val safePlayed = newPlayed.coerceIn(0, 1_000_000)
        val safeWon = newWon.coerceIn(0, safePlayed)
        return try {
            val updated = databases.updateDocument(
                databaseId = databaseId,
                collectionId = profilesCollectionId,
                documentId = authUser.uid,
                data = mapOf(
                    "statBattlesWon" to safeWon,
                    "statBattlesPlayed" to safePlayed
                )
            )
            applyProfileDocument(updated)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to record battle stats: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun scanOrRegisterCard(qrPayload: String): Result<UserCard> {
        val parsed = VehicleDatabase.parsePayload(qrPayload)
            ?: return Result.failure(IllegalArgumentException("Unrecognized card QR code format. Please check the code or try manual entry."))

        if (parsed.isTransfer && parsed.transferToken != null) {
            return claimTradeTransfer(parsed.carModel.modelId, parsed.serialNumber)
        }

        val now = System.currentTimeMillis()
        val formattedDate = dateFormat.format(Date(now)).take(80)

        return try {
            val existing = databases.listDocuments(
                databaseId = databaseId,
                collectionId = cardsCollectionId,
                queries = listOf(
                    Query.equal("userId", authUser.uid),
                    Query.equal("modelId", parsed.carModel.modelId),
                    Query.equal("serialNumber", parsed.serialNumber),
                    Query.limit(1)
                )
            ).documents.firstOrNull()

            val savedDoc = if (existing != null) {
                databases.updateDocument(
                    databaseId = databaseId,
                    collectionId = cardsCollectionId,
                    documentId = existing.id,
                    data = mapOf(
                        "scannedAtTimestamp" to now,
                        "formattedScanDate" to formattedDate,
                        "status" to CardInventoryStatus.IN_GARAGE.name,
                        "transferToken" to "",
                        "unvaultedTimestamp" to 0L
                    )
                )
            } else {
                databases.createDocument(
                    databaseId = databaseId,
                    collectionId = cardsCollectionId,
                    documentId = ID.unique(),
                    data = mapOf(
                        "userId" to authUser.uid,
                        "modelId" to parsed.carModel.modelId,
                        "serialNumber" to parsed.serialNumber,
                        "scannedAtTimestamp" to now,
                        "formattedScanDate" to formattedDate,
                        "upgradeStage" to 0,
                        "ecuLevel" to 0,
                        "turboLevel" to 0,
                        "tireLevel" to 0,
                        "aeroLevel" to 0,
                        "weightReductionLevel" to 0,
                        "status" to CardInventoryStatus.IN_GARAGE.name
                    ),
                    permissions = ownerPermissions()
                )
            }

            val card = savedDoc.toUserCard()
                ?: return Result.failure(IllegalStateException("Failed to map scanned vehicle card."))
            upsertLocalCard(card)
            Result.success(card)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to scan/register card: ${e.message}", e)
            Result.failure(e)
        }
    }

    private suspend fun claimTradeTransfer(modelId: String, serialNumber: String): Result<UserCard> {
        val now = System.currentTimeMillis()
        val formattedDate = dateFormat.format(Date(now))
        if (VehicleDatabase.findById(modelId) == null) {
            return Result.failure(IllegalStateException("Unknown vehicle model in transfer payload."))
        }

        return try {
            val existing = databases.listDocuments(
                databaseId = databaseId,
                collectionId = cardsCollectionId,
                queries = listOf(
                    Query.equal("userId", authUser.uid),
                    Query.equal("modelId", modelId),
                    Query.equal("serialNumber", serialNumber),
                    Query.limit(1)
                )
            ).documents.firstOrNull()

            val savedDoc = if (existing != null) {
                databases.updateDocument(
                    databaseId = databaseId,
                    collectionId = cardsCollectionId,
                    documentId = existing.id,
                    data = mapOf(
                        "scannedAtTimestamp" to now,
                        "formattedScanDate" to "$formattedDate (Traded In)".take(80),
                        "status" to CardInventoryStatus.IN_GARAGE.name,
                        "transferToken" to "",
                        "unvaultedTimestamp" to 0L
                    )
                )
            } else {
                databases.createDocument(
                    databaseId = databaseId,
                    collectionId = cardsCollectionId,
                    documentId = ID.unique(),
                    data = mapOf(
                        "userId" to authUser.uid,
                        "modelId" to modelId,
                        "serialNumber" to serialNumber,
                        "scannedAtTimestamp" to now,
                        "formattedScanDate" to "$formattedDate (P2P Trade In)".take(80),
                        "upgradeStage" to 1,
                        "ecuLevel" to 1,
                        "turboLevel" to 0,
                        "tireLevel" to 1,
                        "aeroLevel" to 0,
                        "weightReductionLevel" to 0,
                        "status" to CardInventoryStatus.IN_GARAGE.name
                    ),
                    permissions = ownerPermissions()
                )
            }

            val card = savedDoc.toUserCard()
                ?: return Result.failure(IllegalStateException("Failed to import traded card."))
            upsertLocalCard(card)
            Result.success(card)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to claim traded card: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun upgradeCard(instanceId: String, part: PerformancePart): Result<UserCard> {
        val card = _cards.value.find { it.instanceId == instanceId }
            ?: return Result.failure(NoSuchElementException("Card not found in garage."))

        val currentLevel = when (part) {
            PerformancePart.ECU_TUNING -> card.ecuLevel
            PerformancePart.TURBO_INDUCTION -> card.turboLevel
            PerformancePart.RACING_TIRES -> card.tireLevel
            PerformancePart.AERO_PACKAGE -> card.aeroLevel
            PerformancePart.WEIGHT_REDUCTION -> card.weightReductionLevel
        }
        if (currentLevel >= part.maxLevel) {
            return Result.failure(IllegalStateException("${part.title} is already maxed at Level ${part.maxLevel}."))
        }

        val updatedCard = when (part) {
            PerformancePart.ECU_TUNING -> card.copy(ecuLevel = currentLevel + 1, upgradeStage = (card.upgradeStage + 1).coerceAtMost(100))
            PerformancePart.TURBO_INDUCTION -> card.copy(turboLevel = currentLevel + 1, upgradeStage = (card.upgradeStage + 1).coerceAtMost(100))
            PerformancePart.RACING_TIRES -> card.copy(tireLevel = currentLevel + 1, upgradeStage = (card.upgradeStage + 1).coerceAtMost(100))
            PerformancePart.AERO_PACKAGE -> card.copy(aeroLevel = currentLevel + 1, upgradeStage = (card.upgradeStage + 1).coerceAtMost(100))
            PerformancePart.WEIGHT_REDUCTION -> card.copy(weightReductionLevel = currentLevel + 1, upgradeStage = (card.upgradeStage + 1).coerceAtMost(100))
        }

        return try {
            databases.updateDocument(
                databaseId = databaseId,
                collectionId = cardsCollectionId,
                documentId = instanceId,
                data = mapOf(
                    "upgradeStage" to updatedCard.upgradeStage,
                    "ecuLevel" to updatedCard.ecuLevel,
                    "turboLevel" to updatedCard.turboLevel,
                    "tireLevel" to updatedCard.tireLevel,
                    "aeroLevel" to updatedCard.aeroLevel,
                    "weightReductionLevel" to updatedCard.weightReductionLevel
                )
            )
            upsertLocalCard(updatedCard)
            Result.success(updatedCard)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to upgrade card: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun applyLuckyBoxUpgrade(instanceId: String, part: PerformancePart?): Result<Pair<UserCard, String>> {
        val card = _cards.value.find { it.instanceId == instanceId }
            ?: return Result.failure(NoSuchElementException("Card not found in garage."))

        val targetPart = part ?: PerformancePart.entries.minByOrNull {
            when (it) {
                PerformancePart.ECU_TUNING -> card.ecuLevel
                PerformancePart.TURBO_INDUCTION -> card.turboLevel
                PerformancePart.RACING_TIRES -> card.tireLevel
                PerformancePart.AERO_PACKAGE -> card.aeroLevel
                PerformancePart.WEIGHT_REDUCTION -> card.weightReductionLevel
            }
        } ?: PerformancePart.ECU_TUNING

        val currentLevel = when (targetPart) {
            PerformancePart.ECU_TUNING -> card.ecuLevel
            PerformancePart.TURBO_INDUCTION -> card.turboLevel
            PerformancePart.RACING_TIRES -> card.tireLevel
            PerformancePart.AERO_PACKAGE -> card.aeroLevel
            PerformancePart.WEIGHT_REDUCTION -> card.weightReductionLevel
        }

        if (currentLevel >= 20) {
            return Result.failure(IllegalStateException("${targetPart.title} has reached the maximum overclock cap (Stage 20)."))
        }

        val newLevel = (currentLevel + 1).coerceAtMost(20)
        val newStage = (card.upgradeStage + 1).coerceAtMost(100)

        val updatedCard = when (targetPart) {
            PerformancePart.ECU_TUNING -> card.copy(ecuLevel = newLevel, upgradeStage = newStage)
            PerformancePart.TURBO_INDUCTION -> card.copy(turboLevel = newLevel, upgradeStage = newStage)
            PerformancePart.RACING_TIRES -> card.copy(tireLevel = newLevel, upgradeStage = newStage)
            PerformancePart.AERO_PACKAGE -> card.copy(aeroLevel = newLevel, upgradeStage = newStage)
            PerformancePart.WEIGHT_REDUCTION -> card.copy(weightReductionLevel = newLevel, upgradeStage = newStage)
        }

        return try {
            databases.updateDocument(
                databaseId = databaseId,
                collectionId = cardsCollectionId,
                documentId = instanceId,
                data = mapOf(
                    "upgradeStage" to updatedCard.upgradeStage,
                    "ecuLevel" to updatedCard.ecuLevel,
                    "turboLevel" to updatedCard.turboLevel,
                    "tireLevel" to updatedCard.tireLevel,
                    "aeroLevel" to updatedCard.aeroLevel,
                    "weightReductionLevel" to updatedCard.weightReductionLevel
                )
            )
            upsertLocalCard(updatedCard)
            val bonusSummary = if (part == null) {
                "Quantum Overclock applied! ${targetPart.title} boosted to Stage $newLevel!"
            } else {
                "${targetPart.title} upgraded to Stage $newLevel!"
            }
            Result.success(Pair(updatedCard, bonusSummary))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to apply lucky box upgrade: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun unvaultCardForTradeOrSale(instanceId: String): Result<UserCard> {
        val card = _cards.value.find { it.instanceId == instanceId }
            ?: return Result.failure(NoSuchElementException("Card not found."))

        val now = System.currentTimeMillis()
        val token = "TX-" + UUID.randomUUID().toString().take(8).uppercase()

        return try {
            databases.updateDocument(
                databaseId = databaseId,
                collectionId = cardsCollectionId,
                documentId = instanceId,
                data = mapOf(
                    "status" to CardInventoryStatus.UNVAULTED_FOR_SALE.name,
                    "transferToken" to token,
                    "unvaultedTimestamp" to now
                )
            )
            val updated = card.copy(
                status = CardInventoryStatus.UNVAULTED_FOR_SALE,
                transferToken = token,
                unvaultedTimestamp = now
            )
            upsertLocalCard(updated)
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to unvault card: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun revaultCardToGarage(instanceId: String): Result<UserCard> {
        val card = _cards.value.find { it.instanceId == instanceId }
            ?: return Result.failure(NoSuchElementException("Card not found."))

        return try {
            databases.updateDocument(
                databaseId = databaseId,
                collectionId = cardsCollectionId,
                documentId = instanceId,
                data = mapOf(
                    "status" to CardInventoryStatus.IN_GARAGE.name,
                    "transferToken" to "",
                    "unvaultedTimestamp" to 0L
                )
            )
            val updated = card.copy(
                status = CardInventoryStatus.IN_GARAGE,
                transferToken = null,
                unvaultedTimestamp = null
            )
            upsertLocalCard(updated)
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to revault card: ${e.message}", e)
            Result.failure(e)
        }
    }

    private fun upsertLocalCard(card: UserCard) {
        val mutable = _cards.value.toMutableList()
        val idx = mutable.indexOfFirst { it.instanceId == card.instanceId }
        if (idx >= 0) {
            mutable[idx] = card
        } else {
            mutable.add(0, card)
        }
        _cards.value = mutable.sortedByDescending { it.scannedAtTimestamp }
    }

    private fun applyProfileDocument(doc: Document<Map<String, Any>>) {
        val data = doc.data
        val username = (data["username"] as? String)?.takeIf { it.isNotBlank() } ?: defaultAccount.username
        val provider = (data["authProvider"] as? String)?.takeIf { it.isNotBlank() } ?: authUser.provider
        val boxes = (data["luckyBoxesOpened"] as? Number)?.toInt() ?: 0
        val won = (data["statBattlesWon"] as? Number)?.toInt() ?: 0
        val played = (data["statBattlesPlayed"] as? Number)?.toInt() ?: 0

        _luckyBoxesOpened.value = boxes
        _statBattlesWon.value = won
        _statBattlesPlayed.value = played
        _userAccount.value = UserAccount(
            userId = authUser.uid,
            email = authUser.email,
            username = username,
            isCloudSynced = true,
            authProvider = provider,
            lastBackupTimestamp = System.currentTimeMillis()
        )
    }

    private fun Document<Map<String, Any>>.toUserCard(): UserCard? {
        val modelId = data["modelId"] as? String ?: return null
        val model = VehicleDatabase.findById(modelId) ?: return null
        val serialNumber = data["serialNumber"] as? String ?: return null
        val scannedAt = (data["scannedAtTimestamp"] as? Number)?.toLong() ?: 0L
        val formattedDate = data["formattedScanDate"] as? String ?: ""
        val statusRaw = data["status"] as? String ?: CardInventoryStatus.IN_GARAGE.name
        val statusEnum = enumValues<CardInventoryStatus>().firstOrNull { it.name == statusRaw }
            ?: CardInventoryStatus.IN_GARAGE
        val rawToken = (data["transferToken"] as? String)?.takeIf { it.isNotBlank() }
        val rawUnvaulted = (data["unvaultedTimestamp"] as? Number)?.toLong()?.takeIf { it > 0L }

        return UserCard(
            instanceId = id,
            modelId = modelId,
            serialNumber = serialNumber,
            scannedAtTimestamp = scannedAt,
            formattedScanDate = formattedDate,
            upgradeStage = (data["upgradeStage"] as? Number)?.toInt() ?: 0,
            ecuLevel = (data["ecuLevel"] as? Number)?.toInt() ?: 0,
            turboLevel = (data["turboLevel"] as? Number)?.toInt() ?: 0,
            tireLevel = (data["tireLevel"] as? Number)?.toInt() ?: 0,
            aeroLevel = (data["aeroLevel"] as? Number)?.toInt() ?: 0,
            weightReductionLevel = (data["weightReductionLevel"] as? Number)?.toInt() ?: 0,
            status = statusEnum,
            transferToken = rawToken,
            unvaultedTimestamp = rawUnvaulted,
            carModel = model
        )
    }

    private companion object {
        const val TAG = "AppwriteRepo"
    }
}
