package com.otopatronu.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.components.DealConfirmationCard
import com.otopatronu.components.DealCostSummaryCard
import com.otopatronu.components.MoneyFormat
import com.otopatronu.components.NegotiationChatLog
import com.otopatronu.components.StatusTag
import com.otopatronu.data.CarPhotoBox
import com.otopatronu.data.GameSaveState
import com.otopatronu.engine.DealCostEngine
import com.otopatronu.engine.EconomyEngine
import com.otopatronu.engine.NegotiationMode
import com.otopatronu.engine.NegotiationSession
import com.otopatronu.engine.NegotiationStatus
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NegotiationSheet(
    save: GameSaveState,
    session: NegotiationSession,
    hasTowTruck: Boolean,
    onDrinkTea: () -> Unit,
    onPresentEvidence: () -> Unit,
    onAttemptBluff: () -> Unit,
    onPresentFlaw: (String) -> Unit,
    onPresentStrength: (String) -> Unit,
    onSubmitOffer: (Long) -> Unit,
    onAcceptCurrent: () -> Unit,
    onConfirmBuyDeal: () -> Unit,
    onClose: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val minSlider = if (session.mode == NegotiationMode.BUY) {
        ((session.anchorPrice * 0.72) / 1_000.0).roundToLong().coerceAtLeast(EconomyEngine.MIN_CAR_VALUE / 1_000L) * 1_000L
    } else {
        session.currentCounter
    }
    val maxSlider = if (session.mode == NegotiationMode.BUY) {
        session.currentCounter.coerceAtLeast(minSlider + 5_000L)
    } else {
        ((session.anchorPrice * 1.32) / 1_000.0).roundToLong().coerceAtLeast((minSlider + 10_000L) / 1_000L) * 1_000L
    }

    var offerDraft by remember(session.currentCounter) {
        val suggested = if (session.mode == NegotiationMode.BUY) {
            ((session.currentCounter * 0.94) / 1_000.0).roundToLong() * 1_000L
        } else {
            ((session.currentCounter * 1.06) / 1_000.0).roundToLong() * 1_000L
        }
        mutableLongStateOf(suggested.coerceIn(minSlider, maxSlider))
    }

    val patienceRatio by animateFloatAsState(
        targetValue = (session.patience.toFloat() / session.maxPatience.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
        label = "neg_patience"
    )
    val (moodLabel, moodColor, moodBg) = when {
        patienceRatio > 0.55f -> Triple("Sakin", OtoColors.Emerald, OtoColors.EmeraldDim)
        patienceRatio > 0.25f -> Triple("Sabırsız", OtoColors.Amber, OtoColors.AmberDim)
        else -> Triple("Kalk Git!", OtoColors.Crimson, OtoColors.CrimsonDim)
    }

    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = sheetState,
        containerColor = OtoColors.Surface,
        contentColor = OtoColors.TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top car + mood header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                session.carSnapshot?.let { car ->
                    CarPhotoBox(
                        car = car,
                        modifier = Modifier.size(72.dp, 48.dp).clip(RoundedCornerShape(8.dp))
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(session.carTitle, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    Text("${session.counterpartyName} · ${session.archetype.label}", style = MaterialTheme.typography.bodySmall)
                }
                StatusTag(moodLabel, moodColor, moodBg)
            }

            // Patience progress bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Karşı Taraf Masada", style = MaterialTheme.typography.labelSmall.copy(color = OtoColors.TextMuted))
                    AnimatedContent(targetState = session.currentCounter, label = "neg_counter") { price ->
                        Text(
                            text = MoneyFormat.tl(price),
                            style = tnumStyle(MaterialTheme.typography.titleMedium.copy(color = OtoColors.Gold, fontWeight = FontWeight.ExtraBold))
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { patienceRatio },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                    color = moodColor,
                    trackColor = OtoColors.Elevated
                )
            }

            NegotiationChatLog(history = session.history, modifier = Modifier.fillMaxWidth())

            if (session.status == NegotiationStatus.ACCEPTED && session.mode == NegotiationMode.BUY && session.carSnapshot != null) {
                val finalCosts = DealCostEngine.calculateBuyCosts(
                    offerPrice = session.currentCounter,
                    car = session.carSnapshot,
                    season = save.season,
                    activeEvent = save.activeEvent,
                    hasTowTruck = hasTowTruck
                )
                DealConfirmationCard(
                    carTitle = session.carTitle,
                    breakdown = finalCosts,
                    availableCash = save.cash,
                    onCancel = onClose,
                    onConfirm = onConfirmBuyDeal
                )
            } else if (session.status == NegotiationStatus.WALKED_AWAY) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(OtoColors.CrimsonDim.copy(alpha = 0.5f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Pazarlık koptu!", style = MaterialTheme.typography.titleSmall.copy(color = OtoColors.Crimson))
                    Button(
                        onClick = onClose,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Elevated, contentColor = OtoColors.TextPrimary)
                    ) { Text("Masadan Kalk") }
                }
            } else {
                // Tactic buttons row
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = onAcceptCurrent,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = OtoColors.Emerald)
                    ) {
                        Icon(Icons.Outlined.Handshake, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("El Sıkış", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = onDrinkTea,
                        enabled = !session.teaUsed,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = OtoColors.Gold)
                    ) {
                        Icon(Icons.Outlined.LocalCafe, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (session.teaUsed) "Çay İçildi" else "Çay İç", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = onAttemptBluff,
                        enabled = !session.bluffUsed,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = OtoColors.Amber)
                    ) {
                        Icon(Icons.Outlined.DirectionsWalk, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Kapıya Yürü", style = MaterialTheme.typography.labelMedium)
                    }
                    if (session.mode == NegotiationMode.BUY && session.evidenceCount > 0) {
                        Button(
                            onClick = onPresentEvidence,
                            enabled = !session.evidenceUsed,
                            colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Crimson, contentColor = OtoColors.TextPrimary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Outlined.Gavel, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                if (session.evidenceUsed) "Delil Sunuldu" else "Delil Göster (${session.evidenceCount})",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                // Flaw / Strength chips
                if (session.mode == NegotiationMode.BUY && session.availableFlaws.isNotEmpty()) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        session.availableFlaws.forEach { flaw ->
                            val used = flaw.key in session.usedFlawKeys
                            OutlinedButton(
                                onClick = { onPresentFlaw(flaw.key) },
                                enabled = !used,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(flaw.label, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                } else if (session.mode == NegotiationMode.SELL && session.availableStrengths.isNotEmpty()) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        session.availableStrengths.forEach { s ->
                            val used = s.key in session.usedStrengthKeys
                            OutlinedButton(
                                onClick = { onPresentStrength(s.key) },
                                enabled = !used,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(s.label, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                // Slider + Offer Submit
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(OtoColors.Elevated)
                        .border(1.dp, OtoColors.Border, RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Teklifin", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.TextSecondary))
                        Text(
                            text = MoneyFormat.tl(offerDraft),
                            style = tnumStyle(MaterialTheme.typography.titleMedium.copy(color = OtoColors.Gold, fontWeight = FontWeight.ExtraBold))
                        )
                    }
                    Slider(
                        value = offerDraft.toFloat(),
                        onValueChange = { raw -> offerDraft = ((raw / 1_000f).roundToLong() * 1_000L).coerceIn(minSlider, maxSlider) },
                        valueRange = minSlider.toFloat()..maxSlider.toFloat(),
                        colors = SliderDefaults.colors(thumbColor = OtoColors.Gold, activeTrackColor = OtoColors.Gold)
                    )
                    Button(
                        onClick = { onSubmitOffer(offerDraft) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "Teklif Ver (${MoneyFormat.tl(offerDraft)})",
                            style = tnumStyle(MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold))
                        )
                    }
                }

                // Live cost breakdown right below offer slider for BUY mode
                if (session.mode == NegotiationMode.BUY && session.carSnapshot != null) {
                    val liveCosts = DealCostEngine.calculateBuyCosts(
                        offerPrice = offerDraft,
                        car = session.carSnapshot,
                        season = save.season,
                        activeEvent = save.activeEvent,
                        hasTowTruck = hasTowTruck
                    )
                    DealCostSummaryCard(breakdown = liveCosts, availableCash = save.cash)
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}
