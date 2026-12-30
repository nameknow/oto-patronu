package com.otopatronu.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.components.MoneyFormat
import com.otopatronu.components.NegotiationChatLog
import com.otopatronu.components.StatusTag
import com.otopatronu.data.DialogueBank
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
    onAskQuestion: (String) -> Unit,
    onAttemptBluff: () -> Unit,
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
        patienceRatio > 0.55f -> OtoColors.Emerald
        patienceRatio > 0.28f -> OtoColors.Amber
        else -> OtoColors.Crimson
    }
    val moodLabel = when {
        patienceRatio > 0.65f -> "Sıcakkanlı"
        patienceRatio > 0.35f -> "Temkinli"
        else -> "Gergin!"
    }
    val initials = session.counterpartyName
        .split(" ")
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")
        .ifEmpty { "ST" }

    ModalBottomSheet(
        onDismissRequest = onClose,
        containerColor = OtoColors.Surface,
        contentColor = OtoColors.TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(OtoColors.GoldDim)
                        .border(1.5.dp, OtoColors.Gold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(initials, style = MaterialTheme.typography.titleMedium.copy(color = OtoColors.Gold))
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(session.counterpartyName, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${session.archetype.label} · ${session.carTitle}",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Masadaki Rakam", style = MaterialTheme.typography.labelSmall)
                    Text(
                        text = MoneyFormat.tl(session.currentCounter),
                        style = tnumStyle(MaterialTheme.typography.titleLarge.copy(color = OtoColors.Gold))
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Sabır · $moodLabel", style = MaterialTheme.typography.labelSmall.copy(color = patienceColor))
                Text("${session.patience}/${session.maxPatience}", style = tnumStyle(MaterialTheme.typography.labelSmall.copy(color = patienceColor)))
            }
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { patienceRatio },
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                color = patienceColor,
                trackColor = OtoColors.Border
            )

            if (session.mode == NegotiationMode.BUY && session.status == NegotiationStatus.ACTIVE) {
                Spacer(Modifier.height(12.dp))
                Text("Satıcıya Sor (Çelişki / Yalan Yakala)", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Cyan))
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DialogueBank.buyQuestions.forEach { q ->
                        val asked = session.askedQuestions.contains(q.key)
                        OutlinedButton(
                            onClick = { onAskQuestion(q.key) },
                            enabled = !asked,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                            border = ButtonDefaults.outlinedButtonBorder(!asked).copy(
                                brush = SolidColor(if (asked) OtoColors.Border else OtoColors.Cyan)
                            )
                        ) {
                            Text(q.label, style = MaterialTheme.typography.labelMedium.copy(color = if (asked) OtoColors.TextMuted else OtoColors.Cyan))
                        }
                    }
                }
            }

            if (session.mode == NegotiationMode.BUY && session.availableFlaws.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text("Ekspertiz Kanıtını Masaya Koy", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Amber))
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    session.availableFlaws.forEach { flaw ->
                        val used = session.usedFlawKeys.contains(flaw.key)
                        OutlinedButton(
                            onClick = { onPresentFlaw(flaw.key) },
                            enabled = !used && session.status == NegotiationStatus.ACTIVE,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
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
                Spacer(Modifier.height(10.dp))
                Text("Aracın Avantajını Vurgula", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Emerald))
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    session.availableStrengths.forEach { st ->
                        val used = session.usedStrengthKeys.contains(st.key)
                        OutlinedButton(
                            onClick = { onPresentStrength(st.key) },
                            enabled = !used && session.status == NegotiationStatus.ACTIVE,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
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
            NegotiationChatLog(history = session.history)
            Spacer(Modifier.height(14.dp))

            if (session.status == NegotiationStatus.ACTIVE) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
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
                            modifier = Modifier.weight(1f).height(36.dp),
                            shape = RoundedCornerShape(8.dp),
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
                        modifier = Modifier.weight(1.2f).height(44.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt)
                    ) {
                        Text("Teklif Ver", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                    OutlinedButton(
                        onClick = onAttemptBluff,
                        enabled = !session.bluffUsed,
                        modifier = Modifier.weight(0.9f).height(44.dp),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp),
                        border = ButtonDefaults.outlinedButtonBorder(!session.bluffUsed).copy(
                            brush = SolidColor(if (session.bluffUsed) OtoColors.Border else OtoColors.Purple)
                        )
                    ) {
                        Text(
                            text = if (session.bluffUsed) "Blöf Bitti" else "Blöf Yap",
                            style = MaterialTheme.typography.labelMedium.copy(color = if (session.bluffUsed) OtoColors.TextMuted else OtoColors.Purple)
                        )
                    }
                    OutlinedButton(
                        onClick = onAcceptCurrent,
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp),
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
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Elevated, contentColor = OtoColors.TextPrimary)
                ) {
                    Text("Kapat")
                }
            }
        }
    }
}
