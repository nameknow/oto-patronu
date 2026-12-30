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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.components.MoneyFormat
import com.otopatronu.components.StatusTag
import com.otopatronu.components.TurkishPlateBadge
import com.otopatronu.data.CarCatalog
import com.otopatronu.data.CarPhotoBox
import com.otopatronu.engine.AuctionState
import com.otopatronu.engine.AuctionStatus
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@Composable
fun AuctionScreen(
    auction: AuctionState,
    cash: Long,
    season: com.otopatronu.data.Season = com.otopatronu.data.Season.ILKBAHAR,
    activeEvent: com.otopatronu.data.MarketEvent? = null,
    hasTowTruck: Boolean = false,
    onBid: (Long) -> Unit,
    onReadBluff: () -> Unit,
    onPass: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OtoColors.Asphalt)
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Canlı İhale", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "Tur ${auction.round}/${auction.maxRounds}  ·  ${auction.car.year} ${auction.car.brand} ${auction.car.model}",
                    style = tnumStyle(MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary))
                )
            }
            StatusTag(
                text = when (auction.status) {
                    AuctionStatus.ACTIVE -> "Aktif"
                    AuctionStatus.WON -> "Kazanıldı"
                    AuctionStatus.LOST -> "Kaybedildi"
                    AuctionStatus.PASSED -> "Çekildi"
                },
                color = when (auction.status) {
                    AuctionStatus.ACTIVE -> OtoColors.Gold
                    AuctionStatus.WON -> OtoColors.Emerald
                    else -> OtoColors.Crimson
                }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(152.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, OtoColors.Border, RoundedCornerShape(12.dp))
        ) {
            CarPhotoBox(
                car = auction.car,
                showColorBadge = true,
                modifier = Modifier.fillMaxSize()
            )
            TurkishPlateBadge(
                plate = CarCatalog.plateForUid(auction.car.uid),
                modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(OtoColors.Surface, RoundedCornerShape(8.dp))
                .border(1.dp, OtoColors.Gold.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("En Yüksek Teklif", style = MaterialTheme.typography.labelSmall)
                androidx.compose.animation.AnimatedContent(
                    targetState = auction.currentBid,
                    label = "auction_bid"
                ) { bid ->
                    Text(
                        text = MoneyFormat.tl(bid),
                        style = tnumStyle(MaterialTheme.typography.headlineMedium.copy(color = OtoColors.Gold))
                    )
                }
                Text("Teklif sahibi: ${auction.highestBidder}", style = MaterialTheme.typography.bodySmall)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Tahmini Piyasa", style = MaterialTheme.typography.labelSmall)
                Text(
                    text = MoneyFormat.tl(auction.estimatedFairValue),
                    style = tnumStyle(MaterialTheme.typography.titleMedium.copy(color = OtoColors.TextPrimary))
                )
                Text("Kasa: ${MoneyFormat.tlCompact(cash)}", style = tnumStyle(MaterialTheme.typography.bodySmall))
            }
        }

        Text("RAKİP GALERİCİLER", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.TextSecondary))
        auction.rivals.forEach { rival ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OtoColors.Surface, RoundedCornerShape(8.dp))
                    .border(1.dp, if (rival.isOut) OtoColors.Border else OtoColors.Border, RoundedCornerShape(8.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = rival.name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = if (rival.isOut) OtoColors.TextMuted else OtoColors.TextPrimary
                        )
                    )
                    Text("${rival.style} · ${rival.lastTell}", style = MaterialTheme.typography.bodySmall)
                }
                StatusTag(
                    text = if (rival.isOut) "Çekildi" else "Oyunda",
                    color = if (rival.isOut) OtoColors.TextMuted else OtoColors.Amber
                )
            }
        }

        if (auction.status == AuctionStatus.ACTIVE) {
            OutlinedButton(
                onClick = onReadBluff,
                enabled = !auction.bluffRevealed,
                modifier = Modifier.fillMaxWidth().height(40.dp),
                shape = RoundedCornerShape(6.dp),
                border = ButtonDefaults.outlinedButtonBorder(!auction.bluffRevealed).copy(brush = SolidColor(OtoColors.Amber))
            ) {
                Icon(Icons.Outlined.Visibility, contentDescription = null, modifier = Modifier.size(16.dp), tint = OtoColors.Amber)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (auction.bluffRevealed) "Beden Dili Okundu" else "Blöf Analizi Yap",
                    style = MaterialTheme.typography.labelLarge.copy(color = OtoColors.Amber)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(10_000L, 25_000L, 50_000L).forEach { step ->
                    val candidateTotal = com.otopatronu.engine.DealCostEngine.calculateBuyCosts(
                        offerPrice = auction.currentBid + step,
                        car = auction.car,
                        season = season,
                        activeEvent = activeEvent,
                        hasTowTruck = hasTowTruck
                    ).totalLoad
                    val canAfford = cash >= candidateTotal
                    Button(
                        onClick = { onBid(step) },
                        enabled = canAfford,
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt)
                    ) {
                        Text(
                            text = "+${MoneyFormat.tlCompact(step)}",
                            style = tnumStyle(MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        )
                    }
                }
            }
            Text(
                text = "Kazanılan ihalede noter, vergi ve çekici masrafları toplam yüke eklenir.",
                style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextMuted)
            )

            OutlinedButton(
                onClick = onPass,
                modifier = Modifier.fillMaxWidth().height(40.dp),
                shape = RoundedCornerShape(6.dp),
                border = ButtonDefaults.outlinedButtonBorder(true).copy(brush = SolidColor(OtoColors.Crimson))
            ) {
                Text("Çekil", style = MaterialTheme.typography.labelLarge.copy(color = OtoColors.Crimson))
            }
        } else {
            Button(
                onClick = onClose,
                modifier = Modifier.fillMaxWidth().height(46.dp),
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt)
            ) {
                Text("Pazara Dön", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(OtoColors.Surface, RoundedCornerShape(8.dp))
                .border(1.dp, OtoColors.Border, RoundedCornerShape(8.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("İHALE KAYDI", style = MaterialTheme.typography.labelSmall.copy(color = OtoColors.Gold))
            auction.log.takeLast(6).forEach { line ->
                Text("- $line", style = tnumStyle(MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary)))
            }
        }
    }
}
