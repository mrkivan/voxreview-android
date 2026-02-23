package com.tnm.voxreview.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.tnm.voxreview.domain.model.AppTheme
import com.tnm.voxreview.presentation.LocalAppTheme
import com.tnm.voxreview.utils.isDarkMode

private val DarkColorScheme = darkColorScheme(
    primary = Color.White,          // Soft blue accent (Android-like)
    onPrimary = Color.Black,

    secondary = Color(0xFF81C995),        // Soft green (used sparingly)
    onSecondary = Color.Black,

    tertiary = Color(0xFFF28B82),
    onTertiary = Color.Black,

    background = Color(0xFF121212),       // Android settings background
    onBackground = Color(0xFFE6E1E5),

    surface = Color(0xFF1E1E1E),           // Cards / sheets
    onSurface = Color(0xFFE6E1E5),

    surfaceVariant = Color(0xFF2C2C2C),    // Elevated cards
    onSurfaceVariant = Color(0xFFCAC4D0),

    outline = Color(0xFF444444),
    outlineVariant = Color(0xFF3A3A3A),

    error = Color(0xFFF2B8B5),
    onError = Color.Black,
    secondaryContainer = Color(0xFF4A4458),
    onSecondaryContainer = Color(0xFFE8DEF8)
)
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1A73E8),           // Google blue
    onPrimary = Color.White,

    secondary = Color(0xFF1E8E3E),
    onSecondary = Color.White,

    tertiary = Color(0xFFD93025),
    onTertiary = Color.White,

    background = Color(0xFFF8F9FA),        // Android settings light bg
    onBackground = Color(0xFF1F1F1F),

    surface = Color.White,
    onSurface = Color(0xFF1F1F1F),

    surfaceVariant = Color(0xFFE7E7E7),
    onSurfaceVariant = Color(0xFF444746),

    outline = Color(0xFF747775),
    outlineVariant = Color(0xFFC4C7C5),

    error = Color(0xFFB3261E),
    onError = Color.White,
    secondaryContainer = Color(0xFF747775),
    onSecondaryContainer = Color(0xFF1D192B)
)

@Composable
fun VoxReviewTheme(
    appTheme: AppTheme,
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val isDarkMode = appTheme.isDarkMode()
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (isDarkMode) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        isDarkMode -> DarkColorScheme
        else -> LightColorScheme
    }
    CompositionLocalProvider(
        LocalAppTheme provides appTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}