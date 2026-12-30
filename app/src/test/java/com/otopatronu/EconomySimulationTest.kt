package com.otopatronu

import com.otopatronu.data.AcquisitionChannel
import com.otopatronu.data.CarCatalog
import com.otopatronu.data.CarModType
import com.otopatronu.data.CareerTier
import com.otopatronu.data.CrisisOption
import com.otopatronu.data.Season
import com.otopatronu.data.VehicleSegment
import com.otopatronu.engine.CarGenerator
import com.otopatronu.engine.CareerProgression
import com.otopatronu.engine.EconomyEngine
import com.otopatronu.engine.GameDayProcessor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class EconomySimulationTest {

    @Test
    fun marketEventsAndSmartModBalanceWorkProperly() {
        assertTrue("Expected at least 30 market events", EconomyEngine.allEvents.size >= 30)

        val sportSpec = CarCatalog.bySegment(VehicleSegment.SPOR_LUKS).first()
        val classicSpec = CarCatalog.bySegment(VehicleSegment.KLASIK).first()
        val sedanSpec = CarCatalog.bySegment(VehicleSegment.AILE_SEDAN).first()
        val rng = Random(21)

        val sportCar = CarGenerator.generateCar(sportSpec, AcquisitionChannel.OTO_PAZARI, 1, Season.YAZ, null, { "s1" }, rng)
        val classicCar = CarGenerator.generateCar(classicSpec, AcquisitionChannel.OTO_PAZARI, 1, Season.YAZ, null, { "k1" }, rng)
        val sedanCar = CarGenerator.generateCar(sedanSpec, AcquisitionChannel.OTO_PAZARI, 1, Season.YAZ, null, { "d1" }, rng)

        val sportQuote = EconomyEngine.calculateModQuote(sportCar, CarModType.SPOR_PAKET, CareerTier.OTO_CENTER_SHOWROOM, Season.YAZ, null)
        val classicQuote = EconomyEngine.calculateModQuote(classicCar, CarModType.SPOR_PAKET, CareerTier.OTO_CENTER_SHOWROOM, Season.YAZ, null)
        val sedanQuote = EconomyEngine.calculateModQuote(sedanCar, CarModType.SPOR_PAKET, CareerTier.OTO_CENTER_SHOWROOM, Season.YAZ, null)

        assertTrue("Sport package must increase value on sports car", sportQuote.estimatedValueDelta > 0L)
        assertTrue("Sport package must decrease value on classic car", classicQuote.estimatedValueDelta < 0L)
        assertTrue("Sport package must decrease value on family sedan", sedanQuote.estimatedValueDelta < 0L)
    }

    @Test
    fun hundredDayBotSimulationHasNoNegativePricesOverflowOrSoftLocks() {
        listOf(101, 202, 303).forEach { seed ->
            val rng = Random(seed)
            var state = GameDayProcessor.createInitialState("Bot", "Bot Galeri", rng)

            repeat(100) {
                // Buy affordable inspected or bargain listing when space exists.
                if (state.inventory.size < state.tier.capacity) {
                    val affordable = state.listings.firstOrNull {
                        it.askingPrice <= state.cash - 25_000L && it.car.canInspect
                    }
                    if (affordable != null) {
                        val inspected = CarGenerator.inspectCar(affordable.car)
                        val fair = EconomyEngine.calculateFairMarketValue(inspected, state.season, state.activeEvent)
                        assertTrue("Fair value must stay positive", fair >= EconomyEngine.MIN_CAR_VALUE)
                        val bought = inspected.copy(purchasePrice = affordable.askingPrice, listingPrice = fair, isListedForSale = true)
                        state = state.copy(
                            cash = state.cash - affordable.askingPrice,
                            inventory = state.inventory + bought,
                            listings = state.listings.filterNot { it.id == affordable.id }
                        )
                    }
                }

                // Accept any profitable buyer offers.
                state.buyerOffers.toList().forEach { offer ->
                    val car = state.inventory.firstOrNull { it.uid == offer.carUid } ?: return@forEach
                    val proceeds = if (car.isConsignment) car.consignmentCommission else offer.offerPrice
                    val profit = if (car.isConsignment) car.consignmentCommission else (offer.offerPrice - car.purchasePrice)
                    if (car.isConsignment || profit >= -15_000L) {
                        state = state.copy(
                            cash = state.cash + proceeds,
                            totalSalesCount = state.totalSalesCount + 1,
                            totalProfit = state.totalProfit + profit,
                            weeklyProfitAccumulator = state.weeklyProfitAccumulator + profit.coerceAtLeast(0L),
                            inventory = state.inventory.filterNot { it.uid == car.uid },
                            buyerOffers = state.buyerOffers.filterNot { it.carUid == car.uid }
                        )
                    }
                }

                // Upgrade career tier when eligible.
                if (CareerProgression.canUpgrade(state)) {
                    val next = CareerProgression.nextTier(state.tier)!!
                    state = state.copy(cash = state.cash - next.upgradeCost, tier = next)
                }

                // Advance day.
                state = GameDayProcessor.advanceDay(state, rng)

                // Verify invariants on all generated listings.
                state.listings.forEach { l ->
                    assertTrue("Listing askingPrice must be positive", l.askingPrice > 0L)
                    assertTrue("Listing askingPrice must stay realistic", l.askingPrice <= EconomyEngine.MAX_CAR_VALUE)
                }
                assertTrue("Cash must not overflow absurdly", state.cash < 5_000_000_000L)

                // Verify crisis recovery prevents soft-lock.
                if (state.crisisActive) {
                    state = CareerProgression.applyCrisisRescue(state, CrisisOption.KONSINYE_KOMISYON_ISI, rng)
                    assertFalse("Crisis rescue must clear crisis flag", state.crisisActive)
                    assertTrue("Cash must recover non-negative", state.cash >= 0L)
                }
            }

            assertEquals(101, state.day)
            assertTrue("Ledger should retain capped recent history", state.ledger.size in 1..30)
        }
    }
}
