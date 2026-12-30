package com.otopatronu.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.data.AppSettings
import com.otopatronu.theme.OtoColors

@Composable
private fun MenuSubHeader(title: String, subtitle: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(OtoColors.Surface)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Geri", tint = OtoColors.TextPrimary)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary))
        }
    }
}

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onToggleSound: (Boolean) -> Unit,
    onToggleHaptic: (Boolean) -> Unit,
    onToggleTips: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OtoColors.Asphalt)
            .systemBarsPadding()
    ) {
        MenuSubHeader("Ayarlar", "Anında kaydedilen yerel oyun tercihleri", onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SettingToggleCard(
                    icon = Icons.AutoMirrored.Outlined.VolumeUp,
                    title = "Ses Efektleri",
                    description = "Satın alma, satış, ekspertiz ve uyarı ses geri bildirimleri",
                    checked = settings.soundEnabled,
                    onCheckedChange = onToggleSound
                )
            }
            item {
                SettingToggleCard(
                    icon = Icons.Outlined.Vibration,
                    title = "Titreşim / Haptik Geri Bildirim",
                    description = "Anlaşma, yalan tespiti ve önemli aksiyonlarda dokunsal geri bildirim",
                    checked = settings.hapticEnabled,
                    onCheckedChange = onToggleHaptic
                )
            }
            item {
                SettingToggleCard(
                    icon = Icons.Outlined.NotificationsActive,
                    title = "Oyun İçi İpucu & Bildirim Kartları",
                    description = "Necmi Usta rehber kartı ve canlı piyasa bildirim çubuğu",
                    checked = settings.tipsEnabled,
                    onCheckedChange = onToggleTips
                )
            }
            item {
                Text(
                    text = "Tercihler cihazda yerel olarak saklanır ve internet bağlantısı gerektirmez.",
                    style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextMuted),
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun SettingToggleCard(
    icon: ImageVector,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(OtoColors.Surface)
            .border(1.dp, OtoColors.Border, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (checked) OtoColors.GoldDim else OtoColors.Elevated),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (checked) OtoColors.Gold else OtoColors.TextMuted,
                modifier = Modifier.size(22.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            Text(description, style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary))
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = OtoColors.Asphalt,
                checkedTrackColor = OtoColors.Gold,
                uncheckedThumbColor = OtoColors.TextMuted,
                uncheckedTrackColor = OtoColors.Elevated
            )
        )
    }
}

private data class GuideStep(val icon: ImageVector, val title: String, val detail: String)

private val howToPlaySteps = listOf(
    GuideStep(
        Icons.Outlined.Search,
        "Pazar & İlan İnceleme",
        "SarıSite sekmesinde güncel ilanları, kilometre ve fiyat bandını incele. Acil ve piyasa altı fırsat araçları yakala."
    ),
    GuideStep(
        Icons.Outlined.AccountBalanceWallet,
        "Ekspertiz",
        "Araç detayından kademeli usta kontrolleri veya profesyonel ekspertiz paketleri yaptır. Bulduğun gerçek kusurlar kayda geçer."
    ),
    GuideStep(
        Icons.Outlined.Handshake,
        "Pazarlık & Satın Alma",
        "Ekspertizde tespit ettiğin kusurları ve yakaladığın yalanları pazarlık masasına koy. Anlaşılan fiyat noter, vergi ve çekiciyle kasadan düşülür."
    ),
    GuideStep(
        Icons.Outlined.Build,
        "Garaj & Hazırlık",
        "Satın aldığın araçlar garajına gelir. İstersen sanayide detaylı temizlik, bakım veya sertifika ile aracın değerini yükselt."
    ),
    GuideStep(
        Icons.Outlined.Sell,
        "Satış & Kâr",
        "Aracı ilana çıkar, gelen alıcı tekliflerini değerlendir veya pazarlık yap. Net kâr/zarar anında kasa, itibar ve satış defterine işlenir."
    ),
    GuideStep(
        Icons.Outlined.NightsStay,
        "Gün Sonu & Gider Yönetimi",
        "Günü bitirdiğinde kira ve sabit giderler hesaplanır, piyasa gündemi yenilenir ve kariyerin SQLite veritabanına otomatik yedeklenir."
    )
)

@Composable
fun HowToPlayScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OtoColors.Asphalt)
            .systemBarsPadding()
    ) {
        MenuSubHeader("Nasıl Oynanır", "6 adımda Oto Patronu ticaret döngüsü", onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(howToPlaySteps) { idx, step ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(OtoColors.Surface)
                        .border(1.dp, OtoColors.Border, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(OtoColors.GoldDim)
                            .border(1.dp, OtoColors.Gold.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(step.icon, contentDescription = null, tint = OtoColors.Gold, modifier = Modifier.size(20.dp))
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${idx + 1}. ${step.title}",
                            style = MaterialTheme.typography.titleSmall.copy(color = OtoColors.Gold, fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = step.detail,
                            style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OtoColors.Asphalt)
            .systemBarsPadding()
    ) {
        MenuSubHeader("Hakkında", "Uygulama ve sürüm bilgileri", onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(OtoColors.Surface)
                    .border(1.dp, OtoColors.Gold.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.Info, contentDescription = null, tint = OtoColors.Gold, modifier = Modifier.size(22.dp))
                    Text("Oto Patronu", style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    text = "İkinci El Otomobil Ticaret Simülasyonu",
                    style = MaterialTheme.typography.bodyMedium.copy(color = OtoColors.TextSecondary)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(OtoColors.Surface)
                    .border(1.dp, OtoColors.Border, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AboutInfoRow("Sürüm", "1.0.0")
                HorizontalDivider(color = OtoColors.Border)
                AboutInfoRow("Çalışma Modu", "%100 Çevrimdışı · Reklamsız")
                HorizontalDivider(color = OtoColors.Border)
                AboutInfoRow("Kayıt Sistemi", "Yerel SQLite (Son 5 Gün Yedekli)")
                HorizontalDivider(color = OtoColors.Border)
                AboutInfoRow("Geliştirici", "Oto Patronu Stüdyo")
            }

            Spacer(Modifier.height(4.dp))
            Text(
                text = "Oyundaki tüm otomobil markaları, ilanlar ve karakterler kurgusaldır. Hiçbir kişisel veri dışarıya aktarılmaz.",
                style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextMuted),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

@Composable
private fun AboutInfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(color = OtoColors.TextSecondary))
        Spacer(Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.titleSmall.copy(color = OtoColors.TextPrimary))
    }
}
