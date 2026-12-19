package com.klaudjoshkurta.qlabs.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FieldColorScheme = darkColorScheme(
    primary = Gold,
    onPrimary = Ink,
    primaryContainer = InkHigh,
    onPrimaryContainer = Gold,
    secondary = Teal,
    onSecondary = Ink,
    secondaryContainer = InkHigh,
    onSecondaryContainer = Teal,
    tertiary = Ice,
    onTertiary = Ink,
    background = Ink,
    onBackground = Bone,
    surface = InkRaised,
    onSurface = Bone,
    surfaceVariant = InkHigh,
    onSurfaceVariant = Ash,
    surfaceContainerLowest = Ink,
    surfaceContainerLow = InkRaised,
    surfaceContainer = InkRaised,
    surfaceContainerHigh = InkRaised,
    surfaceContainerHighest = InkHigh,
    outline = Ash,
    outlineVariant = Hairline,
    error = Alarm,
    onError = Ink,
    errorContainer = InkHigh,
    onErrorContainer = Alarm
)

private val Square = RoundedCornerShape(2.dp)

private val FieldShapes = Shapes(
    extraSmall = Square,
    small = Square,
    medium = Square,
    large = Square,
    extraLarge = Square
)

@Composable
fun QLabsTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FieldColorScheme,
        typography = FieldTypography,
        shapes = FieldShapes,
        content = content
    )
}
