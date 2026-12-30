package com.otopatronu.engine

import com.otopatronu.data.CarInstance
import com.otopatronu.data.CarModType
import com.otopatronu.data.MarketEvent
import com.otopatronu.data.Season
import kotlin.math.roundToLong

enum class DealVerdict(val label: String) {
    IYI_FIRSAT("İyi Fırsat"),
    BASA_BAS("Başa Baş"),
    PAHALI("Pahalı")
}

data class BuyCostBreakdown(
    val offerPrice: Long,
    val notaryFee: Long,
    val transferTax: Long,
    val towFee: Long,
    val totalLoad: Long,
    val estimate: ValueEstimateRange,
    val verdict: DealVerdict
)

object DealCostEngine {
    fun calculateBuyCosts(
        offerPrice: Long,
        car: CarInstance,
        season: Season,
        activeEvent: MarketEvent?,
        hasTowTruck: Boolean
    ): BuyCostBreakdown {
        val notary = ((offerPrice * 0.008) / 500.0).roundToLong().coerceAtLeast(5L) * 500L
        val tax = ((offerPrice * 0.004) / 500.0).roundToLong().coerceAtLeast(2L) * 500L
        val tow = if (hasTowTruck) 0L else 3_500L
        val total = offerPrice + notary + tax + tow
        val estimate = InspectionEngine.estimateValueRange(car, season, activeEvent)
        val verdict = when {
            total <= (estimate.centerValue * 0.94).roundToLong() -> DealVerdict.IYI_FIRSAT
            total <= (estimate.centerValue * 1.03).roundToLong() -> DealVerdict.BASA_BAS
            else -> DealVerdict.PAHALI
        }
        return BuyCostBreakdown(
            offerPrice = offerPrice,
            notaryFee = notary,
            transferTax = tax,
            towFee = tow,
            totalLoad = total,
            estimate = estimate,
            verdict = verdict
        )
    }
}

object LogisticsEngine {
    const val EXPRESS_TRANSIT_FEE = 4_500L
    const val EXPRESS_WORKSHOP_FEE = 7_500L

    fun transitDurationMs(hasTowTruck: Boolean, carUid: String): Long {
        if (hasTowTruck) return 0L
        val hash = (carUid.hashCode() and 0x7FFFFFFF) % 46
        return (45L + hash) * 1_000L // 45..90 seconds
    }

    fun workshopDurationMs(mod: CarModType): Long = when (mod) {
        CarModType.BOYA_KAPORTA -> 75_000L
        CarModType.MOTOR_REVIZYON -> 95_000L
        CarModType.SPOR_PAKET -> 60_000L
        else -> 0L
    }

    fun isInTransit(car: CarInstance, nowMs: Long): Boolean = car.transitUntilMs > nowMs
    fun isInWorkshop(car: CarInstance, nowMs: Long): Boolean = car.workshopUntilMs > nowMs
    fun isReadyForShowroom(car: CarInstance, nowMs: Long): Boolean =
        !isInTransit(car, nowMs) && !isInWorkshop(car, nowMs)

    fun remainingSeconds(untilMs: Long, nowMs: Long): Int =
        ((untilMs - nowMs).coerceAtLeast(0L) / 1_000L).toInt()
}
