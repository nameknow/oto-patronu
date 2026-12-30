# Oto Patronu - Repo Rules

Bu dosya `Oto Patronu` projesinin bağlayıcı mimari, tasarım ve derleme kurallarını içerir.

## Mimari Kurallar
- Tek modül: `settings.gradle.kts` içinde yalnızca `include(":app")` bulunur.
- `libs.versions.toml`, Hilt, Dagger, KSP, Room, Ktor, Retrofit, WebView ve reklam/analitik SDK'ları yasaktır.
- `AndroidManifest.xml` içinde `INTERNET` veya başka herhangi bir `<uses-permission>` izni eklenmez.
- Tüm veriler yerel `SQLiteOpenHelper` (`GameDatabase.kt`) içinde transaction + son 5 gün snapshot yedeğiyle saklanır.
- Manuel DI yalnızca `AppContainer.kt` üzerinden yapılır.
- Composable `remember` blokları içinde senkron disk/DB okuma yasaktır; tüm durum `StateFlow` ile akar.

## AGP 9.5 Built-in Kotlin
- Root `build.gradle.kts`:
  - `id("com.android.application") version "9.5.3" apply false`
  - `id("org.jetbrains.kotlin.plugin.compose") version "2.5.0" apply false`
  - `id("org.jetbrains.kotlin.plugin.serialization") version "2.5.0" apply false`
- `org.jetbrains.kotlin.android`, `composeOptions { ... }`, `kotlinOptions { ... }` eklemek yasaktır.
- `app/build.gradle.kts`: `compileSdk = 37`, `compileSdkMinor = 1`, `minSdk = 26`, `targetSdk = 36`, Java 17, Compose BOM `2026.12.00`.

## Kod Hijyeni & Boyut Limiti
- Her `.kt` dosyası hedef 150-290 satır, kesin üst sınır **350 satır**.
- `MainActivity.kt` kesin üst sınır **150 satır**.
- `JsonSafe.kt` dışında ham `.jsonObject`, `.jsonArray`, `.jsonPrimitive` kullanımı yasaktır.
- Tüm para, kilometre, yüzde, gün, faiz ve itibar değerlerinde `fontFeatureSettings = "tnum"` kullanılır.
- Gerçek telifli otomobil markası yasaktır; yalnızca kurgusal 8 marka kullanılır: *Anadolu*, *Ege*, *Bosphorus*, *Bavaria*, *Aslan*, *Kuzey*, *Toros*, *Marmara*.

## Anti-Slop Tasarım Kuralları
- Mor-mavi / neon-cyan / magenta gradyanlar, neon gölgeler, sahte glassmorphism/blur kartlar, gökkuşağı rozetler yasaktır.
- Kod ve UI kaynaklarında sıfır Unicode emoji; yalnızca `Icons.Outlined.*` / `Icons.Rounded.*` ve Compose `Canvas` vektörleri kullanılır.
- Renk hiyerarşisi: `#0D1015` (zemin), `#151A22` (kart), `#1C232E` (yükseltilmiş yüzey), `#27303F` (1.dp sınır), `#E5A93C` (birincil vurgu/altın), `#22C55E` (kâr/orijinal), `#F59E0B` (boyalı/uyarı), `#EF4444` (tramer/zarar/değişen).

## Doğrulama Komutu
```bash
gradle testDebugUnitTest assembleDebug --no-daemon
```
