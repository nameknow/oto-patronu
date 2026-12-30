package com.otopatronu.engine

import com.otopatronu.data.BuyerOffer
import com.otopatronu.data.CarInstance
import com.otopatronu.data.GameSaveState
import com.otopatronu.data.LiveNotification
import com.otopatronu.data.MarketEvent
import com.otopatronu.data.PersonaBank
import com.otopatronu.data.Season
import kotlin.math.roundToLong
import kotlin.random.Random

data class LiveTickOutput(
    val nextState: GameSaveState,
    val notifications: List<LiveNotification>,
    val changed: Boolean
)

object LiveMarketEngine {
    fun calculateOfferProbability(
        car: CarInstance,
        season: Season,
        reputation: Double,
        salesAdvisors: Int,
        activeEvent: MarketEvent?
    ): Double {
        val fair = EconomyEngine.calculateFairMarketValue(car, season, activeEvent, useDisclosedOnly = !car.inspected)
        val asking = if (car.listingPrice > 0L) car.listingPrice else fair
        val ratio = asking.toDouble() / fair.toDouble().coerceAtLeast(1.0)
        // Price fairness: ratio 0.80 -> 1.0, ratio 1.0 -> 0.56, ratio 1.25 -> 0.0
        val priceScore = ((1.25 - ratio) / 0.45).coerceIn(0.0, 1.0)
        val condScore = ((car.cleaningLevel * 0.4 + car.mechanicalLevel * 0.6) / 100.0).coerceIn(0.0, 1.0)
        val storyBonus = CarStoryEngine.demandBonus(car.storyTags)
        val seasonSeg = EconomyEngine.seasonMultiplier(car.segment, car.fuel, season) - 1.0
        val repFactor = (reputation - 3.0) * 0.08
        val advisorFactor = salesAdvisors * 0.035
        val certBonus = if (car.hasCertificate) 0.06 else 0.0
        val eventMult = activeEvent?.buyerDemandMultiplier ?: 1.0

        val attraction = (priceScore * 0.50 + condScore * 0.24 + storyBonus + seasonSeg * 0.55 + repFactor + advisorFactor + certBonus)
            .coerceIn(0.0, 1.0) * eventMult
        return (0.03 + attraction * 0.30).coerceIn(0.02, 0.42)
    }

    fun processTick(
        state: GameSaveState,
        nowMs: Long,
        rng: Random
    ): LiveTickOutput {
        if (!state.initialized || state.crisisActive) {
            return LiveTickOutput(state, emptyList(), false)
        }
        var counter = state.nextIdCounter
        val nextId = { "live_${counter++}" }
        val notifications = mutableListOf<LiveNotification>()
        var nextListings = state.listings
        var nextOffers = state.buyerOffers
        var nextNews = state.newsFeed
        var changed = false

        // 1) Expire flash listings and notify if rival snapped one
        val snap = RivalEngine.expireFlashListings(nextListings, nowMs, rng)
        if (snap.newsItems.isNotEmpty()) {
            nextListings = snap.remainingListings
            nextNews = (snap.newsItems + nextNews).take(12)
            snap.notification?.let { notifications.add(it) }
            changed = true
        }

        // 2) Organic buyer offer generation for listed & ready cars
        val listedReady = state.inventory.filter {
            it.isListedForSale && LogisticsEngine.isReadyForShowroom(it, nowMs)
        }
        for (car in listedReady) {
            val existingCount = nextOffers.count { it.carUid == car.uid }
            if (existingCount >= 3) continue
            val prob = calculateOfferProbability(
                car = car,
                season = state.season,
                reputation = state.reputation,
                salesAdvisors = state.staff.salesAdvisors,
                activeEvent = state.activeEvent
            )
            if (rng.nextDouble() < prob) {
                val offer = createOrganicOffer(car, state, nextId, rng)
                nextOffers = nextOffers + offer
                val label = if (offer.tradeInCar != null) "Takas + Nakit Teklifi" else "Yeni Alıcı Teklifi"
                val priceLabel = formatShortTl(offer.offerPrice)
                notifications.add(
                    LiveNotification(
                        id = "offer_${offer.id}",
                        title = "$label · ${car.year} ${car.model}",
                        subtitle = "${offer.buyerName} $priceLabel teklif verdi.",
                        actionLabel = "Teklifi Gör",
                        createdAtMs = nowMs,
                        targetCarUid = car.uid
                    )
                )
                changed = true
                break // max 1 organic offer per tick to keep notifications clean
            }
        }

        // 3) Spawn timed Flash Urgent Listing occasionally (max 1 active at a time)
        val hasActiveFlash = nextListings.any { it.isFlash && it.flashExpiresAtMs > nowMs }
        if (!hasActiveFlash && rng.nextDouble() < 0.16) {
            val flash = RivalEngine.spawnFlashListing(state, nowMs, nextId, rng)
            nextListings = listOf(flash) + nextListings
            notifications.add(
                LiveNotification(
                    id = "flash_${flash.id}",
                    title = "Flaş Acil İlan · ${flash.car.year} ${flash.car.model}",
                    subtitle = "${formatShortTl(flash.askingPrice)} — 2 dakika içinde kap!",
                    actionLabel = "İlanı Gör",
                    createdAtMs = nowMs,
                    targetListingId = flash.id,
                    isAlert = true
                )
            )
            changed = true
        }

        // 4) Occasional rival wholesale bulk-buy offer
        if (notifications.isEmpty() && state.inventory.isNotEmpty() && rng.nextDouble() < 0.08) {
            val bulk = RivalEngine.maybeCreateRivalBulkOffer(state, nowMs, nextId, rng)
            if (bulk != null) {
                nextOffers = nextOffers + bulk.first
                notifications.add(bulk.second)
                changed = true
            }
        }

        if (!changed) return LiveTickOutput(state, emptyList(), false)
        return LiveTickOutput(
            nextState = state.copy(
                listings = nextListings,
                buyerOffers = nextOffers,
                newsFeed = nextNews,
                nextIdCounter = counter
            ),
            notifications = notifications,
            changed = true
        )
    }

    private fun createOrganicOffer(
        car: CarInstance,
        state: GameSaveState,
        idProvider: () -> String,
        rng: Random
    ): BuyerOffer {
        // 28% chance of Trade-In offer when eligible
        if (rng.nextDouble() < 0.28) {
            TradeInEngine.buildTradeInOffer(car, state.day, state.season, state.activeEvent, idProvider, rng)
                ?.let { return it }
        }
        val fair = EconomyEngine.calculateFairMarketValue(car, state.season, state.activeEvent, useDisclosedOnly = !car.inspected)
        val target = if (car.listingPrice > 0L) car.listingPrice else fair
        val persona = PersonaBank.buyerPersonas[rng.nextInt(PersonaBank.buyerPersonas.size)]
        val bidFactor = when (persona) {
            com.otopatronu.data.PersonaType.OLUCU_ALICI -> 0.82 + rng.nextDouble() * 0.09
            com.otopatronu.data.PersonaType.KOLEKSIYONCU -> 0.94 + rng.nextDouble() * 0.10
            else -> 0.88 + rng.nextDouble() * 0.12
        }
        val certBoost = if (car.hasCertificate) 1.04 else 1.0
        val raw = minOf(target.toDouble() * 1.02, fair.toDouble() * bidFactor * certBoost)
        val offerPrice = ((raw / 1_000.0).roundToLong() * 1_000L).coerceAtLeast(EconomyEngine.MIN_CAR_VALUE)
        return BuyerOffer(
            id = idProvider(),
            carUid = car.uid,
            buyerName = CarGenerator.pickBuyerName(rng),
            archetype = persona.archetype,
            offerPrice = offerPrice,
            expiresOnDay = state.day + 1,
            persona = persona
        )
    }

    private fun formatShortTl(amount: Long): String {
        val str = amount.toString()
        val sb = StringBuilder()
        var count = 0
        for (i in str.length - 1 downTo 0) {
            sb.append(str[i])
            count++
            if (count % 3 == 0 && i > 0) sb.append('.')
        }
        return "₺${sb.reverse()}"
    }
}
