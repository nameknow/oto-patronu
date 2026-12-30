package com.otopatronu.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhoneInTalk
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.data.CarInstance
import com.otopatronu.data.ClaimStatus
import com.otopatronu.data.MarketListing
import com.otopatronu.data.SellerClaim
import com.otopatronu.engine.ValueEstimateRange
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@Composable
fun SellerProfileCard(
    listing: MarketListing,
    onCallSeller: () -> Unit,
    onScheduleMeeting: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(OtoColors.Surface)
            .border(1.dp, OtoColors.Border, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(OtoColors.Elevated)
                        .border(1.dp, OtoColors.Gold.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Person, contentDescription = null, tint = OtoColors.Gold, modifier = Modifier.size(20.dp))
                }
                Column {
                    Text(
                        text = listing.sellerName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "${listing.persona.label} · ${listing.persona.roleTitle}",
                        style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary)
                    )
                }
            }
            StatusTag(
                text = "Sabır %${listing.sellerPatience}",
                color = if (listing.sellerPatience >= 50) OtoColors.Emerald else OtoColors.Amber,
                bg = if (listing.sellerPatience >= 50) OtoColors.EmeraldDim else OtoColors.AmberDim
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onCallSeller,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Emerald, contentColor = OtoColors.Asphalt),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Outlined.PhoneInTalk, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Satıcıyı Ara / Sorgula", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold))
            }
            OutlinedButton(
                onClick = onScheduleMeeting,
                enabled = !listing.scheduled,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (listing.scheduled) OtoColors.Emerald else OtoColors.Gold
                )
            ) {
                Icon(Icons.Outlined.EventAvailable, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (listing.scheduled) "Listede" else "Görüşme", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun ValueConfidenceCard(
    estimate: ValueEstimateRange,
    askingPrice: Long
) {
    val confColor = when {
        estimate.confidencePercent >= 75 -> OtoColors.Emerald
        estimate.confidencePercent >= 35 -> OtoColors.Gold
        else -> OtoColors.Amber
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(OtoColors.Surface)
            .border(1.dp, OtoColors.Border, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Tahmini Değer Aralığı", style = MaterialTheme.typography.titleSmall)
            Text(
                text = "Güven %${estimate.confidencePercent}",
                style = tnumStyle(MaterialTheme.typography.labelMedium.copy(color = confColor, fontWeight = FontWeight.Bold))
            )
        }
        Text(
            text = "${MoneyFormat.tl(estimate.minValue)}  —  ${MoneyFormat.tl(estimate.maxValue)}",
            style = tnumStyle(MaterialTheme.typography.titleMedium.copy(color = OtoColors.Gold, fontWeight = FontWeight.ExtraBold))
        )
        LinearProgressIndicator(
            progress = { (estimate.confidencePercent / 100f).coerceIn(0.03f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = confColor,
            trackColor = OtoColors.Elevated
        )
        val delta = estimate.centerValue - askingPrice
        val note = when {
            estimate.confidencePercent < 35 -> "Soru sorarak veya aracı inceleyerek aralığı daraltabilirsin."
            delta > 10_000L -> "İlan fiyatı tahmini merkezin ${MoneyFormat.tl(delta)} altında — cazip duruyor."
            delta < -15_000L -> "İlan fiyatı tahmini değerin üzerinde; sert pazarlık gerekir."
            else -> "Fiyat piyasa bandında; ekspertiz bulgularıyla indirim arayabilirsin."
        }
        Text(note, style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CarStoryCard(car: CarInstance) {
    val hiddenCount = (car.storyTags.size - car.revealedStories.size).coerceAtLeast(0)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(OtoColors.Surface)
            .border(1.dp, OtoColors.Border, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = OtoColors.Gold, modifier = Modifier.size(16.dp))
                Text("Araç Hikâyesi", style = MaterialTheme.typography.titleSmall)
            }
            if (hiddenCount > 0) {
                Text(
                    text = "$hiddenCount gizli kayıt",
                    style = tnumStyle(MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextMuted))
                )
            }
        }
        if (car.revealedStories.isEmpty()) {
            Text(
                text = "Henüz açığa çıkan geçmiş kaydı yok. Evrak sorgu, muhabbet veya Premium ekspertiz ile açabilirsin.",
                style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary)
            )
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                car.revealedStories.forEach { tag ->
                    val fg = if (tag.positive) OtoColors.Emerald else OtoColors.Crimson
                    val bg = if (tag.positive) OtoColors.EmeraldDim else OtoColors.CrimsonDim
                    StatusTag(text = tag.label, color = fg, bg = bg)
                }
            }
            car.revealedStories.forEach { tag ->
                Text(
                    text = "${tag.label}: ${tag.detail}",
                    style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary)
                )
            }
        }
    }
}

@Composable
fun SellerClaimsCard(claims: List<SellerClaim>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(OtoColors.Surface)
            .border(1.dp, OtoColors.Border, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val lieCount = claims.count { it.status == ClaimStatus.LIE }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Satıcının Söyledikleri (${claims.size})", style = MaterialTheme.typography.titleSmall)
            if (lieCount > 0) {
                StatusTag("$lieCount Yalan Kozu", OtoColors.Crimson, OtoColors.CrimsonDim)
            }
        }
        if (claims.isEmpty()) {
            Text(
                text = "Satıcı henüz yazılı veya sözlü beyan vermedi. Telefonla sorgulayarak kayıt alabilirsin.",
                style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary)
            )
        } else {
            claims.forEach { claim ->
                val (icon, tint) = when (claim.status) {
                    ClaimStatus.VERIFIED -> Icons.Outlined.CheckCircle to OtoColors.Emerald
                    ClaimStatus.LIE -> Icons.Outlined.Cancel to OtoColors.Crimson
                    ClaimStatus.UNVERIFIED -> Icons.Outlined.HelpOutline to OtoColors.TextMuted
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (claim.status == ClaimStatus.LIE) OtoColors.CrimsonDim.copy(alpha = 0.45f) else OtoColors.Elevated)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(icon, contentDescription = claim.status.label, tint = tint, modifier = Modifier.size(18.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = "${claim.topic.label} (${claim.source})",
                                style = MaterialTheme.typography.labelMedium.copy(color = tint, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = claim.status.label,
                                style = MaterialTheme.typography.labelSmall.copy(color = tint)
                            )
                        }
                        Text(
                            text = claim.statement,
                            style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextPrimary)
                        )
                    }
                }
            }
        }
    }
}
