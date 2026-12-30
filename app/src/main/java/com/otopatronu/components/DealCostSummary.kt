package com.otopatronu.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.engine.BuyCostBreakdown
import com.otopatronu.engine.DealVerdict
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@Composable
fun DealCostSummaryCard(
    breakdown: BuyCostBreakdown,
    availableCash: Long
) {
    val (verdictFg, verdictBg) = when (breakdown.verdict) {
        DealVerdict.IYI_FIRSAT -> OtoColors.Emerald to OtoColors.EmeraldDim
        DealVerdict.BASA_BAS -> OtoColors.Gold to OtoColors.GoldDim
        DealVerdict.PAHALI -> OtoColors.Crimson to OtoColors.CrimsonDim
    }
    val canAfford = availableCash >= breakdown.totalLoad

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(OtoColors.Elevated)
            .border(1.dp, OtoColors.Border, RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Canlı Maliyet Özeti", style = MaterialTheme.typography.titleSmall)
            StatusTag(breakdown.verdict.label, verdictFg, verdictBg)
        }
        CostLine("Teklif", MoneyFormat.tl(breakdown.offerPrice))
        CostLine("Noter & Devir", MoneyFormat.tl(breakdown.notaryFee))
        CostLine("Vergi", MoneyFormat.tl(breakdown.transferTax))
        CostLine("Çekici", if (breakdown.towFee == 0L) "Ücretsiz (Oto Çekici)" else MoneyFormat.tl(breakdown.towFee))
        HorizontalDivider(color = OtoColors.Border, modifier = Modifier.padding(vertical = 2.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Toplam Yük", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold))
            Text(
                text = MoneyFormat.tl(breakdown.totalLoad),
                style = tnumStyle(
                    MaterialTheme.typography.titleSmall.copy(
                        color = if (canAfford) OtoColors.Gold else OtoColors.Crimson,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            )
        }
        Text(
            text = "Tahmini Değer (Güven %${breakdown.estimate.confidencePercent}): ${MoneyFormat.tl(breakdown.estimate.minValue)} – ${MoneyFormat.tl(breakdown.estimate.maxValue)}",
            style = tnumStyle(MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary))
        )
    }
}

@Composable
fun DealConfirmationCard(
    carTitle: String,
    breakdown: BuyCostBreakdown,
    availableCash: Long,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    val canAfford = availableCash >= breakdown.totalLoad
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(OtoColors.EmeraldDim.copy(alpha = 0.55f))
            .border(1.dp, OtoColors.Emerald, RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Anlaşma Sağlandı — Son Onay",
            style = MaterialTheme.typography.titleMedium.copy(color = OtoColors.Emerald, fontWeight = FontWeight.ExtraBold)
        )
        Text(carTitle, style = MaterialTheme.typography.bodyMedium.copy(color = OtoColors.TextPrimary))
        DealCostSummaryCard(breakdown = breakdown, availableCash = availableCash)
        if (!canAfford) {
            Text(
                text = "Kasa yetersiz! Toplam yük için ${MoneyFormat.tl(breakdown.totalLoad - availableCash)} eksik.",
                style = tnumStyle(MaterialTheme.typography.bodySmall.copy(color = OtoColors.Crimson))
            )
        }
        Spacer(Modifier.height(2.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Vazgeç", style = MaterialTheme.typography.labelLarge)
            }
            Button(
                onClick = onConfirm,
                enabled = canAfford,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Emerald, contentColor = OtoColors.Asphalt),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Al Gitsin", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold))
            }
        }
    }
}

@Composable
private fun CostLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary))
        Text(value, style = tnumStyle(MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextPrimary, fontWeight = FontWeight.SemiBold)))
    }
}
