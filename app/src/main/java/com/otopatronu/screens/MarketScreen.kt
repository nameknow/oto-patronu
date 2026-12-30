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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otopatronu.components.CarCard
import com.otopatronu.components.SariSiteListingCard
import com.otopatronu.data.GameSaveState
import com.otopatronu.data.MarketChannelTab
import com.otopatronu.data.VehicleSegment
import com.otopatronu.data.VipOrder
import com.otopatronu.theme.OtoColors

@Composable
fun MarketScreen(
    save: GameSaveState,
    selectedChannel: MarketChannelTab,
    favorites: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onSelectChannel: (MarketChannelTab) -> Unit,
    onScanMarket: () -> Unit,
    onInspectListing: (String) -> Unit,
    onBuyInstant: (String) -> Unit,
    onNegotiateListing: (String) -> Unit,
    onStartAuction: () -> Unit,
    onFulfillVip: (VipOrder, String) -> Unit,
    onOpenSellSheet: (String) -> Unit
) {
    var topSegment by remember { mutableIntStateOf(0) } // 0: Ilanlar, 1: Ilanlarim, 2: VIP
    var activeFilter by remember { mutableStateOf("TUMU") } // TUMU, TAKIP, UST
    var sortAscending by remember { mutableStateOf(true) }

    val filteredListings = remember(save.listings, activeFilter, sortAscending, favorites) {
        val base = when (activeFilter) {
            "TAKIP" -> save.listings.filter { favorites.contains(it.id) }
            "UST" -> save.listings.filter { it.car.segment in setOf(VehicleSegment.SUV, VehicleSegment.SPOR_LUKS) }
            else -> save.listings
        }
        if (sortAscending) base.sortedBy { it.askingPrice } else base.sortedByDescending { it.askingPrice }
    }

    Column(modifier = Modifier.fillMaxSize().background(OtoColors.Asphalt)) {
        // Iconic Yellow sarisite.com Header Banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(OtoColors.Gold)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "sarısite.com",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = OtoColors.Asphalt,
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp
                    )
                )
                Text(
                    text = "memleketin yarısı burada",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = OtoColors.Asphalt.copy(alpha = 0.78f),
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ),
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .clickable { onScanMarket() }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Outlined.Radar, contentDescription = null, tint = OtoColors.Asphalt, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Piyasayı Tara",
                        style = MaterialTheme.typography.labelLarge.copy(color = OtoColors.Asphalt, fontWeight = FontWeight.Bold)
                    )
                }
                Text(
                    text = "Ücretsiz · ${save.listings.size} aktif ilan",
                    style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Asphalt.copy(alpha = 0.75f))
                )
            }
        }

        // 3-Way Segmented Control (Ilanlar | Ilanlarim | VIP)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(OtoColors.Surface)
                .padding(3.dp)
        ) {
            listOf("İlanlar", "İlanlarım", "VIP Sipariş").forEachIndexed { idx, label ->
                val selected = topSegment == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (selected) OtoColors.CardHighlight else Color.Transparent)
                        .clickable { topSegment = idx }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (selected) OtoColors.TextPrimary else OtoColors.TextMuted,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    )
                }
            }
        }

        when (topSegment) {
            0 -> {
                // Filter Chips Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterPill("Tümü", activeFilter == "TUMU", null) { activeFilter = "TUMU" }
                    FilterPill("Takiptekiler", activeFilter == "TAKIP", Icons.Outlined.StarBorder) { activeFilter = "TAKIP" }
                    FilterPill("Üst Segment", activeFilter == "UST", Icons.Outlined.AutoAwesome) { activeFilter = "UST" }
                    FilterPill(
                        text = if (sortAscending) "Ucuzdan Pahalıya" else "Pahalıdan Ucuza",
                        selected = false,
                        icon = Icons.Outlined.SwapVert
                    ) { sortAscending = !sortAscending }
                }

                Spacer(Modifier.height(6.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (filteredListings.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(OtoColors.Surface)
                                    .border(1.dp, OtoColors.Border, RoundedCornerShape(16.dp))
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Bu filtrede ilan yok. 'Piyasayı Tara' ile yeni güne geçebilirsin.",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    } else {
                        items(filteredListings, key = { it.id }) { listing ->
                            SariSiteListingCard(
                                listing = listing,
                                currentDay = save.day,
                                isFavorite = favorites.contains(listing.id),
                                onToggleFavorite = { onToggleFavorite(listing.id) },
                                onOpenDetail = { onInspectListing(listing.id) },
                                onCallSeller = { onNegotiateListing(listing.id) }
                            )
                        }
                    }
                }
            }

            1 -> {
                val myListed = save.inventory.filter { it.isListedForSale }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (myListed.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(OtoColors.Surface)
                                    .border(1.dp, OtoColors.Border, RoundedCornerShape(16.dp))
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Aktif satış ilanın yok. Garaj sekmesinden araçlarını ilana çıkarabilirsin.", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    } else {
                        items(myListed, key = { it.uid }) { car ->
                            val offers = save.buyerOffers.count { it.carUid == car.uid }
                            CarCard(
                                car = car,
                                priceLabel = "İlan Fiyatın",
                                priceValue = car.listingPrice,
                                badgeText = if (offers > 0) "$offers Teklif" else "İlanda",
                                badgeColor = if (offers > 0) OtoColors.Emerald else OtoColors.Gold,
                                onClick = { onOpenSellSheet(car.uid) }
                            )
                        }
                    }
                }
            }

            else -> {
                VipOrdersPane(save = save, onFulfillVip = onFulfillVip)
            }
        }
    }
}

@Composable
private fun FilterPill(
    text: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) OtoColors.Gold else OtoColors.Surface)
            .border(1.dp, if (selected) OtoColors.Gold else OtoColors.Border, RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(horizontal = 13.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) OtoColors.Asphalt else OtoColors.TextPrimary,
                modifier = Modifier.size(14.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                color = if (selected) OtoColors.Asphalt else OtoColors.TextPrimary,
                fontWeight = FontWeight.Bold
            )
        )
    }
}
