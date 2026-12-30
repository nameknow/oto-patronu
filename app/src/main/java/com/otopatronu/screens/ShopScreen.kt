package com.otopatronu.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Construction
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.SettingsInputComponent
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.components.MoneyFormat
import com.otopatronu.components.StatusTag
import com.otopatronu.data.EquipmentItem
import com.otopatronu.data.GameSaveState
import com.otopatronu.data.ProgressionCatalog
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@Composable
fun ShopScreen(
    save: GameSaveState,
    ownedEquipment: Set<String>,
    onBuyEquipment: (EquipmentItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(OtoColors.Asphalt),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Ekipman Mağazası", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "Reklamsız · Tamamen oyun içi TL ile alınan profesyonel galeri ekipmanları",
                    style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary)
                )
            }
        }

        items(ProgressionCatalog.equipmentList, key = { it.id }) { item ->
            val owned = ownedEquipment.contains(item.id)
            val levelMet = save.tier.level >= item.requiredLevel
            val canAfford = save.cash >= item.price

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(OtoColors.Surface)
                    .border(
                        1.dp,
                        if (owned) OtoColors.Emerald.copy(alpha = 0.6f) else OtoColors.Border,
                        RoundedCornerShape(16.dp)
                    )
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (owned) OtoColors.EmeraldDim else OtoColors.GoldDim),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = equipmentIcon(item.id),
                        contentDescription = item.title,
                        tint = if (owned) OtoColors.Emerald else OtoColors.Gold,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(item.title, style = MaterialTheme.typography.titleMedium)
                    Text(item.description, style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusTag(item.benefitBadge, if (owned) OtoColors.Emerald else OtoColors.Gold)
                        if (!levelMet && !owned) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Lock, contentDescription = null, tint = OtoColors.Crimson, modifier = Modifier.size(12.dp))
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = "Seviye ${item.requiredLevel} gerekli",
                                    style = MaterialTheme.typography.labelSmall.copy(color = OtoColors.Crimson)
                                )
                            }
                        }
                    }
                }

                if (owned) {
                    Icon(Icons.Outlined.CheckCircle, contentDescription = "Sahip Olundu", tint = OtoColors.Emerald, modifier = Modifier.size(26.dp))
                } else {
                    Button(
                        onClick = { onBuyEquipment(item) },
                        enabled = levelMet && canAfford,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OtoColors.Gold,
                            contentColor = OtoColors.Asphalt,
                            disabledContainerColor = OtoColors.Elevated,
                            disabledContentColor = OtoColors.TextMuted
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = MoneyFormat.tlCompact(item.price),
                            style = tnumStyle(MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold))
                        )
                    }
                }
            }
        }
    }
}

private fun equipmentIcon(id: String): ImageVector = when (id) {
    "boya_olcer" -> Icons.Outlined.Straighten
    "obd_cihazi" -> Icons.Outlined.SettingsInputComponent
    "pro_lift" -> Icons.Outlined.Build
    "galeri_ruhsati" -> Icons.Outlined.Verified
    "takim_cantasi" -> Icons.Outlined.Construction
    "cekici" -> Icons.Outlined.LocalShipping
    else -> Icons.Outlined.CameraAlt
}
