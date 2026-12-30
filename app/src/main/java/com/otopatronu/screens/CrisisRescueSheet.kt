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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.components.MoneyFormat
import com.otopatronu.data.CrisisOption
import com.otopatronu.data.GameSaveState
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrisisRescueSheet(
    save: GameSaveState,
    onSelectOption: (CrisisOption) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = { /* Mandatory decision prevents soft-lock */ },
        containerColor = OtoColors.Surface,
        contentColor = OtoColors.TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = OtoColors.Crimson, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("Nakit Krizi", style = MaterialTheme.typography.titleLarge.copy(color = OtoColors.Crimson))
                    Text(
                        text = "Kasa açığı: ${MoneyFormat.tl(save.cash)} · Toparlanma yolu seç",
                        style = tnumStyle(MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary))
                    )
                }
            }

            CrisisOption.entries.forEach { option ->
                val accent = when (option) {
                    CrisisOption.ACIL_TOPTANCI_DEVRI -> OtoColors.Amber
                    CrisisOption.YUKSEK_FAIZLI_YAPILANDIRMA -> OtoColors.Crimson
                    CrisisOption.KONSINYE_KOMISYON_ISI -> OtoColors.Emerald
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(OtoColors.Elevated, RoundedCornerShape(8.dp))
                        .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Text(option.label, style = MaterialTheme.typography.titleSmall.copy(color = accent))
                    Spacer(Modifier.height(3.dp))
                    Text(option.summary, style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary))
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { onSelectOption(option) },
                        modifier = Modifier.fillMaxWidth().height(38.dp),
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = OtoColors.Asphalt)
                    ) {
                        Text(
                            text = "Bu Seçeneği Uygula",
                            style = MaterialTheme.typography.labelLarge.copy(color = OtoColors.Asphalt, fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}
