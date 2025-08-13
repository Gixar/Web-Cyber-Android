package com.webcypher.android.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Vintage Color Scheme
private val VintageDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFD479),           // Amber
    onPrimary = Color(0xFF000000),         // Black
    primaryContainer = Color(0xFFFFD479),   // Amber
    onPrimaryContainer = Color(0xFF000000), // Black
    
    secondary = Color(0xFF90EE90),         // Pale Green
    onSecondary = Color(0xFF000000),       // Black
    secondaryContainer = Color(0xFF90EE90), // Pale Green
    onSecondaryContainer = Color(0xFF000000), // Black
    
    tertiary = Color(0xFFFF6F61),          // Vintage Red/Orange
    onTertiary = Color(0xFF000000),        // Black
    tertiaryContainer = Color(0xFFFF6F61),  // Vintage Red/Orange
    onTertiaryContainer = Color(0xFF000000), // Black
    
    error = Color(0xFFFF6F61),             // Vintage Red/Orange
    onError = Color(0xFF000000),           // Black
    errorContainer = Color(0xFFFF6F61),     // Vintage Red/Orange
    onErrorContainer = Color(0xFF000000),   // Black
    
    background = Color(0xFF1B1B1B),        // Deep Charcoal
    onBackground = Color(0xFFFFD479),      // Amber
    surface = Color(0xFF1B1B1B),           // Deep Charcoal
    onSurface = Color(0xFFFFD479),         // Amber
    
    surfaceVariant = Color(0xFF2A2A2A),    // Dark Gray
    onSurfaceVariant = Color(0xFFCCCCCC),  // Light Gray
    outline = Color(0xFF3A3A3A),           // Subtle Border
    outlineVariant = Color(0xFF3A3A3A),    // Subtle Border
    
    inverseOnSurface = Color(0xFF1B1B1B),  // Deep Charcoal
    inverseSurface = Color(0xFFFFD479),    // Amber
    inversePrimary = Color(0xFF90EE90),    // Pale Green
    
    surfaceTint = Color(0xFFFFD479),       // Amber
    primaryFixed = Color(0xFFFFD479),      // Amber
    onPrimaryFixed = Color(0xFF000000),    // Black
    primaryFixedDim = Color(0xFFFFD479),   // Amber
    onPrimaryFixedVariant = Color(0xFF000000), // Black
    
    secondaryFixed = Color(0xFF90EE90),    // Pale Green
    onSecondaryFixed = Color(0xFF000000),  // Black
    secondaryFixedDim = Color(0xFF90EE90), // Pale Green
    onSecondaryFixedVariant = Color(0xFF000000), // Black
    
    tertiaryFixed = Color(0xFFFF6F61),     // Vintage Red/Orange
    onTertiaryFixed = Color(0xFF000000),   // Black
    tertiaryFixedDim = Color(0xFFFF6F61),  // Vintage Red/Orange
    onTertiaryFixedVariant = Color(0xFF000000), // Black
    
    surfaceDim = Color(0xFF1B1B1B),       // Deep Charcoal
    surfaceBright = Color(0xFF2A2A2A),     // Dark Gray
    surfaceContainerLowest = Color(0xFF1B1B1B), // Deep Charcoal
    surfaceContainerLow = Color(0xFF2A2A2A),     // Dark Gray
    surfaceContainer = Color(0xFF2A2A2A),        // Dark Gray
    surfaceContainerHigh = Color(0xFF2A2A2A),    // Dark Gray
    surfaceContainerHighest = Color(0xFF2A2A2A), // Dark Gray
    
    shadow = Color(0xFF000000),            // Black
    scrim = Color(0xFF000000)              // Black
)

@Composable
fun WebCyberAndroidTheme(
    darkTheme: Boolean = true, // Always use dark theme for vintage look
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> VintageDarkColorScheme
        else -> VintageDarkColorScheme // Fallback to dark theme
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Set the status bar color
            window.statusBarColor = colorScheme.primary.toArgb()
            // Set the navigation bar color
            window.navigationBarColor = colorScheme.background.toArgb()
            // Enable edge-to-edge
            WindowCompat.setDecorFitsSystemWindows(window, false)
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
