package com.otopatronu.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.components.MoneyFormat
import com.otopatronu.components.StatusTag
import com.otopatronu.engine.EconomyEngine
import com.otopatronu.engine.NegotiationMode
import com.otopatronu.engine.NegotiationSession
import com.otopatronu.engine.NegotiationStatus
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NegotiationSheet(
    session: NegotiationSession,
    onPresentFlaw: (String) -> Unit,
    onPresentStrength: (String) -> Unit,
    onSubmitOffer: (Long) -> Unit,
    onAcceptCurrent: () -> Unit,
    onClose: () -> Unit
) {
    var offerDraft by remember(session.currentCounter) {
        val suggested = if (session.mode == NegotiationMode.BUY) {
            ((session.currentCounter * 0.94) / 1_000.0).roundToLong() * 1_000L
        } else {
            ((session.currentCounter * 1.06) / 1_000.0).roundToLong() * 1_000L
        }
        mutableLongStateOf(suggested.coerceAtLeast(EconomyEngine.MIN_CAR_VALUE))
    }

    val patienceRatio by animateFloatAsState(
        targetValue = (session.patience.toFloat() / session.maxPatience.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
        label = "patience"
    )
    val patienceColor = when {
        patienceRatio > 0.5f -> OtoColors.Emerald
        patienceRatio > 0.25f -> OtoColors.Amber
        else -> OtoColors.Crimson
    }

    ModalBottomSheet(
        onDismissRequest = onClose,
        containerColor = OtoColors.Surface,
        contentColor = OtoColors.TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (session.mode == NegotiationMode.BUY) "Alım Pazarlığı" else "Satış Pazarlığı",
                        style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Gold)
                    )
                    Text(session.carTitle, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${session.counterpartyName} · ${session.archetype.label}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                    Text("Masadaki Rakam", style = MaterialTheme.typography.labelSmall)
                    Text(
                        text = MoneyFormat.tl(session.currentCounter),
                        style = tnumStyle(MaterialTheme.typography.titleLarge.copy(color = OtoColors.Gold))
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Sabır", style = MaterialTheme.typography.labelSmall)
                Text("${session.patience}/${session.maxPatience}", style = tnumStyle(MaterialTheme.typography.labelSmall.copy(color = patienceColor)))
            }
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { patienceRatio },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = patienceColor,
                trackColor = OtoColors.Border
            )

            // Flaw or Strength arguments
            if (session.mode == NegotiationMode.BUY && session.availableFlaws.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text("Kusuru Masaya Koy", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.TextSecondary))
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    session.availableFlaws.forEach { flaw ->
                        val used = session.usedFlawKeys.contains(flaw.key)
                        OutlinedButton(
                            onClick = { onPresentFlaw(flaw.key) },
                            enabled = !used && session.status == NegotiationStatus.ACTIVE,
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            border = ButtonDefaults.outlinedButtonBorder(!used).copy(brush = SolidColor(if (used) OtoColors.Border else OtoColors.Amber))
                        ) {
                            Text(
                                text = "${flaw.label} (-${MoneyFormat.tlCompact(flaw.discountAmount)})",
                                style = tnumStyle(MaterialTheme.typography.labelMedium.copy(color = if (used) OtoColors.TextMuted else OtoColors.Amber))
                            )
                        }
                    }
                }
            } else if (session.mode == NegotiationMode.SELL && session.availableStrengths.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text("Avantajı Vurgula", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.TextSecondary))
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    session.availableStrengths.forEach { st ->
                        val used = session.usedStrengthKeys.contains(st.key)
                        OutlinedButton(
                            onClick = { onPresentStrength(st.key) },
                            enabled = !used && session.status == NegotiationStatus.ACTIVE,
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            border = ButtonDefaults.outlinedButtonBorder(!used).copy(brush = SolidColor(if (used) OtoColors.Border else OtoColors.Emerald))
                        ) {
                            Text(
                                text = "${st.label} (+${MoneyFormat.tlCompact(st.bonusAmount)})",
                                style = tnumStyle(MaterialTheme.typography.labelMedium.copy(color = if (used) OtoColors.TextMuted else OtoColors.Emerald))
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OtoColors.Asphalt, RoundedCornerShape(8.dp))
                    .border(1.dp, OtoColors.Border, RoundedCornerShape(8.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                session.history.takeLast(4).forEach { turn ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = "${turn.speaker}: ${turn.message}",
                            style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextPrimary),
                            modifier = Modifier.weight(1f)
                        )
                        turn.amount?.let {
                            Text(
                                text = MoneyFormat.tlCompact(it),
                                style = tnumStyle(MaterialTheme.typography.labelSmall.copy(color = OtoColors.Gold))
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            if (session.status == NegotiationStatus.ACTIVE) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Text("Teklifin", style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = MoneyFormat.tl(offerDraft),
                        style = tnumStyle(MaterialTheme.typography.titleLarge.copy(color = OtoColors.TextPrimary))
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(-0.05 to "-%5", -0.02 to "-%2", 0.02 to "+%2", 0.05 to "+%5").forEach { (pct, label) ->
                        OutlinedButton(
                            onClick = {
                                val next = (((offerDraft * (1.0 + pct)) / 1_000.0).roundToLong() * 1_000L)
                                offerDraft = next.coerceAtLeast(EconomyEngine.MIN_CAR_VALUE)
                            },
                            modifier = Modifier.weight(1f).height(34.dp),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(0.dp),
                            border = ButtonDefaults.outlinedButtonBorder(true).copy(brush = SolidColor(OtoColors.Border))
                        ) {
                            Text(label, style = tnumStyle(MaterialTheme.typography.labelMedium.copy(color = OtoColors.TextSecondary)))
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onSubmitOffer(offerDraft) },
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt)
                    ) {
                        Text("Teklif Ver", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                    OutlinedButton(
                        onClick = onAcceptCurrent,
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(6.dp),
                        border = ButtonDefaults.outlinedButtonBorder(true).copy(brush = SolidColor(OtoColors.Emerald))
                    ) {
                        Text("El Sıkış", style = MaterialTheme.typography.labelLarge.copy(color = OtoColors.Emerald))
                    }
                }
            } else {
                StatusTag(
                    text = if (session.status == NegotiationStatus.ACCEPTED) "Anlaşma Tamamlandı" else "Masa Dağıldı",
                    color = if (session.status == NegotiationStatus.ACCEPTED) OtoColors.Emerald else OtoColors.Crimson
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onClose,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Elevated, contentColor = OtoColors.TextPrimary)
                ) {
                    Text("Kapat")
                }
            }
        }
    }
}
