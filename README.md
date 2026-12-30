# Oto Patronu

%100 çevrimdışı çalışan, reklamsız, native **Kotlin + Jetpack Compose** Android galeri kariyer simülasyonu.

## Özellikler
- **%100 Çevrimdışı & Gizlilik Odaklı:** `AndroidManifest.xml` içinde `INTERNET` veya başka bir izin yoktur. Reklam, analitik veya uzak API bağımlılığı içermez; tüm veriler yerel `SQLiteOpenHelper` veritabanında son 5 günlük otomatik yedekle (snapshot) saklanır.
- **5 Seviyeli Kariyer Merdiveni:** *Sokak Al-Satçısı* -> *Mahalle Galerisi* -> *Oto Center Showroom* -> *Lüks & İthalat Filosu* -> *Otomotiv İmparatorluğu*.
- **48 Kurgusal Model / 6 Segment:** *Anadolu*, *Ege*, *Bosphorus*, *Bavaria*, *Aslan*, *Kuzey*, *Toros*, *Marmara*.
- **8 Parçalı Ekspertiz & Gizli Kusur Motoru:** Kuşbakışı Compose `Canvas` şeması, kilometre düşürme, şase işlemi, gizli yüksek tramer ve şanzıman arızaları.
- **5 Alım & Gelir Kanalı:** Oto Pazarı, 3 AI rakipli Canlı İhale (blöf okuma dahil), ekspertizsiz yüksek riskli İcra/Banka fırsatları, Acil Nakit çağrıları ve VIP sipariş kontratları.
- **Psikolojik Pazarlık & Etik İtibar:** 6 satıcı/alıcı arketipi, sabır çubuğu, "Kusuru Göster" / "Avantajı Vurgula" hamleleri, dürüst vs kusur gizlemeli satış ve iade/tazminat riski.
- **Sanayi & Akıllı Değer Dengesi:** Spor paket spor/genç araçlarda değer artırırken aile sedanı ve klasik araçta orijinalliği bozup değeri düşürür.
- **Dinamik Ekonomi & Kriz Kurtarma:** 4 mevsim döngüsü, 32 prosedürel piyasa olayı, haftalık vergi, banka kredisi ve kilitlenmeyen 3'lü kriz kurtarma menüsü.

## Mimari & Araç Zinciri
- Tek modül (`:app`), manuel `AppContainer`, saf `SQLiteOpenHelper`, `JsonSafe.kt` JSON sarmalayıcısı.
- AGP `9.5.3` built-in Kotlin, Kotlin Compose & Serialization `2.5.0`, Gradle `9.6.0`, `compileSdk = 37` (`compileSdkMinor = 1`), `minSdk = 26`, `targetSdk = 36`, Java 17, Compose BOM `2026.12.00`.

## Yerel Derleme ve Test
```bash
gradle testDebugUnitTest assembleDebug --no-daemon
```
Debug APK çıktısı: `app/build/outputs/apk/debug/app-debug.apk`

## GitHub Actions ile APK Alma
- `Actions -> Build APK -> Run workflow` tetiklendiğinde veya `v*` etiketi pushlandığında unit testler çalışır, `oto-patronu-debug-apk` artifact'i yüklenir ve tek tıkla telefona kurulabilir bir **GitHub Release** oluşturulur.
