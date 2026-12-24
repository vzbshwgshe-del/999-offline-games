package com.example.games.puzzle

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.RocketLaunch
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
import androidx.compose.ui.unit.sp
import com.example.data.OfflineContent
import com.example.games.GameSessionCallbacks
import com.example.ui.components.NeonActionButton
import com.example.ui.theme.AcidMint
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NightIndigo
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlasmaViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

// 18. SLIDING 15
@Composable
fun Sliding15Game(callbacks: GameSessionCallbacks) {
    fun solvedState() = (1..15).toList() + 0
    fun scramble(): List<Int> {
        val arr = solvedState().toMutableList()
        var empty = 15
        var prev = -1
        repeat(80) {
            val r = empty / 4; val c = empty % 4
            val adj = buildList {
                if (r > 0) add(empty - 4)
                if (r < 3) add(empty + 4)
                if (c > 0) add(empty - 1)
                if (c < 3) add(empty + 1)
            }.filter { it != prev }
            val pick = adj.random()
            arr[empty] = arr[pick]; arr[pick] = 0
            prev = empty; empty = pick
        }
        return arr
    }

    var tiles by remember { mutableStateOf(scramble()) }
    var moves by remember { mutableIntStateOf(0) }

    fun tapTile(idx: Int) {
        val empty = tiles.indexOf(0)
        val r1 = idx / 4; val c1 = idx % 4
        val r2 = empty / 4; val c2 = empty % 4
        if (abs(r1 - r2) + abs(c1 - c2) == 1) {
            val mut = tiles.toMutableList()
            mut[empty] = mut[idx]; mut[idx] = 0
            tiles = mut
            moves++
            callbacks.feedback.tap()
            callbacks.onStatusUpdate("Moves: $moves")
            val placed = mut.indices.count { i -> i < 15 && mut[i] == i + 1 }
            callbacks.onScoreUpdate(placed * 20)
            if (mut == solvedState()) {
                callbacks.onGameOver((600 - moves * 4).coerceAtLeast(100), true, "Ordered 1–15 in $moves moves!")
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().padding(14.dp), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(NightIndigo)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (r in 0 until 4) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (c in 0 until 4) {
                        val idx = r * 4 + c
                        val v = tiles[idx]
                        val correct = v != 0 && v == idx + 1
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    when {
                                        v == 0 -> ObsidianBg.copy(alpha = 0.5f)
                                        correct -> AcidMint.copy(alpha = 0.25f)
                                        else -> ElevatedSlate
                                    }
                                )
                                .border(
                                    1.5.dp,
                                    if (v == 0) Color.Transparent else if (correct) AcidMint else PlasmaViolet.copy(alpha = 0.6f),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable(enabled = v != 0) { tapTile(idx) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (v != 0) {
                                Text(
                                    v.toString(),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = if (correct) AcidMint else TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// 19. MEMORY MATCH
@Composable
fun MemoryMatchGame(callbacks: GameSessionCallbacks) {
    val icons = listOf(
        Icons.Default.Bolt, Icons.Default.Star, Icons.Default.Favorite, Icons.Default.Diamond,
        Icons.Default.RocketLaunch, Icons.Default.AcUnit, Icons.Default.LocalFireDepartment, Icons.Default.AutoAwesome
    )
    val deck = remember { (icons.indices + icons.indices).shuffled() }
    var matched by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var flipped by remember { mutableStateOf<List<Int>>(emptyList()) }
    var moves by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }

    LaunchedEffect(flipped) {
        if (flipped.size == 2) {
            moves++
            val a = flipped[0]; val b = flipped[1]
            if (deck[a] == deck[b]) {
                matched = matched + a + b
                score += 60
                callbacks.onScoreUpdate(score)
                callbacks.feedback.match()
                flipped = emptyList()
                if (matched.size == deck.size) {
                    callbacks.onGameOver((score + (25 - moves).coerceAtLeast(0) * 15), true, "All pairs matched in $moves moves!")
                }
            } else {
                delay(650)
                callbacks.feedback.error()
                flipped = emptyList()
            }
            callbacks.onStatusUpdate("Moves: $moves • Pairs: ${matched.size / 2}/8")
        }
    }

    val colors = listOf(NeonCyan, CyberGold, NeonMagenta, PlasmaViolet, AcidMint, Color(0xFF4CC9F0), CoralAlert, Color.White)

    Box(modifier = Modifier.fillMaxSize().padding(12.dp), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.fillMaxWidth(0.96f).aspectRatio(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (r in 0 until 4) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (c in 0 until 4) {
                        val idx = r * 4 + c
                        val faceUp = idx in matched || idx in flipped
                        val sym = deck[idx]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (idx in matched) colors[sym].copy(alpha = 0.2f) else if (faceUp) NightIndigo else ElevatedSlate)
                                .border(2.dp, if (faceUp) colors[sym] else GlassBorder, RoundedCornerShape(14.dp))
                                .clickable(enabled = !faceUp && flipped.size < 2) {
                                    flipped = flipped + idx
                                    callbacks.feedback.flip()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (faceUp) {
                                Icon(icons[sym], null, tint = colors[sym], modifier = Modifier.size(32.dp))
                            } else {
                                Text("?", style = MaterialTheme.typography.titleLarge, color = TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 20. NONOGRAM (5x5 Picture Logic)
@Composable
fun NonogramGame(callbacks: GameSessionCallbacks) {
    var levelIdx by remember { mutableIntStateOf(0) }
    val level = OfflineContent.nonogramLevels[levelIdx]
    val target = remember(levelIdx) { level.second.map { it == '1' } }
    var marks by remember(levelIdx) { mutableStateOf(List(25) { 0 }) } // 0 empty, 1 filled, 2 X
    var markX by remember { mutableStateOf(false) }

    fun clueFor(line: List<Boolean>): String {
        val runs = mutableListOf<Int>()
        var c = 0
        line.forEach {
            if (it) c++ else if (c > 0) { runs.add(c); c = 0 }
        }
        if (c > 0) runs.add(c)
        return if (runs.isEmpty()) "0" else runs.joinToString(" ")
    }

    val rowClues = (0 until 5).map { r -> clueFor((0 until 5).map { c -> target[r * 5 + c] }) }
    val colClues = (0 until 5).map { c -> clueFor((0 until 5).map { r -> target[r * 5 + c] }) }

    fun checkSolved(m: List<Int>) {
        val matches = (0 until 25).all { i -> (m[i] == 1) == target[i] }
        if (matches) {
            val pts = (levelIdx + 1) * 100
            callbacks.onScoreUpdate(pts)
            callbacks.feedback.win()
            if (levelIdx < OfflineContent.nonogramLevels.lastIndex) {
                callbacks.onStatusUpdate("Solved '${level.first}'! Next puzzle loaded.")
                levelIdx++
            } else {
                callbacks.onGameOver(pts + 300, true, "All ${OfflineContent.nonogramLevels.size} Nonograms solved!")
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            "Pattern #${levelIdx + 1}: ${level.first}",
            style = MaterialTheme.typography.titleMedium,
            color = PlasmaViolet
        )
        Column(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.weight(1.2f))
                colClues.forEach { clue ->
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.BottomCenter) {
                        Text(clue.replace(" ", "\n"), style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            for (r in 0 until 5) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1.2f).padding(end = 6.dp), contentAlignment = Alignment.CenterEnd) {
                        Text(rowClues[r], style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                    }
                    for (c in 0 until 5) {
                        val idx = r * 5 + c
                        val state = marks[idx]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(2.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (state == 1) PlasmaViolet else ElevatedSlate)
                                .border(1.dp, if (state == 1) NeonCyan else GlassBorder, RoundedCornerShape(8.dp))
                                .clickable {
                                    val mut = marks.toMutableList()
                                    mut[idx] = if (markX) { if (state == 2) 0 else 2 } else { if (state == 1) 0 else 1 }
                                    marks = mut
                                    callbacks.feedback.tap()
                                    checkSolved(mut)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (state == 2) Text("✕", color = NeonMagenta, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        NeonActionButton(
            text = if (markX) "MODE: MARK X" else "MODE: FILL BLOCK",
            onClick = { markX = !markX; callbacks.feedback.tap() },
            modifier = Modifier.fillMaxWidth(),
            accent = if (markX) NeonMagenta else PlasmaViolet
        )
    }
}

// 21. FLOOD FILL
@Composable
fun FloodFillGame(callbacks: GameSessionCallbacks) {
    val n = 9
    val maxMoves = 20
    val palette = listOf(NeonCyan, NeonMagenta, CyberGold, AcidMint, PlasmaViolet)
    var grid by remember { mutableStateOf(List(n * n) { Random.nextInt(palette.size) }) }
    var moves by remember { mutableIntStateOf(0) }
    var active by remember { mutableStateOf(true) }

    fun flood(colorIdx: Int) {
        if (!active || grid[0] == colorIdx) return
        val oldColor = grid[0]
        val mut = grid.toMutableList()
        val q = ArrayDeque<Int>()
        val seen = mutableSetOf<Int>()
        q.add(0)
        while (q.isNotEmpty()) {
            val idx = q.removeFirst()
            if (idx in seen || mut[idx] != oldColor) continue
            seen.add(idx)
            mut[idx] = colorIdx
            val r = idx / n; val c = idx % n
            if (r > 0) q.add(idx - n)
            if (r < n - 1) q.add(idx + n)
            if (c > 0) q.add(idx - 1)
            if (c < n - 1) q.add(idx + 1)
        }
        grid = mut
        moves++
        val pct = (mut.count { it == colorIdx } * 100) / (n * n)
        callbacks.onScoreUpdate(pct * 5)
        callbacks.onStatusUpdate("Moves: $moves / $maxMoves • $pct% unified")
        callbacks.feedback.tap()
        if (mut.all { it == colorIdx }) {
            active = false
            callbacks.onGameOver(500 + (maxMoves - moves) * 25, true, "Unified the grid in $moves moves!")
        } else if (moves >= maxMoves) {
            active = false
            callbacks.onGameOver(pct * 4, false, "Out of moves ($pct% filled).")
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(NightIndigo)
                .padding(4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            for (r in 0 until n) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (c in 0 until n) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(5.dp))
                                .background(palette[grid[r * n + c]])
                        )
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            palette.forEachIndexed { idx, col ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(col)
                        .border(2.dp, if (grid[0] == idx) Color.White else Color.Transparent, RoundedCornerShape(14.dp))
                        .clickable { flood(idx) }
                )
            }
        }
    }
}
