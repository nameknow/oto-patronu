package com.otopatronu.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.otopatronu.data.VehicleSegment
import com.otopatronu.theme.OtoColors

@Composable
fun CarSilhouetteCanvas(
    segment: VehicleSegment,
    paintColorHex: Long,
    hasSportPackage: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bodyColor = Color(paintColorHex.toInt())
    val bodyDark = Color(
        red = (bodyColor.red * 0.62f).coerceIn(0f, 1f),
        green = (bodyColor.green * 0.62f).coerceIn(0f, 1f),
        blue = (bodyColor.blue * 0.62f).coerceIn(0f, 1f),
        alpha = 1f
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val groundY = h * 0.80f

        // Subtle asphalt ground line
        drawLine(
            color = OtoColors.Border,
            start = Offset(w * 0.04f, groundY),
            end = Offset(w * 0.96f, groundY),
            strokeWidth = h * 0.018f
        )

        val wheelR = h * 0.145f
        val wheelY = groundY - wheelR * 0.92f
        val rearX = when (segment) {
            VehicleSegment.HAFIF_TICARI -> w * 0.23f
            VehicleSegment.KLASIK -> w * 0.25f
            else -> w * 0.26f
        }
        val frontX = when (segment) {
            VehicleSegment.SPOR_LUKS -> w * 0.77f
            VehicleSegment.HAFIF_TICARI -> w * 0.79f
            else -> w * 0.76f
        }

        val bodyPath = buildBodyPath(segment, w, h, groundY)
        val glassPath = buildGlassPath(segment, w, h, groundY)

        // Body fill with restrained metallic shading
        drawPath(
            path = bodyPath,
            brush = Brush.verticalGradient(
                colors = listOf(bodyColor, bodyDark),
                startY = h * 0.22f,
                endY = groundY
            )
        )
        drawPath(path = bodyPath, color = OtoColors.TextPrimary.copy(alpha = 0.22f), style = Stroke(width = 1.6f))

        // Cabin glass
        drawPath(path = glassPath, color = Color(0xFF0F172A))
        drawPath(path = glassPath, color = OtoColors.TextSecondary.copy(alpha = 0.35f), style = Stroke(width = 1.2f))

        // Shoulder crease line
        drawLine(
            color = OtoColors.TextPrimary.copy(alpha = 0.18f),
            start = Offset(w * 0.14f, groundY - h * 0.24f),
            end = Offset(w * 0.87f, groundY - h * 0.21f),
            strokeWidth = 1.5f
        )

        // Optional sport rear lip & side skirt
        if (hasSportPackage) {
            val lipPath = Path().apply {
                moveTo(w * 0.08f, groundY - h * 0.32f)
                lineTo(w * 0.15f, groundY - h * 0.30f)
                lineTo(w * 0.14f, groundY - h * 0.25f)
                lineTo(w * 0.09f, groundY - h * 0.26f)
                close()
            }
            drawPath(lipPath, color = OtoColors.Gold)
            drawLine(
                color = OtoColors.Gold,
                start = Offset(rearX + wheelR, groundY - h * 0.06f),
                end = Offset(frontX - wheelR, groundY - h * 0.06f),
                strokeWidth = h * 0.028f
            )
        }

        // Lights
        drawLine(
            color = OtoColors.Crimson,
            start = Offset(w * 0.10f, groundY - h * 0.22f),
            end = Offset(w * 0.16f, groundY - h * 0.22f),
            strokeWidth = h * 0.045f
        )
        drawLine(
            color = Color(0xFFE2E8F0),
            start = Offset(w * 0.84f, groundY - h * 0.19f),
            end = Offset(w * 0.90f, groundY - h * 0.18f),
            strokeWidth = h * 0.042f
        )

        // Wheels
        drawWheel(Offset(rearX, wheelY), wheelR, hasSportPackage)
        drawWheel(Offset(frontX, wheelY), wheelR, hasSportPackage)
    }
}

private fun DrawScope.drawWheel(center: Offset, radius: Float, sportCaliper: Boolean) {
    drawCircle(color = OtoColors.Asphalt, radius = radius * 1.15f, center = center)
    drawCircle(color = Color(0xFF1F2937), radius = radius, center = center)
    drawCircle(color = OtoColors.TextSecondary.copy(alpha = 0.72f), radius = radius * 0.62f, center = center)
    drawCircle(color = OtoColors.Asphalt, radius = radius * 0.48f, center = center)
    if (sportCaliper) {
        drawArc(
            color = OtoColors.Amber,
            startAngle = -35f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(center.x - radius * 0.42f, center.y - radius * 0.42f),
            size = androidx.compose.ui.geometry.Size(radius * 0.84f, radius * 0.84f),
            style = Stroke(width = radius * 0.22f)
        )
    }
    for (angleDeg in listOf(0, 72, 144, 216, 288)) {
        val rad = Math.toRadians(angleDeg.toDouble())
        val ex = center.x + (kotlin.math.cos(rad) * radius * 0.60f).toFloat()
        val ey = center.y + (kotlin.math.sin(rad) * radius * 0.60f).toFloat()
        drawLine(OtoColors.TextPrimary.copy(alpha = 0.75f), center, Offset(ex, ey), strokeWidth = radius * 0.12f)
    }
    drawCircle(color = OtoColors.Gold.copy(alpha = 0.9f), radius = radius * 0.14f, center = center)
}

private fun buildBodyPath(seg: VehicleSegment, w: Float, h: Float, g: Float): Path = Path().apply {
    when (seg) {
        VehicleSegment.EKONOMI -> {
            moveTo(w * 0.11f, g - h * 0.08f)
            lineTo(w * 0.11f, g - h * 0.30f)
            lineTo(w * 0.22f, g - h * 0.50f)
            lineTo(w * 0.55f, g - h * 0.50f)
            lineTo(w * 0.72f, g - h * 0.31f)
            lineTo(w * 0.89f, g - h * 0.24f)
            lineTo(w * 0.90f, g - h * 0.08f)
        }
        VehicleSegment.AILE_SEDAN -> {
            moveTo(w * 0.09f, g - h * 0.08f)
            lineTo(w * 0.10f, g - h * 0.29f)
            lineTo(w * 0.24f, g - h * 0.32f)
            lineTo(w * 0.34f, g - h * 0.50f)
            lineTo(w * 0.59f, g - h * 0.50f)
            lineTo(w * 0.73f, g - h * 0.30f)
            lineTo(w * 0.91f, g - h * 0.23f)
            lineTo(w * 0.92f, g - h * 0.08f)
        }
        VehicleSegment.SUV -> {
            moveTo(w * 0.09f, g - h * 0.10f)
            lineTo(w * 0.10f, g - h * 0.36f)
            lineTo(w * 0.18f, g - h * 0.58f)
            lineTo(w * 0.62f, g - h * 0.58f)
            lineTo(w * 0.74f, g - h * 0.37f)
            lineTo(w * 0.90f, g - h * 0.31f)
            lineTo(w * 0.91f, g - h * 0.10f)
        }
        VehicleSegment.HAFIF_TICARI -> {
            moveTo(w * 0.08f, g - h * 0.09f)
            lineTo(w * 0.08f, g - h * 0.62f)
            lineTo(w * 0.66f, g - h * 0.62f)
            lineTo(w * 0.79f, g - h * 0.35f)
            lineTo(w * 0.91f, g - h * 0.28f)
            lineTo(w * 0.92f, g - h * 0.09f)
        }
        VehicleSegment.KLASIK -> {
            moveTo(w * 0.08f, g - h * 0.10f)
            lineTo(w * 0.09f, g - h * 0.28f)
            lineTo(w * 0.28f, g - h * 0.30f)
            lineTo(w * 0.36f, g - h * 0.49f)
            lineTo(w * 0.60f, g - h * 0.49f)
            lineTo(w * 0.67f, g - h * 0.30f)
            lineTo(w * 0.92f, g - h * 0.27f)
            lineTo(w * 0.92f, g - h * 0.10f)
        }
        VehicleSegment.SPOR_LUKS -> {
            moveTo(w * 0.08f, g - h * 0.07f)
            lineTo(w * 0.09f, g - h * 0.26f)
            lineTo(w * 0.26f, g - h * 0.30f)
            lineTo(w * 0.38f, g - h * 0.44f)
            lineTo(w * 0.59f, g - h * 0.44f)
            lineTo(w * 0.75f, g - h * 0.26f)
            lineTo(w * 0.92f, g - h * 0.18f)
            lineTo(w * 0.92f, g - h * 0.07f)
        }
    }
    close()
}

private fun buildGlassPath(seg: VehicleSegment, w: Float, h: Float, g: Float): Path = Path().apply {
    when (seg) {
        VehicleSegment.EKONOMI -> {
            moveTo(w * 0.22f, g - h * 0.33f)
            lineTo(w * 0.27f, g - h * 0.46f)
            lineTo(w * 0.53f, g - h * 0.46f)
            lineTo(w * 0.66f, g - h * 0.33f)
        }
        VehicleSegment.AILE_SEDAN -> {
            moveTo(w * 0.29f, g - h * 0.33f)
            lineTo(w * 0.36f, g - h * 0.46f)
            lineTo(w * 0.57f, g - h * 0.46f)
            lineTo(w * 0.68f, g - h * 0.33f)
        }
        VehicleSegment.SUV -> {
            moveTo(w * 0.20f, g - h * 0.39f)
            lineTo(w * 0.24f, g - h * 0.53f)
            lineTo(w * 0.60f, g - h * 0.53f)
            lineTo(w * 0.69f, g - h * 0.39f)
        }
        VehicleSegment.HAFIF_TICARI -> {
            moveTo(w * 0.56f, g - h * 0.38f)
            lineTo(w * 0.56f, g - h * 0.56f)
            lineTo(w * 0.65f, g - h * 0.56f)
            lineTo(w * 0.74f, g - h * 0.38f)
        }
        VehicleSegment.KLASIK -> {
            moveTo(w * 0.31f, g - h * 0.32f)
            lineTo(w * 0.38f, g - h * 0.45f)
            lineTo(w * 0.58f, g - h * 0.45f)
            lineTo(w * 0.64f, g - h * 0.32f)
        }
        VehicleSegment.SPOR_LUKS -> {
            moveTo(w * 0.31f, g - h * 0.30f)
            lineTo(w * 0.40f, g - h * 0.40f)
            lineTo(w * 0.57f, g - h * 0.40f)
            lineTo(w * 0.69f, g - h * 0.30f)
        }
    }
    close()
}
