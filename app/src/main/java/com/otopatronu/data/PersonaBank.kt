package com.otopatronu.data

import kotlin.random.Random

object PersonaBank {
    val sellerPersonas: List<PersonaType> = PersonaType.entries.filter { !it.isBuyerOnly }
    val buyerPersonas: List<PersonaType> = PersonaType.entries.filter {
        it.isBuyerOnly || it in setOf(
            PersonaType.KOLEKSIYONCU,
            PersonaType.GALERI_KURDU,
            PersonaType.FILO_MUDURU,
            PersonaType.TITIZ_DOKTOR,
            PersonaType.PAZARLIKCI_DAYI,
            PersonaType.ACELECI_ESNAF
        )
    }

    val rivalNames: List<String> = listOf(
        "Kurnaz Kemal",
        "Ağırbaşlı Selim",
        "Patron Hakan"
    )

    fun pickSellerPersona(archetype: SellerArchetype, rng: Random): PersonaType {
        val matching = sellerPersonas.filter { it.archetype == archetype }
        return if (matching.isNotEmpty()) matching[rng.nextInt(matching.size)]
        else sellerPersonas[rng.nextInt(sellerPersonas.size)]
    }

    fun pickBuyerPersona(archetype: SellerArchetype, rng: Random): PersonaType {
        val matching = buyerPersonas.filter { it.archetype == archetype }
        return if (matching.isNotEmpty()) matching[rng.nextInt(matching.size)]
        else buyerPersonas[rng.nextInt(buyerPersonas.size)]
    }

    fun phoneGreeting(persona: PersonaType, sellerName: String, carLabel: String): String = when (persona) {
        PersonaType.EMEKLI_MEMUR -> "Alo, buyurun ben $sellerName. $carLabel için aradınız sanırım, sakin sakin konuşalım."
        PersonaType.ACELECI_ESNAF -> "Alo buyur kardeşim, dükkan kalabalık! $carLabel duruyor, ne soracaksan hızlı sor."
        PersonaType.KOLEKSIYONCU -> "Merhaba, $sellerName konuşuyor. $carLabel gerçekten anlayan birine gitsin istiyorum."
        PersonaType.GALERI_KURDU -> "Alo patron, hoş geldin. $carLabel hazır, neyi merak ediyorsan sor bakalım."
        PersonaType.PAZARLIKCI_DAYI -> "Alo yeğenim, buyur! $carLabel için mi aradın? Önce selamını alayım, sonra konuşuruz."
        PersonaType.FILO_MUDURU -> "İyi günler, $sellerName. $carLabel şirket portföyümüzde, kayıtları önümde."
        PersonaType.GURBETCI -> "Selamlar, $sellerName ben. Haftaya dönüş uçağım var, $carLabel hızlı devir olur."
        PersonaType.TAKSICI -> "Alo usta buyur, $carLabel ekmek teknesiydi, temiz baktık, sor ne lazımsa."
        PersonaType.TITIZ_DOKTOR -> "Merhaba, nöbet arasındayım kısa tutalım. $carLabel tüm faturalarıyla duruyor."
        PersonaType.MIRASCI -> "Alo merhaba, aile kararıyla $carLabel satılık. Bildiğim kadarını paylaşayım."
        else -> "Merhaba, $sellerName konuşuyor. $carLabel hakkında sorunuzu dinliyorum."
    }

    fun salesReasonReply(persona: PersonaType, car: CarInstance): String = when (persona) {
        PersonaType.EMEKLI_MEMUR -> "Yazlığa yerleşiyoruz, artık ikinci araca ihtiyacımız kalmadı."
        PersonaType.ACELECI_ESNAF -> "Mal çekeceğim, acil nakit dönmem lazım; yoksa bu fiyata bırakmam."
        PersonaType.KOLEKSIYONCU -> "Garajda yer açmam gerekiyor, yeni bir klasik projeye başlıyorum."
        PersonaType.GALERI_KURDU -> "Portföy devir hızını yüksek tutuyoruz, bunu verip üst segmente geçeceğim."
        PersonaType.PAZARLIKCI_DAYI -> "Oğlana ev alıyoruz yeğenim, biraz peşinat eksiği çıktı."
        PersonaType.FILO_MUDURU -> "Üç yıllık filo yenileme döngüsü geldi, toplu araç değişimi yapıyoruz."
        PersonaType.GURBETCI -> "İzin bitti, yurt dışına dönüyorum; kapalı garajda boş yatmasın."
        PersonaType.TAKSICI -> "Sıfır ticariye yazıldım, bunu elden çıkarıp peşinata ekleyeceğim."
        PersonaType.TITIZ_DOKTOR -> "Elektrikli SUV siparişim geldi, ${car.year} model aracımı devrediyorum."
        PersonaType.MIRASCI -> "Aile içinde paylaşım yapacağız, en pratik çözüm satıp bölüşmek."
        else -> "Model yükseltmek için satıyorum, keyfi bir durum yok."
    }

    fun talkResponse(
        persona: PersonaType,
        option: TalkOption,
        car: CarInstance
    ): Pair<String, Boolean> {
        val matched = persona.favoriteTalk == option
        if (!matched) {
            val mild = when (option) {
                TalkOption.MEMLEKET -> "Eyvallah, trafik her yerde aynı. İstersen aracın detayına geçelim."
                TalkOption.PIYASA -> "Piyasa karışık tabii, herkes kendi malını biliyor."
                TalkOption.AILE -> "Sağ olasın, hayırlısı olsun hepimiz için."
                TalkOption.USTA -> "Anlıyorum, ustan varsa gelip bakarsın zaten."
            }
            return mild to false
        }
        val hint = buildSecretHint(car)
        val warmPrefix = when (persona) {
            PersonaType.EMEKLI_MEMUR -> "Ne güzel sordunuz, sohbetiniz hoşuma gitti."
            PersonaType.ACELECI_ESNAF -> "Ha şöyle, esnaf dilinden anlayan biri çıktı!"
            PersonaType.KOLEKSIYONCU -> "İşin ehliyle konuşmak başka oluyor doğrusu."
            PersonaType.GALERI_KURDU -> "Aynı tezgahtanız desene patron, birbirimizi kandırmayalım."
            PersonaType.PAZARLIKCI_DAYI -> "Vay yeğenim, muhabbetin güzelmiş, sana açık konuşayım."
            PersonaType.FILO_MUDURU -> "Kurumsal süreçleri bilmeniz güzel, size şeffaf bilgi vereyim."
            PersonaType.GURBETCI -> "Memleket sohbeti iyi geldi vallahi, sana dürüstçe söyleyeyim."
            PersonaType.TAKSICI -> "Sanayi adamısın madem, aramızda kalsın..."
            PersonaType.TITIZ_DOKTOR -> "Nezaketiniz için teşekkürler, küçük bir not düşeyim."
            PersonaType.MIRASCI -> "Anlayışınız için sağ olun, aslında size şunu söyleyeyim."
            else -> "Samimi konuşmanız hoşuma gitti, bir detay vereyim."
        }
        return "$warmPrefix $hint" to true
    }

    private fun buildSecretHint(car: CarInstance): String {
        val flaw = car.hiddenFlaws.firstOrNull()
        if (flaw != null) {
            return when (flaw) {
                HiddenFlawType.KM_DUSURULMUS -> "Benden önceki sahibi saatle biraz oynamış olabilir, OBD bağlatıp bakmanı tavsiye ederim."
                HiddenFlawType.SASE_ISLEMLI -> "Ön sağ taraftan eski bir işlem geçmişi konuşulmuştu, lifte kaldırıp bakmakta fayda var."
                HiddenFlawType.YUKSEK_TRAMER -> "Sigorta şişirmesi yüzünden tramer dosyası ilanda yazdığımdan kabarık çıkabilir."
                HiddenFlawType.SANZIMAN_ARIZASI -> "Soğuk havalarda vites geçişi biraz kararsız, test sürüşünde mutlaka hisset."
            }
        }
        val tag = car.storyTags.firstOrNull()
        return if (tag != null) {
            "Aracın en belirgin geçmişi: ${tag.label}. (${tag.detail})"
        } else {
            "İçin rahat olsun, bu araçta gizli saklı ağır bir masraf beklemiyorum; pazarlıkta da makulüm."
        }
    }

    fun buyerOfferDialogue(persona: PersonaType, isTradeIn: Boolean, isRival: Boolean): String {
        if (isRival) {
            return "Piyasadan rakibinim ama nakit hemen elimde. Toptan fiyata bugün devir yapalım."
        }
        if (isTradeIn) {
            return when (persona) {
                PersonaType.AILE_BABASI -> "Büyüyen aile için takas düşünüyorum, eski aracımı verip üste nakit tamamlayayım."
                PersonaType.GALERI_KURDU -> "Elimde dönen temiz bir takaslık var, üste nakit koyup bugün bitirelim."
                PersonaType.ACELECI_ESNAF -> "Dükkan aracını takasa say, kalanını anında EFT geçeyim."
                else -> "Kendi aracımı takas verip kalan farkı nakit ödemek istiyorum, ne dersin?"
            }
        }
        return when (persona) {
            PersonaType.OLUCU_ALICI -> "Nakit param hazır ama bu piyasa durgun, son dibi görürsen hemen alırım."
            PersonaType.ILK_ARABA_GENCI -> "İlk aracım olacak, bütçemi sonuna kadar zorladım. Beni üzmezsen bugün noterdeyiz."
            PersonaType.AILE_BABASI -> "Çocuklarla uzun yol yapacağız, içi dışı temizse bütçemi biraz esnetebilirim."
            PersonaType.KOLEKSIYONCU -> "Bu kondisyonda kolay bulunmuyor, temizliğine göre hakkını veririm."
            PersonaType.TITIZ_DOKTOR -> "Evrakları ve ekspertizi tamsa fazla uzatmadan net rakamda anlaşalım."
            PersonaType.FILO_MUDURU -> "Şirket bütçemiz net, fatura ve devir hızlı olacaksa teklifim geçerli."
            else -> DialogueBank.sellGreeting(persona.archetype)
        }
    }
}
