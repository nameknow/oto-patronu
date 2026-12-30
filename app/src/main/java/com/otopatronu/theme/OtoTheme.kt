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
    // Warm charcoal Turkish dealership palette
    val Asphalt = Color(0xFF12110E)
    val Surface = Color(0xFF1D1B17)
    val Elevated = Color(0xFF26231D)
    val CardHighlight = Color(0xFF302C24)
    val Border = Color(0xFF332E26)

    // Iconic SariSite yellow & high-contrast action accents
    val Gold = Color(0xFFFACC15)
    val GoldDim = Color(0xFF3D3310)
    val Cyan = Color(0xFF38BDF8)
    val CyanDim = Color(0xFF142B3A)
    val Purple = Color(0xFF8B5CF6)
    val PurpleDim = Color(0xFF281C44)
    val Emerald = Color(0xFF22C55E)
    val EmeraldDim = Color(0xFF122F1D)
    val Amber = Color(0xFFF59E0B)
    val AmberDim = Color(0xFF3A280E)
    val Crimson = Color(0xFFDC2626)
    val CrimsonDim = Color(0xFF3B1515)
    val PlateBlue = Color(0xFF1D4ED8)

    // Warm crisp typography colors
    val TextPrimary = Color(0xFFF5F2EB)
    val TextSecondary = Color(0xFFB5AEA0)
    val TextMuted = Color(0xFF7A7365)
}

private val OtoDarkColorScheme = darkColorScheme(
    primary = OtoColors.Gold,
    onPrimary = OtoColors.Asphalt,
    secondary = OtoColors.Emerald,
    onSecondary = OtoColors.Asphalt,
    tertiary = OtoColors.Purple,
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
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

val OtoTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.5).sp,
        color = OtoColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.2).sp,
        color = OtoColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = OtoColors.TextPrimary
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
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
        fontWeight = FontWeight.SemiBold,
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
