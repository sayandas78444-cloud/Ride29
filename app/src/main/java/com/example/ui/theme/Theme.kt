package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val RideColorScheme = darkColorScheme(
  primary = RideRedPrimary,
  onPrimary = TextPureWhite,
  primaryContainer = RideRedDark,
  onPrimaryContainer = TextLightGray,
  secondary = RideRedLight,
  onSecondary = TextPureWhite,
  background = BackgroundPureBlack,
  onBackground = TextPureWhite,
  surface = SurfaceDarkBlack,
  onSurface = TextPureWhite,
  surfaceVariant = SurfaceCardBlack,
  onSurfaceVariant = TextLightGray,
  outline = SurfaceBorderRed
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force dark theme for Ride29 premium aesthetic
  dynamicColor: Boolean = false, // Disable dynamic colors to keep premium branding lock
  content: @Composable () -> Unit,
) {
  val colorScheme = RideColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
