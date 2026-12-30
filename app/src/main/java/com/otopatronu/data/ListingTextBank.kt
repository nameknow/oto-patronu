package com.otopatronu.data

import kotlin.random.Random

object ListingTextBank {
    private val cleanTitles: List<String> = listOf(
        "HATASIZ BOYASIZ {YEAR} {BRAND} {MODEL} — GARANTİLİ",
        "MEMURDAN KUSURSUZ {MODEL} · TEK ELDEN",
        "KAPALI GARAJ ARABASI {YEAR} {MODEL} · TRAMERSİZ",
        "EMSALSİZ TEMİZLİKTE {BRAND} {MODEL} · SERVİS BAKIMLI",
        "NOKTA HATASIZ {YEAR} {MODEL} · DÜŞÜK KM",
        "SIFIR AYARINDA {BRAND} {MODEL} · YEDEK ANAHTARLI",
        "İLK SAHİBİNDEN TEMİZ {YEAR} {MODEL}",
        "ORİJİNAL KM · BOYA DEĞİŞEN YOK {MODEL}",
        "FULL YETKİLİ SERVİS BAKIMLI {YEAR} {BRAND} {MODEL}",
        "KOLEKSİYONLUK DİRİLİKTE {YEAR} {MODEL}",
        "SİGARA İÇİLMEMİŞ AİLE ARACI {BRAND} {MODEL}",
        "DOSTA GİDER MASRAFSIZ {YEAR} {MODEL}",
        "EKSPERTİZ GARANTİLİ {BRAND} {MODEL} · TERTEMİZ",
        "HAFTA SONU BİNİLMİŞ {YEAR} {MODEL} · GARAJ ÇIKIŞLI",
        "FABRİKA KOKUSU ÜZERİNDE {BRAND} {MODEL}",
        "NADİR TEMİZLİKTE {YEAR} {MODEL} · FULL PAKET"
    )

    private val urgentTitles: List<String> = listOf(
        "ACİL NAKİT İHTİYACINDAN {YEAR} {BRAND} {MODEL}",
        "EV ALACAĞIM İÇİN ACİL SATILIK {MODEL}",
        "BU FİYATA YOK! PİYASA ALTI {YEAR} {MODEL}",
        "HAFTA SONUNA KADAR GEÇERLİ FIRSAT {BRAND} {MODEL}",
        "YURT DIŞINA ÇIKIYORUM · ACİL {YEAR} {MODEL}",
        "İLK GELEN ALIR · KELEPİR {BRAND} {MODEL}",
        "BORÇ KAPATACAĞIM · NAKİTTE İKRAMLI {MODEL}",
        "BUGÜN NOTERE GİDENE ÖZEL FİYAT {YEAR} {MODEL}",
        "ACİLİYETTEN DÜŞÜRDÜM · {BRAND} {MODEL}",
        "FIRSAT ARACI · KAÇIRMAYIN {YEAR} {MODEL}",
        "HIZLI DEVİR · ŞİRKETTEN ACİL {BRAND} {MODEL}",
        "NAKITTE SON FİYAT · {YEAR} {MODEL}",
        "SAHİBİNDEN SON GÜN İLANI · {BRAND} {MODEL}",
        "PİYASANIN EN UYGUNU · {YEAR} {MODEL}",
        "TEKLİFE AÇIK ACİL SATILIK {BRAND} {MODEL}",
        "BUGÜNE ÖZEL İNDİRİM · {YEAR} {MODEL}"
    )

    private val workhorseTitles: List<String> = listOf(
        "AĞIR BAKIMI YENİ · UZUN YOL {YEAR} {BRAND} {MODEL}",
        "EKONOMİK YAKIT CİMRİSİ {MODEL} · BİN GİT",
        "ŞEHİR İÇİ PRATİK {YEAR} {BRAND} {MODEL}",
        "MUAYENESİ YENİ · MASRAFSIZ {MODEL}",
        "KURUMSAL FİLODAN DÜZENLİ BAKIMLI {YEAR} {MODEL}",
        "LASTİKLERİ YENİ · TEMİZ {BRAND} {MODEL}",
        "AİLE BOYU GENİŞ BAGAJ {YEAR} {MODEL}",
        "YAŞINA GÖRE DİRİ {BRAND} {MODEL} · EKSPERE AÇIK",
        "MOTOR YÜRÜYEN KUSURSUZ {YEAR} {MODEL}",
        "GÜNLÜK AKTİF KULLANILAN {BRAND} {MODEL}",
        "TAKASA UYGUN TEMİZ {YEAR} {MODEL}",
        "VİZE YENİ · YÜRÜRÜ SAAT GİBİ {MODEL}",
        "SANAYİ YÜZÜ GÖRMEMİŞ {YEAR} {BRAND} {MODEL}",
        "İŞE GİDİP GELMELİK TEMİZ {MODEL}",
        "KOMPLE BAKIMDAN ÇIKTI · {YEAR} {BRAND} {MODEL}",
        "TRİGER VE BASKI YENİ · {YEAR} {MODEL}"
    )

    private val flawedTitles: List<String> = listOf(
        "BEL ALTI TEMİZLİK BOYALI {YEAR} {BRAND} {MODEL}",
        "EMSALİNE GÖRE UYGUN {YEAR} {MODEL} · UFAK MASRAFLI",
        "FİYATI UYGUN TUTULDU · {BRAND} {MODEL}",
        "DIŞTAN DİRİ · USTA İŞİ FIRSAT {YEAR} {MODEL}",
        "KAPORTA TEMİZLİK İSTER · MOTOR SAAT GİBİ {MODEL}",
        "UYGUN FİYATLI {YEAR} {BRAND} {MODEL} · PAZARLIKLI",
        "TRAMERLİ AMA YÜRÜRÜ KUSURSUZ {MODEL}",
        "BOYA TAKINTISI OLMAYANA {YEAR} {BRAND} {MODEL}",
        "GENÇLERE FIRSAT · {YEAR} {MODEL}",
        "PARASINA GÖRE BEDAVA {BRAND} {MODEL}",
        "HASAR KAYDI VAR · FİYAT ONA GÖRE {YEAR} {MODEL}",
        "AL-SATÇIYA KARLI FIRSAT {BRAND} {MODEL}",
        "KOZMETİK İLGİ İSTER · UYGUN {YEAR} {MODEL}",
        "HIZLI GİTSİN DİYE UYGUN YAZDIM · {MODEL}",
        "YAŞI GEREĞİ BOYALI · DİRİ {YEAR} {BRAND} {MODEL}",
        "EKONOMİK BÜTÇEYE {YEAR} {MODEL}"
    )

    private val descriptionOpeners: List<String> = listOf(
        "Aracım aktif kullanılmaktadır, kilometre değişiklik gösterebilir.",
        "Tüm ağır ve periyodik bakımları zamanında yapılmıştır, yağı suyu yeni.",
        "İç kozmetiği temiz, koltuklarda yanık yırtık veya deformasyon yoktur.",
        "Model yükselteceğim için severek bindiğim aracımı satışa çıkardım.",
        "İstediğiniz ustaya veya kurumsal ekspertize gösterebilirsiniz.",
        "Yedek anahtarı, kitapçıkları ve son bakım faturaları araçla birlikte verilecektir.",
        "Şehir içi çok ekonomik, uzun yolda yormayan dengeli bir araçtır.",
        "Pasta cila ve detaylı iç temizliği yeni yaptırıldı, tertemiz teslim edilir.",
        "Lastik durumu iyi, aküsü yakın zamanda yenilendi, masraf çıkarmaz.",
        "Muayenesi yeni yapıldı, satışa engel borç veya rehin bulunmamaktadır."
    )

    private val descriptionClosers: List<String> = listOf(
        "Ciddi alıcılarla araç başında usulünce pazarlık payı vardır.",
        "Ölücüler ve saçma teklif verecekler lütfen aramasın.",
        "Nakit ihtiyacından fiyatı makul tuttum, geleni üzmem.",
        "Takas tekliflerini makul araçlarla değerlendirebilirim.",
        "Alıcısına şimdiden hayırlı uğurlu olsun, güle güle binsin.",
        "Mesai saatleri içinde arayabilir, gelip yerinde inceleyebilirsiniz.",
        "Aynı gün noter devri yapabiliriz, evraklarım hazır.",
        "Piyasadaki yorgun araçlarla kıyaslamayın, gelip görünce farkı anlarsınız."
    )

    fun totalTitleVariations(): Int =
        cleanTitles.size + urgentTitles.size + workhorseTitles.size + flawedTitles.size

    fun buildTitle(
        car: CarInstance,
        persona: PersonaType,
        isUrgent: Boolean,
        rng: Random
    ): String {
        val paintedCount = car.disclosedParts.values.count { it != PartCondition.ORIJINAL }
        val pool = when {
            isUrgent || persona.archetype == SellerArchetype.ACILCI -> urgentTitles
            paintedCount == 0 && car.disclosedKm < 130_000 -> cleanTitles
            paintedCount >= 2 || car.disclosedTramer >= 25_000L -> flawedTitles
            else -> workhorseTitles
        }
        val template = pool[rng.nextInt(pool.size)]
        return template
            .replace("{YEAR}", car.year.toString())
            .replace("{BRAND}", car.brand.uppercase())
            .replace("{MODEL}", car.model.uppercase())
    }

    fun buildDescription(
        car: CarInstance,
        persona: PersonaType,
        archetype: SellerArchetype,
        rng: Random
    ): String {
        val baseNote = DialogueBank.listingNote(archetype, car, rng)
        val opener = descriptionOpeners[rng.nextInt(descriptionOpeners.size)]
        val closer = descriptionClosers[rng.nextInt(descriptionClosers.size)]
        val personaLine = when (persona) {
            PersonaType.EMEKLI_MEMUR -> "Emekli memurdan, sakin kullanımda muhafaza edildi."
            PersonaType.TITIZ_DOKTOR -> "Hekimden temiz, sadece ev-hastane hattında kullanıldı."
            PersonaType.KOLEKSIYONCU -> "Orijinal parça hassasiyetiyle saklandı, meraklısına."
            PersonaType.FILO_MUDURU -> "Kurumsal filo çıkışlı, faturalı ve düzenli kayıtlı."
            PersonaType.GURBETCI -> "Yurt dışı dönüşü öncesi hızlı devir planlıyorum."
            PersonaType.TAKSICI -> "Motoru canlı, ekmeğini çıkaran sağlam araç."
            PersonaType.GALERI_KURDU -> "Piyasanın aranan kasası, hızla alıcı bulur."
            else -> ""
        }
        return listOf(baseNote, personaLine, opener, closer)
            .filter { it.isNotBlank() }
            .joinToString(" ")
    }
}
