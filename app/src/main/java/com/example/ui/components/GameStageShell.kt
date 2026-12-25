package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.ArcadeFeedback
import com.example.data.GameWithProgress
import com.example.games.GameRouter
import com.example.games.GameSessionCallbacks
import com.example.ui.theme.AcidMint
import com.example.ui.theme.CyberGold
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NightIndigo
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.LocalGraphicsQuality
import com.example.data.GraphicsQuality

private data class GameEndResult(
    val score: Int,
    val won: Boolean,
    val summary: String,
    val isNewBest: Boolean
)

@Composable
fun GameStageShell(
    game: GameWithProgress,
    soundEnabled: Boolean,
    feedback: ArcadeFeedback,
    onToggleSound: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRecordResult: (score: Int, won: Boolean) -> Boolean,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val accent = game.item.category.accent
    val graphicsQuality = LocalGraphicsQuality.current
    var sessionSeed by remember(game.item.id) { mutableIntStateOf(0) }
    var currentScore by remember(game.item.id, sessionSeed) { mutableIntStateOf(0) }
    var statusText by remember(game.item.id, sessionSeed) { mutableStateOf("") }
    var endResult by remember(game.item.id, sessionSeed) { mutableStateOf<GameEndResult?>(null) }
    var showHelp by remember { mutableStateOf(false) }

    val callbacks = remember(game.item.id, sessionSeed, feedback) {
        GameSessionCallbacks(
            feedback = feedback,
            onScoreUpdate = { currentScore = it },
            onStatusUpdate = { statusText = it },
            onGameOver = { finalScore, won, summary ->
                if (endResult == null) {
                    val isNewBest = onRecordResult(finalScore, won)
                    endResult = GameEndResult(finalScore, won, summary, isNewBest)
                    if (isNewBest && finalScore > 0) feedback.newBest()
                    else if (won) feedback.win()
                    else feedback.gameOver()
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (graphicsQuality == GraphicsQuality.LOW) {
                    Modifier.background(ObsidianBg)
                } else {
                    Modifier.background(
                        Brush.verticalGradient(
                            colors = listOf(ObsidianBg, NightIndigo.copy(alpha = 0.72f), ObsidianBg)
                        )
                    )
                }
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.Center)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            // Top Minimal Arcade HUD Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        feedback.tap()
                        onBack()
                    },
                    modifier = Modifier.testTag("game_back_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to arcade hub",
                        tint = TextPrimary
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = game.item.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (statusText.isNotEmpty()) statusText else game.item.category.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = {
                        feedback.tap()
                        showHelp = true
                    },
                    modifier = Modifier.testTag("game_help_button")
                ) {
                    Icon(Icons.Default.Info, contentDescription = "How to play", tint = TextSecondary)
                }

                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier.testTag("game_sound_toggle")
                ) {
                    Icon(
                        imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = if (soundEnabled) "Mute sound" else "Unmute sound",
                        tint = if (soundEnabled) accent else TextSecondary
                    )
                }

                IconButton(
                    onClick = {
                        feedback.tap()
                        sessionSeed++
                    },
                    modifier = Modifier.testTag("game_restart_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Restart game", tint = TextPrimary)
                }
            }

            // Live Score / Best Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(NightIndigo)
                        .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("SCORE", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(
                            text = currentScore.toString(),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = accent
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(NightIndigo)
                        .border(1.dp, CyberGold.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("BEST", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(
                            text = game.bestScore.toString(),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CyberGold
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Play Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(ObsidianBg.copy(alpha = 0.7f))
                    .border(1.dp, GlassBorder.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                    .padding(6.dp)
            ) {
                key(game.item.id, sessionSeed) {
                    GameRouter(
                        gameId = game.item.id,
                        callbacks = callbacks
                    )
                }
            }
        }

        // Sleek Game Over / Victory Overlay
        AnimatedVisibility(
            visible = endResult != null,
            enter = if (graphicsQuality == GraphicsQuality.LOW) EnterTransition.None else fadeIn() + scaleIn(initialScale = 0.9f),
            exit = if (graphicsQuality == GraphicsQuality.LOW) ExitTransition.None else fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            val result = endResult
            if (result != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianBg.copy(alpha = 0.80f))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    NeonPanel(
                        accent = if (result.won) AcidMint else accent,
                        borderAlpha = 0.85f,
                        cornerRadius = 24.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 360.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = if (result.isNewBest) CyberGold else if (result.won) AcidMint else accent,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = when {
                                    result.isNewBest && result.score > 0 -> "NEW BEST!"
                                    result.won -> "VICTORY!"
                                    else -> "GAME OVER"
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (result.isNewBest && result.score > 0) CyberGold else if (result.won) AcidMint else TextPrimary
                            )
                            if (result.summary.isNotEmpty()) {
                                Text(
                                    text = result.summary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(ElevatedSlate)
                                    .padding(horizontal = 20.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("SCORE", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    Text(
                                        result.score.toString(),
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = accent
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("BEST", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    Text(
                                        maxOf(game.bestScore, result.score).toString(),
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = CyberGold
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            NeonActionButton(
                                text = "Play Again",
                                icon = Icons.Default.Replay,
                                accent = accent,
                                onClick = {
                                    feedback.tap()
                                    sessionSeed++
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("play_again_button")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        feedback.tap()
                                        onToggleFavorite()
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("result_favorite_button"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(
                                        if (game.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "Favorite",
                                        tint = if (game.isFavorite) NeonMagenta else TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        if (game.isFavorite) "Saved" else "Save",
                                        color = TextPrimary
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        feedback.tap()
                                        onBack()
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("result_hub_button"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("Hub", color = TextPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showHelp) {
            AlertDialog(
                onDismissRequest = { showHelp = false },
                containerColor = NightIndigo,
                title = { Text(game.item.title, color = TextPrimary) },
                text = { Text(game.item.howToPlay, color = TextSecondary) },
                confirmButton = {
                    TextButton(onClick = { showHelp = false }) {
                        Text("Got it", color = accent)
                    }
                }
            )
        }
    }
}
