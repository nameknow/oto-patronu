package com.otopatronu.engine

import com.otopatronu.data.CarInstance
import com.otopatronu.data.ClaimStatus
import com.otopatronu.data.ClaimTopic
import com.otopatronu.data.HiddenFlawType
import com.otopatronu.data.InspectionCheck
import com.otopatronu.data.MarketEvent
import com.otopatronu.data.MarketListing
import com.otopatronu.data.PartCondition
import com.otopatronu.data.PartZone
import com.otopatronu.data.ProInspectionPackage

internal object InspectionRunner {
    fun runStepwiseCheck(
        listing: MarketListing,
        check: InspectionCheck,
        ownedEquipment: Set<String>,
        unlockedSkills: Set<String>
    ): StepwiseCheckResult {
        val car = listing.car
        if (check in car.checksDone) {
            return StepwiseCheckResult(listing, "${check.label} zaten yapıldı.", false)
        }
        val updatedParts = car.disclosedParts.toMutableMap()
        var disclosedKm = car.disclosedKm
        var disclosedTramer = car.disclosedTramer
        val revealedStories = car.revealedStories.toMutableSet()
        val revealedFlaws = car.revealedFlaws.toMutableSet()
        val verifiedTopics = mutableSetOf<ClaimTopic>()
        val findings = mutableListOf<String>()
        val hasEndoskop = "endoskop" in ownedEquipment
        val hasBoyaGozu = "boya_gozu" in unlockedSkills
        val hasHikayeAvcisi = "hikaye_avcisi" in unlockedSkills

        when (check) {
            InspectionCheck.GOZ -> {
                ClaimEngine.outerZones.forEach { z ->
                    val actual = car.actualParts[z] ?: PartCondition.ORIJINAL
                    if (actual in setOf(PartCondition.BOYALI, PartCondition.DEGISEN, PartCondition.ISLEMLI) || hasBoyaGozu) {
                        updatedParts[z] = actual
                    }
                }
                val diffCount = ClaimEngine.outerZones.count { updatedParts[it] != PartCondition.ORIJINAL }
                findings.add(if (diffCount == 0) "Dış kaporta temiz görünüyor." else "$diffCount dış panelde işlem/boya izi görüldü.")
                if (hasBoyaGozu) verifiedTopics.add(ClaimTopic.BOYA_KAPORTA)
            }
            InspectionCheck.MOTOR_DINLE -> {
                val actualMotor = car.actualParts[PartZone.MOTOR] ?: PartCondition.ORIJINAL
                updatedParts[PartZone.MOTOR] = actualMotor
                if (hasEndoskop) {
                    updatedParts[PartZone.SANZIMAN] = car.actualParts[PartZone.SANZIMAN] ?: PartCondition.ORIJINAL
                    if (HiddenFlawType.SANZIMAN_ARIZASI in car.hiddenFlaws) {
                        revealedFlaws.add(HiddenFlawType.SANZIMAN_ARIZASI)
                    }
                }
                verifiedTopics.add(ClaimTopic.MOTOR)
                findings.add("Motor durumu: ${actualMotor.label}.")
            }
            InspectionCheck.BOYA_OLCER -> {
                ClaimEngine.outerZones.forEach { z ->
                    updatedParts[z] = car.actualParts[z] ?: PartCondition.ORIJINAL
                }
                verifiedTopics.add(ClaimTopic.BOYA_KAPORTA)
                val painted = ClaimEngine.outerZones.count { updatedParts[it] != PartCondition.ORIJINAL }
                findings.add("Mikron ölçümü tamamlandı: $painted panelde boya/değişen var.")
            }
            InspectionCheck.OBD -> {
                disclosedKm = car.actualKm
                verifiedTopics.add(ClaimTopic.KM)
                val kmTampered = HiddenFlawType.KM_DUSURULMUS in car.hiddenFlaws
                if (kmTampered) revealedFlaws.add(HiddenFlawType.KM_DUSURULMUS)
                findings.add(
                    if (kmTampered) "OBD uyarısı: KM düşürülmüş! Gerçek: ${car.actualKm} km."
                    else "OBD temiz: KM orijinal (${car.actualKm} km)."
                )
            }
            InspectionCheck.TEST_SURUSU -> {
                val gear = car.actualParts[PartZone.SANZIMAN] ?: PartCondition.ORIJINAL
                updatedParts[PartZone.SANZIMAN] = gear
                verifiedTopics.add(ClaimTopic.MOTOR)
                val hasGearFlaw = HiddenFlawType.SANZIMAN_ARIZASI in car.hiddenFlaws
                if (hasGearFlaw) revealedFlaws.add(HiddenFlawType.SANZIMAN_ARIZASI)
                findings.add(
                    if (hasGearFlaw || gear != PartCondition.ORIJINAL) {
                        "Sürüşte şanzıman geçiş sorunu tespit edildi!"
                    } else "Test sürüşü dengeli, şanzıman ve frenler sağlıklı."
                )
            }
            InspectionCheck.LIFT -> {
                val chassis = car.actualParts[PartZone.SASE] ?: PartCondition.ORIJINAL
                updatedParts[PartZone.SASE] = chassis
                verifiedTopics.add(ClaimTopic.BOYA_KAPORTA)
                if (HiddenFlawType.SASE_ISLEMLI in car.hiddenFlaws) {
                    revealedFlaws.add(HiddenFlawType.SASE_ISLEMLI)
                }
                findings.add(
                    if (chassis != PartCondition.ORIJINAL) "DİKKAT: Liftte şase işlemi tespit edildi!"
                    else "Alt takım ve şase kolları orijinal."
                )
            }
            InspectionCheck.EVRAK -> {
                disclosedTramer = car.actualTramer
                revealedStories.addAll(car.storyTags)
                verifiedTopics.add(ClaimTopic.TRAMER)
                verifiedTopics.add(ClaimTopic.GECMIS)
                if (HiddenFlawType.YUKSEK_TRAMER in car.hiddenFlaws) {
                    revealedFlaws.add(HiddenFlawType.YUKSEK_TRAMER)
                }
                findings.add("Resmî sorgu tamam: Tramer ve araç geçmişi açıldı.")
            }
        }
        if (hasHikayeAvcisi && car.storyTags.isNotEmpty()) {
            revealedStories.add(car.storyTags.first())
        }

        val nextChecks = car.checksDone + check
        val fullyInspected = car.inspected || (
            InspectionCheck.BOYA_OLCER in nextChecks &&
                InspectionCheck.OBD in nextChecks &&
                InspectionCheck.LIFT in nextChecks &&
                InspectionCheck.TEST_SURUSU in nextChecks &&
                InspectionCheck.EVRAK in nextChecks &&
                cumulativeVerifiedTopics(nextChecks, car.proPackage, hasBoyaGozu).size == ClaimTopic.entries.size
            )
        val eval = ClaimEngine.evaluateClaims(listing.claims, verifiedTopics)
        val nextCar = car.copy(
            disclosedKm = disclosedKm,
            disclosedTramer = disclosedTramer,
            disclosedParts = updatedParts,
            revealedStories = revealedStories.toList(),
            revealedFlaws = if (fullyInspected) car.hiddenFlaws.distinct() else revealedFlaws.toList(),
            checksDone = nextChecks,
            inspected = fullyInspected
        )
        val nextListing = listing.copy(car = nextCar, claims = eval.updatedClaims)
        val lieSuffix = if (eval.newlyCaughtLies.isNotEmpty()) {
            " Satıcının ${eval.newlyCaughtLies.size} beyanı YALAN çıktı!"
        } else ""
        return StepwiseCheckResult(nextListing, findings.joinToString(" ") + lieSuffix, eval.newlyCaughtLies.isNotEmpty())
    }

    fun runProInspection(
        listing: MarketListing,
        pkg: ProInspectionPackage,
        activeEvent: MarketEvent?
    ): ProInspectionResult {
        val car = listing.car
        val fee = InspectionEngine.packageFee(car, pkg, activeEvent)
        val sellerPays = ClaimEngine.sellerPaysProInspection(pkg, listing.claims)
        val coveredTopics = ClaimEngine.topicsCoveredByPackage(pkg)
        val eval = ClaimEngine.evaluateClaims(listing.claims, coveredTopics)

        val updatedParts = car.disclosedParts.toMutableMap()
        val nextRevealedFlaws = car.revealedFlaws.toMutableSet()
        when (pkg) {
            ProInspectionPackage.TEMEL -> {
                ClaimEngine.outerZones.forEach { z -> updatedParts[z] = car.actualParts[z] ?: PartCondition.ORIJINAL }
                if (HiddenFlawType.KM_DUSURULMUS in car.hiddenFlaws) {
                    nextRevealedFlaws.add(HiddenFlawType.KM_DUSURULMUS)
                }
            }
            ProInspectionPackage.TAM, ProInspectionPackage.PREMIUM -> {
                updatedParts.putAll(car.actualParts)
                nextRevealedFlaws.addAll(car.hiddenFlaws)
            }
        }
        val nextTramer = if (pkg == ProInspectionPackage.TEMEL) car.disclosedTramer else car.actualTramer
        val nextStories = when (pkg) {
            ProInspectionPackage.PREMIUM -> car.storyTags
            ProInspectionPackage.TAM -> (car.revealedStories + car.storyTags.take(1)).distinct()
            ProInspectionPackage.TEMEL -> car.revealedStories
        }
        val nextCar = car.copy(
            disclosedKm = car.actualKm,
            disclosedTramer = nextTramer,
            disclosedParts = updatedParts,
            revealedStories = nextStories,
            revealedFlaws = nextRevealedFlaws.toList(),
            proPackage = pkg,
            inspected = pkg != ProInspectionPackage.TEMEL || car.inspected
        )
        val nextListing = listing.copy(
            car = nextCar,
            claims = eval.updatedClaims,
            proLieBonus = listing.proLieBonus || sellerPays
        )
        val totalLies = eval.updatedClaims.count { it.status == ClaimStatus.LIE }
        val summary = if (sellerPays) {
            "Sözünü Tutma Kuralı! Satıcının beyanı yalan çıktı — ${pkg.label} ücretini satıcı ödedi ve pazarlık kozu açıldı!"
        } else {
            "${pkg.label} tamamlandı. Güven %${InspectionEngine.confidencePercent(nextCar)} seviyesine yükseldi."
        }
        return ProInspectionResult(
            updatedListing = nextListing,
            playerPaidFee = if (sellerPays) 0L else fee,
            sellerPaidByLieRule = sellerPays,
            caughtLieCount = totalLies,
            summary = summary
        )
    }

    private fun cumulativeVerifiedTopics(
        checksDone: List<InspectionCheck>,
        proPackage: ProInspectionPackage?,
        hasBoyaGozu: Boolean
    ): Set<ClaimTopic> {
        val topics = mutableSetOf<ClaimTopic>()
        proPackage?.let { topics.addAll(ClaimEngine.topicsCoveredByPackage(it)) }
        checksDone.forEach { check ->
            when (check) {
                InspectionCheck.GOZ -> if (hasBoyaGozu) topics.add(ClaimTopic.BOYA_KAPORTA)
                InspectionCheck.MOTOR_DINLE, InspectionCheck.TEST_SURUSU -> topics.add(ClaimTopic.MOTOR)
                InspectionCheck.BOYA_OLCER, InspectionCheck.LIFT -> topics.add(ClaimTopic.BOYA_KAPORTA)
                InspectionCheck.OBD -> topics.add(ClaimTopic.KM)
                InspectionCheck.EVRAK -> {
                    topics.add(ClaimTopic.TRAMER)
                    topics.add(ClaimTopic.GECMIS)
                }
            }
        }
        return topics
    }
}
