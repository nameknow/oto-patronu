package com.otopatronu.data

import kotlin.random.Random

data class SellerQuestion(val key: String, val label: String, val prompt: String)

data class QuestionAnswer(
    val sellerReply: String,
    val caughtLie: Boolean,
    val lieDetail: String? = null
)

object DialogueBank {
    val buyQuestions: List<SellerQuestion> = listOf(
        SellerQuestion("boya", "Boya / Değişen?", "Abi araçta boya, değişen veya şase işlemi var mı?"),
        SellerQuestion("km", "KM Orijinal mi?", "Kilometre orijinal mi, geçmiş muayene kayıtları tutuyor mu?"),
        SellerQuestion("mekanik", "Motor / Şanzıman?", "Motor, şanzıman ve yürüyende masraf çıkaracak bir şey var mı?"),
        SellerQuestion("sebep", "Neden Satıyorsun?", "Hayırdır, aracı neden satıyorsun? Acil bir durum mu var?")
    )

    fun listingNote(archetype: SellerArchetype, car: CarInstance, rng: Random): String {
        val pool = when (archetype) {
            SellerArchetype.ACILCI -> listOf(
                "Ev peşinatı için acil satılık, bugün gelene güzellik yaparım.",
                "Yurt dışına çıkıyorum, hafta sonuna kadar gitmesi lazım.",
                "Acil nakit ihtiyacı! Piyasanın altında bıraktım, ilk gelen alır.",
                "Borç kapatacağım, nakit ciddi alıcıyla hemen noter yaparız."
            )
            SellerArchetype.TITIZ_MEMUR -> listOf(
                "Emekli öğretmenden, kapalı garajda yatmış, sigara içilmedi.",
                "İlk sahibiyim, yedek anahtarı ve kitapçıkları duruyor.",
                "Sadece hafta sonu ailece binildi, tüm bakımları faturalı.",
                "Memurdan temiz, okul-ev arası kullanıldı, tek elden."
            )
            SellerArchetype.USTA_ALSATCI -> listOf(
                "Sanayide kendi ustamız baktı, bin git masrafsız araç.",
                "Takas olur, üste nakit alacağım temiz araçlarla değerlendirilir.",
                "Pasta cila yeni yapıldı, ekspere açık, alıcısına şimdiden hayırlı olsun.",
                "Dosta gider temizlikte, ciddi alıcılar yazsın."
            )
            SellerArchetype.PAZARLIKCI_DAYI -> listOf(
                "Pazarlık sünnettir ama ölücüler hiç zahmet etmesin.",
                "Aracım boncuk gibi, kapıdan çevirecek tekliflerle gelmeyin.",
                "Gözüm gibi baktım yeğenim, değerini bilene veririm.",
                "Bu temizlikte emsali yok, araç başında ufak ikram olur."
            )
            SellerArchetype.KOLEKSIYONCU -> listOf(
                "Orijinallik öncelikli, koleksiyonluk kondisyonda muhafaza edildi.",
                "Tüm parçaları fabrika çıkışı, meraklısına özel araç.",
                "Kapalı otoparkta branda altında saklandı, eşine az rastlanır.",
                "Kıymetini bilen bir galeriye gitmesini isterim."
            )
            SellerArchetype.FILO_YONETICISI -> listOf(
                "Kurumsal şirket aracı, tüm periyodik bakımları yetkili serviste.",
                "Filo yenileme nedeniyle satışta, faturalı ve düzenli kayıtlı.",
                "Uzun yol ağırlıklı kullanıldı, lastikler yeni değişti.",
                "Şirket portföyünden devir, hızlı satış öncelikli."
            )
        }
        val base = pool[rng.nextInt(pool.size)]
        return if (car.segment == VehicleSegment.KLASIK) "Klasik tutkununa: $base" else base
    }

    fun buyGreeting(archetype: SellerArchetype): String = when (archetype) {
        SellerArchetype.ACILCI -> "Hoş geldin, vaktim dar. Nakit hazırsa makul bir yerde el sıkışalım."
        SellerArchetype.TITIZ_MEMUR -> "Merhaba, aracın her evrakı tam. Soruların varsa çekinmeden sor."
        SellerArchetype.USTA_ALSATCI -> "Hoş geldin patron, araç ortada. Piyasayı ikimiz de biliyoruz."
        SellerArchetype.PAZARLIKCI_DAYI -> "Gel bakalım yeğenim, çayın hazır. Önce aracı konuşalım, sonra fiyat."
        SellerArchetype.KOLEKSIYONCU -> "Merhaba, bu aracı herkese vermem. Gerçek değerini konuşalım."
        SellerArchetype.FILO_YONETICISI -> "İyi günler, şirket prosedürü gereği net teklif üzerinden ilerleyelim."
    }

    fun sellGreeting(archetype: SellerArchetype): String = when (archetype) {
        SellerArchetype.ACILCI -> "Hemen bugün araç almam lazım, fiyat uyarsa notere geçelim."
        SellerArchetype.TITIZ_MEMUR -> "Aracı uzun süre bineceğim, temizse bütçemi biraz zorlayabilirim."
        SellerArchetype.USTA_ALSATCI -> "Ben de piyasadanım, bana geliş fiyatından biraz bırak anlaşalım."
        SellerArchetype.PAZARLIKCI_DAYI -> "Araç fena değil ama fiyatı şişirmişsin, biraz kır bakalım."
        SellerArchetype.KOLEKSIYONCU -> "Kondisyonu çok ilgimi çekti, belgeleri tamsa iyi rakam veririm."
        SellerArchetype.FILO_YONETICISI -> "Şirket için değerlendiriyoruz, makul bir teklifim masada."
    }

    fun answerQuestion(questionKey: String, archetype: SellerArchetype, car: CarInstance?): QuestionAnswer {
        if (car == null) {
            return QuestionAnswer("Araç hakkında bildiğim her şeyi ilana yazdım.", false)
        }
        val revealed = com.otopatronu.engine.InspectionEngine.effectiveRevealedFlaws(car)
        val hasChassisFlaw = car.hiddenFlaws.contains(HiddenFlawType.SASE_ISLEMLI)
        val hasKmFlaw = car.hiddenFlaws.contains(HiddenFlawType.KM_DUSURULMUS)
        val hasGearFlaw = car.hiddenFlaws.contains(HiddenFlawType.SANZIMAN_ARIZASI)
        val hasTramerFlaw = car.hiddenFlaws.contains(HiddenFlawType.YUKSEK_TRAMER)

        return when (questionKey) {
            "boya" -> when {
                HiddenFlawType.SASE_ISLEMLI in revealed -> QuestionAnswer(
                    "Şey... sadece garajdan çıkarken hafif sürttü sanıyordum, eksper şase dedi demek!",
                    caughtLie = true,
                    lieDetail = "Şase işlemi gizlenmişti"
                )
                hasChassisFlaw || hasTramerFlaw -> QuestionAnswer(
                    "Önemli bir kazası yok ya, park halinde ufak sürtme oldu o kadar. (Gözlerini kaçırdı)",
                    caughtLie = false
                )
                else -> QuestionAnswer(
                    "İlanda ne yazıyorsa o. İstediğin ekspere sokabilirsin, içim rahat.",
                    caughtLie = false
                )
            }
            "km" -> when {
                HiddenFlawType.KM_DUSURULMUS in revealed -> QuestionAnswer(
                    "Ben aldığımda böyleydi vallahi, benden önceki sahibi oynamış olabilir...",
                    caughtLie = true,
                    lieDetail = "Kilometre düşürülmüş çıktı"
                )
                hasKmFlaw -> QuestionAnswer(
                    "Km kesin orijinaldir... gerçi son muayene kağıdını evde unutmuşum. (Tereddüt etti)",
                    caughtLie = false
                )
                else -> QuestionAnswer(
                    "Kilometre kesinlikle orijinal, uzun yolda temiz yapıldı.",
                    caughtLie = false
                )
            }
            "mekanik" -> when {
                HiddenFlawType.SANZIMAN_ARIZASI in revealed -> QuestionAnswer(
                    "Geçişlerde bazen hafif vuruntu yapıyordu doğru, fiyattan düşelim o zaman.",
                    caughtLie = true,
                    lieDetail = "Şanzıman arızası saklanmıştı"
                )
                hasGearFlaw -> QuestionAnswer(
                    "Motor saat gibi! Vites geçişleri soğukken azıcık sert ama hepsinde öyle. (Şüpheli)",
                    caughtLie = false
                )
                else -> QuestionAnswer(
                    "Yağı, filtresi yeni değişti. Motor ve şanzımanda tık ses yok.",
                    caughtLie = false
                )
            }
            else -> when (archetype) {
                SellerArchetype.ACILCI -> QuestionAnswer(
                    "Açık konuşayım, bu hafta nakit bulmam şart. İyi bir teklif verirsen kırmam.",
                    caughtLie = false
                )
                SellerArchetype.PAZARLIKCI_DAYI -> QuestionAnswer(
                    "Model yükselteceğim yeğenim, yoksa satılacak araba değil.",
                    caughtLie = false
                )
                else -> QuestionAnswer(
                    "Yeni araç siparişi verdik, bunu elden çıkarmamız gerekiyor.",
                    caughtLie = false
                )
            }
        }
    }

    fun micronReading(cond: PartCondition): String = when (cond) {
        PartCondition.ORIJINAL -> "115 μm"
        PartCondition.LOKAL_BOYALI -> "185 μm"
        PartCondition.BOYALI -> "265 μm"
        PartCondition.DEGISEN -> "130 μm (Sök-Tak)"
        PartCondition.ISLEMLI -> "440 μm (Macun)"
    }
}
