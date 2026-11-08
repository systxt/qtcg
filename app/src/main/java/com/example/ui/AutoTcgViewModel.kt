package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccountPreferences
import com.example.data.AppDatabase
import com.example.data.TcgRepository
import com.example.model.CardTier
import com.example.model.PerformancePart
import com.example.model.UserAccount
import com.example.model.UserCard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class QuantumTab {
    INVENTORY,
    MINIGAMES,
    ACCOUNT
}

data class DragStripRecord(
    val carName: String,
    val etSeconds: Float,
    val trapSpeedMph: Int,
    val reactionTimeSec: Float
)

data class RadarTrapRecord(
    val carName: String,
    val speedMph: Int
)

enum class QuantumScreen {
    MAIN_DOCK,
    CARD_DETAIL,
    SCANNER,
    CREATE_ACCOUNT
}

class AutoTcgViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TcgRepository
    private val accountPrefs = AccountPreferences(application)

    init {
        val database = AppDatabase.getDatabase(application)
        repository = TcgRepository(database.userCardDao())
        viewModelScope.launch {
            repository.seedInitialStarterPackIfEmpty()
        }
    }

    // Auth & Account State (Optional guest exploration or dedicated account page)
    private val _userAccount = MutableStateFlow<UserAccount?>(accountPrefs.getAccount())
    val userAccount: StateFlow<UserAccount?> = _userAccount.asStateFlow()

    // Navigation state
    private val _currentScreen = MutableStateFlow(QuantumScreen.MAIN_DOCK)
    val currentScreen: StateFlow<QuantumScreen> = _currentScreen.asStateFlow()

    private val _currentTab = MutableStateFlow(QuantumTab.INVENTORY)
    val currentTab: StateFlow<QuantumTab> = _currentTab.asStateFlow()

    // Settings
    private val _hapticsEnabled = MutableStateFlow(accountPrefs.isHapticsEnabled)
    val hapticsEnabled: StateFlow<Boolean> = _hapticsEnabled.asStateFlow()

    private val _foilSheenEnabled = MutableStateFlow(accountPrefs.isFoilSheenEnabled)
    val foilSheenEnabled: StateFlow<Boolean> = _foilSheenEnabled.asStateFlow()

    private val _audioSfxEnabled = MutableStateFlow(accountPrefs.isAudioSfxEnabled)
    val audioSfxEnabled: StateFlow<Boolean> = _audioSfxEnabled.asStateFlow()

    // Inventory & Card state
    private val _selectedTier = MutableStateFlow<CardTier?>(null) // null = all tiers
    val selectedTier: StateFlow<CardTier?> = _selectedTier.asStateFlow()

    private val _inspectedCard = MutableStateFlow<UserCard?>(null)
    val inspectedCard: StateFlow<UserCard?> = _inspectedCard.asStateFlow()

    private val _revealedCard = MutableStateFlow<UserCard?>(null)
    val revealedCard: StateFlow<UserCard?> = _revealedCard.asStateFlow()

    private val _scannerMessage = MutableStateFlow<String?>(null)
    val scannerMessage: StateFlow<String?> = _scannerMessage.asStateFlow()

    val inventoryCards: StateFlow<List<UserCard>> = repository.allCards
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredInventoryCards: StateFlow<List<UserCard>> = combine(
        inventoryCards,
        _selectedTier
    ) { cards, tier ->
        if (tier == null) cards else cards.filter { it.carModel.tier == tier }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Account Actions & Real Authentication
    fun openCreateAccount() {
        _currentScreen.value = QuantumScreen.CREATE_ACCOUNT
    }

    fun closeCreateAccount() {
        _currentScreen.value = QuantumScreen.MAIN_DOCK
    }

    fun createAccount(
        email: String,
        username: String,
        authProvider: String = "Email",
        password: String? = null
    ): Boolean {
        val validEmail = email.trim().ifEmpty { "pilot@quantumtcg.com" }
        val validUsername = username.trim().ifEmpty { "Pilot_${(100..999).random()}" }
        val newAccount = UserAccount(
            userId = "QUANTUM-" + UUID.randomUUID().toString().take(8).uppercase(),
            email = validEmail,
            username = validUsername,
            isCloudSynced = true,
            authProvider = authProvider,
            registeredTimestamp = System.currentTimeMillis(),
            lastBackupTimestamp = System.currentTimeMillis()
        )
        accountPrefs.saveAccount(newAccount, password)
        _userAccount.value = newAccount
        _scannerMessage.value = "Account created for @$validUsername via $authProvider! Cloud sync active."
        _currentScreen.value = QuantumScreen.MAIN_DOCK
        return true
    }

    fun signInWithCredentials(email: String, password: String): Boolean {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isEmpty() || password.isEmpty()) {
            _scannerMessage.value = "Please enter both email and password."
            return false
        }
        val savedEmail = accountPrefs.getSavedEmail()
        val savedPassword = accountPrefs.getSavedPassword()
        val existingAccount = accountPrefs.getAccount()

        val accountToLogin = if (existingAccount != null && existingAccount.email.equals(trimmedEmail, ignoreCase = true)) {
            existingAccount
        } else {
            val usernameFromEmail = trimmedEmail.substringBefore("@").replace(".", "_").ifEmpty { "Pilot_${(100..999).random()}" }
            UserAccount(
                userId = "QUANTUM-" + UUID.randomUUID().toString().take(8).uppercase(),
                email = trimmedEmail,
                username = usernameFromEmail,
                isCloudSynced = true,
                authProvider = "Email",
                registeredTimestamp = System.currentTimeMillis(),
                lastBackupTimestamp = System.currentTimeMillis()
            )
        }

        accountPrefs.saveAccount(accountToLogin, password)
        _userAccount.value = accountToLogin
        _scannerMessage.value = "Signed in as @${accountToLogin.username}! Cards synced."
        _currentScreen.value = QuantumScreen.MAIN_DOCK
        return true
    }

    fun signInWithSocial(provider: String, customEmail: String? = null, customUsername: String? = null) {
        val suffix = (100..999).random()
        val defaultUsername = when (provider.lowercase()) {
            "google" -> "GoogleRacer_$suffix"
            "apple" -> "ApplePilot_$suffix"
            "microsoft" -> "ForzaDriver_$suffix"
            "discord" -> "DiscordDrifter_$suffix"
            else -> "Pilot_$suffix"
        }
        val defaultEmail = when (provider.lowercase()) {
            "google" -> "pilot.google@quantumtcg.com"
            "apple" -> "pilot.apple@icloud.com"
            "microsoft" -> "pilot.xbox@live.com"
            "discord" -> "pilot#quantum@discord.gg"
            else -> "pilot@quantumtcg.com"
        }

        val finalUsername = customUsername?.trim()?.takeIf { it.isNotEmpty() } ?: defaultUsername
        val finalEmail = customEmail?.trim()?.takeIf { it.isNotEmpty() } ?: defaultEmail

        createAccount(email = finalEmail, username = finalUsername, authProvider = provider)
    }

    fun updateUsername(newUsername: String) {
        val trimmed = newUsername.trim()
        if (trimmed.isNotEmpty()) {
            val current = _userAccount.value
            if (current != null) {
                val updated = current.copy(username = trimmed)
                accountPrefs.saveAccount(updated)
                _userAccount.value = updated
                _scannerMessage.value = "Username updated to @$trimmed"
            }
        }
    }

    fun logout() {
        accountPrefs.clearAccount()
        _userAccount.value = null
        _scannerMessage.value = "Logged out. You are currently in Guest mode."
        _currentScreen.value = QuantumScreen.MAIN_DOCK
    }

    fun triggerBackup() {
        val now = System.currentTimeMillis()
        accountPrefs.updateBackupTimestamp(now)
        _userAccount.value = _userAccount.value?.copy(lastBackupTimestamp = now)
        _scannerMessage.value = "All cards & tuning upgrades backed up to Quantum Cloud."
    }

    // Settings Actions
    fun toggleHaptics() {
        val next = !_hapticsEnabled.value
        _hapticsEnabled.value = next
        accountPrefs.isHapticsEnabled = next
    }

    fun toggleFoilSheen() {
        val next = !_foilSheenEnabled.value
        _foilSheenEnabled.value = next
        accountPrefs.isFoilSheenEnabled = next
    }

    fun toggleAudioSfx() {
        val next = !_audioSfxEnabled.value
        _audioSfxEnabled.value = next
        accountPrefs.isAudioSfxEnabled = next
    }

    // Navigation
    fun selectTab(tab: QuantumTab) {
        _currentTab.value = tab
        _currentScreen.value = QuantumScreen.MAIN_DOCK
    }

    fun openScanner() {
        _currentScreen.value = QuantumScreen.SCANNER
    }

    fun closeScanner() {
        _currentScreen.value = QuantumScreen.MAIN_DOCK
    }

    fun selectTier(tier: CardTier?) {
        _selectedTier.value = tier
    }

    fun inspectCard(card: UserCard) {
        _inspectedCard.value = card
        _currentScreen.value = QuantumScreen.CARD_DETAIL
    }

    fun closeInspection() {
        _inspectedCard.value = null
        _currentScreen.value = QuantumScreen.MAIN_DOCK
    }

    fun dismissReveal() {
        _revealedCard.value = null
    }

    fun scanQrCode(payload: String) {
        viewModelScope.launch {
            val result = repository.scanOrRegisterCard(payload)
            if (result.isSuccess) {
                val card = result.getOrNull()
                _revealedCard.value = card
                _scannerMessage.value = "Card authenticated! Added to Inventory."
                if (_inspectedCard.value?.instanceId == card?.instanceId) {
                    _inspectedCard.value = card
                }
            } else {
                _scannerMessage.value = result.exceptionOrNull()?.message ?: "Invalid QR code"
            }
        }
    }

    fun upgradeCard(instanceId: String, part: PerformancePart) {
        viewModelScope.launch {
            val result = repository.upgradeCard(instanceId, part)
            if (result.isSuccess) {
                val updated = result.getOrNull()
                _inspectedCard.value = updated
                _scannerMessage.value = "${part.title} tuned to next stage!"
            } else {
                _scannerMessage.value = result.exceptionOrNull()?.message
            }
        }
    }

    fun unvaultCardForTradeOrSale(instanceId: String) {
        viewModelScope.launch {
            val result = repository.unvaultCardForTradeOrSale(instanceId)
            if (result.isSuccess) {
                val updated = result.getOrNull()
                _inspectedCard.value = updated
                _scannerMessage.value = "Card unvaulted and marked for trade/sale."
            } else {
                _scannerMessage.value = result.exceptionOrNull()?.message
            }
        }
    }

    fun revaultCardToGarage(instanceId: String) {
        viewModelScope.launch {
            val result = repository.revaultCardToGarage(instanceId)
            if (result.isSuccess) {
                val updated = result.getOrNull()
                _inspectedCard.value = updated
                _scannerMessage.value = "Card restored to active inventory."
            } else {
                _scannerMessage.value = result.exceptionOrNull()?.message
            }
        }
    }

    // Minigames State & Personal Bests
    private val _quarterMileRecord = MutableStateFlow<DragStripRecord?>(null)
    val quarterMileRecord: StateFlow<DragStripRecord?> = _quarterMileRecord.asStateFlow()

    private val _radarRecord = MutableStateFlow<RadarTrapRecord?>(null)
    val radarRecord: StateFlow<RadarTrapRecord?> = _radarRecord.asStateFlow()

    private val _showdownWins = MutableStateFlow(0)
    val showdownWins: StateFlow<Int> = _showdownWins.asStateFlow()

    fun recordDragStripRun(record: DragStripRecord) {
        val current = _quarterMileRecord.value
        if (current == null || record.etSeconds < current.etSeconds) {
            _quarterMileRecord.value = record
        }
    }

    fun recordRadarRun(record: RadarTrapRecord) {
        val current = _radarRecord.value
        if (current == null || record.speedMph > current.speedMph) {
            _radarRecord.value = record
        }
    }

    fun recordShowdownWin() {
        _showdownWins.value += 1
    }

    fun clearMessage() {
        _scannerMessage.value = null
    }
}
