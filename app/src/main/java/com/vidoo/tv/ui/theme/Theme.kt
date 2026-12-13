package com.vidoo.tv.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer

private val VidooDarkColorScheme = darkColorScheme(
    primary = VidooOrange,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0A2A4A),
    onPrimaryContainer = VidooOrangeVariant,
    secondary = VidooOrangeVariant,
    onSecondary = Color.Black,
    secondaryContainer = VidooSurfaceVariant,
    onSecondaryContainer = VidooTextPrimary,
    tertiary = VidooGreen,
    onTertiary = Color.Black,
    background = VidooBlack,
    onBackground = VidooTextPrimary,
    surface = VidooDarkCharcoal,
    onSurface = VidooTextPrimary,
    surfaceVariant = VidooSurface,
    onSurfaceVariant = VidooTextSecondary,
    outline = VidooBorder,
    outlineVariant = Color(0x14FFFFFF),
    error = VidooRed,
    onError = Color.White
)

/**
 * Shared SwiftUI-like fluid spring animation presets optimized for 60fps+ GPU transforms.
 */
object VidooMotion {
    fun <T> liquidSpring() = spring<T>(
        dampingRatio = 0.68f,
        stiffness = 340f
    )

    fun <T> snappySpring() = spring<T>(
        dampingRatio = 0.78f,
        stiffness = Spring.StiffnessMedium
    )
}

/**
 * Adds a fluid, iOS-style rubbery press scale animation running strictly on GPU graphicsLayer
 * without interfering with clickable gesture handling.
 */
fun Modifier.iosPressScale(
    isPressed: Boolean,
    pressedScale: Float = 0.965f
): Modifier = composed {
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = VidooMotion.liquidSpring(),
        label = "ios_press_scale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = VidooDarkColorScheme,
        typography = Typography,
    ) {
        CompositionLocalProvider(
            LocalTextStyle provides MaterialTheme.typography.bodyLarge.copy(fontFamily = NotoSansArabic),
            content = content
        )
    }
}
