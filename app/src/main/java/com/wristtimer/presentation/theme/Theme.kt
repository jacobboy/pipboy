package com.wristtimer.presentation.theme

import androidx.compose.runtime.Composable
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Colors

private val PipBoyColors = Colors(
    primary = Primary,
    primaryVariant = PrimaryVariant,
    secondary = Secondary,
    background = Background,
    surface = Surface,
    onPrimary = OnPrimary,
    onBackground = OnBackground,
    onSurface = OnSurface,
    onSecondary = OnPrimary
)

@Composable
fun PipBoyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colors = PipBoyColors,
        content = content
    )
}
