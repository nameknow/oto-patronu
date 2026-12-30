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
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.components.MoneyFormat
import com.otopatronu.components.StatusTag
import com.otopatronu.data.GameSaveState
import com.otopatronu.data.PartCondition
import com.otopatronu.data.PartZone
import com.otopatronu.data.VipOrder
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@Composable
internal fun AuctionEntryPane(save: GameSaveState, onStartAuction: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .background(OtoColors.Surface, RoundedCornerShape(16.dp))
            .border(1.dp, OtoColors.Gold.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Outlined.Gavel, contentDescription = null, tint = OtoColors.Gold, modifier = Modifier.size(44.dp))
        Spacer(Modifier.height(10.dp))
        Text("MezatOto Canlı İhale Salonu", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(6.dp))
        Text(
            text = "3 rakip galericiye karşı canlı artırmaya katıl. Beden dilini oku, blöfleri yakala ve fırsat araçları kap.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusTag("Kurnaz Kemal", OtoColors.Amber)
            StatusTag("Ağırbaşlı Selim", OtoColors.Emerald)
            StatusTag("Patron Hakan", OtoColors.Crimson)
        }
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = onStartAuction,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp),
            enabled = save.inventory.size < save.tier.capacity,
            colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt)
        ) {
            Text(
                text = if (save.inventory.size < save.tier.capacity) "Canlı İhaleye Katıl" else "Galeri Kapasitesi Dolu",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
internal fun VipOrdersPane(save: GameSaveState, onFulfillVip: (VipOrder, String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(save.vipOrders, key = { it.id }) { order ->
            val matching = save.inventory.firstOrNull { car ->
                !car.isConsignment &&
                    car.segment == order.segment &&
                    car.year >= order.minYear &&
                    car.actualKm <= order.maxKm &&
                    (!order.requiresInspected || car.inspected) &&
                    (!order.requiresCleanChassis || car.actualParts[PartZone.SASE] == PartCondition.ORIJINAL)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OtoColors.Surface, RoundedCornerShape(14.dp))
                    .border(1.dp, if (matching != null) OtoColors.Emerald else OtoColors.Border, RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Verified, contentDescription = null, tint = OtoColors.Gold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(order.clientName, style = MaterialTheme.typography.titleMedium)
                    }
                    StatusTag("Prim +${MoneyFormat.tlCompact(order.bonusCash)}", OtoColors.Gold)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${order.segment.label}  ·  ${order.minYear}+  ·  Maks ${MoneyFormat.km(order.maxKm)}",
                    style = tnumStyle(MaterialTheme.typography.bodyMedium.copy(color = OtoColors.TextPrimary))
                )
                Text(
                    text = "Şase temiz şartı: ${if (order.requiresCleanChassis) "Evet" else "Hayır"}  ·  Son gün: G${order.expiresOnDay}",
                    style = tnumStyle(MaterialTheme.typography.bodySmall)
                )
                Spacer(Modifier.height(10.dp))
                if (matching != null) {
                    Button(
                        onClick = { onFulfillVip(order, matching.uid) },
                        modifier = Modifier.fillMaxWidth().height(40.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Emerald, contentColor = OtoColors.Asphalt)
                    ) {
                        Text(
                            text = "${matching.brand} ${matching.model} ile Teslim Et",
                            style = MaterialTheme.typography.labelLarge.copy(color = OtoColors.Asphalt, fontWeight = FontWeight.Bold)
                        )
                    }
                } else {
                    Text(
                        text = "Galeride şartlara uyan ekspertizli araç bulunmuyor.",
                        style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextMuted)
                    )
                }
            }
        }
    }
}
