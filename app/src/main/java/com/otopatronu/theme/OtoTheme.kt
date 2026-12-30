package com.otopatronu.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object OtoColors {
    val Asphalt = Color(0xFF0D1015)
    val Surface = Color(0xFF151A22)
    val Elevated = Color(0xFF1C232E)
    val Border = Color(0xFF27303F)
    val Gold = Color(0xFFE5A93C)
    val GoldDim = Color(0xFF3A2F18)
    val Emerald = Color(0xFF22C55E)
    val EmeraldDim = Color(0xFF132D1E)
    val Amber = Color(0xFFF59E0B)
    val AmberDim = Color(0xFF332610)
    val Crimson = Color(0xFFEF4444)
    val CrimsonDim = Color(0xFF33181A)
    val TextPrimary = Color(0xFFF1F5F9)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)
}

private val OtoDarkColorScheme = darkColorScheme(
    primary = OtoColors.Gold,
    onPrimary = OtoColors.Asphalt,
    secondary = OtoColors.Emerald,
    onSecondary = OtoColors.Asphalt,
    tertiary = OtoColors.Amber,
    background = OtoColors.Asphalt,
    onBackground = OtoColors.TextPrimary,
    surface = OtoColors.Surface,
    onSurface = OtoColors.TextPrimary,
    surfaceVariant = OtoColors.Elevated,
    onSurfaceVariant = OtoColors.TextSecondary,
    outline = OtoColors.Border,
    error = OtoColors.Crimson,
    onError = OtoColors.TextPrimary
)

val OtoShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(10.dp),
    extraLarge = RoundedCornerShape(12.dp)
)

val OtoTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.4).sp,
        color = OtoColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        color = OtoColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = OtoColors.TextPrimary
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = OtoColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = OtoColors.TextSecondary
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        color = OtoColors.TextMuted
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.4.sp
    )
)

fun tnumStyle(base: TextStyle): TextStyle = base.copy(fontFeatureSettings = "tnum")

@Composable
fun OtoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = OtoDarkColorScheme,
        typography = OtoTypography,
        shapes = OtoShapes,
        content = content
    )
}
