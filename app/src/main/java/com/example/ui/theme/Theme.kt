package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.R

object HandbookColors {
    val Paper = Color(0xFFF7F4EE)
    val Sidebar = Color(0xFFF2EEE6)
    val CardLight = Color(0xFFFBF9F5)
    val Limestone = Color(0xFFEBE6DF)
    val White = Color(0xFFFFFFFF)
    val Ink = Color(0xFF1C1917)
    val InkMuted = Color(0xFF57534E)
    val InkSubtle = Color(0xFF78716C)
    val Forest = Color(0xFF14532D)
    val ForestDark = Color(0xFF114224)
    val ForestSoft = Color(0x1A14532D)
    val Terracotta = Color(0xFF9A3412)
    val TerracottaDark = Color(0xFF7C2D12)
    val TerracottaSoft = Color(0x149A3412)
    val Rule = Color(0xFFD6CEBE)

    // Emergency Mode palette
    val EmergencyBg = Color(0xFF0D1410)
    val EmergencyHeader = Color(0xFF0A100C)
    val EmergencyNav = Color(0xFF111A15)
    val EmergencyCard = Color(0xFF131D17)
    val EmergencyQuoteBg = Color(0xFF17281E)
    val EmergencyBorder = Color(0xFF2D3E34)
    val EmergencyMint = Color(0xFF86EFAC)
    val EmergencyText = Color(0xFFF7F4EE)
    val EmergencyTextMuted = Color(0xFFD1DDD5)
    val EmergencyAmber = Color(0xFFFCD34D)
    val EmergencyAmberBg = Color(0xFF2A220F)
    val EmergencyAmberText = Color(0xFFFEF3C7)
}

val FrauncesFont = FontFamily(
    Font(R.font.fraunces, FontWeight.Normal),
    Font(R.font.fraunces, FontWeight.Medium),
    Font(R.font.fraunces, FontWeight.SemiBold)
)

val PublicSansFont = FontFamily(
    Font(R.font.public_sans, FontWeight.Normal),
    Font(R.font.public_sans, FontWeight.Medium),
    Font(R.font.public_sans, FontWeight.SemiBold)
)

val IbmPlexMonoFont = FontFamily(
    Font(R.font.ibm_plex_mono, FontWeight.Normal),
    Font(R.font.ibm_plex_mono, FontWeight.Medium)
)

val HandbookTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FrauncesFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 35.sp,
        letterSpacing = (-0.4).sp,
        color = HandbookColors.Ink
    ),
    headlineMedium = TextStyle(
        fontFamily = FrauncesFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 29.sp,
        color = HandbookColors.Ink
    ),
    headlineSmall = TextStyle(
        fontFamily = FrauncesFont,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        lineHeight = 25.sp,
        color = HandbookColors.Ink
    ),
    titleLarge = TextStyle(
        fontFamily = FrauncesFont,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        lineHeight = 23.sp,
        color = HandbookColors.Ink
    ),
    titleMedium = TextStyle(
        fontFamily = PublicSansFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = HandbookColors.Ink
    ),
    bodyLarge = TextStyle(
        fontFamily = PublicSansFont,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = HandbookColors.Ink
    ),
    bodyMedium = TextStyle(
        fontFamily = PublicSansFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = HandbookColors.Ink
    ),
    bodySmall = TextStyle(
        fontFamily = PublicSansFont,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        color = HandbookColors.InkMuted
    ),
    labelMedium = TextStyle(
        fontFamily = IbmPlexMonoFont,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.4.sp
    ),
    labelSmall = TextStyle(
        fontFamily = IbmPlexMonoFont,
        fontWeight = FontWeight.Normal,
        fontSize = 10.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.5.sp
    )
)

private val HandbookLightColorScheme = lightColorScheme(
    primary = HandbookColors.Forest,
    onPrimary = HandbookColors.Paper,
    primaryContainer = HandbookColors.ForestSoft,
    onPrimaryContainer = HandbookColors.Forest,
    secondary = HandbookColors.Terracotta,
    onSecondary = HandbookColors.Paper,
    secondaryContainer = HandbookColors.TerracottaSoft,
    onSecondaryContainer = HandbookColors.Terracotta,
    background = HandbookColors.Paper,
    onBackground = HandbookColors.Ink,
    surface = HandbookColors.CardLight,
    onSurface = HandbookColors.Ink,
    surfaceVariant = HandbookColors.Limestone,
    onSurfaceVariant = HandbookColors.InkMuted,
    outline = HandbookColors.Rule
)

private val HandbookHighContrastColorScheme = HandbookLightColorScheme.copy(
    outline = HandbookColors.Ink,
    onSurfaceVariant = HandbookColors.Ink
)

private val HandbookShapes = Shapes(
    small = RoundedCornerShape(0.dp),
    medium = RoundedCornerShape(2.dp),
    large = RoundedCornerShape(2.dp)
)

@Composable
fun CitizensHandbookTheme(
    largeText: Boolean = false,
    highContrast: Boolean = false,
    content: @Composable () -> Unit
) {
    val currentDensity = LocalDensity.current
    val scaledDensity = Density(
        density = currentDensity.density,
        fontScale = if (largeText) currentDensity.fontScale * 1.12f else currentDensity.fontScale
    )
    CompositionLocalProvider(LocalDensity provides scaledDensity) {
        MaterialTheme(
            colorScheme = if (highContrast) HandbookHighContrastColorScheme else HandbookLightColorScheme,
            typography = HandbookTypography,
            shapes = HandbookShapes,
            content = content
        )
    }
}
