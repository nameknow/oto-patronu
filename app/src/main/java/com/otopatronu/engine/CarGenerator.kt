package com.otopatronu.engine

import com.otopatronu.data.AcquisitionChannel
import com.otopatronu.data.BuyerOffer
import com.otopatronu.data.CarCatalog
import com.otopatronu.data.CarInstance
import com.otopatronu.data.CarSpec
import com.otopatronu.data.CareerTier
import com.otopatronu.data.DialogueBank
import com.otopatronu.data.HiddenFlawType
import com.otopatronu.data.MarketEvent
import com.otopatronu.data.MarketListing
import com.otopatronu.data.PartCondition
import com.otopatronu.data.PartZone
import com.otopatronu.data.Season
import com.otopatronu.data.SellerArchetype
import com.otopatronu.data.VehicleSegment
import com.otopatronu.data.VipOrder
import kotlin.math.roundToLong
import kotlin.random.Random

object CarGenerator {
    private val sellerNames = listOf(
        "Ahmet Yılmaz", "Mehmet Demir", "Murat Kaya", "Emre Şahin", "Serkan Aydın",
        "Burak Çelik", "Mustafa Arslan", "Halil Özdemir", "Cem Doğan", "Kerem Koç",
        "Sinan Kılıç", "Volkan Aksoy", "Tolga Öztürk", "Oğuz Yıldız", "Tarık Güneş",
        "Hüseyin Kara", "Ömer Faruk", "Uğur Yalçın", "Bülent Korkut", "Erdem Tunç",
        "Kadir Şimşek", "Zafer Çetin", "İsmail Acar", "Recep Taş", "Metin Polat",
        "Gürkan Eren", "Niyazi Usta", "Selçuk Baysal", "Tuncay Işık", "Fikret Soylu"
    )
    private val buyerNames = listOf(
        "Deniz Korkmaz", "Selim Karaca", "Onur Yavuz", "Gökhan Erdem", "Barış Tekin",
        "Eren Polat", "Yusuf Aslan", "Fatih Bulut", "Alper Kurt", "Caner Şen",
        "Merve Akın", "Zeynep Çınar", "Elif Doğan", "Ayşe Yıldırım", "Berkay Öz",
        "Hakan Turan", "Seda Koçak", "Cihan Gür", "İlker Bal", "Mert Can"
    )
    private val vipClients = listOf(
        "Kıyı İnşaat A.Ş.", "Nişantaşı Koleksiyoner", "Yıldız Lojistik Ltd.",
        "Boğaz Holding Filo", "Ege Mimarlık Ofisi", "Kuzey Sağlık Grubu",
        "Anadolu Enerji A.Ş.", "Düzce Oto Filo", "Pera Yatırım Danışmanlık",
        "Marmara Turizm Taşımacılık", "Bosphorus Tech", "Toros Savunma Sanayi"
    )

    fun generateCar(
        spec: CarSpec,
        channel: AcquisitionChannel,
        day: Int,
        season: Season,
        activeEvent: MarketEvent?,
        idProvider: () -> String,
        rng: Random
    ): CarInstance {
        val yearSpan = (spec.maxYear - spec.minYear).coerceAtLeast(1)
        val year = spec.minYear + rng.nextInt(yearSpan + 1)
        val age = (EconomyEngine.REFERENCE_YEAR - year).coerceAtLeast(1)
        val (colorName, colorHex) = CarCatalog.paintPalette[rng.nextInt(CarCatalog.paintPalette.size)]

        val baseKmPerYear = if (spec.segment == VehicleSegment.KLASIK) 5_500 else 15_000
        val actualKm = ((age * baseKmPerYear) + rng.nextInt(-8_000, 38_000)).coerceIn(8_000, 390_000)

        val actualParts = mutableMapOf<PartZone, PartCondition>()
        val flawChance = when (channel) {
            AcquisitionChannel.ICRA_BANKA -> 0.68
            AcquisitionChannel.ACIL_NAKIT -> 0.44
            AcquisitionChannel.IHALE -> 0.36
            AcquisitionChannel.OTO_PAZARI -> 0.32
            AcquisitionChannel.KONSINYE -> 0.20
        }

        PartZone.entries.forEach { zone ->
            val roll = rng.nextDouble()
            val cond = when {
                zone == PartZone.SASE -> if (roll < flawChance * 0.28) PartCondition.ISLEMLI else PartCondition.ORIJINAL
                zone == PartZone.MOTOR || zone == PartZone.SANZIMAN -> when {
                    roll < flawChance * 0.22 -> PartCondition.ISLEMLI
                    roll < flawChance * 0.42 -> PartCondition.DEGISEN
                    else -> PartCondition.ORIJINAL
                }
                zone == PartZone.TAVAN -> if (roll < flawChance * 0.25) PartCondition.BOYALI else PartCondition.ORIJINAL
                roll < flawChance * 0.16 -> PartCondition.DEGISEN
                roll < flawChance * 0.42 -> PartCondition.BOYALI
                roll < flawChance * 0.68 -> PartCondition.LOKAL_BOYALI
                else -> PartCondition.ORIJINAL
            }
            actualParts[zone] = cond
        }

        val hiddenFlaws = mutableListOf<HiddenFlawType>()
        if (actualParts[PartZone.SASE] == PartCondition.ISLEMLI) {
            hiddenFlaws.add(HiddenFlawType.SASE_ISLEMLI)
        }
        if (actualParts[PartZone.SANZIMAN] == PartCondition.ISLEMLI) {
            hiddenFlaws.add(HiddenFlawType.SANZIMAN_ARIZASI)
        }
        if (rng.nextDouble() < flawChance * 0.42 && actualKm > 90_000) {
            hiddenFlaws.add(HiddenFlawType.KM_DUSURULMUS)
        }
        if (rng.nextDouble() < flawChance * 0.48) {
            hiddenFlaws.add(HiddenFlawType.YUKSEK_TRAMER)
        }

        val baseTramer = actualParts.entries.sumOf { (zone, cond) ->
            when (cond) {
                PartCondition.ORIJINAL -> 0L
                PartCondition.LOKAL_BOYALI -> 4_500L
                PartCondition.BOYALI -> 11_000L
                PartCondition.DEGISEN -> if (zone == PartZone.MOTOR) 45_000L else 24_000L
                PartCondition.ISLEMLI -> 48_000L
            }
        }
        val actualTramer = if (hiddenFlaws.contains(HiddenFlawType.YUKSEK_TRAMER)) {
            (baseTramer + 45_000L + rng.nextInt(70_000)).coerceAtMost(spec.basePrice / 2)
        } else {
            baseTramer
        }

        val disclosedKm = if (hiddenFlaws.contains(HiddenFlawType.KM_DUSURULMUS)) {
            (actualKm - (45_000 + rng.nextInt(55_000))).coerceAtLeast(18_000)
        } else {
            actualKm
        }
        val disclosedTramer = if (hiddenFlaws.contains(HiddenFlawType.YUKSEK_TRAMER)) {
            (actualTramer * 0.25).roundToLong()
        } else {
            actualTramer
        }

        val disclosedParts = actualParts.toMutableMap()
        if (hiddenFlaws.contains(HiddenFlawType.SASE_ISLEMLI)) disclosedParts[PartZone.SASE] = PartCondition.ORIJINAL
        if (hiddenFlaws.contains(HiddenFlawType.SANZIMAN_ARIZASI)) disclosedParts[PartZone.SANZIMAN] = PartCondition.ORIJINAL
        if (hiddenFlaws.isNotEmpty()) {
            disclosedParts.entries.firstOrNull { it.value == PartCondition.DEGISEN }?.let {
                disclosedParts[it.key] = PartCondition.LOKAL_BOYALI
            }
        }

        val feeMult = activeEvent?.inspectionFeeMultiplier ?: 1.0
        val inspectionFee = (((spec.basePrice * 0.011).coerceIn(5_500.0, 22_000.0) * feeMult) / 500.0)
            .roundToLong() * 500L

        return CarInstance(
            uid = idProvider(),
            specId = spec.id,
            brand = spec.brand,
            model = spec.model,
            segment = spec.segment,
            year = year,
            fuel = spec.fuel,
            transmission = spec.transmission,
            engineDesc = spec.engineDesc,
            colorHex = colorHex,
            colorName = colorName,
            disclosedKm = disclosedKm,
            actualKm = actualKm,
            disclosedTramer = disclosedTramer,
            actualTramer = actualTramer,
            disclosedParts = disclosedParts,
            actualParts = actualParts,
            hiddenFlaws = hiddenFlaws,
            inspected = false,
            canInspect = channel != AcquisitionChannel.ICRA_BANKA,
            inspectionFee = inspectionFee,
            cleaningLevel = 38 + rng.nextInt(45),
            mechanicalLevel = if (hiddenFlaws.contains(HiddenFlawType.SANZIMAN_ARIZASI)) 35 + rng.nextInt(25) else 58 + rng.nextInt(34),
            channel = channel,
            acquiredDay = day
        )
    }

    fun inspectCar(car: CarInstance): CarInstance = car.copy(
        inspected = true,
        disclosedKm = car.actualKm,
        disclosedTramer = car.actualTramer,
        disclosedParts = car.actualParts,
        revealedFlaws = car.hiddenFlaws.distinct(),
        revealedStories = car.storyTags.distinct()
    )

    fun generateDailyListings(
        tier: CareerTier,
        day: Int,
        season: Season,
        activeEvent: MarketEvent?,
        idProvider: () -> String,
        rng: Random
    ): List<MarketListing> {
        val pool = CarCatalog.forTier(tier).ifEmpty { CarCatalog.allSpecs }
        val result = mutableListOf<MarketListing>()

        val bazaarCount = 7 + rng.nextInt(4) // 7..10
        repeat(bazaarCount) {
            val spec = pool[rng.nextInt(pool.size)]
            val car = generateCar(spec, AcquisitionChannel.OTO_PAZARI, day, season, activeEvent, idProvider, rng)
            val fair = EconomyEngine.calculateFairMarketValue(car, season, activeEvent, useDisclosedOnly = true)
            val factor = 0.89 + rng.nextDouble() * 0.17
            val asking = ((fair * factor) / 1_000.0).roundToLong().coerceAtLeast(80L) * 1_000L
            val archetype = SellerArchetype.entries[rng.nextInt(SellerArchetype.entries.size)]
            result.add(
                MarketListing(
                    id = idProvider(),
                    car = car,
                    askingPrice = asking,
                    sellerName = sellerNames[rng.nextInt(sellerNames.size)],
                    archetype = archetype,
                    expiresOnDay = day + 1,
                    note = DialogueBank.listingNote(archetype, car, rng)
                )
            )
        }

        val icraCount = 1 + rng.nextInt(2)
        repeat(icraCount) {
            val spec = pool[rng.nextInt(pool.size)]
            val car = generateCar(spec, AcquisitionChannel.ICRA_BANKA, day, season, activeEvent, idProvider, rng)
            val fair = EconomyEngine.calculateFairMarketValue(car, season, activeEvent, useDisclosedOnly = true)
            val discount = 0.65 + rng.nextDouble() * 0.15
            val asking = ((fair * discount) / 1_000.0).roundToLong().coerceAtLeast(75L) * 1_000L
            result.add(
                MarketListing(
                    id = idProvider(),
                    car = car,
                    askingPrice = asking,
                    sellerName = "Banka İcra Satış Birimi",
                    archetype = SellerArchetype.FILO_YONETICISI,
                    expiresOnDay = day + 1,
                    note = "Ekspertiz izni yok. Kapalı dosya, olduğu gibi teslim."
                )
            )
        }

        val urgentCount = 1 + rng.nextInt(2)
        repeat(urgentCount) {
            val spec = pool[rng.nextInt(pool.size)]
            val car = generateCar(spec, AcquisitionChannel.ACIL_NAKIT, day, season, activeEvent, idProvider, rng)
            val fair = EconomyEngine.calculateFairMarketValue(car, season, activeEvent, useDisclosedOnly = true)
            val discount = 0.78 + rng.nextDouble() * 0.10
            val asking = ((fair * discount) / 1_000.0).roundToLong().coerceAtLeast(75L) * 1_000L
            result.add(
                MarketListing(
                    id = idProvider(),
                    car = car,
                    askingPrice = asking,
                    sellerName = sellerNames[rng.nextInt(sellerNames.size)],
                    archetype = SellerArchetype.ACILCI,
                    expiresOnDay = day,
                    note = DialogueBank.listingNote(SellerArchetype.ACILCI, car, rng)
                )
            )
        }
        return result.mapIndexed { idx, listing ->
            ListingFactory.enrich(listing, isNew = idx < 3)
        }
    }

    fun pickSellerName(rng: Random): String = sellerNames[rng.nextInt(sellerNames.size)]

    fun pickBuyerName(rng: Random): String = buyerNames[rng.nextInt(buyerNames.size)]

    fun generateVipOrders(
        tier: CareerTier,
        day: Int,
        reputation: Double,
        idProvider: () -> String,
        rng: Random
    ): List<VipOrder> {
        val count = when {
            tier.level >= 4 -> 3
            tier.level >= 2 || reputation >= 4.2 -> 2
            else -> 1
        }
        val segments = if (tier.level >= 4) {
            listOf(VehicleSegment.SPOR_LUKS, VehicleSegment.KLASIK, VehicleSegment.SUV)
        } else {
            VehicleSegment.entries.filter { it != VehicleSegment.SPOR_LUKS }
        }
        return List(count) {
            val seg = segments[rng.nextInt(segments.size)]
            VipOrder(
                id = idProvider(),
                clientName = vipClients[rng.nextInt(vipClients.size)],
                segment = seg,
                minYear = if (seg == VehicleSegment.KLASIK) 1975 else 2016 + rng.nextInt(5),
                maxKm = if (seg == VehicleSegment.KLASIK) 260_000 else 110_000 + rng.nextInt(60_000),
                requiresCleanChassis = rng.nextDouble() < 0.75,
                requiresInspected = true,
                payoutMultiplier = 1.12 + rng.nextDouble() * 0.10,
                bonusCash = (15_000L + tier.level * 12_000L),
                expiresOnDay = day + 3 + rng.nextInt(3)
            )
        }
    }

    fun generateBuyerOffers(
        inventory: List<CarInstance>,
        day: Int,
        season: Season,
        reputation: Double,
        salesAdvisors: Int,
        activeEvent: MarketEvent?,
        idProvider: () -> String,
        rng: Random
    ): List<BuyerOffer> {
        val listed = inventory.filter { it.isListedForSale }
        if (listed.isEmpty()) return emptyList()
        val demandMult = (activeEvent?.buyerDemandMultiplier ?: 1.0) *
            (0.85 + reputation * 0.08 + salesAdvisors * 0.10)
        val offers = mutableListOf<BuyerOffer>()
        listed.forEach { car ->
            val fair = EconomyEngine.calculateFairMarketValue(car, season, activeEvent, useDisclosedOnly = !car.inspected)
            val ratio = if (car.listingPrice > 0L) car.listingPrice.toDouble() / fair.toDouble() else 1.0
            val chance = ((1.28 - ratio * 0.70) * demandMult).coerceIn(0.18, 0.92)
            if (rng.nextDouble() < chance) {
                if (rng.nextDouble() < 0.22) {
                    val trade = TradeInEngine.buildTradeInOffer(car, day, season, activeEvent, idProvider, rng)
                    if (trade != null) {
                        offers.add(trade)
                        return@forEach
                    }
                }
                val bidFactor = (0.86 + rng.nextDouble() * 0.14).coerceAtMost(1.03)
                val target = if (car.listingPrice > 0L) car.listingPrice else fair
                val rawBid = minOf(target.toDouble() * 1.02, fair.toDouble() * bidFactor * (if (car.hasCertificate) 1.04 else 1.0))
                val offerPrice = ((rawBid / 1_000.0).roundToLong() * 1_000L).coerceAtLeast(EconomyEngine.MIN_CAR_VALUE)
                val archetype = SellerArchetype.entries[rng.nextInt(SellerArchetype.entries.size)]
                val persona = com.otopatronu.data.PersonaBank.pickBuyerPersona(archetype, rng)
                offers.add(
                    BuyerOffer(
                        id = idProvider(),
                        carUid = car.uid,
                        buyerName = buyerNames[rng.nextInt(buyerNames.size)],
                        archetype = archetype,
                        offerPrice = offerPrice,
                        expiresOnDay = day + 1,
                        persona = persona
                    )
                )
            }
        }
        return offers
    }
}
