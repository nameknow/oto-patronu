package com.otopatronu.engine

import com.otopatronu.data.DialogueBank
import com.otopatronu.data.SellerArchetype
import kotlin.math.roundToLong

object NegotiationTactics {
    fun askQuestion(session: NegotiationSession, questionKey: String): NegotiationSession {
        if (session.mode != NegotiationMode.BUY || session.status != NegotiationStatus.ACTIVE) return session
        if (session.askedQuestions.contains(questionKey)) return session
        val q = DialogueBank.buyQuestions.firstOrNull { it.key == questionKey } ?: return session
        val ans = DialogueBank.answerQuestion(questionKey, session.archetype, session.carSnapshot)
        val turns = mutableListOf(
            NegotiationTurn("Sen", q.prompt, null),
            NegotiationTurn(session.counterpartyName, ans.sellerReply, null)
        )
        return if (ans.caughtLie) {
            val drop = (((session.currentCounter * 0.03) / 1_000.0).roundToLong() * 1_000L).coerceAtLeast(4_000L)
            val newCounter = (session.currentCounter - drop).coerceAtLeast(EconomyEngine.MIN_CAR_VALUE)
            val newFloor = (session.walkAwayPrice - drop).coerceAtLeast(EconomyEngine.MIN_CAR_VALUE)
            turns.add(NegotiationTurn("Yalan Yakalandı", "${ans.lieDetail ?: "Çelişki tespit edildi"}! Satıcı geri adım attı.", newCounter))
            session.copy(
                currentCounter = newCounter,
                walkAwayPrice = newFloor,
                askedQuestions = session.askedQuestions + questionKey,
                caughtLieCount = session.caughtLieCount + 1,
                history = session.history + turns
            )
        } else {
            session.copy(
                askedQuestions = session.askedQuestions + questionKey,
                patience = (session.patience - 2).coerceAtLeast(8),
                history = session.history + turns
            )
        }
    }

    fun attemptBluff(session: NegotiationSession): NegotiationSession {
        if (session.status != NegotiationStatus.ACTIVE || session.bluffUsed) return session
        val works = session.patience >= 35 && (
            session.archetype == SellerArchetype.ACILCI ||
                session.archetype == SellerArchetype.PAZARLIKCI_DAYI ||
                session.archetype == SellerArchetype.FILO_YONETICISI ||
                session.caughtLieCount > 0
            )
        return if (session.mode == NegotiationMode.BUY) {
            val myTurn = NegotiationTurn("Sen", "Bu fiyata anlaşamayacağız, başka araca bakıyorum. İyi günler.", null)
            if (works) {
                val drop = (((session.currentCounter * 0.045) / 1_000.0).roundToLong() * 1_000L).coerceAtLeast(5_000L)
                val nextCounter = (session.currentCounter - drop).coerceAtLeast(EconomyEngine.MIN_CAR_VALUE)
                val nextFloor = (session.walkAwayPrice - (drop * 0.7).roundToLong()).coerceAtLeast(EconomyEngine.MIN_CAR_VALUE)
                session.copy(
                    currentCounter = nextCounter,
                    walkAwayPrice = nextFloor,
                    patience = (session.patience - 14).coerceAtLeast(5),
                    bluffUsed = true,
                    history = session.history + myTurn + NegotiationTurn(session.counterpartyName, "Dur patron hemen gitme! Son bir güzellik yapayım, gel anlaşalım.", nextCounter)
                )
            } else {
                val nextPatience = (session.patience - 26).coerceAtLeast(0)
                if (nextPatience <= 0) {
                    session.copy(
                        patience = 0,
                        bluffUsed = true,
                        status = NegotiationStatus.WALKED_AWAY,
                        history = session.history + myTurn + NegotiationTurn(session.counterpartyName, "Sen bilirsin, kapı açık. Başkası alır.", null)
                    )
                } else {
                    session.copy(
                        patience = nextPatience,
                        bluffUsed = true,
                        history = session.history + myTurn + NegotiationTurn(session.counterpartyName, "Blöf yapma, bu aracın piyasası belli. Fiyatım aynı.", session.currentCounter)
                    )
                }
            }
        } else {
            val myTurn = NegotiationTurn("Sen", "Yarın bu aracı almaya gelecek başka alıcı var, son kararın mı?", null)
            if (works) {
                val bump = (((session.currentCounter * 0.04) / 1_000.0).roundToLong() * 1_000L).coerceAtLeast(4_000L)
                val nextCounter = session.currentCounter + bump
                session.copy(
                    currentCounter = nextCounter,
                    walkAwayPrice = session.walkAwayPrice + bump,
                    patience = (session.patience - 14).coerceAtLeast(5),
                    bluffUsed = true,
                    history = session.history + myTurn + NegotiationTurn(session.counterpartyName, "Tamam tamam başkasına gitmesin, teklifimi yükselttim.", nextCounter)
                )
            } else {
                val nextPatience = (session.patience - 24).coerceAtLeast(0)
                session.copy(
                    patience = nextPatience,
                    bluffUsed = true,
                    status = if (nextPatience <= 0) NegotiationStatus.WALKED_AWAY else NegotiationStatus.ACTIVE,
                    history = session.history + myTurn + NegotiationTurn(session.counterpartyName, "Baskıyla fiyat artırmam, bütçem belli.", if (nextPatience <= 0) null else session.currentCounter)
                )
            }
        }
    }
}
