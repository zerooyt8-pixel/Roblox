package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private val RobloxDarkColorScheme = darkColorScheme(
  primary = DarkRobloxPalette.accentBlue,
  onPrimary = DarkRobloxPalette.textPrimary,
  background = DarkRobloxPalette.background,
  onBackground = DarkRobloxPalette.textPrimary,
  surface = DarkRobloxPalette.background,
  onSurface = DarkRobloxPalette.textPrimary,
  surfaceVariant = DarkRobloxPalette.surfaceElevated,
  onSurfaceVariant = DarkRobloxPalette.textSecondary,
  outline = DarkRobloxPalette.border,
)

private val RobloxLightColorScheme = lightColorScheme(
  primary = LightRobloxPalette.accentBlue,
  onPrimary = androidx.compose.ui.graphics.Color.White,
  background = LightRobloxPalette.background,
  onBackground = LightRobloxPalette.textPrimary,
  surface = LightRobloxPalette.sheetBackground,
  onSurface = LightRobloxPalette.textPrimary,
  surfaceVariant = LightRobloxPalette.surfaceElevated,
  onSurfaceVariant = LightRobloxPalette.textSecondary,
  outline = LightRobloxPalette.border,
)

@Composable
fun RobloxTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val palette = if (darkTheme) DarkRobloxPalette else LightRobloxPalette
  val colorScheme = if (darkTheme) RobloxDarkColorScheme else RobloxLightColorScheme

  CompositionLocalProvider(LocalRobloxColors provides palette) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      content = content,
    )
  }
}
