package com.otopatronu.data

import kotlinx.serialization.Serializable

@Serializable
enum class CarStoryTag(
    val label: String,
    val detail: String,
    val valueMultiplier: Double,
    val demandBonus: Double,
    val positive: Boolean
) {
    ILK_SAHIBINDEN(
        "İlk Sahibinden",
        "Tek elden kullanılmış, sahiplik zinciri temiz.",
        1.05, 0.10, true
    ),
    MAKAMDAN_CIKMA(
        "Makamdan Çıkma",
        "Şoförlü uzun yol ağırlıklı, iç kozmetik çok diri.",
        1.06, 0.12, true
    ),
    UZUN_SURE_YATMIS(
        "Uzun Süre Yatmış",
        "Kapalı otoparkta beklemiş; sıvı ve lastik kontrolü ister.",
        0.96, -0.02, false
    ),
    SERVIS_DEFTERI_DOLU(
        "Servis Defteri Dolu",
        "Tüm periyodik bakımlar yetkili serviste işlenmiş.",
        1.05, 0.11, true
    ),
    AGIR_BAKIMI_YENI(
        "Ağır Bakımı Yeni",
        "Triger, baskı-balata ve fren seti yeni değişmiş.",
        1.04, 0.08, true
    ),
    FILODAN_CIKMA(
        "Filodan Çıkma",
        "Kurumsal kiralama geçmişi var, çok kullanıcı görmüş.",
        0.93, -0.08, false
    ),
    TAKSIDEN_CIKMA(
        "Taksiden Çıkma",
        "Ticari geçmişli, mekanik yorgunluk ve sarı boya riski yüksek.",
        0.84, -0.16, false
    )
}

@Serializable
enum class ClaimTopic(val label: String) {
    KM("Kilometre"),
    BOYA_KAPORTA("Boya / Kaporta"),
    MOTOR("Motor / Mekanik"),
    TRAMER("Tramer / Hasar"),
    GECMIS("Araç Geçmişi")
}

@Serializable
enum class ClaimStatus(val label: String) {
    UNVERIFIED("Doğrulanmadı"),
    VERIFIED("Doğrulandı"),
    LIE("Yalan Çıktı")
}

@Serializable
data class SellerClaim(
    val id: String,
    val topic: ClaimTopic,
    val statement: String,
    val truthful: Boolean,
    val status: ClaimStatus = ClaimStatus.UNVERIFIED,
    val source: String = "İlan"
)

@Serializable
enum class InspectionCheck(
    val label: String,
    val shortHint: String,
    val requirementId: String?,
    val requiresSkill: Boolean,
    val confidenceGain: Int
) {
    GOZ("Göz Kontrolü", "Dış kaporta, renk tonu ve macun izi taraması", null, false, 12),
    MOTOR_DINLE("Motoru Dinle", "Rölanti sesi, üfleme ve mekanik titreşim kontrolü", "usta_kulagi", true, 12),
    BOYA_OLCER("Boya Kalınlık Ölçer", "Tüm dış panellerin mikron ölçümü ve sök-tak teyidi", "boya_olcer", false, 18),
    OBD("OBD Tarama", "Beyin kayıtları, gerçek KM ve gizli arıza kodları", "obd_cihazi", false, 20),
    TEST_SURUSU("Test Sürüşü", "Şanzıman geçişi, fren tepkisi ve ön takım kontrolü", "test_pilotu", true, 12),
    LIFT("Liftte Bak", "Şase kolları, alt takım, pas ve yağ kaçağı kontrolü", "pro_lift", false, 16),
    EVRAK("Evrak & Tramer Sorgu", "Resmî tramer, sahiplik zinciri ve araç hikâyesi", "galeri_ruhsati", false, 16)
}

@Serializable
enum class ProInspectionPackage(
    val label: String,
    val summary: String,
    val priceMultiplier: Double,
    val confidenceFloor: Int
) {
    TEMEL("Temel Paket", "Dış kaporta mikronları ve kilometre teyidi", 0.60, 42),
    TAM("Tam Paket", "Tüm 8 bölge, şase, motor, şanzıman ve tramer raporu", 1.00, 78),
    PREMIUM("Premium Paket", "Tam rapor + sahiplik zinciri ve tüm hikâye kayıtları", 1.45, 96)
}

@Serializable
enum class CallTopic(val label: String, val patienceCost: Int, val claimTopic: ClaimTopic?) {
    KM("Kilometre", 12, ClaimTopic.KM),
    KAPORTA("Kaporta & Boya", 14, ClaimTopic.BOYA_KAPORTA),
    MOTOR("Motor & Mekanik", 12, ClaimTopic.MOTOR),
    SANZIMAN("Şanzıman", 12, ClaimTopic.MOTOR),
    EVRAK("Evrak & Hasar", 14, ClaimTopic.TRAMER),
    GECMIS("Araç Geçmişi", 12, ClaimTopic.GECMIS),
    SATIS_SEBEBI("Satış Sebebi", 10, null),
    MUHABBET("Muhabbet", 0, null)
}

@Serializable
enum class TalkOption(val label: String, val prompt: String) {
    MEMLEKET("Memleket & Trafik", "Abi trafik malum, hangi semttesiniz? Aracı nerede kullandınız?"),
    PIYASA("Piyasa Sohbeti", "Bu kasa son dönemde iyi tutuluyor, temizini bulmak zor oldu."),
    AILE("Aile & Yeni Araç", "Hayırlı olsun şimdiden, bunu verince yerine ne düşünüyorsunuz?"),
    USTA("Sanayi & Bakım", "Ben de sanayiden gelmeyim abi, bakımlı arabanın kıymetini bilirim.")
}

@Serializable
data class CallMessage(
    val speaker: String,
    val text: String,
    val isPlayer: Boolean = false,
    val isHint: Boolean = false
)

@Serializable
enum class PersonaType(
    val label: String,
    val roleTitle: String,
    val archetype: SellerArchetype,
    val honestyRate: Double,
    val favoriteTalk: TalkOption,
    val isBuyerOnly: Boolean = false
) {
    EMEKLI_MEMUR("Emekli Memur", "Emekli Öğretmen", SellerArchetype.TITIZ_MEMUR, 0.90, TalkOption.AILE),
    ACELECI_ESNAF("Aceleci Esnaf", "Toptancı Esnaf", SellerArchetype.ACILCI, 0.65, TalkOption.PIYASA),
    OLUCU_ALICI("Ölücü Alıcı", "Sıkı Pazarlıkçı", SellerArchetype.PAZARLIKCI_DAYI, 0.70, TalkOption.PIYASA, true),
    KOLEKSIYONCU("Koleksiyoncu", "Klasik Tutkunu", SellerArchetype.KOLEKSIYONCU, 0.88, TalkOption.USTA),
    GALERI_KURDU("Galeri Kurdu", "Eski Oto Al-Satçı", SellerArchetype.USTA_ALSATCI, 0.50, TalkOption.USTA),
    ILK_ARABA_GENCI("İlk Araba Genci", "Genç Mühendis", SellerArchetype.ACILCI, 0.85, TalkOption.PIYASA, true),
    PAZARLIKCI_DAYI("Pazarlıkçı Dayı", "Mahalle Eskisi", SellerArchetype.PAZARLIKCI_DAYI, 0.68, TalkOption.MEMLEKET),
    FILO_MUDURU("Filo Müdürü", "Kurumsal Yönetici", SellerArchetype.FILO_YONETICISI, 0.82, TalkOption.PIYASA),
    GURBETCI("Gurbetçi", "Yurt Dışı Dönüşü", SellerArchetype.ACILCI, 0.78, TalkOption.MEMLEKET),
    TAKSICI("Eski Taksici", "Ticari Şoför", SellerArchetype.USTA_ALSATCI, 0.45, TalkOption.USTA),
    TITIZ_DOKTOR("Titiz Doktor", "Uzman Hekim", SellerArchetype.TITIZ_MEMUR, 0.92, TalkOption.AILE),
    MIRASCI("Mirasçı Aile", "Hızlı Devir Sahibi", SellerArchetype.ACILCI, 0.74, TalkOption.AILE),
    AILE_BABASI("Aile Babası", "Geniş Aile Alıcısı", SellerArchetype.TITIZ_MEMUR, 0.86, TalkOption.AILE, true)
}

@Serializable
data class SoldCarRecord(
    val id: String,
    val day: Int,
    val brand: String,
    val model: String,
    val year: Int,
    val segment: VehicleSegment,
    val purchasePrice: Long,
    val expenses: Long,
    val salePrice: Long,
    val netProfit: Long,
    val buyerName: String,
    val wasTradeIn: Boolean = false
)

@Serializable
data class CareerBackup(
    val version: Int = 4,
    val exportedAtMs: Long = 0L,
    val save: GameSaveState,
    val salesHistory: List<SoldCarRecord> = emptyList(),
    val ownedEquipment: List<String> = emptyList(),
    val unlockedSkills: List<String> = emptyList(),
    val favorites: List<String> = emptyList()
)

data class LiveNotification(
    val id: String,
    val title: String,
    val subtitle: String,
    val actionLabel: String,
    val createdAtMs: Long,
    val targetCarUid: String? = null,
    val targetListingId: String? = null,
    val isAlert: Boolean = false
)

data class DailyRecapSummary(
    val completedDay: Int,
    val newDay: Int,
    val season: Season,
    val rentExpense: Long,
    val staffExpense: Long,
    val loanExpense: Long,
    val passiveIncome: Long,
    val salesCount: Int,
    val salesProfit: Long,
    val netChange: Long,
    val eventHeadline: String,
    val weeklyTaxExpense: Long = 0L,
    val disputeExpense: Long = 0L
)

data class HapticSignal(
    val id: Long,
    val strong: Boolean = false
)

enum class SoundEvent {
    CLICK,
    DEAL_SUCCESS,
    INSPECTION_ALERT,
    ERROR
}

data class SoundSignal(
    val id: Long,
    val event: SoundEvent
)
