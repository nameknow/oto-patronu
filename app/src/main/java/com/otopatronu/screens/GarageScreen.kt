package com.otopatronu.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.GridView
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.otopatronu.components.CarCard
import com.otopatronu.components.MoneyFormat
import com.otopatronu.data.GameSaveState
import com.otopatronu.engine.EconomyEngine
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@Composable
fun GarageScreen(
    save: GameSaveState,
    onGoMarket: () -> Unit,
    onInspectOwned: (String) -> Unit,
    onOpenWorkshop: (String) -> Unit,
    onOpenSellSheet: (String) -> Unit
) {
    val capText = if (save.tier.capacity == Int.MAX_VALUE) "Sınırsız" else "${save.tier.capacity}"

    Column(modifier = Modifier.fillMaxSize().background(OtoColors.Asphalt)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.GridView, contentDescription = null, tint = OtoColors.TextMuted, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Garaj: ${save.inventory.size}/$capText",
                style = tnumStyle(MaterialTheme.typography.titleMedium.copy(color = OtoColors.TextSecondary))
            )
        }

        if (save.inventory.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Outlined.DirectionsCar,
                    contentDescription = null,
                    tint = OtoColors.TextMuted.copy(alpha = 0.7f),
                    modifier = Modifier.size(56.dp)
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Garaj bomboş...\nKedi bile gitti. Hadi araba bul!",
                    style = MaterialTheme.typography.titleMedium.copy(color = OtoColors.TextSecondary),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = onGoMarket,
                    colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("SarıSite'ye Git", fontWeight = FontWeight.ExtraBold)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(save.inventory, key = { it.uid }) { car ->
                    val offers = save.buyerOffers.count { it.carUid == car.uid }
                    val fair = EconomyEngine.calculateFairMarketValue(car, save.season, save.activeEvent, !car.inspected)
                    val badge = when {
                        offers > 0 -> "$offers Teklif"
                        car.isListedForSale -> "Satışta"
                        else -> "Garajda"
                    }
                    CarCard(
                        car = car,
                        priceLabel = if (car.isListedForSale) "İlan Fiyatı" else "Tahmini Değer",
                        priceValue = if (car.isListedForSale) car.listingPrice else fair,
                        badgeText = badge,
                        badgeColor = if (offers > 0) OtoColors.Emerald else if (car.isListedForSale) OtoColors.Gold else OtoColors.TextSecondary,
                        subtitleNote = "Alış: ${MoneyFormat.tl(car.purchasePrice)} · Temizlik %${car.cleaningLevel} · Mekanik %${car.mechanicalLevel}",
                        onClick = { onInspectOwned(car.uid) },
                        actions = {
                            OutlinedButton(
                                onClick = { onInspectOwned(car.uid) },
                                modifier = Modifier.weight(1f),
                                border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(brush = SolidColor(OtoColors.Border)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Eksper", color = OtoColors.TextPrimary, style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = { onOpenWorkshop(car.uid) },
                                modifier = Modifier.weight(1f),
                                border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(brush = SolidColor(OtoColors.Gold)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Sanayi", color = OtoColors.Gold, style = MaterialTheme.typography.labelMedium)
                            }
                            Button(
                                onClick = { onOpenSellSheet(car.uid) },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Emerald, contentColor = OtoColors.Asphalt),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(if (offers > 0) "Teklif ($offers)" else "Satış", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    )
                }
            }
        }
    }
}
