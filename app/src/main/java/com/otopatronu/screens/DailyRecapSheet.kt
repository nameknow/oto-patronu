package com.otopatronu.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.components.MoneyFormat
import com.otopatronu.components.StatusTag
import com.otopatronu.data.DailyRecapSummary
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyRecapSheet(
    recap: DailyRecapSummary,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = OtoColors.Surface,
        contentColor = OtoColors.TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.WbSunny, contentDescription = null, tint = OtoColors.Gold, modifier = Modifier.size(22.dp))
                    Column {
                        Text("Gün ${recap.completedDay} Özeti", style = MaterialTheme.typography.titleLarge)
                        Text("Yeni Gün: ${recap.newDay} · ${recap.season.label}", style = MaterialTheme.typography.bodySmall)
                    }
                }
                StatusTag(
                    text = MoneyFormat.tlSigned(recap.netChange),
                    color = if (recap.netChange >= 0L) OtoColors.Emerald else OtoColors.Crimson,
                    bg = if (recap.netChange >= 0L) OtoColors.EmeraldDim else OtoColors.CrimsonDim
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(OtoColors.Elevated)
                    .border(1.dp, OtoColors.Border, RoundedCornerShape(10.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RecapRow("Gün İçi Satış (${recap.salesCount} araç)", MoneyFormat.tlSigned(recap.salesProfit), if (recap.salesProfit >= 0L) OtoColors.Emerald else OtoColors.Crimson)
                RecapRow("Pasif Gelir (Filo / Şube)", MoneyFormat.tlSigned(recap.passiveIncome), OtoColors.Emerald)
                HorizontalDivider(color = OtoColors.Border)
                RecapRow("Galeri Kirası", "-${MoneyFormat.tl(recap.rentExpense)}", OtoColors.Crimson)
                if (recap.staffExpense > 0L) {
                    RecapRow("Personel & Şube Gideri", "-${MoneyFormat.tl(recap.staffExpense)}", OtoColors.Crimson)
                }
                if (recap.loanExpense > 0L) {
                    RecapRow("Kredi Taksitleri", "-${MoneyFormat.tl(recap.loanExpense)}", OtoColors.Crimson)
                }
                if (recap.weeklyTaxExpense > 0L) {
                    RecapRow("Haftalık Gelir Vergisi", "-${MoneyFormat.tl(recap.weeklyTaxExpense)}", OtoColors.Crimson)
                }
                if (recap.disputeExpense > 0L) {
                    RecapRow("İade / Tazminat Gideri", "-${MoneyFormat.tl(recap.disputeExpense)}", OtoColors.Crimson)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(OtoColors.GoldDim.copy(alpha = 0.55f))
                    .border(1.dp, OtoColors.Gold.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Outlined.Newspaper, contentDescription = null, tint = OtoColors.Gold, modifier = Modifier.size(18.dp))
                Column {
                    Text("Piyasa Bülteni", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Gold, fontWeight = FontWeight.Bold))
                    Text(recap.eventHeadline, style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextPrimary))
                }
            }

            Spacer(Modifier.height(2.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Gün ${recap.newDay} Mesaisine Başla", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold))
            }
        }
    }
}

@Composable
private fun RecapRow(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(color = OtoColors.TextSecondary))
        Text(value, style = tnumStyle(MaterialTheme.typography.labelLarge.copy(color = valueColor, fontWeight = FontWeight.Bold)))
    }
}
