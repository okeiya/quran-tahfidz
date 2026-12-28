package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val MurattalLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldOnContainer,
    secondary = EmeraldSecondary,
    onSecondary = EmeraldOnSecondary,
    secondaryContainer = EmeraldSecondaryContainer,
    onSecondaryContainer = EmeraldOnSecondaryContainer,
    tertiary = WarmGoldTertiary,
    onTertiary = WarmGoldOnTertiary,
    tertiaryContainer = WarmGoldContainer,
    onTertiaryContainer = WarmGoldOnContainer,
    background = PureWhiteBackground,
    onBackground = InkOnBackground,
    surface = PureWhiteBackground,
    onSurface = InkOnBackground,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = MutedInk,
    surfaceContainerLowest = SurfaceCardLowest,
    surfaceContainerLow = SurfaceCard,
    surfaceContainer = SurfaceCard,
    surfaceContainerHigh = SurfaceCardHigh,
    surfaceContainerHighest = HairlineVariant,
    outline = HairlineOutline,
    outlineVariant = HairlineVariant,
    error = StatusError,
    onError = EmeraldOnPrimary,
    errorContainer = StatusErrorContainer,
    onErrorContainer = StatusError
)

val MurattalShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MurattalTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = true
            insetsController.isAppearanceLightNavigationBars = true
        }
    }

    MaterialTheme(
        colorScheme = MurattalLightColorScheme,
        typography = MurattalTypography,
        shapes = MurattalShapes,
        content = content
    )
}
