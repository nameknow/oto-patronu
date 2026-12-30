package com.otopatronu.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.components.MoneyFormat
import com.otopatronu.components.ProfitSparkline
import com.otopatronu.components.StatusTag
import com.otopatronu.data.CareerTier
import com.otopatronu.data.GameSaveState
import com.otopatronu.engine.CareerProgression
import com.otopatronu.engine.LoanOffer
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@Composable
fun CareerScreen(
    save: GameSaveState,
    snapshotDays: List<Int>,
    onUpgradeTier: () -> Unit,
    onTakeLoan: (LoanOffer) -> Unit,
    onHireAdvisor: () -> Unit,
    onOpenBranch: () -> Unit,
    onBuyFleetUnit: () -> Unit,
    onRestoreSnapshot: (Int) -> Unit,
    onExportBackup: () -> String,
    onImportBackup: (String) -> Unit,
    onResetCareer: () -> Unit
) {
    val nextTier = CareerProgression.nextTier(save.tier)
    val canUpgrade = CareerProgression.canUpgrade(save)
    val missing = CareerProgression.upgradeMissingReasons(save)
    var confirmReset by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(OtoColors.Asphalt),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column {
                Text("${save.playerName} · ${save.galleryName}", style = MaterialTheme.typography.titleLarge)
                Text("Kariyer Merdiveni & Finans Defteri", style = MaterialTheme.typography.bodySmall)
            }
        }

        item { ProfitSparkline(ledger = save.ledger) }

        // 5-tier career ladder
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OtoColors.Surface, RoundedCornerShape(8.dp))
                    .border(1.dp, OtoColors.Border, RoundedCornerShape(8.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("5 SEVİYELİ KARİYER MERDİVENİ", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Gold))
                CareerTier.entries.forEach { tier ->
                    val reached = save.tier.level >= tier.level
                    val current = save.tier == tier
                    val cap = if (tier.capacity == Int.MAX_VALUE) "Sınırsız" else "${tier.capacity} araç"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (current) OtoColors.GoldDim else OtoColors.Asphalt, RoundedCornerShape(6.dp))
                            .border(1.dp, if (current) OtoColors.Gold else OtoColors.Border, RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${tier.level}. ${tier.title}", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "$cap · Kira ${MoneyFormat.tlCompact(tier.dailyRent)}/gün · Sanayi -%${(tier.workshopDiscount * 100).toInt()}",
                                style = tnumStyle(MaterialTheme.typography.bodySmall)
                            )
                        }
                        StatusTag(
                            text = when {
                                current -> "Aktif"
                                reached -> "Tamam"
                                else -> MoneyFormat.tlCompact(tier.upgradeCost)
                            },
                            color = when {
                                current -> OtoColors.Gold
                                reached -> OtoColors.Emerald
                                else -> OtoColors.TextMuted
                            }
                        )
                    }
                }
                if (nextTier != null) {
                    if (!canUpgrade && missing.isNotEmpty()) {
                        Text("Eksik: ${missing.joinToString(" · ")}", style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.Amber))
                    }
                    Button(
                        onClick = onUpgradeTier,
                        enabled = canUpgrade,
                        modifier = Modifier.fillMaxWidth().height(42.dp),
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt)
                    ) {
                        Text(
                            text = "Kademe Atla: ${nextTier.title} (${MoneyFormat.tlCompact(nextTier.upgradeCost)})",
                            style = tnumStyle(MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        )
                    }
                }
            }
        }

        item {
            CareerFinanceCards(
                save = save,
                onTakeLoan = onTakeLoan,
                onHireAdvisor = onHireAdvisor,
                onOpenBranch = onOpenBranch,
                onBuyFleetUnit = onBuyFleetUnit
            )
        }

        // News feed
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OtoColors.Surface, RoundedCornerShape(8.dp))
                    .border(1.dp, OtoColors.Border, RoundedCornerShape(8.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text("PİYASA GÜNLÜĞÜ", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Gold))
                save.newsFeed.take(6).forEach { item ->
                    Text("- $item", style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary))
                }
            }
        }

        // 5-day SQLite snapshot recovery + JSON SAF Backup
        item {
            val ctx = androidx.compose.ui.platform.LocalContext.current
            val exportLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                contract = androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json")
            ) { uri ->
                if (uri != null) {
                    runCatching {
                        val json = onExportBackup()
                        ctx.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                    }
                }
            }
            val importLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                contract = androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
            ) { uri ->
                if (uri != null) {
                    runCatching {
                        val text = ctx.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                        if (!text.isNullOrBlank()) onImportBackup(text)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OtoColors.Surface, RoundedCornerShape(8.dp))
                    .border(1.dp, OtoColors.Border, RoundedCornerShape(8.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("YEREL YEDEKLER & JSON AKTARIM", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Gold))
                if (snapshotDays.isEmpty()) {
                    Text("Henüz gün sonu yedeği yok.", style = MaterialTheme.typography.bodySmall)
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        snapshotDays.forEach { day ->
                            OutlinedButton(
                                onClick = { onRestoreSnapshot(day) },
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                border = ButtonDefaults.outlinedButtonBorder(true).copy(brush = SolidColor(OtoColors.Border))
                            ) {
                                Text("G$day", style = tnumStyle(MaterialTheme.typography.labelSmall.copy(color = OtoColors.TextPrimary)))
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { exportLauncher.launch("oto_patronu_gun_${save.day}.json") },
                        modifier = Modifier.weight(1f).height(38.dp),
                        shape = RoundedCornerShape(6.dp),
                        border = ButtonDefaults.outlinedButtonBorder(true).copy(brush = SolidColor(OtoColors.Gold))
                    ) {
                        Text("JSON Dışa Aktar", style = MaterialTheme.typography.labelSmall.copy(color = OtoColors.Gold))
                    }
                    OutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
                        modifier = Modifier.weight(1f).height(38.dp),
                        shape = RoundedCornerShape(6.dp),
                        border = ButtonDefaults.outlinedButtonBorder(true).copy(brush = SolidColor(OtoColors.Cyan))
                    ) {
                        Text("JSON İçe Aktar", style = MaterialTheme.typography.labelSmall.copy(color = OtoColors.Cyan))
                    }
                }
                Spacer(Modifier.height(2.dp))
                OutlinedButton(
                    onClick = {
                        if (confirmReset) {
                            confirmReset = false
                            onResetCareer()
                        } else {
                            confirmReset = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(38.dp),
                    shape = RoundedCornerShape(6.dp),
                    border = ButtonDefaults.outlinedButtonBorder(true).copy(brush = SolidColor(OtoColors.Crimson))
                ) {
                    Text(
                        text = if (confirmReset) "Emin misin? Tekrar Dokun ve Sıfırla" else "Kariyeri Sıfırla",
                        style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Crimson)
                    )
                }
            }
        }
    }
}
