package com.durvish.dualsaver.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object DualSaverColors {
    val AmoledBlack = Color(0xFF000000)
    val CardSurface = Color(0xFF141416)
    val ElevatedSurface = Color(0xFF1C1C20)
    val CardBorder = Color(0xFF242429)
    val CrimsonAccent = Color(0xFFFA243C)
    val CrimsonMuted = Color(0x29FA243C)
    val FacebookBlue = Color(0xFF1877F2)
    val FacebookMuted = Color(0x261877F2)
    val EmeraldSuccess = Color(0xFF10B981)
    val EmeraldMuted = Color(0x2410B981)
    val Mp3Accent = Color(0xFFF59E0B)
    val Mp3Muted = Color(0x24F59E0B)
    val TextPrimary = Color(0xFFF5F5F7)
    val TextSecondary = Color(0xFFA1A1AA)
    val TextMuted = Color(0xFF71717A)
}

private val DualSaverDarkColorScheme = darkColorScheme(
    primary = DualSaverColors.CrimsonAccent,
    onPrimary = Color.White,
    primaryContainer = DualSaverColors.CrimsonMuted,
    onPrimaryContainer = Color(0xFFFFB4BC),
    secondary = DualSaverColors.FacebookBlue,
    onSecondary = Color.White,
    background = DualSaverColors.AmoledBlack,
    onBackground = DualSaverColors.TextPrimary,
    surface = DualSaverColors.CardSurface,
    onSurface = DualSaverColors.TextPrimary,
    surfaceVariant = DualSaverColors.ElevatedSurface,
    onSurfaceVariant = DualSaverColors.TextSecondary,
    outline = DualSaverColors.CardBorder,
    error = DualSaverColors.CrimsonAccent,
    onError = Color.White
)

private val DualSaverTypography = Typography(
    headlineSmall = TextStyle(
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
        color = DualSaverColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = DualSaverColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        color = DualSaverColors.TextPrimary
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal,
        color = DualSaverColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.2.sp
    )
)

@Composable
fun DualSaverTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DualSaverDarkColorScheme,
        typography = DualSaverTypography,
        content = content
    )
}
