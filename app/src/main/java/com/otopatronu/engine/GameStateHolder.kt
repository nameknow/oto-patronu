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

data class GameUiState(
    val isLoading: Boolean = true,
    val save: GameSaveState = GameSaveState(),
    val activeTab: NavTab = NavTab.GALERI,
    val marketChannel: MarketChannelTab = MarketChannelTab.OTO_PAZARI,
    val inspectingCarId: String? = null,
    val inspectingListingId: String? = null,
    val sellingCarId: String? = null,
    val selectedWorkshopCarId: String? = null,
    val activeNegotiation: NegotiationSession? = null,
    val activeAuction: AuctionState? = null,
    val snapshotDays: List<Int> = emptyList(),
    val statusBanner: String? = null
)

class GameStateHolder(private val database: GameDatabase) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val rng = Random(System.currentTimeMillis())
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        scope.launch {
            val loaded = runCatching { database.loadState() }.getOrNull()
            val snaps = runCatching { database.listSnapshotDays() }.getOrDefault(emptyList())
            _uiState.update {
                it.copy(
                    isLoading = false,
                    save = loaded ?: GameSaveState(initialized = false),
                    selectedWorkshopCarId = loaded?.inventory?.firstOrNull()?.uid,
                    snapshotDays = snaps
                )
            }
        }
    }

    fun startNewCareer(playerName: String, galleryName: String) =
        persistAndApply(GameDayProcessor.createInitialState(playerName, galleryName, rng), true, "Kariyer başladı. İlk fırsatlar SarıSite'de.")

    fun selectTab(tab: NavTab) = _uiState.update {
        val defaultWorkshop = if (tab == NavTab.SANAYI && it.selectedWorkshopCarId == null) it.save.inventory.firstOrNull()?.uid else it.selectedWorkshopCarId
        it.copy(activeTab = tab, selectedWorkshopCarId = defaultWorkshop, statusBanner = null)
    }

    fun selectMarketChannel(channel: MarketChannelTab) = _uiState.update { it.copy(marketChannel = channel) }
    fun clearBanner() = _uiState.update { it.copy(statusBanner = null) }
    fun openListingDetail(listingId: String) = _uiState.update { it.copy(inspectingListingId = listingId, inspectingCarId = null) }
    fun openOwnedInspection(carUid: String) = _uiState.update { it.copy(inspectingCarId = carUid, inspectingListingId = null) }
    fun closeInspection() = _uiState.update { it.copy(inspectingCarId = null, inspectingListingId = null) }
    fun openSellSheet(carUid: String) = _uiState.update { it.copy(sellingCarId = carUid) }
    fun closeSellSheet() = _uiState.update { it.copy(sellingCarId = null) }
    fun selectWorkshopCar(carUid: String) = _uiState.update { it.copy(selectedWorkshopCarId = carUid) }

    fun spendCash(amount: Long, successBanner: String): Boolean {
        val state = _uiState.value.save
        if (amount <= 0L) return false
        if (state.cash < amount) {
            showBanner("Bu işlem için yeterli nakit yok.")
            return false
        }
        persistAndApply(state.copy(cash = state.cash - amount), false, successBanner)
        return true
    }

    fun performInspectionOnListing(listingId: String) {
        val state = _uiState.value.save
        val listing = state.listings.firstOrNull { it.id == listingId } ?: return
        if (!listing.car.canInspect || listing.car.inspected) return
        if (state.cash < listing.car.inspectionFee) return showBanner("Ekspertiz için yeterli nakit yok.")
        val inspected = CarGenerator.inspectCar(listing.car)
        val updated = state.listings.map { if (it.id == listingId) it.copy(car = inspected) else it }
        val note = if (inspected.hiddenFlaws.isNotEmpty()) "${inspected.hiddenFlaws.size} gizli kusur tespit edildi!" else "Gizli kusur bulunmadı, tertemiz."
        persistAndApply(state.copy(cash = state.cash - listing.car.inspectionFee, listings = updated), false, "Ekspertiz tamamlandı: $note")
    }

    fun performInspectionOnOwned(carUid: String) {
        val state = _uiState.value.save
        val car = state.inventory.firstOrNull { it.uid == carUid } ?: return
        if (car.inspected) return
        if (state.cash < car.inspectionFee) return showBanner("Ekspertiz ücreti için nakit yetersiz.")
        val inspected = CarGenerator.inspectCar(car)
        persistAndApply(state.copy(cash = state.cash - car.inspectionFee, inventory = state.inventory.map { if (it.uid == carUid) inspected else it }), false, "Araç ekspertizi tamamlandı.")
    }

    fun startBuyNegotiation(listingId: String) {
        val state = _uiState.value.save
        if (state.inventory.size >= state.tier.capacity) return showBanner("Galeri kapasitesi dolu. Önce araç sat veya kademe atla.")
        val listing = state.listings.firstOrNull { it.id == listingId } ?: return
        _uiState.update { it.copy(activeNegotiation = NegotiationEngine.startBuySession(listing, state.reputation), inspectingListingId = null) }
    }

    fun buyListingInstant(listingId: String) {
        val state = _uiState.value.save
        if (state.inventory.size >= state.tier.capacity) return showBanner("Galeri kapasitesi dolu.")
        val listing = state.listings.firstOrNull { it.id == listingId } ?: return
        if (state.cash < listing.askingPrice) return showBanner("Bu araç için nakit yetersiz.")
        completeBuy(state, listing.id, listing.askingPrice)
    }

    fun startSellNegotiation(carUid: String, offerId: String, hideFlaws: Boolean) {
        val state = _uiState.value.save
        val car = state.inventory.firstOrNull { it.uid == carUid } ?: return
        val offer = state.buyerOffers.firstOrNull { it.id == offerId } ?: return
        _uiState.update { it.copy(activeNegotiation = NegotiationEngine.startSellSession(car, offer, state.reputation, hideFlaws), sellingCarId = null) }
    }

    fun acceptSellOfferInstant(carUid: String, offerId: String, hideFlaws: Boolean) {
        val state = _uiState.value.save
        val offer = state.buyerOffers.firstOrNull { it.id == offerId } ?: return
        completeSell(state, carUid, offer.id, offer.offerPrice, hideFlaws)
    }

    fun askNegotiationQuestion(key: String) = _uiState.update { it.copy(activeNegotiation = it.activeNegotiation?.let { s -> NegotiationEngine.askQuestion(s, key) }) }
    fun attemptNegotiationBluff() = updateNegotiation { NegotiationEngine.attemptBluff(it) }
    fun presentNegotiationFlaw(key: String) = _uiState.update { it.copy(activeNegotiation = it.activeNegotiation?.let { s -> NegotiationEngine.presentFlaw(s, key) }) }
    fun presentNegotiationStrength(key: String) = _uiState.update { it.copy(activeNegotiation = it.activeNegotiation?.let { s -> NegotiationEngine.presentStrength(s, key) }) }
    fun submitNegotiationOffer(amount: Long) = updateNegotiation { NegotiationEngine.submitOffer(it, amount) }
    fun acceptCurrentNegotiation() = updateNegotiation { NegotiationEngine.acceptCurrent(it) }
    fun closeNegotiation() = _uiState.update { it.copy(activeNegotiation = null) }

    private fun updateNegotiation(transform: (NegotiationSession) -> NegotiationSession) {
        val current = _uiState.value.activeNegotiation ?: return
        val updated = transform(current)
        _uiState.update { it.copy(activeNegotiation = updated) }
        if (updated.status == NegotiationStatus.ACCEPTED) {
            val state = _uiState.value.save
            if (updated.mode == NegotiationMode.BUY) {
                if (state.cash < updated.currentCounter) return showBanner("Anlaşılan tutar için nakit yetersiz.")
                completeBuy(state, updated.targetId, updated.currentCounter)
            } else {
                completeSell(state, updated.carUid, updated.targetId, updated.currentCounter, updated.hideFlawsOnSale)
            }
            _uiState.update { it.copy(activeNegotiation = null) }
        } else if (updated.status == NegotiationStatus.WALKED_AWAY && updated.mode == NegotiationMode.SELL) {
            persistAndApply(_uiState.value.save.copy(buyerOffers = _uiState.value.save.buyerOffers.filterNot { it.id == updated.targetId }), false, "Alıcı pazarlıktan çekildi.")
        }
    }

    private fun completeBuy(state: GameSaveState, listingId: String, paidPrice: Long) {
        val listing = state.listings.firstOrNull { it.id == listingId } ?: return
        val fair = EconomyEngine.calculateFairMarketValue(listing.car, state.season, state.activeEvent, !listing.car.inspected)
        val car = listing.car.copy(purchasePrice = paidPrice, listingPrice = fair, acquiredDay = state.day)
        val banner = if (!car.inspected && car.hiddenFlaws.isNotEmpty()) {
            "Satın alındı! Dikkat: Ekspertizsiz araçta ${car.hiddenFlaws.size} gizli kusur riski var."
        } else "${car.brand} ${car.model} garaja eklendi."
        persistAndApply(state.copy(cash = state.cash - paidPrice, inventory = state.inventory + car, listings = state.listings.filterNot { it.id == listingId }), false, banner)
        _uiState.update { it.copy(inspectingListingId = null, selectedWorkshopCarId = it.selectedWorkshopCarId ?: car.uid) }
    }

    private fun completeSell(state: GameSaveState, carUid: String, offerId: String, salePrice: Long, hideFlaws: Boolean) {
        val car = state.inventory.firstOrNull { it.uid == carUid } ?: return
        val proceeds = if (car.isConsignment) car.consignmentCommission else salePrice
        val profit = if (car.isConsignment) car.consignmentCommission else (salePrice - car.purchasePrice)
        val newDisputes = state.pendingDisputes.toMutableList()
        var repDelta = if (profit >= 0L) 0.05 else 0.01
        val ethicsDelta = if (hideFlaws && car.hiddenFlaws.isNotEmpty()) -8 else 2
        if (hideFlaws && car.hiddenFlaws.isNotEmpty()) {
            val worst = car.hiddenFlaws.maxBy { it.severity }
            newDisputes.add(PendingDispute("dp_${state.nextIdCounter}", "${car.brand} ${car.model}", state.day + 2 + rng.nextInt(3), ((salePrice * 0.16) / 1_000.0).roundToLong() * 1_000L, 0.35, worst.label))
            repDelta -= 0.05
        } else repDelta += 0.03

        val next = state.copy(
            cash = state.cash + proceeds, reputation = (state.reputation + repDelta).coerceIn(1.0, 5.0),
            ethicsScore = (state.ethicsScore + ethicsDelta).coerceIn(0, 100), totalSalesCount = state.totalSalesCount + 1,
            totalProfit = state.totalProfit + profit, weeklyProfitAccumulator = state.weeklyProfitAccumulator + profit.coerceAtLeast(0L),
            inventory = state.inventory.filterNot { it.uid == carUid }, buyerOffers = state.buyerOffers.filterNot { it.carUid == carUid || it.id == offerId },
            pendingDisputes = newDisputes, nextIdCounter = state.nextIdCounter + 1L
        )
        persistAndApply(next, false, "Satış tamamlandı: ${car.brand} ${car.model}")
        _uiState.update { it.copy(sellingCarId = null) }
    }

    fun listCarForSale(carUid: String, price: Long, hideFlaws: Boolean) {
        val state = _uiState.value.save
        val updated = state.inventory.map {
            if (it.uid == carUid) it.copy(isListedForSale = true, listingPrice = price.coerceAtLeast(EconomyEngine.MIN_CAR_VALUE), hiddenFlawDisclosedOnSale = !hideFlaws) else it
        }
        persistAndApply(state.copy(inventory = updated), false, "Araç SarıSite'de ilana çıkarıldı.")
    }

    fun fulfillVipOrder(order: VipOrder, carUid: String) {
        val state = _uiState.value.save
        val car = state.inventory.firstOrNull { it.uid == carUid } ?: return
        val fair = EconomyEngine.calculateFairMarketValue(car, state.season, state.activeEvent)
        val payout = ((fair * order.payoutMultiplier) / 1_000.0).roundToLong() * 1_000L + order.bonusCash
        val profit = payout - car.purchasePrice
        persistAndApply(
            state.copy(
                cash = state.cash + payout, reputation = (state.reputation + 0.12).coerceIn(1.0, 5.0),
                totalSalesCount = state.totalSalesCount + 1, totalProfit = state.totalProfit + profit,
                weeklyProfitAccumulator = state.weeklyProfitAccumulator + profit.coerceAtLeast(0L),
                inventory = state.inventory.filterNot { it.uid == carUid }, vipOrders = state.vipOrders.filterNot { it.id == order.id },
                buyerOffers = state.buyerOffers.filterNot { it.carUid == carUid }
            ), false, "VIP sipariş teslim edildi (+${order.bonusCash} TL prim)."
        )
    }

    fun applyWorkshopMod(carUid: String, mod: CarModType, extraDiscount: Double = 0.0) {
        val state = _uiState.value.save
        val car = state.inventory.firstOrNull { it.uid == carUid } ?: return
        val quote = EconomyEngine.calculateModQuote(car, mod, state.tier, state.season, state.activeEvent)
        if (!quote.available) return
        val finalCost = ((quote.cost * (1.0 - extraDiscount.coerceIn(0.0, 0.25))) / 500.0).roundToLong() * 500L
        if (state.cash < finalCost) return showBanner("Sanayi işlemi için nakit yetersiz.")
        val updatedCar = applyModMutation(car, mod)
        val note = if (extraDiscount > 0.0) "${mod.label} (%10 takım indirimiyle) uygulandı." else "${mod.label} uygulandı."
        persistAndApply(state.copy(cash = state.cash - finalCost, inventory = state.inventory.map { if (it.uid == carUid) updatedCar else it }), false, note)
    }

    private fun applyModMutation(car: CarInstance, mod: CarModType): CarInstance = when (mod) {
        CarModType.DETAYLI_TEMIZLIK -> car.copy(cleaningLevel = 100, appliedMods = car.appliedMods + mod)
        CarModType.GOCUK_DUZELTME -> {
            val p = car.actualParts.mapValues { (z, c) -> if (c == PartCondition.LOKAL_BOYALI && z !in setOf(PartZone.SASE, PartZone.MOTOR, PartZone.SANZIMAN)) PartCondition.ORIJINAL else c }
            car.copy(actualParts = p, disclosedParts = p, appliedMods = car.appliedMods + mod)
        }
        CarModType.BOYA_KAPORTA -> {
            val p = car.actualParts.mapValues { (z, c) -> if (z !in setOf(PartZone.SASE, PartZone.MOTOR, PartZone.SANZIMAN) && c in setOf(PartCondition.BOYALI, PartCondition.DEGISEN)) PartCondition.LOKAL_BOYALI else c }
            car.copy(actualParts = p, disclosedParts = p, appliedMods = car.appliedMods + mod)
        }
        CarModType.MOTOR_REVIZYON -> {
            val p = car.actualParts.toMutableMap().apply { put(PartZone.MOTOR, PartCondition.ORIJINAL); put(PartZone.SANZIMAN, PartCondition.ORIJINAL) }
            car.copy(mechanicalLevel = 98, actualParts = p, disclosedParts = p, hiddenFlaws = car.hiddenFlaws.filterNot { it == HiddenFlawType.SANZIMAN_ARIZASI }, appliedMods = car.appliedMods + mod)
        }
        CarModType.EKSPERTIZ_SERTIFIKA -> CarGenerator.inspectCar(car).copy(hasCertificate = true, appliedMods = car.appliedMods + mod)
        CarModType.SPOR_PAKET -> car.copy(hasSportPackage = true, appliedMods = car.appliedMods + mod)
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
        if (next.status == AuctionStatus.WON) {
            val state = _uiState.value.save
            val wonCar = next.car.copy(purchasePrice = next.currentBid, listingPrice = next.estimatedFairValue)
            persistAndApply(state.copy(cash = state.cash - next.currentBid, inventory = state.inventory + wonCar), false, "İhale kazanıldı: ${wonCar.brand} ${wonCar.model}")
        }
    }

    fun readAuctionBluff() = _uiState.update { it.copy(activeAuction = it.activeAuction?.let(AuctionEngine::readBluff)) }
    fun passAuction() = _uiState.update { it.copy(activeAuction = it.activeAuction?.let(AuctionEngine::passAuction)) }
    fun closeAuction() = _uiState.update { it.copy(activeAuction = null) }
    fun endDay() = persistAndApply(GameDayProcessor.advanceDay(_uiState.value.save, rng), true, "Yeni gün başladı. Piyasa güncellendi.")

    fun upgradeTier() {
        val state = _uiState.value.save
        val next = CareerProgression.nextTier(state.tier) ?: return
        if (!CareerProgression.canUpgrade(state)) return showBanner("Kademe şartları henüz sağlanmadı.")
        persistAndApply(state.copy(cash = state.cash - next.upgradeCost, tier = next, newsFeed = (listOf("Yeni kademe: ${next.title}") + state.newsFeed).take(12)), true, "Tebrikler: ${next.title}")
    }

    fun takeLoan(offer: LoanOffer) = persistAndApply(CareerProgression.applyLoan(_uiState.value.save, offer), false, "${offer.label} hesabına yattı.")

    fun hireSalesAdvisor() {
        val state = _uiState.value.save
        if (state.tier.level < 3 || state.cash < CareerProgression.SALES_ADVISOR_HIRE_COST) return showBanner("Danışman için nakit veya seviye yetersiz.")
        persistAndApply(state.copy(cash = state.cash - CareerProgression.SALES_ADVISOR_HIRE_COST, staff = state.staff.copy(salesAdvisors = state.staff.salesAdvisors + 1)), false, "Satış danışmanı işe alındı.")
    }

    fun openDistrictBranch() {
        val state = _uiState.value.save
        if (state.tier.level < 5 || state.cash < CareerProgression.BRANCH_COST) return showBanner("Şube için İmparatorluk seviyesi ve nakit gerekli.")
        persistAndApply(state.copy(cash = state.cash - CareerProgression.BRANCH_COST, staff = state.staff.copy(branches = state.staff.branches + 1)), false, "Yeni ilçe şubesi açıldı.")
    }

    fun buyFleetUnit() {
        val state = _uiState.value.save
        if (state.tier.level < 5 || state.cash < CareerProgression.FLEET_UNIT_COST) return showBanner("Filo aracı için İmparatorluk seviyesi ve nakit gerekli.")
        persistAndApply(state.copy(cash = state.cash - CareerProgression.FLEET_UNIT_COST, staff = state.staff.copy(fleetUnits = state.staff.fleetUnits + 1)), false, "Filo kiralama aracı eklendi.")
    }

    fun resolveCrisis(option: CrisisOption) = persistAndApply(CareerProgression.applyCrisisRescue(_uiState.value.save, option, rng), true, "${option.label} uygulandı.")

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

    private fun showBanner(message: String) = _uiState.update { it.copy(statusBanner = message) }

    private fun persistAndApply(nextSave: GameSaveState, saveSnapshot: Boolean, banner: String?) {
        _uiState.update { it.copy(save = nextSave, statusBanner = banner) }
        scope.launch {
            try {
                database.saveStateTransaction(nextSave, saveSnapshot)
                if (saveSnapshot) {
                    val snaps = database.listSnapshotDays()
                    _uiState.update { it.copy(snapshotDays = snaps) }
                }
            } catch (_: Exception) {
                showBanner("Yerel kayıt sırasında geçici hata oluştu.")
            }
        }
    }
}
