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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.components.MoneyFormat
import com.otopatronu.components.StatusTag
import com.otopatronu.data.CarPhotoBox
import com.otopatronu.data.ClaimStatus
import com.otopatronu.data.MarketListing
import com.otopatronu.engine.InspectionEngine
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@Composable
fun MeetingsPane(
    meetings: List<MarketListing>,
    onInspect: (String) -> Unit,
    onNegotiate: (String) -> Unit,
    onCall: (String) -> Unit,
    onCancelMeeting: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (meetings.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(OtoColors.Surface)
                        .border(1.dp, OtoColors.Border, RoundedCornerShape(16.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Henüz ayarlanmış görüşme yok. İlanlardaki yeşil arama butonuna basıp satıcıyla konuşarak 'Görüşme Ayarla' diyebilirsin.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            items(meetings, key = { it.id }) { listing ->
                val car = listing.car
                val conf = InspectionEngine.confidencePercent(car)
                val lies = listing.claims.count { it.status == ClaimStatus.LIE }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(OtoColors.Surface)
                        .border(1.dp, OtoColors.Border, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CarPhotoBox(car = car, modifier = Modifier.size(84.dp, 58.dp).clip(RoundedCornerShape(8.dp)))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${car.year} ${car.brand} ${car.model}", style = MaterialTheme.typography.titleMedium, maxLines = 1)
                            Text("${listing.sellerName} · ${listing.persona.label}", style = MaterialTheme.typography.bodySmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = MoneyFormat.tl(listing.askingPrice),
                                    style = tnumStyle(MaterialTheme.typography.titleSmall.copy(color = OtoColors.Gold, fontWeight = FontWeight.ExtraBold))
                                )
                                StatusTag("Güven %$conf", OtoColors.Cyan, OtoColors.CyanDim)
                                if (lies > 0) StatusTag("$lies Yalan", OtoColors.Crimson, OtoColors.CrimsonDim)
                            }
                        }
                        IconButton(onClick = { onCancelMeeting(listing.id) }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Vazgeç", tint = OtoColors.TextMuted)
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { onInspect(listing.id) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("İncele", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { onCall(listing.id) },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = OtoColors.Emerald)
                        ) {
                            Icon(Icons.Outlined.Call, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("Ara", style = MaterialTheme.typography.labelMedium)
                        }
                        Button(
                            onClick = { onNegotiate(listing.id) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Outlined.Handshake, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("Pazarlık", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }
    }
}
