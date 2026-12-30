package com.otopatronu.engine

import com.otopatronu.data.CarInstance
import com.otopatronu.data.MarketEvent
import com.otopatronu.data.Season
import kotlin.math.roundToLong
import kotlin.random.Random

enum class AuctionStatus { ACTIVE, WON, LOST, PASSED }

data class AuctionRival(
    val name: String,
    val style: String,
    val maxBudget: Long,
    val bluffFactor: Double,
    val isOut: Boolean = false,
    val lastTell: String = "Sakin bekliyor"
)

data class AuctionState(
    val car: CarInstance,
    val estimatedFairValue: Long,
    val currentBid: Long,
    val highestBidder: String,
    val round: Int,
    val maxRounds: Int = 10,
    val rivals: List<AuctionRival>,
    val status: AuctionStatus = AuctionStatus.ACTIVE,
    val bluffRevealed: Boolean = false,
    val log: List<String> = emptyList()
)

object AuctionEngine {
    fun startAuction(
        car: CarInstance,
        season: Season,
        activeEvent: MarketEvent?,
        rng: Random
    ): AuctionState {
        val fair = EconomyEngine.calculateFairMarketValue(car, season, activeEvent, useDisclosedOnly = !car.inspected)
        val startBid = ((fair * 0.68) / 5_000.0).roundToLong().coerceAtLeast(15L) * 5_000L

        val rivals = listOf(
            AuctionRival(
                name = "Kurnaz Kemal",
                style = "Agresif Blöfçü",
                maxBudget = ((fair * (0.88 + rng.nextDouble() * 0.14)) / 5_000.0).roundToLong() * 5_000L,
                bluffFactor = 0.72
            ),
            AuctionRival(
                name = "Ağırbaşlı Selim",
                style = "Temkinli Eksper",
                maxBudget = ((fair * (0.82 + rng.nextDouble() * 0.12)) / 5_000.0).roundToLong() * 5_000L,
                bluffFactor = 0.25
            ),
            AuctionRival(
                name = "Patron Hakan",
                style = "Derin Kasa",
                maxBudget = ((fair * (0.94 + rng.nextDouble() * 0.12)) / 5_000.0).roundToLong() * 5_000L,
                bluffFactor = 0.45
            )
        )

        return AuctionState(
            car = car,
            estimatedFairValue = fair,
            currentBid = startBid,
            highestBidder = "Açılış",
            round = 1,
            rivals = rivals,
            log = listOf("İhale açıldı: ${car.year} ${car.brand} ${car.model}")
        )
    }

    fun placeBid(state: AuctionState, increment: Long, rng: Random): AuctionState {
        if (state.status != AuctionStatus.ACTIVE) return state
        val playerBid = state.currentBid + increment.coerceAtLeast(5_000L)
        val newLog = state.log.toMutableList()
        newLog.add("Sen teklif verdin: ${playerBid}")

        val updatedRivals = state.rivals.map { it.copy() }.toMutableList()
        var topBid = playerBid
        var topBidder = "Sen"

        // Evaluate rival responses in order; each rival only bids once per round within its strict budget.
        for (i in updatedRivals.indices) {
            val rival = updatedRivals[i]
            if (rival.isOut) continue
            val step = ((if (increment >= 25_000L) 20_000L else 10_000L) + rng.nextInt(2) * 5_000L)
            val candidate = topBid + step
            if (candidate <= rival.maxBudget && state.round < state.maxRounds) {
                val wantsJump = rng.nextDouble() > 0.18 || candidate <= (rival.maxBudget * 0.85)
                if (wantsJump) {
                    topBid = candidate
                    topBidder = rival.name
                    val isNearLimit = candidate >= (rival.maxBudget * 0.90)
                    val tell = when {
                        isNearLimit && rng.nextDouble() > rival.bluffFactor -> "Elini kaldırdı ama tedirgin."
                        isNearLimit -> "Kendinden emin görünüyor (blöf ihtimali)."
                        else -> "Hızlı karşılık verdi."
                    }
                    updatedRivals[i] = rival.copy(lastTell = tell)
                    newLog.add("${rival.name} artırdı: $candidate")
                    break
                } else {
                    updatedRivals[i] = rival.copy(isOut = true, lastTell = "Çekildi")
                    newLog.add("${rival.name} ihaleden çekildi.")
                }
            } else {
                updatedRivals[i] = rival.copy(isOut = true, lastTell = "Bütçesi doldu")
                newLog.add("${rival.name} ihaleden çekildi.")
            }
        }

        val allOut = updatedRivals.all { it.isOut }
        val nextRound = state.round + 1
        val finalStatus = when {
            topBidder == "Sen" && (allOut || nextRound > state.maxRounds) -> AuctionStatus.WON
            nextRound > state.maxRounds -> AuctionStatus.LOST
            else -> AuctionStatus.ACTIVE
        }
        if (finalStatus == AuctionStatus.WON) {
            newLog.add("İhaleyi kazandın! Son bedel: $topBid")
        } else if (finalStatus == AuctionStatus.LOST) {
            newLog.add("Son tur doldu. Araç $topBidder galerisine gitti.")
        }

        return state.copy(
            currentBid = topBid,
            highestBidder = topBidder,
            round = nextRound.coerceAtMost(state.maxRounds),
            rivals = updatedRivals,
            status = finalStatus,
            log = newLog.takeLast(12)
        )
    }

    fun readBluff(state: AuctionState): AuctionState {
        if (state.status != AuctionStatus.ACTIVE || state.bluffRevealed) return state
        val revealed = state.rivals.map { rival ->
            val ratio = state.currentBid.toDouble() / rival.maxBudget.toDouble()
            val tell = when {
                rival.isOut -> "Masadan çekildi"
                ratio >= 0.92 -> "Sınırda! Bir sonraki hamlede çekilebilir."
                ratio >= 0.78 -> "Orta marjı var, dikkatli ilerle."
                else -> "Hala güçlü bütçesi bulunuyor."
            }
            rival.copy(lastTell = tell)
        }
        return state.copy(
            rivals = revealed,
            bluffRevealed = true,
            log = (state.log + "Rakip beden dilleri okundu.").takeLast(12)
        )
    }

    fun passAuction(state: AuctionState): AuctionState {
        if (state.status != AuctionStatus.ACTIVE) return state
        return state.copy(
            status = AuctionStatus.PASSED,
            log = (state.log + "İhaleden çekildin.").takeLast(12)
        )
    }
}
