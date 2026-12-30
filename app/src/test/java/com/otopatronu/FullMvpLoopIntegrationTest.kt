package com.otopatronu

import com.otopatronu.data.*
import com.otopatronu.engine.*
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class FullMvpLoopIntegrationTest {

    private fun newHolder(
        storage: InMemoryGameStorage,
        progress: InMemoryProgressStorage = InMemoryProgressStorage(),
        settings: InMemorySettingsStorage = InMemorySettingsStorage(),
        seed: Int = 77
    ): GameStateHolder = GameStateHolder(
        storage = storage,
        progressStorage = progress,
        settingsStorage = settings,
        ioDispatcher = Dispatchers.Unconfined,
        mainDispatcher = Dispatchers.Unconfined,
        rng = Random(seed)
    )

    @Test
    fun createCareerSetsGalleryOwnerCapitalAndPersistsAcrossAppRestart() {
        val storage = InMemoryGameStorage()
        val settingsStorage = InMemorySettingsStorage()
        val holder = newHolder(storage, settings = settingsStorage)

        holder.startNewCareer("Selin", "Marmara Oto Galeri")
        val created = holder.uiState.value.save

        assertTrue(created.initialized)
        assertEquals("Selin", created.playerName)
        assertEquals("Marmara Oto Galeri", created.galleryName)
        assertEquals(350_000L, created.cash)
        assertEquals(1, created.day)
        assertTrue(created.listings.isNotEmpty())

        // Simulate app close & fresh restart on the same DB storage
        val restarted = newHolder(storage, settings = settingsStorage)
        assertEquals(AppRealm.MainMenu(MainMenuRoute.MAIN_MENU), restarted.uiState.value.realm)
        assertTrue(restarted.uiState.value.save.initialized)
        assertEquals("Selin", restarted.uiState.value.save.playerName)
        assertEquals("Marmara Oto Galeri", restarted.uiState.value.save.galleryName)
        assertEquals(350_000L, restarted.uiState.value.save.cash)
        assertEquals(created.listings.size, restarted.uiState.value.save.listings.size)
    }

    @Test
    fun fullBuySellAndEndDayMvpLoopUpdatesCashInventoryProfitHistoryAndExpensesAccurately() {
        val storage = InMemoryGameStorage()
        val holder = newHolder(storage, seed = 101)
        holder.startNewCareer("Mert", "Toros Galeri")

        // Pick an affordable listing
        val listing = holder.uiState.value.save.listings.minBy { it.askingPrice }
        val cashBeforeBuy = holder.uiState.value.save.cash

        // Negotiate & accept at current counter (or discounted offer)
        holder.selectTab(GameTab.SARISITE)
        holder.openListingDetail(listing.id)
        holder.startBuyNegotiation(listing.id)
        holder.acceptCurrentNegotiation()
        val agreedPrice = holder.uiState.value.activeNegotiation!!.currentCounter

        val expectedCosts = DealCostEngine.calculateBuyCosts(
            offerPrice = agreedPrice,
            car = listing.car,
            season = holder.uiState.value.save.season,
            activeEvent = holder.uiState.value.save.activeEvent,
            hasTowTruck = false
        )
        holder.confirmBuyDeal()

        // Verify Scenarios #5, #6, #8: exact total cost deduction & garage inventory accuracy
        val afterBuy = holder.uiState.value.save
        assertEquals(cashBeforeBuy - expectedCosts.totalLoad, afterBuy.cash)
        assertEquals(1, afterBuy.inventory.size)
        val ownedCar = afterBuy.inventory.first()
        assertEquals(listing.car.uid, ownedCar.uid)
        assertEquals(listing.car.brand, ownedCar.brand)
        assertEquals(listing.car.model, ownedCar.model)
        assertEquals(agreedPrice, ownedCar.purchasePrice)
        assertEquals(
            expectedCosts.notaryFee + expectedCosts.transferTax + expectedCosts.towFee,
            ownedCar.expensesSpent
        )
        assertTrue(afterBuy.listings.none { it.id == listing.id })

        // List car for sale & inject a deterministic buyer offer to complete sale
        val targetSalePrice = agreedPrice + 55_000L
        holder.listCarForSale(ownedCar.uid, targetSalePrice, hideFlaws = false)
        assertTrue(holder.uiState.value.save.inventory.first().isListedForSale)

        val offer = BuyerOffer(
            id = "offer_mvp_1",
            carUid = ownedCar.uid,
            buyerName = "Onur Yavuz",
            archetype = SellerArchetype.TITIZ_MEMUR,
            offerPrice = targetSalePrice,
            expiresOnDay = afterBuy.day + 2
        )
        val stateWithOffer = holder.uiState.value.save.copy(buyerOffers = listOf(offer))
        storage.saveStateTransaction(stateWithOffer, saveDaySnapshot = false)
        val sellerHolder = newHolder(storage, seed = 101)
        sellerHolder.continueCareer()

        val cashBeforeSell = sellerHolder.uiState.value.save.cash
        val repBeforeSell = sellerHolder.uiState.value.save.reputation
        val expectedNetProfit = targetSalePrice - (ownedCar.purchasePrice + ownedCar.expensesSpent)

        sellerHolder.acceptSellOfferInstant(ownedCar.uid, offer.id, hideFlaws = false)

        // Verify Scenarios #9 & #10: removed from garage, cash/profit/rep/sales_history updated
        val afterSell = sellerHolder.uiState.value.save
        assertTrue("Sold car must be removed from garage", afterSell.inventory.isEmpty())
        assertEquals(cashBeforeSell + targetSalePrice, afterSell.cash)
        assertEquals(expectedNetProfit, afterSell.totalProfit)
        assertEquals(expectedNetProfit, afterSell.todaySalesProfit)
        assertEquals(1, afterSell.totalSalesCount)
        assertEquals(1, afterSell.todaySalesCount)
        assertTrue("Profitable honest sale must increase reputation", afterSell.reputation > repBeforeSell)

        val history = sellerHolder.uiState.value.salesHistory
        assertEquals(1, history.size)
        assertEquals(expectedNetProfit, history.first().netProfit)
        assertEquals(targetSalePrice, history.first().salePrice)
        assertEquals(ownedCar.purchasePrice, history.first().purchasePrice)
        assertEquals(ownedCar.expensesSpent, history.first().expenses)
        assertEquals("Onur Yavuz", history.first().buyerName)

        // Verify Scenario #11: endDay deducts rent/expenses, advances day, resets daily counters
        val cashBeforeEndDay = afterSell.cash
        val expectedRent = afterSell.tier.dailyRent
        sellerHolder.endDay()

        val afterDay = sellerHolder.uiState.value.save
        assertEquals(2, afterDay.day)
        assertEquals(cashBeforeEndDay - expectedRent, afterDay.cash)
        assertEquals(0L, afterDay.todaySalesProfit)
        assertEquals(0, afterDay.todaySalesCount)
        assertNotNull("Daily recap must be built on endDay", sellerHolder.uiState.value.dailyRecap)
        assertEquals(expectedRent, sellerHolder.uiState.value.dailyRecap!!.rentExpense)
        assertEquals(1, sellerHolder.uiState.value.dailyRecap!!.salesCount)
        assertEquals(expectedNetProfit, sellerHolder.uiState.value.dailyRecap!!.salesProfit)
    }

    @Test
    fun auctionWinUsesUnifiedDealCostEngineAndCapacityValidation() {
        val base = GameDayProcessor.createInitialState("Kaan", "Test Galeri", Random(3))
        val car = base.listings.first().car
        val winningBid = 200_000L

        val costs = DealCostEngine.calculateBuyCosts(winningBid, car, base.season, base.activeEvent, hasTowTruck = false)
        val winRes = DealActions.validateAndExecuteAuctionWin(base, car, winningBid, hasTowTruck = false, nowMs = 10_000L)
        assertTrue(winRes is BuyValidationResult.Success)
        val success = (winRes as BuyValidationResult.Success).result
        assertEquals(base.cash - costs.totalLoad, success.nextState.cash)
        assertEquals(1, success.nextState.inventory.size)
        assertTrue("Auction win without tow truck must set transit time", success.nextState.inventory.first().transitUntilMs > 10_000L)

        // Capacity full blocks auction win
        val fullState = base.copy(inventory = listOf(car, car.copy(uid = "car_2")))
        val blocked = DealActions.validateAndExecuteAuctionWin(fullState, car.copy(uid = "car_3"), winningBid, false, 10_000L)
        assertTrue("Full capacity must reject auction acquisition", blocked is BuyValidationResult.Failure)
    }

    @Test
    fun persistenceFailureRollsBackOptimisticStateAndShowsErrorBanner() {
        val storage = InMemoryGameStorage()
        val holder = newHolder(storage, seed = 55)
        holder.startNewCareer("Kaan", "Anadolu Oto")

        val cashBefore = holder.uiState.value.save.cash
        val dayBefore = holder.uiState.value.save.day
        storage.failNextWrite = true

        holder.endDay()

        assertEquals("Failed DB write must roll back day", dayBefore, holder.uiState.value.save.day)
        assertEquals("Failed DB write must roll back cash", cashBefore, holder.uiState.value.save.cash)
        assertTrue(
            "User must receive clear failure banner",
            holder.uiState.value.statusBanner?.contains("geri alındı", ignoreCase = true) == true
        )
    }

    @Test
    fun settingsPersistAcrossRestartAndGateFeedbackFlags() {
        val storage = InMemoryGameStorage()
        val settingsStorage = InMemorySettingsStorage()
        val holder = newHolder(storage, settings = settingsStorage)

        holder.setSoundEnabled(false)
        holder.setHapticEnabled(false)
        holder.setTipsEnabled(false)

        val restarted = newHolder(storage, settings = settingsStorage)
        assertFalse(restarted.uiState.value.settings.soundEnabled)
        assertFalse(restarted.uiState.value.settings.hapticEnabled)
        assertFalse(restarted.uiState.value.settings.tipsEnabled)
    }
}
