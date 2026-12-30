package com.otopatronu.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.otopatronu.data.PartCondition
import com.otopatronu.data.PartZone
import com.otopatronu.theme.OtoColors

fun conditionColor(condition: PartCondition, inspected: Boolean): Color {
    if (!inspected && condition == PartCondition.ORIJINAL) return OtoColors.Emerald.copy(alpha = 0.65f)
    return when (condition) {
        PartCondition.ORIJINAL -> OtoColors.Emerald
        PartCondition.LOKAL_BOYALI, PartCondition.BOYALI -> OtoColors.Amber
        PartCondition.DEGISEN, PartCondition.ISLEMLI -> OtoColors.Crimson
    }
}

@Composable
fun InspectionDiagram(
    parts: Map<PartZone, PartCondition>,
    inspected: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(OtoColors.Surface, RoundedCornerShape(8.dp))
            .border(1.dp, OtoColors.Border, RoundedCornerShape(8.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp)
        ) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val bodyW = (w * 0.44f).coerceAtMost(175f)
            val left = cx - bodyW / 2f
            val right = cx + bodyW / 2f
            val top = h * 0.08f
            val bot = h * 0.92f
            val bodyH = bot - top

            // Outer frame silhouette
            drawRoundRect(
                color = OtoColors.Border,
                topLeft = Offset(left - 8f, top - 4f),
                size = Size(bodyW + 16f, bodyH + 8f),
                cornerRadius = CornerRadius(24f, 24f),
                style = Stroke(width = 2f)
            )

            // Side panels
            val sideW = bodyW * 0.16f
            val sideTop = top + bodyH * 0.24f
            val sideH = bodyH * 0.52f
            val leftColor = colorFor(parts, PartZone.SOL_YAN, inspected)
            val rightColor = colorFor(parts, PartZone.SAG_YAN, inspected)
            drawRoundRect(leftColor.copy(alpha = 0.85f), Offset(left, sideTop), Size(sideW, sideH), CornerRadius(6f, 6f))
            drawRoundRect(rightColor.copy(alpha = 0.85f), Offset(right - sideW, sideTop), Size(sideW, sideH), CornerRadius(6f, 6f))

            // Center column: Kaput (top), Tavan (mid), Bagaj (bottom)
            val midLeft = left + sideW + 5f
            val midW = bodyW - sideW * 2f - 10f
            val hoodH = bodyH * 0.24f
            val roofH = bodyH * 0.36f
            val trunkH = bodyH * 0.20f

            drawRoundRect(
                colorFor(parts, PartZone.KAPUT, inspected).copy(alpha = 0.85f),
                Offset(midLeft, top),
                Size(midW, hoodH),
                CornerRadius(14f, 14f)
            )
            drawRoundRect(
                colorFor(parts, PartZone.TAVAN, inspected).copy(alpha = 0.85f),
                Offset(midLeft, top + hoodH + 8f),
                Size(midW, roofH),
                CornerRadius(8f, 8f)
            )
            drawRoundRect(
                colorFor(parts, PartZone.BAGAJ, inspected).copy(alpha = 0.85f),
                Offset(midLeft, bot - trunkH),
                Size(midW, trunkH),
                CornerRadius(12f, 12f)
            )

            // Core structural & mechanical badges inside center frame
            val badgeSize = Size(midW * 0.72f, bodyH * 0.09f)
            val badgeX = cx - badgeSize.width / 2f
            val motorCol = colorFor(parts, PartZone.MOTOR, inspected)
            val saseCol = colorFor(parts, PartZone.SASE, inspected)
            val transCol = colorFor(parts, PartZone.SANZIMAN, inspected)

            drawRoundRect(OtoColors.Asphalt, Offset(badgeX, top + hoodH * 0.30f), badgeSize, CornerRadius(4f, 4f))
            drawRoundRect(motorCol, Offset(badgeX, top + hoodH * 0.30f), badgeSize, CornerRadius(4f, 4f), style = Stroke(2.5f))

            drawRoundRect(OtoColors.Asphalt, Offset(badgeX, top + hoodH + 8f + roofH * 0.22f), badgeSize, CornerRadius(4f, 4f))
            drawRoundRect(saseCol, Offset(badgeX, top + hoodH + 8f + roofH * 0.22f), badgeSize, CornerRadius(4f, 4f), style = Stroke(2.5f))

            drawRoundRect(OtoColors.Asphalt, Offset(badgeX, top + hoodH + 8f + roofH * 0.56f), badgeSize, CornerRadius(4f, 4f))
            drawRoundRect(transCol, Offset(badgeX, top + hoodH + 8f + roofH * 0.56f), badgeSize, CornerRadius(4f, 4f), style = Stroke(2.5f))

            // 4 Wheels
            val wheelW = 10f
            val wheelH = 26f
            val frontWheelY = top + bodyH * 0.16f
            val rearWheelY = bot - bodyH * 0.16f - wheelH
            drawRoundRect(OtoColors.TextMuted, Offset(left - wheelW - 4f, frontWheelY), Size(wheelW, wheelH), CornerRadius(3f, 3f))
            drawRoundRect(OtoColors.TextMuted, Offset(right + 4f, frontWheelY), Size(wheelW, wheelH), CornerRadius(3f, 3f))
            drawRoundRect(OtoColors.TextMuted, Offset(left - wheelW - 4f, rearWheelY), Size(wheelW, wheelH), CornerRadius(3f, 3f))
            drawRoundRect(OtoColors.TextMuted, Offset(right + 4f, rearWheelY), Size(wheelW, wheelH), CornerRadius(3f, 3f))
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            LegendItem(OtoColors.Emerald, "Orijinal")
            LegendItem(OtoColors.Amber, "Boyalı")
            LegendItem(OtoColors.Crimson, "Değişen / İşlemli")
        }
    }
}

private fun colorFor(parts: Map<PartZone, PartCondition>, zone: PartZone, inspected: Boolean): Color {
    val cond = parts[zone] ?: PartCondition.ORIJINAL
    return if (!inspected && zone in setOf(PartZone.SASE, PartZone.MOTOR, PartZone.SANZIMAN)) {
        OtoColors.TextMuted
    } else {
        conditionColor(cond, inspected)
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).background(color, RoundedCornerShape(2.dp)))
        Spacer(Modifier.width(5.dp))
        Text(text = label, style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary))
    }
}
