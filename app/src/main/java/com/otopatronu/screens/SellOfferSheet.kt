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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.components.MoneyFormat
import com.otopatronu.data.BuyerOffer
import com.otopatronu.data.CarInstance
import com.otopatronu.data.CarPhotoBox
import com.otopatronu.data.MarketEvent
import com.otopatronu.data.Season
import com.otopatronu.engine.EconomyEngine
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellOfferSheet(
    car: CarInstance,
    offers: List<BuyerOffer>,
    season: Season,
    activeEvent: MarketEvent?,
    onDismiss: () -> Unit,
    onListForSale: (price: Long, hideFlaws: Boolean) -> Unit,
    onNegotiateOffer: (offerId: String, hideFlaws: Boolean) -> Unit,
    onAcceptOfferInstant: (offerId: String, hideFlaws: Boolean) -> Unit
) {
    val fair = remember(car.uid, season, activeEvent) {
        EconomyEngine.calculateFairMarketValue(car, season, activeEvent, !car.inspected)
    }
    var listPrice by remember(car.uid) {
        mutableLongStateOf(if (car.listingPrice > 0L) car.listingPrice else fair)
    }
    var hideFlaws by remember(car.uid) { mutableStateOf(!car.hiddenFlawDisclosedOnSale) }
    val minPrice = (fair * 0.78).roundToLong().coerceAtLeast(EconomyEngine.MIN_CAR_VALUE)
    val maxPrice = (fair * 1.32).roundToLong().coerceAtLeast(minPrice + 20_000L)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = OtoColors.Surface,
        contentColor = OtoColors.TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .width(92.dp)
                        .height(66.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, OtoColors.Border, RoundedCornerShape(10.dp))
                ) {
                    CarPhotoBox(car = car, showColorBadge = true, modifier = Modifier.fillMaxSize())
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("${car.year} ${car.brand} ${car.model}", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Piyasa değeri: ${MoneyFormat.tl(fair)}  ·  Alış: ${MoneyFormat.tl(car.purchasePrice)}",
                        style = tnumStyle(MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary))
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OtoColors.Elevated, RoundedCornerShape(8.dp))
                    .border(1.dp, if (hideFlaws && car.hiddenFlaws.isNotEmpty()) OtoColors.Crimson else OtoColors.Border, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (hideFlaws) "Kusuru Gizle (Riskli)" else "Dürüst Satış",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = if (hideFlaws && car.hiddenFlaws.isNotEmpty()) OtoColors.Crimson else OtoColors.Emerald
                        )
                    )
                    Text(
                        text = if (hideFlaws) "Kısa vadede +%6 marj; sonradan iade ve itibar cezası riski." else "İtibar artışı ve sıfır iade riski sağlar.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(Modifier.width(8.dp))
                Switch(
                    checked = hideFlaws,
                    onCheckedChange = { hideFlaws = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = OtoColors.Asphalt,
                        checkedTrackColor = OtoColors.Crimson,
                        uncheckedThumbColor = OtoColors.TextPrimary,
                        uncheckedTrackColor = OtoColors.Border
                    )
                )
            }

            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("İlan Fiyatı", style = MaterialTheme.typography.labelLarge)
                Text(
                    text = MoneyFormat.tl(listPrice),
                    style = tnumStyle(MaterialTheme.typography.titleMedium.copy(color = OtoColors.Gold))
                )
            }
            Slider(
                value = listPrice.toFloat().coerceIn(minPrice.toFloat(), maxPrice.toFloat()),
                onValueChange = { listPrice = ((it / 5_000f).roundToLong() * 5_000L) },
                valueRange = minPrice.toFloat()..maxPrice.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = OtoColors.Gold,
                    activeTrackColor = OtoColors.Gold,
                    inactiveTrackColor = OtoColors.Border
                )
            )
            Button(
                onClick = { onListForSale(listPrice, hideFlaws); onDismiss() },
                modifier = Modifier.fillMaxWidth().height(42.dp),
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt)
            ) {
                Text(
                    text = if (car.isListedForSale) "İlan Fiyatını Güncelle" else "İlana Çıkar",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider(thickness = 1.dp, color = OtoColors.Border)
            Spacer(Modifier.height(12.dp))
            Text("Gelen Alıcı Teklifleri (${offers.size})", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))

            if (offers.isEmpty()) {
                Text(
                    text = "Henüz aktif teklif yok. İlanı açık tutup günü bitirdiğinde alıcılar gelir.",
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                offers.forEach { offer ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .background(OtoColors.Elevated, RoundedCornerShape(8.dp))
                            .border(1.dp, OtoColors.Border, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(offer.buyerName, style = MaterialTheme.typography.titleSmall)
                                Text(offer.archetype.label, style = MaterialTheme.typography.bodySmall)
                            }
                            Text(
                                text = MoneyFormat.tl(offer.offerPrice),
                                style = tnumStyle(MaterialTheme.typography.titleMedium.copy(color = OtoColors.Emerald))
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onNegotiateOffer(offer.id, hideFlaws) },
                                modifier = Modifier.weight(1f).height(36.dp),
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp),
                                border = ButtonDefaults.outlinedButtonBorder(true).copy(brush = SolidColor(OtoColors.Gold))
                            ) {
                                Text("Pazarlık", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Gold))
                            }
                            Button(
                                onClick = { onAcceptOfferInstant(offer.id, hideFlaws) },
                                modifier = Modifier.weight(1f).height(36.dp),
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Emerald, contentColor = OtoColors.Asphalt)
                            ) {
                                Text("Kabul Et", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Asphalt, fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }
    }
}
