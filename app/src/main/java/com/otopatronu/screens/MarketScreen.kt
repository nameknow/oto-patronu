package com.otopatronu.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.components.CarCard
import com.otopatronu.components.MoneyFormat
import com.otopatronu.components.StatusTag
import com.otopatronu.data.AcquisitionChannel
import com.otopatronu.data.GameSaveState
import com.otopatronu.data.MarketChannelTab
import com.otopatronu.data.PartCondition
import com.otopatronu.data.PartZone
import com.otopatronu.data.VipOrder
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@Composable
fun MarketScreen(
    save: GameSaveState,
    selectedChannel: MarketChannelTab,
    onSelectChannel: (MarketChannelTab) -> Unit,
    onOpenListing: (String) -> Unit,
    onBuyInstant: (String) -> Unit,
    onNegotiateListing: (String) -> Unit,
    onStartAuction: () -> Unit,
    onFulfillVip: (VipOrder, String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(OtoColors.Asphalt)) {
        // Channel selector bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MarketChannelTab.entries.forEach { tab ->
                val active = tab == selectedChannel
                Box(
                    modifier = Modifier
                        .background(if (active) OtoColors.Gold else OtoColors.Surface, RoundedCornerShape(6.dp))
                        .border(1.dp, if (active) OtoColors.Gold else OtoColors.Border, RoundedCornerShape(6.dp))
                        .clickable { onSelectChannel(tab) }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (active) OtoColors.Asphalt else OtoColors.TextSecondary,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                        )
                    )
                }
            }
        }

        when (selectedChannel) {
            MarketChannelTab.IHALE -> AuctionEntryPane(save = save, onStartAuction = onStartAuction)
            MarketChannelTab.VIP -> VipOrdersPane(save = save, onFulfillVip = onFulfillVip)
            else -> {
                val targetChannel = when (selectedChannel) {
                    MarketChannelTab.OTO_PAZARI -> AcquisitionChannel.OTO_PAZARI
                    MarketChannelTab.ICRA_BANKA -> AcquisitionChannel.ICRA_BANKA
                    MarketChannelTab.ACIL_NAKIT -> AcquisitionChannel.ACIL_NAKIT
                    MarketChannelTab.IHALE, MarketChannelTab.VIP -> AcquisitionChannel.OTO_PAZARI
                }
                val filtered = save.listings.filter { it.car.channel == targetChannel }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { listing ->
                        val badge = when (targetChannel) {
                            AcquisitionChannel.ICRA_BANKA -> "Riskli · İcra"
                            AcquisitionChannel.ACIL_NAKIT -> "Tek Gün Fırsat"
                            else -> listing.archetype.label
                        }
                        val badgeColor = when (targetChannel) {
                            AcquisitionChannel.ICRA_BANKA -> OtoColors.Crimson
                            AcquisitionChannel.ACIL_NAKIT -> OtoColors.Amber
                            else -> OtoColors.TextSecondary
                        }
                        CarCard(
                            car = listing.car,
                            priceLabel = "Satış Fiyatı",
                            priceValue = listing.askingPrice,
                            badgeText = badge,
                            badgeColor = badgeColor,
                            subtitleNote = "${listing.sellerName}: ${listing.note}",
                            onClick = { onOpenListing(listing.id) },
                            actions = {
                                OutlinedButton(
                                    onClick = { onOpenListing(listing.id) },
                                    modifier = Modifier.weight(1f).height(36.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp),
                                    border = ButtonDefaults.outlinedButtonBorder(true).copy(brush = SolidColor(OtoColors.Border))
                                ) {
                                    Text("İncele", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.TextPrimary))
                                }
                                if (targetChannel == AcquisitionChannel.ICRA_BANKA) {
                                    Button(
                                        onClick = { onBuyInstant(listing.id) },
                                        modifier = Modifier.weight(1f).height(36.dp),
                                        shape = RoundedCornerShape(6.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Crimson, contentColor = OtoColors.TextPrimary)
                                    ) {
                                        Text("Kapalı Al", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                    }
                                } else {
                                    Button(
                                        onClick = { onNegotiateListing(listing.id) },
                                        modifier = Modifier.weight(1f).height(36.dp),
                                        shape = RoundedCornerShape(6.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt)
                                    ) {
                                        Text("Pazarlık Yap", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Asphalt, fontWeight = FontWeight.Bold))
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuctionEntryPane(save: GameSaveState, onStartAuction: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .background(OtoColors.Surface, RoundedCornerShape(8.dp))
            .border(1.dp, OtoColors.Border, RoundedCornerShape(8.dp))
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Outlined.Gavel, contentDescription = null, tint = OtoColors.Gold, modifier = Modifier.size(38.dp))
        Spacer(Modifier.height(10.dp))
        Text("Canlı İhale Salonu", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(6.dp))
        Text(
            text = "3 farklı rakip galericiye karşı turlu artırma yap. Rakip beden dilini okuyup blöfleri yakala.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusTag("Kurnaz Kemal", OtoColors.Amber)
            StatusTag("Ağırbaşlı Selim", OtoColors.Emerald)
            StatusTag("Patron Hakan", OtoColors.Crimson)
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onStartAuction,
            modifier = Modifier.fillMaxWidth().height(46.dp),
            shape = RoundedCornerShape(6.dp),
            enabled = save.inventory.size < save.tier.capacity,
            colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt)
        ) {
            Text(
                text = if (save.inventory.size < save.tier.capacity) "Yeni İhaleye Gir" else "Galeri Kapasitesi Dolu",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
private fun VipOrdersPane(save: GameSaveState, onFulfillVip: (VipOrder, String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(save.vipOrders, key = { it.id }) { order ->
            val matching = save.inventory.firstOrNull { car ->
                !car.isConsignment &&
                    car.segment == order.segment &&
                    car.year >= order.minYear &&
                    car.actualKm <= order.maxKm &&
                    (!order.requiresInspected || car.inspected) &&
                    (!order.requiresCleanChassis || car.actualParts[PartZone.SASE] == PartCondition.ORIJINAL)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OtoColors.Surface, RoundedCornerShape(8.dp))
                    .border(1.dp, if (matching != null) OtoColors.Emerald else OtoColors.Border, RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Verified, contentDescription = null, tint = OtoColors.Gold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(order.clientName, style = MaterialTheme.typography.titleMedium)
                    }
                    StatusTag("Prim +${MoneyFormat.tlCompact(order.bonusCash)}", OtoColors.Gold)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${order.segment.label}  ·  ${order.minYear}+  ·  Maks ${MoneyFormat.km(order.maxKm)}",
                    style = tnumStyle(MaterialTheme.typography.bodyMedium.copy(color = OtoColors.TextPrimary))
                )
                Text(
                    text = "Şase temiz şartı: ${if (order.requiresCleanChassis) "Evet" else "Hayır"}  ·  Son gün: G${order.expiresOnDay}",
                    style = tnumStyle(MaterialTheme.typography.bodySmall)
                )
                Spacer(Modifier.height(10.dp))
                if (matching != null) {
                    Button(
                        onClick = { onFulfillVip(order, matching.uid) },
                        modifier = Modifier.fillMaxWidth().height(38.dp),
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Emerald, contentColor = OtoColors.Asphalt)
                    ) {
                        Text(
                            text = "${matching.brand} ${matching.model} ile Teslim Et",
                            style = MaterialTheme.typography.labelLarge.copy(color = OtoColors.Asphalt, fontWeight = FontWeight.Bold)
                        )
                    }
                } else {
                    Text(
                        text = "Galeride şartlara uyan ekspertizli araç bulunmuyor.",
                        style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextMuted)
                    )
                }
            }
        }
    }
}
