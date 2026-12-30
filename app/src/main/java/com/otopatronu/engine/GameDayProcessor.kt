package com.otopatronu.engine

import com.otopatronu.data.DailyLedgerEntry
import com.otopatronu.data.GameSaveState
import kotlin.random.Random

object GameDayProcessor {
    fun createInitialState(playerName: String, galleryName: String, rng: Random): GameSaveState {
        var counter = 1L
        val nextId = { "id_${counter++}" }
        val season = EconomyEngine.seasonForDay(1)
        val firstEvent = EconomyEngine.pickNextEvent(rng, 1)
        val base = GameSaveState(
            initialized = true,
            playerName = playerName.trim().ifBlank { "Kaan" },
            galleryName = galleryName.trim().ifBlank { "Anadolu Oto Galeri" },
            cash = 350_000L,
            reputation = 3.5,
            day = 1,
            season = season,
            activeEvent = firstEvent,
            newsFeed = listOf("Gün 1: ${firstEvent.title} - ${firstEvent.summary}")
        )
        val listings = CarGenerator.generateDailyListings(base.tier, 1, season, firstEvent, nextId, rng)
        val vip = CarGenerator.generateVipOrders(base.tier, 1, base.reputation, nextId, rng)
        return base.copy(
            listings = listings,
            vipOrders = vip,
            nextIdCounter = counter,
            ledger = listOf(
                DailyLedgerEntry(1, season, base.cash, 0L, 0L, 0L, firstEvent.title)
            )
        )
    }

    fun advanceDay(state: GameSaveState, rng: Random): GameSaveState {
        var counter = state.nextIdCounter
        val nextId = { "id_${counter++}" }
        val newDay = state.day + 1
        val newSeason = EconomyEngine.seasonForDay(newDay)
        val news = mutableListOf<String>()

        if (newSeason != state.season) {
            news.add("Mevsim değişti: ${newSeason.label} piyasası başladı.")
        }

        // Rotate active market event when expired.
        val currentEvent = state.activeEvent
        val activeEvent = if (currentEvent == null || newDay >= currentEvent.startedDay + currentEvent.durationDays) {
            val next = EconomyEngine.pickNextEvent(rng, newDay, currentEvent?.id)
            news.add("Gündem: ${next.title} - ${next.summary}")
            next
        } else {
            currentEvent
        }

        // Resolve matured shady-sale disputes.
        val (maturedDisputes, activeDisputes) = state.pendingDisputes.partition { it.resolveDay <= newDay }
        var disputeCost = 0L
        var repDelta = 0.0
        var ethicsDelta = 0
        maturedDisputes.forEach { dispute ->
            disputeCost += dispute.refundCost
            repDelta -= dispute.reputationPenalty
            ethicsDelta -= 10
            news.add("İade / Tazminat: ${dispute.carTitle} (${dispute.reason}) nedeniyle zarar oluştu.")
        }

        // Daily passive income & fixed expenses.
        val passiveIncome = CareerProgression.dailyPassiveIncome(state)
        val fixedExpenses = CareerProgression.dailyFixedExpenses(state)

        // Weekly tax every 7th day.
        var weeklyTax = 0L
        var nextWeeklyProfit = state.weeklyProfitAccumulator
        if (newDay % 7 == 0) {
            weeklyTax = CareerProgression.calculateWeeklyTax(state.weeklyProfitAccumulator)
            if (weeklyTax > 0L) {
                news.add("Haftalık vergi tahakkuk etti.")
            }
            nextWeeklyProfit = 0L
        }

        val updatedLoans = state.loans.mapNotNull { loan ->
            val leftDays = loan.remainingDays - 1
            val leftPrincipal = (loan.remainingPrincipal - loan.dailyInstallment).coerceAtLeast(0L)
            if (leftDays <= 0 || leftPrincipal <= 0L) {
                news.add("${loan.label} kredisi tamamen kapandı.")
                null
            } else {
                loan.copy(remainingDays = leftDays, remainingPrincipal = leftPrincipal)
            }
        }

        val totalIncome = passiveIncome
        val totalExpenses = fixedExpenses + weeklyTax + disputeCost
        val netChange = totalIncome - totalExpenses
        val newCash = state.cash + netChange

        val keptMeetings = state.listings
            .filter { it.scheduled && !it.isFlash }
            .map { it.copy(expiresOnDay = newDay + 1, isNew = false) }
        val freshListings = CarGenerator.generateDailyListings(state.tier, newDay, newSeason, activeEvent, nextId, rng)
        val listings = keptMeetings + freshListings
        val activeVip = state.vipOrders.filter { it.expiresOnDay >= newDay }
        val vipOrders = if (activeVip.isEmpty() || newDay % 3 == 0) {
            CarGenerator.generateVipOrders(state.tier, newDay, (state.reputation + repDelta).coerceIn(1.0, 5.0), nextId, rng)
        } else {
            activeVip
        }

        val newRep = (state.reputation + repDelta + 0.01).coerceIn(1.0, 5.0)
        val generatedOffers = CarGenerator.generateBuyerOffers(
            inventory = state.inventory,
            day = newDay,
            season = newSeason,
            reputation = newRep,
            salesAdvisors = state.staff.salesAdvisors,
            activeEvent = activeEvent,
            idProvider = nextId,
            rng = rng
        )
        val keptOffers = state.buyerOffers.filter { offer ->
            offer.expiresOnDay >= newDay && state.inventory.any { it.uid == offer.carUid }
        }
        val buyerOffers = (keptOffers + generatedOffers).distinctBy { it.id }

        val ledgerEntry = DailyLedgerEntry(
            day = newDay,
            season = newSeason,
            cashEnd = newCash,
            netChange = netChange,
            income = totalIncome,
            expenses = totalExpenses,
            eventTitle = activeEvent.title
        )

        val combinedNews = (news + state.newsFeed).take(12)
        return state.copy(
            cash = newCash,
            reputation = newRep,
            ethicsScore = (state.ethicsScore + ethicsDelta).coerceIn(0, 100),
            day = newDay,
            season = newSeason,
            weeklyProfitAccumulator = nextWeeklyProfit,
            todaySalesProfit = 0L,
            todaySalesCount = 0,
            listings = listings,
            vipOrders = vipOrders,
            buyerOffers = buyerOffers,
            activeEvent = activeEvent,
            loans = updatedLoans,
            pendingDisputes = activeDisputes,
            ledger = (state.ledger + ledgerEntry).takeLast(30),
            newsFeed = combinedNews,
            crisisActive = newCash < 0L,
            nextIdCounter = counter
        )
    }
}
