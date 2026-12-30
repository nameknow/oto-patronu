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
import androidx.compose.material.icons.outlined.Star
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

    Column(modifier = modifier.fillMaxWidth().background(OtoColors.Surface)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            HudPill(
                icon = Icons.Outlined.AccountBalanceWallet,
                value = MoneyFormat.tlCompact(save.cash),
                tint = cashColor,
                modifier = Modifier.weight(1.35f)
            )
            HudPill(
                icon = Icons.Outlined.Star,
                value = MoneyFormat.reputation(save.reputation),
                tint = OtoColors.Amber,
                modifier = Modifier.weight(0.85f)
            )
            HudPill(
                icon = Icons.Outlined.CalendarToday,
                value = "G${save.day} ${save.season.label.take(3)}",
                tint = OtoColors.Cyan,
                modifier = Modifier.weight(1.05f)
            )
            HudPill(
                icon = Icons.Outlined.DirectionsCar,
                value = capText,
                tint = if (save.inventory.size >= save.tier.capacity) OtoColors.Crimson else OtoColors.Emerald,
                modifier = Modifier.weight(0.85f)
            )
        }
        HorizontalDivider(thickness = 1.dp, color = OtoColors.Border)

        if (!banner.isNullOrBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OtoColors.GoldDim.copy(alpha = 0.7f))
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
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = OtoColors.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Kapat",
                    tint = OtoColors.Gold,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { onDismissBanner() }
                )
            }
            HorizontalDivider(thickness = 1.dp, color = OtoColors.Gold.copy(alpha = 0.35f))
        }
    }
}

@Composable
private fun HudPill(
    icon: ImageVector,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(OtoColors.Asphalt, RoundedCornerShape(10.dp))
            .border(1.dp, tint.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
            .padding(horizontal = 7.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(13.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = value,
            style = tnumStyle(
                MaterialTheme.typography.labelMedium.copy(
                    color = tint,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            ),
            maxLines = 1
        )
    }
}
