package com.otopatronu.engine

import com.otopatronu.data.*
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.random.Random

class GameStateHolder(
    private val storage: GameStorage,
    private val progressStorage: ProgressStorage? = null,
    private val settingsStorage: SettingsStorage? = null,
    ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    mainDispatcher: CoroutineDispatcher = Dispatchers.Main,
    private val rng: Random = Random(System.currentTimeMillis())
) {
    private val scope = CoroutineScope(SupervisorJob() + ioDispatcher)
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()
    private val mutationLock = AtomicBoolean(false)
    private val ticker = LiveMarketTicker(scope, intervalMs = 17_000L) { runLiveTick() }

    private val persistence = CareerPersistenceDelegate(
        storage = storage,
        progressStorage = progressStorage,
        settingsStorage = settingsStorage,
        scope = scope,
        mainDispatcher = mainDispatcher,
        mutationLock = mutationLock,
        rng = rng,
        getUi = { _uiState.value },
        setUi = { _uiState.value = it },
        updateUi = { block -> _uiState.update(block) },
        emitFeedback = { strong, sound -> emitFeedback(strong, sound) },
        showError = { msg -> showError(msg) }
    )
    private val listingCalls = ListingCallDelegate(
        getUi = { _uiState.value },
        updateUi = { block -> _uiState.update(block) },
        persist = { s, snap, banner, sale, sound -> commitState(s, snap, banner, sale, sound = sound) },
        feedback = { strong, sound -> emitFeedback(strong, sound) }
    )
    private val careerActions = CareerActionDelegate(
        getUi = { _uiState.value },
        updateUi = { block -> _uiState.update(block) },
        persist = { s, snap, banner, sale, sound -> commitState(s, snap, banner, sale, sound = sound) },
        feedback = { strong, sound -> emitFeedback(strong, sound) },
        rng = rng
    )
    private val trading = TradingActionDelegate(
        getUi = { _uiState.value },
        updateUi = { block -> _uiState.update(block) },
        commit = { s, snap, banner, sale, sound, transform ->
            commitState(s, snap, banner, sale, sound = sound, uiTransform = transform)
        },
        feedback = { strong, sound -> emitFeedback(strong, sound) },
        showError = { msg -> showError(msg) },
        rng = rng
    )

    init { persistence.loadInitialData() }

    fun setAppForeground(inForeground: Boolean) = ticker.setForeground(inForeground)

    // --- Navigation & Menu ---
    fun openMainMenuRoute(route: MainMenuRoute) = _uiState.update { NavigationReducer.openMainMenu(it, route) }
    fun continueCareer() {
        if (!_uiState.value.save.initialized) return showError("Henüz kayıtlı bir kariyer yok.")
        _uiState.update { NavigationReducer.enterGame(it, GameTab.DUKKAN) }
        emitFeedback(false, SoundEvent.CLICK)
    }
    fun requestReturnToMenu() = _uiState.update { it.copy(showReturnToMenuDialog = true) }
    fun dismissReturnToMenuDialog() = _uiState.update { it.copy(showReturnToMenuDialog = false) }
    fun confirmReturnToMenu() = _uiState.update { NavigationReducer.openMainMenu(it, MainMenuRoute.MAIN_MENU) }
    fun dismissExitAppDialog() = _uiState.update { it.copy(showExitAppDialog = false) }
    fun reopenCrisisSheet() = _uiState.update { it.copy(crisisSheetDismissed = false) }
    fun selectTab(tab: GameTab) = _uiState.update { NavigationReducer.selectTab(it, tab) }
    fun openListingDetail(listingId: String) = _uiState.update { NavigationReducer.pushGameRoute(it, GameRoute.ListingDetail(listingId)) }
    fun openOwnedInspection(carUid: String) = _uiState.update { NavigationReducer.pushGameRoute(it, GameRoute.OwnedInspection(carUid)) }
    fun openWorkshop(carUid: String) = _uiState.update { NavigationReducer.pushGameRoute(it.copy(selectedWorkshopCarId = carUid), GameRoute.Workshop(carUid)) }
    fun popGameRoute() = _uiState.update { NavigationReducer.popGameRoute(it) }
    fun handleBackPress(): Boolean {
        val result = NavigationReducer.handleBack(_uiState.value)
        _uiState.value = result.nextState
        return result.shouldExitApp
    }
    fun openLiveNotificationTarget(notif: LiveNotification) {
        _uiState.update { ui ->
            val base = ui.copy(liveNotification = null)
            when {
                notif.targetCarUid != null -> NavigationReducer.selectTab(base, GameTab.GARAJ).copy(sellingCarId = notif.targetCarUid)
                notif.targetListingId != null -> NavigationReducer.pushGameRoute(
                    NavigationReducer.selectTab(base, GameTab.SARISITE),
                    GameRoute.ListingDetail(notif.targetListingId)
                )
                else -> NavigationReducer.selectTab(base, GameTab.SARISITE)
            }
        }
    }

    // --- Settings & Progression ---
    fun setSoundEnabled(enabled: Boolean) = updateSettings { it.copy(soundEnabled = enabled) }
    fun setHapticEnabled(enabled: Boolean) = updateSettings { it.copy(hapticEnabled = enabled) }
    fun setTipsEnabled(enabled: Boolean) = updateSettings { it.copy(tipsEnabled = enabled) }
    private fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val next = transform(_uiState.value.settings)
        _uiState.update { it.copy(settings = next, liveNotification = if (next.tipsEnabled) it.liveNotification else null) }
        scope.launch {
            try {
                settingsStorage?.save(next)
            } catch (_: Exception) {
                // Settings remain active in memory if prefs fail
            }
        }
    }

    fun toggleFavorite(listingId: String) {
        val prev = _uiState.value
        val nextFavs = if (listingId in prev.favorites) prev.favorites - listingId else prev.favorites + listingId
        val nextProgress = prev.currentProgress().copy(favorites = nextFavs.toList())
        _uiState.update { it.copy(favorites = nextFavs) }
        scope.launch {
            runCatching { storage.saveProgress(nextProgress); progressStorage?.saveProgress(nextProgress) }
                .onFailure { _uiState.update { it.copy(favorites = prev.favorites, statusBanner = "Favori kaydedilemedi.") } }
        }
    }

    fun unlockSkill(skillId: String) {
        val ui = _uiState.value
        val skill = ProgressionCatalog.skillList.firstOrNull { it.id == skillId } ?: return
        if (skillId in ui.unlockedSkills) return
        val available = (ProgressionCatalog.totalSkillPointsEarned(ui.save) - ui.unlockedSkills.size).coerceAtLeast(0)
        if (ui.save.tier.level < skill.requiredLevel || available < skill.costPoints) {
            return showError("Bu yetenek için seviye veya puan yetersiz.")
        }
        commitState(ui.save, false, "${skill.title} yeteneği açıldı.", updatedSkills = ui.unlockedSkills + skillId, sound = SoundEvent.DEAL_SUCCESS)
    }

    fun buyEquipment(item: EquipmentItem) {
        val ui = _uiState.value
        if (item.id in ui.ownedEquipment) return
        if (ui.save.tier.level < item.requiredLevel) return showError("Seviye ${item.requiredLevel} gerekli.")
        if (ui.save.cash < item.price) return showError("Bu ekipman için yeterli nakit yok.")
        commitState(
            nextSave = ui.save.copy(cash = ui.save.cash - item.price),
            saveSnapshot = false,
            banner = "${item.title} satın alındı.",
            updatedEquipment = ui.ownedEquipment + item.id,
            sound = SoundEvent.DEAL_SUCCESS
        )
        emitFeedback(true, SoundEvent.DEAL_SUCCESS)
    }

    // --- Overlays & Calls ---
    fun clearBanner() = _uiState.update { it.copy(statusBanner = null) }
    fun dismissLiveNotification() = _uiState.update { it.copy(liveNotification = null) }
    fun dismissDailyRecap() = _uiState.update { it.copy(dailyRecap = null) }
    fun openStepwiseInspection(listingId: String) = _uiState.update { it.copy(inspectionSheetListingId = listingId) }
    fun closeStepwiseInspection() = _uiState.update { it.copy(inspectionSheetListingId = null) }
    fun openSellSheet(carUid: String) = _uiState.update { it.copy(sellingCarId = carUid, liveNotification = null) }
    fun closeSellSheet() = _uiState.update { it.copy(sellingCarId = null) }
    fun selectWorkshopCar(carUid: String) = _uiState.update { it.copy(selectedWorkshopCarId = carUid) }
    fun openSellerCall(listingId: String) = listingCalls.openCall(listingId)
    fun closeSellerCall() = _uiState.update { it.copy(callingListingId = null) }
    fun askSellerCallTopic(listingId: String, topic: CallTopic) = listingCalls.askTopic(listingId, topic)
    fun sendSellerTalk(listingId: String, option: TalkOption) = listingCalls.sendTalk(listingId, option)
    fun scheduleMeeting(listingId: String) = listingCalls.scheduleMeeting(listingId)
    fun cancelMeeting(listingId: String) = listingCalls.cancelMeeting(listingId)
    fun runStepwiseCheck(listingId: String, check: InspectionCheck) = listingCalls.runStepwiseCheck(listingId, check)
    fun runProInspection(listingId: String, pkg: ProInspectionPackage) = listingCalls.runProInspection(listingId, pkg)
    fun performInspectionOnListing(listingId: String) = listingCalls.runProInspection(listingId, ProInspectionPackage.TAM)

    // --- Trading, Auction, Day & Career ---
    fun performInspectionOnOwned(carUid: String) = trading.performInspectionOnOwned(carUid)
    fun startBuyNegotiation(listingId: String) = trading.startBuyNegotiation(listingId)
    fun buyListingInstant(listingId: String) = trading.buyListingInstant(listingId)
    fun confirmBuyDeal() = trading.confirmBuyDeal()
    fun startSellNegotiation(carUid: String, offerId: String, hideFlaws: Boolean) = trading.startSellNegotiation(carUid, offerId, hideFlaws)
    fun acceptSellOfferInstant(carUid: String, offerId: String, hideFlaws: Boolean) = trading.acceptSellOfferInstant(carUid, offerId, hideFlaws)
    fun askNegotiationQuestion(key: String) = _uiState.update { it.copy(activeNegotiation = it.activeNegotiation?.let { s -> NegotiationEngine.askQuestion(s, key) }) }
    fun attemptNegotiationBluff() = trading.updateNegotiation { NegotiationEngine.attemptBluff(it) }
    fun drinkNegotiationTea() = trading.updateNegotiation { NegotiationEngine.drinkTea(it) }
    fun presentNegotiationEvidence() { trading.updateNegotiation { NegotiationEngine.presentEvidence(it) }; emitFeedback(true, SoundEvent.INSPECTION_ALERT) }
    fun presentNegotiationFlaw(key: String) = _uiState.update { it.copy(activeNegotiation = it.activeNegotiation?.let { s -> NegotiationEngine.presentFlaw(s, key) }) }
    fun presentNegotiationStrength(key: String) = _uiState.update { it.copy(activeNegotiation = it.activeNegotiation?.let { s -> NegotiationEngine.presentStrength(s, key) }) }
    fun submitNegotiationOffer(amount: Long) = trading.updateNegotiation { NegotiationEngine.submitOffer(it, amount) }
    fun acceptCurrentNegotiation() = trading.updateNegotiation { NegotiationEngine.acceptCurrent(it) }
    fun closeNegotiation() = _uiState.update { it.copy(activeNegotiation = null) }
    fun listCarForSale(carUid: String, price: Long, hideFlaws: Boolean) = trading.listCarForSale(carUid, price, hideFlaws)
    fun expressCompleteLogistics(carUid: String) = trading.expressCompleteLogistics(carUid)
    fun fulfillVipOrder(order: VipOrder, carUid: String) = trading.fulfillVipOrder(order, carUid)
    fun applyWorkshopMod(carUid: String, mod: CarModType) = trading.applyWorkshopMod(carUid, mod)
    fun startNewAuction() = trading.startNewAuction()
    fun placeAuctionBid(increment: Long) = trading.placeAuctionBid(increment)
    fun readAuctionBluff() = _uiState.update { it.copy(activeAuction = it.activeAuction?.let(AuctionEngine::readBluff)) }
    fun passAuction() = _uiState.update { it.copy(activeAuction = it.activeAuction?.let(AuctionEngine::passAuction)) }
    fun closeAuction() = _uiState.update { ui ->
        val popped = if (NavigationReducer.currentGameRoute(ui.realm) == GameRoute.Auction) NavigationReducer.popGameRoute(ui) else ui
        popped.copy(activeAuction = null)
    }

    fun endDay() {
        val before = _uiState.value.save
        val after = GameDayProcessor.advanceDay(before, rng)
        val recap = DailyRecapBuilder.build(before, after)
        commitState(after, true, "Gün ${after.day} başladı.", sound = SoundEvent.CLICK) {
            it.copy(dailyRecap = recap, liveNotification = null, crisisSheetDismissed = false)
        }
    }

    fun upgradeTier() = careerActions.upgradeTier()
    fun takeLoan(offer: LoanOffer) = careerActions.takeLoan(offer)
    fun hireSalesAdvisor() = careerActions.hireSalesAdvisor()
    fun openDistrictBranch() = careerActions.openDistrictBranch()
    fun buyFleetUnit() = careerActions.buyFleetUnit()
    fun resolveCrisis(option: CrisisOption) = careerActions.resolveCrisis(option)

    // --- Persistence Delegates ---
    fun startNewCareer(playerName: String, galleryName: String) = persistence.startNewCareer(playerName, galleryName)
    fun exportBackupJson(): String = persistence.exportBackupJson()
    fun importBackupJson(raw: String, onDone: (() -> Unit)? = null) = persistence.importBackupJson(raw, onDone)
    fun restoreSnapshot(day: Int) = persistence.restoreSnapshot(day)
    fun resetCareer() = persistence.resetCareer()

    private fun runLiveTick() {
        val ui = _uiState.value
        if (ui.realm !is AppRealm.InGame || !ui.save.initialized || ui.save.crisisActive) return
        if (!mutationLock.compareAndSet(false, true)) return
        try {
            val result = LiveMarketEngine.processTick(_uiState.value.save, System.currentTimeMillis(), rng)
            if (!result.changed) return
            val nextNotif = if (_uiState.value.settings.tipsEnabled) result.notifications.firstOrNull() ?: _uiState.value.liveNotification else null
            _uiState.update { it.copy(save = result.nextState, liveNotification = nextNotif) }
            try {
                storage.saveStateTransaction(result.nextState, saveDaySnapshot = false)
            } catch (_: Exception) {
                // Non-fatal background tick save error; next user mutation persists state
            }
        } finally { mutationLock.set(false) }
    }

    private fun emitFeedback(strongHaptic: Boolean, sound: SoundEvent) = _uiState.update {
        it.copy(
            hapticSignal = if (it.settings.hapticEnabled) HapticSignal(System.nanoTime(), strongHaptic) else it.hapticSignal,
            soundSignal = if (it.settings.soundEnabled) SoundSignal(System.nanoTime(), sound) else it.soundSignal
        )
    }

    private fun showError(message: String) {
        _uiState.update { it.copy(statusBanner = message) }
        emitFeedback(false, SoundEvent.ERROR)
    }

    private fun commitState(
        nextSave: GameSaveState,
        saveSnapshot: Boolean,
        banner: String?,
        newSale: SoldCarRecord? = null,
        updatedEquipment: Set<String>? = null,
        updatedSkills: Set<String>? = null,
        sound: SoundEvent? = null,
        uiTransform: (GameUiState) -> GameUiState = { it }
    ) {
        if (!mutationLock.compareAndSet(false, true)) return
        val prev = _uiState.value
        val nextEq = updatedEquipment ?: prev.ownedEquipment
        val nextSk = updatedSkills ?: prev.unlockedSkills
        val nextProgress = StoredProgress(nextEq.toList(), nextSk.toList(), prev.favorites.toList())
        _uiState.value = uiTransform(
            prev.copy(
                save = nextSave, statusBanner = banner, ownedEquipment = nextEq, unlockedSkills = nextSk,
                salesHistory = if (newSale != null) listOf(newSale) + prev.salesHistory else prev.salesHistory,
                soundSignal = if (sound != null && prev.settings.soundEnabled) SoundSignal(System.nanoTime(), sound) else prev.soundSignal
            )
        )
        scope.launch {
            try {
                storage.saveStateTransaction(nextSave, saveSnapshot, newSale, nextProgress)
                if (updatedEquipment != null || updatedSkills != null) progressStorage?.saveProgress(nextProgress)
                if (saveSnapshot) {
                    val snaps = runCatching { storage.listSnapshotDays() }.getOrDefault(prev.snapshotDays)
                    _uiState.update { it.copy(snapshotDays = snaps) }
                }
            } catch (_: Exception) {
                _uiState.value = prev.copy(statusBanner = "Yerel kayıt başarısız oldu, işlem geri alındı.")
                emitFeedback(false, SoundEvent.ERROR)
            } finally { mutationLock.set(false) }
        }
    }
}
