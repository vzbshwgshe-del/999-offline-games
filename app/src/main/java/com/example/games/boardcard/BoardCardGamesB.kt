package com.example.games.boardcard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.sp
import com.example.games.GameSessionCallbacks
import com.example.ui.theme.AcidMint
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NightIndigo
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.random.Random

// 43. CHESS (8x8 Classic vs Heuristic AI)
@Composable
fun ChessGame(callbacks: GameSessionCallbacks) {
    // Uppercase = White (player), Lowercase = Black (AI), '.' = empty
    val startFen = "rnbqkbnrpppppppp................................PPPPPPPPRNBQKBNR"
    var board by remember { mutableStateOf(startFen.toList()) }
    var selected by remember { mutableIntStateOf(-1) }
    var playerTurn by remember { mutableStateOf(true) }
    var active by remember { mutableStateOf(true) }
    var score by remember { mutableIntStateOf(0) }

    fun pieceSymbol(ch: Char) = when (ch) {
        'K' -> "♔"; 'Q' -> "♕"; 'R' -> "♖"; 'B' -> "♗"; 'N' -> "♘"; 'P' -> "♙"
        'k' -> "♚"; 'q' -> "♛"; 'r' -> "♜"; 'b' -> "♝"; 'n' -> "♞"; 'p' -> "♟"
        else -> ""
    }

    fun pieceVal(ch: Char) = when (ch.lowercaseChar()) {
        'p' -> 10; 'n' -> 30; 'b' -> 30; 'r' -> 50; 'q' -> 90; 'k' -> 900; else -> 0
    }

    fun legalTargets(b: List<Char>, from: Int): List<Int> {
        val p = b[from]
        if (p == '.') return emptyList()
        val white = p.isUpperCase()
        val r = from / 8; val c = from % 8
        val out = mutableListOf<Int>()
        fun canLand(nr: Int, nc: Int): Boolean {
            if (nr !in 0..7 || nc !in 0..7) return false
            val t = b[nr * 8 + nc]
            return t == '.' || t.isUpperCase() != white
        }
        fun slide(dirs: List<Pair<Int, Int>>) {
            for ((dr, dc) in dirs) {
                var nr = r + dr; var nc = c + dc
                while (nr in 0..7 && nc in 0..7) {
                    val t = b[nr * 8 + nc]
                    if (t == '.') out.add(nr * 8 + nc)
                    else { if (t.isUpperCase() != white) out.add(nr * 8 + nc); break }
                    nr += dr; nc += dc
                }
            }
        }
        when (p.lowercaseChar()) {
            'p' -> {
                val dir = if (white) -1 else 1
                val startRow = if (white) 6 else 1
                if (r + dir in 0..7 && b[(r + dir) * 8 + c] == '.') {
                    out.add((r + dir) * 8 + c)
                    if (r == startRow && b[(r + 2 * dir) * 8 + c] == '.') out.add((r + 2 * dir) * 8 + c)
                }
                for (dc in listOf(-1, 1)) {
                    val nr = r + dir; val nc = c + dc
                    if (nr in 0..7 && nc in 0..7) {
                        val t = b[nr * 8 + nc]
                        if (t != '.' && t.isUpperCase() != white) out.add(nr * 8 + nc)
                    }
                }
            }
            'n' -> listOf(-2 to -1, -2 to 1, -1 to -2, -1 to 2, 1 to -2, 1 to 2, 2 to -1, 2 to 1).forEach { (dr, dc) ->
                if (canLand(r + dr, c + dc)) out.add((r + dr) * 8 + (c + dc))
            }
            'b' -> slide(listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1))
            'r' -> slide(listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1))
            'q' -> slide(listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1, -1 to 0, 1 to 0, 0 to -1, 0 to 1))
            'k' -> for (dr in -1..1) for (dc in -1..1) if ((dr != 0 || dc != 0) && canLand(r + dr, c + dc)) out.add((r + dr) * 8 + (c + dc))
        }
        return out
    }

    fun makeMove(from: Int, to: Int): Boolean {
        val captured = board[to]
        val piece = board[from]
        val mut = board.toMutableList()
        mut[from] = '.'
        mut[to] = when {
            piece == 'P' && to / 8 == 0 -> 'Q'
            piece == 'p' && to / 8 == 7 -> 'q'
            else -> piece
        }
        board = mut
        if (piece.isUpperCase() && captured != '.') {
            score += pieceVal(captured)
            callbacks.onScoreUpdate(score)
            callbacks.feedback.score()
        } else {
            callbacks.feedback.tap()
        }
        if (captured == 'k') {
            active = false; callbacks.onGameOver(score + 500, true, "Captured the AI King!"); return true
        }
        if (captured == 'K') {
            active = false; callbacks.onGameOver(score, false, "AI captured your King!"); return true
        }
        return false
    }

    LaunchedEffect(playerTurn, active) {
        if (!playerTurn && active) {
            callbacks.onStatusUpdate("AI thinking...")
            delay(420)
            val all = board.indices.filter { board[it].isLowerCase() }.flatMap { f ->
                legalTargets(board, f).map { t -> f to t }
            }
            if (all.isEmpty()) {
                active = false; callbacks.onGameOver(score + 300, true, "AI has no moves!")
            } else {
                val best = all.maxByOrNull { (_, t) -> pieceVal(board[t]) * 10 + Random.nextInt(5) }!!
                if (!makeMove(best.first, best.second)) {
                    playerTurn = true
                    callbacks.onStatusUpdate("Your move (White)")
                }
            }
        }
    }

    val targets = if (selected >= 0) legalTargets(board, selected).toSet() else emptySet()

    Box(modifier = Modifier.fillMaxSize().padding(6.dp), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(10.dp))
                .border(2.dp, CyberGold.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
        ) {
            for (r in 0 until 8) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    for (c in 0 until 8) {
                        val idx = r * 8 + c
                        val ch = board[idx]
                        val dark = (r + c) % 2 == 1
                        val bg = when {
                            idx == selected -> CyberGold.copy(alpha = 0.45f)
                            idx in targets -> AcidMint.copy(alpha = 0.35f)
                            dark -> NightIndigo
                            else -> ElevatedSlate
                        }
                        Box(
                            modifier = Modifier.weight(1f).fillMaxSize().background(bg)
                                .clickable(enabled = active && playerTurn) {
                                    if (idx in targets && selected >= 0) {
                                        val ended = makeMove(selected, idx)
                                        selected = -1
                                        if (!ended) playerTurn = false
                                    } else if (ch.isUpperCase()) {
                                        selected = idx; callbacks.feedback.tap()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (ch != '.') {
                                Text(
                                    pieceSymbol(ch),
                                    fontSize = 24.sp,
                                    color = if (ch.isUpperCase()) NeonCyan else NeonMagenta
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// 44. GOMOKU (5-in-a-Row on 11x11)
@Composable
fun GomokuGame(callbacks: GameSessionCallbacks) {
    val n = 11
    var board by remember { mutableStateOf(List(n * n) { 0 }) }
    var playerTurn by remember { mutableStateOf(true) }
    var active by remember { mutableStateOf(true) }

    fun hasFive(b: List<Int>, p: Int): Boolean {
        val dirs = listOf(0 to 1, 1 to 0, 1 to 1, 1 to -1)
        for (r in 0 until n) for (c in 0 until n) {
            if (b[r * n + c] != p) continue
            for ((dr, dc) in dirs) {
                var cnt = 1
                for (k in 1..4) {
                    val nr = r + dr * k; val nc = c + dc * k
                    if (nr in 0 until n && nc in 0 until n && b[nr * n + nc] == p) cnt++ else break
                }
                if (cnt >= 5) return true
            }
        }
        return false
    }

    fun scoreSpot(b: List<Int>, idx: Int, p: Int): Int {
        val r = idx / n; val c = idx % n
        var best = 0
        for ((dr, dc) in listOf(0 to 1, 1 to 0, 1 to 1, 1 to -1)) {
            var run = 1
            for (sign in listOf(-1, 1)) {
                var nr = r + dr * sign; var nc = c + dc * sign
                while (nr in 0 until n && nc in 0 until n && b[nr * n + nc] == p) {
                    run++; nr += dr * sign; nc += dc * sign
                }
            }
            best = maxOf(best, run)
        }
        return best
    }

    LaunchedEffect(playerTurn, active) {
        if (!playerTurn && active) {
            delay(280)
            val empties = board.indices.filter { board[it] == 0 }
            val pick = empties.maxByOrNull { i ->
                val aiRun = scoreSpot(board, i, 2)
                val blkRun = scoreSpot(board, i, 1)
                (if (aiRun >= 5) 1000 else if (blkRun >= 5) 900 else aiRun * 12 + blkRun * 10)
            }
            if (pick != null) {
                val next = board.toMutableList().also { it[pick] = 2 }
                board = next
                callbacks.feedback.flip()
                if (hasFive(next, 2)) {
                    active = false; callbacks.onGameOver(0, false, "AI aligned 5 stones!")
                } else if (next.none { it == 0 }) {
                    active = false; callbacks.onGameOver(150, true, "Board filled — Draw!")
                } else playerTurn = true
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().padding(6.dp), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(10.dp))
                .background(NightIndigo).padding(3.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            for (r in 0 until n) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (c in 0 until n) {
                        val idx = r * n + c
                        val v = board[idx]
                        Box(
                            modifier = Modifier.weight(1f).fillMaxSize().background(ElevatedSlate)
                                .clickable(enabled = active && playerTurn && v == 0) {
                                    val next = board.toMutableList().also { it[idx] = 1 }
                                    board = next
                                    callbacks.feedback.tap()
                                    callbacks.onScoreUpdate(next.count { it == 1 } * 15)
                                    if (hasFive(next, 1)) {
                                        active = false; callbacks.onGameOver(500, true, "Connected 5 stones in a row!")
                                    } else playerTurn = false
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (v != 0) Box(Modifier.fillMaxSize(0.75f).clip(CircleShape).background(if (v == 1) NeonCyan else NeonMagenta))
                        }
                    }
                }
            }
        }
    }
}

// 45. MANCALA
@Composable
fun MancalaGame(callbacks: GameSessionCallbacks) {
    // Pits 0..5 player, 6 player store, 7..12 AI, 13 AI store
    var pits by remember { mutableStateOf(listOf(4, 4, 4, 4, 4, 4, 0, 4, 4, 4, 4, 4, 4, 0)) }
    var playerTurn by remember { mutableStateOf(true) }
    var active by remember { mutableStateOf(true) }

    fun sow(startPit: Int, isPlayer: Boolean): Boolean {
        val mut = pits.toMutableList()
        var stones = mut[startPit]
        if (stones == 0) return false
        mut[startPit] = 0
        var idx = startPit
        while (stones > 0) {
            idx = (idx + 1) % 14
            if (isPlayer && idx == 13) continue
            if (!isPlayer && idx == 6) continue
            mut[idx]++
            stones--
        }
        // Capture opposite if landing on empty own pit
        if (isPlayer && idx in 0..5 && mut[idx] == 1 && mut[12 - idx] > 0) {
            mut[6] += mut[12 - idx] + 1; mut[idx] = 0; mut[12 - idx] = 0; callbacks.feedback.match()
        } else if (!isPlayer && idx in 7..12 && mut[idx] == 1 && mut[12 - idx] > 0) {
            mut[13] += mut[12 - idx] + 1; mut[idx] = 0; mut[12 - idx] = 0
        }
        val playerEmpty = (0..5).all { mut[it] == 0 }
        val aiEmpty = (7..12).all { mut[it] == 0 }
        if (playerEmpty || aiEmpty) {
            for (i in 0..5) { mut[6] += mut[i]; mut[i] = 0 }
            for (i in 7..12) { mut[13] += mut[i]; mut[i] = 0 }
            active = false
            callbacks.onScoreUpdate(mut[6] * 20)
            callbacks.onGameOver(mut[6] * 20, mut[6] >= mut[13], "Final stones: You ${mut[6]} – ${mut[13]} AI")
        }
        pits = mut
        callbacks.onScoreUpdate(mut[6] * 20)
        callbacks.feedback.tap()
        return (isPlayer && idx == 6) || (!isPlayer && idx == 13)
    }

    LaunchedEffect(playerTurn, active) {
        if (!playerTurn && active) {
            delay(500)
            val valid = (7..12).filter { pits[it] > 0 }
            if (valid.isNotEmpty()) {
                val pick = valid.maxByOrNull { pits[it] }!!
                val extra = sow(pick, false)
                if (active && !extra) playerTurn = true
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(if (playerTurn) "Your turn — tap a bottom pit" else "AI sowing stones...", color = if (playerTurn) NeonCyan else NeonMagenta, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(NightIndigo).border(1.5.dp, CyberGold.copy(alpha = 0.5f), RoundedCornerShape(20.dp)).padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // AI Store
            Box(modifier = Modifier.size(width = 46.dp, height = 140.dp).clip(RoundedCornerShape(14.dp)).background(NeonMagenta.copy(alpha = 0.25f)), contentAlignment = Alignment.Center) {
                Text(pits[13].toString(), style = MaterialTheme.typography.headlineSmall, color = NeonMagenta)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (12 downTo 7).forEach { idx ->
                        Box(modifier = Modifier.weight(1f).height(64.dp).clip(RoundedCornerShape(12.dp)).background(ElevatedSlate), contentAlignment = Alignment.Center) {
                            Text(pits[idx].toString(), style = MaterialTheme.typography.titleMedium, color = NeonMagenta)
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (0..5).forEach { idx ->
                        Box(
                            modifier = Modifier.weight(1f).height(64.dp).clip(RoundedCornerShape(12.dp))
                                .background(if (pits[idx] > 0 && playerTurn) NeonCyan.copy(alpha = 0.22f) else ElevatedSlate)
                                .border(1.dp, if (pits[idx] > 0 && playerTurn) NeonCyan else GlassBorder, RoundedCornerShape(12.dp))
                                .clickable(enabled = active && playerTurn && pits[idx] > 0) {
                                    val extra = sow(idx, true)
                                    if (active && !extra) playerTurn = false
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(pits[idx].toString(), style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                        }
                    }
                }
            }
            // Player Store
            Box(modifier = Modifier.size(width = 46.dp, height = 140.dp).clip(RoundedCornerShape(14.dp)).background(NeonCyan.copy(alpha = 0.25f)), contentAlignment = Alignment.Center) {
                Text(pits[6].toString(), style = MaterialTheme.typography.headlineSmall, color = NeonCyan)
            }
        }
    }
}

// 46. BATTLESHIP (8x8 Radar Hunt)
@Composable
fun BattleshipGame(callbacks: GameSessionCallbacks) {
    val n = 8
    val ships = remember {
        val occupied = mutableSetOf<Int>()
        for (len in listOf(4, 3, 3, 2)) {
            var placed = false
            while (!placed) {
                val horiz = Random.nextBoolean()
                val r = Random.nextInt(n); val c = Random.nextInt(n)
                val cells = (0 until len).map { k ->
                    val nr = if (horiz) r else r + k
                    val nc = if (horiz) c + k else c
                    if (nr in 0 until n && nc in 0 until n) nr * n + nc else -1
                }
                if (cells.all { it >= 0 && it !in occupied }) {
                    occupied.addAll(cells); placed = true
                }
            }
        }
        occupied.toSet()
    }
    var shots by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var missiles by remember { mutableIntStateOf(30) }
    var active by remember { mutableStateOf(true) }

    val hits = shots.count { it in ships }

    Column(
        modifier = Modifier.fillMaxSize().padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Hits: $hits/${ships.size}  •  Torpedoes left: $missiles", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
        Spacer(Modifier.height(12.dp))
        Column(
            modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(14.dp))
                .background(NightIndigo).border(1.5.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(14.dp)).padding(5.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            for (r in 0 until n) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    for (c in 0 until n) {
                        val idx = r * n + c
                        val shot = idx in shots
                        val isHit = shot && idx in ships
                        Box(
                            modifier = Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(6.dp))
                                .background(
                                    when {
                                        isHit -> CoralAlert
                                        shot -> ObsidianBg
                                        else -> ElevatedSlate
                                    }
                                )
                                .border(1.dp, if (isHit) CyberGold else GlassBorder.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                .clickable(enabled = active && !shot) {
                                    val next = shots + idx
                                    shots = next
                                    missiles--
                                    val newHits = next.count { it in ships }
                                    callbacks.onScoreUpdate(newHits * 50)
                                    if (idx in ships) callbacks.feedback.hit() else callbacks.feedback.tap()
                                    if (newHits == ships.size) {
                                        active = false
                                        callbacks.onGameOver(newHits * 50 + missiles * 20, true, "Fleet sunk with $missiles torpedoes left!")
                                    } else if (missiles <= 0) {
                                        active = false
                                        callbacks.onGameOver(newHits * 50, false, "Out of torpedoes! $newHits/${ships.size} hits.")
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                isHit -> Text("✕", color = ObsidianBg, fontWeight = FontWeight.Bold)
                                shot -> Box(Modifier.size(6.dp).clip(CircleShape).background(TextSecondary))
                            }
                        }
                    }
                }
            }
        }
    }
}
