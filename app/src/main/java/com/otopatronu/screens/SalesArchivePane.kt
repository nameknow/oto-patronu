package com.otopatronu.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.otopatronu.data.SoldCarRecord
import com.otopatronu.engine.SalesLedger
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@Composable
fun SalesArchiveSection(records: List<SoldCarRecord>) {
    val summary = SalesLedger.summarize(records)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Satış Arşivi & Kâr/Zarar Defteri", style = MaterialTheme.typography.titleMedium)

        if (summary.totalCount == 0) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(OtoColors.Surface)
                    .border(1.dp, OtoColors.Border, RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = "Henüz tamamlanmış satış kaydı yok. İlk aracını sattığında alım-satım kâr/zarar arşivin burada birikecek.",
                    style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary)
                )
            }
            return
        }

        // Highlights: Best deal & Worst deal
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            summary.bestDeal?.let { best ->
                HighlightDealCard(
                    title = "En Kârlı Vurgun",
                    carLabel = "${best.year} ${best.brand} ${best.model}",
                    amount = best.netProfit,
                    accent = OtoColors.Emerald,
                    modifier = Modifier.weight(1f)
                )
            }
            summary.worstDeal?.let { worst ->
                HighlightDealCard(
                    title = "En Düşük / Zarar",
                    carLabel = "${worst.year} ${worst.brand} ${worst.model}",
                    amount = worst.netProfit,
                    accent = if (worst.netProfit < 0L) OtoColors.Crimson else OtoColors.Amber,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Segment breakdown
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(OtoColors.Surface)
                .border(1.dp, OtoColors.Border, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("Segment Bazlı Net Kâr", style = MaterialTheme.typography.titleSmall)
            summary.bySegment.forEach { stat ->
                val col = if (stat.totalProfit >= 0L) OtoColors.Emerald else OtoColors.Crimson
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${stat.segment.shortLabel} (${stat.count} araç)", style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextPrimary))
                    Text(
                        text = MoneyFormat.tlSigned(stat.totalProfit),
                        style = tnumStyle(MaterialTheme.typography.labelMedium.copy(color = col, fontWeight = FontWeight.Bold))
                    )
                }
            }
        }

        // Recent sales rows
        records.take(15).forEach { rec ->
            val col = if (rec.netProfit >= 0L) OtoColors.Emerald else OtoColors.Crimson
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(OtoColors.Surface)
                    .border(1.dp, OtoColors.Border, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("${rec.year} ${rec.brand} ${rec.model}", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (rec.wasTradeIn) StatusTag("TAKAS", OtoColors.Asphalt, OtoColors.Cyan)
                        Text(
                            text = MoneyFormat.tlSigned(rec.netProfit),
                            style = tnumStyle(MaterialTheme.typography.labelLarge.copy(color = col, fontWeight = FontWeight.ExtraBold))
                        )
                    }
                }
                Text(
                    text = "Gün ${rec.day} · Alış ${MoneyFormat.tl(rec.purchasePrice)} · Masraf ${MoneyFormat.tl(rec.expenses)} · Satış ${MoneyFormat.tl(rec.salePrice)}",
                    style = tnumStyle(MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary))
                )
            }
        }
    }
}

@Composable
private fun HighlightDealCard(
    title: String,
    carLabel: String,
    amount: Long,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(OtoColors.Surface)
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(title, style = MaterialTheme.typography.labelSmall.copy(color = accent, fontWeight = FontWeight.Bold))
        Text(carLabel, style = MaterialTheme.typography.labelMedium, maxLines = 1)
        Text(
            text = MoneyFormat.tlSigned(amount),
            style = tnumStyle(MaterialTheme.typography.titleSmall.copy(color = accent, fontWeight = FontWeight.ExtraBold))
        )
    }
}
