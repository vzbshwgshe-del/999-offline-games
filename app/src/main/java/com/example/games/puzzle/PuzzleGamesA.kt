package com.example.games.puzzle

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OfflineContent
import com.example.games.DPadControl
import com.example.games.GameSessionCallbacks
import com.example.ui.components.NeonActionButton
import com.example.ui.theme.AcidMint
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.HighSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NightIndigo
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlasmaViolet
import com.example.ui.theme.TextOnNeon
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.abs
import kotlin.random.Random

// 14. 2048
@Composable
fun Game2048(callbacks: GameSessionCallbacks) {
    fun addTile(board: List<Int>): List<Int> {
        val empties = board.indices.filter { board[it] == 0 }
        if (empties.isEmpty()) return board
        val mut = board.toMutableList()
        mut[empties.random()] = if (Random.nextFloat() < 0.88f) 2 else 4
        return mut
    }

    var board by remember { mutableStateOf(addTile(addTile(List(16) { 0 }))) }
    var score by remember { mutableIntStateOf(0) }
    var won2048 by remember { mutableStateOf(false) }

    fun mergeLine(line: List<Int>): Pair<List<Int>, Int> {
        val compact = line.filter { it != 0 }
        val result = mutableListOf<Int>()
        var gain = 0
        var i = 0
        while (i < compact.size) {
            if (i + 1 < compact.size && compact[i] == compact[i + 1]) {
                val merged = compact[i] * 2
                result.add(merged)
                gain += merged
                i += 2
            } else {
                result.add(compact[i])
                i++
            }
        }
        while (result.size < 4) result.add(0)
        return result to gain
    }

    fun hasMoves(b: List<Int>): Boolean {
        if (b.any { it == 0 }) return true
        for (r in 0 until 4) for (c in 0 until 4) {
            val v = b[r * 4 + c]
            if (c < 3 && b[r * 4 + c + 1] == v) return true
            if (r < 3 && b[(r + 1) * 4 + c] == v) return true
        }
        return false
    }

    fun move(dir: Int) { // 0=L, 1=R, 2=U, 3=D
        val mut = board.toMutableList()
        var totalGain = 0
        for (i in 0 until 4) {
            val indices = when (dir) {
                0 -> listOf(i * 4, i * 4 + 1, i * 4 + 2, i * 4 + 3)
                1 -> listOf(i * 4 + 3, i * 4 + 2, i * 4 + 1, i * 4)
                2 -> listOf(i, 4 + i, 8 + i, 12 + i)
                else -> listOf(12 + i, 8 + i, 4 + i, i)
            }
            val (merged, gain) = mergeLine(indices.map { mut[it] })
            indices.forEachIndexed { k, idx -> mut[idx] = merged[k] }
            totalGain += gain
        }
        if (mut != board) {
            val next = addTile(mut)
            board = next
            score += totalGain
            callbacks.onScoreUpdate(score)
            if (totalGain > 0) callbacks.feedback.match() else callbacks.feedback.tap()
            val maxTile = next.maxOrNull() ?: 0
            callbacks.onStatusUpdate("Max tile: $maxTile")
            if (!won2048 && maxTile >= 2048) {
                won2048 = true
                callbacks.onGameOver(score, true, "Reached the 2048 tile!")
            } else if (!hasMoves(next)) {
                callbacks.onGameOver(score, false, "No moves left! Max tile: $maxTile")
            }
        }
    }

    fun tileColor(v: Int): Color = when (v) {
        0 -> ElevatedSlate
        2 -> HighSlate
        4 -> Color(0xFF283768)
        8 -> PlasmaViolet
        16 -> Color(0xFF7B3FE4)
        32 -> NeonMagenta
        64 -> CoralAlert
        128 -> CyberGold
        256 -> AcidMint
        512 -> NeonCyan
        else -> Color.White
    }

    var dx by remember { mutableFloatStateOf(0f) }
    var dy by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { dx = 0f; dy = 0f },
                        onDragEnd = {
                            if (abs(dx) > abs(dy) && abs(dx) > 25f) move(if (dx > 0) 1 else 0)
                            else if (abs(dy) > 25f) move(if (dy > 0) 3 else 2)
                        }
                    ) { _, drag -> dx += drag.x; dy += drag.y }
                },
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(NightIndigo)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (r in 0 until 4) {
                    Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (c in 0 until 4) {
                            val v = board[r * 4 + c]
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(tileColor(v)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (v > 0) {
                                    Text(
                                        text = v.toString(),
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontSize = if (v >= 1024) 18.sp else 24.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (v >= 128) TextOnNeon else TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        DPadControl(
            onUp = { move(2) },
            onDown = { move(3) },
            onLeft = { move(0) },
            onRight = { move(1) },
            accentColor = PlasmaViolet
        )
    }
}

// 15. SUDOKU
@Composable
fun SudokuGame(callbacks: GameSessionCallbacks) {
    val puzzlePair = remember { OfflineContent.sudokuPuzzles.random() }
    val given = remember(puzzlePair) { puzzlePair.first.map { it - '0' } }
    val solution = remember(puzzlePair) { puzzlePair.second.map { it - '0' } }
    var values by remember(puzzlePair) { mutableStateOf(given.toList()) }
    var selected by remember { mutableIntStateOf(0) }
    var mistakes by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }

    fun enter(digit: Int) {
        if (given[selected] != 0) return
        val mut = values.toMutableList()
        if (digit == 0) {
            mut[selected] = 0
            values = mut
            callbacks.feedback.tap()
            return
        }
        mut[selected] = digit
        values = mut
        if (solution[selected] == digit) {
            score += 25
            callbacks.onScoreUpdate(score)
            callbacks.feedback.score()
            if (mut == solution) {
                callbacks.onGameOver(score + (5 - mistakes).coerceAtLeast(0) * 50, true, "Sudoku solved with $mistakes mistakes!")
            }
        } else {
            mistakes++
            callbacks.feedback.error()
            if (mistakes >= 5) {
                callbacks.onGameOver(score, false, "Too many mistakes (5/5).")
            }
        }
        callbacks.onStatusUpdate("Mistakes: $mistakes / 5")
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(NightIndigo)
                .border(2.dp, PlasmaViolet, RoundedCornerShape(10.dp))
        ) {
            for (r in 0 until 9) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    for (c in 0 until 9) {
                        val idx = r * 9 + c
                        val v = values[idx]
                        val isGiven = given[idx] != 0
                        val isSel = idx == selected
                        val isWrong = v != 0 && !isGiven && v != solution[idx]
                        val sameRowCol = r == selected / 9 || c == selected % 9
                        val bg = when {
                            isSel -> PlasmaViolet.copy(alpha = 0.48f)
                            isWrong -> CoralAlert.copy(alpha = 0.30f)
                            sameRowCol -> ElevatedSlate.copy(alpha = 0.9f)
                            else -> Color.Transparent
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .background(bg)
                                .border(
                                    width = 0.5.dp,
                                    color = GlassBorder.copy(alpha = 0.6f)
                                )
                                .padding(
                                    end = if (c == 2 || c == 5) 2.dp else 0.dp,
                                    bottom = if (r == 2 || r == 5) 2.dp else 0.dp
                                )
                                .clickable { selected = idx; callbacks.feedback.tap() },
                            contentAlignment = Alignment.Center
                        ) {
                            if (v != 0) {
                                Text(
                                    text = v.toString(),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = if (isGiven) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = when {
                                        isWrong -> CoralAlert
                                        isGiven -> TextPrimary
                                        else -> NeonCyan
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..5).forEach { d ->
                    NeonActionButton(d.toString(), { enter(d) }, Modifier.weight(1f), PlasmaViolet)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (6..9).forEach { d ->
                    NeonActionButton(d.toString(), { enter(d) }, Modifier.weight(1f), PlasmaViolet)
                }
                NeonActionButton("⌫", { enter(0) }, Modifier.weight(1f), CoralAlert)
            }
        }
    }
}

// 16. MINESWEEPER
@Composable
fun MinesweeperGame(callbacks: GameSessionCallbacks) {
    val size = 8
    val mineCount = 10
    var mines by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var revealed by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var flags by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var flagMode by remember { mutableStateOf(false) }
    var active by remember { mutableStateOf(true) }

    fun neighbors(idx: Int): List<Int> {
        val r = idx / size; val c = idx % size
        return buildList {
            for (dr in -1..1) for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val nr = r + dr; val nc = c + dc
                if (nr in 0 until size && nc in 0 until size) add(nr * size + nc)
            }
        }
    }

    fun adjCount(idx: Int, mSet: Set<Int>) = neighbors(idx).count { it in mSet }

    fun revealCell(idx: Int) {
        if (!active || idx in revealed || idx in flags) return
        var mSet = mines
        if (mSet.isEmpty()) {
            val safe = neighbors(idx).toSet() + idx
            val pool = (0 until size * size).filter { it !in safe }.shuffled()
            mSet = pool.take(mineCount).toSet()
            mines = mSet
        }
        if (idx in mSet) {
            revealed = revealed + mSet
            active = false
            callbacks.onGameOver(revealed.size * 10, false, "Detonated a hidden mine!")
            return
        }
        val newRev = revealed.toMutableSet()
        val q = ArrayDeque<Int>()
        q.add(idx)
        while (q.isNotEmpty()) {
            val cur = q.removeFirst()
            if (cur in newRev) continue
            newRev.add(cur)
            if (adjCount(cur, mSet) == 0) {
                neighbors(cur).forEach { if (it !in newRev && it !in flags) q.add(it) }
            }
        }
        revealed = newRev
        val pts = (newRev.size) * 15
        callbacks.onScoreUpdate(pts)
        callbacks.feedback.tap()
        callbacks.onStatusUpdate("Flags: ${flags.size}/$mineCount")
        if (newRev.size >= size * size - mineCount) {
            active = false
            callbacks.onGameOver(pts + 200, true, "All safe tiles cleared!")
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(NightIndigo)
                .padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (r in 0 until size) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (c in 0 until size) {
                        val idx = r * size + c
                        val isRev = idx in revealed
                        val isFlag = idx in flags
                        val isMine = idx in mines
                        val count = if (mines.isNotEmpty()) adjCount(idx, mines) else 0
                        val bg = when {
                            isRev && isMine -> CoralAlert
                            isRev -> ObsidianBg
                            isFlag -> NeonMagenta.copy(alpha = 0.25f)
                            else -> ElevatedSlate
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(8.dp))
                                .background(bg)
                                .border(1.dp, if (isFlag) NeonMagenta else GlassBorder.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                .clickable {
                                    if (!active) return@clickable
                                    if (flagMode && !isRev) {
                                        flags = if (isFlag) flags - idx else flags + idx
                                        callbacks.feedback.flip()
                                        callbacks.onStatusUpdate("Flags: ${flags.size}/$mineCount")
                                    } else {
                                        revealCell(idx)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                isRev && isMine -> Icon(Icons.Default.Warning, null, tint = ObsidianBg, modifier = Modifier.size(18.dp))
                                isRev && count > 0 -> Text(
                                    count.toString(),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = when (count) {
                                        1 -> NeonCyan
                                        2 -> AcidMint
                                        3 -> CyberGold
                                        else -> NeonMagenta
                                    }
                                )
                                !isRev && isFlag -> Icon(Icons.Default.Flag, null, tint = NeonMagenta, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NeonActionButton(
                text = if (flagMode) "MODE: FLAG" else "MODE: DIG",
                onClick = { flagMode = !flagMode; callbacks.feedback.tap() },
                modifier = Modifier.fillMaxWidth(),
                accent = if (flagMode) NeonMagenta else NeonCyan,
                icon = Icons.Default.Flag
            )
        }
    }
}

// 17. LIGHTS OUT
@Composable
fun LightsOutGame(callbacks: GameSessionCallbacks) {
    val n = 5
    fun applyToggle(state: List<Boolean>, r: Int, c: Int): List<Boolean> {
        val mut = state.toMutableList()
        listOf(0 to 0, -1 to 0, 1 to 0, 0 to -1, 0 to 1).forEach { (dr, dc) ->
            val nr = r + dr; val nc = c + dc
            if (nr in 0 until n && nc in 0 until n) {
                val i = nr * n + nc
                mut[i] = !mut[i]
            }
        }
        return mut
    }

    var grid by remember {
        var g = List(n * n) { false }
        repeat(8) { g = applyToggle(g, Random.nextInt(n), Random.nextInt(n)) }
        if (g.none { it }) g = applyToggle(g, 2, 2)
        mutableStateOf(g)
    }
    var moves by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Extinguish all glowing nodes",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 14.dp)
        )
        Column(
            modifier = Modifier.fillMaxWidth(0.95f).aspectRatio(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (r in 0 until n) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (c in 0 until n) {
                        val on = grid[r * n + c]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (on) PlasmaViolet else ElevatedSlate)
                                .border(2.dp, if (on) NeonCyan else GlassBorder, RoundedCornerShape(14.dp))
                                .clickable {
                                    val next = applyToggle(grid, r, c)
                                    grid = next
                                    moves++
                                    callbacks.feedback.tap()
                                    val litCount = next.count { it }
                                    callbacks.onScoreUpdate((100 - moves * 2).coerceAtLeast(10))
                                    callbacks.onStatusUpdate("Moves: $moves • Lit: $litCount")
                                    if (litCount == 0) {
                                        val finalScore = (500 - moves * 12).coerceAtLeast(50)
                                        callbacks.onGameOver(finalScore, true, "All lights out in $moves moves!")
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (on) {
                                Icon(Icons.Default.Lightbulb, null, tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
