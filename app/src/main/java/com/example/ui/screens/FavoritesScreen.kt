package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.example.ArcadeUiState
import com.example.R
import com.example.data.GameWithProgress
import com.example.ui.components.NeonPanel
import com.example.ui.components.gameIconFor
import com.example.ui.theme.AcidMint
import com.example.ui.theme.CyberGold
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun FavoritesScreen(
    state: ArcadeUiState,
    onLaunchGame: (String) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.your_library), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text(stringResource(R.string.library_subtitle), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }

        // Local Stats Banner
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("${state.playedCount}/50", stringResource(R.string.tried), NeonCyan, Modifier.weight(1f))
                StatCard("${state.favoriteGames.size}", stringResource(R.string.saved), NeonMagenta, Modifier.weight(1f))
                StatCard("${state.totalPlays}", stringResource(R.string.plays), CyberGold, Modifier.weight(1f))
            }
        }

        // Recently Played
        if (state.recentGames.isNotEmpty()) {
            item {
                SectionHeader(stringResource(R.string.recently_played), Icons.Default.History, NeonCyan)
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.recentGames, key = { "rec_${it.item.id}" }) { game ->
                        val accent = game.item.category.accent
                        NeonPanel(
                            accent = accent,
                            modifier = Modifier
                                .width(156.dp)
                                .clickable { onLaunchGame(game.item.id) }
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(gameIconFor(game.item.id), contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
                                Text(game.item.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    if (game.bestScore > 0) stringResource(R.string.best_score, game.bestScore)
                                    else stringResource(R.string.played),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (game.bestScore > 0) CyberGold else TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Favorites List
        item {
            SectionHeader(stringResource(R.string.favorites), Icons.Default.FavoriteBorder, NeonMagenta)
        }
        if (state.favoriteGames.isEmpty()) {
            item {
                NeonPanel(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.FavoriteBorder, contentDescription = null, tint = NeonMagenta, modifier = Modifier.size(34.dp))
                        Text(stringResource(R.string.no_favorites), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(stringResource(R.string.favorite_instructions), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        } else {
            items(
                items = state.favoriteGames.chunked(2),
                key = { pair -> pair.joinToString(separator = "_") { it.item.id } }
            ) { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { game ->
                        Box(modifier = Modifier.weight(1f)) {
                            NeonGameCard(
                                game = game,
                                onClick = { onLaunchGame(game.item.id) },
                                onToggleFavorite = { onToggleFavorite(game.item.id) }
                            )
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        // Local Personal Best Leaderboard
        item {
            SectionHeader(stringResource(R.string.top_high_scores), Icons.Default.EmojiEvents, CyberGold)
        }
        if (state.topScoreGames.isEmpty()) {
            item {
                NeonPanel(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        stringResource(R.string.score_instructions),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(state.topScoreGames, key = { "top_${it.item.id}" }) { game ->
                ScoreRow(game = game, onClick = { onLaunchGame(game.item.id) })
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun StatCard(value: String, label: String, accent: Color, modifier: Modifier = Modifier) {
    NeonPanel(accent = accent, borderAlpha = 0.4f, modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = accent)
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
    }
}

@Composable
private fun SectionHeader(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, accent: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
    }
}

@Composable
private fun ScoreRow(game: GameWithProgress, onClick: () -> Unit) {
    val accent = game.item.category.accent
    NeonPanel(
        accent = accent,
        borderAlpha = 0.3f,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp))
                        .background(ElevatedSlate).border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(gameIconFor(game.item.id), contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                }
                Column {
                    Text(game.item.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(
                        stringResource(R.string.play_stats, game.playCount, game.winCount),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            Text(
                text = game.bestScore.toString(),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = if (game.item.lowerIsBetter) AcidMint else CyberGold
            )
        }
    }
}
