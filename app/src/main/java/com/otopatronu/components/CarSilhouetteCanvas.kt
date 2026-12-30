package com.otopatronu.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.otopatronu.data.VehicleSegment
import com.otopatronu.theme.OtoColors
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CarSilhouetteCanvas(
    segment: VehicleSegment,
    paintColorHex: Long,
    hasSportPackage: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bodyBase = Color(paintColorHex.toInt())
    val bodyHighlight = Color(
        red = (bodyBase.red + (1f - bodyBase.red) * 0.34f).coerceIn(0f, 1f),
        green = (bodyBase.green + (1f - bodyBase.green) * 0.34f).coerceIn(0f, 1f),
        blue = (bodyBase.blue + (1f - bodyBase.blue) * 0.34f).coerceIn(0f, 1f),
        alpha = 1f
    )
    val bodyShadow = Color(
        red = (bodyBase.red * 0.45f).coerceIn(0f, 1f),
        green = (bodyBase.green * 0.45f).coerceIn(0f, 1f),
        blue = (bodyBase.blue * 0.45f).coerceIn(0f, 1f),
        alpha = 1f
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val groundY = h * 0.82f

        // Overhead showroom studio spotlight
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(bodyBase.copy(alpha = 0.22f), Color.Transparent),
                center = Offset(w * 0.52f, h * 0.32f),
                radius = w * 0.65f
            )
        )

        // Subtle showroom studio floor gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color(0xFF06090F).copy(alpha = 0.72f)),
                startY = groundY - h * 0.04f,
                endY = h
            ),
            topLeft = Offset(0f, groundY - h * 0.04f),
            size = Size(w, h - (groundY - h * 0.04f))
        )

        // Soft ambient underbody shadow
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color.Black.copy(alpha = 0.75f), Color.Transparent),
                center = Offset(w * 0.50f, groundY + h * 0.02f),
                radius = w * 0.44f
            ),
            topLeft = Offset(w * 0.07f, groundY - h * 0.04f),
            size = Size(w * 0.86f, h * 0.13f)
        )

        val wheelR = when (segment) {
            VehicleSegment.SUV -> h * 0.165f
            VehicleSegment.SPOR_LUKS -> h * 0.155f
            else -> h * 0.148f
        }
        val wheelY = groundY - wheelR * 0.88f
        val rearX = when (segment) {
            VehicleSegment.HAFIF_TICARI -> w * 0.23f
            VehicleSegment.KLASIK -> w * 0.24f
            else -> w * 0.25f
        }
        val frontX = when (segment) {
            VehicleSegment.SPOR_LUKS -> w * 0.77f
            VehicleSegment.HAFIF_TICARI -> w * 0.79f
            else -> w * 0.76f
        }

        // Headlight glow beam
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFEF3C7).copy(alpha = 0.35f), Color.Transparent),
                center = Offset(w * 0.92f, groundY - h * 0.20f),
                radius = w * 0.16f
            ),
            topLeft = Offset(w * 0.80f, groundY - h * 0.36f),
            size = Size(w * 0.20f, h * 0.30f)
        )

        val bodyPath = buildCurvedBodyPath(segment, w, h, groundY)
        val glassPath = buildCurvedGlassPath(segment, w, h, groundY)

        // Multi-stop metallic body paint
        drawPath(
            path = bodyPath,
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to bodyHighlight,
                    0.38f to bodyBase,
                    0.78f to bodyShadow,
                    1.0f to Color(0xFF0E131D)
                ),
                startY = h * 0.18f,
                endY = groundY
            )
        )
        drawPath(path = bodyPath, color = Color.White.copy(alpha = 0.28f), style = Stroke(width = 1.6f))

        // Cabin tinted glass with diagonal sheen
        drawPath(
            path = glassPath,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF1E293B), Color(0xFF090D16), Color(0xFF28374E)),
                start = Offset(w * 0.25f, h * 0.22f),
                end = Offset(w * 0.72f, groundY - h * 0.24f)
            )
        )
        drawPath(path = glassPath, color = Color.White.copy(alpha = 0.32f), style = Stroke(width = 1.1f))

        // B-pillar & door handle detail
        val pillarX = w * 0.47f
        drawLine(
            color = Color(0xFF0A0D14),
            start = Offset(pillarX, groundY - h * 0.50f),
            end = Offset(pillarX - w * 0.01f, groundY - h * 0.31f),
            strokeWidth = w * 0.014f
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.45f),
            topLeft = Offset(w * 0.48f, groundY - h * 0.25f),
            size = Size(w * 0.048f, h * 0.022f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // Character shoulder highlight line
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.42f), Color.Transparent),
                startX = w * 0.14f,
                endX = w * 0.88f
            ),
            start = Offset(w * 0.15f, groundY - h * 0.27f),
            end = Offset(w * 0.86f, groundY - h * 0.23f),
            strokeWidth = 2.0f
        )

        // Sport package aero kit
        if (hasSportPackage) {
            val spoiler = Path().apply {
                moveTo(w * 0.07f, groundY - h * 0.37f)
                lineTo(w * 0.16f, groundY - h * 0.33f)
                lineTo(w * 0.15f, groundY - h * 0.27f)
                lineTo(w * 0.09f, groundY - h * 0.29f)
                close()
            }
            drawPath(spoiler, color = OtoColors.Gold)
            drawRoundRect(
                color = OtoColors.Gold.copy(alpha = 0.9f),
                topLeft = Offset(rearX + wheelR * 1.15f, groundY - h * 0.09f),
                size = Size((frontX - rearX) - wheelR * 2.3f, h * 0.032f),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }

        // LED Tail-light + Headlight bars
        drawRoundRect(
            color = OtoColors.Crimson,
            topLeft = Offset(w * 0.095f, groundY - h * 0.26f),
            size = Size(w * 0.068f, h * 0.048f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRoundRect(
            color = Color(0xFFF8FAFC),
            topLeft = Offset(w * 0.83f, groundY - h * 0.23f),
            size = Size(w * 0.075f, h * 0.046f),
            cornerRadius = CornerRadius(6f, 6f)
        )

        // Detailed alloy wheels
        drawDetailedWheel(Offset(rearX, wheelY), wheelR, hasSportPackage)
        drawDetailedWheel(Offset(frontX, wheelY), wheelR, hasSportPackage)
    }
}

private fun DrawScope.drawDetailedWheel(center: Offset, radius: Float, sportCaliper: Boolean) {
    // Wheel arch cutout
    drawCircle(color = Color(0xFF070A0F), radius = radius * 1.18f, center = center)
    // Rubber tire
    drawCircle(color = Color(0xFF1A202C), radius = radius, center = center)
    drawCircle(color = Color(0xFF334155), radius = radius * 0.82f, center = center, style = Stroke(width = radius * 0.06f))
    // Alloy rim bed
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFCBD5E1), Color(0xFF475569)),
            center = center,
            radius = radius * 0.68f
        ),
        radius = radius * 0.68f,
        center = center
    )
    drawCircle(color = Color(0xFF0F172A), radius = radius * 0.54f, center = center)
    // Brake caliper
    drawArc(
        color = if (sportCaliper) OtoColors.Crimson else OtoColors.Gold.copy(alpha = 0.7f),
        startAngle = -35f,
        sweepAngle = 70f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.44f, center.y - radius * 0.44f),
        size = Size(radius * 0.88f, radius * 0.88f),
        style = Stroke(width = radius * 0.22f)
    )
    // 5-spoke metallic alloy
    for (angleDeg in listOf(0, 72, 144, 216, 288)) {
        val rad = Math.toRadians(angleDeg.toDouble())
        val ex = center.x + (cos(rad) * radius * 0.64f).toFloat()
        val ey = center.y + (sin(rad) * radius * 0.64f).toFloat()
        drawLine(Color(0xFFE2E8F0), center, Offset(ex, ey), strokeWidth = radius * 0.13f)
    }
    drawCircle(color = OtoColors.Gold, radius = radius * 0.16f, center = center)
}

private fun buildCurvedBodyPath(seg: VehicleSegment, w: Float, h: Float, g: Float): Path = Path().apply {
    when (seg) {
        VehicleSegment.EKONOMI -> {
            moveTo(w * 0.10f, g - h * 0.08f)
            cubicTo(w * 0.09f, g - h * 0.28f, w * 0.13f, g - h * 0.48f, w * 0.26f, g - h * 0.54f)
            lineTo(w * 0.53f, g - h * 0.54f)
            cubicTo(w * 0.63f, g - h * 0.52f, w * 0.69f, g - h * 0.35f, w * 0.76f, g - h * 0.32f)
            cubicTo(w * 0.86f, g - h * 0.30f, w * 0.91f, g - h * 0.23f, w * 0.91f, g - h * 0.08f)
        }
        VehicleSegment.AILE_SEDAN -> {
            moveTo(w * 0.08f, g - h * 0.08f)
            cubicTo(w * 0.08f, g - h * 0.25f, w * 0.11f, g - h * 0.32f, w * 0.23f, g - h * 0.34f)
            cubicTo(w * 0.30f, g - h * 0.48f, w * 0.36f, g - h * 0.54f, w * 0.47f, g - h * 0.54f)
            lineTo(w * 0.59f, g - h * 0.53f)
            cubicTo(w * 0.67f, g - h * 0.49f, w * 0.72f, g - h * 0.34f, w * 0.78f, g - h * 0.31f)
            cubicTo(w * 0.88f, g - h * 0.29f, w * 0.92f, g - h * 0.21f, w * 0.92f, g - h * 0.08f)
        }
        VehicleSegment.SUV -> {
            moveTo(w * 0.08f, g - h * 0.10f)
            cubicTo(w * 0.08f, g - h * 0.34f, w * 0.12f, g - h * 0.58f, w * 0.22f, g - h * 0.62f)
            lineTo(w * 0.60f, g - h * 0.62f)
            cubicTo(w * 0.68f, g - h * 0.58f, w * 0.72f, g - h * 0.42f, w * 0.78f, g - h * 0.39f)
            cubicTo(w * 0.88f, g - h * 0.38f, w * 0.92f, g - h * 0.30f, w * 0.92f, g - h * 0.10f)
        }
        VehicleSegment.HAFIF_TICARI -> {
            moveTo(w * 0.08f, g - h * 0.09f)
            lineTo(w * 0.08f, g - h * 0.60f)
            cubicTo(w * 0.08f, g - h * 0.66f, w * 0.12f, g - h * 0.66f, w * 0.18f, g - h * 0.66f)
            lineTo(w * 0.64f, g - h * 0.65f)
            cubicTo(w * 0.72f, g - h * 0.58f, w * 0.76f, g - h * 0.39f, w * 0.82f, g - h * 0.35f)
            cubicTo(w * 0.89f, g - h * 0.32f, w * 0.92f, g - h * 0.24f, w * 0.92f, g - h * 0.09f)
        }
        VehicleSegment.KLASIK -> {
            moveTo(w * 0.08f, g - h * 0.10f)
            lineTo(w * 0.09f, g - h * 0.31f)
            lineTo(w * 0.27f, g - h * 0.33f)
            lineTo(w * 0.35f, g - h * 0.53f)
            lineTo(w * 0.60f, g - h * 0.53f)
            lineTo(w * 0.67f, g - h * 0.33f)
            lineTo(w * 0.91f, g - h * 0.30f)
            lineTo(w * 0.92f, g - h * 0.10f)
        }
        VehicleSegment.SPOR_LUKS -> {
            moveTo(w * 0.07f, g - h * 0.07f)
            cubicTo(w * 0.08f, g - h * 0.25f, w * 0.15f, g - h * 0.32f, w * 0.27f, g - h * 0.33f)
            cubicTo(w * 0.36f, g - h * 0.46f, w * 0.44f, g - h * 0.49f, w * 0.57f, g - h * 0.47f)
            cubicTo(w * 0.67f, g - h * 0.43f, w * 0.72f, g - h * 0.30f, w * 0.80f, g - h * 0.26f)
            cubicTo(w * 0.89f, g - h * 0.23f, w * 0.93f, g - h * 0.16f, w * 0.93f, g - h * 0.07f)
        }
    }
    close()
}

private fun buildCurvedGlassPath(seg: VehicleSegment, w: Float, h: Float, g: Float): Path = Path().apply {
    when (seg) {
        VehicleSegment.EKONOMI -> {
            moveTo(w * 0.21f, g - h * 0.34f)
            lineTo(w * 0.28f, g - h * 0.49f)
            lineTo(w * 0.53f, g - h * 0.49f)
            lineTo(w * 0.67f, g - h * 0.34f)
        }
        VehicleSegment.AILE_SEDAN -> {
            moveTo(w * 0.28f, g - h * 0.34f)
            lineTo(w * 0.37f, g - h * 0.49f)
            lineTo(w * 0.57f, g - h * 0.49f)
            lineTo(w * 0.69f, g - h * 0.34f)
        }
        VehicleSegment.SUV -> {
            moveTo(w * 0.19f, g - h * 0.41f)
            lineTo(w * 0.24f, g - h * 0.56f)
            lineTo(w * 0.59f, g - h * 0.56f)
            lineTo(w * 0.69f, g - h * 0.41f)
        }
        VehicleSegment.HAFIF_TICARI -> {
            moveTo(w * 0.54f, g - h * 0.40f)
            lineTo(w * 0.55f, g - h * 0.59f)
            lineTo(w * 0.64f, g - h * 0.59f)
            lineTo(w * 0.74f, g - h * 0.40f)
        }
        VehicleSegment.KLASIK -> {
            moveTo(w * 0.30f, g - h * 0.34f)
            lineTo(w * 0.37f, g - h * 0.48f)
            lineTo(w * 0.58f, g - h * 0.48f)
            lineTo(w * 0.65f, g - h * 0.34f)
        }
        VehicleSegment.SPOR_LUKS -> {
            moveTo(w * 0.31f, g - h * 0.31f)
            lineTo(w * 0.42f, g - h * 0.43f)
            lineTo(w * 0.57f, g - h * 0.42f)
            lineTo(w * 0.70f, g - h * 0.31f)
        }
    }
    close()
}
