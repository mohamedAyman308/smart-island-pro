package com.example.ui.theme

import android.content.Context
import android.content.res.Configuration
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.AppThemeMode
import java.util.Locale

val LocalIsDarkTheme = compositionLocalOf { true }

private val SmartIslandDarkColorScheme = darkColorScheme(
    primary = AuroraCyan,
    onPrimary = IslandPureBlack,
    primaryContainer = ObsidianSurfaceHighlight,
    onPrimaryContainer = TextPrimary,
    secondary = EmeraldPulse,
    onSecondary = IslandPureBlack,
    secondaryContainer = ObsidianSurfaceElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = ElectricViolet,
    onTertiary = IslandPureBlack,
    background = ObsidianBackground,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = HairlineBorder,
    outlineVariant = HairlineBorder,
    error = LiveCoral,
    onError = IslandPureBlack,
)

private val SmartIslandLightColorScheme = lightColorScheme(
    primary = DeepSkyBlue,
    onPrimary = PearlSurface,
    primaryContainer = PearlSurfaceHighlight,
    onPrimaryContainer = LightTextPrimary,
    secondary = EmeraldPulse,
    onSecondary = PearlSurface,
    secondaryContainer = PearlSurfaceElevated,
    onSecondaryContainer = LightTextPrimary,
    tertiary = ControlIndigo,
    onTertiary = PearlSurface,
    background = PearlBackground,
    onBackground = LightTextPrimary,
    surface = PearlSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = PearlSurfaceElevated,
    onSurfaceVariant = LightTextSecondary,
    outline = PearlBorder,
    outlineVariant = PearlBorder,
    error = LiveCoral,
    onError = PearlSurface,
)

private val SmartIslandShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

fun Context.withLocale(languageCode: String): Context {
    val locale = Locale.forLanguageTag(languageCode)
    val config = Configuration(resources.configuration)
    config.setLocale(locale)
    config.setLayoutDirection(locale)
    return createConfigurationContext(config)
}

@Composable
fun SmartIslandTheme(
    languageCode: String = "en",
    themeMode: AppThemeMode = AppThemeMode.DARK,
    content: @Composable () -> Unit,
) {
    val isDark = themeMode == AppThemeMode.DARK
    val isArabic = languageCode == "ar"
    val baseContext = LocalContext.current
    val localizedContext = remember(baseContext, languageCode) {
        baseContext.withLocale(if (isArabic) "ar" else "en")
    }
    val typography = remember(isArabic) { buildAppTypography(isArabic = isArabic) }
    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    val colorScheme = if (isDark) SmartIslandDarkColorScheme else SmartIslandLightColorScheme

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalLayoutDirection provides layoutDirection,
        LocalIsDarkTheme provides isDark,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = SmartIslandShapes,
            content = content,
        )
    }
}
