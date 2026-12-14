package com.mashbox.game.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Ink = Color(0xFF14161F)
val Paper = Color(0xFFF7F8FC)
val Gold = Color(0xFFFFB400)
val Muted = Color(0xFF7A8294)
val Line = Color(0xFFE3E6EF)

@Composable
fun MashTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Ink, onPrimary = Color.White, background = Paper, surface = Color.White),
        content = content
    )
}
