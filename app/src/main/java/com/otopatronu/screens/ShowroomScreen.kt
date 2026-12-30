package com.otopatronu.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Nightlight
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material.icons.outlined.Storefront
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
import com.otopatronu.data.GameSaveState
import com.otopatronu.engine.CareerProgression
import com.otopatronu.engine.EconomyEngine
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@Composable
fun ShowroomScreen(
    save: GameSaveState,
    onEndDay: () -> Unit,
    onGoToMarket: () -> Unit,
    onOpenInspect: (String) -> Unit,
    onOpenWorkshop: (String) -> Unit,
    onOpenSellSheet: (String) -> Unit
) {
    val dailyCost = CareerProgression.dailyFixedExpenses(save)
    val dailyPassive = CareerProgression.dailyPassiveIncome(save)
    val dailyNet = dailyPassive - dailyCost

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(OtoColors.Asphalt),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(save.galleryName, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "${save.tier.level}. ${save.tier.title}",
                        style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.Gold)
                    )
                }
                Button(
                    onClick = onEndDay,
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt)
                ) {
                    Icon(Icons.Outlined.Nightlight, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Günü Bitir", style = MaterialTheme.typography.labelLarge.copy(color = OtoColors.Asphalt))
                }
            }
        }

        // Daily net telemetry + active event
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OtoColors.Surface, RoundedCornerShape(8.dp))
                    .border(1.dp, OtoColors.Border, RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Gün Sonu Sabit Gider", style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "${MoneyFormat.tlSigned(dailyNet)} / gün",
                        style = tnumStyle(
                            MaterialTheme.typography.labelLarge.copy(
                                color = if (dailyNet >= 0L) OtoColors.Emerald else OtoColors.Crimson
                            )
                        )
                    )
                }
                if (save.pendingDisputes.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Bekleyen ${save.pendingDisputes.size} tüketici uyuşmazlığı dosyası var.",
                        style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.Crimson)
                    )
                }
                save.activeEvent?.let { ev ->
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            Icons.Outlined.Newspaper,
                            contentDescription = null,
                            tint = OtoColors.Gold,
                            modifier = Modifier.size(15.dp).padding(top = 2.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Column {
                            Text(ev.title, style = MaterialTheme.typography.titleSmall.copy(color = OtoColors.TextPrimary))
                            Text(ev.summary, style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary))
                        }
                    }
                }
            }
        }

        if (save.inventory.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(OtoColors.Surface, RoundedCornerShape(8.dp))
                        .border(1.dp, OtoColors.Border, RoundedCornerShape(8.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Outlined.Storefront,
                        contentDescription = null,
                        tint = OtoColors.TextMuted,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("Galeride araç yok", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Pazardan araç alıp ekspertiz ve bakım ile kâr marjını büyüt.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onGoToMarket,
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt)
                    ) {
                        Text("Pazara Git", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        } else {
            items(save.inventory, key = { it.uid }) { car ->
                val fair = EconomyEngine.calculateFairMarketValue(car, save.season, save.activeEvent, !car.inspected)
                val offerCount = save.buyerOffers.count { it.carUid == car.uid }
                val badgeText = when {
                    car.isConsignment -> "Konsinye"
                    offerCount > 0 -> "$offerCount Teklif"
                    car.isListedForSale -> "İlanda"
                    else -> "Parkta"
                }
                val badgeColor = when {
                    offerCount > 0 -> OtoColors.Emerald
                    car.isConsignment -> OtoColors.Amber
                    car.isListedForSale -> OtoColors.Gold
                    else -> OtoColors.TextSecondary
                }
                val note = if (car.isConsignment) {
                    "Emanet satış komisyonu: ${MoneyFormat.tl(car.consignmentCommission)}"
                } else {
                    "Alış: ${MoneyFormat.tl(car.purchasePrice)}  ·  Temizlik %${car.cleaningLevel}  ·  Mekanik %${car.mechanicalLevel}"
                }

                CarCard(
                    car = car,
                    priceLabel = if (car.isListedForSale) "İlan Fiyatı" else "Piyasa Değeri",
                    priceValue = if (car.isListedForSale && car.listingPrice > 0L) car.listingPrice else fair,
                    badgeText = badgeText,
                    badgeColor = badgeColor,
                    subtitleNote = note,
                    onClick = { onOpenInspect(car.uid) },
                    actions = {
                        OutlinedButton(
                            onClick = { onOpenInspect(car.uid) },
                            modifier = Modifier.weight(1f).height(36.dp),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            border = ButtonDefaults.outlinedButtonBorder(true).copy(brush = SolidColor(OtoColors.Border))
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.FactCheck, contentDescription = null, modifier = Modifier.size(14.dp), tint = OtoColors.TextPrimary)
                            Spacer(Modifier.width(4.dp))
                            Text("Rapor", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.TextPrimary))
                        }
                        OutlinedButton(
                            onClick = { onOpenWorkshop(car.uid) },
                            modifier = Modifier.weight(1f).height(36.dp),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            border = ButtonDefaults.outlinedButtonBorder(true).copy(brush = SolidColor(OtoColors.Border))
                        ) {
                            Icon(Icons.Outlined.Build, contentDescription = null, modifier = Modifier.size(14.dp), tint = OtoColors.TextPrimary)
                            Spacer(Modifier.width(4.dp))
                            Text("Sanayi", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.TextPrimary))
                        }
                        Button(
                            onClick = { onOpenSellSheet(car.uid) },
                            modifier = Modifier.weight(1f).height(36.dp),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (offerCount > 0) OtoColors.Emerald else OtoColors.Gold,
                                contentColor = OtoColors.Asphalt
                            )
                        ) {
                            Icon(Icons.Outlined.Sell, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (offerCount > 0) "Teklifler" else "Sat",
                                style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Asphalt, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                )
            }
        }
    }
}
