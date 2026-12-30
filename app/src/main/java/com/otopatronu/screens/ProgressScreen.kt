package com.otopatronu.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.components.MoneyFormat
import com.otopatronu.data.GameSaveState
import com.otopatronu.data.ProgressionCatalog
import com.otopatronu.engine.LoanOffer
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@Composable
fun ProgressScreen(
    save: GameSaveState,
    snapshotDays: List<Int>,
    salesHistory: List<com.otopatronu.data.SoldCarRecord>,
    unlockedSkills: Set<String>,
    onUnlockSkill: (String) -> Unit,
    onUpgradeTier: () -> Unit,
    onTakeLoan: (LoanOffer) -> Unit,
    onHireAdvisor: () -> Unit,
    onOpenBranch: () -> Unit,
    onBuyFleet: () -> Unit,
    onRestoreSnapshot: (Int) -> Unit,
    onExportBackup: () -> String,
    onImportBackup: (String) -> Unit,
    onResetCareer: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) } // 0: Yetenek, 1: Dukkan, 2: Arsiv, 3: Basarim
    val totalPoints = ProgressionCatalog.totalSkillPointsEarned(save)
    val availablePoints = (totalPoints - unlockedSkills.size).coerceAtLeast(0)

    Column(modifier = Modifier.fillMaxSize().background(OtoColors.Asphalt)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(OtoColors.Surface)
                .padding(3.dp)
        ) {
            listOf("Yetenek", "Dükkân", "Arşiv", "Başarım").forEachIndexed { idx, label ->
                val selected = tab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (selected) OtoColors.CardHighlight else Color.Transparent)
                        .clickable { tab = idx }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (selected) OtoColors.TextPrimary else OtoColors.TextMuted,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                }
            }
        }

        when (tab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier.size(22.dp).clip(CircleShape).background(OtoColors.Gold),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = OtoColors.Asphalt, modifier = Modifier.size(14.dp))
                            }
                            Text(
                                text = "$availablePoints yetenek puanı",
                                style = tnumStyle(MaterialTheme.typography.titleSmall.copy(color = OtoColors.Gold, fontWeight = FontWeight.Bold))
                            )
                        }
                    }
                    item { Text("Usta Gözü", style = MaterialTheme.typography.titleLarge) }
                    items(ProgressionCatalog.skillList, key = { it.id }) { skill ->
                        val unlocked = unlockedSkills.contains(skill.id)
                        val levelMet = save.tier.level >= skill.requiredLevel
                        val canUnlock = !unlocked && levelMet && availablePoints >= skill.costPoints

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(OtoColors.Surface)
                                .border(1.dp, if (unlocked) OtoColors.Emerald.copy(alpha = 0.6f) else OtoColors.Border, RoundedCornerShape(16.dp))
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = if (unlocked) Icons.Outlined.CheckCircle else Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = if (unlocked) OtoColors.Emerald else if (levelMet) OtoColors.Gold else OtoColors.TextMuted,
                                modifier = Modifier.size(26.dp)
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(skill.title, style = MaterialTheme.typography.titleMedium)
                                Text(skill.description, style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary))
                                when {
                                    unlocked -> Text("Aktif Yetenek", style = MaterialTheme.typography.labelSmall.copy(color = OtoColors.Emerald, fontWeight = FontWeight.Bold))
                                    !levelMet -> Text("Seviye ${skill.requiredLevel} gerekli", style = MaterialTheme.typography.labelSmall.copy(color = OtoColors.Crimson))
                                    else -> Text("Açılmaya hazır (1 puan)", style = MaterialTheme.typography.labelSmall.copy(color = OtoColors.Gold))
                                }
                            }
                            if (canUnlock) {
                                Button(
                                    onClick = { onUnlockSkill(skill.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt),
                                    shape = RoundedCornerShape(10.dp)
                                ) { Text("Aç", fontWeight = FontWeight.ExtraBold) }
                            }
                        }
                    }
                }
            }

            1 -> CareerScreen(
                save = save,
                snapshotDays = snapshotDays,
                onUpgradeTier = onUpgradeTier,
                onTakeLoan = onTakeLoan,
                onHireAdvisor = onHireAdvisor,
                onOpenBranch = onOpenBranch,
                onBuyFleetUnit = onBuyFleet,
                onRestoreSnapshot = onRestoreSnapshot,
                onExportBackup = onExportBackup,
                onImportBackup = onImportBackup,
                onResetCareer = onResetCareer
            )

            2 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { SalesArchiveSection(records = salesHistory) }
            }

            else -> {
                val achievements = listOf(
                    Triple("İlk Satış", "İlk aracını kârla sat.", save.totalSalesCount >= 1),
                    Triple("Güvenilir Esnaf", "İtibarını 4.0 yıldızın üzerine çıkar.", save.reputation >= 4.0),
                    Triple("Milyoner Galerici", "Toplam 1.000.000 TL net kâr elde et.", save.totalProfit >= 1_000_000L),
                    Triple("Dürüst Ticaret", "Etik puanını 95 ve üzerinde tut.", save.ethicsScore >= 95),
                    Triple("Otomotiv İmparatoru", "Seviye 5 kademesine ulaş.", save.tier.level >= 5)
                )
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text("Kariyer Başarımları · Toplam Kâr: ${MoneyFormat.tl(save.totalProfit)}", style = MaterialTheme.typography.titleMedium)
                    }
                    items(achievements) { (title, desc, done) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(OtoColors.Surface)
                                .border(1.dp, if (done) OtoColors.Gold.copy(alpha = 0.6f) else OtoColors.Border, RoundedCornerShape(16.dp))
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Outlined.EmojiEvents,
                                contentDescription = null,
                                tint = if (done) OtoColors.Gold else OtoColors.TextMuted,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.titleMedium)
                                Text(desc, style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary))
                            }
                            Text(
                                text = if (done) "Açıldı" else "Kilitli",
                                style = MaterialTheme.typography.labelMedium.copy(color = if (done) OtoColors.Emerald else OtoColors.TextMuted)
                            )
                        }
                    }
                }
            }
        }
    }
}
