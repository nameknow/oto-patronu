package com.otopatronu.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.data.CarInstance
import com.otopatronu.data.PartCondition
import com.otopatronu.data.PartZone
import com.otopatronu.engine.InspectionEngine
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

fun conditionColor(condition: PartCondition, inspected: Boolean): Color {
    if (!inspected && condition == PartCondition.ORIJINAL) return OtoColors.Emerald.copy(alpha = 0.65f)
    return when (condition) {
        PartCondition.ORIJINAL -> OtoColors.Emerald
        PartCondition.LOKAL_BOYALI, PartCondition.BOYALI -> OtoColors.Amber
        PartCondition.DEGISEN, PartCondition.ISLEMLI -> OtoColors.Crimson
    }
}

private data class DiagramLayout(val zones: Map<PartZone, Rect>)

private fun computeLayout(w: Float, h: Float): DiagramLayout {
    val cx = w / 2f
    val bodyW = (w * 0.44f).coerceAtMost(190f)
    val left = cx - bodyW / 2f
    val right = cx + bodyW / 2f
    val top = h * 0.08f
    val bot = h * 0.92f
    val bodyH = bot - top

    val sideW = bodyW * 0.18f
    val sideTop = top + bodyH * 0.22f
    val sideH = bodyH * 0.54f
    val midLeft = left + sideW + 5f
    val midW = bodyW - sideW * 2f - 10f
    val hoodH = bodyH * 0.25f
    val roofH = bodyH * 0.36f
    val trunkH = bodyH * 0.20f

    val badgeW = midW * 0.76f
    val badgeH = bodyH * 0.10f
    val badgeX = cx - badgeW / 2f

    val map = mapOf(
        PartZone.SOL_YAN to Rect(Offset(left, sideTop), Size(sideW, sideH)),
        PartZone.SAG_YAN to Rect(Offset(right - sideW, sideTop), Size(sideW, sideH)),
        PartZone.KAPUT to Rect(Offset(midLeft, top), Size(midW, hoodH)),
        PartZone.TAVAN to Rect(Offset(midLeft, top + hoodH + 8f), Size(midW, roofH)),
        PartZone.BAGAJ to Rect(Offset(midLeft, bot - trunkH), Size(midW, trunkH)),
        PartZone.MOTOR to Rect(Offset(badgeX, top + hoodH * 0.28f), Size(badgeW, badgeH)),
        PartZone.SASE to Rect(Offset(badgeX, top + hoodH + 8f + roofH * 0.20f), Size(badgeW, badgeH)),
        PartZone.SANZIMAN to Rect(Offset(badgeX, top + hoodH + 8f + roofH * 0.56f), Size(badgeW, badgeH))
    )
    return DiagramLayout(map)
}

@Composable
fun InspectionDiagram(
    parts: Map<PartZone, PartCondition>,
    inspected: Boolean,
    modifier: Modifier = Modifier,
    car: CarInstance? = null,
    selectedZone: PartZone? = null,
    onSelectZone: ((PartZone) -> Unit)? = null
) {
    var internalSelected by remember { mutableStateOf<PartZone?>(null) }
    val activeZone = selectedZone ?: internalSelected

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(OtoColors.Surface, RoundedCornerShape(10.dp))
            .border(1.dp, OtoColors.Border, RoundedCornerShape(10.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .pointerInput(parts, inspected) {
                    detectTapGestures { offset ->
                        val layout = computeLayout(size.width.toFloat(), size.height.toFloat())
                        // Check smaller inner mechanical badges first, then outer body panels
                        val hitOrder = listOf(
                            PartZone.MOTOR, PartZone.SASE, PartZone.SANZIMAN,
                            PartZone.SOL_YAN, PartZone.SAG_YAN, PartZone.KAPUT, PartZone.TAVAN, PartZone.BAGAJ
                        )
                        val tapped = hitOrder.firstOrNull { zone -> layout.zones[zone]?.contains(offset) == true }
                        if (tapped != null) {
                            internalSelected = tapped
                            onSelectZone?.invoke(tapped)
                        }
                    }
                }
        ) {
            val w = size.width
            val h = size.height
            val layout = computeLayout(w, h)
            val cx = w / 2f
            val bodyW = (w * 0.44f).coerceAtMost(190f)
            val left = cx - bodyW / 2f
            val right = cx + bodyW / 2f
            val top = h * 0.08f
            val bot = h * 0.92f
            val bodyH = bot - top

            drawRoundRect(
                color = OtoColors.Border,
                topLeft = Offset(left - 8f, top - 4f),
                size = Size(bodyW + 16f, bodyH + 8f),
                cornerRadius = CornerRadius(24f, 24f),
                style = Stroke(width = 2f)
            )

            // Outer panels
            listOf(PartZone.SOL_YAN, PartZone.SAG_YAN, PartZone.KAPUT, PartZone.TAVAN, PartZone.BAGAJ).forEach { z ->
                val rect = layout.zones[z] ?: return@forEach
                val col = colorFor(parts, z, inspected, car)
                val corner = if (z == PartZone.KAPUT || z == PartZone.BAGAJ) 12f else 6f
                drawRoundRect(col.copy(alpha = 0.85f), rect.topLeft, rect.size, CornerRadius(corner, corner))
                if (activeZone == z) {
                    drawRoundRect(OtoColors.Gold, rect.topLeft, rect.size, CornerRadius(corner, corner), style = Stroke(3.5f))
                }
            }

            // Inner mechanical badges
            listOf(PartZone.MOTOR, PartZone.SASE, PartZone.SANZIMAN).forEach { z ->
                val rect = layout.zones[z] ?: return@forEach
                val col = colorFor(parts, z, inspected, car)
                drawRoundRect(OtoColors.Asphalt, rect.topLeft, rect.size, CornerRadius(4f, 4f))
                drawRoundRect(
                    color = if (activeZone == z) OtoColors.Gold else col,
                    topLeft = rect.topLeft,
                    size = rect.size,
                    cornerRadius = CornerRadius(4f, 4f),
                    style = Stroke(if (activeZone == z) 3.5f else 2.5f)
                )
            }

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
        ZoneDetailBar(activeZone = activeZone, parts = parts, inspected = inspected, car = car)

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

@Composable
private fun ZoneDetailBar(
    activeZone: PartZone?,
    parts: Map<PartZone, PartCondition>,
    inspected: Boolean,
    car: CarInstance?
) {
    if (activeZone == null) {
        Text(
            text = "Detay ve mikron görmek için şemada bir bölgeye dokun",
            style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextMuted)
        )
        return
    }
    val detail = if (car != null) {
        InspectionEngine.zoneDetail(car, activeZone)
    } else {
        val cond = parts[activeZone] ?: PartCondition.ORIJINAL
        com.otopatronu.engine.ZoneDetailInfo(
            zone = activeZone,
            condition = cond,
            micronText = com.otopatronu.data.DialogueBank.micronReading(cond),
            valueImpactPercent = -(cond.valuePenalty * 100).toInt(),
            isVerified = inspected
        )
    }
    val statusColor = conditionColor(detail.condition, detail.isVerified)
    val impactStr = if (detail.valueImpactPercent == 0) "Etki: %0" else "Değer etkisi: -%${-detail.valueImpactPercent}"
    val line = "${detail.zone.label} · ${detail.condition.label} · ${detail.micronText} · $impactStr"
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(OtoColors.Elevated)
            .border(1.dp, statusColor.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = line,
            style = tnumStyle(
                MaterialTheme.typography.labelMedium.copy(
                    color = OtoColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            ),
            maxLines = 1
        )
    }
}

private fun colorFor(
    parts: Map<PartZone, PartCondition>,
    zone: PartZone,
    inspected: Boolean,
    car: CarInstance?
): Color {
    val verified = if (car != null) InspectionEngine.isZoneVerified(car, zone) else inspected
    val cond = parts[zone] ?: PartCondition.ORIJINAL
    return if (!verified && zone in setOf(PartZone.SASE, PartZone.MOTOR, PartZone.SANZIMAN)) {
        OtoColors.TextMuted
    } else {
        conditionColor(cond, verified)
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
