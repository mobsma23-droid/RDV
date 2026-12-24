package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
  primary = LagoonPrimaryLight,
  onPrimary = LagoonOnPrimaryLight,
  primaryContainer = LagoonContainerLight,
  onPrimaryContainer = LagoonOnContainerLight,
  secondary = CoralPrimaryLight,
  onSecondary = LagoonOnPrimaryLight,
  secondaryContainer = CoralContainerLight,
  onSecondaryContainer = CoralOnContainerLight,
  tertiary = SunAmberLight,
  onTertiary = LagoonInkLight,
  tertiaryContainer = SunContainerLight,
  onTertiaryContainer = SunOnContainerLight,
  background = LagoonBgLight,
  onBackground = LagoonInkLight,
  surface = LagoonSurfaceLight,
  onSurface = LagoonInkLight,
  surfaceVariant = LagoonSurfaceVariantLight,
  onSurfaceVariant = LagoonMuteLight,
  outline = LagoonLineLight,
  outlineVariant = LagoonLineLight,
  error = CoralPrimaryLight,
  onError = LagoonOnPrimaryLight,
)

private val DarkColorScheme = darkColorScheme(
  primary = LagoonPrimaryDark,
  onPrimary = LagoonOnPrimaryDark,
  primaryContainer = LagoonContainerDark,
  onPrimaryContainer = LagoonOnContainerDark,
  secondary = CoralPrimaryDark,
  onSecondary = LagoonOnPrimaryDark,
  secondaryContainer = CoralContainerDark,
  onSecondaryContainer = CoralOnContainerDark,
  tertiary = SunAmberDark,
  onTertiary = LagoonOnPrimaryDark,
  background = LagoonBgDark,
  onBackground = LagoonInkDark,
  surface = LagoonSurfaceDark,
  onSurface = LagoonInkDark,
  surfaceVariant = LagoonSurfaceVariantDark,
  onSurfaceVariant = LagoonMuteDark,
  outline = LagoonLineDark,
  outlineVariant = LagoonLineDark,
  error = CoralPrimaryDark,
  onError = LagoonOnPrimaryDark,
)

val RendezvousShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(20.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun RendezvousTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = RendezvousTypography,
    shapes = RendezvousShapes,
    content = content,
  )
}
