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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otopatronu.components.CarStoryCard
import com.otopatronu.components.InspectionDiagram
import com.otopatronu.components.MoneyFormat
import com.otopatronu.components.SellerClaimsCard
import com.otopatronu.components.SellerProfileCard
import com.otopatronu.components.StatusTag
import com.otopatronu.components.TurkishPlateBadge
import com.otopatronu.components.ValueConfidenceCard
import com.otopatronu.components.formatCountdown
import com.otopatronu.components.rememberNowMs
import com.otopatronu.data.AcquisitionChannel
import com.otopatronu.data.CarCatalog
import com.otopatronu.data.CarPhotoBox
import com.otopatronu.data.GameSaveState
import com.otopatronu.data.MarketListing
import com.otopatronu.engine.InspectionEngine
import com.otopatronu.engine.LogisticsEngine
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@Composable
fun ListingDetailScreen(
    save: GameSaveState,
    listing: MarketListing,
    hasTowTruck: Boolean = false,
    onBack: () -> Unit,
    onOpenCall: () -> Unit,
    onScheduleMeeting: () -> Unit,
    onOpenInspect: () -> Unit,
    onNegotiate: () -> Unit,
    onBuyInstant: () -> Unit
) {
    val car = listing.car
    val nowMs by rememberNowMs()
    var showInstantBuyConfirm by androidx.compose.runtime.remember(listing.id) {
        androidx.compose.runtime.mutableStateOf(false)
    }
    val plate = CarCatalog.plateForUid(car.uid)
    val city = CarCatalog.cityForUid(car.uid)
    val estimate = InspectionEngine.estimateValueRange(car, save.season, save.activeEvent)
    val dealPct = InspectionEngine.dealScorePercent(listing.askingPrice, car, save.season, save.activeEvent)
    val isUrgent = car.channel == AcquisitionChannel.ACIL_NAKIT || listing.isFlash
    val flashLeftSec = if (listing.isFlash) LogisticsEngine.remainingSeconds(listing.flashExpiresAtMs, nowMs) else 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OtoColors.Asphalt)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(OtoColors.Surface)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Geri", tint = OtoColors.TextPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("${car.year} ${car.brand} ${car.model}", style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Text("${car.engineDesc} · ${car.fuel.label} · ${car.transmission.label}", style = MaterialTheme.typography.bodySmall)
            }
            Text(
                text = MoneyFormat.tl(listing.askingPrice),
                style = tnumStyle(MaterialTheme.typography.titleMedium.copy(color = OtoColors.Gold, fontWeight = FontWeight.ExtraBold)),
                modifier = Modifier.padding(end = 8.dp)
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(OtoColors.Elevated)
                        .border(1.dp, OtoColors.Border, RoundedCornerShape(14.dp))
                ) {
                    CarPhotoBox(
                        car = car,
                        showColorBadge = true,
                        colorBadgeAlignment = Alignment.TopEnd,
                        modifier = Modifier.fillMaxSize()
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (listing.isFlash && flashLeftSec > 0) {
                            StatusTag("FLAŞ · ${formatCountdown(flashLeftSec)}", OtoColors.Asphalt, OtoColors.Gold)
                        } else if (isUrgent) {
                            StatusTag("ACİL", OtoColors.TextPrimary, OtoColors.Crimson)
                        }
                        if (listing.isNew) {
                            StatusTag("YENİ", OtoColors.Asphalt, OtoColors.Cyan)
                        }
                        if (dealPct >= 5) {
                            StatusTag("%$dealPct Altı", OtoColors.Asphalt, OtoColors.Emerald)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                    ) {
                        TurkishPlateBadge(plate)
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(OtoColors.Asphalt.copy(alpha = 0.82f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = OtoColors.Gold, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(3.dp))
                        Text(city, style = MaterialTheme.typography.labelSmall.copy(color = OtoColors.TextPrimary))
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(OtoColors.Surface)
                        .border(1.dp, OtoColors.Border, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = listing.title.ifBlank { "${car.year} ${car.brand} ${car.model}" },
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SpecPill("KM", MoneyFormat.km(car.disclosedKm))
                        SpecPill("Tramer", if (car.disclosedTramer == 0L) "Yok" else MoneyFormat.tl(car.disclosedTramer))
                        SpecPill("Segment", car.segment.shortLabel)
                    }
                    Text(
                        text = listing.description.ifBlank { listing.note },
                        style = MaterialTheme.typography.bodyMedium.copy(color = OtoColors.TextSecondary)
                    )
                }
            }

            item {
                SellerProfileCard(
                    listing = listing,
                    onCallSeller = onOpenCall,
                    onScheduleMeeting = onScheduleMeeting
                )
            }

            item { ValueConfidenceCard(estimate = estimate, askingPrice = listing.askingPrice) }
            item { CarStoryCard(car = car) }
            item { SellerClaimsCard(claims = listing.claims) }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Dokun-İncele Ekspertiz Şeması", style = MaterialTheme.typography.titleSmall)
                    InspectionDiagram(
                        parts = car.disclosedParts,
                        inspected = car.inspected,
                        car = car
                    )
                }
            }
        }

        // Sticky bottom action bar (360dp-safe)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(OtoColors.Surface)
                .border(1.dp, OtoColors.Border)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (car.canInspect) {
                OutlinedButton(
                    onClick = onOpenInspect,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = OtoColors.Cyan)
                ) {
                    Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("İncele", style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                }
            }
            Button(
                onClick = onNegotiate,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Outlined.Handshake, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "Pazarlık Yap",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    maxLines = 1,
                    softWrap = false
                )
            }
            OutlinedButton(
                onClick = { showInstantBuyConfirm = true },
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = OtoColors.Emerald)
            ) {
                Icon(Icons.Outlined.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(3.dp))
                Text("Al", style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
            }
        }
    }

    if (showInstantBuyConfirm) {
        val breakdown = com.otopatronu.engine.DealCostEngine.calculateBuyCosts(
            offerPrice = listing.askingPrice,
            car = car,
            season = save.season,
            activeEvent = save.activeEvent,
            hasTowTruck = hasTowTruck
        )
        androidx.compose.ui.window.Dialog(onDismissRequest = { showInstantBuyConfirm = false }) {
            com.otopatronu.components.DealConfirmationCard(
                carTitle = "${car.year} ${car.brand} ${car.model}",
                breakdown = breakdown,
                availableCash = save.cash,
                onCancel = { showInstantBuyConfirm = false },
                onConfirm = {
                    showInstantBuyConfirm = false
                    onBuyInstant()
                }
            )
        }
    }
}

@Composable
private fun SpecPill(label: String, value: String) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(OtoColors.Elevated)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = OtoColors.TextMuted))
        Text(value, style = tnumStyle(MaterialTheme.typography.labelMedium.copy(color = OtoColors.TextPrimary, fontWeight = FontWeight.Bold)))
    }
}
