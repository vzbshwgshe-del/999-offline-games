package com.example.games.puzzle

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.OfflineContent
import com.example.games.DPadControl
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

// 22. PIPE CONNECT (Rotate circuits to light source -> receiver)
@Composable
fun PipeConnectGame(callbacks: GameSessionCallbacks) {
    // Bitmask: 1=N, 2=E, 4=S, 8=W
    val n = 4
    // Guaranteed solvable layout base masks (top-left -> bottom-right snake path)
    val baseMasks = listOf(
        2, 10, 12, 8,
        4, 6, 9, 4,
        5, 1, 6, 9,
        3, 10, 9, 1
    )
    // Wait: make an unmistakably clean 4x4 solved pipe path!
    // (0,0)E -> (0,1)WE -> (0,2)WS -> (1,2)NS -> (2,2)NE -> (2,3)WS -> (3,3)N (plus extra branches)
    val cleanBase = listOf(
        2, 10, 12, 6,
        6, 12, 5, 1,
        3, 9, 3, 12,
        10, 10, 10, 1
    )
    fun rotateMask(m: Int, steps: Int): Int {
        var r = m
        repeat(steps % 4) {
            r = ((r shl 1) and 15) or (if ((r and 8) != 0) 1 else 0)
        }
        return r
    }

    var rotations by remember { mutableStateOf(List(n * n) { Random.nextInt(1, 4) }) }
    var moves by remember { mutableIntStateOf(0) }

    fun poweredSet(rots: List<Int>): Set<Int> {
        val masks = cleanBase.indices.map { rotateMask(cleanBase[it], rots[it]) }
        val seen = mutableSetOf<Int>()
        val q = ArrayDeque<Int>()
        q.add(0)
        while (q.isNotEmpty()) {
            val idx = q.removeFirst()
            if (idx in seen) continue
            seen.add(idx)
            val r = idx / n; val c = idx % n; val m = masks[idx]
            if ((m and 1) != 0 && r > 0 && (masks[idx - n] and 4) != 0) q.add(idx - n)
            if ((m and 2) != 0 && c < n - 1 && (masks[idx + 1] and 8) != 0) q.add(idx + 1)
            if ((m and 4) != 0 && r < n - 1 && (masks[idx + n] and 1) != 0) q.add(idx + n)
            if ((m and 8) != 0 && c > 0 && (masks[idx - 1] and 2) != 0) q.add(idx - 1)
        }
        return seen
    }

    val powered = poweredSet(rotations)

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Connect Power (top-left) to Core (bottom-right)",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 14.dp)
        )
        Column(
            modifier = Modifier.fillMaxWidth(0.95f).aspectRatio(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (r in 0 until n) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (c in 0 until n) {
                        val idx = r * n + c
                        val mask = rotateMask(cleanBase[idx], rotations[idx])
                        val isOn = idx in powered
                        val pipeCol = if (isOn) NeonCyan else TextSecondary.copy(alpha = 0.6f)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (idx == 0) AcidMint.copy(alpha = 0.16f) else if (idx == n * n - 1) CyberGold.copy(alpha = 0.16f) else NightIndigo)
                                .border(1.5.dp, if (isOn) NeonCyan.copy(alpha = 0.7f) else GlassBorder, RoundedCornerShape(12.dp))
                                .clickable {
                                    val mut = rotations.toMutableList()
                                    mut[idx] = (mut[idx] + 1) % 4
                                    rotations = mut
                                    moves++
                                    callbacks.feedback.flip()
                                    val nextPowered = poweredSet(mut)
                                    callbacks.onScoreUpdate(nextPowered.size * 25)
                                    callbacks.onStatusUpdate("Moves: $moves • Powered: ${nextPowered.size}/16")
                                    if ((n * n - 1) in nextPowered) {
                                        callbacks.onGameOver((500 - moves * 8).coerceAtLeast(100), true, "Power connected in $moves taps!")
                                    }
                                }
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val cx = size.width / 2f; val cy = size.height / 2f
                                val stroke = 18f
                                if ((mask and 1) != 0) drawLine(pipeCol, Offset(cx, cy), Offset(cx, 0f), stroke, StrokeCap.Round)
                                if ((mask and 2) != 0) drawLine(pipeCol, Offset(cx, cy), Offset(size.width, cy), stroke, StrokeCap.Round)
                                if ((mask and 4) != 0) drawLine(pipeCol, Offset(cx, cy), Offset(cx, size.height), stroke, StrokeCap.Round)
                                if ((mask and 8) != 0) drawLine(pipeCol, Offset(cx, cy), Offset(0f, cy), stroke, StrokeCap.Round)
                                drawCircle(
                                    color = if (idx == 0) AcidMint else if (idx == n * n - 1) CyberGold else pipeCol,
                                    radius = if (idx == 0 || idx == n * n - 1) 16f else 10f,
                                    center = Offset(cx, cy)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// 23. SIMON SAYS
@Composable
fun SimonSaysGame(callbacks: GameSessionCallbacks) {
    val padColors = listOf(NeonCyan, NeonMagenta, CyberGold, AcidMint)
    var sequence by remember { mutableStateOf(listOf(Random.nextInt(4))) }
    var userIdx by remember { mutableIntStateOf(0) }
    var litPad by remember { mutableIntStateOf(-1) }
    var showing by remember { mutableStateOf(true) }
    var score by remember { mutableIntStateOf(0) }

    LaunchedEffect(sequence) {
        showing = true
        callbacks.onStatusUpdate("Watch the sequence (${sequence.size})")
        delay(450)
        for (p in sequence) {
            litPad = p
            callbacks.feedback.flip()
            delay(420)
            litPad = -1
            delay(200)
        }
        showing = false
        userIdx = 0
        callbacks.onStatusUpdate("Your turn!")
    }

    fun tapPad(idx: Int) {
        if (showing) return
        litPad = idx
        if (sequence[userIdx] == idx) {
            callbacks.feedback.score()
            userIdx++
            if (userIdx == sequence.size) {
                score = sequence.size * 25
                callbacks.onScoreUpdate(score)
                sequence = sequence + Random.nextInt(4)
            }
        } else {
            callbacks.onGameOver(score, false, "Reached sequence length ${sequence.size}!")
        }
    }

    LaunchedEffect(litPad) {
        if (!showing && litPad >= 0) {
            delay(180)
            litPad = -1
        }
    }

    Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.fillMaxWidth(0.92f).aspectRatio(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            for (r in 0 until 2) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    for (c in 0 until 2) {
                        val idx = r * 2 + c
                        val col = padColors[idx]
                        val lit = idx == litPad
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(26.dp))
                                .background(if (lit) col else col.copy(alpha = 0.22f))
                                .border(2.5.dp, if (lit) Color.White else col.copy(alpha = 0.65f), RoundedCornerShape(26.dp))
                                .clickable(enabled = !showing) { tapPad(idx) }
                        )
                    }
                }
            }
        }
    }
}

// 24. SOKOBAN
@Composable
fun SokobanGame(callbacks: GameSessionCallbacks) {
    var levelIdx by remember { mutableIntStateOf(0) }
    val raw = OfflineContent.sokobanLevels[levelIdx]
    val h = raw.size
    val w = raw.maxOf { it.length }

    fun parse() = Triple(
        buildSet {
            raw.forEachIndexed { r, row -> row.forEachIndexed { c, ch -> if (ch == '#') add(r to c) } }
        },
        buildSet {
            raw.forEachIndexed { r, row -> row.forEachIndexed { c, ch -> if (ch == '.' || ch == '*' || ch == '+') add(r to c) } }
        },
        buildSet {
            raw.forEachIndexed { r, row -> row.forEachIndexed { c, ch -> if (ch == '$' || ch == '*') add(r to c) } }
        }
    )

    val (walls, targets, initBoxes) = remember(levelIdx) { parse() }
    val initPlayer = remember(levelIdx) {
        var p = 1 to 1
        raw.forEachIndexed { r, row -> row.forEachIndexed { c, ch -> if (ch == '@' || ch == '+') p = r to c } }
        p
    }
    var player by remember(levelIdx) { mutableStateOf(initPlayer) }
    var boxes by remember(levelIdx) { mutableStateOf(initBoxes) }
    var moves by remember(levelIdx) { mutableIntStateOf(0) }

    fun move(dr: Int, dc: Int) {
        val next = (player.first + dr) to (player.second + dc)
        if (next in walls) { callbacks.feedback.error(); return }
        if (next in boxes) {
            val push = (next.first + dr) to (next.second + dc)
            if (push in walls || push in boxes) { callbacks.feedback.error(); return }
            boxes = boxes - next + push
            callbacks.feedback.hit()
        } else {
            callbacks.feedback.tap()
        }
        player = next
        moves++
        callbacks.onStatusUpdate("Level ${levelIdx + 1}/${OfflineContent.sokobanLevels.size} • Moves: $moves")
        if (targets.all { it in boxes }) {
            val pts = (levelIdx + 1) * 150
            callbacks.onScoreUpdate(pts)
            if (levelIdx < OfflineContent.sokobanLevels.lastIndex) {
                callbacks.feedback.win()
                levelIdx++
            } else {
                callbacks.onGameOver(pts + 200, true, "All warehouse levels cleared!")
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(NightIndigo).padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                for (r in 0 until h) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        for (c in 0 until w) {
                            val pos = r to c
                            val bg = when {
                                pos in walls -> ElevatedSlate
                                pos in targets -> AcidMint.copy(alpha = 0.22f)
                                else -> ObsidianBg
                            }
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(bg),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    pos == player -> Box(Modifier.size(24.dp).clip(CircleShape).background(NeonCyan))
                                    pos in boxes -> Box(
                                        Modifier.size(28.dp).clip(RoundedCornerShape(6.dp))
                                            .background(if (pos in targets) AcidMint else CyberGold)
                                    )
                                    pos in targets -> Box(Modifier.size(10.dp).clip(CircleShape).background(AcidMint))
                                }
                            }
                        }
                    }
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            NeonActionButton("Reset Level", { player = initPlayer; boxes = initBoxes; moves = 0 }, accent = PlasmaViolet)
        }
        Spacer(Modifier.height(6.dp))
        DPadControl(
            onUp = { move(-1, 0) },
            onDown = { move(1, 0) },
            onLeft = { move(0, -1) },
            onRight = { move(0, 1) },
            accentColor = CyberGold
        )
    }
}

// 25. BALL SORT
@Composable
fun BallSortGame(callbacks: GameSessionCallbacks) {
    val colors = listOf(NeonCyan, NeonMagenta, CyberGold, AcidMint)
    fun initTubes(): List<List<Int>> {
        val pool = (List(4) { 0 } + List(4) { 1 } + List(4) { 2 } + List(4) { 3 }).shuffled()
        return List(4) { i -> pool.subList(i * 4, i * 4 + 4).toList() } + listOf(emptyList(), emptyList())
    }
    var tubes by remember { mutableStateOf(initTubes()) }
    var selected by remember { mutableIntStateOf(-1) }
    var moves by remember { mutableIntStateOf(0) }

    fun tapTube(idx: Int) {
        if (selected == -1) {
            if (tubes[idx].isNotEmpty()) { selected = idx; callbacks.feedback.tap() }
            return
        }
        if (selected == idx) { selected = -1; return }
        val from = tubes[selected]; val to = tubes[idx]
        if (to.size < 4 && (to.isEmpty() || to.last() == from.last())) {
            val ball = from.last()
            val mut = tubes.toMutableList()
            mut[selected] = from.dropLast(1)
            mut[idx] = to + ball
            tubes = mut
            selected = -1
            moves++
            callbacks.feedback.flip()
            val solvedCount = mut.count { it.size == 4 && it.distinct().size == 1 }
            callbacks.onScoreUpdate(solvedCount * 100)
            callbacks.onStatusUpdate("Sorted: $solvedCount / 4 • Moves: $moves")
            if (solvedCount == 4) {
                callbacks.onGameOver((600 - moves * 5).coerceAtLeast(150), true, "All tubes sorted in $moves moves!")
            }
        } else {
            callbacks.feedback.error()
            selected = -1
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Sort 4 matching orbs per tube", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Spacer(Modifier.height(18.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            tubes.take(3).forEachIndexed { idx, tube ->
                TubeView(tube, idx == selected, colors) { tapTube(idx) }
            }
        }
        Spacer(Modifier.height(20.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            tubes.drop(3).forEachIndexed { offset, tube ->
                val idx = offset + 3
                TubeView(tube, idx == selected, colors) { tapTube(idx) }
            }
        }
    }
}

@Composable
private fun TubeView(tube: List<Int>, selected: Boolean, colors: List<Color>, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .size(width = 72.dp, height = 178.dp)
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp, topStart = 8.dp, topEnd = 8.dp))
            .background(NightIndigo)
            .border(2.5.dp, if (selected) NeonCyan else GlassBorder, RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp, topStart = 8.dp, topEnd = 8.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        tube.asReversed().forEach { colIdx ->
            Box(
                modifier = Modifier
                    .padding(vertical = 3.dp)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(colors[colIdx])
                    .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
            )
        }
    }
}

// 26. MATCH-3 GEMS
@Composable
fun Match3GemsGame(callbacks: GameSessionCallbacks) {
    val n = 6
    val gemColors = listOf(NeonCyan, NeonMagenta, CyberGold, AcidMint, PlasmaViolet)
    var board by remember { mutableStateOf(List(n * n) { Random.nextInt(gemColors.size) }) }
    var selected by remember { mutableIntStateOf(-1) }
    var score by remember { mutableIntStateOf(0) }
    var movesLeft by remember { mutableIntStateOf(20) }
    var active by remember { mutableStateOf(true) }

    fun findMatches(b: List<Int>): Set<Int> {
        val m = mutableSetOf<Int>()
        for (r in 0 until n) {
            var run = 1
            for (c in 1 until n) {
                if (b[r * n + c] == b[r * n + c - 1]) run++ else {
                    if (run >= 3) for (k in 0 until run) m.add(r * n + c - 1 - k)
                    run = 1
                }
            }
            if (run >= 3) for (k in 0 until run) m.add(r * n + n - 1 - k)
        }
        for (c in 0 until n) {
            var run = 1
            for (r in 1 until n) {
                if (b[r * n + c] == b[(r - 1) * n + c]) run++ else {
                    if (run >= 3) for (k in 0 until run) m.add((r - 1 - k) * n + c)
                    run = 1
                }
            }
            if (run >= 3) for (k in 0 until run) m.add((n - 1 - k) * n + c)
        }
        return m
    }

    fun resolveCascades(start: List<Int>): Pair<List<Int>, Int> {
        val mut = start.toMutableList()
        var total = 0
        var guard = 0
        while (guard++ < 10) {
            val matches = findMatches(mut)
            if (matches.isEmpty()) break
            total += matches.size * 15
            for (c in 0 until n) {
                val kept = (n - 1 downTo 0).filter { (it * n + c) !in matches }.map { mut[it * n + c] }.toMutableList()
                while (kept.size < n) kept.add(Random.nextInt(gemColors.size))
                for (r in 0 until n) mut[(n - 1 - r) * n + c] = kept[r]
            }
        }
        return mut to total
    }

    fun tapGem(idx: Int) {
        if (!active) return
        if (selected == -1) { selected = idx; callbacks.feedback.tap(); return }
        if (selected == idx) { selected = -1; return }
        val r1 = selected / n; val c1 = selected % n
        val r2 = idx / n; val c2 = idx % n
        if (abs(r1 - r2) + abs(c1 - c2) == 1) {
            val swapped = board.toMutableList()
            val tmp = swapped[selected]; swapped[selected] = swapped[idx]; swapped[idx] = tmp
            val (resolved, pts) = resolveCascades(swapped)
            if (pts > 0) {
                board = resolved
                score += pts
                movesLeft--
                callbacks.onScoreUpdate(score)
                callbacks.onStatusUpdate("Moves left: $movesLeft • +$pts")
                callbacks.feedback.match()
                if (movesLeft <= 0) {
                    active = false
                    callbacks.onGameOver(score, score >= 450, "Finished 20 swaps with $score pts!")
                }
            } else {
                callbacks.feedback.error()
            }
            selected = -1
        } else {
            selected = idx; callbacks.feedback.tap()
        }
    }

    Box(modifier = Modifier.fillMaxSize().padding(12.dp), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(NightIndigo)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (r in 0 until n) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (c in 0 until n) {
                        val idx = r * n + c
                        val col = gemColors[board[idx]]
                        val isSel = idx == selected
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(col.copy(alpha = 0.85f))
                                .border(if (isSel) 3.dp else 1.dp, if (isSel) Color.White else col, RoundedCornerShape(12.dp))
                                .clickable { tapGem(idx) }
                        )
                    }
                }
            }
        }
    }
}
