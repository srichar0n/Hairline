package com.hairline.tracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val EmeraldPrimary = Color(0xFF10B981)
val TealAccent = Color(0xFF2DD4BF)
val DeepEmerald = Color(0xFF065F46)
val CyanGlow = Color(0xFF38BDF8)
val AmberWarm = Color(0xFFF59E0B)
val RoseAlert = Color(0xFFF43F5E)

val ObsidianBg = Color(0xFF090D10)
val ObsidianSurface = Color(0xFF11181D)
val ObsidianSurfaceElevated = Color(0xFF19232A)
val SlateBorderDark = Color(0xFF26333D)

val IvoryBg = Color(0xFFF4F7F6)
val IvorySurface = Color(0xFFFFFFFF)
val IvorySurfaceVariant = Color(0xFFE9F0EE)
val SlateBorderLight = Color(0xFFD5E0DD)

private val DarkColors = darkColorScheme(
    primary = TealAccent,
    onPrimary = Color(0xFF042622),
    primaryContainer = Color(0xFF0E3A36),
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = CyanGlow,
    onSecondary = Color(0xFF062536),
    secondaryContainer = Color(0xFF123042),
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = EmeraldPrimary,
    background = ObsidianBg,
    onBackground = Color(0xFFF1F5F9),
    surface = ObsidianSurface,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = SlateBorderDark,
    error = RoseAlert
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF0D7A67),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = EmeraldPrimary,
    background = IvoryBg,
    onBackground = Color(0xFF0F172A),
    surface = IvorySurface,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = IvorySurfaceVariant,
    onSurfaceVariant = Color(0xFF475569),
    outline = SlateBorderLight,
    error = RoseAlert
)

private val HairlineTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 30.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp
    ),
    headlineSmall = TextStyle(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.SemiBold
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.2.sp
    )
)

@Composable
fun HairlineTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = HairlineTypography,
        content = content
    )
}
