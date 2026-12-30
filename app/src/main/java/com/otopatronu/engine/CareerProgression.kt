package com.otopatronu.engine

import com.otopatronu.data.AcquisitionChannel
import com.otopatronu.data.CarCatalog
import com.otopatronu.data.CareerTier
import com.otopatronu.data.CrisisOption
import com.otopatronu.data.GameSaveState
import com.otopatronu.data.LoanState
import kotlin.math.roundToLong
import kotlin.random.Random

data class LoanOffer(
    val id: String,
    val label: String,
    val principal: Long,
    val durationDays: Int,
    val interestRatePercent: Double,
    val dailyInstallment: Long
)

object CareerProgression {
    const val SALES_ADVISOR_DAILY_SALARY = 3_500L
    const val SALES_ADVISOR_HIRE_COST = 35_000L
    const val BRANCH_COST = 1_200_000L
    const val BRANCH_DAILY_RENT = 12_000L
    const val BRANCH_DAILY_INCOME = 26_000L
    const val FLEET_UNIT_COST = 650_000L
    const val FLEET_UNIT_DAILY_INCOME = 14_500L
    const val WEEKLY_TAX_RATE = 0.12

    fun nextTier(tier: CareerTier): CareerTier? {
        val nextLevel = tier.level + 1
        return CareerTier.entries.firstOrNull { it.level == nextLevel }
    }

    fun canUpgrade(state: GameSaveState): Boolean {
        val next = nextTier(state.tier) ?: return false
        return state.cash >= next.upgradeCost &&
            state.reputation >= next.requiredReputation &&
            state.totalSalesCount >= next.requiredSales
    }

    fun upgradeMissingReasons(state: GameSaveState): List<String> {
        val next = nextTier(state.tier) ?: return listOf("En üst kariyer seviyesindesin.")
        val reasons = mutableListOf<String>()
        if (state.cash < next.upgradeCost) reasons.add("Nakit yetersiz")
        if (state.reputation < next.requiredReputation) reasons.add("İtibar ${next.requiredReputation}+ gerekli")
        if (state.totalSalesCount < next.requiredSales) reasons.add("${next.requiredSales} satış gerekli")
        return reasons
    }

    fun dailyFixedExpenses(state: GameSaveState): Long {
        val rent = state.tier.dailyRent
        val staffSalary = state.staff.salesAdvisors * SALES_ADVISOR_DAILY_SALARY
        val branchRent = state.staff.branches * BRANCH_DAILY_RENT
        val loanSum = state.loans.sumOf { it.dailyInstallment }
        return rent + staffSalary + branchRent + loanSum
    }

    fun dailyPassiveIncome(state: GameSaveState): Long {
        val branchIncome = state.staff.branches * BRANCH_DAILY_INCOME
        val fleetIncome = state.staff.fleetUnits * FLEET_UNIT_DAILY_INCOME
        return branchIncome + fleetIncome
    }

    fun calculateWeeklyTax(weeklyProfit: Long): Long {
        if (weeklyProfit <= 0L) return 0L
        return ((weeklyProfit * WEEKLY_TAX_RATE) / 1_000.0).roundToLong() * 1_000L
    }

    fun availableLoans(state: GameSaveState): List<LoanOffer> {
        if (state.tier.level < CareerTier.OTO_CENTER_SHOWROOM.level) return emptyList()
        if (state.loans.size >= 2) return emptyList()
        return listOf(
            LoanOffer("loan_sm", "Esnaf İşletme Kredisi", 250_000L, 12, 18.0, 24_600L),
            LoanOffer("loan_md", "Galeri Stok Kredisi", 600_000L, 16, 20.0, 45_000L),
            LoanOffer("loan_lg", "Filo Büyüme Kredisi", 1_400_000L, 20, 22.0, 85_400L)
        )
    }

    fun applyLoan(state: GameSaveState, offer: LoanOffer): GameSaveState {
        if (state.tier.level < CareerTier.OTO_CENTER_SHOWROOM.level || state.loans.size >= 2) return state
        val loan = LoanState(
            id = "ln_${state.nextIdCounter}",
            label = offer.label,
            remainingPrincipal = (offer.dailyInstallment * offer.durationDays),
            dailyInstallment = offer.dailyInstallment,
            remainingDays = offer.durationDays,
            interestRatePercent = offer.interestRatePercent
        )
        return state.copy(
            cash = state.cash + offer.principal,
            loans = state.loans + loan,
            nextIdCounter = state.nextIdCounter + 1L,
            newsFeed = (listOf("${offer.label} onaylandı (+${offer.principal} TL).") + state.newsFeed).take(12)
        )
    }

    fun applyCrisisRescue(state: GameSaveState, option: CrisisOption, rng: Random): GameSaveState {
        return when (option) {
            CrisisOption.ACIL_TOPTANCI_DEVRI -> {
                val nonConsignment = state.inventory.filterNot { it.isConsignment }
                if (nonConsignment.isNotEmpty()) {
                    val target = nonConsignment.maxByOrNull {
                        EconomyEngine.calculateFairMarketValue(it, state.season, state.activeEvent)
                    }!!
                    val fair = EconomyEngine.calculateFairMarketValue(target, state.season, state.activeEvent)
                    val payout = ((fair * 0.72) / 1_000.0).roundToLong().coerceAtLeast(60L) * 1_000L
                    val newCash = state.cash + payout
                    val stillNegative = newCash < 0L
                    val updatedCash = if (stillNegative) 15_000L else newCash
                    val extraNote = if (stillNegative) " Kalan açık kısa vadeli yapılandırmayla sıfırlandı." else ""
                    val newLoans = if (stillNegative) {
                        val deficit = (-newCash) + 15_000L
                        val days = 15
                        val daily = ((deficit * 1.35) / days / 1_000.0).roundToLong().coerceAtLeast(2L) * 1_000L
                        state.loans + LoanState(
                            id = "ln_${state.nextIdCounter}",
                            label = "Kalan Borç Kapatma",
                            remainingPrincipal = daily * days,
                            dailyInstallment = daily,
                            remainingDays = days,
                            interestRatePercent = 35.0
                        )
                    } else state.loans
                    state.copy(
                        cash = updatedCash,
                        inventory = state.inventory.filterNot { it.uid == target.uid },
                        buyerOffers = state.buyerOffers.filterNot { it.carUid == target.uid },
                        loans = newLoans,
                        crisisActive = false,
                        reputation = (state.reputation - 0.1).coerceAtLeast(1.0),
                        nextIdCounter = state.nextIdCounter + 1L,
                        newsFeed = (listOf("${target.brand} ${target.model} toptancıya devredildi.$extraNote") + state.newsFeed).take(12)
                    )
                } else {
                    applyCrisisRescue(state, CrisisOption.YUKSEK_FAIZLI_YAPILANDIRMA, rng)
                }
            }
            CrisisOption.YUKSEK_FAIZLI_YAPILANDIRMA -> {
                val deficit = (-state.cash).coerceAtLeast(0L)
                val rescueCash = 80_000L
                val totalNewDebt = ((deficit + rescueCash) * 1.32).roundToLong()
                val days = 20
                val daily = ((totalNewDebt / days) / 1_000.0).roundToLong().coerceAtLeast(4L) * 1_000L
                val rescueLoan = LoanState(
                    id = "ln_${state.nextIdCounter}",
                    label = "Acil Yapılandırma",
                    remainingPrincipal = daily * days,
                    dailyInstallment = daily,
                    remainingDays = days,
                    interestRatePercent = 32.0
                )
                state.copy(
                    cash = rescueCash,
                    loans = state.loans + rescueLoan,
                    crisisActive = false,
                    reputation = (state.reputation - 0.15).coerceAtLeast(1.0),
                    nextIdCounter = state.nextIdCounter + 1L,
                    newsFeed = (listOf("Acil yapılandırma aktif edildi; 20 gün vadeli plan başladı.") + state.newsFeed).take(12)
                )
            }
            CrisisOption.KONSINYE_KOMISYON_ISI -> {
                val baseCommission = 32_000L + (state.tier.level * 6_000L)
                val clearedCash = if (state.cash < 0L) baseCommission else state.cash + baseCommission
                var counter = state.nextIdCounter
                val spec = CarCatalog.forTier(state.tier).random(rng)
                val consignmentCar = CarGenerator.generateCar(
                    spec = spec,
                    channel = AcquisitionChannel.KONSINYE,
                    day = state.day,
                    season = state.season,
                    activeEvent = state.activeEvent,
                    idProvider = { "c_${counter++}" },
                    rng = rng
                ).copy(
                    isConsignment = true,
                    inspected = true,
                    consignmentCommission = 28_000L + state.tier.level * 5_000L,
                    purchasePrice = 0L,
                    isListedForSale = true
                )
                val fair = EconomyEngine.calculateFairMarketValue(consignmentCar, state.season, state.activeEvent)
                val readyCar = consignmentCar.copy(listingPrice = fair)
                state.copy(
                    cash = clearedCash,
                    inventory = state.inventory + readyCar,
                    crisisActive = false,
                    nextIdCounter = counter,
                    newsFeed = (listOf("Konsinye satış avansı alındı, emanet ${spec.brand} ${spec.model} vitrine eklendi.") + state.newsFeed).take(12)
                )
            }
        }
    }
}
