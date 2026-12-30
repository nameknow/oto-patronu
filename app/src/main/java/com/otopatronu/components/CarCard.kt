package com.otopatronu.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.material3.HorizontalDivider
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
import com.otopatronu.data.CarInstance
import com.otopatronu.data.CarPhotoBox
import com.otopatronu.data.MarketListing
import com.otopatronu.data.PartCondition
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@Composable
fun SariSiteListingCard(
    listing: MarketListing,
    currentDay: Int,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onOpenDetail: () -> Unit,
    onCallSeller: () -> Unit,
    modifier: Modifier = Modifier
) {
    val car = listing.car
    val shownKm = if (car.inspected) car.actualKm else car.disclosedKm
    val city = CarCatalog.cityForUid(car.uid)
    val daysLeft = (listing.expiresOnDay - currentDay).coerceAtLeast(1)
    val isUrgent = car.channel == AcquisitionChannel.ACIL_NAKIT || daysLeft <= 1
    val headline = "${car.brand} ${car.model} - ${listing.note}".uppercase()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(OtoColors.Surface)
            .border(1.dp, OtoColors.Border, RoundedCornerShape(16.dp))
            .clickable { onOpenDetail() }
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(126.dp)
                    .height(92.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, OtoColors.Border, RoundedCornerShape(12.dp))
            ) {
                CarPhotoBox(car = car, modifier = Modifier.matchParentSize())
                TurkishPlateBadge(
                    plate = CarCatalog.plateForUid(car.uid),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(5.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = headline,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = OtoColors.TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        lineHeight = 18.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${car.year}  ·  ${MoneyFormat.km(shownKm)}",
                    style = tnumStyle(MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary, fontSize = 12.sp)),
                    maxLines = 1
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = OtoColors.Crimson,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = city,
                        style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextMuted, fontSize = 12.sp),
                        maxLines = 1
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (isUrgent) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(OtoColors.Crimson)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "ACİL",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                    }
                    if (car.inspected) {
                        StatusTag("Ekspertizli", OtoColors.Cyan)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = MoneyFormat.tl(listing.askingPrice),
                style = tnumStyle(
                    MaterialTheme.typography.titleLarge.copy(
                        color = OtoColors.TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                )
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "$daysLeft gün",
                    style = tnumStyle(MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextMuted))
                )
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = "Takip Et",
                    tint = OtoColors.Gold,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onToggleFavorite() }
                )
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(OtoColors.Emerald)
                        .clickable { onCallSeller() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Call,
                        contentDescription = "Satıcıyı Ara",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CarCard(
    car: CarInstance,
    priceLabel: String,
    priceValue: Long,
    badgeText: String? = null,
    badgeColor: Color = OtoColors.Gold,
    subtitleNote: String? = null,
    onClick: (() -> Unit)? = null,
    actions: @Composable (RowScope.() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val shownParts = if (car.inspected) car.actualParts else car.disclosedParts
    val changedCount = shownParts.count { it.value == PartCondition.DEGISEN || it.value == PartCondition.ISLEMLI }
    val paintedCount = shownParts.count { it.value == PartCondition.BOYALI || it.value == PartCondition.LOKAL_BOYALI }
    val shownKm = if (car.inspected) car.actualKm else car.disclosedKm
    val shownTramer = if (car.inspected) car.actualTramer else car.disclosedTramer

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(OtoColors.Surface)
            .border(1.dp, OtoColors.Border, RoundedCornerShape(16.dp))
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(86.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, OtoColors.Border, RoundedCornerShape(12.dp))
            ) {
                CarPhotoBox(car = car, modifier = Modifier.matchParentSize())
                TurkishPlateBadge(
                    plate = CarCatalog.plateForUid(car.uid),
                    modifier = Modifier.align(Alignment.BottomStart).padding(4.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${car.brand} ${car.model}",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (!badgeText.isNullOrBlank()) {
                        Spacer(Modifier.width(6.dp))
                        StatusTag(text = badgeText, color = badgeColor)
                    }
                }
                Text(
                    text = "${car.year} · ${MoneyFormat.km(shownKm)} · ${car.fuel.label}",
                    style = tnumStyle(MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary)),
                    maxLines = 1
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    val bodySummary = when {
                        changedCount > 0 -> "$changedCount Değişen"
                        paintedCount > 0 -> "$paintedCount Boyalı"
                        else -> "Hatasız"
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        StatusTag(
                            text = bodySummary,
                            color = if (changedCount > 0) OtoColors.Crimson else if (paintedCount > 0) OtoColors.Amber else OtoColors.Emerald
                        )
                        if (shownTramer > 0L) {
                            StatusTag("Tramer", OtoColors.Amber)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(priceLabel, style = MaterialTheme.typography.labelSmall.copy(color = OtoColors.TextMuted))
                        Text(
                            text = MoneyFormat.tl(priceValue),
                            style = tnumStyle(MaterialTheme.typography.titleMedium.copy(color = OtoColors.Gold, fontWeight = FontWeight.ExtraBold))
                        )
                    }
                }
            }
        }

        if (!subtitleNote.isNullOrBlank()) {
            Text(
                text = subtitleNote,
                style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary),
                maxLines = 2
            )
        }

        if (actions != null) {
            HorizontalDivider(thickness = 1.dp, color = OtoColors.Border.copy(alpha = 0.6f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                content = actions
            )
        }
    }
}

@Composable
fun TurkishPlateBadge(plate: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFFF1F5F9))
            .border(1.dp, Color(0xFF0F172A), RoundedCornerShape(4.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .background(OtoColors.PlateBlue)
                .padding(horizontal = 3.dp, vertical = 1.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "TR",
                style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Bold)
            )
        }
        Text(
            text = plate,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
            style = tnumStyle(MaterialTheme.typography.labelSmall.copy(color = Color(0xFF0F172A), fontSize = 8.sp, fontWeight = FontWeight.ExtraBold))
        )
    }
}

@Composable
fun StatusTag(text: String, color: Color) {
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.16f), RoundedCornerShape(6.dp))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = tnumStyle(MaterialTheme.typography.labelSmall.copy(color = color, fontWeight = FontWeight.SemiBold)),
            maxLines = 1
        )
    }
}
