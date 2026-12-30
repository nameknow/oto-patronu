package com.otopatronu.components

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otopatronu.data.GameSaveState
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@Composable
fun TopHudBar(
    save: GameSaveState,
    statusBanner: String?,
    onDismissBanner: () -> Unit,
    onEndDay: (() -> Unit)? = null,
    onOpenMenu: (() -> Unit)? = null
) {
    val repScore = (save.reputation * 20).toInt()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(OtoColors.Asphalt)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onOpenMenu != null) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(OtoColors.Surface)
                            .border(1.dp, OtoColors.Border, RoundedCornerShape(8.dp))
                            .clickable { onOpenMenu() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Menu,
                            contentDescription = "Ana Menü",
                            tint = OtoColors.TextSecondary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                // Cash pill with emerald TL coin
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(21.dp)
                            .clip(CircleShape)
                            .background(OtoColors.Emerald),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "₺",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = OtoColors.Asphalt,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp
                            )
                        )
                    }
                    Spacer(Modifier.width(5.dp))
                    AnimatedContent(
                        targetState = save.cash,
                        label = "hud_cash"
                    ) { targetCash ->
                        Text(
                            text = MoneyFormat.tl(targetCash),
                            style = tnumStyle(
                                MaterialTheme.typography.titleMedium.copy(
                                    color = if (targetCash < 0L) OtoColors.Crimson else OtoColors.TextPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Reputation badge with warm gold emblem
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(21.dp)
                            .clip(CircleShape)
                            .background(OtoColors.GoldDim)
                            .border(1.dp, OtoColors.Gold.copy(alpha = 0.65f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.Star,
                            contentDescription = "İtibar",
                            tint = OtoColors.Gold,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "$repScore",
                        style = tnumStyle(
                            MaterialTheme.typography.titleSmall.copy(
                                color = OtoColors.TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        ),
                        maxLines = 1
                    )
                }
            }

            Spacer(Modifier.width(6.dp))

            // Right yellow day pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(OtoColors.Gold)
                    .then(if (onEndDay != null) Modifier.clickable { onEndDay() } else Modifier)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    Icons.Outlined.NightsStay,
                    contentDescription = "Günü Bitir",
                    tint = OtoColors.Asphalt,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Gün ${save.day}",
                    style = tnumStyle(
                        MaterialTheme.typography.labelLarge.copy(
                            color = OtoColors.Asphalt,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                    ),
                    maxLines = 1
                )
            }
        }

        if (!statusBanner.isNullOrBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(OtoColors.Elevated)
                    .border(1.dp, OtoColors.Gold.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .clickable { onDismissBanner() }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = statusBanner,
                    style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextPrimary),
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    Icons.Outlined.Close,
                    contentDescription = "Kapat",
                    tint = OtoColors.TextMuted,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}
