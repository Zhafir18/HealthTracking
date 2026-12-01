package com.zhafir.gerak.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Bg = Color(0xFF0B0F14)
val NavBar = Color(0xFF101720)
val Panel = Color(0xFF141B24)
val PanelHigh = Color(0xFF1F2A36)
val Outline = Color(0xFF2A3646)
val Accent = Color(0xFF39FF88)
val AccentDim = Color(0xFF2A7D52)
val OnAccent = Color(0xFF06210F)
val TextMain = Color(0xFFF2F6FA)
val TextSoft = Color(0xFFC5D0DC)
val Muted = Color(0xFF8FA0B3)

private val GerakColors = darkColorScheme(
    primary = Accent,
    onPrimary = OnAccent,
    background = Bg,
    onBackground = TextMain,
    surface = Bg,
    onSurface = TextMain,
    surfaceVariant = Panel,
    onSurfaceVariant = Muted,
    secondaryContainer = PanelHigh,
    onSecondaryContainer = TextMain,
    outline = Outline
)

@Composable
fun GerakTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GerakColors,
        typography = Typography(),
        content = content
    )
}
