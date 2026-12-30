package com.otopatronu.engine

import com.otopatronu.data.BuyerOffer
import com.otopatronu.data.CarInstance
import com.otopatronu.data.DialogueBank
import com.otopatronu.data.HiddenFlawType
import com.otopatronu.data.MarketListing
import com.otopatronu.data.PartCondition
import com.otopatronu.data.PartZone
import com.otopatronu.data.SellerArchetype
import kotlin.math.roundToLong

enum class NegotiationMode { BUY, SELL }
enum class NegotiationStatus { ACTIVE, ACCEPTED, WALKED_AWAY }

data class FlawArgument(val key: String, val label: String, val discountAmount: Long)
data class StrengthArgument(val key: String, val label: String, val bonusAmount: Long)
data class NegotiationTurn(val speaker: String, val message: String, val amount: Long?)

data class NegotiationSession(
    val mode: NegotiationMode,
    val targetId: String,
    val carUid: String,
    val carTitle: String,
    val counterpartyName: String,
    val archetype: SellerArchetype,
    val anchorPrice: Long,
    val walkAwayPrice: Long,
    val currentCounter: Long,
    val patience: Int,
    val maxPatience: Int,
    val status: NegotiationStatus = NegotiationStatus.ACTIVE,
    val hideFlawsOnSale: Boolean = false,
    val availableFlaws: List<FlawArgument> = emptyList(),
    val usedFlawKeys: Set<String> = emptySet(),
    val availableStrengths: List<StrengthArgument> = emptyList(),
    val usedStrengthKeys: Set<String> = emptySet(),
    val askedQuestions: Set<String> = emptySet(),
    val bluffUsed: Boolean = false,
    val caughtLieCount: Int = 0,
    val carSnapshot: CarInstance? = null,
    val history: List<NegotiationTurn> = emptyList(),
    val teaUsed: Boolean = false,
    val evidenceCount: Int = 0,
    val evidenceUsed: Boolean = false,
    val proEvidenceBonus: Boolean = false
)

object NegotiationEngine {
    fun startBuySession(listing: MarketListing, reputation: Double): NegotiationSession {
        val repBonus = ((reputation - 3.0).coerceAtLeast(0.0) * 0.015)
        val flex = (listing.archetype.flexibility + repBonus).coerceAtMost(0.26)
        val minPrice = ((listing.askingPrice * (1.0 - flex)) / 1_000.0).roundToLong() * 1_000L
        val hasInspection = listing.car.inspected ||
            listing.car.checksDone.isNotEmpty() ||
            listing.car.proPackage != null
        val flaws = if (hasInspection) {
            buildFlawArguments(listing.car, listing.askingPrice, listing.archetype)
        } else emptyList()
        val caughtLies = ClaimEngine.caughtLieCount(listing)

        return NegotiationSession(
            mode = NegotiationMode.BUY,
            targetId = listing.id,
            carUid = listing.car.uid,
            carTitle = "${listing.car.year} ${listing.car.brand} ${listing.car.model}",
            counterpartyName = listing.sellerName,
            archetype = listing.archetype,
            anchorPrice = listing.askingPrice,
            walkAwayPrice = minPrice.coerceAtLeast(EconomyEngine.MIN_CAR_VALUE),
            currentCounter = listing.askingPrice,
            patience = listing.sellerPatience.coerceIn(30, 100),
            maxPatience = listing.archetype.basePatience.coerceAtLeast(listing.sellerPatience),
            availableFlaws = flaws,
            carSnapshot = listing.car,
            evidenceCount = caughtLies,
            proEvidenceBonus = listing.proLieBonus,
            history = listOf(NegotiationTurn(listing.sellerName, DialogueBank.buyGreeting(listing.archetype), listing.askingPrice))
        )
    }

    fun startSellSession(
        car: CarInstance,
        offer: BuyerOffer,
        reputation: Double,
        hideFlaws: Boolean
    ): NegotiationSession {
        val repBonus = ((reputation - 3.0).coerceAtLeast(0.0) * 0.018)
        val hideBonus = if (hideFlaws && car.hiddenFlaws.isNotEmpty()) 0.06 else 0.0
        val flex = (offer.archetype.flexibility + repBonus + hideBonus).coerceAtMost(0.28)
        val maxPrice = ((offer.offerPrice * (1.0 + flex)) / 1_000.0).roundToLong() * 1_000L
        val strengths = buildStrengthArguments(car, offer.offerPrice)

        return NegotiationSession(
            mode = NegotiationMode.SELL,
            targetId = offer.id,
            carUid = car.uid,
            carTitle = "${car.year} ${car.brand} ${car.model}",
            counterpartyName = offer.buyerName,
            archetype = offer.archetype,
            anchorPrice = offer.offerPrice,
            walkAwayPrice = maxPrice,
            currentCounter = offer.offerPrice,
            patience = offer.archetype.basePatience,
            maxPatience = offer.archetype.basePatience,
            hideFlawsOnSale = hideFlaws,
            availableStrengths = strengths,
            carSnapshot = car,
            history = listOf(NegotiationTurn(offer.buyerName, DialogueBank.sellGreeting(offer.archetype), offer.offerPrice))
        )
    }

    fun askQuestion(session: NegotiationSession, questionKey: String): NegotiationSession =
        NegotiationTactics.askQuestion(session, questionKey)

    fun attemptBluff(session: NegotiationSession): NegotiationSession =
        NegotiationTactics.attemptBluff(session)

    fun drinkTea(session: NegotiationSession): NegotiationSession =
        NegotiationTactics.drinkTea(session)

    fun presentEvidence(session: NegotiationSession): NegotiationSession =
        NegotiationTactics.presentEvidence(session)

    fun presentFlaw(session: NegotiationSession, flawKey: String): NegotiationSession {
        if (session.mode != NegotiationMode.BUY || session.status != NegotiationStatus.ACTIVE) return session
        if (session.usedFlawKeys.contains(flawKey)) return session
        val flaw = session.availableFlaws.firstOrNull { it.key == flawKey } ?: return session

        val newCounter = (session.currentCounter - flaw.discountAmount)
            .coerceAtLeast(EconomyEngine.MIN_CAR_VALUE)
        val newFloor = (session.walkAwayPrice - (flaw.discountAmount * 0.85).roundToLong())
            .coerceAtLeast(EconomyEngine.MIN_CAR_VALUE)
        val turn = NegotiationTurn(session.counterpartyName, "Haklısın, ${flaw.label} için fiyatı aşağı çektim.", newCounter)

        return session.copy(
            currentCounter = newCounter,
            walkAwayPrice = newFloor,
            patience = (session.patience - 4).coerceAtLeast(5),
            usedFlawKeys = session.usedFlawKeys + flawKey,
            history = session.history + NegotiationTurn("Sen", "Ekspertizde ${flaw.label} çıktı, bunu fiyattan düşmeliyiz.", null) + turn
        )
    }

    fun presentStrength(session: NegotiationSession, strengthKey: String): NegotiationSession {
        if (session.mode != NegotiationMode.SELL || session.status != NegotiationStatus.ACTIVE) return session
        if (session.usedStrengthKeys.contains(strengthKey)) return session
        val strength = session.availableStrengths.firstOrNull { it.key == strengthKey } ?: return session

        val newCounter = session.currentCounter + strength.bonusAmount
        val newCeiling = session.walkAwayPrice + (strength.bonusAmount * 0.85).roundToLong()
        val turn = NegotiationTurn(session.counterpartyName, "${strength.label} önemli, teklifimi güncelledim.", newCounter)

        return session.copy(
            currentCounter = newCounter,
            walkAwayPrice = newCeiling,
            patience = (session.patience - 3).coerceAtLeast(5),
            usedStrengthKeys = session.usedStrengthKeys + strengthKey,
            history = session.history + NegotiationTurn("Sen", "Aracın ${strength.label} avantajı var, emsallerinden üstün.", null) + turn
        )
    }

    fun submitOffer(session: NegotiationSession, offerAmount: Long): NegotiationSession {
        if (session.status != NegotiationStatus.ACTIVE) return session
        val sanitized = ((offerAmount.coerceAtLeast(EconomyEngine.MIN_CAR_VALUE)) / 1_000L) * 1_000L
        return if (session.mode == NegotiationMode.BUY) {
            handleBuyOffer(session, sanitized)
        } else {
            handleSellOffer(session, sanitized)
        }
    }

    fun acceptCurrent(session: NegotiationSession): NegotiationSession {
        if (session.status != NegotiationStatus.ACTIVE) return session
        return session.copy(
            status = NegotiationStatus.ACCEPTED,
            history = session.history + NegotiationTurn("Anlaşma", "Fiyat üzerinde el sıkışıldı.", session.currentCounter)
        )
    }

    private fun handleBuyOffer(session: NegotiationSession, offer: Long): NegotiationSession {
        if (offer >= session.currentCounter) {
            return session.copy(
                currentCounter = offer,
                status = NegotiationStatus.ACCEPTED,
                history = session.history + NegotiationTurn("Sen", "Teklifim:", offer) +
                    NegotiationTurn(session.counterpartyName, "Tamamdır, hayırlı olsun.", offer)
            )
        }

        val gapRatio = (session.walkAwayPrice - offer).toDouble() / session.anchorPrice.toDouble()
        if (offer >= session.walkAwayPrice) {
            val mid = (((offer + session.currentCounter) / 2.0) / 1_000.0).roundToLong() * 1_000L
            val closeEnough = (session.currentCounter - offer) <= (session.anchorPrice * 0.03)
            return if (closeEnough) {
                session.copy(
                    currentCounter = offer,
                    status = NegotiationStatus.ACCEPTED,
                    history = session.history + NegotiationTurn("Sen", "Son teklifim:", offer) +
                        NegotiationTurn(session.counterpartyName, "Kırmıyorum seni, anlaştık.", offer)
                )
            } else {
                session.copy(
                    currentCounter = mid.coerceAtLeast(session.walkAwayPrice),
                    patience = (session.patience - 10).coerceAtLeast(0),
                    history = session.history + NegotiationTurn("Sen", "Teklifim:", offer) +
                        NegotiationTurn(session.counterpartyName, "Ortada buluşalım, son rakamım bu.", mid)
                )
            }
        }

        val penalty = when {
            gapRatio > 0.22 -> 38
            gapRatio > 0.12 -> 25
            else -> 16
        }
        val newPatience = (session.patience - penalty).coerceAtLeast(0)
        return if (newPatience <= 0) {
            session.copy(
                patience = 0,
                status = NegotiationStatus.WALKED_AWAY,
                history = session.history + NegotiationTurn("Sen", "Teklifim:", offer) +
                    NegotiationTurn(session.counterpartyName, "Bu rakamlara araç yok, görüşmek üzere.", null)
            )
        } else {
            val nudge = (((session.currentCounter * 0.985) / 1_000.0).roundToLong() * 1_000L)
                .coerceAtLeast(session.walkAwayPrice)
            val msg = if (gapRatio > 0.18) "Çok düşük teklif verdin, biraz daha gerçekçi ol." else "Bunun altına inemem, biraz yukarı çık."
            session.copy(
                currentCounter = nudge,
                patience = newPatience,
                history = session.history + NegotiationTurn("Sen", "Teklifim:", offer) +
                    NegotiationTurn(session.counterpartyName, msg, nudge)
            )
        }
    }

    private fun handleSellOffer(session: NegotiationSession, ask: Long): NegotiationSession {
        if (ask <= session.currentCounter) {
            return session.copy(
                currentCounter = ask,
                status = NegotiationStatus.ACCEPTED,
                history = session.history + NegotiationTurn("Sen", "Satış fiyatı:", ask) +
                    NegotiationTurn(session.counterpartyName, "Harika, ödemeyi hemen yapıyorum.", ask)
            )
        }

        val overRatio = (ask - session.walkAwayPrice).toDouble() / session.anchorPrice.toDouble()
        if (ask <= session.walkAwayPrice) {
            val mid = (((ask + session.currentCounter) / 2.0) / 1_000.0).roundToLong() * 1_000L
            val closeEnough = (ask - session.currentCounter) <= (session.anchorPrice * 0.03)
            return if (closeEnough) {
                session.copy(
                    currentCounter = ask,
                    status = NegotiationStatus.ACCEPTED,
                    history = session.history + NegotiationTurn("Sen", "Son fiyat:", ask) +
                        NegotiationTurn(session.counterpartyName, "Tamam, kabul ediyorum.", ask)
                )
            } else {
                session.copy(
                    currentCounter = mid.coerceAtMost(session.walkAwayPrice),
                    patience = (session.patience - 10).coerceAtLeast(0),
                    history = session.history + NegotiationTurn("Sen", "Talebin:", ask) +
                        NegotiationTurn(session.counterpartyName, "Biraz daha yukarı çıkarım ama sınırım yakın.", mid)
                )
            }
        }

        val penalty = if (overRatio > 0.18) 38 else 22
        val newPatience = (session.patience - penalty).coerceAtLeast(0)
        return if (newPatience <= 0) {
            session.copy(
                patience = 0,
                status = NegotiationStatus.WALKED_AWAY,
                history = session.history + NegotiationTurn("Sen", "Talebin:", ask) +
                    NegotiationTurn(session.counterpartyName, "Bütçemi aşıyor, vazgeçtim.", null)
            )
        } else {
            val nudge = (((session.currentCounter * 1.015) / 1_000.0).roundToLong() * 1_000L)
                .coerceAtMost(session.walkAwayPrice)
            session.copy(
                currentCounter = nudge,
                patience = newPatience,
                history = session.history + NegotiationTurn("Sen", "Talebin:", ask) +
                    NegotiationTurn(session.counterpartyName, "Bu fiyat yüksek, biraz esnersen alırız.", nudge)
            )
        }
    }

    private fun buildFlawArguments(car: CarInstance, asking: Long, archetype: SellerArchetype): List<FlawArgument> {
        val list = mutableListOf<FlawArgument>()
        val revealedFlaws = InspectionEngine.effectiveRevealedFlaws(car)
        revealedFlaws.forEach { flaw ->
            val raw = asking * flaw.penaltyRate * 0.45 * archetype.flawSensitivity
            list.add(FlawArgument("flaw_${flaw.name}", flaw.label, ((raw / 1_000.0).roundToLong() * 1_000L).coerceAtLeast(5_000L)))
        }
        val visibleParts = if (car.inspected) car.actualParts else car.disclosedParts
        val verifiedZones = PartZone.entries.filter { InspectionEngine.isZoneVerified(car, it) }
        val changed = verifiedZones.count { visibleParts[it] == PartCondition.DEGISEN }
        if (changed > 0) {
            val raw = asking * (changed * 0.028) * archetype.flawSensitivity
            list.add(FlawArgument("parts_changed", "$changed Değişen Parça", ((raw / 1_000.0).roundToLong() * 1_000L).coerceAtLeast(4_000L)))
        }
        val painted = verifiedZones.count { visibleParts[it] == PartCondition.BOYALI }
        if (painted > 0) {
            val raw = asking * (painted * 0.016) * archetype.flawSensitivity
            list.add(FlawArgument("parts_painted", "$painted Boyalı Panel", ((raw / 1_000.0).roundToLong() * 1_000L).coerceAtLeast(3_000L)))
        }
        val verifiedTramer = if (InspectionEngine.isTramerVerified(car)) {
            if (car.inspected) car.actualTramer else car.disclosedTramer
        } else 0L
        if (verifiedTramer >= 15_000L && !revealedFlaws.contains(HiddenFlawType.YUKSEK_TRAMER)) {
            val raw = verifiedTramer * 0.25 * archetype.flawSensitivity
            list.add(FlawArgument("tramer", "Tramer Kaydı", ((raw / 1_000.0).roundToLong() * 1_000L).coerceAtLeast(3_000L)))
        }
        return list.distinctBy { it.key }.take(4)
    }

    private fun buildStrengthArguments(car: CarInstance, offer: Long): List<StrengthArgument> {
        val list = mutableListOf<StrengthArgument>()
        if (car.hasCertificate) {
            list.add(StrengthArgument("cert", "Kurumsal Ekspertiz", ((offer * 0.04) / 1_000.0).roundToLong() * 1_000L))
        }
        if (car.actualParts[PartZone.SASE] == PartCondition.ORIJINAL && car.actualParts[PartZone.TAVAN] == PartCondition.ORIJINAL) {
            list.add(StrengthArgument("clean_core", "Şase & Tavan Orijinal", ((offer * 0.03) / 1_000.0).roundToLong() * 1_000L))
        }
        if (car.cleaningLevel >= 85) {
            list.add(StrengthArgument("detail", "Detaylı Temizlik Yapılı", ((offer * 0.02) / 1_000.0).roundToLong() * 1_000L))
        }
        if (car.mechanicalLevel >= 90) {
            list.add(StrengthArgument("mech", "Ağır Bakımı Tam", ((offer * 0.03) / 1_000.0).roundToLong() * 1_000L))
        }
        return list.take(4)
    }
}
