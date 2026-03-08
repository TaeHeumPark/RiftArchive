package com.taeheum.riftarchive.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val RiftColors = darkColorScheme(
    primary = HextechGold,
    onPrimary = DeepNavy,
    secondary = VictoryBlue,
    background = DeepNavy,
    surface = NavySurface,
    onBackground = GoldLight,
    onSurface = GoldLight,
    error = DefeatRed,
)

@Composable
fun RiftArchiveTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = RiftColors, content = content)
}
