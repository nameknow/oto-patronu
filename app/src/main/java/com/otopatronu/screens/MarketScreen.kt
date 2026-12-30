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
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import com.otopatronu.components.CarCard
import com.otopatronu.data.AcquisitionChannel
import com.otopatronu.data.GameSaveState
import com.otopatronu.data.MarketChannelTab
import com.otopatronu.data.VehicleSegment
import com.otopatronu.data.VipOrder
import com.otopatronu.theme.OtoColors

private enum class MarketSort(val label: String) {
    DEFAULT("Önerilen"),
    PRICE_ASC("Ucuz → Pahalı"),
    YEAR_DESC("En Yeni"),
    KM_ASC("En Düşük KM")
}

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
    var selectedSegment by remember { mutableStateOf<VehicleSegment?>(null) }
    var sortMode by remember { mutableStateOf(MarketSort.DEFAULT) }

    Column(modifier = Modifier.fillMaxSize().background(OtoColors.Asphalt)) {
        // Channel selector bar (Sarı Site style header)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(OtoColors.Surface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MarketChannelTab.entries.forEach { tab ->
                val active = tab == selectedChannel
                Box(
                    modifier = Modifier
                        .background(if (active) OtoColors.Gold else OtoColors.Elevated, RoundedCornerShape(10.dp))
                        .border(1.dp, if (active) OtoColors.Gold else OtoColors.Border, RoundedCornerShape(10.dp))
                        .clickable { onSelectChannel(tab) }
                        .padding(horizontal = 13.dp, vertical = 7.dp)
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

                // Segment filter & sort strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .background(OtoColors.CyanDim, RoundedCornerShape(8.dp))
                            .border(1.dp, OtoColors.Cyan.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .clickable {
                                val entries = MarketSort.entries
                                sortMode = entries[(sortMode.ordinal + 1) % entries.size]
                            }
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.SwapVert, contentDescription = null, tint = OtoColors.Cyan, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(sortMode.label, style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Cyan))
                    }

                    FilterPill("Tümü", selectedSegment == null) { selectedSegment = null }
                    VehicleSegment.entries.forEach { seg ->
                        FilterPill(seg.shortLabel, selectedSegment == seg) {
                            selectedSegment = if (selectedSegment == seg) null else seg
                        }
                    }
                }

                val baseList = save.listings.filter {
                    it.car.channel == targetChannel && (selectedSegment == null || it.car.segment == selectedSegment)
                }
                val filtered = when (sortMode) {
                    MarketSort.DEFAULT -> baseList
                    MarketSort.PRICE_ASC -> baseList.sortedBy { it.askingPrice }
                    MarketSort.YEAR_DESC -> baseList.sortedByDescending { it.car.year }
                    MarketSort.KM_ASC -> baseList.sortedBy { it.car.disclosedKm }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (filtered.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(OtoColors.Surface, RoundedCornerShape(14.dp))
                                    .border(1.dp, OtoColors.Border, RoundedCornerShape(14.dp))
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Bu filtrede bugün ilan yok. Filtreyi temizle veya yeni güne geç.",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                    items(filtered, key = { it.id }) { listing ->
                        val badge = when (targetChannel) {
                            AcquisitionChannel.ICRA_BANKA -> "Riskli · İcra"
                            AcquisitionChannel.ACIL_NAKIT -> "Acil Fırsat"
                            else -> listing.archetype.label
                        }
                        val badgeColor = when (targetChannel) {
                            AcquisitionChannel.ICRA_BANKA -> OtoColors.Crimson
                            AcquisitionChannel.ACIL_NAKIT -> OtoColors.Amber
                            else -> OtoColors.Cyan
                        }
                        CarCard(
                            car = listing.car,
                            priceLabel = "İlan Fiyatı",
                            priceValue = listing.askingPrice,
                            badgeText = badge,
                            badgeColor = badgeColor,
                            subtitleNote = "${listing.sellerName}: \"${listing.note}\"",
                            onClick = { onOpenListing(listing.id) },
                            actions = {
                                OutlinedButton(
                                    onClick = { onOpenListing(listing.id) },
                                    modifier = Modifier.weight(1f).height(38.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp),
                                    border = ButtonDefaults.outlinedButtonBorder(true).copy(brush = SolidColor(OtoColors.Border))
                                ) {
                                    Text("Ekspertiz & İncele", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.TextPrimary))
                                }
                                if (targetChannel == AcquisitionChannel.ICRA_BANKA) {
                                    Button(
                                        onClick = { onBuyInstant(listing.id) },
                                        modifier = Modifier.weight(1f).height(38.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Crimson, contentColor = OtoColors.TextPrimary)
                                    ) {
                                        Text("Kapalı Al", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                    }
                                } else {
                                    Button(
                                        onClick = { onNegotiateListing(listing.id) },
                                        modifier = Modifier.weight(1f).height(38.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt)
                                    ) {
                                        Text("Ara & Pazarlık", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Asphalt, fontWeight = FontWeight.Bold))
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
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(if (selected) OtoColors.GoldDim else OtoColors.Surface, RoundedCornerShape(8.dp))
            .border(1.dp, if (selected) OtoColors.Gold else OtoColors.Border, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                color = if (selected) OtoColors.Gold else OtoColors.TextSecondary
            )
        )
    }
}
