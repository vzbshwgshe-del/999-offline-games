package com.example.data

import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Immutable
import com.example.ui.theme.AcidMint
import com.example.ui.theme.CyberGold
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PlasmaViolet

@Immutable
enum class GameCategory(val displayName: String, val shortName: String, val accent: Color) {
    ARCADE("Arcade", "Arcade", NeonCyan),
    PUZZLE("Puzzle", "Puzzle", PlasmaViolet),
    WORD_QUIZ("Word & Quiz", "Word", AcidMint),
    BOARD_CARD("Board & Card", "Board", CyberGold)
}

@Immutable
data class GameCatalogItem(
    val id: String,
    val title: String,
    val tagline: String,
    val category: GameCategory,
    val howToPlay: String,
    val lowerIsBetter: Boolean = false
)

@Immutable
data class GameWithProgress(
    val item: GameCatalogItem,
    val bestScore: Int = 0,
    val playCount: Int = 0,
    val winCount: Int = 0,
    val isFavorite: Boolean = false,
    val lastPlayedAt: Long = 0L
) {
    val hasScore: Boolean get() = playCount > 0 && bestScore > 0
}
