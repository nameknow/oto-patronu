package com.otopatronu.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.data.CareerTier
import com.otopatronu.data.Season
import com.otopatronu.data.ShowroomPhotoBox
import com.otopatronu.theme.OtoColors

@Composable
fun ShowroomStageBanner(
    tier: CareerTier,
    galleryName: String,
    carCount: Int,
    season: Season = Season.ILKBAHAR,
    modifier: Modifier = Modifier
) {
    val capText = if (tier.capacity == Int.MAX_VALUE) "Sınırsız" else "${tier.capacity}"
    val lotStatus = if (carCount == 0) "Park yeri bomboş..." else "$carCount / $capText araç parkta"

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(172.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(OtoColors.Surface)
            .border(1.dp, OtoColors.Border, RoundedCornerShape(18.dp))
    ) {
        ShowroomPhotoBox(
            level = tier.level,
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(OtoColors.Elevated, OtoColors.Asphalt)))
            )
        }

        // Subtle dark gradient for readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            OtoColors.Asphalt.copy(alpha = 0.12f),
                            OtoColors.Asphalt.copy(alpha = 0.58f)
                        )
                    )
                )
        )

        // Centered lot status pill
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .clip(RoundedCornerShape(20.dp))
                .background(OtoColors.Asphalt.copy(alpha = 0.68f))
                .border(1.dp, OtoColors.TextPrimary.copy(alpha = 0.18f), RoundedCornerShape(20.dp))
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Text(
                text = lotStatus,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = OtoColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }

        // Bottom-left Season pill
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(OtoColors.Asphalt.copy(alpha = 0.80f))
                .border(1.dp, OtoColors.Border, RoundedCornerShape(16.dp))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Outlined.WbSunny,
                contentDescription = null,
                tint = OtoColors.Gold,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = season.label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = OtoColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }

        // Bottom-right Tier badge
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(OtoColors.Asphalt.copy(alpha = 0.80f))
                .border(1.dp, OtoColors.Gold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .padding(horizontal = 9.dp, vertical = 4.dp)
        ) {
            Text(
                text = "Seviye ${tier.level} · ${tier.title}",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = OtoColors.Gold,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}
