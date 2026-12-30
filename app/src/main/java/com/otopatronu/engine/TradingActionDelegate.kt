package com.otopatronu.engine

import com.otopatronu.data.*
import kotlin.math.roundToLong
import kotlin.random.Random

internal class TradingActionDelegate(
    private val getUi: () -> GameUiState,
    private val updateUi: ((GameUiState) -> GameUiState) -> Unit,
    private val commit: (
        nextSave: GameSaveState,
        saveSnapshot: Boolean,
        banner: String?,
        newSale: SoldCarRecord?,
        sound: SoundEvent?,
        uiTransform: (GameUiState) -> GameUiState
    ) -> Unit,
    private val feedback: (Boolean, SoundEvent) -> Unit,
    private val showError: (String) -> Unit,
    private val rng: Random
) {
    fun performInspectionOnOwned(carUid: String) {
        val state = getUi().save
        val car = state.inventory.firstOrNull { it.uid == carUid } ?: return
        if (car.inspected) return
        if (state.cash < car.inspectionFee) return showError("Ekspertiz ücreti için nakit yetersiz.")
        val inspected = DealActions.applyFullInspection(car, car.inspectionFee)
        commit(
            state.copy(
                cash = state.cash - car.inspectionFee,
                inventory = state.inventory.map { if (it.uid == carUid) inspected else it }
            ),
            false,
            "Araç ekspertizi tamamlandı.",
            null,
            SoundEvent.INSPECTION_ALERT
        ) { it }
        feedback(false, SoundEvent.INSPECTION_ALERT)
    }

    fun startBuyNegotiation(listingId: String) {
        val state = getUi().save
        if (state.inventory.size >= state.tier.capacity) {
            return showError("Galeri kapasitesi dolu. Önce araç sat veya kademe atla.")
        }
        val listing = state.listings.firstOrNull { it.id == listingId } ?: return
        updateUi {
            it.copy(
                activeNegotiation = NegotiationEngine.startBuySession(listing, state.reputation),
                callingListingId = null,
                inspectionSheetListingId = null
            )
        }
    }

    fun buyListingInstant(listingId: String) {
        val listing = getUi().save.listings.firstOrNull { it.id == listingId }
            ?: return showError("Bu ilan artık aktif değil.")
        executeBuyPipeline(listing.id, listing.askingPrice, closeNegotiation = false)
    }

    fun confirmBuyDeal() {
        val session = getUi().activeNegotiation ?: return
        if (session.mode != NegotiationMode.BUY || session.status != NegotiationStatus.ACCEPTED) return
        executeBuyPipeline(session.targetId, session.currentCounter, closeNegotiation = true)
    }

    private fun executeBuyPipeline(listingId: String, agreedPrice: Long, closeNegotiation: Boolean) {
        val ui = getUi()
        when (val res = DealActions.validateAndExecuteBuy(ui.save, listingId, agreedPrice, "cekici" in ui.ownedEquipment, System.currentTimeMillis())) {
            is BuyValidationResult.Failure -> showError(res.reason)
            is BuyValidationResult.Success -> {
                val r = res.result
                commit(r.nextState, false, r.banner, null, SoundEvent.DEAL_SUCCESS) { cur ->
                    val popped = if (NavigationReducer.currentGameRoute(cur.realm) == GameRoute.ListingDetail(listingId)) {
                        NavigationReducer.popGameRoute(cur)
                    } else cur
                    popped.copy(
                        activeNegotiation = if (closeNegotiation) null else popped.activeNegotiation,
                        selectedWorkshopCarId = popped.selectedWorkshopCarId ?: r.newCarUid
                    )
                }
                feedback(true, SoundEvent.DEAL_SUCCESS)
            }
        }
    }

    fun startSellNegotiation(carUid: String, offerId: String, hideFlaws: Boolean) {
        val state = getUi().save
        val car = state.inventory.firstOrNull { it.uid == carUid } ?: return
        val offer = state.buyerOffers.firstOrNull { it.id == offerId } ?: return
        if (offer.tradeInCar != null) return showError("Takas teklifleri doğrudan kabul edilir.")
        updateUi { it.copy(activeNegotiation = NegotiationEngine.startSellSession(car, offer, state.reputation, hideFlaws), sellingCarId = null) }
    }

    fun acceptSellOfferInstant(carUid: String, offerId: String, hideFlaws: Boolean) {
        val state = getUi().save
        val car = state.inventory.firstOrNull { it.uid == carUid } ?: return
        val offer = state.buyerOffers.firstOrNull { it.id == offerId } ?: return
        if (offer.tradeInCar != null) {
            val res = TradeInEngine.executeTradeIn(state, car, offer) ?: return showError("Takas için garaj kapasitesi uygun değil.")
            commit(res.nextState, false, res.summary, res.saleRecord, SoundEvent.DEAL_SUCCESS) { it.copy(sellingCarId = null) }
            feedback(true, SoundEvent.DEAL_SUCCESS)
            return
        }
        val res = DealActions.executeSell(state, carUid, offer.id, offer.offerPrice, hideFlaws, rng) ?: return
        commit(res.nextState, false, res.banner, res.saleRecord, SoundEvent.DEAL_SUCCESS) { it.copy(sellingCarId = null) }
        feedback(true, SoundEvent.DEAL_SUCCESS)
    }

    fun updateNegotiation(transform: (NegotiationSession) -> NegotiationSession) {
        val current = getUi().activeNegotiation ?: return
        val updated = transform(current)
        if (updated.status == NegotiationStatus.ACCEPTED && updated.mode == NegotiationMode.SELL) {
            val res = DealActions.executeSell(getUi().save, updated.carUid, updated.targetId, updated.currentCounter, updated.hideFlawsOnSale, rng)
            if (res != null) {
                commit(res.nextState, false, res.banner, res.saleRecord, SoundEvent.DEAL_SUCCESS) { it.copy(activeNegotiation = null) }
                feedback(true, SoundEvent.DEAL_SUCCESS)
            } else {
                updateUi { it.copy(activeNegotiation = null) }
            }
        } else if (updated.status == NegotiationStatus.WALKED_AWAY && updated.mode == NegotiationMode.SELL) {
            commit(
                getUi().save.copy(buyerOffers = getUi().save.buyerOffers.filterNot { it.id == updated.targetId }),
                false,
                "Alıcı pazarlıktan çekildi.",
                null,
                SoundEvent.ERROR
            ) { it.copy(activeNegotiation = updated) }
        } else {
            updateUi { it.copy(activeNegotiation = updated) }
        }
    }

    fun listCarForSale(carUid: String, price: Long, hideFlaws: Boolean) {
        val state = getUi().save
        val updated = state.inventory.map {
            if (it.uid == carUid) it.copy(isListedForSale = true, listingPrice = price.coerceAtLeast(EconomyEngine.MIN_CAR_VALUE), hiddenFlawDisclosedOnSale = !hideFlaws) else it
        }
        commit(state.copy(inventory = updated), false, "Araç SarıSite'de ilana çıkarıldı.", null, SoundEvent.CLICK) { it }
    }

    fun expressCompleteLogistics(carUid: String) {
        val state = getUi().save
        val now = System.currentTimeMillis()
        val car = state.inventory.firstOrNull { it.uid == carUid } ?: return
        val inTransit = LogisticsEngine.isInTransit(car, now)
        val inWorkshop = LogisticsEngine.isInWorkshop(car, now)
        if (!inTransit && !inWorkshop) return
        val fee = if (inTransit) LogisticsEngine.EXPRESS_TRANSIT_FEE else LogisticsEngine.EXPRESS_WORKSHOP_FEE
        if (state.cash < fee) return showError("Ekspres hizmet için yeterli nakit yok.")
        val nextCar = car.copy(
            transitUntilMs = if (inTransit) 0L else car.transitUntilMs,
            workshopUntilMs = if (!inTransit && inWorkshop) 0L else car.workshopUntilMs,
            expensesSpent = car.expensesSpent + fee
        )
        commit(
            state.copy(cash = state.cash - fee, inventory = state.inventory.map { if (it.uid == carUid) nextCar else it }),
            false,
            if (inTransit) "Ekspres çekici ile araç hemen galeride!" else "Ekspres usta mesaisiyle işlem tamamlandı!",
            null,
            SoundEvent.DEAL_SUCCESS
        ) { it }
    }

    fun fulfillVipOrder(order: VipOrder, carUid: String) {
        val res = DealActions.executeVipSale(getUi().save, order, carUid) ?: return
        commit(res.nextState, false, res.banner, res.saleRecord, SoundEvent.DEAL_SUCCESS) { it }
        feedback(true, SoundEvent.DEAL_SUCCESS)
    }

    fun applyWorkshopMod(carUid: String, mod: CarModType) {
        val ui = getUi()
        val state = ui.save
        val car = state.inventory.firstOrNull { it.uid == carUid } ?: return
        val quote = EconomyEngine.calculateModQuote(car, mod, state.tier, state.season, state.activeEvent)
        if (!quote.available) return
        val discount = if ("takim_cantasi" in ui.ownedEquipment) 0.10 else 0.0
        val finalCost = ((quote.cost * (1.0 - discount)) / 500.0).roundToLong() * 500L
        if (state.cash < finalCost) return showError("Sanayi işlemi için nakit yetersiz.")
        val updatedCar = DealActions.applyModMutation(car, mod, finalCost, System.currentTimeMillis())
        val dur = LogisticsEngine.workshopDurationMs(mod)
        commit(
            state.copy(cash = state.cash - finalCost, inventory = state.inventory.map { if (it.uid == carUid) updatedCar else it }),
            false,
            if (dur > 0L) "${mod.label} başladı (${dur / 1000} sn sürecek)." else "${mod.label} uygulandı.",
            null,
            SoundEvent.DEAL_SUCCESS
        ) { it }
    }

    fun startNewAuction() {
        val state = getUi().save
        if (state.inventory.size >= state.tier.capacity) return showError("Galeri kapasitesi dolu.")
        var counter = state.nextIdCounter
        val car = CarGenerator.generateCar(CarCatalog.forTier(state.tier).random(rng), AcquisitionChannel.IHALE, state.day, state.season, state.activeEvent, { "auc_${counter++}" }, rng)
        val auction = AuctionEngine.startAuction(car, state.season, state.activeEvent, rng)
        commit(state.copy(nextIdCounter = counter), false, null, null, null) { cur ->
            NavigationReducer.pushGameRoute(cur.copy(activeAuction = auction), GameRoute.Auction)
        }
    }

    fun placeAuctionBid(increment: Long) {
        val ui = getUi()
        val current = ui.activeAuction ?: return
        val candidateBid = current.currentBid + increment.coerceAtLeast(5_000L)
        val costs = DealCostEngine.calculateBuyCosts(candidateBid, current.car, ui.save.season, ui.save.activeEvent, "cekici" in ui.ownedEquipment)
        if (ui.save.cash < costs.totalLoad) {
            return showError("Bu teklif için toplam maliyet (noter/vergi/çekici dahil) kasayı aşıyor.")
        }
        val next = AuctionEngine.placeBid(current, increment, rng)
        updateUi { it.copy(activeAuction = next) }
        feedback(next.status == AuctionStatus.WON, if (next.status == AuctionStatus.WON) SoundEvent.DEAL_SUCCESS else SoundEvent.CLICK)
        if (next.status == AuctionStatus.WON) {
            when (val res = DealActions.validateAndExecuteAuctionWin(ui.save, next.car, next.currentBid, "cekici" in ui.ownedEquipment, System.currentTimeMillis())) {
                is BuyValidationResult.Failure -> showError(res.reason)
                is BuyValidationResult.Success -> commit(res.result.nextState, false, res.result.banner, null, SoundEvent.DEAL_SUCCESS) { it }
            }
        }
    }
}
