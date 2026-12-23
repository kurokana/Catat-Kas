package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class CatatKasSemanticColors(
  val income: Color,
  val incomeContainer: Color,
  val onIncomeContainer: Color,
  val expense: Color,
  val expenseContainer: Color,
  val onExpenseContainer: Color,
  val warning: Color,
  val warningContainer: Color,
  val subtleBorder: Color,
  val heroStart: Color,
  val heroEnd: Color,
)

private val LightSemanticColors = CatatKasSemanticColors(
  income = EmeraldPrimary,
  incomeContainer = EmeraldSoft,
  onIncomeContainer = EmeraldDeep,
  expense = RoseExpense,
  expenseContainer = RoseSoft,
  onExpenseContainer = RoseDeep,
  warning = AmberTertiary,
  warningContainer = AmberSoft,
  subtleBorder = OutlineLight,
  heroStart = EmeraldDark,
  heroEnd = TealSecondary,
)

private val DarkSemanticColors = CatatKasSemanticColors(
  income = EmeraldGlow,
  incomeContainer = EmeraldContainerDark,
  onIncomeContainer = EmeraldSoft,
  expense = Color(0xFFFB7185),
  expenseContainer = RoseContainerDark,
  onExpenseContainer = RoseSoft,
  warning = Color(0xFFFBBF24),
  warningContainer = Color(0xFF451A03),
  subtleBorder = OutlineDark,
  heroStart = Color(0xFF065F46),
  heroEnd = Color(0xFF115E59),
)

val LocalSemanticColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
  primary = EmeraldPrimary,
  onPrimary = Color.White,
  primaryContainer = EmeraldSoft,
  onPrimaryContainer = EmeraldDeep,
  secondary = TealSecondary,
  onSecondary = Color.White,
  secondaryContainer = TealSoft,
  onSecondaryContainer = Color(0xFF134E4A),
  tertiary = AmberTertiary,
  onTertiary = Color.White,
  tertiaryContainer = AmberSoft,
  onTertiaryContainer = Color(0xFF78350F),
  background = CanvasLight,
  onBackground = InkPrimaryLight,
  surface = SurfaceLight,
  onSurface = InkPrimaryLight,
  surfaceVariant = SurfaceVariantLight,
  onSurfaceVariant = InkSecondaryLight,
  surfaceContainerLowest = SurfaceLight,
  surfaceContainerLow = SurfaceLight,
  surfaceContainer = SurfaceVariantLight,
  surfaceContainerHigh = SurfaceContainerHighLight,
  outline = OutlineLight,
  outlineVariant = OutlineVariantLight,
  error = RoseExpense,
  onError = Color.White,
  errorContainer = RoseSoft,
  onErrorContainer = RoseDeep,
)

private val DarkColorScheme = darkColorScheme(
  primary = EmeraldGlow,
  onPrimary = Color(0xFF022C22),
  primaryContainer = EmeraldContainerDark,
  onPrimaryContainer = EmeraldSoft,
  secondary = Color(0xFF2DD4BF),
  onSecondary = Color(0xFF042F2E),
  secondaryContainer = Color(0xFF134E4A),
  onSecondaryContainer = TealSoft,
  tertiary = Color(0xFFFBBF24),
  onTertiary = Color(0xFF451A03),
  tertiaryContainer = Color(0xFF78350F),
  onTertiaryContainer = AmberSoft,
  background = CanvasDark,
  onBackground = InkPrimaryDark,
  surface = SurfaceDark,
  onSurface = InkPrimaryDark,
  surfaceVariant = SurfaceVariantDark,
  onSurfaceVariant = InkSecondaryDark,
  surfaceContainerLowest = CanvasDark,
  surfaceContainerLow = SurfaceDark,
  surfaceContainer = SurfaceVariantDark,
  surfaceContainerHigh = SurfaceContainerHighDark,
  outline = OutlineDark,
  outlineVariant = OutlineDark,
  error = Color(0xFFFB7185),
  onError = Color(0xFF4C0519),
  errorContainer = RoseContainerDark,
  onErrorContainer = RoseSoft,
)

private val CatatKasShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CatatKasTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

  CompositionLocalProvider(LocalSemanticColors provides semanticColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = CatatKasTypography,
      shapes = CatatKasShapes,
      content = content,
    )
  }
}
