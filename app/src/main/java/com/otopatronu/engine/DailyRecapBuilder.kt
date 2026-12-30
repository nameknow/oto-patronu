package com.otopatronu.engine

import com.otopatronu.data.DailyRecapSummary
import com.otopatronu.data.GameSaveState

object DailyRecapBuilder {
    fun build(before: GameSaveState, after: GameSaveState): DailyRecapSummary {
        val rent = before.tier.dailyRent
        val staff = before.staff.salesAdvisors * 3_500L + before.staff.branches * 12_000L
        val loans = before.loans.sumOf { it.dailyInstallment }
        val passive = CareerProgression.dailyPassiveIncome(before)
        val ledgerEntry = after.ledger.lastOrNull()
        val netChange = ledgerEntry?.netChange ?: (after.cash - before.cash)
        val headline = after.activeEvent?.let { "${it.title}: ${it.summary}" }
            ?: after.newsFeed.firstOrNull()
            ?: "Piyasa dengeli seyrediyor."
        return DailyRecapSummary(
            completedDay = before.day,
            newDay = after.day,
            season = after.season,
            rentExpense = rent,
            staffExpense = staff,
            loanExpense = loans,
            passiveIncome = passive,
            salesCount = before.todaySalesCount,
            salesProfit = before.todaySalesProfit,
            netChange = netChange,
            eventHeadline = headline
        )
    }
}
