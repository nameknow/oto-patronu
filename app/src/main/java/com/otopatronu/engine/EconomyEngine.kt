package com.otopatronu.engine

import com.otopatronu.data.CarCatalog
import com.otopatronu.data.CarInstance
import com.otopatronu.data.CarModType
import com.otopatronu.data.CareerTier
import com.otopatronu.data.FuelType
import com.otopatronu.data.HiddenFlawType
import com.otopatronu.data.MarketEvent
import com.otopatronu.data.PartCondition
import com.otopatronu.data.PartZone
import com.otopatronu.data.Season
import com.otopatronu.data.VehicleSegment
import kotlin.math.roundToLong
import kotlin.random.Random

data class ModQuote(
    val mod: CarModType,
    val cost: Long,
    val estimatedValueDelta: Long,
    val available: Boolean,
    val warning: String? = null
)

object EconomyEngine {
    const val DAYS_PER_SEASON = 15
    const val MIN_CAR_VALUE = 75_000L
    const val MAX_CAR_VALUE = 25_000_000L
    const val REFERENCE_YEAR = 2026

    private val eventTemplates: List<MarketEvent> = listOf(
        MarketEvent("ev_01", "Merkez Faiz Artışı", "Taşıt kredisi pahalandı; lüks araç talebi daraldı.", mapOf(VehicleSegment.SPOR_LUKS to 0.90, VehicleSegment.EKONOMI to 1.06), buyerDemandMultiplier = 0.88),
        MarketEvent("ev_02", "Kredi Faiz İndirimi", "Galeri kredileri hızlandı, sedan ve SUV hareketlendi.", mapOf(VehicleSegment.AILE_SEDAN to 1.08, VehicleSegment.SUV to 1.09), buyerDemandMultiplier = 1.18),
        MarketEvent("ev_03", "ÖTV Matrah Güncellemesi", "Giriş segmenti yeni fiyat bandına oturdu.", mapOf(VehicleSegment.EKONOMI to 1.10, VehicleSegment.AILE_SEDAN to 1.07)),
        MarketEvent("ev_04", "Akaryakıt Zammı", "Benzin fiyatı arttı; dizel, LPG ve hibrit öne çıktı.", fuelMultipliers = mapOf(FuelType.LPG to 1.09, FuelType.HIBRIT to 1.10, FuelType.ELEKTRIK to 1.12, FuelType.BENZIN to 0.94)),
        MarketEvent("ev_05", "Şarj Ağı Yatırımı", "Yeni hızlı şarj istasyonları elektrikli araçları yükseltti.", fuelMultipliers = mapOf(FuelType.ELEKTRIK to 1.14, FuelType.HIBRIT to 1.05)),
        MarketEvent("ev_06", "Kış Lastiği Zorunluluğu", "Soğuk hava SUV ve dizel talebini yukarı taşıdı.", mapOf(VehicleSegment.SUV to 1.10), mapOf(FuelType.DIZEL to 1.06)),
        MarketEvent("ev_07", "Tatil Sezonu Başladı", "Uzun yol öncesi aile sedan ve SUV fiyatları arttı.", mapOf(VehicleSegment.SUV to 1.11, VehicleSegment.AILE_SEDAN to 1.07), buyerDemandMultiplier = 1.12),
        MarketEvent("ev_08", "Yerel Oto Fuarı", "Şehirde yüksek ziyaretçi akını var, alıcı teklifleri arttı.", mapOf(VehicleSegment.SPOR_LUKS to 1.09, VehicleSegment.KLASIK to 1.08), buyerDemandMultiplier = 1.22),
        MarketEvent("ev_09", "Yedek Parça İndirimi", "İthal parça gümrüğü gevşedi, sanayi işçiliği ucuzladı.", workshopCostMultiplier = 0.78),
        MarketEvent("ev_10", "Usta İşçilik Zammı", "Sanayi sitelerinde bakım ve boya maliyetleri arttı.", workshopCostMultiplier = 1.22),
        MarketEvent("ev_11", "Ekspertiz Kampanyası", "Yerel ekspertiz merkezleri %30 indirim başlattı.", inspectionFeeMultiplier = 0.70),
        MarketEvent("ev_12", "Klasik Otomobil Rallisi", "Koleksiyoner ilgisi klasik araç fiyatlarını yukarı çekti.", mapOf(VehicleSegment.KLASIK to 1.18)),
        MarketEvent("ev_13", "KOBİ Teşvik Paketi", "Esnafa düşük faiz desteği hafif ticariyi hareketlendirdi.", mapOf(VehicleSegment.HAFIF_TICARI to 1.14)),
        MarketEvent("ev_14", "Turizm Filo Alımı", "Kiralama şirketleri ekonomi ve sedan toplamaya başladı.", mapOf(VehicleSegment.EKONOMI to 1.09, VehicleSegment.AILE_SEDAN to 1.08), buyerDemandMultiplier = 1.15),
        MarketEvent("ev_15", "İkinci El Durgunluğu", "Alıcılar beklemeye geçti, pazarlık marjları açıldı.", buyerDemandMultiplier = 0.84),
        MarketEvent("ev_16", "İthalat Kotası Daralması", "Sıfır araç tedariği yavaşladı, lüks ikinci el değerlendi.", mapOf(VehicleSegment.SPOR_LUKS to 1.13, VehicleSegment.SUV to 1.06)),
        MarketEvent("ev_17", "E-Ticaret Kargo Patlaması", "Panelvan ve hafif ticariye yoğun talep oluştu.", mapOf(VehicleSegment.HAFIF_TICARI to 1.16)),
        MarketEvent("ev_18", "Bölgesel Yağış ve Kar", "Yüksek şasi SUV araçlara ilgi tırmandı.", mapOf(VehicleSegment.SUV to 1.12, VehicleSegment.SPOR_LUKS to 0.92)),
        MarketEvent("ev_19", "Kısa Mesafe Şehir Akımı", "Park kolaylığı nedeniyle hatchback fiyatlandı.", mapOf(VehicleSegment.EKONOMI to 1.11)),
        MarketEvent("ev_20", "Emisyon Denetimleri", "Eski dizel modellerde hafif fiyat baskısı oluştu.", fuelMultipliers = mapOf(FuelType.DIZEL to 0.94, FuelType.HIBRIT to 1.08, FuelType.ELEKTRIK to 1.09)),
        MarketEvent("ev_21", "Kur Oynaklığı", "Dövizdeki hareket ithal lüks araç fiyatlarını yükseltti.", mapOf(VehicleSegment.SPOR_LUKS to 1.11, VehicleSegment.KLASIK to 1.07), workshopCostMultiplier = 1.12),
        MarketEvent("ev_22", "Okullar Açıldı", "Aileler ekonomik sedan modellerine yöneldi.", mapOf(VehicleSegment.AILE_SEDAN to 1.10, VehicleSegment.EKONOMI to 1.05)),
        MarketEvent("ev_23", "Yaz Akşamları Buluşması", "Spor ve coupe modeller vitrinlerde hızlı satılıyor.", mapOf(VehicleSegment.SPOR_LUKS to 1.14), buyerDemandMultiplier = 1.10),
        MarketEvent("ev_24", "LPG Fiyat Avantajı", "Benzin/LPG makası açıldı, tasarruflu modeller revaçta.", fuelMultipliers = mapOf(FuelType.LPG to 1.11, FuelType.BENZIN to 0.95)),
        MarketEvent("ev_25", "Garanti ve Güven Talebi", "Alıcılar sertifikalı araçlara daha sıcak bakıyor.", inspectionFeeMultiplier = 0.85, buyerDemandMultiplier = 1.06),
        MarketEvent("ev_26", "Banka Kredi Sınırı", "Yüksek tutarlı araçlara kredi limiti daraldı.", mapOf(VehicleSegment.SPOR_LUKS to 0.89, VehicleSegment.SUV to 0.94, VehicleSegment.EKONOMI to 1.07)),
        MarketEvent("ev_27", "İnşaat Sezonu Canlandı", "Pikap ve hafif ticari satışları hızlandı.", mapOf(VehicleSegment.HAFIF_TICARI to 1.13)),
        MarketEvent("ev_28", "Koleksiyon Müzayedesi", "Orijinal klasik araçlar prim yapmaya başladı.", mapOf(VehicleSegment.KLASIK to 1.15)),
        MarketEvent("ev_29", "Ağır Bakım Kampanyası", "Sanayi sitelerinde motor revizyonu indirime girdi.", workshopCostMultiplier = 0.82),
        MarketEvent("ev_30", "Bayram Öncesi Hareket", "Tüm segmentlerde acil alıcı trafiği yükseldi.", buyerDemandMultiplier = 1.25),
        MarketEvent("ev_31", "Hibrit Vergi Avantajı", "Hibrit modeller ikinci elde hızla değer kazandı.", fuelMultipliers = mapOf(FuelType.HIBRIT to 1.13)),
        MarketEvent("ev_32", "Sessiz Piyasa Haftası", "Fiyatlar dengede, doğru ekspertiz kârı belirliyor.", buyerDemandMultiplier = 1.00)
    )

    val allEvents: List<MarketEvent> get() = eventTemplates

    fun seasonForDay(day: Int): Season {
        val index = ((day - 1).coerceAtLeast(0) / DAYS_PER_SEASON) % 4
        return Season.entries[index]
    }

    fun pickNextEvent(rng: Random, currentDay: Int, excludeId: String? = null): MarketEvent {
        val pool = eventTemplates.filter { it.id != excludeId }
        val base = pool[rng.nextInt(pool.size)]
        val duration = 4 + rng.nextInt(4)
        return base.copy(startedDay = currentDay, durationDays = duration)
    }

    fun seasonMultiplier(segment: VehicleSegment, fuel: FuelType, season: Season): Double {
        val segFactor = when (season) {
            Season.ILKBAHAR -> when (segment) {
                VehicleSegment.AILE_SEDAN -> 1.04
                VehicleSegment.EKONOMI -> 1.03
                else -> 1.00
            }
            Season.YAZ -> when (segment) {
                VehicleSegment.SPOR_LUKS -> 1.10
                VehicleSegment.SUV -> 1.07
                VehicleSegment.KLASIK -> 1.05
                VehicleSegment.HAFIF_TICARI -> 0.98
                else -> 1.00
            }
            Season.SONBAHAR -> when (segment) {
                VehicleSegment.HAFIF_TICARI -> 1.06
                VehicleSegment.AILE_SEDAN -> 1.04
                VehicleSegment.SPOR_LUKS -> 0.95
                else -> 1.00
            }
            Season.KIS -> when (segment) {
                VehicleSegment.SUV -> 1.09
                VehicleSegment.EKONOMI -> 1.05
                VehicleSegment.SPOR_LUKS -> 0.90
                VehicleSegment.KLASIK -> 0.93
                else -> 1.00
            }
        }
        val fuelFactor = when {
            season == Season.KIS && (fuel == FuelType.DIZEL || fuel == FuelType.LPG) -> 1.04
            season == Season.YAZ && fuel == FuelType.BENZIN -> 1.02
            else -> 1.00
        }
        return segFactor * fuelFactor
    }

    fun calculateFairMarketValue(
        car: CarInstance,
        season: Season,
        activeEvent: MarketEvent?,
        useDisclosedOnly: Boolean = false
    ): Long {
        val basePrice = CarCatalog.byId(car.specId)?.basePrice ?: 450_000L
        val age = (REFERENCE_YEAR - car.year).coerceIn(0, 55)
        val ageFactor = if (car.segment == VehicleSegment.KLASIK) {
            val nostalgiaBonus = ((age - 24).coerceAtLeast(0) * 0.015).coerceAtMost(0.40)
            (0.92 + nostalgiaBonus)
        } else {
            (1.0 - age * 0.032).coerceAtLeast(0.48)
        }

        val km = if (useDisclosedOnly) car.disclosedKm else car.actualKm
        val kmFactor = when {
            km < 50_000 -> 1.06
            km < 100_000 -> 1.02
            km < 160_000 -> 0.97
            km < 220_000 -> 0.90
            km < 300_000 -> 0.82
            else -> 0.74
        }

        val parts = if (useDisclosedOnly) car.disclosedParts else car.actualParts
        var partPenalty = 0.0
        parts.forEach { (zone, cond) ->
            val zoneWeight = when (zone) {
                PartZone.SASE, PartZone.MOTOR, PartZone.SANZIMAN -> 1.25
                PartZone.TAVAN -> 1.15
                else -> 0.70
            }
            partPenalty += cond.valuePenalty * zoneWeight
        }
        val bodyFactor = (1.0 - partPenalty.coerceAtMost(0.48))

        val tramer = if (useDisclosedOnly) car.disclosedTramer else car.actualTramer
        val tramerRatio = (tramer.toDouble() / basePrice.toDouble()).coerceIn(0.0, 0.35)
        val tramerFactor = (1.0 - tramerRatio * 0.72)

        val careFactor = 0.92 + (car.cleaningLevel / 100.0) * 0.06 + (car.mechanicalLevel / 100.0) * 0.08
        val certFactor = if (car.hasCertificate) 1.045 else 1.0

        val modFactor = if (car.hasSportPackage) {
            when (car.segment) {
                VehicleSegment.SPOR_LUKS -> 1.12
                VehicleSegment.EKONOMI -> if (car.year >= 2018) 1.07 else 1.01
                VehicleSegment.SUV -> 1.02
                VehicleSegment.HAFIF_TICARI -> 0.96
                VehicleSegment.AILE_SEDAN -> 0.93
                VehicleSegment.KLASIK -> 0.84
            }
        } else {
            1.0
        }

        val seasonMult = seasonMultiplier(car.segment, car.fuel, season)
        val eventSegMult = activeEvent?.segmentMultipliers?.get(car.segment) ?: 1.0
        val eventFuelMult = activeEvent?.fuelMultipliers?.get(car.fuel) ?: 1.0
        val storyMult = CarStoryEngine.valueMultiplier(
            if (useDisclosedOnly) car.revealedStories else car.storyTags
        )

        val raw = basePrice * ageFactor * kmFactor * bodyFactor * tramerFactor *
            careFactor * certFactor * modFactor * seasonMult * eventSegMult * eventFuelMult * storyMult

        if (raw.isNaN() || raw.isInfinite()) return MIN_CAR_VALUE
        val rounded = (raw / 1_000.0).roundToLong() * 1_000L
        return rounded.coerceIn(MIN_CAR_VALUE, MAX_CAR_VALUE)
    }

    fun calculateModQuote(
        car: CarInstance,
        mod: CarModType,
        tier: CareerTier,
        season: Season,
        activeEvent: MarketEvent?
    ): ModQuote {
        val base = (CarCatalog.byId(car.specId)?.basePrice ?: 450_000L).toDouble()
        val discount = (1.0 - tier.workshopDiscount) * (activeEvent?.workshopCostMultiplier ?: 1.0)
        val currentVal = calculateFairMarketValue(car, season, activeEvent)

        val (rawCost, available, previewCar, warning) = when (mod) {
            CarModType.DETAYLI_TEMIZLIK -> Quad(
                (base * 0.014).coerceIn(4_500.0, 28_000.0),
                car.cleaningLevel < 98,
                car.copy(cleaningLevel = 100),
                null
            )
            CarModType.GOCUK_DUZELTME -> {
                val hasMinorBody = car.actualParts.any {
                    it.value == PartCondition.LOKAL_BOYALI && it.key !in setOf(PartZone.SASE, PartZone.MOTOR, PartZone.SANZIMAN)
                }
                val updated = car.actualParts.mapValues { (z, c) ->
                    if (c == PartCondition.LOKAL_BOYALI && z !in setOf(PartZone.SASE, PartZone.MOTOR, PartZone.SANZIMAN)) PartCondition.ORIJINAL else c
                }
                Quad((base * 0.025).coerceIn(8_000.0, 42_000.0), hasMinorBody, car.copy(actualParts = updated, disclosedParts = updated), null)
            }
            CarModType.BOYA_KAPORTA -> {
                val bodyBad = car.actualParts.any {
                    it.value in setOf(PartCondition.BOYALI, PartCondition.DEGISEN) && it.key !in setOf(PartZone.SASE, PartZone.MOTOR, PartZone.SANZIMAN)
                }
                val updated = car.actualParts.mapValues { (z, c) ->
                    if (z !in setOf(PartZone.SASE, PartZone.MOTOR, PartZone.SANZIMAN) && c in setOf(PartCondition.BOYALI, PartCondition.DEGISEN)) {
                        PartCondition.LOKAL_BOYALI
                    } else c
                }
                Quad((base * 0.055).coerceIn(18_000.0, 95_000.0), bodyBad, car.copy(actualParts = updated, disclosedParts = updated), "Kaporta yenileme izi değer kaybını kısmen azaltır.")
            }
            CarModType.MOTOR_REVIZYON -> {
                val needsMech = car.mechanicalLevel < 92 ||
                    car.hiddenFlaws.contains(HiddenFlawType.SANZIMAN_ARIZASI) ||
                    car.actualParts[PartZone.MOTOR] != PartCondition.ORIJINAL ||
                    car.actualParts[PartZone.SANZIMAN] != PartCondition.ORIJINAL
                val updatedParts = car.actualParts.toMutableMap().apply {
                    put(PartZone.MOTOR, PartCondition.ORIJINAL)
                    put(PartZone.SANZIMAN, PartCondition.ORIJINAL)
                }
                val cleanedFlaws = car.hiddenFlaws.filterNot { it == HiddenFlawType.SANZIMAN_ARIZASI }
                Quad(
                    (base * 0.075).coerceIn(24_000.0, 140_000.0),
                    needsMech,
                    car.copy(mechanicalLevel = 98, actualParts = updatedParts, disclosedParts = updatedParts, hiddenFlaws = cleanedFlaws),
                    null
                )
            }
            CarModType.EKSPERTIZ_SERTIFIKA -> Quad(
                (car.inspectionFee * 1.15).coerceIn(6_000.0, 22_000.0),
                !car.hasCertificate,
                car.copy(hasCertificate = true, inspected = true),
                null
            )
            CarModType.SPOR_PAKET -> {
                val warn = when (car.segment) {
                    VehicleSegment.KLASIK -> "Orijinallik bozulur: Klasik araçta değer DÜŞER."
                    VehicleSegment.AILE_SEDAN -> "Aile segmentinde modifiye ikinci el değerini düşürür."
                    VehicleSegment.HAFIF_TICARI -> "Ticari araçta spor paket alıcıyı uzaklaştırır."
                    VehicleSegment.EKONOMI -> if (car.year < 2018) "Eski modelde getiri sınırlı kalır." else null
                    else -> null
                }
                Quad((base * 0.045).coerceIn(16_000.0, 110_000.0), !car.hasSportPackage, car.copy(hasSportPackage = true), warn)
            }
        }

        val finalCost = ((rawCost * discount) / 500.0).roundToLong().coerceAtLeast(5L) * 500L
        val projected = calculateFairMarketValue(previewCar, season, activeEvent)
        return ModQuote(mod, finalCost, projected - currentVal, available, warning)
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
