package com.otopatronu.data

object CarCatalog {
    val allowedBrands: Set<String> = setOf(
        "Anadolu", "Ege", "Bosphorus", "Bavaria", "Aslan", "Kuzey", "Toros", "Marmara"
    )

    val paintPalette: List<Pair<String, Long>> = listOf(
        "Buz Beyazı" to 0xFFE2E8F0L,
        "Füme Gri" to 0xFF64748BL,
        "Obsidyen Siyah" to 0xFF27303FL,
        "Gümüş Metalik" to 0xFF94A3B8L,
        "Gece Laciverti" to 0xFF1E3A5FL,
        "Koyu Bordo" to 0xFF6E2530L,
        "Zeytin Yeşili" to 0xFF3A5243L,
        "Bakır Bronz" to 0xFF8A5A32L
    )

    val allSpecs: List<CarSpec> = listOf(
        // Ekonomi Hatchback (8)
        CarSpec("eko_01", "Ege", "Riva 1.2", VehicleSegment.EKONOMI, 310_000L, 2013, 2021, FuelType.BENZIN, TransmissionType.MANUEL, "1.2 84 HP"),
        CarSpec("eko_02", "Anadolu", "Poyraz 1.0", VehicleSegment.EKONOMI, 285_000L, 2012, 2020, FuelType.LPG, TransmissionType.MANUEL, "1.0 75 HP"),
        CarSpec("eko_03", "Aslan", "208 Nova", VehicleSegment.EKONOMI, 420_000L, 2016, 2024, FuelType.BENZIN, TransmissionType.OTOMATIK, "1.2T 100 HP"),
        CarSpec("eko_04", "Marmara", "Sera 1.4", VehicleSegment.EKONOMI, 350_000L, 2014, 2022, FuelType.LPG, TransmissionType.MANUEL, "1.4 95 HP"),
        CarSpec("eko_05", "Kuzey", "Fjord City", VehicleSegment.EKONOMI, 465_000L, 2018, 2025, FuelType.HIBRIT, TransmissionType.OTOMATIK, "1.5 Hybrid"),
        CarSpec("eko_06", "Toros", "Yamaç 1.3", VehicleSegment.EKONOMI, 260_000L, 2010, 2018, FuelType.DIZEL, TransmissionType.MANUEL, "1.3 MJ 75 HP"),
        CarSpec("eko_07", "Bosphorus", "Martı EV", VehicleSegment.EKONOMI, 640_000L, 2021, 2026, FuelType.ELEKTRIK, TransmissionType.OTOMATIK, "100 kW EV"),
        CarSpec("eko_08", "Ege", "Kordon GT", VehicleSegment.EKONOMI, 515_000L, 2019, 2025, FuelType.BENZIN, TransmissionType.OTOMATIK, "1.3T 130 HP"),

        // Aile Sedan (8)
        CarSpec("sed_01", "Anadolu", "Ova 1.4", VehicleSegment.AILE_SEDAN, 440_000L, 2015, 2023, FuelType.LPG, TransmissionType.MANUEL, "1.4 95 HP"),
        CarSpec("sed_02", "Anadolu", "Ova 1.6 Multi", VehicleSegment.AILE_SEDAN, 560_000L, 2017, 2025, FuelType.DIZEL, TransmissionType.OTOMATIK, "1.6 130 HP"),
        CarSpec("sed_03", "Ege", "Bozkır 1.5", VehicleSegment.AILE_SEDAN, 610_000L, 2016, 2024, FuelType.DIZEL, TransmissionType.OTOMATIK, "1.5 dCi 115 HP"),
        CarSpec("sed_04", "Marmara", "Körfez 1.8", VehicleSegment.AILE_SEDAN, 790_000L, 2019, 2026, FuelType.HIBRIT, TransmissionType.OTOMATIK, "1.8 Hybrid"),
        CarSpec("sed_05", "Aslan", "408 Sedan", VehicleSegment.AILE_SEDAN, 670_000L, 2017, 2024, FuelType.BENZIN, TransmissionType.OTOMATIK, "1.6T 150 HP"),
        CarSpec("sed_06", "Toros", "Yayla 1.6", VehicleSegment.AILE_SEDAN, 395_000L, 2012, 2020, FuelType.LPG, TransmissionType.MANUEL, "1.6 110 HP"),
        CarSpec("sed_07", "Kuzey", "Boreal S4", VehicleSegment.AILE_SEDAN, 920_000L, 2019, 2025, FuelType.DIZEL, TransmissionType.OTOMATIK, "2.0D 190 HP"),
        CarSpec("sed_08", "Bosphorus", "Haliç Plus", VehicleSegment.AILE_SEDAN, 860_000L, 2021, 2026, FuelType.ELEKTRIK, TransmissionType.OTOMATIK, "160 kW EV"),

        // SUV & Crossover (8)
        CarSpec("suv_01", "Toros", "Zirve 1.5", VehicleSegment.SUV, 720_000L, 2017, 2024, FuelType.DIZEL, TransmissionType.MANUEL, "1.5 115 HP 4x4"),
        CarSpec("suv_02", "Marmara", "Ada Cross", VehicleSegment.SUV, 880_000L, 2019, 2025, FuelType.HIBRIT, TransmissionType.OTOMATIK, "1.6 Hybrid"),
        CarSpec("suv_03", "Aslan", "3008 Atlas", VehicleSegment.SUV, 1_120_000L, 2018, 2025, FuelType.DIZEL, TransmissionType.OTOMATIK, "1.5 EAT8"),
        CarSpec("suv_04", "Kuzey", "Taiga XC", VehicleSegment.SUV, 1_650_000L, 2020, 2026, FuelType.HIBRIT, TransmissionType.OTOMATIK, "2.0 AWD"),
        CarSpec("suv_05", "Bosphorus", "Boğaz T10", VehicleSegment.SUV, 1_380_000L, 2022, 2026, FuelType.ELEKTRIK, TransmissionType.OTOMATIK, "200 kW RWD"),
        CarSpec("suv_06", "Ege", "Karia SUV", VehicleSegment.SUV, 790_000L, 2018, 2024, FuelType.BENZIN, TransmissionType.OTOMATIK, "1.3T 140 HP"),
        CarSpec("suv_07", "Anadolu", "Kapadokya X", VehicleSegment.SUV, 960_000L, 2020, 2026, FuelType.BENZIN, TransmissionType.OTOMATIK, "1.5T 160 HP"),
        CarSpec("suv_08", "Bavaria", "Alpen X5", VehicleSegment.SUV, 2_450_000L, 2019, 2025, FuelType.DIZEL, TransmissionType.OTOMATIK, "3.0D xDrive"),

        // Hafif Ticari (8)
        CarSpec("tic_01", "Anadolu", "Kargo 1.3", VehicleSegment.HAFIF_TICARI, 340_000L, 2013, 2021, FuelType.DIZEL, TransmissionType.MANUEL, "1.3 MJ 95 HP"),
        CarSpec("tic_02", "Toros", "Kervan Van", VehicleSegment.HAFIF_TICARI, 460_000L, 2015, 2023, FuelType.DIZEL, TransmissionType.MANUEL, "1.6 Combi"),
        CarSpec("tic_03", "Aslan", "Partnera Pro", VehicleSegment.HAFIF_TICARI, 590_000L, 2018, 2025, FuelType.DIZEL, TransmissionType.OTOMATIK, "1.5 BlueHDi"),
        CarSpec("tic_04", "Ege", "Nakil Maxi", VehicleSegment.HAFIF_TICARI, 680_000L, 2017, 2024, FuelType.DIZEL, TransmissionType.MANUEL, "2.0 Panelvan"),
        CarSpec("tic_05", "Marmara", "Esnaf Pikap", VehicleSegment.HAFIF_TICARI, 890_000L, 2018, 2025, FuelType.DIZEL, TransmissionType.OTOMATIK, "2.4 4x4"),
        CarSpec("tic_06", "Kuzey", "Lojistik L2", VehicleSegment.HAFIF_TICARI, 1_050_000L, 2020, 2026, FuelType.DIZEL, TransmissionType.MANUEL, "2.2 Long"),
        CarSpec("tic_07", "Bosphorus", "Ekspres EV", VehicleSegment.HAFIF_TICARI, 740_000L, 2022, 2026, FuelType.ELEKTRIK, TransmissionType.OTOMATIK, "90 kW Van"),
        CarSpec("tic_08", "Anadolu", "Usta DobloX", VehicleSegment.HAFIF_TICARI, 520_000L, 2016, 2024, FuelType.DIZEL, TransmissionType.MANUEL, "1.6 MJ 120 HP"),

        // Klasik & Koleksiyon (8)
        CarSpec("kla_01", "Anadolu", "Kartal SLX", VehicleSegment.KLASIK, 240_000L, 1991, 1998, FuelType.LPG, TransmissionType.MANUEL, "1.6 Karb."),
        CarSpec("kla_02", "Toros", "Bozdağ 1989", VehicleSegment.KLASIK, 275_000L, 1986, 1996, FuelType.BENZIN, TransmissionType.MANUEL, "1.4 72 HP"),
        CarSpec("kla_03", "Bavaria", "E30 Touring", VehicleSegment.KLASIK, 1_150_000L, 1987, 1993, FuelType.BENZIN, TransmissionType.MANUEL, "2.5 6 Sil."),
        CarSpec("kla_04", "Bosphorus", "Pera 1974", VehicleSegment.KLASIK, 1_420_000L, 1972, 1979, FuelType.BENZIN, TransmissionType.MANUEL, "2.0 Klasik"),
        CarSpec("kla_05", "Aslan", "504 Coupe", VehicleSegment.KLASIK, 980_000L, 1975, 1983, FuelType.BENZIN, TransmissionType.MANUEL, "2.0 Enjeksiyon"),
        CarSpec("kla_06", "Kuzey", "240 Estate", VehicleSegment.KLASIK, 890_000L, 1982, 1991, FuelType.BENZIN, TransmissionType.MANUEL, "2.3 Atmosfer"),
        CarSpec("kla_07", "Marmara", "Klasik 1984", VehicleSegment.KLASIK, 760_000L, 1981, 1988, FuelType.BENZIN, TransmissionType.OTOMATIK, "1.8 Deluxe"),
        CarSpec("kla_08", "Bavaria", "Münih 1995", VehicleSegment.KLASIK, 1_850_000L, 1992, 1997, FuelType.BENZIN, TransmissionType.MANUEL, "3.0 Coupe"),

        // Spor & Lüks (8)
        CarSpec("spo_01", "Bavaria", "M330i Coupe", VehicleSegment.SPOR_LUKS, 1_750_000L, 2019, 2025, FuelType.BENZIN, TransmissionType.OTOMATIK, "2.0T 258 HP"),
        CarSpec("spo_02", "Bavaria", "M540 Executive", VehicleSegment.SPOR_LUKS, 2_850_000L, 2020, 2026, FuelType.BENZIN, TransmissionType.OTOMATIK, "3.0T 340 HP"),
        CarSpec("spo_03", "Kuzey", "Polestar GT", VehicleSegment.SPOR_LUKS, 2_250_000L, 2021, 2026, FuelType.ELEKTRIK, TransmissionType.OTOMATIK, "300 kW AWD"),
        CarSpec("spo_04", "Bosphorus", "Rüzgar RS", VehicleSegment.SPOR_LUKS, 1_950_000L, 2021, 2026, FuelType.BENZIN, TransmissionType.OTOMATIK, "2.5T 310 HP"),
        CarSpec("spo_05", "Aslan", "508 PSE", VehicleSegment.SPOR_LUKS, 1_680_000L, 2021, 2025, FuelType.HIBRIT, TransmissionType.OTOMATIK, "1.6T 360 HP"),
        CarSpec("spo_06", "Marmara", "Grand V6", VehicleSegment.SPOR_LUKS, 2_120_000L, 2018, 2024, FuelType.BENZIN, TransmissionType.OTOMATIK, "3.5 V6 290 HP"),
        CarSpec("spo_07", "Bavaria", "S900 Limo", VehicleSegment.SPOR_LUKS, 3_650_000L, 2021, 2026, FuelType.HIBRIT, TransmissionType.OTOMATIK, "4.0 V8 Hybrid"),
        CarSpec("spo_08", "Ege", "Apex Spyder", VehicleSegment.SPOR_LUKS, 2_550_000L, 2020, 2026, FuelType.BENZIN, TransmissionType.OTOMATIK, "2.0T 300 HP")
    )

    private val byIdMap: Map<String, CarSpec> = allSpecs.associateBy { it.id }

    fun byId(id: String): CarSpec? = byIdMap[id]

    fun bySegment(segment: VehicleSegment): List<CarSpec> =
        allSpecs.filter { it.segment == segment }

    fun forTier(tier: CareerTier): List<CarSpec> = when (tier) {
        CareerTier.SOKAK_ALSATCISI -> allSpecs.filter {
            it.segment in setOf(VehicleSegment.EKONOMI, VehicleSegment.AILE_SEDAN, VehicleSegment.HAFIF_TICARI) &&
                it.basePrice <= 650_000L
        }
        CareerTier.MAHALLE_GALERISI -> allSpecs.filter {
            it.basePrice <= 1_050_000L && it.segment != VehicleSegment.SPOR_LUKS
        }
        CareerTier.OTO_CENTER_SHOWROOM -> allSpecs.filter { it.basePrice <= 1_900_000L }
        CareerTier.LUKS_ITHALAT_FILOSU -> allSpecs
        CareerTier.OTOMOTIV_IMPARATORLUGU -> allSpecs
    }
}
