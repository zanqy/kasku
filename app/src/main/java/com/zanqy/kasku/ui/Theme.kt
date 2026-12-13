package com.zanqy.kasku.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.graphics.toArgb
import android.app.Activity
import androidx.core.view.WindowCompat
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Immutable
data class KaskuPalette(
    val bg: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val ink: Color,
    val inkSoft: Color,
    val muted: Color,
    val line: Color,
    val leaf: Color,
    val leafDeep: Color,
    val onLeaf: Color,
    val tomato: Color,
    val marigold: Color,
    val success: Color,
    val danger: Color,
    val isDark: Boolean,
)

val LightPalette = KaskuPalette(
    bg = Color(0xFFF6F1E6),
    surface = Color(0xFFFFFCF5),
    surfaceAlt = Color(0xFFEFE8D9),
    ink = Color(0xFF16211C),
    inkSoft = Color(0xFF3C4A43),
    muted = Color(0xFF788276),
    line = Color(0xFFE1D7C2),
    leaf = Color(0xFF11503F),
    leafDeep = Color(0xFF0A382C),
    onLeaf = Color(0xFFF8F3E6),
    tomato = Color(0xFFE24A2A),
    marigold = Color(0xFFF0AE3C),
    success = Color(0xFF2E7156),
    danger = Color(0xFFB4392A),
    isDark = false,
)

val DarkPalette = KaskuPalette(
    bg = Color(0xFF0E1613),
    surface = Color(0xFF15201B),
    surfaceAlt = Color(0xFF1D2A24),
    ink = Color(0xFFF3EFE2),
    inkSoft = Color(0xFFCFD8CF),
    muted = Color(0xFF94A097),
    line = Color(0xFF2A3831),
    leaf = Color(0xFF7CC6A3),
    leafDeep = Color(0xFF0A3026),
    onLeaf = Color(0xFF082019),
    tomato = Color(0xFFFF7C5E),
    marigold = Color(0xFFF3C165),
    success = Color(0xFF86D3AA),
    danger = Color(0xFFFF8A75),
    isDark = true,
)

val LocalKasku = staticCompositionLocalOf { LightPalette }

object Kasku {
    val palette: KaskuPalette
        @Composable get() = LocalKasku.current
}

private val KaskuTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
        fontSize = 56.sp, lineHeight = 58.sp, letterSpacing = (-1.4).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
        fontSize = 42.sp, lineHeight = 46.sp, letterSpacing = (-1).sp,
    ),
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp, lineHeight = 36.sp, letterSpacing = (-0.6).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp, lineHeight = 31.sp, letterSpacing = (-0.4).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp, lineHeight = 27.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp, lineHeight = 24.sp, letterSpacing = (-0.2).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp, lineHeight = 21.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
        fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.1.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal,
        fontSize = 16.sp, lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal,
        fontSize = 14.sp, lineHeight = 21.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal,
        fontSize = 12.sp, lineHeight = 17.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp, lineHeight = 16.sp, letterSpacing = 0.3.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
        fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = 0.4.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Medium,
        fontSize = 10.sp, lineHeight = 13.sp, letterSpacing = 1.2.sp,
    ),
)

private val KaskuShapes = Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(22.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(30.dp),
)

@Composable
fun KaskuTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val p = if (dark) DarkPalette else LightPalette
    val scheme = if (dark) {
        darkColorScheme(
            primary = p.leaf, onPrimary = p.onLeaf, secondary = p.tomato,
            background = p.bg, onBackground = p.ink, surface = p.surface,
            onSurface = p.ink, surfaceVariant = p.surfaceAlt, onSurfaceVariant = p.inkSoft,
            outline = p.line, error = p.danger,
        )
    } else {
        lightColorScheme(
            primary = p.leaf, onPrimary = p.onLeaf, secondary = p.tomato,
            background = p.bg, onBackground = p.ink, surface = p.surface,
            onSurface = p.ink, surfaceVariant = p.surfaceAlt, onSurfaceVariant = p.inkSoft,
            outline = p.line, error = p.danger,
        )
    }
    CompositionLocalProvider(LocalKasku provides p) {
        MaterialTheme(
            colorScheme = scheme,
            typography = KaskuTypography,
            shapes = KaskuShapes,
            content = content,
        )
    }
}


@Composable
fun SystemBars(darkIcons: Boolean, statusColor: Color) {
    val view = LocalView.current
    val activity = view.context as? Activity
    SideEffect {
        activity?.window?.let { w ->
            w.statusBarColor = statusColor.toArgb()
            WindowCompat.getInsetsController(w, view).isAppearanceLightStatusBars = darkIcons
            WindowCompat.getInsetsController(w, view).isAppearanceLightNavigationBars = darkIcons
        }
    }
}
