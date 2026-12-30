package com.otopatronu.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.otopatronu.data.GameSaveState
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@Composable
fun ContinueCareerCard(save: GameSaveState, onContinue: () -> Unit) {
    val active = save.initialized
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (active) OtoColors.Surface.copy(alpha = 0.95f) else OtoColors.Surface.copy(alpha = 0.65f))
            .border(
                width = if (active) 1.5.dp else 1.dp,
                color = if (active) OtoColors.Gold else OtoColors.Border,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(enabled = active) { onContinue() }
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) OtoColors.Gold else OtoColors.Elevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        tint = if (active) OtoColors.Asphalt else OtoColors.TextMuted,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Devam Et",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = if (active) OtoColors.TextPrimary else OtoColors.TextMuted,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Text(
                        text = if (active) "${save.galleryName} · ${save.playerName}" else "Henüz kayıtlı bir kariyer yok",
                        style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (active) {
                Spacer(Modifier.width(6.dp))
                StatusTag("Gün ${save.day}", OtoColors.Asphalt, OtoColors.Gold)
            }
        }
        if (active) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(OtoColors.Elevated)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${save.tier.title} · ${save.inventory.size} araç",
                    style = tnumStyle(MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary)),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = MoneyFormat.tl(save.cash),
                    style = tnumStyle(MaterialTheme.typography.titleSmall.copy(color = OtoColors.Emerald, fontWeight = FontWeight.ExtraBold))
                )
            }
        }
    }
}

@Composable
fun MenuActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = title, tint = OtoColors.Gold, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = OtoColors.TextMuted, modifier = Modifier.size(18.dp))
    }
}

@Composable
fun OtoPatronuEmblem() {
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(OtoColors.Surface.copy(alpha = 0.92f))
            .border(1.5.dp, OtoColors.Gold, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(44.dp)) {
            val w = size.width
            val h = size.height
            drawArc(
                color = OtoColors.Border,
                startAngle = 150f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = Offset(2f, 2f),
                size = Size(w - 4f, h - 4f),
                style = Stroke(width = 3f)
            )
            drawArc(
                color = OtoColors.Gold,
                startAngle = 160f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(2f, 2f),
                size = Size(w - 4f, h - 4f),
                style = Stroke(width = 3.5f)
            )
            val car = Path().apply {
                moveTo(w * 0.14f, h * 0.60f)
                lineTo(w * 0.28f, h * 0.42f)
                lineTo(w * 0.66f, h * 0.42f)
                lineTo(w * 0.84f, h * 0.56f)
                lineTo(w * 0.86f, h * 0.68f)
                lineTo(w * 0.14f, h * 0.68f)
                close()
            }
            drawPath(car, color = OtoColors.Gold)
            drawCircle(OtoColors.Asphalt, radius = w * 0.08f, center = Offset(w * 0.30f, h * 0.68f))
            drawCircle(OtoColors.Asphalt, radius = w * 0.08f, center = Offset(w * 0.70f, h * 0.68f))
        }
    }
}
