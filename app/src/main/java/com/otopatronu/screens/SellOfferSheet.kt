package com.otopatronu.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.components.MoneyFormat
import com.otopatronu.components.StatusTag
import com.otopatronu.data.BuyerOffer
import com.otopatronu.data.CarInstance
import com.otopatronu.data.CarPhotoBox
import com.otopatronu.data.MarketEvent
import com.otopatronu.data.PersonaBank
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
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
        sheetState = sheetState,
        containerColor = OtoColors.Surface,
        contentColor = OtoColors.TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CarPhotoBox(
                    car = car,
                    showColorBadge = true,
                    modifier = Modifier
                        .size(92.dp, 64.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, OtoColors.Border, RoundedCornerShape(10.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text("${car.year} ${car.brand} ${car.model}", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Piyasa: ${MoneyFormat.tl(fair)} · Maliyet: ${MoneyFormat.tl(car.purchasePrice + car.expensesSpent)}",
                        style = tnumStyle(MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary))
                    )
                }
            }

            // Listing price controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(OtoColors.Elevated)
                    .border(1.dp, OtoColors.Border, RoundedCornerShape(10.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("İlan Fiyatı", style = MaterialTheme.typography.titleSmall)
                    AnimatedContent(targetState = listPrice, label = "list_price") { p ->
                        Text(
                            text = MoneyFormat.tl(p),
                            style = tnumStyle(MaterialTheme.typography.titleMedium.copy(color = OtoColors.Gold, fontWeight = FontWeight.ExtraBold))
                        )
                    }
                }
                Slider(
                    value = listPrice.toFloat().coerceIn(minPrice.toFloat(), maxPrice.toFloat()),
                    onValueChange = { raw -> listPrice = ((raw / 1_000f).roundToLong() * 1_000L).coerceIn(minPrice, maxPrice) },
                    valueRange = minPrice.toFloat()..maxPrice.toFloat(),
                    colors = SliderDefaults.colors(thumbColor = OtoColors.Gold, activeTrackColor = OtoColors.Gold)
                )
                if (car.hiddenFlaws.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Kusurları Gizle (Riskli)", style = MaterialTheme.typography.labelLarge)
                            Text("Daha yüksek teklif gelir ama iade/tazminat riski doğar.", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(
                            checked = hideFlaws,
                            onCheckedChange = { hideFlaws = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = OtoColors.Crimson)
                        )
                    }
                }
                Button(
                    onClick = { onListForSale(listPrice, hideFlaws) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (car.isListedForSale) "İlan Fiyatını Güncelle" else "SarıSite'de İlana Çıkar",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
                }
            }

            HorizontalDivider(color = OtoColors.Border)
            Text("Gelen Alıcı Teklifleri (${offers.size})", style = MaterialTheme.typography.titleSmall)

            if (offers.isEmpty()) {
                Text(
                    text = "Henüz aktif teklif yok. Fiyatı makul tutup vitrinde bekle — canlı piyasa alıcıları otomatik teklif gönderir.",
                    style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary)
                )
            } else {
                offers.forEach { offer ->
                    BuyerOfferRow(
                        offer = offer,
                        carCost = car.purchasePrice + car.expensesSpent,
                        onNegotiate = { onNegotiateOffer(offer.id, hideFlaws) },
                        onAccept = { onAcceptOfferInstant(offer.id, hideFlaws) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BuyerOfferRow(
    offer: BuyerOffer,
    carCost: Long,
    onNegotiate: () -> Unit,
    onAccept: () -> Unit
) {
    val tradeCar = offer.tradeInCar
    val netProfit = offer.offerPrice - carCost
    val profitColor = if (netProfit >= 0L) OtoColors.Emerald else OtoColors.Crimson
    val quote = PersonaBank.buyerOfferDialogue(offer.persona, tradeCar != null, offer.isRivalBulk)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(OtoColors.Elevated)
            .border(1.dp, if (tradeCar != null) OtoColors.Cyan.copy(alpha = 0.6f) else OtoColors.Border, RoundedCornerShape(10.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(offer.buyerName, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                Text(offer.persona.label, style = MaterialTheme.typography.bodySmall)
            }
            if (tradeCar != null) {
                StatusTag("TAKAS + NAKİT", OtoColors.Asphalt, OtoColors.Cyan)
            } else if (offer.isRivalBulk) {
                StatusTag("TOPTAN HIZLI", OtoColors.Asphalt, OtoColors.Amber)
            }
        }

        Text("\"$quote\"", style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary))

        if (tradeCar != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(OtoColors.Surface)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CarPhotoBox(car = tradeCar, modifier = Modifier.size(64.dp, 42.dp).clip(RoundedCornerShape(6.dp)))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Outlined.SwapHoriz, contentDescription = null, tint = OtoColors.Cyan, modifier = Modifier.size(14.dp))
                        Text("${tradeCar.year} ${tradeCar.brand} ${tradeCar.model}", style = MaterialTheme.typography.labelLarge)
                    }
                    Text(
                        text = "${MoneyFormat.km(tradeCar.disclosedKm)} · Takas Değeri: ${MoneyFormat.tl(offer.tradeInValue)}",
                        style = tnumStyle(MaterialTheme.typography.bodySmall)
                    )
                    Text(
                        text = "Üste Nakit: +${MoneyFormat.tl(offer.cashTopUp)}  (Toplam ${MoneyFormat.tl(offer.offerPrice)})",
                        style = tnumStyle(MaterialTheme.typography.labelMedium.copy(color = OtoColors.Emerald, fontWeight = FontWeight.Bold))
                    )
                }
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = MoneyFormat.tl(offer.offerPrice),
                    style = tnumStyle(MaterialTheme.typography.titleMedium.copy(color = OtoColors.Gold, fontWeight = FontWeight.ExtraBold))
                )
                Text(
                    text = "Net: ${MoneyFormat.tlSigned(netProfit)}",
                    style = tnumStyle(MaterialTheme.typography.labelMedium.copy(color = profitColor, fontWeight = FontWeight.Bold))
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (tradeCar == null) {
                OutlinedButton(
                    onClick = onNegotiate,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) { Text("Pazarlık Yap", style = MaterialTheme.typography.labelMedium) }
            }
            Button(
                onClick = onAccept,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (tradeCar != null) OtoColors.Cyan else OtoColors.Emerald,
                    contentColor = OtoColors.Asphalt
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = if (tradeCar != null) "Takası Kabul Et" else "Hemen Sat",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                )
            }
        }
    }
}
