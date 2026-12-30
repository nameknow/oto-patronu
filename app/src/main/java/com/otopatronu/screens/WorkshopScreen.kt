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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.components.MoneyFormat
import com.otopatronu.components.StatusTag
import com.otopatronu.data.CarModType
import com.otopatronu.data.CarPhotoBox
import com.otopatronu.data.GameSaveState
import com.otopatronu.engine.EconomyEngine
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@Composable
fun WorkshopScreen(
    save: GameSaveState,
    selectedCarUid: String?,
    onSelectCar: (String) -> Unit,
    onApplyMod: (String, CarModType) -> Unit,
    onBack: (() -> Unit)? = null
) {
    if (save.inventory.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize().background(OtoColors.Asphalt).padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Outlined.Build, contentDescription = null, tint = OtoColors.TextMuted, modifier = Modifier.size(40.dp))
            Spacer(Modifier.height(10.dp))
            Text("Sanayi için araç gerekli", style = MaterialTheme.typography.titleMedium)
            Text("Bakım, revizyon veya modifiye için önce galerine bir araç ekle.", style = MaterialTheme.typography.bodyMedium)
        }
        return
    }

    val selectedCar = save.inventory.firstOrNull { it.uid == selectedCarUid } ?: save.inventory.first()
    val currentValue = EconomyEngine.calculateFairMarketValue(selectedCar, save.season, save.activeEvent)
    val discountPct = (save.tier.workshopDiscount * 100).toInt()

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(OtoColors.Asphalt),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onBack != null) {
                        androidx.compose.material3.IconButton(onClick = onBack) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Geri",
                                tint = OtoColors.TextPrimary
                            )
                        }
                    }
                    Text("Sanayi & Modifiye", style = MaterialTheme.typography.titleLarge)
                }
                if (discountPct > 0) {
                    StatusTag("Esnaf İndirimi %$discountPct", OtoColors.Emerald)
                }
            }
        }

        // Vehicle selector chips
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                save.inventory.forEach { car ->
                    val active = car.uid == selectedCar.uid
                    Box(
                        modifier = Modifier
                            .background(if (active) OtoColors.Gold else OtoColors.Surface, RoundedCornerShape(6.dp))
                            .border(1.dp, if (active) OtoColors.Gold else OtoColors.Border, RoundedCornerShape(6.dp))
                            .clickable { onSelectCar(car.uid) }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "${car.brand} ${car.model}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (active) OtoColors.Asphalt else OtoColors.TextSecondary,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                    }
                }
            }
        }

        // Telemetry header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OtoColors.Surface, RoundedCornerShape(8.dp))
                    .border(1.dp, OtoColors.Border, RoundedCornerShape(8.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(116.dp)
                            .height(82.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, OtoColors.Border, RoundedCornerShape(10.dp))
                    ) {
                        CarPhotoBox(
                            car = selectedCar,
                            showColorBadge = true,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("${selectedCar.year} ${selectedCar.brand} ${selectedCar.model}", style = MaterialTheme.typography.titleMedium)
                        Text(selectedCar.segment.label, style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "Güncel Değer: ${MoneyFormat.tl(currentValue)}",
                            style = tnumStyle(MaterialTheme.typography.titleSmall.copy(color = OtoColors.Gold))
                        )
                    }
                }
                MeterRow("Temizlik", selectedCar.cleaningLevel, OtoColors.Emerald)
                MeterRow("Mekanik Kondisyon", selectedCar.mechanicalLevel, if (selectedCar.mechanicalLevel >= 75) OtoColors.Emerald else OtoColors.Amber)
            }
        }

        // Mod options
        items(CarModType.entries, key = { it.name }) { mod ->
            val quote = EconomyEngine.calculateModQuote(selectedCar, mod, save.tier, save.season, save.activeEvent)
            val deltaColor = when {
                quote.estimatedValueDelta > 0L -> OtoColors.Emerald
                quote.estimatedValueDelta < 0L -> OtoColors.Crimson
                else -> OtoColors.TextSecondary
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OtoColors.Surface, RoundedCornerShape(8.dp))
                    .border(
                        1.dp,
                        if (quote.estimatedValueDelta < 0L && quote.available) OtoColors.Crimson.copy(alpha = 0.6f) else OtoColors.Border,
                        RoundedCornerShape(8.dp)
                    )
                    .padding(12.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(mod.label, style = MaterialTheme.typography.titleSmall)
                        Text(mod.description, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(MoneyFormat.tl(quote.cost), style = tnumStyle(MaterialTheme.typography.titleSmall.copy(color = OtoColors.TextPrimary)))
                        Text(
                            text = "Etki: ${MoneyFormat.tlSigned(quote.estimatedValueDelta)}",
                            style = tnumStyle(MaterialTheme.typography.labelSmall.copy(color = deltaColor))
                        )
                    }
                }
                quote.warning?.let { warn ->
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = if (quote.estimatedValueDelta < 0L) OtoColors.Crimson else OtoColors.Amber, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = warn,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = if (quote.estimatedValueDelta < 0L) OtoColors.Crimson else OtoColors.Amber
                            )
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { onApplyMod(selectedCar.uid, mod) },
                    enabled = quote.available && save.cash >= quote.cost,
                    modifier = Modifier.fillMaxWidth().height(36.dp),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (quote.available) OtoColors.Gold else OtoColors.Elevated,
                        contentColor = OtoColors.Asphalt
                    )
                ) {
                    Text(
                        text = when {
                            !quote.available -> "Gerekmiyor / Uygulandı"
                            save.cash < quote.cost -> "Nakit Yetersiz"
                            else -> "Uygula"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun MeterRow(label: String, value: Int, color: androidx.compose.ui.graphics.Color) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelSmall)
            Text(MoneyFormat.percent(value), style = tnumStyle(MaterialTheme.typography.labelSmall.copy(color = color)))
        }
        LinearProgressIndicator(
            progress = { (value / 100f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(5.dp),
            color = color,
            trackColor = OtoColors.Border
        )
    }
}
