package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ArcadeUiState
import com.example.R
import com.example.data.GameCatalog
import com.example.data.GameCategory
import com.example.data.GameWithProgress
import com.example.ui.components.NeonActionButton
import com.example.ui.components.NeonPill
import com.example.ui.components.gameIconFor
import com.example.ui.theme.AcidMint
import com.example.ui.theme.CyberGold
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NightIndigo
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextOnNeon
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.LocalGraphicsQuality
import com.example.data.GraphicsQuality

@Composable
fun HubScreen(
    state: ArcadeUiState,
    columns: Int,
    onSelectCategory: (GameCategory?) -> Unit,
    onSearchChange: (String) -> Unit,
    onLaunchGame: (String) -> Unit,
    onLaunchRandom: () -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Brand + Offline Badge
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.hub_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = stringResource(R.string.hub_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Text(
                        text = stringResource(R.string.no_internet_required),
                        style = MaterialTheme.typography.labelSmall,
                        color = AcidMint
                    )
                }
                NeonPill(
                    text = stringResource(R.string.offline_ready),
                    accent = AcidMint,
                    icon = Icons.Default.AirplanemodeActive
                )
            }
        }

        // Hero Banner
        item(span = { GridItemSpan(maxLineSpan) }) {
            val featured = state.continueGame
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(156.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, NeonCyan.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_arcade_hero_1798005034765),
                    contentDescription = "Dark neon arcade hero banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    ObsidianBg.copy(alpha = 0.94f),
                                    ObsidianBg.copy(alpha = 0.70f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(
                                if (state.recentGames.isNotEmpty()) R.string.continue_playing else R.string.pocket_arcade
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan
                        )
                        Text(
                            text = featured?.item?.title ?: stringResource(R.string.classics_50),
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.no_wifi_needed),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NeonActionButton(
                            text = stringResource(R.string.play_now),
                            icon = Icons.Default.PlayArrow,
                            accent = NeonCyan,
                            onClick = { featured?.let { onLaunchGame(it.item.id) } },
                            modifier = Modifier.height(42.dp).testTag("hero_play_button")
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ElevatedSlate.copy(alpha = 0.9f),
                            modifier = Modifier
                                .height(42.dp)
                                .border(1.dp, CyberGold.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                                .clickable { onLaunchRandom() }
                                .testTag("hero_random_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Default.Casino, contentDescription = "Random game", tint = CyberGold, modifier = Modifier.size(18.dp))
                                Text(stringResource(R.string.surprise), style = MaterialTheme.typography.titleSmall, color = CyberGold)
                            }
                        }
                    }
                }
            }
        }

        // Instant Search Bar
        item(span = { GridItemSpan(maxLineSpan) }) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                singleLine = true,
                placeholder = { Text(stringResource(R.string.search_games), color = TextSecondary) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = NeonCyan) },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.clear_search), tint = TextSecondary)
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = GlassBorder,
                    focusedContainerColor = NightIndigo,
                    unfocusedContainerColor = NightIndigo,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = NeonCyan
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hub_search_input")
            )
        }

        // Category Filter Chips
        item(span = { GridItemSpan(maxLineSpan) }) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    CategoryChip(
                        label = stringResource(R.string.filter_all, GameCatalog.allGames.size),
                        selected = state.selectedCategory == null,
                        accent = NeonCyan,
                        tag = "filter_all",
                        onClick = { onSelectCategory(null) }
                    )
                }
                items(GameCategory.entries) { cat ->
                    CategoryChip(
                        label = "${stringResource(categoryLabelResource(cat))} (${GameCatalog.countByCategory(cat)})",
                        selected = state.selectedCategory == cat,
                        accent = cat.accent,
                        tag = "filter_${cat.name.lowercase()}",
                        onClick = { onSelectCategory(cat) }
                    )
                }
            }
        }

        // Empty State
        if (state.filteredGames.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.SearchOff, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(48.dp))
                    Text(
                        stringResource(R.string.no_games_match, state.searchQuery),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    NeonActionButton(
                        text = stringResource(R.string.reset_filters),
                        onClick = {
                            onSearchChange("")
                            onSelectCategory(null)
                        },
                        accent = NeonCyan
                    )
                }
            }
        } else {
            items(state.filteredGames, key = { it.item.id }) { game ->
                NeonGameCard(
                    game = game,
                    onClick = { onLaunchGame(game.item.id) },
                    onToggleFavorite = { onToggleFavorite(game.item.id) }
                )
            }
        }

        if (state.searchQuery.isBlank() && state.selectedCategory == null) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "more_games_coming_soon") {
                MoreGamesComingSoonCard()
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun MoreGamesComingSoonCard() {
    androidx.compose.material3.Surface(
        shape = RoundedCornerShape(18.dp),
        color = NightIndigo,
        border = androidx.compose.foundation.BorderStroke(1.dp, NeonMagenta.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth().testTag("more_games_coming_soon")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(NeonMagenta.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.RocketLaunch,
                    contentDescription = null,
                    tint = NeonMagenta,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(R.string.more_games_coming_soon),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    stringResource(R.string.more_games_coming_soon_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    selected: Boolean,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = if (selected) accent else NightIndigo,
        modifier = Modifier
            .height(40.dp)
            .border(1.dp, if (selected) accent else GlassBorder, CircleShape)
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) TextOnNeon else TextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun NeonGameCard(
    game: GameWithProgress,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val accent = game.item.category.accent
    val graphicsQuality = LocalGraphicsQuality.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = NightIndigo,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accent.copy(alpha = if (game.isFavorite) 0.72f else 0.30f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("game_card_${game.item.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (graphicsQuality == GraphicsQuality.LOW) {
                        Modifier
                    } else {
                        Modifier.background(
                            Brush.verticalGradient(
                                listOf(
                                    accent.copy(alpha = if (graphicsQuality == GraphicsQuality.HIGH) 0.16f else 0.09f),
                                    Color.Transparent
                                )
                            )
                        )
                    }
                )
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.16f))
                        .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = gameIconFor(game.item.id),
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("fav_btn_${game.item.id}")
                ) {
                    Icon(
                        imageVector = if (game.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (game.isFavorite) "Remove from favorites" else "Add to favorites",
                        tint = if (game.isFavorite) NeonMagenta else TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = game.item.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = game.item.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(categoryLabelResource(game.item.category)).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
                if (game.bestScore > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = CyberGold, modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = game.bestScore.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberGold
                        )
                    }

                }
            }
        }
    }
}

private fun categoryLabelResource(category: GameCategory): Int = when (category) {
    GameCategory.ARCADE -> R.string.category_arcade
    GameCategory.PUZZLE -> R.string.category_puzzle
    GameCategory.WORD_QUIZ -> R.string.category_word
    GameCategory.BOARD_CARD -> R.string.category_board
}
