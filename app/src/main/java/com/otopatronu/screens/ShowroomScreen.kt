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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otopatronu.components.MentorToast
import com.otopatronu.components.MoneyFormat
import com.otopatronu.components.ShowroomStageBanner
import com.otopatronu.data.GameSaveState
import com.otopatronu.engine.CareerProgression
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle
import kotlin.math.roundToInt

@Composable
fun ShowroomScreen(
    save: GameSaveState,
    showTips: Boolean = true,
    onEndDay: () -> Unit,
    onGoMarket: () -> Unit,
    onGoGarage: () -> Unit,
    onGoProgress: () -> Unit,
    onGoShop: () -> Unit
) {
    val nowMs = com.otopatronu.components.rememberNowMs().value
    val transitCount = save.inventory.count { com.otopatronu.engine.LogisticsEngine.isInTransit(it, nowMs) }
    val workshopCount = save.inventory.count {
        !com.otopatronu.engine.LogisticsEngine.isInTransit(it, nowMs) &&
            com.otopatronu.engine.LogisticsEngine.isInWorkshop(it, nowMs)
    }
    val listedCount = save.inventory.count {
        com.otopatronu.engine.LogisticsEngine.isReadyForShowroom(it, nowMs) && it.isListedForSale
    }
    val readyCount = save.inventory.count {
        com.otopatronu.engine.LogisticsEngine.isReadyForShowroom(it, nowMs) && !it.isListedForSale
    }
    val nextTier = CareerProgression.nextTier(save.tier)
    val levelProgress = if (nextTier == null) 1f else {
        (save.totalSalesCount.toFloat() / nextTier.requiredSales.coerceAtLeast(1)).coerceIn(0.08f, 1f)
    }

    Box(modifier = Modifier.fillMaxSize().background(OtoColors.Asphalt)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = if (showTips) 96.dp else 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ShowroomStageBanner(
                    tier = save.tier,
                    galleryName = save.galleryName,
                    carCount = save.inventory.size,
                    season = save.season
                )
            }

            // Gallery Identity + Owner + Rating + Level Card
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(OtoColors.Surface)
                        .border(1.dp, OtoColors.Border, RoundedCornerShape(16.dp))
                        .clickable { onGoProgress() }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = save.galleryName,
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                        Text(
                            text = "İşletmeci: ${save.playerName}",
                            style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary),
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            val filledStars = save.reputation.roundToInt().coerceIn(1, 5)
                            for (i in 1..5) {
                                Icon(
                                    imageVector = if (i <= filledStars) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                    contentDescription = null,
                                    tint = OtoColors.Gold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = MoneyFormat.reputation(save.reputation),
                                style = tnumStyle(MaterialTheme.typography.bodyMedium.copy(color = OtoColors.TextSecondary, fontWeight = FontWeight.SemiBold))
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Seviye", style = MaterialTheme.typography.labelSmall.copy(color = OtoColors.TextMuted))
                        Text(
                            text = "${save.tier.level}",
                            style = tnumStyle(MaterialTheme.typography.headlineMedium.copy(color = OtoColors.Gold, fontSize = 22.sp))
                        )
                        LinearProgressIndicator(
                            progress = { levelProgress },
                            modifier = Modifier.width(64.dp).height(4.dp).clip(RoundedCornerShape(2.dp)),
                            color = OtoColors.Gold,
                            trackColor = OtoColors.Elevated
                        )
                    }
                }
            }

            // 4-Column Lot Status Card (Yolda / Islemde / Hazir / Satista)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(OtoColors.Surface)
                        .border(1.dp, OtoColors.Border, RoundedCornerShape(16.dp))
                        .clickable { onGoGarage() }
                        .padding(vertical = 14.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    LotStatColumn(Icons.Outlined.LocalShipping, "$transitCount", "Yolda")
                    LotStatColumn(Icons.Outlined.Build, "$workshopCount", "İşlemde")
                    LotStatColumn(Icons.Outlined.CheckCircle, "$readyCount", "Hazır")
                    LotStatColumn(Icons.Outlined.LocalOffer, "$listedCount", "Satışta")
                }
            }

            // Sanayi Bankasi Card
            item {
                HubActionCard(
                    icon = Icons.Outlined.AccountBalance,
                    iconTint = OtoColors.Cyan,
                    title = "Sanayi Bankası",
                    subtitle = if (save.loans.isEmpty()) "Doğru fırsat için sermaye - bedeli var." else "${save.loans.size} aktif kredi · Günlük kira ${MoneyFormat.tlCompact(save.tier.dailyRent)}",
                    trailingText = "${save.ethicsScore}",
                    onClick = onGoProgress
                )
            }

            // Gun Sonu & Ozet Card
            item {
                val dailyProfitText = if (save.todaySalesCount > 0) {
                    "Bugün ${save.todaySalesCount} satış (${MoneyFormat.tlSigned(save.todaySalesProfit)}) · Kira ${MoneyFormat.tlCompact(save.tier.dailyRent)}"
                } else {
                    "Günlük kira ${MoneyFormat.tlCompact(save.tier.dailyRent)} · Yeni güne geçmek için dokun"
                }
                HubActionCard(
                    icon = Icons.Outlined.CheckCircle,
                    iconTint = OtoColors.Emerald,
                    title = "Günü Bitir",
                    subtitle = dailyProfitText,
                    trailingText = "Gün ${save.day}",
                    onClick = onEndDay
                )
            }

            // Oto Postasi Card
            item {
                val headline = save.activeEvent?.title ?: "PİYASA HAREKETLİ: İKİNCİ ELDE FIRSATLAR"
                val summary = save.activeEvent?.summary ?: (save.newsFeed.firstOrNull() ?: "SarıSite'de yeni acil ilanlar düşüyor; ekspertiz yapmadan imza atma.")
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(OtoColors.Surface)
                        .border(1.dp, OtoColors.Border, RoundedCornerShape(16.dp))
                        .clickable { onGoMarket() }
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            Icon(Icons.Outlined.Newspaper, contentDescription = null, tint = OtoColors.TextSecondary, modifier = Modifier.size(18.dp))
                            Text("Oto Postası", style = MaterialTheme.typography.titleMedium)
                        }
                        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = OtoColors.TextMuted, modifier = Modifier.size(18.dp))
                    }
                    Text(
                        text = headline.uppercase(),
                        style = MaterialTheme.typography.labelLarge.copy(color = OtoColors.Gold, fontWeight = FontWeight.ExtraBold)
                    )
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodyMedium.copy(color = OtoColors.TextSecondary),
                        maxLines = 2
                    )
                }
            }
        }

        // Floating Necmi Usta Mentor Toast (governed by Settings -> tipsEnabled)
        if (showTips) {
            val mentorTip = when {
                save.inventory.isEmpty() -> "Hoş geldin reis! SarıSite'de kelepir ilanlar var. Git bir bak."
                save.buyerOffers.isNotEmpty() -> "Garajdaki aracına ${save.buyerOffers.size} yeni teklif var! Pazarlığa otur."
                save.inventory.any { !it.isListedForSale } -> "Garajda ilana çıkmamış araç var. Ekspertiz yaptırıp satışa koy."
                else -> "Ekipman Mağazası'ndan boya ölçer al, gizli kusurları yakala."
            }
            val mentorAction = when {
                save.inventory.isEmpty() -> onGoMarket
                save.buyerOffers.isNotEmpty() || save.inventory.any { !it.isListedForSale } -> onGoGarage
                else -> onGoShop
            }
            MentorToast(
                message = mentorTip,
                actionLabel = "Götür",
                onAction = mentorAction,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun LotStatColumn(icon: ImageVector, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, contentDescription = label, tint = OtoColors.TextMuted, modifier = Modifier.size(20.dp))
        Text(
            text = value,
            style = tnumStyle(MaterialTheme.typography.titleMedium.copy(color = OtoColors.TextPrimary, fontWeight = FontWeight.ExtraBold))
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(color = OtoColors.TextMuted))
    }
}

@Composable
private fun HubActionCard(
    icon: ImageVector,
    iconTint: androidx.compose.ui.graphics.Color,
    title: String,
    subtitle: String,
    trailingText: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(OtoColors.Surface)
            .border(1.dp, OtoColors.Border, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary), maxLines = 1)
            }
        }
        Spacer(Modifier.width(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = trailingText,
                style = tnumStyle(MaterialTheme.typography.titleSmall.copy(color = OtoColors.Gold, fontWeight = FontWeight.Bold))
            )
            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = OtoColors.TextMuted, modifier = Modifier.size(18.dp))
        }
    }
}
