package com.faridmax.streambert.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Palette taken from the desktop app (dark background, "Streambert red", gold ratings). */
object SB {
    val Bg = Color(0xFF0A0A0A)
    val Surface = Color(0xFF111111)
    val Surface2 = Color(0xFF1A1A1A)
    val Surface3 = Color(0xFF222222)
    val Border = Color(0xFF2A2A2A)
    val Red = Color(0xFFE50914)
    val RedDim = Color(0x26E50914)
    val Gold = Color(0xFFC8A84B)
    val Text = Color(0xFFF0F0F0)
    val Text2 = Color(0xFFC0C0C0)
    val Text3 = Color(0xFF909090)
}

@Composable
fun StreambertTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = SB.Red,
            onPrimary = Color.White,
            primaryContainer = SB.Red,
            onPrimaryContainer = Color.White,
            secondary = SB.Gold,
            onSecondary = Color.Black,
            secondaryContainer = SB.Surface3,
            onSecondaryContainer = SB.Text,
            background = SB.Bg,
            onBackground = SB.Text,
            surface = SB.Surface,
            onSurface = SB.Text,
            surfaceVariant = SB.Surface2,
            onSurfaceVariant = SB.Text2,
            surfaceContainerLowest = SB.Bg,
            surfaceContainerLow = SB.Surface,
            surfaceContainer = SB.Surface,
            surfaceContainerHigh = SB.Surface2,
            surfaceContainerHighest = SB.Surface3,
            outline = SB.Border,
            outlineVariant = SB.Border,
        ),
        content = content,
    )
}
