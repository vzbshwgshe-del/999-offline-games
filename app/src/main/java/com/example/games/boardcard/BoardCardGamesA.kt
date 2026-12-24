package com.example.games.boardcard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.games.GameSessionCallbacks
import com.example.ui.theme.AcidMint
import com.example.ui.theme.CyberGold
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NightIndigo
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.math.abs

// 39. TIC-TAC-TOE (Minimax AI)
@Composable
fun TicTacToeGame(callbacks: GameSessionCallbacks) {
    var board by remember { mutableStateOf(List(9) { 0 }) } // 0 empty, 1 X(player), 2 O(AI)
    var playerTurn by remember { mutableStateOf(true) }
    var active by remember { mutableStateOf(true) }

    val lines = listOf(
        listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
        listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
        listOf(0, 4, 8), listOf(2, 4, 6)
    )

    fun winnerOf(b: List<Int>): Int {
        lines.forEach { (a, c, d) -> if (b[a] != 0 && b[a] == b[c] && b[c] == b[d]) return b[a] }
        return 0
    }

    fun minimax(b: List<Int>, isAi: Boolean): Int {
        val w = winnerOf(b)
        if (w == 2) return 10
        if (w == 1) return -10
        if (b.none { it == 0 }) return 0
        var best = if (isAi) -100 else 100
        for (i in b.indices) {
            if (b[i] == 0) {
                val next = b.toMutableList().also { it[i] = if (isAi) 2 else 1 }
                val score = minimax(next, !isAi)
                best = if (isAi) maxOf(best, score) else minOf(best, score)
            }
        }
        return best
    }

    fun checkEnd(b: List<Int>): Boolean {
        val w = winnerOf(b)
        return when {
            w == 1 -> { active = false; callbacks.onScoreUpdate(300); callbacks.onGameOver(300, true, "You beat the AI!"); true }
            w == 2 -> { active = false; callbacks.onGameOver(0, false, "AI claimed 3 in a row."); true }
            b.none { it == 0 } -> { active = false; callbacks.onScoreUpdate(100); callbacks.onGameOver(100, true, "Draw against Minimax AI!"); true }
            else -> false
        }
    }

    LaunchedEffect(playerTurn, active) {
        if (!playerTurn && active) {
            callbacks.onStatusUpdate("AI thinking...")
            delay(350)
            val bestMove = board.indices.filter { board[it] == 0 }.maxByOrNull { i ->
                minimax(board.toMutableList().also { it[i] = 2 }, false)
            }
            if (bestMove != null) {
                val next = board.toMutableList().also { it[bestMove] = 2 }
                board = next
                callbacks.feedback.flip()
                if (!checkEnd(next)) {
                    playerTurn = true
                    callbacks.onStatusUpdate("Your turn (X)")
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().padding(22.dp), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.fillMaxWidth(0.92f).aspectRatio(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (r in 0 until 3) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (c in 0 until 3) {
                        val idx = r * 3 + c
                        val v = board[idx]
                        Box(
                            modifier = Modifier
                                .weight(1f).fillMaxSize().clip(RoundedCornerShape(18.dp))
                                .background(NightIndigo)
                                .border(2.dp, if (v == 1) NeonCyan else if (v == 2) NeonMagenta else GlassBorder, RoundedCornerShape(18.dp))
                                .clickable(enabled = active && playerTurn && v == 0) {
                                    val next = board.toMutableList().also { it[idx] = 1 }
                                    board = next
                                    callbacks.feedback.tap()
                                    if (!checkEnd(next)) playerTurn = false
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                when (v) { 1 -> "X"; 2 -> "O"; else -> "" },
                                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                                color = if (v == 1) NeonCyan else NeonMagenta
                            )
                        }
                    }
                }
            }
        }
    }
}

// 40. CONNECT FOUR
@Composable
fun ConnectFourGame(callbacks: GameSessionCallbacks) {
    val rows = 6; val cols = 7
    var board by remember { mutableStateOf(List(rows * cols) { 0 }) } // 1 player, 2 AI
    var playerTurn by remember { mutableStateOf(true) }
    var active by remember { mutableStateOf(true) }

    fun dropRow(b: List<Int>, col: Int): Int {
        for (r in rows - 1 downTo 0) if (b[r * cols + col] == 0) return r
        return -1
    }

    fun checkWin(b: List<Int>, p: Int): Boolean {
        val dirs = listOf(0 to 1, 1 to 0, 1 to 1, 1 to -1)
        for (r in 0 until rows) for (c in 0 until cols) {
            if (b[r * cols + c] != p) continue
            for ((dr, dc) in dirs) {
                var ok = true
                for (k in 1..3) {
                    val nr = r + dr * k; val nc = c + dc * k
                    if (nr !in 0 until rows || nc !in 0 until cols || b[nr * cols + nc] != p) { ok = false; break }
                }
                if (ok) return true
            }
        }
        return false
    }

    fun playMove(col: Int, player: Int): Boolean {
        val r = dropRow(board, col)
        if (r < 0) return false
        val next = board.toMutableList().also { it[r * cols + col] = player }
        board = next
        callbacks.feedback.hit()
        when {
            checkWin(next, player) -> {
                active = false
                if (player == 1) {
                    callbacks.onScoreUpdate(400); callbacks.onGameOver(400, true, "Connected 4 glowing discs!")
                } else {
                    callbacks.onGameOver(0, false, "AI connected 4 first.")
                }
            }
            next.none { it == 0 } -> {
                active = false; callbacks.onScoreUpdate(100); callbacks.onGameOver(100, true, "Board full — Draw!")
            }
        }
        return true
    }

    LaunchedEffect(playerTurn, active) {
        if (!playerTurn && active) {
            callbacks.onStatusUpdate("AI dropping disc...")
            delay(400)
            val validCols = (0 until cols).filter { dropRow(board, it) >= 0 }
            val winCol = validCols.firstOrNull { c ->
                val r = dropRow(board, c)
                checkWin(board.toMutableList().also { it[r * cols + c] = 2 }, 2)
            }
            val blockCol = validCols.firstOrNull { c ->
                val r = dropRow(board, c)
                checkWin(board.toMutableList().also { it[r * cols + c] = 1 }, 1)
            }
            val pick = winCol ?: blockCol ?: validCols.minByOrNull { abs(it - 3) + kotlin.random.Random.nextInt(2) }
            if (pick != null) {
                playMove(pick, 2)
                if (active) { playerTurn = true; callbacks.onStatusUpdate("Tap any column to drop") }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().padding(10.dp), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.fillMaxWidth().aspectRatio(cols.toFloat() / rows.toFloat())
                .clip(RoundedCornerShape(18.dp)).background(NightIndigo).border(2.dp, CyberGold.copy(alpha = 0.5f), RoundedCornerShape(18.dp)).padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            for (r in 0 until rows) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    for (c in 0 until cols) {
                        val v = board[r * cols + c]
                        Box(
                            modifier = Modifier.weight(1f).fillMaxSize().clip(CircleShape)
                                .background(
                                    when (v) { 1 -> NeonCyan; 2 -> NeonMagenta; else -> ObsidianBg }
                                )
                                .border(1.dp, GlassBorder.copy(alpha = 0.5f), CircleShape)
                                .clickable(enabled = active && playerTurn) {
                                    if (playMove(c, 1) && active) playerTurn = false
                                }
                        )
                    }
                }
            }
        }
    }
}

// 41. REVERSI (OTHELLO)
@Composable
fun ReversiGame(callbacks: GameSessionCallbacks) {
    val n = 8
    fun initial(): List<Int> {
        val b = MutableList(n * n) { 0 }
        b[3 * n + 3] = 2; b[3 * n + 4] = 1
        b[4 * n + 3] = 1; b[4 * n + 4] = 2
        return b
    }
    var board by remember { mutableStateOf(initial()) }
    var playerTurn by remember { mutableStateOf(true) }
    var active by remember { mutableStateOf(true) }

    val dirs = listOf(-1 to -1, -1 to 0, -1 to 1, 0 to -1, 0 to 1, 1 to -1, 1 to 0, 1 to 1)

    fun flipsFor(b: List<Int>, idx: Int, player: Int): List<Int> {
        if (b[idx] != 0) return emptyList()
        val opp = if (player == 1) 2 else 1
        val r = idx / n; val c = idx % n
        val all = mutableListOf<Int>()
        for ((dr, dc) in dirs) {
            val line = mutableListOf<Int>()
            var cr = r + dr; var cc = c + dc
            while (cr in 0 until n && cc in 0 until n && b[cr * n + cc] == opp) {
                line.add(cr * n + cc); cr += dr; cc += dc
            }
            if (line.isNotEmpty() && cr in 0 until n && cc in 0 until n && b[cr * n + cc] == player) all.addAll(line)
        }
        return all
    }

    fun validMoves(b: List<Int>, p: Int) = b.indices.filter { flipsFor(b, it, p).isNotEmpty() }

    fun finishCheck(b: List<Int>) {
        val p1 = b.count { it == 1 }; val p2 = b.count { it == 2 }
        callbacks.onScoreUpdate(p1 * 15)
        callbacks.onStatusUpdate("You: $p1  •  AI: $p2")
        if (validMoves(b, 1).isEmpty() && validMoves(b, 2).isEmpty()) {
            active = false
            callbacks.onGameOver(p1 * 20, p1 >= p2, "Final discs: You $p1 – $p2 AI")
        }
    }

    LaunchedEffect(playerTurn, active) {
        if (!playerTurn && active) {
            delay(420)
            val moves = validMoves(board, 2)
            if (moves.isNotEmpty()) {
                val best = moves.maxByOrNull { flipsFor(board, it, 2).size }!!
                val mut = board.toMutableList()
                mut[best] = 2
                flipsFor(board, best, 2).forEach { mut[it] = 2 }
                board = mut
                callbacks.feedback.flip()
                finishCheck(mut)
            }
            if (active) {
                if (validMoves(board, 1).isNotEmpty()) playerTurn = true
                else if (validMoves(board, 2).isEmpty()) finishCheck(board)
            }
        }
    }

    val pMoves = validMoves(board, 1).toSet()

    Box(modifier = Modifier.fillMaxSize().padding(8.dp), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(14.dp))
                .background(NightIndigo).border(1.5.dp, GlassBorder, RoundedCornerShape(14.dp)).padding(4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            for (r in 0 until n) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (c in 0 until n) {
                        val idx = r * n + c
                        val v = board[idx]
                        val hint = active && playerTurn && idx in pMoves
                        Box(
                            modifier = Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(6.dp))
                                .background(ElevatedSlate)
                                .clickable(enabled = hint) {
                                    val mut = board.toMutableList()
                                    mut[idx] = 1
                                    flipsFor(board, idx, 1).forEach { mut[it] = 1 }
                                    board = mut
                                    callbacks.feedback.tap()
                                    finishCheck(mut)
                                    if (active) playerTurn = false
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                v == 1 -> Box(Modifier.fillMaxSize(0.75f).clip(CircleShape).background(NeonCyan))
                                v == 2 -> Box(Modifier.fillMaxSize(0.75f).clip(CircleShape).background(NeonMagenta))
                                hint -> Box(Modifier.size(8.dp).clip(CircleShape).background(AcidMint.copy(alpha = 0.6f)))
                            }
                        }
                    }
                }
            }
        }
    }
}

// 42. CHECKERS
@Composable
fun CheckersGame(callbacks: GameSessionCallbacks) {
    // 0 empty, 1 player, 2 player king, -1 AI, -2 AI king
    fun initial(): List<Int> {
        val b = MutableList(64) { 0 }
        for (r in 0..2) for (c in 0..7) if ((r + c) % 2 == 1) b[r * 8 + c] = -1
        for (r in 5..7) for (c in 0..7) if ((r + c) % 2 == 1) b[r * 8 + c] = 1
        return b
    }
    var board by remember { mutableStateOf(initial()) }
    var selected by remember { mutableIntStateOf(-1) }
    var playerTurn by remember { mutableStateOf(true) }
    var active by remember { mutableStateOf(true) }

    data class Move(val from: Int, val to: Int, val capture: Int? = null)

    fun movesForPiece(b: List<Int>, idx: Int): List<Move> {
        val p = b[idx]
        if (p == 0) return emptyList()
        val isPlayer = p > 0
        val isKing = abs(p) == 2
        val rowDirs = if (isKing) listOf(-1, 1) else if (isPlayer) listOf(-1) else listOf(1)
        val r = idx / 8; val c = idx % 8
        val res = mutableListOf<Move>()
        for (dr in rowDirs) for (dc in listOf(-1, 1)) {
            val nr = r + dr; val nc = c + dc
            if (nr in 0..7 && nc in 0..7) {
                val nIdx = nr * 8 + nc
                if (b[nIdx] == 0) res.add(Move(idx, nIdx))
                else if ((isPlayer && b[nIdx] < 0) || (!isPlayer && b[nIdx] > 0)) {
                    val jr = nr + dr; val jc = nc + dc
                    if (jr in 0..7 && jc in 0..7 && b[jr * 8 + jc] == 0) {
                        res.add(Move(idx, jr * 8 + jc, nIdx))
                    }
                }
            }
        }
        return res
    }

    fun applyMove(b: List<Int>, m: Move): List<Int> {
        val mut = b.toMutableList()
        var piece = mut[m.from]
        mut[m.from] = 0
        if (m.capture != null) mut[m.capture] = 0
        val tr = m.to / 8
        if (piece == 1 && tr == 0) piece = 2
        if (piece == -1 && tr == 7) piece = -2
        mut[m.to] = piece
        return mut
    }

    fun checkStatus(b: List<Int>) {
        val pCount = b.count { it > 0 }
        val aCount = b.count { it < 0 }
        callbacks.onScoreUpdate((12 - aCount) * 50)
        callbacks.onStatusUpdate("You: $pCount  •  AI: $aCount")
        if (aCount == 0) {
            active = false; callbacks.onGameOver(600 + pCount * 40, true, "Captured every AI checker!")
        } else if (pCount == 0) {
            active = false; callbacks.onGameOver((12 - aCount) * 50, false, "Out of checkers.")
        }
    }

    LaunchedEffect(playerTurn, active) {
        if (!playerTurn && active) {
            delay(450)
            val allAi = board.indices.filter { board[it] < 0 }.flatMap { movesForPiece(board, it) }
            if (allAi.isEmpty()) {
                active = false; callbacks.onGameOver(600, true, "AI has no legal moves!")
            } else {
                val pick = allAi.firstOrNull { it.capture != null } ?: allAi.random()
                val next = applyMove(board, pick)
                board = next
                if (pick.capture != null) callbacks.feedback.hit() else callbacks.feedback.flip()
                checkStatus(next)
                if (active) playerTurn = true
            }
        }
    }

    val selMoves = if (selected >= 0) movesForPiece(board, selected).associateBy { it.to } else emptyMap()

    Box(modifier = Modifier.fillMaxSize().padding(8.dp), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(12.dp))
                .border(2.dp, CyberGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
        ) {
            for (r in 0 until 8) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    for (c in 0 until 8) {
                        val idx = r * 8 + c
                        val dark = (r + c) % 2 == 1
                        val piece = board[idx]
                        val targetMove = selMoves[idx]
                        val bg = when {
                            idx == selected -> CyberGold.copy(alpha = 0.4f)
                            targetMove != null -> AcidMint.copy(alpha = 0.35f)
                            dark -> NightIndigo
                            else -> ElevatedSlate
                        }
                        Box(
                            modifier = Modifier.weight(1f).fillMaxSize().background(bg)
                                .clickable(enabled = active && playerTurn) {
                                    if (targetMove != null) {
                                        val next = applyMove(board, targetMove)
                                        board = next
                                        selected = -1
                                        if (targetMove.capture != null) callbacks.feedback.score() else callbacks.feedback.tap()
                                        checkStatus(next)
                                        if (active) playerTurn = false
                                    } else if (piece > 0) {
                                        selected = idx; callbacks.feedback.tap()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (piece != 0) {
                                Box(
                                    modifier = Modifier.fillMaxSize(0.76f).clip(CircleShape)
                                        .background(if (piece > 0) NeonCyan else NeonMagenta)
                                        .border(2.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (abs(piece) == 2) Icon(Icons.Default.Star, null, tint = ObsidianBg, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
