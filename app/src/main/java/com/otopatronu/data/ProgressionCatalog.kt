package com.otopatronu.data

import android.content.Context

data class EquipmentItem(
    val id: String,
    val title: String,
    val description: String,
    val requiredLevel: Int,
    val price: Long,
    val benefitBadge: String
)

data class SkillItem(
    val id: String,
    val title: String,
    val description: String,
    val requiredLevel: Int,
    val costPoints: Int = 1
)

object ProgressionCatalog {
    val equipmentList: List<EquipmentItem> = listOf(
        EquipmentItem(
            id = "boya_olcer",
            title = "Boya Kalınlık Ölçer",
            description = "Panel panel gerçeği ölçer. 'Boyasız' lafı artık senin için bir iddia değil, bir test.",
            requiredLevel = 1,
            price = 35_000L,
            benefitBadge = "Ekspertizde mikron teyidi"
        ),
        EquipmentItem(
            id = "galeri_ruhsati",
            title = "Galericilik Ruhsatı",
            description = "Resmî sorgu yetkisi: tramer, haciz, sahiplik zinciri. SarıSite üst segment filtreleri açılır.",
            requiredLevel = 2,
            price = 65_000L,
            benefitBadge = "VIP & resmi sorgu"
        ),
        EquipmentItem(
            id = "obd_cihazi",
            title = "OBD Cihazı",
            description = "Elektroniğin günlüğünü okur: arıza kayıtları ve kilometre oynaması anında ortaya çıkar.",
            requiredLevel = 2,
            price = 95_000L,
            benefitBadge = "KM & arıza tespiti"
        ),
        EquipmentItem(
            id = "takim_cantasi",
            title = "Premium Takım Çantası",
            description = "Tüm sanayi tamirleri %10 ucuzlar. İyi alet yarı ustalıktır.",
            requiredLevel = 3,
            price = 140_000L,
            benefitBadge = "%10 Sanayi indirimi"
        ),
        EquipmentItem(
            id = "pro_lift",
            title = "Profesyonel Lift",
            description = "Aracın altını görürsün: şase, pas, yürüyen aksam. Gerçek orada saklanır.",
            requiredLevel = 3,
            price = 210_000L,
            benefitBadge = "Şase & alt takım kontrolü"
        ),
        EquipmentItem(
            id = "cekici",
            title = "Oto Çekici",
            description = "Aldığın araçlar dükkâna anında gelir. İcra ve ağır fırsat ihalelerinde avantaj sağlar.",
            requiredLevel = 4,
            price = 320_000L,
            benefitBadge = "Hızlı teslimat"
        ),
        EquipmentItem(
            id = "endoskop",
            title = "Endoskopik Kamera",
            description = "Görünmeyen köşelere bakar: motor içi ve her kontrol bir seviye daha derin bilgi verir.",
            requiredLevel = 5,
            price = 480_000L,
            benefitBadge = "Derin motor taraması"
        )
    )

    val skillList: List<SkillItem> = listOf(
        SkillItem("usta_kulagi", "Usta Kulağı", "Motor sesinden arıza duyarsın. Ekspertiz öncesi risk sezgin güçlenir.", 1),
        SkillItem("test_pilotu", "Test Pilotu", "Şanzıman, fren ve ön takım sorunlarını sürüşte yakalarsın.", 2),
        SkillItem("teshisci", "Teşhisçi", "Bulduğun arızanın ağırlığını ve tamir maliyetini daha net görürsün.", 2),
        SkillItem("boya_gozu", "Boya Gözü", "Göz kontrolünde boyalı veya macunlu paneli çıplak gözle sezersin.", 3),
        SkillItem("saat_hafiyesi", "Saat Hafiyesi", "Kilometre düşürülmüşse içine doğar; şüpheli ilanları ayırt edersin.", 4),
        SkillItem("hikaye_avcisi", "Hikâye Avcısı", "Her ekspertizde aracın geçmişinden pazarlık kozu çıkarırsın.", 5)
    )

    fun totalSkillPointsEarned(save: GameSaveState): Int =
        (save.tier.level - 1) + (save.totalSalesCount / 2) + 1
}

class V3ProgressStore(context: Context) : ProgressStorage {
    private val prefs = context.getSharedPreferences("oto_patronu_v3", Context.MODE_PRIVATE)

    fun loadOwnedEquipment(): Set<String> =
        prefs.getStringSet("owned_equipment", emptySet())?.toSet() ?: emptySet()

    fun saveOwnedEquipment(ids: Set<String>) {
        prefs.edit().putStringSet("owned_equipment", ids).apply()
    }

    fun loadUnlockedSkills(): Set<String> =
        prefs.getStringSet("unlocked_skills", emptySet())?.toSet() ?: emptySet()

    fun saveUnlockedSkills(ids: Set<String>) {
        prefs.edit().putStringSet("unlocked_skills", ids).apply()
    }

    fun loadFavorites(): Set<String> =
        prefs.getStringSet("favorite_listings", emptySet())?.toSet() ?: emptySet()

    fun saveFavorites(ids: Set<String>) {
        prefs.edit().putStringSet("favorite_listings", ids).apply()
    }

    override fun loadProgress(): StoredProgress = StoredProgress(
        ownedEquipment = loadOwnedEquipment().toList(),
        unlockedSkills = loadUnlockedSkills().toList(),
        favorites = loadFavorites().toList()
    )

    override fun saveProgress(progress: StoredProgress) {
        prefs.edit()
            .putStringSet("owned_equipment", progress.ownedEquipment.toSet())
            .putStringSet("unlocked_skills", progress.unlockedSkills.toSet())
            .putStringSet("favorite_listings", progress.favorites.toSet())
            .apply()
    }

    override fun clearAll() {
        prefs.edit().clear().apply()
    }
}
