package com.otopatronu.data

import kotlin.math.abs

object CarCatalog {
    val allowedBrands: Set<String> = setOf(
        "Anadolu", "Ege", "Bosphorus", "Bavaria", "Aslan", "Kuzey", "Toros", "Marmara",
        "Şahinler", "Almanak", "Toskana", "Sakura", "Koreli", "Valkyrie", "Pera", "Kapadokya"
    )

    val paintPalette: List<Pair<String, Long>> = listOf(
        "Buz Beyazı" to 0xFFE8EEF5L,
        "Nardo Gri" to 0xFF7B8798L,
        "Obsidyen Siyah" to 0xFF1F2735L,
        "Gümüş Metalik" to 0xFFA5B4C8L,
        "Gece Laciverti" to 0xFF1E3A6EL,
        "Alev Kırmızısı" to 0xFFB91C2CL,
        "Koyu Bordo" to 0xFF6E2132L,
        "Zümrüt Yeşili" to 0xFF1E5641L,
        "İnci Mavi" to 0xFF2563EBL,
        "Bakır Bronz" to 0xFF9A5B2CL,
        "Şampanya Altın" to 0xFFC5A15BL,
        "Taksi Sarısı" to 0xFFEAB308L,
        "Antrasit" to 0xFF3E4859L,
        "Turkuaz" to 0xFF0E7490L,
        "Gece Moru" to 0xFF4C1D95L,
        "Zeytin Yeşili" to 0xFF465C43L
    )

    private val turkishCities: List<Pair<String, String>> = listOf(
        "34" to "Kadıköy, İstanbul",
        "34" to "Bağcılar, İstanbul",
        "34" to "Ümraniye, İstanbul",
        "06" to "Çankaya, Ankara",
        "06" to "Otonomi, Ankara",
        "35" to "Bornova, İzmir",
        "16" to "Nilüfer, Bursa",
        "81" to "Merkez, Düzce",
        "07" to "Muratpaşa, Antalya",
        "41" to "İzmit, Kocaeli",
        "54" to "Adapazarı, Sakarya",
        "01" to "Seyhan, Adana",
        "42" to "Selçuklu, Konya",
        "26" to "Tepebaşı, Eskişehir",
        "55" to "Atakum, Samsun",
        "61" to "Ortahisar, Trabzon",
        "27" to "Şahinbey, Gaziantep",
        "38" to "Melikgazi, Kayseri",
        "33" to "Yenişehir, Mersin",
        "10" to "Altıeylül, Balıkesir"
    )

    private val plateLetters = listOf(
        "OP", "GL", "TR", "OT", "BY", "AK", "MR", "SL", "GT", "RS", "EV", "DZ", "AN", "IZ", "BS"
    )

    fun cityForUid(uid: String): String {
        val idx = abs(uid.hashCode()) % turkishCities.size
        return turkishCities[idx].second
    }

    fun plateForUid(uid: String): String {
        val hash = abs(uid.hashCode())
        val code = turkishCities[hash % turkishCities.size].first
        val letters = plateLetters[(hash / 7) % plateLetters.size]
        val number = 100 + ((hash / 13) % 899)
        return "$code $letters $number"
    }

    val allSpecs: List<CarSpec> = listOf(
        // Ekonomi Hatchback (12)
        CarSpec("eko_01", "Ege", "Riva 1.2", VehicleSegment.EKONOMI, 310_000L, 2013, 2021, FuelType.BENZIN, TransmissionType.MANUEL, "1.2 84 HP", VehicleBodyStyle.HATCHBACK_ESKI),
        CarSpec("eko_02", "Anadolu", "Poyraz 1.0", VehicleSegment.EKONOMI, 285_000L, 2012, 2020, FuelType.LPG, TransmissionType.MANUEL, "1.0 75 HP", VehicleBodyStyle.HATCHBACK_ESKI),
        CarSpec("eko_03", "Aslan", "208 Nova", VehicleSegment.EKONOMI, 420_000L, 2016, 2024, FuelType.BENZIN, TransmissionType.OTOMATIK, "1.2T 100 HP", VehicleBodyStyle.HATCHBACK_YENI),
        CarSpec("eko_04", "Marmara", "Sera 1.4", VehicleSegment.EKONOMI, 350_000L, 2014, 2022, FuelType.LPG, TransmissionType.MANUEL, "1.4 95 HP", VehicleBodyStyle.HATCHBACK_ESKI),
        CarSpec("eko_05", "Kuzey", "Fjord City", VehicleSegment.EKONOMI, 465_000L, 2018, 2025, FuelType.HIBRIT, TransmissionType.OTOMATIK, "1.5 Hybrid", VehicleBodyStyle.HATCHBACK_YENI),
        CarSpec("eko_06", "Toros", "Yamaç 1.3", VehicleSegment.EKONOMI, 260_000L, 2010, 2018, FuelType.DIZEL, TransmissionType.MANUEL, "1.3 MJ 75 HP", VehicleBodyStyle.HATCHBACK_ESKI),
        CarSpec("eko_07", "Bosphorus", "Martı EV", VehicleSegment.EKONOMI, 640_000L, 2021, 2026, FuelType.ELEKTRIK, TransmissionType.OTOMATIK, "100 kW EV", VehicleBodyStyle.HATCHBACK_YENI),
        CarSpec("eko_08", "Ege", "Kordon GT", VehicleSegment.EKONOMI, 515_000L, 2019, 2025, FuelType.BENZIN, TransmissionType.OTOMATIK, "1.3T 130 HP", VehicleBodyStyle.HATCHBACK_SPOR),
        CarSpec("eko_09", "Sakura", "Yarisu 1.5", VehicleSegment.EKONOMI, 540_000L, 2018, 2025, FuelType.HIBRIT, TransmissionType.OTOMATIK, "1.5 e-CVT", VehicleBodyStyle.HATCHBACK_YENI),
        CarSpec("eko_10", "Koreli", "Rioza 1.4", VehicleSegment.EKONOMI, 410_000L, 2015, 2023, FuelType.LPG, TransmissionType.OTOMATIK, "1.4 MPI 100 HP", VehicleBodyStyle.HATCHBACK_ESKI),
        CarSpec("eko_11", "Almanak", "Polon 1.0 TSI", VehicleSegment.EKONOMI, 585_000L, 2017, 2025, FuelType.BENZIN, TransmissionType.OTOMATIK, "1.0 TSI DSG", VehicleBodyStyle.HATCHBACK_YENI),
        CarSpec("eko_12", "Toskana", "Puntox 1.3", VehicleSegment.EKONOMI, 295_000L, 2011, 2019, FuelType.DIZEL, TransmissionType.MANUEL, "1.3 MJet 90 HP", VehicleBodyStyle.HATCHBACK_ESKI),

        // Aile Sedan (12)
        CarSpec("sed_01", "Anadolu", "Ova 1.4", VehicleSegment.AILE_SEDAN, 440_000L, 2015, 2023, FuelType.LPG, TransmissionType.MANUEL, "1.4 95 HP", VehicleBodyStyle.SEDAN_KOMPAKT),
        CarSpec("sed_02", "Anadolu", "Ova 1.6 Multi", VehicleSegment.AILE_SEDAN, 560_000L, 2017, 2025, FuelType.DIZEL, TransmissionType.OTOMATIK, "1.6 130 HP", VehicleBodyStyle.SEDAN_AILE),
        CarSpec("sed_03", "Ege", "Bozkır 1.5", VehicleSegment.AILE_SEDAN, 610_000L, 2016, 2024, FuelType.DIZEL, TransmissionType.OTOMATIK, "1.5 dCi 115 HP", VehicleBodyStyle.SEDAN_AILE),
        CarSpec("sed_04", "Marmara", "Körfez 1.8", VehicleSegment.AILE_SEDAN, 790_000L, 2019, 2026, FuelType.HIBRIT, TransmissionType.OTOMATIK, "1.8 Hybrid", VehicleBodyStyle.SEDAN_AILE),
        CarSpec("sed_05", "Aslan", "408 Sedan", VehicleSegment.AILE_SEDAN, 670_000L, 2017, 2024, FuelType.BENZIN, TransmissionType.OTOMATIK, "1.6T 150 HP", VehicleBodyStyle.SEDAN_AILE),
        CarSpec("sed_06", "Toros", "Yayla 1.6", VehicleSegment.AILE_SEDAN, 395_000L, 2012, 2020, FuelType.LPG, TransmissionType.MANUEL, "1.6 110 HP", VehicleBodyStyle.SEDAN_KOMPAKT),
        CarSpec("sed_07", "Kuzey", "Boreal S4", VehicleSegment.AILE_SEDAN, 920_000L, 2019, 2025, FuelType.DIZEL, TransmissionType.OTOMATIK, "2.0D 190 HP", VehicleBodyStyle.SEDAN_EXEC),
        CarSpec("sed_08", "Bosphorus", "Haliç Plus", VehicleSegment.AILE_SEDAN, 860_000L, 2021, 2026, FuelType.ELEKTRIK, TransmissionType.OTOMATIK, "160 kW EV", VehicleBodyStyle.SEDAN_AILE),
        CarSpec("sed_09", "Sakura", "Korola 1.6", VehicleSegment.AILE_SEDAN, 740_000L, 2017, 2025, FuelType.LPG, TransmissionType.OTOMATIK, "1.6 Valvematic", VehicleBodyStyle.SEDAN_KOMPAKT),
        CarSpec("sed_10", "Almanak", "Passon 1.5 TSI", VehicleSegment.AILE_SEDAN, 1_080_000L, 2018, 2025, FuelType.BENZIN, TransmissionType.OTOMATIK, "1.5 TSI 150 HP", VehicleBodyStyle.SEDAN_EXEC),
        CarSpec("sed_11", "Koreli", "ElantraX 1.6", VehicleSegment.AILE_SEDAN, 690_000L, 2018, 2025, FuelType.BENZIN, TransmissionType.OTOMATIK, "1.6 MPI 123 HP", VehicleBodyStyle.SEDAN_AILE),
        CarSpec("sed_12", "Toskana", "Linea Pro", VehicleSegment.AILE_SEDAN, 345_000L, 2011, 2018, FuelType.DIZEL, TransmissionType.MANUEL, "1.3 MJet 95 HP", VehicleBodyStyle.SEDAN_KOMPAKT),

        // SUV & Crossover (12)
        CarSpec("suv_01", "Toros", "Zirve 1.5", VehicleSegment.SUV, 720_000L, 2017, 2024, FuelType.DIZEL, TransmissionType.MANUEL, "1.5 115 HP 4x4", VehicleBodyStyle.SUV_COMPACT),
        CarSpec("suv_02", "Marmara", "Ada Cross", VehicleSegment.SUV, 880_000L, 2019, 2025, FuelType.HIBRIT, TransmissionType.OTOMATIK, "1.6 Hybrid", VehicleBodyStyle.SUV_CROSSOVER),
        CarSpec("suv_03", "Aslan", "3008 Atlas", VehicleSegment.SUV, 1_120_000L, 2018, 2025, FuelType.DIZEL, TransmissionType.OTOMATIK, "1.5 EAT8", VehicleBodyStyle.SUV_CROSSOVER),
        CarSpec("suv_04", "Kuzey", "Taiga XC", VehicleSegment.SUV, 1_650_000L, 2020, 2026, FuelType.HIBRIT, TransmissionType.OTOMATIK, "2.0 AWD", VehicleBodyStyle.SUV_LUX),
        CarSpec("suv_05", "Bosphorus", "Boğaz T10", VehicleSegment.SUV, 1_380_000L, 2022, 2026, FuelType.ELEKTRIK, TransmissionType.OTOMATIK, "200 kW RWD", VehicleBodyStyle.SUV_CROSSOVER),
        CarSpec("suv_06", "Ege", "Karia SUV", VehicleSegment.SUV, 790_000L, 2018, 2024, FuelType.BENZIN, TransmissionType.OTOMATIK, "1.3T 140 HP", VehicleBodyStyle.SUV_CROSSOVER),
        CarSpec("suv_07", "Anadolu", "Kapadokya X", VehicleSegment.SUV, 960_000L, 2020, 2026, FuelType.BENZIN, TransmissionType.OTOMATIK, "1.5T 160 HP", VehicleBodyStyle.SUV_COMPACT),
        CarSpec("suv_08", "Bavaria", "Alpen X5", VehicleSegment.SUV, 2_450_000L, 2019, 2025, FuelType.DIZEL, TransmissionType.OTOMATIK, "3.0D xDrive", VehicleBodyStyle.SUV_LUX),
        CarSpec("suv_09", "Koreli", "Tuson N-Line", VehicleSegment.SUV, 1_240_000L, 2020, 2026, FuelType.HIBRIT, TransmissionType.OTOMATIK, "1.6 T-GDI 4x4", VehicleBodyStyle.SUV_CROSSOVER),
        CarSpec("suv_10", "Kapadokya", "Peri 4x4", VehicleSegment.SUV, 830_000L, 2018, 2025, FuelType.LPG, TransmissionType.MANUEL, "1.6 4WD", VehicleBodyStyle.SUV_COMPACT),
        CarSpec("suv_11", "Sakura", "Ravon Hybrid", VehicleSegment.SUV, 1_520_000L, 2019, 2026, FuelType.HIBRIT, TransmissionType.OTOMATIK, "2.5 AWD-i", VehicleBodyStyle.SUV_COMPACT),
        CarSpec("suv_12", "Almanak", "Tiguon R", VehicleSegment.SUV, 1_440_000L, 2019, 2025, FuelType.BENZIN, TransmissionType.OTOMATIK, "1.5 TSI DSG", VehicleBodyStyle.SUV_LUX),

        // Hafif Ticari (12)
        CarSpec("tic_01", "Anadolu", "Kargo 1.3", VehicleSegment.HAFIF_TICARI, 340_000L, 2013, 2021, FuelType.DIZEL, TransmissionType.MANUEL, "1.3 MJ 95 HP", VehicleBodyStyle.PANELVAN_KOMPAKT),
        CarSpec("tic_02", "Toros", "Kervan Van", VehicleSegment.HAFIF_TICARI, 460_000L, 2015, 2023, FuelType.DIZEL, TransmissionType.MANUEL, "1.6 Combi", VehicleBodyStyle.PANELVAN),
        CarSpec("tic_03", "Aslan", "Partnera Pro", VehicleSegment.HAFIF_TICARI, 590_000L, 2018, 2025, FuelType.DIZEL, TransmissionType.OTOMATIK, "1.5 BlueHDi", VehicleBodyStyle.PANELVAN),
        CarSpec("tic_04", "Ege", "Nakil Maxi", VehicleSegment.HAFIF_TICARI, 680_000L, 2017, 2024, FuelType.DIZEL, TransmissionType.MANUEL, "2.0 Panelvan", VehicleBodyStyle.PANELVAN),
        CarSpec("tic_05", "Marmara", "Esnaf Pikap", VehicleSegment.HAFIF_TICARI, 890_000L, 2018, 2025, FuelType.DIZEL, TransmissionType.OTOMATIK, "2.4 4x4", VehicleBodyStyle.PIKAP),
        CarSpec("tic_06", "Kuzey", "Lojistik L2", VehicleSegment.HAFIF_TICARI, 1_050_000L, 2020, 2026, FuelType.DIZEL, TransmissionType.MANUEL, "2.2 Long", VehicleBodyStyle.PANELVAN),
        CarSpec("tic_07", "Bosphorus", "Ekspres EV", VehicleSegment.HAFIF_TICARI, 740_000L, 2022, 2026, FuelType.ELEKTRIK, TransmissionType.OTOMATIK, "90 kW Van", VehicleBodyStyle.PANELVAN_KOMPAKT),
        CarSpec("tic_08", "Anadolu", "Usta DobloX", VehicleSegment.HAFIF_TICARI, 520_000L, 2016, 2024, FuelType.DIZEL, TransmissionType.MANUEL, "1.6 MJ 120 HP", VehicleBodyStyle.PANELVAN),
        CarSpec("tic_09", "Almanak", "Caddo Life", VehicleSegment.HAFIF_TICARI, 780_000L, 2018, 2025, FuelType.DIZEL, TransmissionType.OTOMATIK, "2.0 TDI DSG", VehicleBodyStyle.PANELVAN),
        CarSpec("tic_10", "Toskana", "Fiorin 1.3", VehicleSegment.HAFIF_TICARI, 390_000L, 2014, 2023, FuelType.DIZEL, TransmissionType.MANUEL, "1.3 MJet Pop", VehicleBodyStyle.PANELVAN_KOMPAKT),
        CarSpec("tic_11", "Kapadokya", "Kurye Combi", VehicleSegment.HAFIF_TICARI, 435_000L, 2015, 2023, FuelType.LPG, TransmissionType.MANUEL, "1.4 Eco Van", VehicleBodyStyle.PANELVAN_KOMPAKT),
        CarSpec("tic_12", "Sakura", "Hiluxa 4x4", VehicleSegment.HAFIF_TICARI, 1_190_000L, 2019, 2026, FuelType.DIZEL, TransmissionType.OTOMATIK, "2.4 D-4D", VehicleBodyStyle.PIKAP),

        // Klasik & Koleksiyon (12)
        CarSpec("kla_01", "Şahinler", "Doğan SLX 1.6", VehicleSegment.KLASIK, 245_000L, 1993, 1999, FuelType.LPG, TransmissionType.MANUEL, "1.6 ie Karb.", VehicleBodyStyle.KLASIK_KUTU),
        CarSpec("kla_02", "Şahinler", "Kartal S 1995", VehicleSegment.KLASIK, 225_000L, 1990, 1998, FuelType.LPG, TransmissionType.MANUEL, "1.6 82 HP", VehicleBodyStyle.KLASIK_KUTU),
        CarSpec("kla_03", "Toros", "Bozdağ 1989", VehicleSegment.KLASIK, 275_000L, 1986, 1996, FuelType.BENZIN, TransmissionType.MANUEL, "1.4 72 HP", VehicleBodyStyle.KLASIK_KUTU),
        CarSpec("kla_04", "Bavaria", "E30 Touring", VehicleSegment.KLASIK, 1_150_000L, 1987, 1993, FuelType.BENZIN, TransmissionType.MANUEL, "2.5 6 Sil.", VehicleBodyStyle.KLASIK_KUTU),
        CarSpec("kla_05", "Pera", "Pera 1974 GT", VehicleSegment.KLASIK, 1_420_000L, 1972, 1979, FuelType.BENZIN, TransmissionType.MANUEL, "2.0 Klasik", VehicleBodyStyle.KLASIK_YUVARLAK),
        CarSpec("kla_06", "Aslan", "504 Coupe", VehicleSegment.KLASIK, 980_000L, 1975, 1983, FuelType.BENZIN, TransmissionType.MANUEL, "2.0 Enjeksiyon", VehicleBodyStyle.KLASIK_YUVARLAK),
        CarSpec("kla_07", "Kuzey", "240 Estate", VehicleSegment.KLASIK, 890_000L, 1982, 1991, FuelType.BENZIN, TransmissionType.MANUEL, "2.3 Atmosfer", VehicleBodyStyle.KLASIK_KUTU),
        CarSpec("kla_08", "Marmara", "Klasik 1984", VehicleSegment.KLASIK, 760_000L, 1981, 1988, FuelType.BENZIN, TransmissionType.OTOMATIK, "1.8 Deluxe", VehicleBodyStyle.KLASIK_YUVARLAK),
        CarSpec("kla_09", "Bavaria", "Münih 1995", VehicleSegment.KLASIK, 1_850_000L, 1992, 1997, FuelType.BENZIN, TransmissionType.MANUEL, "3.0 Coupe", VehicleBodyStyle.COUPE),
        CarSpec("kla_10", "Toskana", "131 Mirafiori", VehicleSegment.KLASIK, 540_000L, 1978, 1984, FuelType.BENZIN, TransmissionType.MANUEL, "1.6 TwinCam", VehicleBodyStyle.KLASIK_KUTU),
        CarSpec("kla_11", "Almanak", "W124 200E", VehicleSegment.KLASIK, 680_000L, 1988, 1995, FuelType.LPG, TransmissionType.OTOMATIK, "2.0 Yıldız", VehicleBodyStyle.KLASIK_KUTU),
        CarSpec("kla_12", "Sakura", "Supra Mk3", VehicleSegment.KLASIK, 1_620_000L, 1988, 1992, FuelType.BENZIN, TransmissionType.MANUEL, "3.0 Turbo", VehicleBodyStyle.COUPE),

        // Spor & Lüks (12)
        CarSpec("spo_01", "Bavaria", "M330i Coupe", VehicleSegment.SPOR_LUKS, 1_750_000L, 2019, 2025, FuelType.BENZIN, TransmissionType.OTOMATIK, "2.0T 258 HP", VehicleBodyStyle.COUPE),
        CarSpec("spo_02", "Bavaria", "M540 Executive", VehicleSegment.SPOR_LUKS, 2_850_000L, 2020, 2026, FuelType.BENZIN, TransmissionType.OTOMATIK, "3.0T 340 HP", VehicleBodyStyle.SEDAN_EXEC),
        CarSpec("spo_03", "Kuzey", "Polestar GT", VehicleSegment.SPOR_LUKS, 2_250_000L, 2021, 2026, FuelType.ELEKTRIK, TransmissionType.OTOMATIK, "300 kW AWD", VehicleBodyStyle.COUPE),
        CarSpec("spo_04", "Bosphorus", "Rüzgar RS", VehicleSegment.SPOR_LUKS, 1_950_000L, 2021, 2026, FuelType.BENZIN, TransmissionType.OTOMATIK, "2.5T 310 HP", VehicleBodyStyle.COUPE),
        CarSpec("spo_05", "Aslan", "508 PSE", VehicleSegment.SPOR_LUKS, 1_680_000L, 2021, 2025, FuelType.HIBRIT, TransmissionType.OTOMATIK, "1.6T 360 HP", VehicleBodyStyle.SEDAN_EXEC),
        CarSpec("spo_06", "Marmara", "Grand V6", VehicleSegment.SPOR_LUKS, 2_120_000L, 2018, 2024, FuelType.BENZIN, TransmissionType.OTOMATIK, "3.5 V6 290 HP", VehicleBodyStyle.SEDAN_EXEC),
        CarSpec("spo_07", "Bavaria", "S900 Limo", VehicleSegment.SPOR_LUKS, 3_650_000L, 2021, 2026, FuelType.HIBRIT, TransmissionType.OTOMATIK, "4.0 V8 Hybrid", VehicleBodyStyle.SEDAN_EXEC),
        CarSpec("spo_08", "Ege", "Apex Spyder", VehicleSegment.SPOR_LUKS, 2_550_000L, 2020, 2026, FuelType.BENZIN, TransmissionType.OTOMATIK, "2.0T 300 HP", VehicleBodyStyle.SUPERCAR),
        CarSpec("spo_09", "Valkyrie", "Veloce V8", VehicleSegment.SPOR_LUKS, 4_250_000L, 2021, 2026, FuelType.BENZIN, TransmissionType.OTOMATIK, "4.0 BiTurbo", VehicleBodyStyle.SUPERCAR),
        CarSpec("spo_10", "Toskana", "Modena Spider", VehicleSegment.SPOR_LUKS, 4_900_000L, 2020, 2026, FuelType.BENZIN, TransmissionType.OTOMATIK, "3.9 V8 620 HP", VehicleBodyStyle.SUPERCAR),
        CarSpec("spo_11", "Almanak", "A7 Sportback", VehicleSegment.SPOR_LUKS, 2_680_000L, 2019, 2025, FuelType.HIBRIT, TransmissionType.OTOMATIK, "3.0 TFSI Quattro", VehicleBodyStyle.SEDAN_EXEC),
        CarSpec("spo_12", "Pera", "Bosphorus GT-R", VehicleSegment.SPOR_LUKS, 3_200_000L, 2022, 2026, FuelType.ELEKTRIK, TransmissionType.OTOMATIK, "450 kW Dual", VehicleBodyStyle.SUPERCAR)
    )

    private val byIdMap: Map<String, CarSpec> = allSpecs.associateBy { it.id }

    fun byId(id: String): CarSpec? = byIdMap[id]

    fun bySegment(segment: VehicleSegment): List<CarSpec> =
        allSpecs.filter { it.segment == segment }

    fun forTier(tier: CareerTier): List<CarSpec> = when (tier) {
        CareerTier.SOKAK_ALSATCISI -> allSpecs.filter {
            it.segment in setOf(VehicleSegment.EKONOMI, VehicleSegment.AILE_SEDAN, VehicleSegment.HAFIF_TICARI, VehicleSegment.KLASIK) &&
                it.basePrice <= 650_000L
        }
        CareerTier.MAHALLE_GALERISI -> allSpecs.filter {
            it.basePrice <= 1_150_000L && it.segment != VehicleSegment.SPOR_LUKS
        }
        CareerTier.OTO_CENTER_SHOWROOM -> allSpecs.filter { it.basePrice <= 2_100_000L }
        CareerTier.LUKS_ITHALAT_FILOSU -> allSpecs
        CareerTier.OTOMOTIV_IMPARATORLUGU -> allSpecs
    }
}
