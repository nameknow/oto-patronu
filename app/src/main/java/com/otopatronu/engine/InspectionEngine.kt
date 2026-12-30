package com.otopatronu.engine

import com.otopatronu.data.CarInstance
import com.otopatronu.data.ClaimTopic
import com.otopatronu.data.HiddenFlawType
import com.otopatronu.data.InspectionCheck
import com.otopatronu.data.MarketEvent
import com.otopatronu.data.MarketListing
import com.otopatronu.data.PartCondition
import com.otopatronu.data.PartZone
import com.otopatronu.data.ProInspectionPackage
import com.otopatronu.data.Season
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

data class ValueEstimateRange(
    val minValue: Long,
    val maxValue: Long,
    val centerValue: Long,
    val confidencePercent: Int
)

data class ZoneDetailInfo(
    val zone: PartZone,
    val condition: PartCondition,
    val micronText: String,
    val valueImpactPercent: Int,
    val isVerified: Boolean
)

data class StepwiseCheckResult(
    val updatedListing: MarketListing,
    val summary: String,
    val caughtNewLie: Boolean
)

data class ProInspectionResult(
    val updatedListing: MarketListing,
    val playerPaidFee: Long,
    val sellerPaidByLieRule: Boolean,
    val caughtLieCount: Int,
    val summary: String
)

object InspectionEngine {
    fun isCheckUnlocked(
        check: InspectionCheck,
        ownedEquipment: Set<String>,
        unlockedSkills: Set<String>
    ): Boolean {
        val req = check.requirementId ?: return true
        return if (check.requiresSkill) req in unlockedSkills else req in ownedEquipment
    }

    fun requirementLabel(check: InspectionCheck): String = when (check.requirementId) {
        null -> "Ücretsiz"
        "usta_kulagi" -> "Yetenek: Usta Kulağı"
        "test_pilotu" -> "Yetenek: Test Pilotu"
        "boya_olcer" -> "Ekipman: Boya Ölçer"
        "obd_cihazi" -> "Ekipman: OBD Cihazı"
        "pro_lift" -> "Ekipman: Profesyonel Lift"
        "galeri_ruhsati" -> "Ekipman: Galeri Ruhsatı"
        else -> check.requirementId
    }

    fun packageFee(car: CarInstance, pkg: ProInspectionPackage, activeEvent: MarketEvent?): Long {
        val mult = (activeEvent?.inspectionFeeMultiplier ?: 1.0) * pkg.priceMultiplier
        return ((car.inspectionFee * mult) / 500.0).roundToLong().coerceAtLeast(4L) * 500L
    }

    fun confidencePercent(car: CarInstance): Int {
        if (car.inspected && car.proPackage == null && car.checksDone.isEmpty()) return 100
        val fromChecks = car.checksDone.sumOf { it.confidenceGain }
        val fromInsights = car.insightPoints.coerceIn(0, 15)
        val pkgFloor = car.proPackage?.confidenceFloor ?: 0
        val base = maxOf(fromChecks + fromInsights, pkgFloor + fromInsights / 2)
        return base.coerceIn(0, 100)
    }

    fun estimateValueRange(
        car: CarInstance,
        season: Season,
        activeEvent: MarketEvent?
    ): ValueEstimateRange {
        val conf = confidencePercent(car)
        val c = conf / 100.0
        val disclosedFair = EconomyEngine.calculateFairMarketValue(car, season, activeEvent, useDisclosedOnly = true)
        val trueFair = EconomyEngine.calculateFairMarketValue(car, season, activeEvent, useDisclosedOnly = false)
        val center = ((disclosedFair * (1.0 - c) + trueFair * c) / 1_000.0).roundToLong() * 1_000L
        val halfSpread = (0.24 * (1.0 - c) + 0.025).coerceIn(0.025, 0.28)
        val minV = ((center * (1.0 - halfSpread)) / 1_000.0).roundToLong().coerceAtLeast(75L) * 1_000L
        val maxV = ((center * (1.0 + halfSpread)) / 1_000.0).roundToLong().coerceAtLeast(minV / 1_000L) * 1_000L
        return ValueEstimateRange(minV, maxV, center, conf)
    }

    fun dealScorePercent(
        askingPrice: Long,
        car: CarInstance,
        season: Season,
        activeEvent: MarketEvent?
    ): Int {
        val fair = EconomyEngine.calculateFairMarketValue(car, season, activeEvent, useDisclosedOnly = !car.inspected)
        if (fair <= 0L) return 0
        return (((fair - askingPrice).toDouble() / fair.toDouble()) * 100.0).roundToInt()
    }

    fun zoneDetail(car: CarInstance, zone: PartZone): ZoneDetailInfo {
        val verified = isZoneVerified(car, zone)
        val cond = if (verified) {
            car.actualParts[zone] ?: PartCondition.ORIJINAL
        } else {
            car.disclosedParts[zone] ?: PartCondition.ORIJINAL
        }
        val seed = abs((car.uid + zone.name).hashCode())
        val micron = when (zone) {
            PartZone.MOTOR, PartZone.SANZIMAN, PartZone.SASE -> if (cond == PartCondition.ORIJINAL) "Sağlam" else cond.label
            else -> when (cond) {
                PartCondition.ORIJINAL -> "${105 + seed % 22} µm"
                PartCondition.LOKAL_BOYALI -> "${175 + seed % 30} µm"
                PartCondition.BOYALI -> "${235 + seed % 55} µm"
                PartCondition.DEGISEN -> "${125 + seed % 18} µm (Sök-Tak)"
                PartCondition.ISLEMLI -> "${410 + seed % 90} µm (Macun)"
            }
        }
        val zoneWeight = when (zone) {
            PartZone.SASE, PartZone.MOTOR, PartZone.SANZIMAN -> 1.25
            PartZone.TAVAN -> 1.15
            else -> 0.70
        }
        val impact = -(cond.valuePenalty * zoneWeight * 100.0).roundToInt()
        return ZoneDetailInfo(zone, cond, micron, impact, verified)
    }

    fun isZoneVerified(car: CarInstance, zone: PartZone): Boolean {
        if (car.inspected || car.proPackage == ProInspectionPackage.TAM || car.proPackage == ProInspectionPackage.PREMIUM) {
            return true
        }
        return when (zone) {
            in ClaimEngine.outerZones -> InspectionCheck.BOYA_OLCER in car.checksDone ||
                car.proPackage == ProInspectionPackage.TEMEL ||
                InspectionCheck.GOZ in car.checksDone
            PartZone.MOTOR -> InspectionCheck.MOTOR_DINLE in car.checksDone
            PartZone.SANZIMAN -> InspectionCheck.TEST_SURUSU in car.checksDone
            PartZone.SASE -> InspectionCheck.LIFT in car.checksDone
            else -> false
        }
    }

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
                val kmTampered = car.hiddenFlaws.contains(HiddenFlawType.KM_DUSURULMUS)
                findings.add(
                    if (kmTampered) "OBD uyarısı: KM düşürülmüş! Gerçek: ${car.actualKm} km."
                    else "OBD temiz: KM orijinal (${car.actualKm} km)."
                )
            }
            InspectionCheck.TEST_SURUSU -> {
                val gear = car.actualParts[PartZone.SANZIMAN] ?: PartCondition.ORIJINAL
                updatedParts[PartZone.SANZIMAN] = gear
                verifiedTopics.add(ClaimTopic.MOTOR)
                findings.add(
                    if (car.hiddenFlaws.contains(HiddenFlawType.SANZIMAN_ARIZASI) || gear != PartCondition.ORIJINAL) {
                        "Sürüşte şanzıman geçiş sorunu tespit edildi!"
                    } else "Test sürüşü dengeli, şanzıman ve frenler sağlıklı."
                )
            }
            InspectionCheck.LIFT -> {
                val chassis = car.actualParts[PartZone.SASE] ?: PartCondition.ORIJINAL
                updatedParts[PartZone.SASE] = chassis
                verifiedTopics.add(ClaimTopic.BOYA_KAPORTA)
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
                findings.add("Resmî sorgu tamam: Tramer ve araç geçmişi açıldı.")
            }
        }
        if (hasHikayeAvcisi && car.storyTags.isNotEmpty()) {
            revealedStories.add(car.storyTags.first())
        }

        val eval = ClaimEngine.evaluateClaims(listing.claims, verifiedTopics)
        val nextCar = car.copy(
            disclosedKm = disclosedKm,
            disclosedTramer = disclosedTramer,
            disclosedParts = updatedParts,
            revealedStories = revealedStories.toList(),
            checksDone = car.checksDone + check,
            inspected = car.inspected || (verifiedTopics.size >= 4)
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
        val fee = packageFee(car, pkg, activeEvent)
        val sellerPays = ClaimEngine.sellerPaysProInspection(pkg, listing.claims)
        val coveredTopics = ClaimEngine.topicsCoveredByPackage(pkg)
        val eval = ClaimEngine.evaluateClaims(listing.claims, coveredTopics)

        val updatedParts = car.disclosedParts.toMutableMap()
        when (pkg) {
            ProInspectionPackage.TEMEL -> {
                ClaimEngine.outerZones.forEach { z -> updatedParts[z] = car.actualParts[z] ?: PartCondition.ORIJINAL }
            }
            ProInspectionPackage.TAM, ProInspectionPackage.PREMIUM -> {
                updatedParts.putAll(car.actualParts)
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
            proPackage = pkg,
            inspected = pkg != ProInspectionPackage.TEMEL || car.inspected
        )
        val nextListing = listing.copy(
            car = nextCar,
            claims = eval.updatedClaims,
            proLieBonus = listing.proLieBonus || sellerPays
        )
        val totalLies = eval.updatedClaims.count { it.status == com.otopatronu.data.ClaimStatus.LIE }
        val summary = if (sellerPays) {
            "Sözünü Tutma Kuralı! Satıcının beyanı yalan çıktı — ${pkg.label} ücretini satıcı ödedi ve pazarlık kozu açıldı!"
        } else {
            "${pkg.label} tamamlandı. Güven %${confidencePercent(nextCar)} seviyesine yükseldi."
        }
        return ProInspectionResult(
            updatedListing = nextListing,
            playerPaidFee = if (sellerPays) 0L else fee,
            sellerPaidByLieRule = sellerPays,
            caughtLieCount = totalLies,
            summary = summary
        )
    }
}
