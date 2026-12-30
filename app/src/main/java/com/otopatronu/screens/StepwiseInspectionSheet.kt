package com.otopatronu.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.components.MoneyFormat
import com.otopatronu.components.StatusTag
import com.otopatronu.data.GameSaveState
import com.otopatronu.data.InspectionCheck
import com.otopatronu.data.MarketListing
import com.otopatronu.data.ProInspectionPackage
import com.otopatronu.engine.InspectionEngine
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StepwiseInspectionSheet(
    save: GameSaveState,
    listing: MarketListing,
    ownedEquipment: Set<String>,
    unlockedSkills: Set<String>,
    onRunCheck: (InspectionCheck) -> Unit,
    onRunProPackage: (ProInspectionPackage) -> Unit,
    onProceedToNegotiation: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val car = listing.car
    val conf = InspectionEngine.confidencePercent(car)
    val revealedFlaws = InspectionEngine.effectiveRevealedFlaws(car)
    val hasAnyInspection = car.inspected || car.checksDone.isNotEmpty() || car.proPackage != null

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = OtoColors.Surface,
        contentColor = OtoColors.TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Aracı İncele", style = MaterialTheme.typography.titleLarge)
                    Text("${car.year} ${car.brand} ${car.model}", style = MaterialTheme.typography.bodySmall)
                }
                StatusTag("Güven %$conf", OtoColors.Gold, OtoColors.GoldDim)
            }

            if (revealedFlaws.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(OtoColors.CrimsonDim.copy(alpha = 0.6f))
                        .border(1.dp, OtoColors.Crimson, RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Tespit Edilen Kusurlar (Pazarlık Kozu)",
                        style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Crimson, fontWeight = FontWeight.Bold)
                    )
                    revealedFlaws.forEach { flaw ->
                        Text(
                            text = "- ${flaw.label}",
                            style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextPrimary)
                        )
                    }
                }
            }

            Text(
                text = "Kademeli Usta Kontrolleri (Ücretsiz — Ekipman & Yetenek)",
                style = MaterialTheme.typography.titleSmall.copy(color = OtoColors.Gold)
            )

            InspectionCheck.entries.forEach { check ->
                val done = check in car.checksDone
                val unlocked = InspectionEngine.isCheckUnlocked(check, ownedEquipment, unlockedSkills)
                val borderCol = when {
                    done -> OtoColors.Emerald.copy(alpha = 0.6f)
                    unlocked -> OtoColors.Border
                    else -> OtoColors.Border.copy(alpha = 0.45f)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (done) OtoColors.EmeraldDim.copy(alpha = 0.35f) else OtoColors.Elevated)
                        .border(1.dp, borderCol, RoundedCornerShape(10.dp))
                        .clickable(enabled = !done && unlocked) { onRunCheck(check) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = check.label,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = if (unlocked || done) OtoColors.TextPrimary else OtoColors.TextMuted
                                )
                            )
                            Text(
                                text = "+%${check.confidenceGain}",
                                style = tnumStyle(MaterialTheme.typography.labelSmall.copy(color = OtoColors.Gold))
                            )
                        }
                        Text(check.shortHint, style = MaterialTheme.typography.bodySmall)
                        if (!unlocked && !done) {
                            Text(
                                text = InspectionEngine.requirementLabel(check),
                                style = MaterialTheme.typography.labelSmall.copy(color = OtoColors.Amber)
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    when {
                        done -> Icon(Icons.Outlined.CheckCircle, contentDescription = "Yapıldı", tint = OtoColors.Emerald, modifier = Modifier.size(22.dp))
                        !unlocked -> Icon(Icons.Outlined.Lock, contentDescription = "Kilitli", tint = OtoColors.TextMuted, modifier = Modifier.size(20.dp))
                        else -> Text(
                            text = "Kontrol Et",
                            style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Asphalt, fontWeight = FontWeight.Bold),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(OtoColors.Gold)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = OtoColors.Cyan, modifier = Modifier.size(18.dp))
                Text("Profesyonel Ekspertiz Paketleri", style = MaterialTheme.typography.titleSmall.copy(color = OtoColors.Cyan))
            }
            Text(
                text = "Sözünü Tutma Kuralı: Satıcının beyan ettiği konuda yalan yakalanırsa ekspertiz ücretini satıcı öder ve ekstra pazarlık kozu açılır!",
                style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.Emerald),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(OtoColors.EmeraldDim.copy(alpha = 0.5f))
                    .padding(10.dp)
            )

            ProInspectionPackage.entries.forEach { pkg ->
                val fee = InspectionEngine.packageFee(car, pkg, save.activeEvent)
                val alreadyHigher = car.proPackage != null && car.proPackage.ordinal >= pkg.ordinal
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(OtoColors.Elevated)
                        .border(1.dp, OtoColors.Border, RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(pkg.label, style = MaterialTheme.typography.titleSmall)
                        Text(pkg.summary, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onRunProPackage(pkg) },
                        enabled = !alreadyHigher && save.cash >= fee && car.canInspect,
                        colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Cyan, contentColor = OtoColors.Asphalt),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (alreadyHigher) "Alındı" else MoneyFormat.tl(fee),
                            style = tnumStyle(MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold))
                        )
                    }
                }
            }

            if (hasAnyInspection && onProceedToNegotiation != null) {
                Button(
                    onClick = onProceedToNegotiation,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (revealedFlaws.isNotEmpty()) "Bulgularla Pazarlığa Geç (${revealedFlaws.size} Koz)" else "Pazarlığa Geç",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
