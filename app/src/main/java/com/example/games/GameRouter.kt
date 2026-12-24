package com.example.games

import androidx.compose.runtime.Composable
import com.example.games.arcade.AsteroidDodgeGame
import com.example.games.arcade.BrickBreakerGame
import com.example.games.arcade.BubblePopGame
import com.example.games.arcade.ColorSwitchGame
import com.example.games.arcade.FallingBlocksGame
import com.example.games.arcade.FlappyNeonGame
import com.example.games.arcade.KnifeHitGame
import com.example.games.arcade.LaneRacerGame
import com.example.games.arcade.PongSoloGame
import com.example.games.arcade.SnakeGame
import com.example.games.arcade.SpaceShooterGame
import com.example.games.arcade.TowerStackerGame
import com.example.games.arcade.WhackMoleGame
import com.example.games.boardcard.BattleshipGame
import com.example.games.boardcard.BlackjackGame
import com.example.games.boardcard.CheckersGame
import com.example.games.boardcard.ChessGame
import com.example.games.boardcard.ConnectFourGame
import com.example.games.boardcard.GomokuGame
import com.example.games.boardcard.HigherLowerGame
import com.example.games.boardcard.MancalaGame
import com.example.games.boardcard.NimGame
import com.example.games.boardcard.ReversiGame
import com.example.games.boardcard.SolitaireGame
import com.example.games.boardcard.TicTacToeGame
import com.example.games.puzzle.BallSortGame
import com.example.games.puzzle.FloodFillGame
import com.example.games.puzzle.Game2048
import com.example.games.puzzle.LightsOutGame
import com.example.games.puzzle.Match3GemsGame
import com.example.games.puzzle.MemoryMatchGame
import com.example.games.puzzle.MinesweeperGame
import com.example.games.puzzle.NonogramGame
import com.example.games.puzzle.PipeConnectGame
import com.example.games.puzzle.SimonSaysGame
import com.example.games.puzzle.Sliding15Game
import com.example.games.puzzle.SokobanGame
import com.example.games.puzzle.SudokuGame
import com.example.games.wordquiz.AnagramBlitzGame
import com.example.games.wordquiz.HangmanGame
import com.example.games.wordquiz.MathSprintGame
import com.example.games.wordquiz.MissingLetterGame
import com.example.games.wordquiz.OddOneOutGame
import com.example.games.wordquiz.SequenceQuizGame
import com.example.games.wordquiz.SpellingBeeGame
import com.example.games.wordquiz.TriviaChallengeGame
import com.example.games.wordquiz.TrueFalseGame
import com.example.games.wordquiz.WordGuessGame
import com.example.games.wordquiz.WordScrambleGame
import com.example.games.wordquiz.WordSearchGame

/**
 * Routes every single one of the 50 catalog game IDs to its dedicated playable engine.
 */
@Composable
fun GameRouter(gameId: String, callbacks: GameSessionCallbacks) {
    when (gameId) {
        // Arcade (13)
        "snake" -> SnakeGame(callbacks)
        "brick_breaker" -> BrickBreakerGame(callbacks)
        "flappy_neon" -> FlappyNeonGame(callbacks)
        "space_shooter" -> SpaceShooterGame(callbacks)
        "pong_solo" -> PongSoloGame(callbacks)
        "falling_blocks" -> FallingBlocksGame(callbacks)
        "asteroid_dodge" -> AsteroidDodgeGame(callbacks)
        "lane_racer" -> LaneRacerGame(callbacks)
        "tower_stacker" -> TowerStackerGame(callbacks)
        "bubble_pop" -> BubblePopGame(callbacks)
        "whack_mole" -> WhackMoleGame(callbacks)
        "color_switch" -> ColorSwitchGame(callbacks)
        "knife_hit" -> KnifeHitGame(callbacks)

        // Puzzle (13)
        "game_2048" -> Game2048(callbacks)
        "sudoku" -> SudokuGame(callbacks)
        "minesweeper" -> MinesweeperGame(callbacks)
        "lights_out" -> LightsOutGame(callbacks)
        "sliding_15" -> Sliding15Game(callbacks)
        "memory_match" -> MemoryMatchGame(callbacks)
        "nonogram" -> NonogramGame(callbacks)
        "flood_fill" -> FloodFillGame(callbacks)
        "pipe_connect" -> PipeConnectGame(callbacks)
        "simon_says" -> SimonSaysGame(callbacks)
        "sokoban" -> SokobanGame(callbacks)
        "ball_sort" -> BallSortGame(callbacks)
        "match_3" -> Match3GemsGame(callbacks)

        // Word & Quiz (12)
        "word_guess" -> WordGuessGame(callbacks)
        "hangman" -> HangmanGame(callbacks)
        "word_scramble" -> WordScrambleGame(callbacks)
        "word_search" -> WordSearchGame(callbacks)
        "anagram_blitz" -> AnagramBlitzGame(callbacks)
        "spelling_bee" -> SpellingBeeGame(callbacks)
        "math_sprint" -> MathSprintGame(callbacks)
        "trivia_challenge" -> TriviaChallengeGame(callbacks)
        "missing_letter" -> MissingLetterGame(callbacks)
        "true_false" -> TrueFalseGame(callbacks)
        "sequence_quiz" -> SequenceQuizGame(callbacks)
        "odd_one_out" -> OddOneOutGame(callbacks)

        // Board & Card (12)
        "tic_tac_toe" -> TicTacToeGame(callbacks)
        "connect_four" -> ConnectFourGame(callbacks)
        "reversi" -> ReversiGame(callbacks)
        "checkers" -> CheckersGame(callbacks)
        "chess" -> ChessGame(callbacks)
        "gomoku" -> GomokuGame(callbacks)
        "mancala" -> MancalaGame(callbacks)
        "battleship" -> BattleshipGame(callbacks)
        "blackjack" -> BlackjackGame(callbacks)
        "higher_lower" -> HigherLowerGame(callbacks)
        "solitaire" -> SolitaireGame(callbacks)
        "nim" -> NimGame(callbacks)

        else -> SnakeGame(callbacks)
    }
}
