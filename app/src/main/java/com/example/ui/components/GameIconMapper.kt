package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Abc
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.FilterVintage
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Grid4x4
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Hexagon
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LinearScale
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.ui.graphics.vector.ImageVector

fun gameIconFor(gameId: String): ImageVector = when (gameId) {
    // Arcade
    "snake" -> Icons.Default.Route
    "brick_breaker" -> Icons.Default.ViewModule
    "flappy_neon" -> Icons.Default.Flight
    "space_shooter" -> Icons.Default.RocketLaunch
    "pong_solo" -> Icons.Default.SportsTennis
    "falling_blocks" -> Icons.Default.Apps
    "asteroid_dodge" -> Icons.Default.BlurOn
    "lane_racer" -> Icons.Default.DirectionsCar
    "tower_stacker" -> Icons.Default.Layers
    "bubble_pop" -> Icons.Default.BubbleChart
    "whack_mole" -> Icons.Default.TouchApp
    "color_switch" -> Icons.Default.ColorLens
    "knife_hit" -> Icons.Default.FlashOn

    // Puzzle
    "game_2048" -> Icons.Default.Grid4x4
    "sudoku" -> Icons.Default.GridOn
    "minesweeper" -> Icons.Default.Flag
    "lights_out" -> Icons.Default.Lightbulb
    "sliding_15" -> Icons.Default.Extension
    "memory_match" -> Icons.Default.Memory
    "nonogram" -> Icons.Default.ViewColumn
    "flood_fill" -> Icons.Default.FormatColorFill
    "pipe_connect" -> Icons.Default.BatteryChargingFull
    "simon_says" -> Icons.Default.AutoAwesome
    "sokoban" -> Icons.Default.Inventory2
    "ball_sort" -> Icons.Default.Workspaces
    "match_3" -> Icons.Default.Diamond

    // Word & Quiz
    "word_guess" -> Icons.Default.Spellcheck
    "hangman" -> Icons.Default.Shield
    "word_scramble" -> Icons.Default.Shuffle
    "word_search" -> Icons.Default.Search
    "anagram_blitz" -> Icons.Default.Abc
    "spelling_bee" -> Icons.Default.Hexagon
    "math_sprint" -> Icons.Default.Calculate
    "trivia_challenge" -> Icons.Default.Quiz
    "missing_letter" -> Icons.Default.FilterVintage
    "true_false" -> Icons.Default.CheckCircle
    "sequence_quiz" -> Icons.Default.LinearScale
    "odd_one_out" -> Icons.Default.Psychology

    // Board & Card
    "tic_tac_toe" -> Icons.Default.Close
    "connect_four" -> Icons.Default.Grain
    "reversi" -> Icons.Default.Palette
    "checkers" -> Icons.Default.Star
    "chess" -> Icons.Default.SportsEsports
    "gomoku" -> Icons.Default.RadioButtonCheckedSafe
    "mancala" -> Icons.Default.BubbleChart
    "battleship" -> Icons.Default.Radar
    "blackjack" -> Icons.Default.Style
    "higher_lower" -> Icons.AutoMirrored.Filled.TrendingUp
    "solitaire" -> Icons.Default.Casino
    "nim" -> Icons.AutoMirrored.Filled.CompareArrows
    else -> Icons.Default.SportsEsports
}

private val Icons.Filled.RadioButtonCheckedSafe: ImageVector
    get() = Icons.Default.Air
