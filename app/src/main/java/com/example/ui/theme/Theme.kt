package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = GoldPrimary,
    secondary = GoldSecondary,
    tertiary = GoldAccent,
    background = DarkBg,
    surface = DarkSurface,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onTertiary = Color.Black,
    onBackground = OnDarkBg,
    onSurface = OnDarkBg,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = OnDarkSurface
  )

private val LightColorScheme = DarkColorScheme // Always use our beautiful Dark & Gold interface!

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force dark theme for luxury gold aesthetic
  dynamicColor: Boolean = false, // Disable dynamic colors to preserve gold-and-black identity
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
