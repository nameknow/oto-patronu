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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otopatronu.data.CarCatalog
import com.otopatronu.data.CarInstance
import com.otopatronu.data.PartCondition
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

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
    val plate = CarCatalog.plateForUid(car.uid)
    val city = CarCatalog.cityForUid(car.uid)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(OtoColors.Surface)
            .border(1.dp, OtoColors.Border, RoundedCornerShape(16.dp))
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
    ) {
        // Full-width Studio Car Showcase Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(116.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(OtoColors.Elevated, OtoColors.Asphalt)
                    )
                )
        ) {
            CarSilhouetteCanvas(
                segment = car.segment,
                paintColorHex = car.colorHex,
                hasSportPackage = car.hasSportPackage,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 6.dp)
            )

            // Top-left Segment + Year pill
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .background(OtoColors.Asphalt.copy(alpha = 0.82f), RoundedCornerShape(6.dp))
                    .border(1.dp, OtoColors.Border, RoundedCornerShape(6.dp))
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "${car.year} · ${car.segment.shortLabel}",
                    style = tnumStyle(
                        MaterialTheme.typography.labelSmall.copy(
                            color = OtoColors.TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                )
            }

            // Top-right status badge
            if (!badgeText.isNullOrBlank()) {
                Box(modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)) {
                    StatusTag(text = badgeText, color = badgeColor)
                }
            }

            // Bottom-left Turkish TR License Plate
            TurkishPlateBadge(
                plate = plate,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
            )

            // Bottom-right City/District
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .background(OtoColors.Asphalt.copy(alpha = 0.78f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = OtoColors.TextSecondary,
                    modifier = Modifier.size(11.dp)
                )
                Spacer(Modifier.width(2.dp))
                Text(
                    text = city,
                    style = MaterialTheme.typography.labelSmall.copy(color = OtoColors.TextSecondary, fontSize = 10.sp)
                )
            }
        }

        // Card Body
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${car.brand} ${car.model}",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                        maxLines = 1
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${MoneyFormat.km(shownKm)} · ${car.fuel.label} · ${car.transmission.label} · ${car.engineDesc}",
                        style = tnumStyle(MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary)),
                        maxLines = 1
                    )
                }
                Spacer(Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = priceLabel,
                        style = MaterialTheme.typography.labelSmall.copy(color = OtoColors.TextMuted)
                    )
                    Text(
                        text = MoneyFormat.tl(priceValue),
                        style = tnumStyle(
                            MaterialTheme.typography.titleMedium.copy(
                                color = OtoColors.Gold,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                        )
                    )
                }
            }

            Spacer(Modifier.height(9.dp))

            // Condition & Tramer chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val bodySummary = when {
                    changedCount > 0 -> "$changedCount Değişen"
                    paintedCount > 0 -> "$paintedCount Boyalı"
                    else -> "Hatasız"
                }
                val bodyColor = when {
                    changedCount > 0 -> OtoColors.Crimson
                    paintedCount > 0 -> OtoColors.Amber
                    else -> OtoColors.Emerald
                }
                StatusTag(text = bodySummary, color = bodyColor)
                StatusTag(
                    text = if (shownTramer > 0L) "Tramer ${MoneyFormat.tlCompact(shownTramer)}" else "Tramersiz",
                    color = if (shownTramer > 25_000L) OtoColors.Crimson else if (shownTramer > 0L) OtoColors.Amber else OtoColors.Emerald
                )
                StatusTag(
                    text = if (car.inspected) "Ekspertizli" else if (!car.canInspect) "Eksper Yok" else "Eksper Bekliyor",
                    color = if (car.inspected) OtoColors.Cyan else if (!car.canInspect) OtoColors.Crimson else OtoColors.TextMuted
                )
            }

            if (!subtitleNote.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(OtoColors.Elevated.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Outlined.ChatBubbleOutline,
                        contentDescription = null,
                        tint = OtoColors.Gold,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = subtitleNote,
                        style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary, fontSize = 11.sp),
                        maxLines = 2
                    )
                }
            }

            if (actions != null) {
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(thickness = 1.dp, color = OtoColors.Border.copy(alpha = 0.6f))
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    content = actions
                )
            }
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
                .padding(horizontal = 3.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "TR",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        Text(
            text = plate,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
            style = tnumStyle(
                MaterialTheme.typography.labelSmall.copy(
                    color = Color(0xFF0F172A),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            )
        )
    }
}

@Composable
fun StatusTag(text: String, color: Color) {
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.14f), RoundedCornerShape(6.dp))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = tnumStyle(
                MaterialTheme.typography.labelSmall.copy(color = color, fontWeight = FontWeight.SemiBold)
            ),
            maxLines = 1
        )
    }
}
