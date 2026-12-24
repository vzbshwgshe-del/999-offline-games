package com.example.data

object GameCatalog {
    val allGames: List<GameCatalogItem> = listOf(
        // ==================== ARCADE (13) ====================
        GameCatalogItem("snake", "Snake", "Grow the neon serpent", GameCategory.ARCADE, "Swipe or tap arrows to steer. Eat glowing orbs and avoid walls or your tail."),
        GameCatalogItem("brick_breaker", "Brick Breaker", "Smash glowing brick walls", GameCategory.ARCADE, "Drag the paddle left or right to bounce the orb and shatter every neon brick."),
        GameCatalogItem("flappy_neon", "Flappy Neon", "Thread laser gate gaps", GameCategory.ARCADE, "Tap anywhere to boost upward. Fly through every glowing gap to build your score."),
        GameCatalogItem("space_shooter", "Space Shooter", "Blast incoming alien waves", GameCategory.ARCADE, "Drag horizontally to steer your starfighter. Auto-fire blasts enemy squadrons."),
        GameCatalogItem("pong_solo", "Pong Solo", "Outlast the AI paddle", GameCategory.ARCADE, "Drag your paddle to rally the energy ball and score points past the AI."),
        GameCatalogItem("falling_blocks", "Falling Blocks", "Stack & clear neon rows", GameCategory.ARCADE, "Move, rotate, and drop tetromino blocks to fill horizontal lines and clear them."),
        GameCatalogItem("asteroid_dodge", "Asteroid Dodge", "Weave past meteor storms", GameCategory.ARCADE, "Drag to pilot your ship around falling asteroids. Grab cyan cores for bonus points."),
        GameCatalogItem("lane_racer", "Lane Racer", "High-speed 3-lane rush", GameCategory.ARCADE, "Tap left/right or swipe lanes to dodge traffic and grab glowing energy coins."),
        GameCatalogItem("tower_stacker", "Tower Stacker", "Drop blocks with precision", GameCategory.ARCADE, "Tap when the moving slab aligns above the tower. Overhang gets sliced off!"),
        GameCatalogItem("bubble_pop", "Bubble Pop", "Tap neon bubble clusters", GameCategory.ARCADE, "Pop groups of 2+ matching bubbles before the board fills up. Bigger groups score higher."),
        GameCatalogItem("whack_mole", "Whack-a-Mole", "Tap glowing targets fast", GameCategory.ARCADE, "Tap lit cyan targets before they vanish. Avoid red mines to keep your streak."),
        GameCatalogItem("color_switch", "Color Switch", "Match the rotating ring", GameCategory.ARCADE, "Tap to hop upward through the spinning ring segment that matches your orb color."),
        GameCatalogItem("knife_hit", "Knife Hit", "Stick blades in the disc", GameCategory.ARCADE, "Tap to throw glowing knives into the spinning core without hitting other blades."),

        // ==================== PUZZLE (13) ====================
        GameCatalogItem("game_2048", "2048", "Merge matching number tiles", GameCategory.PUZZLE, "Swipe any direction to slide tiles. Equal numbers merge to reach 2048 and beyond."),
        GameCatalogItem("sudoku", "Sudoku", "Classic 9×9 logic grid", GameCategory.PUZZLE, "Fill every row, column, and 3×3 box with digits 1–9 without repeats. Tap Notes to pencil."),
        GameCatalogItem("minesweeper", "Minesweeper", "Sweep the safe minefield", GameCategory.PUZZLE, "Tap cells to reveal numbers. Switch to Flag mode to mark hidden mines safely."),
        GameCatalogItem("lights_out", "Lights Out", "Turn off every neon node", GameCategory.PUZZLE, "Tapping a tile flips it and its four neighbors. Extinguish all lights to win."),
        GameCatalogItem("sliding_15", "Sliding 15", "Order tiles 1 through 15", GameCategory.PUZZLE, "Tap a tile adjacent to the empty slot to slide it until numbers read 1 to 15."),
        GameCatalogItem("memory_match", "Memory Match", "Find all glowing pairs", GameCategory.PUZZLE, "Flip two cards per turn to uncover matching neon symbols in as few moves as possible."),
        GameCatalogItem("nonogram", "Nonogram", "Solve picture clue grids", GameCategory.PUZZLE, "Use row and column run counts to fill the glowing pattern. Mark blanks with X mode."),
        GameCatalogItem("flood_fill", "Flood Fill", "Unify the grid in 1 color", GameCategory.PUZZLE, "Tap a color swatch to flood from the top-left corner until the whole board matches."),
        GameCatalogItem("pipe_connect", "Pipe Connect", "Route power to the core", GameCategory.PUZZLE, "Tap circuit tiles to rotate them until every pipe connects from source to target."),
        GameCatalogItem("simon_says", "Simon Says", "Repeat growing light pulses", GameCategory.PUZZLE, "Watch the glowing sequence and tap the four neon pads in the exact same order."),
        GameCatalogItem("sokoban", "Sokoban", "Push crates onto docks", GameCategory.PUZZLE, "Use directional arrows to push every gold crate onto a glowing target pad."),
        GameCatalogItem("ball_sort", "Ball Sort", "Sort orbs by matching color", GameCategory.PUZZLE, "Tap a tube to pick the top orb and place it onto an empty or matching-color tube."),
        GameCatalogItem("match_3", "Match-3 Gems", "Swap gems to trigger chains", GameCategory.PUZZLE, "Tap two adjacent gems to swap them and align 3+ matching colors for combos."),

        // ==================== WORD & QUIZ (12) ====================
        GameCatalogItem("word_guess", "Word Guess", "Crack the 5-letter word", GameCategory.WORD_QUIZ, "Guess the hidden 5-letter word in 6 tries. Green = exact, Gold = wrong spot."),
        GameCatalogItem("hangman", "Hangman", "Rescue the word in 6 misses", GameCategory.WORD_QUIZ, "Pick letters to reveal the secret word before your neon shield hits zero."),
        GameCatalogItem("word_scramble", "Word Scramble", "Unscramble words on clock", GameCategory.WORD_QUIZ, "Tap scrambled letters to spell the hidden word before time runs out."),
        GameCatalogItem("word_search", "Word Search", "Spot hidden words in grid", GameCategory.WORD_QUIZ, "Tap start and end letters of each listed word horizontally, vertically, or diagonally."),
        GameCatalogItem("anagram_blitz", "Anagram Blitz", "Build words from 6 letters", GameCategory.WORD_QUIZ, "Combine the 6 neon tiles into valid words of 3+ letters before the timer ends."),
        GameCatalogItem("spelling_bee", "Spelling Bee", "Use the center hex letter", GameCategory.WORD_QUIZ, "Form valid 3+ letter words that always include the highlighted center letter."),
        GameCatalogItem("math_sprint", "Math Sprint", "Fast mental arithmetic", GameCategory.WORD_QUIZ, "Solve as many equations as possible before the countdown hits zero. Build streaks!"),
        GameCatalogItem("trivia_challenge", "Trivia Challenge", "Offline knowledge showdown", GameCategory.WORD_QUIZ, "Answer multiple-choice questions across Science, Geography, History, and Tech."),
        GameCatalogItem("missing_letter", "Missing Letter", "Complete the broken word", GameCategory.WORD_QUIZ, "Pick the missing letter to finish the displayed word quickly for streak bonuses."),
        GameCatalogItem("true_false", "True or False", "Rapid-fire fact checking", GameCategory.WORD_QUIZ, "Judge each statement as True or False fast to stack your combo multiplier."),
        GameCatalogItem("sequence_quiz", "Sequence Quiz", "Find the next number", GameCategory.WORD_QUIZ, "Spot the mathematical rule and choose the missing value in the sequence."),
        GameCatalogItem("odd_one_out", "Odd One Out", "Spot what breaks the rule", GameCategory.WORD_QUIZ, "Tap the single word, symbol, or number that does not belong with the others."),

        // ==================== BOARD & CARD (12) ====================
        GameCatalogItem("tic_tac_toe", "Tic-Tac-Toe", "Beat the smart minimax AI", GameCategory.BOARD_CARD, "Align three X marks in a row before the AI lines up three O marks."),
        GameCatalogItem("connect_four", "Connect Four", "Drop discs for 4-in-a-row", GameCategory.BOARD_CARD, "Tap any column to drop your cyan disc. Connect 4 horizontally, vertically, or diagonally."),
        GameCatalogItem("reversi", "Reversi", "Flip and outnumber the AI", GameCategory.BOARD_CARD, "Place a disc to bracket enemy discs horizontally, vertically, or diagonally to flip them."),
        GameCatalogItem("checkers", "Checkers", "Jump captures & king pieces", GameCategory.BOARD_CARD, "Tap a piece, then a highlighted diagonal tile. Reach the top row to crown a King."),
        GameCatalogItem("chess", "Chess", "Classic 8×8 strategy vs AI", GameCategory.BOARD_CARD, "Tap any white piece to view legal moves, then tap a highlighted square to play."),
        GameCatalogItem("gomoku", "Gomoku", "Race to 5 stones in a row", GameCategory.BOARD_CARD, "Tap an empty intersection on the 11×11 board to connect 5 cyan stones first."),
        GameCatalogItem("mancala", "Mancala", "Sow stones & capture pits", GameCategory.BOARD_CARD, "Tap one of your bottom pits to distribute stones counter-clockwise. Land in your store for a bonus turn."),
        GameCatalogItem("battleship", "Battleship", "Hunt the hidden AI fleet", GameCategory.BOARD_CARD, "Tap enemy radar cells to fire torpedoes and sink all 4 hidden AI ships."),
        GameCatalogItem("blackjack", "Blackjack 21", "Hit, stand & double down", GameCategory.BOARD_CARD, "Get closer to 21 than the dealer without busting. Virtual chips save offline."),
        GameCatalogItem("higher_lower", "Higher or Lower", "Call the next card streak", GameCategory.BOARD_CARD, "Predict whether the next playing card will be Higher or Lower to multiply your score."),
        GameCatalogItem("solitaire", "Klondike Solitaire", "Build all 4 suit stacks", GameCategory.BOARD_CARD, "Tap stock to draw, tap cards to move to alternating columns or Ace-to-King foundations."),
        GameCatalogItem("nim", "Nim", "Outsmart the optimal AI", GameCategory.BOARD_CARD, "Pick 1 or more glowing sticks from a single row. Force the AI to take the very last stick.")
    )

    val byId: Map<String, GameCatalogItem> = allGames.associateBy { it.id }

    fun countByCategory(category: GameCategory): Int = allGames.count { it.category == category }
}
