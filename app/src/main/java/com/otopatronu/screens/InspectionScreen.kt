package com.otopatronu.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.GppBad
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.components.CarSilhouetteCanvas
import com.otopatronu.components.InspectionDiagram
import com.otopatronu.components.MoneyFormat
import com.otopatronu.components.StatusTag
import com.otopatronu.components.TurkishPlateBadge
import com.otopatronu.components.conditionColor
import com.otopatronu.data.CarCatalog
import com.otopatronu.data.CarInstance
import com.otopatronu.data.DialogueBank
import com.otopatronu.data.PartZone
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@Composable
fun InspectionScreen(
    car: CarInstance,
    priceLabel: String,
    priceValue: Long,
    isListing: Boolean,
    sellerLabel: String?,
    onBack: () -> Unit,
    onRunInspection: () -> Unit,
    onStartNegotiation: (() -> Unit)? = null,
    onBuyInstant: (() -> Unit)? = null
) {
    val shownParts = if (car.inspected) car.actualParts else car.disclosedParts
    val shownKm = if (car.inspected) car.actualKm else car.disclosedKm
    val shownTramer = if (car.inspected) car.actualTramer else car.disclosedTramer

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OtoColors.Asphalt)
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Geri", tint = OtoColors.TextPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("${car.year} ${car.brand} ${car.model}", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${car.segment.label} · ${car.colorName} · ${car.engineDesc}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(priceLabel, style = MaterialTheme.typography.labelSmall)
                Text(
                    MoneyFormat.tl(priceValue),
                    style = tnumStyle(MaterialTheme.typography.titleMedium.copy(color = OtoColors.Gold, fontWeight = FontWeight.Bold))
                )
            }
        }

        // Studio Showcase Header with Plate & City
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(136.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.verticalGradient(listOf(OtoColors.Elevated, OtoColors.Surface)))
                .border(1.dp, OtoColors.Border, RoundedCornerShape(16.dp))
        ) {
            CarSilhouetteCanvas(
                segment = car.segment,
                paintColorHex = car.colorHex,
                hasSportPackage = car.hasSportPackage,
                modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 10.dp)
            )
            TurkishPlateBadge(
                plate = CarCatalog.plateForUid(car.uid),
                modifier = Modifier.align(Alignment.BottomStart).padding(10.dp)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .background(OtoColors.Asphalt.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(CarCatalog.cityForUid(car.uid), style = MaterialTheme.typography.labelSmall.copy(color = OtoColors.TextSecondary))
            }
        }

        if (!car.inspected && !car.canInspect) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OtoColors.CrimsonDim, RoundedCornerShape(12.dp))
                    .border(1.dp, OtoColors.Crimson, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = OtoColors.Crimson, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "İcra dosyalarında ekspertiz izni yok. Gizli kilometre veya şase riski alıcıya aittir.",
                    style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextPrimary)
                )
            }
        }

        if (car.inspected && car.hiddenFlaws.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OtoColors.CrimsonDim, RoundedCornerShape(14.dp))
                    .border(1.dp, OtoColors.Crimson, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.GppBad, contentDescription = null, tint = OtoColors.Crimson, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("YALAN YAKALANDI · PAZARLIK KOZU AÇILDI", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Crimson, fontWeight = FontWeight.Bold))
                }
                car.hiddenFlaws.forEach { flaw ->
                    Text("• ${flaw.label} tespit edildi (Pazarlıkta masaya koyabilirsin)", style = MaterialTheme.typography.bodyMedium.copy(color = OtoColors.TextPrimary))
                }
            }
        } else if (car.inspected) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OtoColors.EmeraldDim, RoundedCornerShape(12.dp))
                    .border(1.dp, OtoColors.Emerald.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Verified, contentDescription = null, tint = OtoColors.Emerald, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Ekspertiz raporu temiz: Satıcının gizlediği ağır kusur bulunamadı.",
                    style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextPrimary)
                )
            }
        }

        InspectionDiagram(parts = shownParts, inspected = car.inspected)

        // Core telemetry table
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(OtoColors.Surface, RoundedCornerShape(14.dp))
                .border(1.dp, OtoColors.Border, RoundedCornerShape(14.dp))
                .padding(14.dp)
        ) {
            TelemetryRow("Kilometre (OBD)", MoneyFormat.km(shownKm))
            HorizontalDivider(Modifier.padding(vertical = 7.dp), thickness = 1.dp, color = OtoColors.Border)
            TelemetryRow("Tramer / Hasar Kaydı", if (shownTramer > 0L) MoneyFormat.tl(shownTramer) else "Kayıt Yok")
            HorizontalDivider(Modifier.padding(vertical = 7.dp), thickness = 1.dp, color = OtoColors.Border)
            TelemetryRow("Rapor Durumu", if (car.inspected) "Onaylı Ekspertiz (%100)" else "Sadece Satıcı Beyanı")
            if (!sellerLabel.isNullOrBlank()) {
                HorizontalDivider(Modifier.padding(vertical = 7.dp), thickness = 1.dp, color = OtoColors.Border)
                TelemetryRow("Satıcı", sellerLabel)
            }
        }

        // 8-zone detailed breakdown with realistic micron readings
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(OtoColors.Surface, RoundedCornerShape(14.dp))
                .border(1.dp, OtoColors.Border, RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text("8 PARÇA EKSPERTİZ & BOYA MİKRON RAPORU", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Gold))
            PartZone.entries.forEach { zone ->
                val cond = shownParts[zone]
                val isCore = zone in setOf(PartZone.SASE, PartZone.MOTOR, PartZone.SANZIMAN)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(zone.label, style = MaterialTheme.typography.bodyMedium.copy(color = OtoColors.TextPrimary))
                    if (cond != null) {
                        val isHiddenCore = !car.inspected && isCore
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (car.inspected && !isCore) {
                                Text(
                                    text = DialogueBank.micronReading(cond),
                                    style = tnumStyle(MaterialTheme.typography.labelSmall.copy(color = OtoColors.TextMuted))
                                )
                            }
                            StatusTag(
                                text = if (isHiddenCore) "Kontrol Edilmedi" else cond.label,
                                color = if (isHiddenCore) OtoColors.TextMuted else conditionColor(cond, car.inspected)
                            )
                        }
                    }
                }
            }
        }

        if (!car.inspected && car.canInspect) {
            OutlinedButton(
                onClick = onRunInspection,
                modifier = Modifier.fillMaxWidth().height(46.dp),
                shape = RoundedCornerShape(12.dp),
                border = ButtonDefaults.outlinedButtonBorder(true).copy(brush = SolidColor(OtoColors.Cyan))
            ) {
                Text(
                    text = "Tam Ekspertiz & OBD Tarama (${MoneyFormat.tl(car.inspectionFee)})",
                    style = tnumStyle(MaterialTheme.typography.labelLarge.copy(color = OtoColors.Cyan, fontWeight = FontWeight.Bold))
                )
            }
        }

        if (isListing) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (car.canInspect && onStartNegotiation != null) {
                    Button(
                        onClick = onStartNegotiation,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt)
                    ) {
                        Text("Ara & Pazarlık Yap", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
                if (onBuyInstant != null) {
                    Button(
                        onClick = onBuyInstant,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (car.canInspect) OtoColors.Elevated else OtoColors.Crimson,
                            contentColor = OtoColors.TextPrimary
                        )
                    ) {
                        Text("Hemen Al", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun TelemetryRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(color = OtoColors.TextSecondary))
        Text(value, style = tnumStyle(MaterialTheme.typography.titleSmall.copy(color = OtoColors.TextPrimary)))
    }
}
