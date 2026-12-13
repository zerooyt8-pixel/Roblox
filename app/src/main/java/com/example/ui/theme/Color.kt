package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class RobloxColorPalette(
  val background: Color,
  val sheetBackground: Color,
  val cardDark: Color,
  val surfaceElevated: Color,
  val buttonElevated: Color,
  val border: Color,
  val buttonBorder: Color,
  val divider: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val accentBlue: Color,
  val mutedBlueButton: Color,
  val onlineGreen: Color,
  val stageGray: Color,
)

val DarkRobloxPalette = RobloxColorPalette(
  background = Color(0xFF121215),
  sheetBackground = Color(0xFF191A1F),
  cardDark = Color(0xFF1B1C22),
  surfaceElevated = Color(0xFF282930),
  buttonElevated = Color(0xFF2C2E36),
  border = Color(0xFF2C2E35),
  buttonBorder = Color(0xFF34363E),
  divider = Color(0xFF24262C),
  textPrimary = Color(0xFFF7F7F8),
  textSecondary = Color(0xFFA2A4AE),
  accentBlue = Color(0xFF335FFF),
  mutedBlueButton = Color(0xFF1F3173),
  onlineGreen = Color(0xFF2CC87C),
  stageGray = Color(0xFF474952),
)

val LightRobloxPalette = RobloxColorPalette(
  background = Color(0xFFF4F5F8),
  sheetBackground = Color(0xFFFFFFFF),
  cardDark = Color(0xFFFFFFFF),
  surfaceElevated = Color(0xFFE6E8EE),
  buttonElevated = Color(0xFFE0E3EC),
  border = Color(0xFFD4D7E2),
  buttonBorder = Color(0xFFC4C8D6),
  divider = Color(0xFFE2E4EC),
  textPrimary = Color(0xFF121318),
  textSecondary = Color(0xFF5D6170),
  accentBlue = Color(0xFF335FFF),
  mutedBlueButton = Color(0xFF335FFF),
  onlineGreen = Color(0xFF1AA664),
  stageGray = Color(0xFFB7BAC6),
)

val LocalRobloxColors = staticCompositionLocalOf { DarkRobloxPalette }

val RobloxBackground: Color
  @Composable @ReadOnlyComposable get() = LocalRobloxColors.current.background

val RobloxSheetBackground: Color
  @Composable @ReadOnlyComposable get() = LocalRobloxColors.current.sheetBackground

val RobloxCardDark: Color
  @Composable @ReadOnlyComposable get() = LocalRobloxColors.current.cardDark

val RobloxSurfaceElevated: Color
  @Composable @ReadOnlyComposable get() = LocalRobloxColors.current.surfaceElevated

val RobloxButtonElevated: Color
  @Composable @ReadOnlyComposable get() = LocalRobloxColors.current.buttonElevated

val RobloxBorder: Color
  @Composable @ReadOnlyComposable get() = LocalRobloxColors.current.border

val RobloxButtonBorder: Color
  @Composable @ReadOnlyComposable get() = LocalRobloxColors.current.buttonBorder

val RobloxDivider: Color
  @Composable @ReadOnlyComposable get() = LocalRobloxColors.current.divider

val RobloxTextPrimary: Color
  @Composable @ReadOnlyComposable get() = LocalRobloxColors.current.textPrimary

val RobloxTextSecondary: Color
  @Composable @ReadOnlyComposable get() = LocalRobloxColors.current.textSecondary

val RobloxAccentBlue: Color
  @Composable @ReadOnlyComposable get() = LocalRobloxColors.current.accentBlue

val RobloxMutedBlueButton: Color
  @Composable @ReadOnlyComposable get() = LocalRobloxColors.current.mutedBlueButton

val RobloxOnlineGreen: Color
  @Composable @ReadOnlyComposable get() = LocalRobloxColors.current.onlineGreen

val RobloxStageGray: Color
  @Composable @ReadOnlyComposable get() = LocalRobloxColors.current.stageGray
