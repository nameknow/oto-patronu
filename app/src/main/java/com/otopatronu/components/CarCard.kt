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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(OtoColors.Surface, RoundedCornerShape(8.dp))
            .border(1.dp, OtoColors.Border, RoundedCornerShape(8.dp))
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CarSilhouetteCanvas(
                segment = car.segment,
                paintColorHex = car.colorHex,
                hasSportPackage = car.hasSportPackage,
                modifier = Modifier
                    .width(104.dp)
                    .height(58.dp)
                    .background(OtoColors.Asphalt, RoundedCornerShape(6.dp))
                    .border(1.dp, OtoColors.Border, RoundedCornerShape(6.dp))
                    .padding(4.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${car.brand} ${car.model}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                        maxLines = 1
                    )
                    if (!badgeText.isNullOrBlank()) {
                        Spacer(Modifier.width(6.dp))
                        StatusTag(text = badgeText, color = badgeColor)
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "${car.year}  ·  ${car.fuel.label}  ·  ${car.transmission.label}",
                    style = tnumStyle(MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary))
                )
                Spacer(Modifier.height(5.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = MoneyFormat.km(shownKm),
                        style = tnumStyle(MaterialTheme.typography.labelMedium.copy(color = OtoColors.TextSecondary))
                    )
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = priceLabel, style = MaterialTheme.typography.labelSmall.copy(color = OtoColors.TextMuted))
                        Text(
                            text = MoneyFormat.tl(priceValue),
                            style = tnumStyle(
                                MaterialTheme.typography.titleMedium.copy(
                                    color = OtoColors.Gold,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        HorizontalDivider(thickness = 1.dp, color = OtoColors.Border)
        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                text = if (car.inspected) "Ekspertizli" else if (!car.canInspect) "Eksper Yok" else "Bekliyor",
                color = if (car.inspected) OtoColors.Emerald else if (!car.canInspect) OtoColors.Crimson else OtoColors.TextMuted
            )
        }

        if (!subtitleNote.isNullOrBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitleNote,
                style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary, fontSize = 11.sp),
                maxLines = 2
            )
        }

        if (actions != null) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                content = actions
            )
        }
    }
}

@Composable
fun StatusTag(text: String, color: Color) {
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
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
