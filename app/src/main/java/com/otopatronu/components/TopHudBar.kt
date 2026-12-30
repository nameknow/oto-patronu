package com.otopatronu.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otopatronu.data.GameSaveState
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@Composable
fun TopHudBar(
    save: GameSaveState,
    banner: String?,
    onDismissBanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val capText = if (save.tier.capacity == Int.MAX_VALUE) {
        "${save.inventory.size}/∞"
    } else {
        "${save.inventory.size}/${save.tier.capacity}"
    }
    val cashColor = if (save.cash < 0L) OtoColors.Crimson else OtoColors.Gold

    Column(modifier = modifier.fillMaxWidth().background(OtoColors.Asphalt)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            HudMetric(
                icon = Icons.Outlined.AccountBalanceWallet,
                value = MoneyFormat.tlCompact(save.cash),
                tint = cashColor
            )
            HudDivider()
            HudMetric(
                icon = Icons.Outlined.StarOutline,
                value = MoneyFormat.reputation(save.reputation),
                tint = OtoColors.TextPrimary
            )
            HudDivider()
            HudMetric(
                icon = Icons.Outlined.CalendarToday,
                value = "G${save.day} ${save.season.label.take(3)}",
                tint = OtoColors.TextSecondary
            )
            HudDivider()
            HudMetric(
                icon = Icons.Outlined.DirectionsCar,
                value = capText,
                tint = if (save.inventory.size >= save.tier.capacity) OtoColors.Amber else OtoColors.Emerald
            )
        }
        HorizontalDivider(thickness = 1.dp, color = OtoColors.Border)

        if (!banner.isNullOrBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OtoColors.Elevated)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 3.dp, height = 16.dp)
                        .background(OtoColors.Gold, RoundedCornerShape(2.dp))
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = banner,
                    style = MaterialTheme.typography.bodyMedium.copy(color = OtoColors.TextPrimary, fontSize = 12.sp),
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Kapat",
                    tint = OtoColors.TextSecondary,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { onDismissBanner() }
                )
            }
            HorizontalDivider(thickness = 1.dp, color = OtoColors.Border)
        }
    }
}

@Composable
private fun HudMetric(icon: ImageVector, value: String, tint: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(15.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = value,
            style = tnumStyle(
                MaterialTheme.typography.labelLarge.copy(
                    color = tint,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun HudDivider() {
    Box(
        modifier = Modifier
            .size(width = 1.dp, height = 14.dp)
            .border(0.5.dp, OtoColors.Border)
    )
}
