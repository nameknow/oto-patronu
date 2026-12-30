package com.otopatronu.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.components.SellerClaimsCard
import com.otopatronu.data.CallTopic
import com.otopatronu.data.CarPhotoBox
import com.otopatronu.data.MarketListing
import com.otopatronu.data.TalkOption
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SellerCallSheet(
    listing: MarketListing,
    onAskTopic: (CallTopic) -> Unit,
    onSendTalk: (TalkOption) -> Unit,
    onScheduleMeeting: () -> Unit,
    onGoNegotiate: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var subTab by remember { mutableIntStateOf(0) } // 0 = Sorular, 1 = İddialar
    var showTalkPicker by remember { mutableStateOf(false) }
    val patienceColor = when {
        listing.sellerPatience >= 55 -> OtoColors.Emerald
        listing.sellerPatience >= 25 -> OtoColors.Amber
        else -> OtoColors.Crimson
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = OtoColors.Surface,
        contentColor = OtoColors.TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CarPhotoBox(
                    car = listing.car,
                    modifier = Modifier.size(64.dp, 44.dp).clip(RoundedCornerShape(8.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(listing.sellerName, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    Text(
                        "${listing.persona.label} · ${listing.car.year} ${listing.car.model}",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Sabır %${listing.sellerPatience}",
                        style = tnumStyle(MaterialTheme.typography.labelMedium.copy(color = patienceColor, fontWeight = FontWeight.Bold))
                    )
                    LinearProgressIndicator(
                        progress = { (listing.sellerPatience / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.width(72.dp).height(5.dp).clip(RoundedCornerShape(3.dp)),
                        color = patienceColor,
                        trackColor = OtoColors.Elevated
                    )
                }
            }

            // Chat log
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp, max = 200.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(OtoColors.Asphalt)
                    .border(1.dp, OtoColors.Border, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listing.callLog) { msg ->
                    val align = if (msg.isPlayer) Alignment.End else Alignment.Start
                    val bg = when {
                        msg.isHint -> OtoColors.GoldDim
                        msg.isPlayer -> OtoColors.EmeraldDim
                        else -> OtoColors.Elevated
                    }
                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = align) {
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(bg)
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (msg.isHint) {
                                    Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = OtoColors.Gold, modifier = Modifier.size(13.dp))
                                }
                                Text(
                                    text = msg.speaker,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (msg.isHint) OtoColors.Gold else OtoColors.TextMuted
                                    )
                                )
                            }
                            Text(msg.text, style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextPrimary))
                        }
                    }
                }
            }

            // Sub-tabs: Sorular | İddialar (N)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CallTabChip("Sorular", selected = subTab == 0, modifier = Modifier.weight(1f)) { subTab = 0 }
                CallTabChip("İddialar (${listing.claims.size})", selected = subTab == 1, modifier = Modifier.weight(1f)) { subTab = 1 }
            }

            if (subTab == 0) {
                if (showTalkPicker && !listing.talkUsed && !listing.callBlocked) {
                    Text("Muhabbet Konusu Seç (Sabır Yeniler & İpucu Açar):", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Gold))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        TalkOption.entries.forEach { opt ->
                            OutlinedButton(
                                onClick = { onSendTalk(opt); showTalkPicker = false },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(opt.label, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                } else {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CallTopic.entries.forEach { topic ->
                            val isTalk = topic == CallTopic.MUHABBET
                            val done = if (isTalk) listing.talkUsed else topic in listing.askedTopics
                            val enabled = !done && !listing.callBlocked
                            val bg = when {
                                done -> OtoColors.Elevated.copy(alpha = 0.45f)
                                isTalk -> OtoColors.GoldDim
                                else -> OtoColors.Elevated
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bg)
                                    .border(1.dp, if (isTalk && enabled) OtoColors.Gold else OtoColors.Border, RoundedCornerShape(8.dp))
                                    .clickable(enabled = enabled) {
                                        if (isTalk) showTalkPicker = true else onAskTopic(topic)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = if (done) "${topic.label} (Soruldu)" else topic.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (enabled) (if (isTalk) OtoColors.Gold else OtoColors.TextPrimary) else OtoColors.TextMuted
                                    )
                                )
                            }
                        }
                    }
                }
            } else {
                SellerClaimsCard(claims = listing.claims)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onScheduleMeeting,
                    enabled = !listing.scheduled && !listing.callBlocked,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Outlined.EventAvailable, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(if (listing.scheduled) "Görüşme Ayarlandı" else "Görüşme Ayarla", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold))
                }
                OutlinedButton(
                    onClick = onGoNegotiate,
                    enabled = !listing.callBlocked,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = OtoColors.Emerald)
                ) {
                    Icon(Icons.Outlined.Handshake, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Pazarlık", style = MaterialTheme.typography.labelLarge)
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun CallTabChip(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) OtoColors.Gold else OtoColors.Elevated)
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                color = if (selected) OtoColors.Asphalt else OtoColors.TextSecondary,
                fontWeight = FontWeight.Bold
            )
        )
    }
}
