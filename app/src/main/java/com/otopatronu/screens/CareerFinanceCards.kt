package com.otopatronu.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.components.MoneyFormat
import com.otopatronu.components.StatusTag
import com.otopatronu.data.CareerTier
import com.otopatronu.data.GameSaveState
import com.otopatronu.engine.CareerProgression
import com.otopatronu.engine.LoanOffer
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@Composable
fun CareerFinanceCards(
    save: GameSaveState,
    onTakeLoan: (LoanOffer) -> Unit,
    onHireAdvisor: () -> Unit,
    onOpenBranch: () -> Unit,
    onBuyFleetUnit: () -> Unit
) {
    val estimatedTax = CareerProgression.calculateWeeklyTax(save.weeklyProfitAccumulator)
    val offers = CareerProgression.availableLoans(save)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Weekly Tax & Passive Summary
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(OtoColors.Surface, RoundedCornerShape(8.dp))
                .border(1.dp, OtoColors.Border, RoundedCornerShape(8.dp))
                .padding(12.dp)
        ) {
            Text("FİNANSAL ÖZET", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Gold))
            Spacer(Modifier.height(8.dp))
            FinanceRow("Toplam Satış", "${save.totalSalesCount} araç")
            HorizontalDivider(Modifier.padding(vertical = 6.dp), thickness = 1.dp, color = OtoColors.Border)
            FinanceRow("Kümülatif Kâr", MoneyFormat.tlSigned(save.totalProfit))
            HorizontalDivider(Modifier.padding(vertical = 6.dp), thickness = 1.dp, color = OtoColors.Border)
            FinanceRow("Etik Puanı", "${save.ethicsScore}/100")
            HorizontalDivider(Modifier.padding(vertical = 6.dp), thickness = 1.dp, color = OtoColors.Border)
            FinanceRow("Tahmini Haftalık Vergi", MoneyFormat.tl(estimatedTax))
            HorizontalDivider(Modifier.padding(vertical = 6.dp), thickness = 1.dp, color = OtoColors.Border)
            FinanceRow("Günlük Pasif Gelir", MoneyFormat.tl(CareerProgression.dailyPassiveIncome(save)))
        }

        // Staff & Empire expansion
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(OtoColors.Surface, RoundedCornerShape(8.dp))
                .border(1.dp, OtoColors.Border, RoundedCornerShape(8.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("EKİP & ŞUBE YÖNETİMİ", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Gold))
            FinanceRow("Satış Danışmanı", "${save.staff.salesAdvisors} kişi (${MoneyFormat.tl(CareerProgression.SALES_ADVISOR_DAILY_SALARY)}/gün)")
            OutlinedButton(
                onClick = onHireAdvisor,
                enabled = save.tier.level >= CareerTier.OTO_CENTER_SHOWROOM.level && save.cash >= CareerProgression.SALES_ADVISOR_HIRE_COST,
                modifier = Modifier.fillMaxWidth().height(38.dp),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(0.dp),
                border = ButtonDefaults.outlinedButtonBorder(save.tier.level >= 3).copy(brush = SolidColor(OtoColors.Border))
            ) {
                Text(
                    text = if (save.tier.level < 3) "Kademe 3'te Açılır" else "Danışman Al (${MoneyFormat.tlCompact(CareerProgression.SALES_ADVISOR_HIRE_COST)})",
                    style = tnumStyle(MaterialTheme.typography.labelMedium.copy(color = OtoColors.TextPrimary))
                )
            }

            HorizontalDivider(thickness = 1.dp, color = OtoColors.Border)
            FinanceRow("İlçe Şubesi / Filo", "${save.staff.branches} şube · ${save.staff.fleetUnits} araç")
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onOpenBranch,
                    enabled = save.tier.level >= 5 && save.cash >= CareerProgression.BRANCH_COST,
                    modifier = Modifier.weight(1f).height(38.dp),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(0.dp),
                    border = ButtonDefaults.outlinedButtonBorder(save.tier.level >= 5).copy(brush = SolidColor(OtoColors.Border))
                ) {
                    Text(
                        text = if (save.tier.level < 5) "K5 Şube" else "Şube (${MoneyFormat.tlCompact(CareerProgression.BRANCH_COST)})",
                        style = tnumStyle(MaterialTheme.typography.labelSmall.copy(color = OtoColors.TextPrimary))
                    )
                }
                OutlinedButton(
                    onClick = onBuyFleetUnit,
                    enabled = save.tier.level >= 5 && save.cash >= CareerProgression.FLEET_UNIT_COST,
                    modifier = Modifier.weight(1f).height(38.dp),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(0.dp),
                    border = ButtonDefaults.outlinedButtonBorder(save.tier.level >= 5).copy(brush = SolidColor(OtoColors.Border))
                ) {
                    Text(
                        text = if (save.tier.level < 5) "K5 Filo" else "Filo (${MoneyFormat.tlCompact(CareerProgression.FLEET_UNIT_COST)})",
                        style = tnumStyle(MaterialTheme.typography.labelSmall.copy(color = OtoColors.TextPrimary))
                    )
                }
            }
        }

        // Commercial Bank Loans
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(OtoColors.Surface, RoundedCornerShape(8.dp))
                .border(1.dp, OtoColors.Border, RoundedCornerShape(8.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("TİCARİ KREDİLER", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Gold))
                StatusTag("${save.loans.size}/2 Aktif", if (save.loans.isEmpty()) OtoColors.Emerald else OtoColors.Amber)
            }
            save.loans.forEach { loan ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${loan.label} (${loan.remainingDays}g)", style = tnumStyle(MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextPrimary)))
                    Text("${MoneyFormat.tl(loan.dailyInstallment)}/gün", style = tnumStyle(MaterialTheme.typography.bodySmall.copy(color = OtoColors.Crimson)))
                }
            }
            if (save.tier.level < 3) {
                Text("Banka kredisi Oto Center (Kademe 3) seviyesinde açılır.", style = MaterialTheme.typography.bodySmall)
            } else if (offers.isEmpty()) {
                Text("Maksimum aktif kredi limitine ulaşıldı.", style = MaterialTheme.typography.bodySmall)
            } else {
                offers.forEach { offer ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(offer.label, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${MoneyFormat.tl(offer.principal)} · ${offer.durationDays}g · ${MoneyFormat.tl(offer.dailyInstallment)}/gün",
                                style = tnumStyle(MaterialTheme.typography.bodySmall)
                            )
                        }
                        Button(
                            onClick = { onTakeLoan(offer) },
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt)
                        ) {
                            Text("Kullan", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FinanceRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(color = OtoColors.TextSecondary))
        Text(value, style = tnumStyle(MaterialTheme.typography.titleSmall.copy(color = OtoColors.TextPrimary)))
    }
}
