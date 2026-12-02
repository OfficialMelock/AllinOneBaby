/*
 * LumaNest — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Immutable
data class PastelPalette(
    val isDark: Boolean,
    val background: Color,
    val card: Color,
    val linen: Color,
    val hairline: Color,
    val sage: Color,
    val sageSoft: Color,
    val sageDeep: Color,
    val lavender: Color,
    val lavenderSoft: Color,
    val lavenderDeep: Color,
    val peach: Color,
    val peachSoft: Color,
    val peachDeep: Color,
    val oat: Color,
    val oatSoft: Color,
    val oatDeep: Color,
    val coralAlert: Color,
    val coralSoft: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkMuted: Color
) {
    fun accentPair(name: String): Pair<Color, Color> = when (name.uppercase()) {
        "PEACH" -> Pair(peach, peachSoft)
        "LAVENDER" -> Pair(lavender, lavenderSoft)
        "OAT" -> Pair(oat, oatSoft)
        else -> Pair(sage, sageSoft)
    }
}

private val LightPastelPalette = PastelPalette(
    isDark = false,
    background = PastelCreamBg,
    card = PastelPorcelain,
    linen = PastelLinen,
    hairline = PastelHairline,
    sage = PastelSage,
    sageSoft = PastelSageSoft,
    sageDeep = PastelSageDeep,
    lavender = PastelLavender,
    lavenderSoft = PastelLavenderSoft,
    lavenderDeep = PastelLavenderDeep,
    peach = PastelPeach,
    peachSoft = PastelPeachSoft,
    peachDeep = PastelPeachDeep,
    oat = PastelOat,
    oatSoft = PastelOatSoft,
    oatDeep = PastelOatDeep,
    coralAlert = PastelCoralAlert,
    coralSoft = PastelCoralSoft,
    inkPrimary = PastelInkPrimary,
    inkSecondary = PastelInkSecondary,
    inkMuted = PastelInkMuted
)

private val SoftDarkPastelPalette = PastelPalette(
    isDark = true,
    background = SoftDarkBg,
    card = SoftDarkSurface,
    linen = SoftDarkLinen,
    hairline = SoftDarkHairline,
    sage = SoftDarkSage,
    sageSoft = SoftDarkSageSoft,
    sageDeep = SoftDarkSage,
    lavender = SoftDarkLavender,
    lavenderSoft = SoftDarkLavenderSoft,
    lavenderDeep = SoftDarkLavender,
    peach = SoftDarkPeach,
    peachSoft = SoftDarkPeachSoft,
    peachDeep = SoftDarkPeach,
    oat = SoftDarkOat,
    oatSoft = SoftDarkOatSoft,
    oatDeep = SoftDarkOat,
    coralAlert = Color(0xFFE58A8A),
    coralSoft = Color(0xFF3A2323),
    inkPrimary = SoftDarkInkPrimary,
    inkSecondary = SoftDarkInkSecondary,
    inkMuted = SoftDarkInkMuted
)

val LocalPastelPalette = staticCompositionLocalOf { LightPastelPalette }

private val LightColorScheme = lightColorScheme(
    primary = PastelSage,
    onPrimary = Color.White,
    primaryContainer = PastelSageSoft,
    onPrimaryContainer = PastelSageDeep,
    secondary = PastelLavender,
    onSecondary = Color.White,
    secondaryContainer = PastelLavenderSoft,
    onSecondaryContainer = PastelLavenderDeep,
    tertiary = PastelPeach,
    onTertiary = Color.White,
    tertiaryContainer = PastelPeachSoft,
    onTertiaryContainer = PastelPeachDeep,
    background = PastelCreamBg,
    onBackground = PastelInkPrimary,
    surface = PastelPorcelain,
    onSurface = PastelInkPrimary,
    surfaceVariant = PastelLinen,
    onSurfaceVariant = PastelInkSecondary,
    outline = PastelHairline,
    error = PastelCoralAlert,
    errorContainer = PastelCoralSoft
)

private val DarkColorScheme = darkColorScheme(
    primary = SoftDarkSage,
    onPrimary = SoftDarkBg,
    primaryContainer = SoftDarkSageSoft,
    onPrimaryContainer = SoftDarkSage,
    secondary = SoftDarkLavender,
    onSecondary = SoftDarkBg,
    secondaryContainer = SoftDarkLavenderSoft,
    onSecondaryContainer = SoftDarkLavender,
    tertiary = SoftDarkPeach,
    onTertiary = SoftDarkBg,
    tertiaryContainer = SoftDarkPeachSoft,
    onTertiaryContainer = SoftDarkPeach,
    background = SoftDarkBg,
    onBackground = SoftDarkInkPrimary,
    surface = SoftDarkSurface,
    onSurface = SoftDarkInkPrimary,
    surfaceVariant = SoftDarkLinen,
    onSurfaceVariant = SoftDarkInkSecondary,
    outline = SoftDarkHairline,
    error = Color(0xFFE58A8A),
    errorContainer = Color(0xFF3A2323)
)

@Composable
fun LumaNestTheme(
    softDarkMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = if (softDarkMode) SoftDarkPastelPalette else LightPastelPalette
    val colorScheme = if (softDarkMode) DarkColorScheme else LightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !softDarkMode
            controller.isAppearanceLightNavigationBars = !softDarkMode
        }
    }

    CompositionLocalProvider(LocalPastelPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LumaNestTypography,
            content = content
        )
    }
}
