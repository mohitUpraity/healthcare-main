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

private val WelldoneLightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = PrimaryLight,
    onPrimaryContainer = PrimaryBlue,
    secondary = PrimaryMidBlue,
    onSecondary = Color.White,
    background = AppBackground,
    onBackground = TextDark,
    surface = CardColor,
    onSurface = TextDark,
    surfaceVariant = BorderLight,
    onSurfaceVariant = TextMid,
    outline = BorderColor,
    error = RedAccent,
    onError = Color.White,
    errorContainer = RedLight,
    onErrorContainer = RedAccent
)

private val WelldoneDarkColorScheme = darkColorScheme(
    primary = PrimaryMidBlue,
    onPrimary = Color.White,
    primaryContainer = PrimaryBlue,
    onPrimaryContainer = Color.White,
    secondary = PrimaryLight,
    onSecondary = TextDark,
    background = TextDark,
    onBackground = Color.White,
    surface = Color(0xFF1E293B),
    onSurface = Color.White,
    outline = TextMid,
    error = RedAccent,
    onError = Color.White
)

@Composable
fun WelldoneHealthTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Disable dynamic colors to ensure the strict brand color tokens are used 100% of the time,
    // in accordance with the design specification guidelines!
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> WelldoneDarkColorScheme
        else -> WelldoneLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
