package com.otopatronu.engine

import com.otopatronu.data.AcquisitionChannel
import com.otopatronu.data.BuyerOffer
import com.otopatronu.data.CarCatalog
import com.otopatronu.data.CarInstance
import com.otopatronu.data.GameSaveState
import com.otopatronu.data.LiveNotification
import com.otopatronu.data.MarketListing
import com.otopatronu.data.PersonaBank
import com.otopatronu.data.PersonaType
import com.otopatronu.data.SellerArchetype
import kotlin.math.roundToLong
import kotlin.random.Random

data class RivalSnapResult(
    val remainingListings: List<MarketListing>,
    val newsItems: List<String>,
    val notification: LiveNotification?
)

object RivalEngine {
    const val FLASH_DURATION_MS = 120_000L

    fun spawnFlashListing(
        state: GameSaveState,
        nowMs: Long,
        idProvider: () -> String,
        rng: Random
    ): MarketListing {
        val pool = CarCatalog.forTier(state.tier).ifEmpty { CarCatalog.allSpecs }
        val spec = pool[rng.nextInt(pool.size)]
        val car = CarGenerator.generateCar(
            spec = spec,
            channel = AcquisitionChannel.ACIL_NAKIT,
            day = state.day,
            season = state.season,
            activeEvent = state.activeEvent,
            idProvider = idProvider,
            rng = rng
        )
        val fair = EconomyEngine.calculateFairMarketValue(car, state.season, state.activeEvent, useDisclosedOnly = true)
        val discount = 0.72 + rng.nextDouble() * 0.11
        val asking = ((fair * discount) / 1_000.0).roundToLong().coerceAtLeast(75L) * 1_000L
        val raw = MarketListing(
            id = idProvider(),
            car = car,
            askingPrice = asking,
            sellerName = CarGenerator.pickSellerName(rng),
            archetype = SellerArchetype.ACILCI,
            expiresOnDay = state.day,
            note = "Flaş Acil İlan! Piyasa altı fiyat, süre dolmadan kapan alır.",
            isFlash = true,
            flashExpiresAtMs = nowMs + FLASH_DURATION_MS,
            isNew = true
        )
        return ListingFactory.enrich(raw, isNew = true).copy(
            isFlash = true,
            flashExpiresAtMs = nowMs + FLASH_DURATION_MS
        )
    }

    fun expireFlashListings(
        listings: List<MarketListing>,
        nowMs: Long,
        rng: Random
    ): RivalSnapResult {
        val (expired, kept) = listings.partition { it.isFlash && it.flashExpiresAtMs in 1..nowMs }
        if (expired.isEmpty()) return RivalSnapResult(listings, emptyList(), null)
        val news = mutableListOf<String>()
        var lastNotif: LiveNotification? = null
        expired.forEach { item ->
            val rival = PersonaBank.rivalNames[rng.nextInt(PersonaBank.rivalNames.size)]
            val carName = "${item.car.year} ${item.car.brand} ${item.car.model}"
            val line = "$rival flaş ilanı kaptı: $carName artık onun vitrininde!"
            news.add(line)
            lastNotif = LiveNotification(
                id = "rival_snap_${item.id}_$nowMs",
                title = "Rakip İlanı Kaptı · $rival",
                subtitle = "$carName ilanına yetişemedin.",
                actionLabel = "Pazara Bak",
                createdAtMs = nowMs,
                isAlert = true
            )
        }
        return RivalSnapResult(kept, news, lastNotif)
    }

    fun maybeCreateRivalBulkOffer(
        state: GameSaveState,
        nowMs: Long,
        idProvider: () -> String,
        rng: Random
    ): Pair<BuyerOffer, LiveNotification>? {
        val candidates = state.inventory.filter { car ->
            LogisticsEngine.isReadyForShowroom(car, nowMs) &&
                state.buyerOffers.none { it.carUid == car.uid && it.isRivalBulk }
        }
        if (candidates.isEmpty()) return null
        val car = candidates[rng.nextInt(candidates.size)]
        val rival = PersonaBank.rivalNames[rng.nextInt(PersonaBank.rivalNames.size)]
        val fair = EconomyEngine.calculateFairMarketValue(car, state.season, state.activeEvent, useDisclosedOnly = !car.inspected)
        val bulkPrice = ((fair * (0.83 + rng.nextDouble() * 0.08)) / 1_000.0).roundToLong()
            .coerceAtLeast(EconomyEngine.MIN_CAR_VALUE / 1_000L) * 1_000L
        val offer = BuyerOffer(
            id = idProvider(),
            carUid = car.uid,
            buyerName = "$rival (Toptan)",
            archetype = SellerArchetype.USTA_ALSATCI,
            offerPrice = bulkPrice,
            expiresOnDay = state.day + 1,
            persona = PersonaType.GALERI_KURDU,
            isRivalBulk = true
        )
        val notif = LiveNotification(
            id = "rival_bulk_${offer.id}",
            title = "Toptan Hızlı Alım · $rival",
            subtitle = "${car.year} ${car.model} için anında nakit teklifi geldi.",
            actionLabel = "Teklifi Gör",
            createdAtMs = nowMs,
            targetCarUid = car.uid
        )
        return offer to notif
    }
}
