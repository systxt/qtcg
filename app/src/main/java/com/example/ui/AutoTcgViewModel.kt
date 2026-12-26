package com.example.ui

import android.app.Application
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccountPreferences
import com.example.data.AppDatabase
import com.example.data.AppwriteAuthService
import com.example.data.AppwriteClient
import com.example.data.AppwriteTcgRepository
import com.example.data.PendingEmailVerification
import com.example.data.TcgRepository
import com.example.model.CardTier
import com.example.model.LuckyBoxReward
import com.example.model.MinigameTab
import com.example.model.MinigameView
import com.example.model.PerformancePart
import com.example.model.RivalSquad
import com.example.model.StatBattleResult
import com.example.model.StatBattleRound
import com.example.model.UserAccount
import com.example.model.UserCard
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.abs

enum class QuantumTab {
    INVENTORY,
    MINIGAMES,
    ACCOUNT
}

enum class QuantumScreen {
    MAIN_DOCK,
    CARD_DETAIL,
    SCANNER,
    CREATE_ACCOUNT
}

@OptIn(ExperimentalCoroutinesApi::class)
class AutoTcgViewModel(application: Application) : AndroidViewModel(application) {

    private val appwrite = AppwriteClient.init(application)
    private val localRepository: TcgRepository
    private val accountPrefs = AccountPreferences(application)
    private val authService = AppwriteAuthService(appwrite.account)
    private val databases = appwrite.databases

    private val _appwriteRepo = MutableStateFlow<AppwriteTcgRepository?>(null)

    val isAppwriteConfigured: Boolean = AppwriteClient.isConfigured
    val isCheckingAuth: StateFlow<Boolean> = authService.isCheckingSession

    private val _appwriteConnectionToast = MutableStateFlow<String?>(null)
    val appwriteConnectionToast: StateFlow<String?> = _appwriteConnectionToast.asStateFlow()

    private val _isAuthLoading = MutableStateFlow(false)
    val isAuthLoading: StateFlow<Boolean> = _isAuthLoading.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _pendingVerification = MutableStateFlow<PendingEmailVerification?>(null)
    val pendingVerification: StateFlow<PendingEmailVerification?> = _pendingVerification.asStateFlow()

    // Local fallback stats while unauthenticated
    private val _localLuckyBoxesOpened = MutableStateFlow(accountPrefs.luckyBoxesOpened)
    private val _localStatBattlesWon = MutableStateFlow(accountPrefs.statBattlesWon)
    private val _localStatBattlesPlayed = MutableStateFlow(accountPrefs.statBattlesPlayed)

    val userAccount: StateFlow<UserAccount?> = _appwriteRepo
        .flatMapLatest { repo -> repo?.userAccount ?: flowOf(null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val luckyBoxesOpenedCount: StateFlow<Int> = _appwriteRepo
        .flatMapLatest { repo -> repo?.luckyBoxesOpened ?: _localLuckyBoxesOpened }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), accountPrefs.luckyBoxesOpened)

    val statBattlesWonCount: StateFlow<Int> = _appwriteRepo
        .flatMapLatest { repo -> repo?.statBattlesWon ?: _localStatBattlesWon }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), accountPrefs.statBattlesWon)

    val statBattlesPlayedCount: StateFlow<Int> = _appwriteRepo
        .flatMapLatest { repo -> repo?.statBattlesPlayed ?: _localStatBattlesPlayed }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), accountPrefs.statBattlesPlayed)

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
    private val _selectedTier = MutableStateFlow<CardTier?>(null)
    val selectedTier: StateFlow<CardTier?> = _selectedTier.asStateFlow()

    private val _inspectedCard = MutableStateFlow<UserCard?>(null)
    val inspectedCard: StateFlow<UserCard?> = _inspectedCard.asStateFlow()

    private val _revealedCard = MutableStateFlow<UserCard?>(null)
    val revealedCard: StateFlow<UserCard?> = _revealedCard.asStateFlow()

    private val _scannerMessage = MutableStateFlow<String?>(null)
    val scannerMessage: StateFlow<String?> = _scannerMessage.asStateFlow()

    val inventoryCards: StateFlow<List<UserCard>> = _appwriteRepo
        .flatMapLatest { repo -> repo?.cards ?: localRepository.allCards }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredInventoryCards: StateFlow<List<UserCard>> = combine(
        inventoryCards,
        _selectedTier
    ) { cards, tier ->
        if (tier == null) cards else cards.filter { it.carModel.tier == tier }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        val database = AppDatabase.getDatabase(application)
        localRepository = TcgRepository(database.userCardDao())
        viewModelScope.launch {
            if (!accountPrefs.hasClearedInitialCards) {
                localRepository.clearAllCards()
                accountPrefs.hasClearedInitialCards = true
            }
        }
        viewModelScope.launch {
            if (AppwriteClient.isProjectConfigured) {
                AppwriteClient.ping()
                    .onSuccess { response ->
                        Log.i("AppwriteClient", "Appwrite ping succeeded: $response")
                        _appwriteConnectionToast.value = "Appwrite connected"
                    }
                    .onFailure { error ->
                        Log.w("AppwriteClient", "Appwrite ping failed: ${error.message}")
                    }
            } else {
                Log.i("AppwriteClient", "Appwrite ping skipped: APPWRITE_PROJECT_ID not configured in Secrets.")
            }
        }
        viewModelScope.launch {
            authService.checkCurrentSession()
        }
        viewModelScope.launch {
            authService.authState.collectLatest { authUser ->
                if (authUser != null) {
                    val repo = AppwriteTcgRepository(databases, authUser)
                    _appwriteRepo.value = repo
                    _pendingVerification.value = null
                    _authError.value = null
                    val syncResult = repo.initializeUserData()
                    if (syncResult.isFailure) {
                        _scannerMessage.value = syncResult.exceptionOrNull()?.message
                            ?: "Signed in, but cloud sync encountered an error."
                    }
                    if (_currentScreen.value == QuantumScreen.CREATE_ACCOUNT) {
                        _currentScreen.value = QuantumScreen.MAIN_DOCK
                    }
                } else {
                    _appwriteRepo.value = null
                }
            }
        }
    }

    // Appwrite Authentication Actions
    fun openCreateAccount() {
        _authError.value = null
        _currentScreen.value = QuantumScreen.CREATE_ACCOUNT
    }

    fun clearConnectionToast() {
        _appwriteConnectionToast.value = null
    }

    fun closeCreateAccount() {
        _authError.value = null
        _pendingVerification.value = null
        _currentScreen.value = QuantumScreen.MAIN_DOCK
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun signInWithAppwriteEmailPassword(email: String, password: String) {
        if (_isAuthLoading.value) return
        viewModelScope.launch {
            _isAuthLoading.value = true
            _authError.value = null
            val result = authService.signInWithEmailPassword(email, password)
            _isAuthLoading.value = false
            if (result.isSuccess) {
                val user = result.getOrNull()
                _scannerMessage.value = "Signed in as ${user?.name ?: "Driver"}."
                _currentScreen.value = QuantumScreen.MAIN_DOCK
            } else {
                _authError.value = result.exceptionOrNull()?.message ?: "Unable to sign in."
            }
        }
    }

    fun registerAppwriteAccount(username: String, email: String, password: String) {
        if (_isAuthLoading.value) return
        viewModelScope.launch {
            _isAuthLoading.value = true
            _authError.value = null
            val result = authService.registerAndSendVerificationCode(username, email, password)
            _isAuthLoading.value = false
            if (result.isSuccess) {
                _pendingVerification.value = result.getOrNull()
                _scannerMessage.value = "Verification code sent to ${email.trim()}."
            } else {
                _authError.value = result.exceptionOrNull()?.message ?: "Unable to create account."
            }
        }
    }

    fun sendAppwriteEmailCode(email: String) {
        if (_isAuthLoading.value) return
        viewModelScope.launch {
            _isAuthLoading.value = true
            _authError.value = null
            val result = authService.sendEmailOtpCode(email)
            _isAuthLoading.value = false
            if (result.isSuccess) {
                _pendingVerification.value = result.getOrNull()
                _scannerMessage.value = "Verification code sent to ${email.trim()}."
            } else {
                _authError.value = result.exceptionOrNull()?.message ?: "Unable to send code."
            }
        }
    }

    fun verifyAppwriteEmailCode(code: String) {
        val pending = _pendingVerification.value ?: return
        if (_isAuthLoading.value) return
        viewModelScope.launch {
            _isAuthLoading.value = true
            _authError.value = null
            val result = authService.verifyEmailCodeAndSignIn(pending, code)
            _isAuthLoading.value = false
            if (result.isSuccess) {
                _pendingVerification.value = null
                _scannerMessage.value = "Email verified and signed in."
                _currentScreen.value = QuantumScreen.MAIN_DOCK
            } else {
                _authError.value = result.exceptionOrNull()?.message ?: "Invalid verification code."
            }
        }
    }

    fun resendAppwriteVerificationCode() {
        val pending = _pendingVerification.value ?: return
        if (pending.email.isBlank() || _isAuthLoading.value) return
        viewModelScope.launch {
            _isAuthLoading.value = true
            _authError.value = null
            val result = authService.sendEmailOtpCode(pending.email, userId = pending.userId)
            _isAuthLoading.value = false
            if (result.isSuccess) {
                _pendingVerification.value = result.getOrNull()
                _scannerMessage.value = "A new code was sent to ${pending.email}."
            } else {
                _authError.value = result.exceptionOrNull()?.message ?: "Unable to resend code."
            }
        }
    }

    fun cancelPendingVerification() {
        _pendingVerification.value = null
        _authError.value = null
    }

    fun signInWithAppwriteOAuth(activity: ComponentActivity, providerName: String) {
        if (_isAuthLoading.value) return
        viewModelScope.launch {
            _isAuthLoading.value = true
            _authError.value = null
            val result = authService.signInWithOAuth(activity, providerName)
            _isAuthLoading.value = false
            if (result.isSuccess) {
                _scannerMessage.value = "Signed in with $providerName."
                _currentScreen.value = QuantumScreen.MAIN_DOCK
            } else {
                _authError.value = result.exceptionOrNull()?.message ?: "$providerName sign-in failed."
            }
        }
    }

    fun updateUsername(newUsername: String) {
        val trimmed = newUsername.trim()
        if (trimmed.isEmpty()) return
        val repo = _appwriteRepo.value
        if (repo != null) {
            viewModelScope.launch {
                val res = repo.updateUsername(trimmed)
                if (res.isSuccess) {
                    authService.updateDisplayName(trimmed)
                    _scannerMessage.value = "Username updated to @$trimmed."
                } else {
                    _scannerMessage.value = res.exceptionOrNull()?.message ?: "Unable to update username."
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authService.signOut()
            accountPrefs.clearAccount()
            _pendingVerification.value = null
            _authError.value = null
            _inspectedCard.value = null
            _revealedCard.value = null
            _currentTab.value = QuantumTab.INVENTORY
            _currentScreen.value = QuantumScreen.MAIN_DOCK
            _scannerMessage.value = "Signed out."
        }
    }

    fun triggerBackup() {
        val repo = _appwriteRepo.value
        if (repo != null) {
            viewModelScope.launch {
                val res = repo.triggerBackupSync()
                _scannerMessage.value = if (res.isSuccess) {
                    "Inventory synced with Appwrite Cloud."
                } else {
                    res.exceptionOrNull()?.message ?: "Cloud sync failed."
                }
            }
        } else {
            _scannerMessage.value = "Sign in with Appwrite to enable cloud sync."
        }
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

    fun openDigitalPack() {
        viewModelScope.launch {
            val models = com.example.model.VehicleDatabase.allModels
            if (models.isEmpty()) return@launch

            val weightedPool = models.flatMap { car ->
                val weight = when (car.rarity) {
                    com.example.model.CardRarity.COMMON -> 8
                    com.example.model.CardRarity.RARE -> 6
                    com.example.model.CardRarity.EPIC -> 4
                    com.example.model.CardRarity.LEGENDARY -> 2
                    com.example.model.CardRarity.MYTHIC -> 1
                }
                List(weight) { car }
            }
            val picked = weightedPool.random()
            val serialNum = String.format(
                java.util.Locale.US,
                "#%04d/%04d",
                (1..picked.editionTotal).random(),
                picked.editionTotal
            )
            val payload = "QUANTUMTCG://CARD?id=${picked.modelId}&serial=$serialNum&code=${picked.qrCodeKey}"

            val repo = _appwriteRepo.value
            val result = repo?.scanOrRegisterCard(payload) ?: localRepository.scanOrRegisterCard(payload)
            if (result.isSuccess) {
                val card = result.getOrNull()
                _revealedCard.value = card
                _scannerMessage.value = "Digital card minted to your vault."
                if (_inspectedCard.value?.instanceId == card?.instanceId) {
                    _inspectedCard.value = card
                }
            } else {
                _scannerMessage.value = result.exceptionOrNull()?.message ?: "Unable to mint digital card."
            }
        }
    }

    fun scanQrCode(payload: String) {
        viewModelScope.launch {
            val repo = _appwriteRepo.value
            val result = repo?.scanOrRegisterCard(payload) ?: localRepository.scanOrRegisterCard(payload)
            if (result.isSuccess) {
                val card = result.getOrNull()
                _revealedCard.value = card
                _scannerMessage.value = "Digital card added to your vault."
                if (_inspectedCard.value?.instanceId == card?.instanceId) {
                    _inspectedCard.value = card
                }
            } else {
                _scannerMessage.value = result.exceptionOrNull()?.message ?: "Invalid card code"
            }
        }
    }

    fun upgradeCard(instanceId: String, part: PerformancePart) {
        viewModelScope.launch {
            val repo = _appwriteRepo.value
            val result = repo?.upgradeCard(instanceId, part) ?: localRepository.upgradeCard(instanceId, part)
            if (result.isSuccess) {
                val updated = result.getOrNull()
                _inspectedCard.value = updated
                _scannerMessage.value = "${part.title} upgraded."
            } else {
                _scannerMessage.value = result.exceptionOrNull()?.message
            }
        }
    }

    fun unvaultCardForTradeOrSale(instanceId: String) {
        viewModelScope.launch {
            val repo = _appwriteRepo.value
            val result = repo?.unvaultCardForTradeOrSale(instanceId)
                ?: localRepository.unvaultCardForTradeOrSale(instanceId)
            if (result.isSuccess) {
                val updated = result.getOrNull()
                _inspectedCard.value = updated
                _scannerMessage.value = "Card unvaulted for trade/sale."
            } else {
                _scannerMessage.value = result.exceptionOrNull()?.message
            }
        }
    }

    fun revaultCardToGarage(instanceId: String) {
        viewModelScope.launch {
            val repo = _appwriteRepo.value
            val result = repo?.revaultCardToGarage(instanceId)
                ?: localRepository.revaultCardToGarage(instanceId)
            if (result.isSuccess) {
                val updated = result.getOrNull()
                _inspectedCard.value = updated
                _scannerMessage.value = "Card restored to inventory."
            } else {
                _scannerMessage.value = result.exceptionOrNull()?.message
            }
        }
    }

    // Minigame Navigation & State
    private val _activeMinigameView = MutableStateFlow(MinigameView.MENU)
    val activeMinigameView: StateFlow<MinigameView> = _activeMinigameView.asStateFlow()

    private val _activeMinigameTab = MutableStateFlow(MinigameTab.LUCKY_BOX)
    val activeMinigameTab: StateFlow<MinigameTab> = _activeMinigameTab.asStateFlow()

    // 1. LUCKY BOX STATE
    private val _luckyBoxRewards = MutableStateFlow(LuckyBoxReward.generateRandomBoxes())
    val luckyBoxRewards: StateFlow<List<LuckyBoxReward>> = _luckyBoxRewards.asStateFlow()

    private val _selectedLuckyBoxIndex = MutableStateFlow<Int?>(null)
    val selectedLuckyBoxIndex: StateFlow<Int?> = _selectedLuckyBoxIndex.asStateFlow()

    private val _selectedLuckyBoxCardId = MutableStateFlow<String?>(null)
    val selectedLuckyBoxCardId: StateFlow<String?> = _selectedLuckyBoxCardId.asStateFlow()

    private val _luckyBoxUpgradedCard = MutableStateFlow<UserCard?>(null)
    val luckyBoxUpgradedCard: StateFlow<UserCard?> = _luckyBoxUpgradedCard.asStateFlow()

    private val _luckyBoxMessage = MutableStateFlow<String?>(null)
    val luckyBoxMessage: StateFlow<String?> = _luckyBoxMessage.asStateFlow()

    val luckyBoxTargetCard: StateFlow<UserCard?> = combine(
        inventoryCards,
        _selectedLuckyBoxCardId
    ) { cards, selectedId ->
        if (selectedId != null) {
            cards.find { it.instanceId == selectedId } ?: cards.firstOrNull()
        } else {
            cards.firstOrNull()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // 2. STAT BATTLE STATE
    private val _battleCardIds = MutableStateFlow<List<String?>>(listOf(null, null, null))
    val battleCardIds: StateFlow<List<String?>> = _battleCardIds.asStateFlow()

    val battleCards: StateFlow<List<UserCard?>> = combine(
        inventoryCards,
        _battleCardIds
    ) { cards, ids ->
        ids.map { id -> id?.let { cardId -> cards.find { it.instanceId == cardId } } }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf(null, null, null))

    private val _selectedRival = MutableStateFlow(RivalSquad.ALL_RIVALS.first())
    val selectedRival: StateFlow<RivalSquad> = _selectedRival.asStateFlow()

    private val _battleResult = MutableStateFlow<StatBattleResult?>(null)
    val battleResult: StateFlow<StatBattleResult?> = _battleResult.asStateFlow()

    private val _isBattling = MutableStateFlow(false)
    val isBattling: StateFlow<Boolean> = _isBattling.asStateFlow()

    fun openMinigame(view: MinigameView) {
        _activeMinigameView.value = view
        when (view) {
            MinigameView.LUCKY_BOX -> _activeMinigameTab.value = MinigameTab.LUCKY_BOX
            MinigameView.STAT_BATTLE -> _activeMinigameTab.value = MinigameTab.STAT_BATTLE
            MinigameView.MENU -> {}
        }
    }

    fun returnToMinigameMenu() {
        _activeMinigameView.value = MinigameView.MENU
    }

    fun setActiveMinigameTab(tab: MinigameTab) {
        _activeMinigameTab.value = tab
        _activeMinigameView.value = when (tab) {
            MinigameTab.LUCKY_BOX -> MinigameView.LUCKY_BOX
            MinigameTab.STAT_BATTLE -> MinigameView.STAT_BATTLE
        }
    }

    // Lucky Box Actions
    fun selectLuckyBoxCard(cardId: String) {
        _selectedLuckyBoxCardId.value = cardId
        _luckyBoxUpgradedCard.value = null
        _luckyBoxMessage.value = null
    }

    fun chooseLuckyBox(boxIndex: Int) {
        if (_selectedLuckyBoxIndex.value != null) return
        val targetCard = luckyBoxTargetCard.value
        if (targetCard == null) {
            _luckyBoxMessage.value = "Scan a card first to upgrade it."
            return
        }

        val boxes = _luckyBoxRewards.value
        val chosenReward = boxes.getOrNull(boxIndex) ?: return

        _selectedLuckyBoxIndex.value = boxIndex

        viewModelScope.launch {
            val repo = _appwriteRepo.value
            val result = repo?.applyLuckyBoxUpgrade(targetCard.instanceId, chosenReward.part)
                ?: localRepository.applyLuckyBoxUpgrade(targetCard.instanceId, chosenReward.part)
            if (result.isSuccess) {
                val (updatedCard, bonusSummary) = result.getOrNull()!!
                _luckyBoxUpgradedCard.value = updatedCard
                _luckyBoxMessage.value = bonusSummary
                if (repo != null) {
                    val nextCount = luckyBoxesOpenedCount.value + 1
                    repo.recordLuckyBoxOpened(nextCount)
                } else {
                    accountPrefs.recordLuckyBoxOpened()
                    _localLuckyBoxesOpened.value = accountPrefs.luckyBoxesOpened
                }

                if (_inspectedCard.value?.instanceId == updatedCard.instanceId) {
                    _inspectedCard.value = updatedCard
                }
            } else {
                _luckyBoxMessage.value = result.exceptionOrNull()?.message ?: "Upgrade failed"
            }
        }
    }

    fun resetLuckyBoxes() {
        _luckyBoxRewards.value = LuckyBoxReward.generateRandomBoxes()
        _selectedLuckyBoxIndex.value = null
        _luckyBoxUpgradedCard.value = null
        _luckyBoxMessage.value = null
    }

    // Stat Battle Actions
    fun setBattleSlotCard(slotIndex: Int, cardId: String?) {
        if (slotIndex in 0..2) {
            val current = _battleCardIds.value.toMutableList()
            current[slotIndex] = cardId
            _battleCardIds.value = current
            _battleResult.value = null
        }
    }

    fun autoSelectTop3BattleCards() {
        val top3 = inventoryCards.value
            .sortedByDescending { it.performanceRating }
            .take(3)
            .map { it.instanceId }
        val slots = MutableList<String?>(3) { null }
        top3.forEachIndexed { idx, id ->
            if (idx < 3) slots[idx] = id
        }
        _battleCardIds.value = slots
        _battleResult.value = null
    }

    fun selectRivalSquad(squad: RivalSquad) {
        _selectedRival.value = squad
        _battleResult.value = null
    }

    fun launchStatBattle() {
        val selected = battleCards.value.filterNotNull()
        if (selected.size < 3) {
            _scannerMessage.value = "Choose 3 cards for your battle squad."
            return
        }

        val rival = _selectedRival.value
        _isBattling.value = true

        viewModelScope.launch {
            val playerTotalHp = selected.sumOf { it.currentHp }
            val playerTotalSpeed = selected.sumOf { it.currentTopSpeedMph }
            val playerAvgZeroSixty = selected.map { it.currentZeroToSixtySec }.average().toFloat()
            val playerAvgHandling = selected.map { it.currentHandlingG }.average().toFloat()
            val playerCompositeRating = ((playerTotalSpeed * 1.2f) + (playerTotalHp * 0.4f) + ((6.0f - playerAvgZeroSixty) * 70f) + (playerAvgHandling * 140f)).toInt()

            val rivalTotalHp = rival.totalHp
            val rivalTotalSpeed = rival.totalTopSpeedMph
            val rivalAvgZeroSixty = rival.avgZeroToSixtySec
            val rivalAvgHandling = rival.avgHandlingG
            val rivalCompositeRating = rival.totalBattleScore

            val hpWin = playerTotalHp > rivalTotalHp
            val hpTie = playerTotalHp == rivalTotalHp
            val round1 = StatBattleRound(
                categoryName = "Combined Horsepower",
                playerValueFormatted = "$playerTotalHp HP",
                rivalValueFormatted = "$rivalTotalHp HP",
                isPlayerWin = hpWin,
                isTie = hpTie,
                unit = "HP"
            )

            val speedWin = playerTotalSpeed > rivalTotalSpeed
            val speedTie = playerTotalSpeed == rivalTotalSpeed
            val round2 = StatBattleRound(
                categoryName = "Combined Top Speed",
                playerValueFormatted = "$playerTotalSpeed MPH",
                rivalValueFormatted = "$rivalTotalSpeed MPH",
                isPlayerWin = speedWin,
                isTie = speedTie,
                unit = "MPH"
            )

            val accelWin = playerAvgZeroSixty < rivalAvgZeroSixty
            val accelTie = abs(playerAvgZeroSixty - rivalAvgZeroSixty) < 0.01f
            val round3 = StatBattleRound(
                categoryName = "Avg 0-60 Acceleration",
                playerValueFormatted = "${"%.2f".format(playerAvgZeroSixty)}s",
                rivalValueFormatted = "${"%.2f".format(rivalAvgZeroSixty)}s",
                isPlayerWin = accelWin,
                isTie = accelTie,
                unit = "s"
            )

            val gripWin = playerAvgHandling > rivalAvgHandling
            val gripTie = abs(playerAvgHandling - rivalAvgHandling) < 0.01f
            val round4 = StatBattleRound(
                categoryName = "Avg Lateral Grip",
                playerValueFormatted = "${"%.2f".format(playerAvgHandling)} G",
                rivalValueFormatted = "${"%.2f".format(rivalAvgHandling)} G",
                isPlayerWin = gripWin,
                isTie = gripTie,
                unit = "G"
            )

            val rounds = listOf(round1, round2, round3, round4)
            val playerWins = rounds.count { it.isPlayerWin }
            val rivalWins = rounds.count { !it.isPlayerWin && !it.isTie }

            val isOverallWin = if (playerWins != rivalWins) {
                playerWins > rivalWins
            } else {
                playerCompositeRating >= rivalCompositeRating
            }

            val repo = _appwriteRepo.value
            if (repo != null) {
                val nextPlayed = statBattlesPlayedCount.value + 1
                val nextWon = statBattlesWonCount.value + if (isOverallWin) 1 else 0
                repo.recordStatBattleResult(newWon = nextWon, newPlayed = nextPlayed)
            } else {
                if (isOverallWin) {
                    accountPrefs.recordStatBattleWin()
                } else {
                    accountPrefs.recordStatBattleLoss()
                }
                _localStatBattlesWon.value = accountPrefs.statBattlesWon
                _localStatBattlesPlayed.value = accountPrefs.statBattlesPlayed
            }

            _battleResult.value = StatBattleResult(
                playerWins = playerWins,
                rivalWins = rivalWins,
                rounds = rounds,
                isOverallWin = isOverallWin,
                playerTotalRating = playerCompositeRating,
                rivalTotalRating = rivalCompositeRating
            )

            _isBattling.value = false
        }
    }

    fun resetStatBattle() {
        _battleResult.value = null
        _isBattling.value = false
    }

    fun clearMessage() {
        _scannerMessage.value = null
    }
}

