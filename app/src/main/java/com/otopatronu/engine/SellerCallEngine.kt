package com.otopatronu.engine

import com.otopatronu.data.CallMessage
import com.otopatronu.data.CallTopic
import com.otopatronu.data.ClaimStatus
import com.otopatronu.data.ClaimTopic
import com.otopatronu.data.HiddenFlawType
import com.otopatronu.data.MarketListing
import com.otopatronu.data.PartCondition
import com.otopatronu.data.PartZone
import com.otopatronu.data.PersonaBank
import com.otopatronu.data.TalkOption

data class CallActionResult(
    val listing: MarketListing,
    val banner: String? = null,
    val unlockedHint: Boolean = false
)

object SellerCallEngine {
    fun ensureCallStarted(listing: MarketListing): MarketListing {
        if (listing.callLog.isNotEmpty()) return listing
        val carLabel = "${listing.car.year} ${listing.car.brand} ${listing.car.model}"
        val greeting = PersonaBank.phoneGreeting(listing.persona, listing.sellerName, carLabel)
        return listing.copy(
            callLog = listOf(CallMessage(listing.sellerName, greeting, isPlayer = false))
        )
    }

    fun askTopic(listing: MarketListing, topic: CallTopic): CallActionResult {
        val started = ensureCallStarted(listing)
        if (started.callBlocked) {
            return CallActionResult(started, "Satıcı telefonu kapattı, artık cevap vermiyor.")
        }
        if (topic == CallTopic.MUHABBET) {
            return CallActionResult(started, "Muhabbet konusunu aşağıdan seç.")
        }
        if (topic in started.askedTopics) {
            return CallActionResult(started, "${topic.label} konusunu zaten sordun.")
        }
        val car = started.car
        val nextPatience = (started.sellerPatience - topic.patienceCost).coerceAtLeast(0)
        val playerPrompt = playerQuestionFor(topic)
        val sellerReply = sellerAnswerFor(started, topic)

        val nextClaims = started.claims.toMutableList()
        val claimTopic = topic.claimTopic
        if (claimTopic != null && nextClaims.none { it.topic == claimTopic }) {
            val newClaim = ClaimEngine.buildPhoneClaim(car, claimTopic, source = "Telefon")
            // If this topic was already verified by inspection, evaluate immediately!
            val alreadyVerified = alreadyVerifiedTopics(car)
            val evaluated = if (claimTopic in alreadyVerified) {
                newClaim.copy(status = if (newClaim.truthful) ClaimStatus.VERIFIED else ClaimStatus.LIE)
            } else newClaim
            nextClaims.add(evaluated)
        }

        val messages = mutableListOf(
            CallMessage("Sen", playerPrompt, isPlayer = true),
            CallMessage(started.sellerName, sellerReply, isPlayer = false)
        )
        val blocked = nextPatience <= 0
        if (blocked) {
            messages.add(
                CallMessage(started.sellerName, "Çok uzattın kardeşim, müsait değilim. İyi günler.", isPlayer = false)
            )
        }
        val nextCar = car.copy(insightPoints = (car.insightPoints + 3).coerceAtMost(15))
        val updated = started.copy(
            car = nextCar,
            claims = nextClaims,
            sellerPatience = nextPatience,
            askedTopics = started.askedTopics + topic,
            callLog = started.callLog + messages,
            callBlocked = blocked
        )
        val banner = if (blocked) "Satıcının sabrı tükendi ve telefonu kapattı." else null
        return CallActionResult(updated, banner)
    }

    fun sendTalk(listing: MarketListing, option: TalkOption): CallActionResult {
        val started = ensureCallStarted(listing)
        if (started.callBlocked) {
            return CallActionResult(started, "Satıcı telefonu kapattı.")
        }
        if (started.talkUsed) {
            return CallActionResult(started, "Muhabbet hakkını bu görüşmede zaten kullandın.")
        }
        val (reply, hitFavorite) = PersonaBank.talkResponse(started.persona, option, started.car)
        val patienceBoost = if (hitFavorite) 24 else 8
        val nextPatience = (started.sellerPatience + patienceBoost).coerceAtMost(100)
        val insightBoost = if (hitFavorite) 6 else 2
        val revealedStories = if (hitFavorite && started.car.storyTags.isNotEmpty()) {
            (started.car.revealedStories + started.car.storyTags.first()).distinct()
        } else {
            started.car.revealedStories
        }
        val nextCar = started.car.copy(
            insightPoints = (started.car.insightPoints + insightBoost).coerceAtMost(15),
            revealedStories = revealedStories
        )
        val msgs = listOf(
            CallMessage("Sen", option.prompt, isPlayer = true),
            CallMessage(started.sellerName, reply, isPlayer = false, isHint = hitFavorite)
        )
        val updated = started.copy(
            car = nextCar,
            sellerPatience = nextPatience,
            talkUsed = true,
            callLog = started.callLog + msgs
        )
        val banner = if (hitFavorite) "Doğru muhabbet! Satıcı açıldı, sabrı arttı ve ipucu verdi."
        else "Sohbet havayı yumuşattı (+$patienceBoost sabır)."
        return CallActionResult(updated, banner, unlockedHint = hitFavorite)
    }

    fun scheduleMeeting(listing: MarketListing): MarketListing {
        val started = ensureCallStarted(listing)
        if (started.scheduled) return started
        val msg = CallMessage(
            started.sellerName,
            "Tamamdır, yarın veya bugün müsait olduğunda gel gör aracı. Görüşmeler listene ekledim.",
            isPlayer = false
        )
        return started.copy(scheduled = true, callLog = started.callLog + msg)
    }

    private fun playerQuestionFor(topic: CallTopic): String = when (topic) {
        CallTopic.KM -> "Kilometre kesin orijinal mi, TÜVTÜRK kayıtları tutuyor mu?"
        CallTopic.KAPORTA -> "Kaporta, boya, değişen veya şase tarafında söylemediğin bir şey var mı?"
        CallTopic.MOTOR -> "Motor durumu nasıl? Yağ yakma, duman, üfleme veya bakım eksiği var mı?"
        CallTopic.SANZIMAN -> "Şanzımanda vuruntu, kaçırma veya geç geçiş oluyor mu?"
        CallTopic.EVRAK -> "Tramer hasar kaydı, rehin veya evrak tarafında sürpriz çıkar mı?"
        CallTopic.GECMIS -> "Aracın geçmişi nasıl? İlk sahibinden mi, filo veya ticari geçmişi var mı?"
        CallTopic.SATIS_SEBEBI -> "Hayırdır abi, bu aracı neden satıyorsun?"
        CallTopic.MUHABBET -> "Nasılsınız abi, işler güçler nasıl?"
    }

    private fun sellerAnswerFor(listing: MarketListing, topic: CallTopic): String {
        val car = listing.car
        return when (topic) {
            CallTopic.KM -> if (car.hiddenFlaws.contains(HiddenFlawType.KM_DUSURULMUS)) {
                "Bana aldığımda ${car.disclosedKm / 1000} bin km dediler, orijinaldir herhalde... Muayene kağıdı evde kaldı."
            } else {
                "Kilometresi tamamen orijinal, ${car.disclosedKm / 1000}.000 km; kayıtları tutuyor."
            }
            CallTopic.KAPORTA -> {
                val hasHidden = car.hiddenFlaws.contains(HiddenFlawType.SASE_ISLEMLI) ||
                    ClaimEngine.outerZones.any { car.disclosedParts[it] != car.actualParts[it] }
                if (hasHidden) "Park halinde ufak sürtmeler oldu sadece, büyük bir kazası şase işlemi yok."
                else "İlanda yazdığım neyse o, istediğin boya ölçere sokabilirsin."
            }
            CallTopic.MOTOR -> if (car.actualParts[PartZone.MOTOR] != PartCondition.ORIJINAL) {
                "Motor çekişi iyi ya, sadece soğukken biraz sesli çalışır, bu kasalarda normal."
            } else {
                "Motor saat gibi, yağ yakma duman atma kesinlikle yok, bakımları yeni."
            }
            CallTopic.SANZIMAN -> if (car.hiddenFlaws.contains(HiddenFlawType.SANZIMAN_ARIZASI) ||
                car.actualParts[PartZone.SANZIMAN] != PartCondition.ORIJINAL
            ) {
                "Vites geçişi normal... Arada soğukken hafif hissediliyor ama yağı değişince geçer."
            } else {
                "Şanzıman yağ gibi geçer, geri kaçırma veya vuruntu yok."
            }
            CallTopic.EVRAK -> if (car.hiddenFlaws.contains(HiddenFlawType.YUKSEK_TRAMER)) {
                "Sadece tampon sürtmesinden ufak bir kayıt vardı, abartılacak bir tramer yok."
            } else {
                "Evrakları tam, satışa hazır; ilanda yazan dışında tramer çıkmaz."
            }
            CallTopic.GECMIS -> {
                val story = car.storyTags.firstOrNull()
                if (story != null && !story.positive) {
                    "Aile içinde kullandık sayılır, uzun yolda temiz gezdi."
                } else if (story != null) {
                    "${story.label} bir araç, ${story.detail.lowercase()}"
                } else {
                    "Düzenli kullanılmış temiz bir geçmişi var, hırpalanmamış."
                }
            }
            CallTopic.SATIS_SEBEBI -> PersonaBank.salesReasonReply(listing.persona, car)
            CallTopic.MUHABBET -> "İyidir sağ olasın."
        }
    }

    private fun alreadyVerifiedTopics(car: com.otopatronu.data.CarInstance): Set<ClaimTopic> {
        val set = mutableSetOf<ClaimTopic>()
        if (car.inspected) return ClaimTopic.entries.toSet()
        car.proPackage?.let { set.addAll(ClaimEngine.topicsCoveredByPackage(it)) }
        car.checksDone.forEach { check ->
            when (check) {
                com.otopatronu.data.InspectionCheck.BOYA_OLCER,
                com.otopatronu.data.InspectionCheck.LIFT -> set.add(ClaimTopic.BOYA_KAPORTA)
                com.otopatronu.data.InspectionCheck.OBD -> set.add(ClaimTopic.KM)
                com.otopatronu.data.InspectionCheck.MOTOR_DINLE,
                com.otopatronu.data.InspectionCheck.TEST_SURUSU -> set.add(ClaimTopic.MOTOR)
                com.otopatronu.data.InspectionCheck.EVRAK -> {
                    set.add(ClaimTopic.TRAMER)
                    set.add(ClaimTopic.GECMIS)
                }
                else -> {}
            }
        }
        return set
    }
}
