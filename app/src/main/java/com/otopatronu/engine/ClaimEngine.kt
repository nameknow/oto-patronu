package com.otopatronu.engine

import com.otopatronu.data.CarInstance
import com.otopatronu.data.CarStoryTag
import com.otopatronu.data.ClaimStatus
import com.otopatronu.data.ClaimTopic
import com.otopatronu.data.HiddenFlawType
import com.otopatronu.data.MarketListing
import com.otopatronu.data.PartCondition
import com.otopatronu.data.PartZone
import com.otopatronu.data.PersonaType
import com.otopatronu.data.ProInspectionPackage
import com.otopatronu.data.SellerClaim
import kotlin.random.Random

data class ClaimEvaluationResult(
    val updatedClaims: List<SellerClaim>,
    val newlyCaughtLies: List<SellerClaim>,
    val newlyVerified: List<SellerClaim>
)

object ClaimEngine {
    fun buildInitialClaims(car: CarInstance, persona: PersonaType, rng: Random): List<SellerClaim> {
        val claims = mutableListOf<SellerClaim>()
        val paintedActual = car.actualParts.filterKeys { it in outerZones }
            .count { it.value != PartCondition.ORIJINAL }
        val paintedDisclosed = car.disclosedParts.filterKeys { it in outerZones }
            .count { it.value != PartCondition.ORIJINAL }

        // KM claim
        val kmTruthful = !car.hiddenFlaws.contains(HiddenFlawType.KM_DUSURULMUS) && car.disclosedKm == car.actualKm
        claims.add(
            SellerClaim(
                id = "${car.uid}_claim_km",
                topic = ClaimTopic.KM,
                statement = "Kilometre kesinlikle orijinal (${car.disclosedKm / 1000}.000 km).",
                truthful = kmTruthful,
                source = "İlan"
            )
        )

        // Body/paint claim
        val hasChassis = car.hiddenFlaws.contains(HiddenFlawType.SASE_ISLEMLI) ||
            car.actualParts[PartZone.SASE] != PartCondition.ORIJINAL
        val bodyTruthful = !hasChassis && paintedActual == paintedDisclosed &&
            outerZones.all { car.disclosedParts[it] == car.actualParts[it] }
        val bodyText = if (paintedDisclosed == 0) {
            "Hatasız boyasız, şase ve podyeler tertemiz."
        } else {
            "İlanda yazan $paintedDisclosed parça dışında boya/değişen yok, şase orijinal."
        }
        claims.add(
            SellerClaim(
                id = "${car.uid}_claim_body",
                topic = ClaimTopic.BOYA_KAPORTA,
                statement = bodyText,
                truthful = bodyTruthful,
                source = "İlan"
            )
        )

        // Optional 3rd claim based on persona or flaws
        if (rng.nextDouble() < 0.75) {
            val tramerTruthful = !car.hiddenFlaws.contains(HiddenFlawType.YUKSEK_TRAMER) &&
                car.actualTramer <= car.disclosedTramer + 2_000L
            val tramerText = if (car.disclosedTramer == 0L) {
                "Hasar kaydı (tramer) tertemiz, sıfır kayıt."
            } else {
                "Sadece ilanda yazan küçük tramer var, ağır hasar yok."
            }
            claims.add(
                SellerClaim(
                    id = "${car.uid}_claim_tramer",
                    topic = ClaimTopic.TRAMER,
                    statement = tramerText,
                    truthful = tramerTruthful,
                    source = "İlan"
                )
            )
        }
        return claims
    }

    fun buildPhoneClaim(car: CarInstance, topic: ClaimTopic, source: String = "Telefon"): SellerClaim {
        return when (topic) {
            ClaimTopic.KM -> SellerClaim(
                id = "${car.uid}_call_km",
                topic = ClaimTopic.KM,
                statement = "KM orijinal, muayene kayıtları tutuyor.",
                truthful = !car.hiddenFlaws.contains(HiddenFlawType.KM_DUSURULMUS) && car.disclosedKm == car.actualKm,
                source = source
            )
            ClaimTopic.BOYA_KAPORTA -> {
                val hiddenBody = car.hiddenFlaws.contains(HiddenFlawType.SASE_ISLEMLI) ||
                    outerZones.any { car.disclosedParts[it] != car.actualParts[it] }
                SellerClaim(
                    id = "${car.uid}_call_body",
                    topic = ClaimTopic.BOYA_KAPORTA,
                    statement = "Belirttiğim dışında boya, değişen veya şase işlemi yok.",
                    truthful = !hiddenBody,
                    source = source
                )
            }
            ClaimTopic.MOTOR -> {
                val mechIssue = car.hiddenFlaws.contains(HiddenFlawType.SANZIMAN_ARIZASI) ||
                    car.actualParts[PartZone.MOTOR] != PartCondition.ORIJINAL ||
                    car.actualParts[PartZone.SANZIMAN] != PartCondition.ORIJINAL
                SellerClaim(
                    id = "${car.uid}_call_motor",
                    topic = ClaimTopic.MOTOR,
                    statement = "Motor ve şanzıman saat gibi, vuruntu veya masraf yok.",
                    truthful = !mechIssue,
                    source = source
                )
            }
            ClaimTopic.TRAMER -> SellerClaim(
                id = "${car.uid}_call_tramer",
                topic = ClaimTopic.TRAMER,
                statement = "İlandaki dışında gizli tramer veya sigorta şişirmesi yok.",
                truthful = !car.hiddenFlaws.contains(HiddenFlawType.YUKSEK_TRAMER) &&
                    car.actualTramer <= car.disclosedTramer + 2_000L,
                source = source
            )
            ClaimTopic.GECMIS -> {
                val badHistory = car.storyTags.any {
                    it == CarStoryTag.TAKSIDEN_CIKMA || it == CarStoryTag.FILODAN_CIKMA
                }
                SellerClaim(
                    id = "${car.uid}_call_history",
                    topic = ClaimTopic.GECMIS,
                    statement = "Aile kullanımında temiz gezdi, ticari veya filo geçmişi yok.",
                    truthful = !badHistory,
                    source = source
                )
            }
        }
    }

    fun evaluateClaims(
        claims: List<SellerClaim>,
        verifiedTopics: Set<ClaimTopic>
    ): ClaimEvaluationResult {
        val newlyLies = mutableListOf<SellerClaim>()
        val newlyVerified = mutableListOf<SellerClaim>()
        val updated = claims.map { claim ->
            if (claim.topic !in verifiedTopics || claim.status != ClaimStatus.UNVERIFIED) {
                claim
            } else {
                val nextStatus = if (claim.truthful) ClaimStatus.VERIFIED else ClaimStatus.LIE
                val updatedClaim = claim.copy(status = nextStatus)
                if (nextStatus == ClaimStatus.LIE) newlyLies.add(updatedClaim)
                else newlyVerified.add(updatedClaim)
                updatedClaim
            }
        }
        return ClaimEvaluationResult(updated, newlyLies, newlyVerified)
    }

    fun sellerPaysProInspection(
        pkg: ProInspectionPackage,
        claims: List<SellerClaim>
    ): Boolean {
        val coveredTopics = topicsCoveredByPackage(pkg)
        return claims.any { it.topic in coveredTopics && !it.truthful }
    }

    fun topicsCoveredByPackage(pkg: ProInspectionPackage): Set<ClaimTopic> = when (pkg) {
        ProInspectionPackage.TEMEL -> setOf(ClaimTopic.BOYA_KAPORTA, ClaimTopic.KM)
        ProInspectionPackage.TAM -> setOf(
            ClaimTopic.BOYA_KAPORTA, ClaimTopic.KM, ClaimTopic.MOTOR, ClaimTopic.TRAMER
        )
        ProInspectionPackage.PREMIUM -> ClaimTopic.entries.toSet()
    }

    fun caughtLieCount(listing: MarketListing): Int =
        listing.claims.count { it.status == ClaimStatus.LIE }

    val outerZones: Set<PartZone> = setOf(
        PartZone.KAPUT, PartZone.TAVAN, PartZone.SAG_YAN, PartZone.SOL_YAN, PartZone.BAGAJ
    )
}
