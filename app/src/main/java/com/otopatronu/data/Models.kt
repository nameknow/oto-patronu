package com.otopatronu.data

import kotlinx.serialization.Serializable

@Serializable
enum class VehicleSegment(val label: String, val shortLabel: String) {
    EKONOMI("Ekonomi Hatchback", "Ekonomi"),
    AILE_SEDAN("Aile Sedan", "Sedan"),
    SUV("SUV & Crossover", "SUV"),
    HAFIF_TICARI("Hafif Ticari", "Ticari"),
    KLASIK("Klasik & Koleksiyon", "Klasik"),
    SPOR_LUKS("Spor & Lüks", "Spor/Lüks")
}

@Serializable
enum class VehicleBodyStyle(val label: String) {
    KLASIK_KUTU("Klasik Kutu"), KLASIK_YUVARLAK("Klasik Retro"),
    HATCHBACK_ESKI("Klasik Hatchback"), HATCHBACK_YENI("Modern Hatchback"), HATCHBACK_SPOR("Hot-Hatch"),
    SEDAN_KOMPAKT("Kompakt Sedan"), SEDAN_AILE("Aile Sedan"), SEDAN_EXEC("Makam Sedan"),
    SUV_CROSSOVER("Şehir Crossover"), SUV_COMPACT("Kompakt SUV"), SUV_LUX("Lüks SUV"),
    PANELVAN_KOMPAKT("Kompakt Panelvan"), PANELVAN("Panelvan"), PIKAP("Pikap"),
    COUPE("Spor Coupe"), SUPERCAR("Süper Spor")
}

@Serializable
enum class FuelType(val label: String) {
    BENZIN("Benzin"), DIZEL("Dizel"), LPG("Benzin/LPG"), HIBRIT("Hibrit"), ELEKTRIK("Elektrik")
}

@Serializable
enum class TransmissionType(val label: String) {
    MANUEL("Manuel"), OTOMATIK("Otomatik")
}

@Serializable
enum class PartZone(val label: String) {
    KAPUT("Kaput"),
    TAVAN("Tavan"),
    SAG_YAN("Sağ Yan"),
    SOL_YAN("Sol Yan"),
    BAGAJ("Bagaj"),
    SASE("Şase"),
    MOTOR("Motor"),
    SANZIMAN("Şanzıman")
}

@Serializable
enum class PartCondition(val label: String, val valuePenalty: Double) {
    ORIJINAL("Orijinal", 0.0),
    LOKAL_BOYALI("Lokal Boyalı", 0.03),
    BOYALI("Boyalı", 0.06),
    DEGISEN("Değişen", 0.11),
    ISLEMLI("İşlemli", 0.18)
}

@Serializable
enum class HiddenFlawType(val label: String, val penaltyRate: Double, val severity: Int) {
    KM_DUSURULMUS("Kilometre Düşürülmüş", 0.14, 3),
    SASE_ISLEMLI("Şase İşlemli", 0.18, 4),
    YUKSEK_TRAMER("Gizli Yüksek Tramer", 0.12, 2),
    SANZIMAN_ARIZASI("Şanzıman Arızası", 0.15, 3)
}

@Serializable
enum class AcquisitionChannel(val label: String) {
    OTO_PAZARI("Oto Pazarı"),
    IHALE("İhale"),
    ICRA_BANKA("İcra / Banka"),
    ACIL_NAKIT("Acil Nakit"),
    KONSINYE("Konsinye")
}

@Serializable
enum class CarModType(val label: String, val description: String) {
    DETAYLI_TEMIZLIK("Detaylı Temizlik", "İç-dış kuaför, pasta cila ve motor temizliği"),
    GOCUK_DUZELTME("Boyasız Göçük", "Kaporta göçüklerini orijinal boyayla düzeltme"),
    BOYA_KAPORTA("Boya & Kaporta", "Boyalı ve değişen dış panelleri yenileme"),
    MOTOR_REVIZYON("Motor & Şanzıman", "Ağır bakım, revizyon ve gizli mekanik onarım"),
    EKSPERTIZ_SERTIFIKA("Kurumsal Sertifika", "Alıcı güvenini artıran resmi ekspertiz raporu"),
    SPOR_PAKET("Spor Paket Modifiye", "Jant, yay, difüzör ve yazılım paketi")
}

@Serializable
enum class SellerArchetype(
    val label: String,
    val basePatience: Int,
    val flexibility: Double,
    val flawSensitivity: Double
) {
    ACILCI("Acilci", 72, 0.16, 1.35),
    TITIZ_MEMUR("Titiz Memur", 62, 0.08, 1.25),
    USTA_ALSATCI("Usta Al-Satçı", 54, 0.07, 0.90),
    PAZARLIKCI_DAYI("Pazarlıkçı Dayı", 85, 0.13, 1.15),
    KOLEKSIYONCU("Koleksiyoncu", 58, 0.09, 1.40),
    FILO_YONETICISI("Filo Yöneticisi", 68, 0.12, 1.10)
}

@Serializable
enum class Season(val label: String) {
    ILKBAHAR("İlkbahar"),
    YAZ("Yaz"),
    SONBAHAR("Sonbahar"),
    KIS("Kış")
}

@Serializable
enum class CareerTier(
    val level: Int,
    val title: String,
    val capacity: Int,
    val dailyRent: Long,
    val workshopDiscount: Double,
    val upgradeCost: Long,
    val requiredReputation: Double,
    val requiredSales: Int
) {
    SOKAK_ALSATCISI(1, "Sokak Al-Satçısı", 2, 1_200L, 0.0, 0L, 0.0, 0),
    MAHALLE_GALERISI(2, "Mahalle Galerisi", 4, 3_500L, 0.12, 220_000L, 3.6, 3),
    OTO_CENTER_SHOWROOM(3, "Oto Center Showroom", 8, 9_500L, 0.20, 850_000L, 4.0, 10),
    LUKS_ITHALAT_FILOSU(4, "Lüks & İthalat Filosu", 15, 22_000L, 0.28, 2_400_000L, 4.4, 22),
    OTOMOTIV_IMPARATORLUGU(5, "Otomotiv İmparatorluğu", Int.MAX_VALUE, 48_000L, 0.35, 6_500_000L, 4.7, 40)
}

@Serializable
enum class CrisisOption(val label: String, val summary: String) {
    ACIL_TOPTANCI_DEVRI("Acil Toptancı Devri", "En değerli aracı %72 fiyattan devredip borcu kapat"),
    YUKSEK_FAIZLI_YAPILANDIRMA("Yüksek Faizli Yapılandırma", "Açığı + ₺80.000 işletme nakdini 20 güne yay"),
    KONSINYE_KOMISYON_ISI("Konsinye Komisyon İşi", "Sermayesiz emanet araç satışından hızlı komisyon al")
}

@Serializable
data class CarSpec(
    val id: String,
    val brand: String,
    val model: String,
    val segment: VehicleSegment,
    val basePrice: Long,
    val minYear: Int,
    val maxYear: Int,
    val fuel: FuelType,
    val transmission: TransmissionType,
    val engineDesc: String,
    val bodyStyle: VehicleBodyStyle
)

@Serializable
data class CarInstance(
    val uid: String,
    val specId: String,
    val brand: String,
    val model: String,
    val segment: VehicleSegment,
    val year: Int,
    val fuel: FuelType,
    val transmission: TransmissionType,
    val engineDesc: String,
    val colorHex: Long,
    val colorName: String,
    val disclosedKm: Int,
    val actualKm: Int,
    val disclosedTramer: Long,
    val actualTramer: Long,
    val disclosedParts: Map<PartZone, PartCondition>,
    val actualParts: Map<PartZone, PartCondition>,
    val hiddenFlaws: List<HiddenFlawType>,
    val inspected: Boolean = false,
    val canInspect: Boolean = true,
    val inspectionFee: Long = 8_500L,
    val cleaningLevel: Int = 55,
    val mechanicalLevel: Int = 65,
    val hasCertificate: Boolean = false,
    val hasSportPackage: Boolean = false,
    val appliedMods: List<CarModType> = emptyList(),
    val purchasePrice: Long = 0L,
    val listingPrice: Long = 0L,
    val isListedForSale: Boolean = false,
    val isConsignment: Boolean = false,
    val consignmentCommission: Long = 0L,
    val channel: AcquisitionChannel = AcquisitionChannel.OTO_PAZARI,
    val acquiredDay: Int = 1,
    val hiddenFlawDisclosedOnSale: Boolean = true,
    val storyTags: List<CarStoryTag> = emptyList(),
    val revealedStories: List<CarStoryTag> = emptyList(),
    val checksDone: List<InspectionCheck> = emptyList(),
    val proPackage: ProInspectionPackage? = null,
    val insightPoints: Int = 0,
    val expensesSpent: Long = 0L,
    val transitUntilMs: Long = 0L,
    val workshopUntilMs: Long = 0L
)

@Serializable
data class MarketListing(
    val id: String,
    val car: CarInstance,
    val askingPrice: Long,
    val sellerName: String,
    val archetype: SellerArchetype,
    val expiresOnDay: Int,
    val note: String,
    val title: String = "",
    val description: String = "",
    val persona: PersonaType = PersonaType.PAZARLIKCI_DAYI,
    val claims: List<SellerClaim> = emptyList(),
    val isFlash: Boolean = false,
    val flashExpiresAtMs: Long = 0L,
    val sellerPatience: Int = 100,
    val scheduled: Boolean = false,
    val callLog: List<CallMessage> = emptyList(),
    val askedTopics: List<CallTopic> = emptyList(),
    val talkUsed: Boolean = false,
    val callBlocked: Boolean = false,
    val isNew: Boolean = false,
    val proLieBonus: Boolean = false
)

@Serializable
data class VipOrder(
    val id: String,
    val clientName: String,
    val segment: VehicleSegment,
    val minYear: Int,
    val maxKm: Int,
    val requiresCleanChassis: Boolean,
    val requiresInspected: Boolean,
    val payoutMultiplier: Double,
    val bonusCash: Long,
    val expiresOnDay: Int
)

@Serializable
data class BuyerOffer(
    val id: String,
    val carUid: String,
    val buyerName: String,
    val archetype: SellerArchetype,
    val offerPrice: Long,
    val expiresOnDay: Int,
    val persona: PersonaType = PersonaType.AILE_BABASI,
    val tradeInCar: CarInstance? = null,
    val tradeInValue: Long = 0L,
    val cashTopUp: Long = 0L,
    val isRivalBulk: Boolean = false
)

@Serializable
data class MarketEvent(
    val id: String,
    val title: String,
    val summary: String,
    val segmentMultipliers: Map<VehicleSegment, Double> = emptyMap(),
    val fuelMultipliers: Map<FuelType, Double> = emptyMap(),
    val workshopCostMultiplier: Double = 1.0,
    val inspectionFeeMultiplier: Double = 1.0,
    val buyerDemandMultiplier: Double = 1.0,
    val startedDay: Int = 1,
    val durationDays: Int = 5
)

@Serializable
data class LoanState(
    val id: String,
    val label: String,
    val remainingPrincipal: Long,
    val dailyInstallment: Long,
    val remainingDays: Int,
    val interestRatePercent: Double
)

@Serializable
data class StaffState(
    val salesAdvisors: Int = 0,
    val branches: Int = 0,
    val fleetUnits: Int = 0
)

@Serializable
data class PendingDispute(
    val id: String,
    val carTitle: String,
    val resolveDay: Int,
    val refundCost: Long,
    val reputationPenalty: Double,
    val reason: String
)

@Serializable
data class DailyLedgerEntry(
    val day: Int,
    val season: Season,
    val cashEnd: Long,
    val netChange: Long,
    val income: Long,
    val expenses: Long,
    val eventTitle: String
)

@Serializable
data class GameSaveState(
    val initialized: Boolean = false,
    val playerName: String = "Kaan",
    val galleryName: String = "Anadolu Oto Galeri",
    val cash: Long = 350_000L,
    val reputation: Double = 3.5,
    val day: Int = 1,
    val season: Season = Season.ILKBAHAR,
    val tier: CareerTier = CareerTier.SOKAK_ALSATCISI,
    val totalSalesCount: Int = 0,
    val totalProfit: Long = 0L,
    val weeklyProfitAccumulator: Long = 0L,
    val inventory: List<CarInstance> = emptyList(),
    val listings: List<MarketListing> = emptyList(),
    val vipOrders: List<VipOrder> = emptyList(),
    val buyerOffers: List<BuyerOffer> = emptyList(),
    val activeEvent: MarketEvent? = null,
    val loans: List<LoanState> = emptyList(),
    val staff: StaffState = StaffState(),
    val pendingDisputes: List<PendingDispute> = emptyList(),
    val ledger: List<DailyLedgerEntry> = emptyList(),
    val newsFeed: List<String> = emptyList(),
    val crisisActive: Boolean = false,
    val ethicsScore: Int = 100,
    val nextIdCounter: Long = 1L,
    val todaySalesProfit: Long = 0L,
    val todaySalesCount: Int = 0
)

enum class NavTab(val label: String) {
    GALERI("Galeri"),
    PAZAR("Pazar"),
    SANAYI("Sanayi"),
    KARIYER("Kariyer")
}

enum class MarketChannelTab(val label: String) {
    OTO_PAZARI("Oto Pazarı"),
    IHALE("İhale"),
    ICRA_BANKA("İcra"),
    ACIL_NAKIT("Acil"),
    VIP("VIP")
}
