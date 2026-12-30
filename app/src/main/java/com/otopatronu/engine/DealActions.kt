package com.otopatronu.engine

import com.otopatronu.components.MoneyFormat
import com.otopatronu.data.CarInstance
import com.otopatronu.data.CarModType
import com.otopatronu.data.GameSaveState
import com.otopatronu.data.HiddenFlawType
import com.otopatronu.data.PartCondition
import com.otopatronu.data.PartZone
import com.otopatronu.data.PendingDispute
import com.otopatronu.data.SoldCarRecord
import com.otopatronu.data.VipOrder
import kotlin.math.roundToLong
import kotlin.random.Random

data class StateActionResult(
    val nextState: GameSaveState,
    val banner: String,
    val saleRecord: SoldCarRecord? = null,
    val newCarUid: String? = null
)

sealed class BuyValidationResult {
    data class Success(val result: StateActionResult) : BuyValidationResult()
    data class Failure(val reason: String) : BuyValidationResult()
}

object DealActions {
    fun applyFullInspection(car: CarInstance, feePaid: Long = 0L): CarInstance =
        CarGenerator.inspectCar(car).copy(
            expensesSpent = car.expensesSpent + feePaid.coerceAtLeast(0L)
        )

    fun validateAndExecuteBuy(
        state: GameSaveState,
        listingId: String,
        paidPrice: Long,
        hasTowTruck: Boolean,
        nowMs: Long
    ): BuyValidationResult {
        if (state.inventory.size >= state.tier.capacity) {
            return BuyValidationResult.Failure("Galeri kapasitesi dolu. Önce araç sat veya kademe atla.")
        }
        val listing = state.listings.firstOrNull { it.id == listingId }
            ?: return BuyValidationResult.Failure("Bu ilan artık aktif değil.")
        if (paidPrice <= 0L) {
            return BuyValidationResult.Failure("Geçersiz satın alma fiyatı.")
        }
        return completeVehicleAcquisition(
            state = state,
            sourceCar = listing.car,
            paidPrice = paidPrice,
            hasTowTruck = hasTowTruck,
            nowMs = nowMs,
            removeListingId = listingId,
            auctionWin = false
        )
    }

    fun validateAndExecuteAuctionWin(
        state: GameSaveState,
        wonCar: CarInstance,
        winningBid: Long,
        hasTowTruck: Boolean,
        nowMs: Long
    ): BuyValidationResult {
        if (state.inventory.size >= state.tier.capacity) {
            return BuyValidationResult.Failure("Galeri kapasitesi dolu. İhale aracı teslim alınamadı.")
        }
        if (winningBid <= 0L) {
            return BuyValidationResult.Failure("Geçersiz ihale bedeli.")
        }
        return completeVehicleAcquisition(
            state = state,
            sourceCar = wonCar,
            paidPrice = winningBid,
            hasTowTruck = hasTowTruck,
            nowMs = nowMs,
            removeListingId = null,
            auctionWin = true
        )
    }

    private fun completeVehicleAcquisition(
        state: GameSaveState,
        sourceCar: CarInstance,
        paidPrice: Long,
        hasTowTruck: Boolean,
        nowMs: Long,
        removeListingId: String?,
        auctionWin: Boolean
    ): BuyValidationResult {
        val costs = DealCostEngine.calculateBuyCosts(
            offerPrice = paidPrice,
            car = sourceCar,
            season = state.season,
            activeEvent = state.activeEvent,
            hasTowTruck = hasTowTruck
        )
        if (state.cash < costs.totalLoad) {
            return BuyValidationResult.Failure(
                "Toplam alış maliyeti (${MoneyFormat.tl(costs.totalLoad)}, noter/vergi/çekici dahil) için nakit yetersiz."
            )
        }
        val fair = EconomyEngine.calculateFairMarketValue(sourceCar, state.season, state.activeEvent, !sourceCar.inspected)
        val transitMs = LogisticsEngine.transitDurationMs(hasTowTruck, sourceCar.uid)
        val fees = costs.notaryFee + costs.transferTax + costs.towFee
        val car = sourceCar.copy(
            purchasePrice = paidPrice,
            expensesSpent = sourceCar.expensesSpent + fees,
            listingPrice = fair,
            acquiredDay = state.day,
            transitUntilMs = if (transitMs > 0L) nowMs + transitMs else 0L
        )
        val transitNote = if (transitMs > 0L) " Yolda (${transitMs / 1000} sn içinde galeride)." else " Anında galeride."
        val banner = when {
            auctionWin -> "İhale kazanıldı: ${car.brand} ${car.model} (Toplam ${MoneyFormat.tl(costs.totalLoad)}).$transitNote"
            !car.inspected && car.hiddenFlaws.isNotEmpty() ->
                "Satın alındı!$transitNote Ekspertizsiz araçta ${car.hiddenFlaws.size} gizli kusur riski var."
            else -> "${car.brand} ${car.model} satın alındı.$transitNote"
        }
        val next = state.copy(
            cash = state.cash - costs.totalLoad,
            inventory = state.inventory + car,
            listings = if (removeListingId != null) {
                state.listings.filterNot { it.id == removeListingId }
            } else {
                state.listings
            }
        )
        return BuyValidationResult.Success(StateActionResult(next, banner, newCarUid = car.uid))
    }

    fun executeBuy(
        state: GameSaveState,
        listingId: String,
        paidPrice: Long,
        hasTowTruck: Boolean,
        nowMs: Long
    ): StateActionResult? = when (val res = validateAndExecuteBuy(state, listingId, paidPrice, hasTowTruck, nowMs)) {
        is BuyValidationResult.Success -> res.result
        is BuyValidationResult.Failure -> null
    }

    fun executeSell(
        state: GameSaveState,
        carUid: String,
        offerId: String,
        salePrice: Long,
        hideFlaws: Boolean,
        rng: Random
    ): StateActionResult? {
        val car = state.inventory.firstOrNull { it.uid == carUid } ?: return null
        val offer = state.buyerOffers.firstOrNull { it.id == offerId }
        val proceeds = if (car.isConsignment) car.consignmentCommission else salePrice
        val totalCost = car.purchasePrice + car.expensesSpent
        val netProfit = if (car.isConsignment) car.consignmentCommission else (salePrice - totalCost)
        val newDisputes = state.pendingDisputes.toMutableList()
        var repDelta = if (netProfit >= 0L) 0.05 else 0.01
        val ethicsDelta = if (hideFlaws && car.hiddenFlaws.isNotEmpty()) -8 else 2
        if (hideFlaws && car.hiddenFlaws.isNotEmpty()) {
            val worst = car.hiddenFlaws.maxBy { it.severity }
            newDisputes.add(
                PendingDispute(
                    id = "dp_${state.nextIdCounter}",
                    carTitle = "${car.brand} ${car.model}",
                    resolveDay = state.day + 2 + rng.nextInt(3),
                    refundCost = ((salePrice * 0.16) / 1_000.0).roundToLong() * 1_000L,
                    reputationPenalty = 0.35,
                    reason = worst.label
                )
            )
            repDelta -= 0.05
        } else {
            repDelta += 0.03
        }

        val record = SoldCarRecord(
            id = "sale_${state.day}_${state.nextIdCounter}",
            day = state.day,
            brand = car.brand,
            model = car.model,
            year = car.year,
            segment = car.segment,
            purchasePrice = car.purchasePrice,
            expenses = car.expensesSpent,
            salePrice = proceeds,
            netProfit = netProfit,
            buyerName = offer?.buyerName ?: "Alıcı"
        )
        val next = state.copy(
            cash = state.cash + proceeds,
            reputation = (state.reputation + repDelta).coerceIn(1.0, 5.0),
            ethicsScore = (state.ethicsScore + ethicsDelta).coerceIn(0, 100),
            totalSalesCount = state.totalSalesCount + 1,
            totalProfit = state.totalProfit + netProfit,
            weeklyProfitAccumulator = state.weeklyProfitAccumulator + netProfit.coerceAtLeast(0L),
            todaySalesProfit = state.todaySalesProfit + netProfit,
            todaySalesCount = state.todaySalesCount + 1,
            inventory = state.inventory.filterNot { it.uid == carUid },
            buyerOffers = state.buyerOffers.filterNot { it.carUid == carUid || it.id == offerId },
            pendingDisputes = newDisputes,
            nextIdCounter = state.nextIdCounter + 1L
        )
        return StateActionResult(next, "Satış tamamlandı: ${car.brand} ${car.model} (Net: ${MoneyFormat.tlSigned(netProfit)})", saleRecord = record)
    }

    fun executeVipSale(state: GameSaveState, order: VipOrder, carUid: String): StateActionResult? {
        val car = state.inventory.firstOrNull { it.uid == carUid } ?: return null
        val fair = EconomyEngine.calculateFairMarketValue(car, state.season, state.activeEvent)
        val payout = ((fair * order.payoutMultiplier) / 1_000.0).roundToLong() * 1_000L + order.bonusCash
        val netProfit = payout - (car.purchasePrice + car.expensesSpent)
        val record = SoldCarRecord(
            id = "vip_${state.day}_${state.nextIdCounter}",
            day = state.day,
            brand = car.brand,
            model = car.model,
            year = car.year,
            segment = car.segment,
            purchasePrice = car.purchasePrice,
            expenses = car.expensesSpent,
            salePrice = payout,
            netProfit = netProfit,
            buyerName = "${order.clientName} (VIP)"
        )
        val next = state.copy(
            cash = state.cash + payout,
            reputation = (state.reputation + 0.12).coerceIn(1.0, 5.0),
            totalSalesCount = state.totalSalesCount + 1,
            totalProfit = state.totalProfit + netProfit,
            weeklyProfitAccumulator = state.weeklyProfitAccumulator + netProfit.coerceAtLeast(0L),
            todaySalesProfit = state.todaySalesProfit + netProfit,
            todaySalesCount = state.todaySalesCount + 1,
            inventory = state.inventory.filterNot { it.uid == carUid },
            vipOrders = state.vipOrders.filterNot { it.id == order.id },
            buyerOffers = state.buyerOffers.filterNot { it.carUid == carUid },
            nextIdCounter = state.nextIdCounter + 1L
        )
        return StateActionResult(next, "VIP sipariş teslim edildi (+${MoneyFormat.tl(order.bonusCash)} prim).", saleRecord = record)
    }

    fun applyModMutation(car: CarInstance, mod: CarModType, costPaid: Long, nowMs: Long): CarInstance {
        val durationMs = LogisticsEngine.workshopDurationMs(mod)
        val until = if (durationMs > 0L) maxOf(car.workshopUntilMs, nowMs) + durationMs else car.workshopUntilMs
        val base = when (mod) {
            CarModType.DETAYLI_TEMIZLIK -> car.copy(cleaningLevel = 100, appliedMods = car.appliedMods + mod)
            CarModType.GOCUK_DUZELTME -> {
                val p = car.actualParts.mapValues { (z, c) ->
                    if (c == PartCondition.LOKAL_BOYALI && z !in setOf(PartZone.SASE, PartZone.MOTOR, PartZone.SANZIMAN)) PartCondition.ORIJINAL else c
                }
                car.copy(actualParts = p, disclosedParts = p, appliedMods = car.appliedMods + mod)
            }
            CarModType.BOYA_KAPORTA -> {
                val p = car.actualParts.mapValues { (z, c) ->
                    if (z !in setOf(PartZone.SASE, PartZone.MOTOR, PartZone.SANZIMAN) && c in setOf(PartCondition.BOYALI, PartCondition.DEGISEN)) {
                        PartCondition.LOKAL_BOYALI
                    } else c
                }
                car.copy(actualParts = p, disclosedParts = p, appliedMods = car.appliedMods + mod)
            }
            CarModType.MOTOR_REVIZYON -> {
                val p = car.actualParts.toMutableMap().apply {
                    put(PartZone.MOTOR, PartCondition.ORIJINAL)
                    put(PartZone.SANZIMAN, PartCondition.ORIJINAL)
                }
                car.copy(
                    mechanicalLevel = 98,
                    actualParts = p,
                    disclosedParts = p,
                    hiddenFlaws = car.hiddenFlaws.filterNot { it == HiddenFlawType.SANZIMAN_ARIZASI },
                    revealedFlaws = car.revealedFlaws.filterNot { it == HiddenFlawType.SANZIMAN_ARIZASI },
                    appliedMods = car.appliedMods + mod
                )
            }
            CarModType.EKSPERTIZ_SERTIFIKA -> applyFullInspection(car, feePaid = 0L).copy(
                hasCertificate = true,
                appliedMods = car.appliedMods + mod
            )
            CarModType.SPOR_PAKET -> car.copy(hasSportPackage = true, appliedMods = car.appliedMods + mod)
        }
        return base.copy(
            expensesSpent = base.expensesSpent + costPaid,
            workshopUntilMs = until
        )
    }
}
