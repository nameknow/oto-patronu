package com.otopatronu.engine

import com.otopatronu.data.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToLong
import kotlin.random.Random

class GameStateHolder(private val database: GameDatabase) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val rng = Random(System.currentTimeMillis())
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()
    private val ticker = LiveMarketTicker(scope, intervalMs = 17_000L) { runLiveTick() }

    private val listingCalls = ListingCallDelegate(
        getUi = { _uiState.value },
        updateUi = { block -> _uiState.update(block) },
        persist = { s, snap, banner, sale -> persistAndApply(s, snap, banner, sale) },
        haptic = { strong -> triggerHaptic(strong) }
    )

    private val careerActions = CareerActionDelegate(
        getUi = { _uiState.value },
        updateUi = { block -> _uiState.update(block) },
        persist = { s, snap, banner, sale -> persistAndApply(s, snap, banner, sale) },
        haptic = { strong -> triggerHaptic(strong) },
        rng = rng
    )

    init {
        scope.launch {
            val loaded = runCatching { database.loadState() }.getOrNull()
            val snaps = runCatching { database.listSnapshotDays() }.getOrDefault(emptyList())
            val sales = runCatching { database.loadSalesHistory() }.getOrDefault(emptyList())
            val normalized = loaded?.let { s ->
                s.copy(listings = s.listings.map { if (it.title.isBlank()) ListingFactory.enrich(it) else it })
            }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    save = normalized ?: GameSaveState(initialized = false),
                    selectedWorkshopCarId = normalized?.inventory?.firstOrNull()?.uid,
                    snapshotDays = snaps,
                    salesHistory = sales
                )
            }
        }
    }

    fun setAppForeground(inForeground: Boolean) = ticker.setForeground(inForeground)
    fun syncProgression(equipment: Set<String>, skills: Set<String>) =
        _uiState.update { it.copy(ownedEquipment = equipment, unlockedSkills = skills) }

    fun startNewCareer(playerName: String, galleryName: String) =
        persistAndApply(GameDayProcessor.createInitialState(playerName, galleryName, rng), true, "Kariyer başladı. İlk fırsatlar SarıSite'de.")

    fun selectTab(tab: NavTab) = _uiState.update {
        val defaultWorkshop = if (tab == NavTab.SANAYI && it.selectedWorkshopCarId == null) it.save.inventory.firstOrNull()?.uid else it.selectedWorkshopCarId
        it.copy(activeTab = tab, selectedWorkshopCarId = defaultWorkshop, statusBanner = null)
    }

    fun selectMarketChannel(channel: MarketChannelTab) = _uiState.update { it.copy(marketChannel = channel) }
    fun clearBanner() = _uiState.update { it.copy(statusBanner = null) }
    fun dismissLiveNotification() = _uiState.update { it.copy(liveNotification = null) }
    fun dismissDailyRecap() = _uiState.update { it.copy(dailyRecap = null) }
    fun openListingDetail(listingId: String) = _uiState.update { it.copy(inspectingListingId = listingId, inspectingCarId = null, liveNotification = null) }
    fun openOwnedInspection(carUid: String) = _uiState.update { it.copy(inspectingCarId = carUid, inspectingListingId = null) }
    fun closeInspection() = _uiState.update { it.copy(inspectingCarId = null, inspectingListingId = null, inspectionSheetListingId = null) }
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

    fun performInspectionOnOwned(carUid: String) {
        val state = _uiState.value.save
        val car = state.inventory.firstOrNull { it.uid == carUid } ?: return
        if (car.inspected) return
        if (state.cash < car.inspectionFee) return showBanner("Ekspertiz ücreti için nakit yetersiz.")
        val inspected = CarGenerator.inspectCar(car).copy(revealedStories = car.storyTags, expensesSpent = car.expensesSpent + car.inspectionFee)
        persistAndApply(state.copy(cash = state.cash - car.inspectionFee, inventory = state.inventory.map { if (it.uid == carUid) inspected else it }), false, "Araç ekspertizi tamamlandı.")
        triggerHaptic(false)
    }

    fun spendCash(amount: Long, successBanner: String): Boolean {
        val state = _uiState.value.save
        if (amount <= 0L || state.cash < amount) {
            showBanner("Bu işlem için yeterli nakit yok.")
            return false
        }
        persistAndApply(state.copy(cash = state.cash - amount), false, successBanner)
        return true
    }

    fun startBuyNegotiation(listingId: String) {
        val state = _uiState.value.save
        if (state.inventory.size >= state.tier.capacity) return showBanner("Galeri kapasitesi dolu. Önce araç sat veya kademe atla.")
        val listing = state.listings.firstOrNull { it.id == listingId } ?: return
        _uiState.update { it.copy(activeNegotiation = NegotiationEngine.startBuySession(listing, state.reputation), inspectingListingId = null, callingListingId = null) }
    }

    fun buyListingInstant(listingId: String) {
        val ui = _uiState.value
        if (ui.save.inventory.size >= ui.save.tier.capacity) return showBanner("Galeri kapasitesi dolu.")
        val listing = ui.save.listings.firstOrNull { it.id == listingId } ?: return
        val res = DealActions.executeBuy(ui.save, listing.id, listing.askingPrice, "cekici" in ui.ownedEquipment, System.currentTimeMillis())
            ?: return showBanner("Toplam alış maliyeti için nakit yetersiz.")
        persistAndApply(res.nextState, false, res.banner)
        _uiState.update { it.copy(inspectingListingId = null, selectedWorkshopCarId = it.selectedWorkshopCarId ?: res.newCarUid) }
        triggerHaptic(true)
    }

    fun startSellNegotiation(carUid: String, offerId: String, hideFlaws: Boolean) {
        val state = _uiState.value.save
        val car = state.inventory.firstOrNull { it.uid == carUid } ?: return
        val offer = state.buyerOffers.firstOrNull { it.id == offerId } ?: return
        if (offer.tradeInCar != null) return showBanner("Takas teklifleri doğrudan kabul edilir.")
        _uiState.update { it.copy(activeNegotiation = NegotiationEngine.startSellSession(car, offer, state.reputation, hideFlaws), sellingCarId = null) }
    }

    fun acceptSellOfferInstant(carUid: String, offerId: String, hideFlaws: Boolean) {
        val state = _uiState.value.save
        val car = state.inventory.firstOrNull { it.uid == carUid } ?: return
        val offer = state.buyerOffers.firstOrNull { it.id == offerId } ?: return
        if (offer.tradeInCar != null) {
            val res = TradeInEngine.executeTradeIn(state, car, offer) ?: return showBanner("Takas için garaj kapasitesi uygun değil.")
            persistAndApply(res.nextState, false, res.summary, newSale = res.saleRecord)
            _uiState.update { it.copy(sellingCarId = null) }
            triggerHaptic(true)
            return
        }
        val res = DealActions.executeSell(state, carUid, offer.id, offer.offerPrice, hideFlaws, rng) ?: return
        persistAndApply(res.nextState, false, res.banner, newSale = res.saleRecord)
        _uiState.update { it.copy(sellingCarId = null) }
        triggerHaptic(true)
    }

    fun askNegotiationQuestion(key: String) = _uiState.update { it.copy(activeNegotiation = it.activeNegotiation?.let { s -> NegotiationEngine.askQuestion(s, key) }) }
    fun attemptNegotiationBluff() = updateNegotiation { NegotiationEngine.attemptBluff(it) }
    fun drinkNegotiationTea() = updateNegotiation { NegotiationEngine.drinkTea(it) }
    fun presentNegotiationEvidence() { updateNegotiation { NegotiationEngine.presentEvidence(it) }; triggerHaptic(true) }
    fun presentNegotiationFlaw(key: String) = _uiState.update { it.copy(activeNegotiation = it.activeNegotiation?.let { s -> NegotiationEngine.presentFlaw(s, key) }) }
    fun presentNegotiationStrength(key: String) = _uiState.update { it.copy(activeNegotiation = it.activeNegotiation?.let { s -> NegotiationEngine.presentStrength(s, key) }) }
    fun submitNegotiationOffer(amount: Long) = updateNegotiation { NegotiationEngine.submitOffer(it, amount) }
    fun acceptCurrentNegotiation() = updateNegotiation { NegotiationEngine.acceptCurrent(it) }
    fun closeNegotiation() = _uiState.update { it.copy(activeNegotiation = null) }

    fun confirmBuyDeal() {
        val ui = _uiState.value
        val session = ui.activeNegotiation ?: return
        if (session.mode != NegotiationMode.BUY || session.status != NegotiationStatus.ACCEPTED) return
        val res = DealActions.executeBuy(ui.save, session.targetId, session.currentCounter, "cekici" in ui.ownedEquipment, System.currentTimeMillis())
            ?: return showBanner("Toplam maliyet (noter/vergi/çekici dahil) için nakit yetersiz.")
        persistAndApply(res.nextState, false, res.banner)
        _uiState.update { it.copy(activeNegotiation = null, selectedWorkshopCarId = it.selectedWorkshopCarId ?: res.newCarUid) }
        triggerHaptic(true)
    }

    private fun updateNegotiation(transform: (NegotiationSession) -> NegotiationSession) {
        val current = _uiState.value.activeNegotiation ?: return
        val updated = transform(current)
        _uiState.update { it.copy(activeNegotiation = updated) }
        if (updated.status == NegotiationStatus.ACCEPTED && updated.mode == NegotiationMode.SELL) {
            val res = DealActions.executeSell(_uiState.value.save, updated.carUid, updated.targetId, updated.currentCounter, updated.hideFlawsOnSale, rng)
            if (res != null) persistAndApply(res.nextState, false, res.banner, newSale = res.saleRecord)
            _uiState.update { it.copy(activeNegotiation = null) }
            triggerHaptic(true)
        } else if (updated.status == NegotiationStatus.WALKED_AWAY && updated.mode == NegotiationMode.SELL) {
            persistAndApply(_uiState.value.save.copy(buyerOffers = _uiState.value.save.buyerOffers.filterNot { it.id == updated.targetId }), false, "Alıcı pazarlıktan çekildi.")
        }
    }

    fun listCarForSale(carUid: String, price: Long, hideFlaws: Boolean) {
        val state = _uiState.value.save
        val updated = state.inventory.map {
            if (it.uid == carUid) it.copy(isListedForSale = true, listingPrice = price.coerceAtLeast(EconomyEngine.MIN_CAR_VALUE), hiddenFlawDisclosedOnSale = !hideFlaws) else it
        }
        persistAndApply(state.copy(inventory = updated), false, "Araç SarıSite'de ilana çıkarıldı.")
    }

    fun expressCompleteLogistics(carUid: String) {
        val state = _uiState.value.save
        val now = System.currentTimeMillis()
        val car = state.inventory.firstOrNull { it.uid == carUid } ?: return
        val inTransit = LogisticsEngine.isInTransit(car, now)
        val inWorkshop = LogisticsEngine.isInWorkshop(car, now)
        if (!inTransit && !inWorkshop) return
        val fee = if (inTransit) LogisticsEngine.EXPRESS_TRANSIT_FEE else LogisticsEngine.EXPRESS_WORKSHOP_FEE
        if (state.cash < fee) return showBanner("Ekspres hizmet için yeterli nakit yok.")
        val nextCar = car.copy(
            transitUntilMs = if (inTransit) 0L else car.transitUntilMs,
            workshopUntilMs = if (!inTransit && inWorkshop) 0L else car.workshopUntilMs,
            expensesSpent = car.expensesSpent + fee
        )
        persistAndApply(state.copy(cash = state.cash - fee, inventory = state.inventory.map { if (it.uid == carUid) nextCar else it }), false, if (inTransit) "Ekspres çekici ile araç hemen galeride!" else "Ekspres usta mesaisiyle işlem tamamlandı!")
        triggerHaptic(false)
    }

    fun fulfillVipOrder(order: VipOrder, carUid: String) {
        val res = DealActions.executeVipSale(_uiState.value.save, order, carUid) ?: return
        persistAndApply(res.nextState, false, res.banner, newSale = res.saleRecord)
        triggerHaptic(true)
    }

    fun applyWorkshopMod(carUid: String, mod: CarModType, extraDiscount: Double = 0.0) {
        val state = _uiState.value.save
        val car = state.inventory.firstOrNull { it.uid == carUid } ?: return
        val quote = EconomyEngine.calculateModQuote(car, mod, state.tier, state.season, state.activeEvent)
        if (!quote.available) return
        val finalCost = ((quote.cost * (1.0 - extraDiscount.coerceIn(0.0, 0.25))) / 500.0).roundToLong() * 500L
        if (state.cash < finalCost) return showBanner("Sanayi işlemi için nakit yetersiz.")
        val updatedCar = DealActions.applyModMutation(car, mod, finalCost, System.currentTimeMillis())
        val dur = LogisticsEngine.workshopDurationMs(mod)
        persistAndApply(state.copy(cash = state.cash - finalCost, inventory = state.inventory.map { if (it.uid == carUid) updatedCar else it }), false, if (dur > 0L) "${mod.label} başladı (${dur / 1000} sn sürecek)." else "${mod.label} uygulandı.")
    }

    fun startNewAuction() {
        val state = _uiState.value.save
        if (state.inventory.size >= state.tier.capacity) return showBanner("Galeri kapasitesi dolu.")
        var counter = state.nextIdCounter
        val car = CarGenerator.generateCar(CarCatalog.forTier(state.tier).random(rng), AcquisitionChannel.IHALE, state.day, state.season, state.activeEvent, { "auc_${counter++}" }, rng)
        persistAndApply(state.copy(nextIdCounter = counter), false, null)
        _uiState.update { it.copy(activeAuction = AuctionEngine.startAuction(car, state.season, state.activeEvent, rng)) }
    }

    fun placeAuctionBid(increment: Long) {
        val current = _uiState.value.activeAuction ?: return
        val next = AuctionEngine.placeBid(current, increment, rng)
        _uiState.update { it.copy(activeAuction = next) }
        triggerHaptic(next.status == AuctionStatus.WON)
        if (next.status == AuctionStatus.WON) {
            val state = _uiState.value.save
            val wonCar = next.car.copy(purchasePrice = next.currentBid, listingPrice = next.estimatedFairValue)
            persistAndApply(state.copy(cash = state.cash - next.currentBid, inventory = state.inventory + wonCar), false, "İhale kazanıldı: ${wonCar.brand} ${wonCar.model}")
        }
    }

    fun readAuctionBluff() = _uiState.update { it.copy(activeAuction = it.activeAuction?.let(AuctionEngine::readBluff)) }
    fun passAuction() = _uiState.update { it.copy(activeAuction = it.activeAuction?.let(AuctionEngine::passAuction)) }
    fun closeAuction() = _uiState.update { it.copy(activeAuction = null) }

    fun endDay() {
        val before = _uiState.value.save
        val after = GameDayProcessor.advanceDay(before, rng)
        persistAndApply(after, true, "Gün ${after.day} başladı.")
        _uiState.update { it.copy(dailyRecap = DailyRecapBuilder.build(before, after), liveNotification = null) }
    }

    fun upgradeTier() = careerActions.upgradeTier()
    fun takeLoan(offer: LoanOffer) = careerActions.takeLoan(offer)
    fun hireSalesAdvisor() = careerActions.hireSalesAdvisor()
    fun openDistrictBranch() = careerActions.openDistrictBranch()
    fun buyFleetUnit() = careerActions.buyFleetUnit()
    fun resolveCrisis(option: CrisisOption) = careerActions.resolveCrisis(option)

    fun exportBackupJson(favorites: Set<String>): String {
        val ui = _uiState.value
        return BackupCodec.encode(ui.save, ui.salesHistory, ui.ownedEquipment, ui.unlockedSkills, favorites)
    }

    fun importBackupJson(raw: String, onRestoreProgress: (Set<String>, Set<String>, Set<String>) -> Unit) {
        val backup = BackupCodec.decode(raw) ?: return showBanner("Geçersiz veya bozuk yedek dosyası.")
        scope.launch {
            database.saveStateTransaction(backup.save, saveDaySnapshot = true)
            database.replaceSalesHistory(backup.salesHistory)
            val snaps = runCatching { database.listSnapshotDays() }.getOrDefault(emptyList())
            val eq = backup.ownedEquipment.toSet()
            val sk = backup.unlockedSkills.toSet()
            onRestoreProgress(eq, sk, backup.favorites.toSet())
            _uiState.update {
                it.copy(
                    save = backup.save, salesHistory = backup.salesHistory, snapshotDays = snaps,
                    ownedEquipment = eq, unlockedSkills = sk,
                    statusBanner = "Kariyer yedeği geri yüklendi (Gün ${backup.save.day})."
                )
            }
        }
    }

    fun restoreSnapshot(day: Int) {
        scope.launch {
            val restored = runCatching { database.restoreSnapshot(day) }.getOrNull() ?: return@launch
            val snaps = runCatching { database.listSnapshotDays() }.getOrDefault(emptyList())
            _uiState.update { it.copy(save = restored, snapshotDays = snaps, statusBanner = "Gün $day yedeğine dönüldü.") }
        }
    }

    fun resetCareer() {
        scope.launch {
            database.resetAll()
            _uiState.update { GameUiState(isLoading = false, save = GameSaveState(initialized = false), statusBanner = "Kayıt sıfırlandı.") }
        }
    }

    private fun runLiveTick() {
        val current = _uiState.value.save
        val result = LiveMarketEngine.processTick(current, System.currentTimeMillis(), rng)
        if (!result.changed) return
        _uiState.update { it.copy(save = result.nextState, liveNotification = result.notifications.firstOrNull() ?: it.liveNotification) }
        runCatching { database.saveStateTransaction(result.nextState, saveDaySnapshot = false) }
    }

    private fun triggerHaptic(strong: Boolean) = _uiState.update { it.copy(hapticSignal = HapticSignal(System.nanoTime(), strong)) }
    private fun showBanner(message: String) = _uiState.update { it.copy(statusBanner = message) }

    private fun persistAndApply(nextSave: GameSaveState, saveSnapshot: Boolean, banner: String?, newSale: SoldCarRecord? = null) {
        _uiState.update {
            it.copy(save = nextSave, statusBanner = banner, salesHistory = if (newSale != null) listOf(newSale) + it.salesHistory else it.salesHistory)
        }
        scope.launch {
            try {
                database.saveStateTransaction(nextSave, saveSnapshot, newSale)
                if (saveSnapshot) _uiState.update { it.copy(snapshotDays = database.listSnapshotDays()) }
            } catch (_: Exception) { showBanner("Yerel kayıt sırasında geçici hata oluştu.") }
        }
    }
}
