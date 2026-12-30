package com.otopatronu.engine

import com.otopatronu.data.AcquisitionChannel
import com.otopatronu.data.BuyerOffer
import com.otopatronu.data.CarCatalog
import com.otopatronu.data.CarInstance
import com.otopatronu.data.GameSaveState
import com.otopatronu.data.MarketEvent
import com.otopatronu.data.PersonaBank
import com.otopatronu.data.Season
import com.otopatronu.data.SoldCarRecord
import kotlin.math.roundToLong
import kotlin.random.Random

data class TradeInExecutionResult(
    val nextState: GameSaveState,
    val saleRecord: SoldCarRecord,
    val summary: String
)

object TradeInEngine {
    fun buildTradeInOffer(
        targetCar: CarInstance,
        day: Int,
        season: Season,
        activeEvent: MarketEvent?,
        idProvider: () -> String,
        rng: Random
    ): BuyerOffer? {
        val targetFair = EconomyEngine.calculateFairMarketValue(targetCar, season, activeEvent, useDisclosedOnly = !targetCar.inspected)
        val targetPrice = if (targetCar.listingPrice > 0L) targetCar.listingPrice else targetFair
        val maxTradeBase = (targetPrice * 0.72).roundToLong()
        val eligibleSpecs = CarCatalog.allSpecs.filter { it.basePrice <= maxTradeBase * 1.15 && it.id != targetCar.specId }
        if (eligibleSpecs.isEmpty()) return null

        val spec = eligibleSpecs[rng.nextInt(eligibleSpecs.size)]
        val rawTradeCar = CarGenerator.generateCar(
            spec = spec,
            channel = AcquisitionChannel.OTO_PAZARI,
            day = day,
            season = season,
            activeEvent = activeEvent,
            idProvider = idProvider,
            rng = rng
        )
        val stories = CarStoryEngine.assignStories(rawTradeCar, rng)
        val tradeCar = rawTradeCar.copy(
            storyTags = stories,
            revealedStories = stories.take(1)
        )
        val tradeMarketVal = EconomyEngine.calculateFairMarketValue(tradeCar, season, activeEvent, useDisclosedOnly = true)
        val allowedTradeVal = (tradeMarketVal * (0.90 + rng.nextDouble() * 0.08))
            .roundToLong()
            .coerceAtMost((targetPrice * 0.78).roundToLong())
            .coerceAtLeast(EconomyEngine.MIN_CAR_VALUE)
        val totalOffer = ((targetPrice * (0.95 + rng.nextDouble() * 0.11)) / 1_000.0).roundToLong() * 1_000L
        val cashTopUp = (totalOffer - allowedTradeVal).coerceAtLeast(15_000L)
        val effectiveTotal = allowedTradeVal + cashTopUp

        val persona = PersonaBank.buyerPersonas[rng.nextInt(PersonaBank.buyerPersonas.size)]
        val buyerName = CarGenerator.pickBuyerName(rng)
        return BuyerOffer(
            id = idProvider(),
            carUid = targetCar.uid,
            buyerName = buyerName,
            archetype = persona.archetype,
            offerPrice = effectiveTotal,
            expiresOnDay = day + 1,
            persona = persona,
            tradeInCar = tradeCar.copy(purchasePrice = allowedTradeVal),
            tradeInValue = allowedTradeVal,
            cashTopUp = cashTopUp
        )
    }

    fun executeTradeIn(
        state: GameSaveState,
        car: CarInstance,
        offer: BuyerOffer
    ): TradeInExecutionResult? {
        val incoming = offer.tradeInCar ?: return null
        // Selling 1 car and receiving 1 car keeps inventory count unchanged,
        // but we still ensure current inventory fits capacity.
        if (state.inventory.size > state.tier.capacity) return null

        val salePrice = offer.offerPrice
        val totalCost = car.purchasePrice + car.expensesSpent
        val netProfit = salePrice - totalCost
        val incomingCar = incoming.copy(
            purchasePrice = offer.tradeInValue,
            acquiredDay = state.day,
            isListedForSale = false,
            listingPrice = 0L,
            expensesSpent = 0L
        )
        val nextInventory = state.inventory.filterNot { it.uid == car.uid } + incomingCar
        val nextOffers = state.buyerOffers.filterNot { it.carUid == car.uid }
        val repDelta = if (netProfit >= 0L) 0.08 else 0.03
        val record = SoldCarRecord(
            id = "sale_${state.day}_${state.nextIdCounter}",
            day = state.day,
            brand = car.brand,
            model = car.model,
            year = car.year,
            segment = car.segment,
            purchasePrice = car.purchasePrice,
            expenses = car.expensesSpent,
            salePrice = salePrice,
            netProfit = netProfit,
            buyerName = offer.buyerName,
            wasTradeIn = true
        )
        val nextState = state.copy(
            cash = state.cash + offer.cashTopUp,
            reputation = (state.reputation + repDelta).coerceIn(1.0, 5.0),
            totalSalesCount = state.totalSalesCount + 1,
            totalProfit = state.totalProfit + netProfit,
            weeklyProfitAccumulator = state.weeklyProfitAccumulator + netProfit.coerceAtLeast(0L),
            todaySalesProfit = state.todaySalesProfit + netProfit,
            todaySalesCount = state.todaySalesCount + 1,
            inventory = nextInventory,
            buyerOffers = nextOffers,
            nextIdCounter = state.nextIdCounter + 1,
            newsFeed = (listOf("Takas tamamlandı: ${car.brand} ${car.model} verildi, ${incomingCar.year} ${incomingCar.brand} ${incomingCar.model} + nakit alındı.") + state.newsFeed).take(12)
        )
        return TradeInExecutionResult(
            nextState = nextState,
            saleRecord = record,
            summary = "Takas tamam! ${incomingCar.year} ${incomingCar.brand} ${incomingCar.model} garaja girdi."
        )
    }
}
