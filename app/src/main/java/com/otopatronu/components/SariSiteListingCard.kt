package com.otopatronu.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otopatronu.data.AcquisitionChannel
import com.otopatronu.data.CarCatalog
import com.otopatronu.data.CarPhotoBox
import com.otopatronu.data.MarketEvent
import com.otopatronu.data.MarketListing
import com.otopatronu.data.Season
import com.otopatronu.engine.InspectionEngine
import com.otopatronu.engine.LogisticsEngine
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@Composable
fun SariSiteListingCard(
    listing: MarketListing,
    currentDay: Int,
    season: Season,
    activeEvent: MarketEvent?,
    nowMs: Long,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onOpenDetail: () -> Unit,
    onCallSeller: () -> Unit
) {
    val car = listing.car
    val plate = CarCatalog.plateForUid(car.uid)
    val city = CarCatalog.cityForUid(car.uid)
    val isUrgent = car.channel == AcquisitionChannel.ACIL_NAKIT || listing.isFlash
    val flashLeft = if (listing.isFlash) LogisticsEngine.remainingSeconds(listing.flashExpiresAtMs, nowMs) else 0
    val dealPct = InspectionEngine.dealScorePercent(listing.askingPrice, car, season, activeEvent)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(OtoColors.Surface)
            .border(
                width = if (listing.isFlash) 1.5.dp else 1.dp,
                color = if (listing.isFlash) OtoColors.Gold else OtoColors.Border,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onOpenDetail() }
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(126.dp)
                    .height(94.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, OtoColors.Border, RoundedCornerShape(12.dp))
            ) {
                CarPhotoBox(
                    car = car,
                    showColorBadge = true,
                    colorBadgeAlignment = Alignment.TopEnd,
                    modifier = Modifier.matchParentSize()
                )
                if (listing.isFlash && flashLeft > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(5.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(OtoColors.Gold)
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "FLAŞ ${formatCountdown(flashLeft)}",
                            style = tnumStyle(MaterialTheme.typography.labelSmall.copy(color = OtoColors.Asphalt, fontWeight = FontWeight.Black, fontSize = 9.sp))
                        )
                    }
                } else if (isUrgent) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(5.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(OtoColors.Crimson)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("ACİL", style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 9.sp))
                    }
                } else if (listing.isNew) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(5.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(OtoColors.Cyan)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("YENİ", style = MaterialTheme.typography.labelSmall.copy(color = OtoColors.Asphalt, fontWeight = FontWeight.ExtraBold, fontSize = 9.sp))
                    }
                }

                TurkishPlateBadge(
                    plate = plate,
                    modifier = Modifier.align(Alignment.BottomStart).padding(5.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${car.brand} ${car.model}",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (dealPct >= 6) {
                        StatusTag("%$dealPct Altı", OtoColors.Asphalt, OtoColors.Emerald)
                    }
                }
                Text(
                    text = listing.title.ifBlank { listing.note },
                    style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.TextPrimary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${car.year} · ${MoneyFormat.km(car.disclosedKm)} · ${car.fuel.label}",
                    style = tnumStyle(MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary)),
                    maxLines = 1
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = OtoColors.TextMuted, modifier = Modifier.size(12.dp))
                    Text(
                        text = "$city · ${listing.persona.label}",
                        style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextMuted),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(1.dp))
                Text(
                    text = MoneyFormat.tl(listing.askingPrice),
                    style = tnumStyle(MaterialTheme.typography.titleMedium.copy(color = OtoColors.Gold, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp))
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = "Favori",
                    tint = if (isFavorite) OtoColors.Gold else OtoColors.TextMuted,
                    modifier = Modifier.size(24.dp).clickable { onToggleFavorite() }
                )
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(OtoColors.Emerald)
                        .clickable { onCallSeller() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Call, contentDescription = "Satıcıyı Ara", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}
