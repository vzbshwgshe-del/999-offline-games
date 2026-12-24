package com.example.games

import androidx.compose.runtime.Composable
import com.example.audio.ArcadeFeedback

/**
 * Uniform contract passed into every single one of the 50 offline games.
 */
data class GameSessionCallbacks(
    val feedback: ArcadeFeedback,
    val onScoreUpdate: (Int) -> Unit,
    val onStatusUpdate: (String) -> Unit,
    val onGameOver: (finalScore: Int, won: Boolean, summary: String) -> Unit
)

@Composable
fun DPadControl(
    onUp: () -> Unit,
    onDown: () -> Unit,
    onLeft: () -> Unit,
    onRight: () -> Unit,
    accentColor: androidx.compose.ui.graphics.Color = com.example.ui.theme.NeonCyan
) {
    com.example.ui.components.NeonDPad(
        onUp = onUp,
        onDown = onDown,
        onLeft = onLeft,
        onRight = onRight,
        accent = accentColor
    )
}
