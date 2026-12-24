package com.example.games.arcade

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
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
import com.example.ui.theme.PlasmaViolet
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// 9. TOWER STACKER
private data class Slab(val left: Float, val width: Float, val color: Color)

@Composable
fun TowerStackerGame(callbacks: GameSessionCallbacks) {
    val palette = listOf(NeonCyan, PlasmaViolet, NeonMagenta, CyberGold, AcidMint)
    var stack by remember { mutableStateOf(listOf(Slab(0.25f, 0.50f, NeonCyan))) }
    var moverLeft by remember { mutableFloatStateOf(0f) }
    var moverDir by remember { mutableFloatStateOf(1f) }
    var active by remember { mutableStateOf(true) }
    var score by remember { mutableIntStateOf(0) }

    val moverWidth = stack.last().width

    LaunchedEffect(active, stack.size) {
        while (active) {
            delay(16)
            val speed = (0.55f + stack.size * 0.03f).coerceAtMost(1.35f) * 0.016f
            moverLeft += moverDir * speed
            if (moverLeft < 0f) { moverLeft = 0f; moverDir = 1f }
            if (moverLeft + moverWidth > 1f) { moverLeft = 1f - moverWidth; moverDir = -1f }
        }
    }

    fun dropSlab() {
        if (!active) return
        val top = stack.last()
        val overlapL = maxOf(top.left, moverLeft)
        val overlapR = minOf(top.left + top.width, moverLeft + moverWidth)
        val newW = overlapR - overlapL
        if (newW <= 0.015f) {
            active = false
            callbacks.onGameOver(score, false, "Tower height: ${stack.size} slabs")
            return
        }
        val perfect = abs(moverLeft - top.left) < 0.025f
        val finalL = if (perfect) top.left else overlapL
        val finalW = if (perfect) top.width else newW
        val bonus = if (perfect) 30 else 10
        score += bonus
        callbacks.onScoreUpdate(score)
        if (perfect) callbacks.feedback.match() else callbacks.feedback.hit()
        callbacks.onStatusUpdate(if (perfect) "PERFECT! +30" else "Height: ${stack.size + 1}")
        stack = stack + Slab(finalL, finalW, palette[stack.size % palette.size])
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(14.dp))
            .background(NightIndigo)
            .pointerInput(Unit) { detectTapGestures { dropSlab() } }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width; val h = size.height
            val slabH = h * 0.055f
            val visible = stack.takeLast(14)
            val baseOffset = (stack.size - visible.size).coerceAtLeast(0)
            visible.forEachIndexed { idx, s ->
                val y = h - (idx + 2) * slabH
                drawRoundRect(s.color, Offset(s.left * w, y), Size(s.width * w, slabH - 4f), CornerRadius(6f, 6f))
            }
            if (active) {
                val my = h - (visible.size + 2) * slabH
                val nextColor = palette[(baseOffset + visible.size) % palette.size]
                drawRoundRect(nextColor, Offset(moverLeft * w, my), Size(moverWidth * w, slabH - 4f), CornerRadius(6f, 6f))
            }
        }
        Text(
            "TAP TO DROP SLAB",
            style = MaterialTheme.typography.labelLarge,
            color = NeonCyan,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp)
        )
    }
}

// 10. BUBBLE POP (Cluster Pop Arcade)
@Composable
fun BubblePopGame(callbacks: GameSessionCallbacks) {
    val cols = 7; val rows = 9
    val colors = listOf(NeonCyan, NeonMagenta, CyberGold, AcidMint, PlasmaViolet)
    var grid by remember { mutableStateOf(List(rows) { List(cols) { Random.nextInt(colors.size) } }) }
    var score by remember { mutableIntStateOf(0) }
    var movesLeft by remember { mutableIntStateOf(20) }
    var active by remember { mutableStateOf(true) }

    fun findGroup(r: Int, c: Int): Set<Pair<Int, Int>> {
        val target = grid[r][c]
        if (target < 0) return emptySet()
        val visited = mutableSetOf<Pair<Int, Int>>()
        val q = ArrayDeque<Pair<Int, Int>>()
        q.add(r to c)
        while (q.isNotEmpty()) {
            val (cr, cc) = q.removeFirst()
            if (cr !in 0 until rows || cc !in 0 until cols || (cr to cc) in visited) continue
            if (grid[cr][cc] != target) continue
            visited.add(cr to cc)
            q.add(cr - 1 to cc); q.add(cr + 1 to cc); q.add(cr to cc - 1); q.add(cr to cc + 1)
        }
        return visited
    }

    fun popAt(r: Int, c: Int) {
        if (!active) return
        val group = findGroup(r, c)
        if (group.size < 2) { callbacks.feedback.error(); return }
        val mut = grid.map { it.toMutableList() }.toMutableList()
        group.forEach { (gr, gc) -> mut[gr][gc] = -1 }
        // Gravity collapse and refill
        for (cc in 0 until cols) {
            val kept = (rows - 1 downTo 0).map { mut[it][cc] }.filter { it >= 0 }.toMutableList()
            while (kept.size < rows) kept.add(Random.nextInt(colors.size))
            for (rr in 0 until rows) mut[rows - 1 - rr][cc] = kept[rr]
        }
        grid = mut.map { it.toList() }
        val pts = group.size * group.size * 5
        score += pts
        movesLeft--
        callbacks.onScoreUpdate(score)
        callbacks.onStatusUpdate("Moves left: $movesLeft • +$pts")
        if (group.size >= 5) callbacks.feedback.match() else callbacks.feedback.score()
        if (movesLeft <= 0) {
            active = false
            callbacks.onGameOver(score, score >= 400, "Popped out after 20 moves!")
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        grid.forEachIndexed { r, row ->
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                row.forEachIndexed { c, colorIdx ->
                    val col = if (colorIdx >= 0) colors[colorIdx] else Color.Transparent
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .padding(3.dp)
                            .clip(RoundedCornerShape(50))
                            .background(col.copy(alpha = 0.85f))
                            .border(1.5.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(50))
                            .clickable { popAt(r, c) }
                    )
                }
            }
        }
    }
}

// 11. WHACK-A-MOLE
@Composable
fun WhackMoleGame(callbacks: GameSessionCallbacks) {
    var activeIdx by remember { mutableIntStateOf(-1) }
    var isMine by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(30) }
    var streak by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(true) }

    LaunchedEffect(running) {
        while (running && timeLeft > 0) {
            delay(1000)
            timeLeft--
            callbacks.onStatusUpdate("Time: ${timeLeft}s • Streak x${streak.coerceAtLeast(1)}")
        }
        if (running) {
            running = false
            callbacks.onGameOver(score, score >= 250, "Time's up!")
        }
    }

    LaunchedEffect(running) {
        while (running) {
            activeIdx = Random.nextInt(9)
            isMine = Random.nextFloat() < 0.2f
            val hold = (780L - score * 1.1f.toLong()).coerceAtLeast(380L)
            delay(hold)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        for (r in 0 until 3) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                for (c in 0 until 3) {
                    val idx = r * 3 + c
                    val lit = idx == activeIdx
                    val bg = when {
                        lit && isMine -> CoralAlert
                        lit -> NeonCyan
                        else -> ElevatedSlate
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(bg)
                            .border(2.dp, if (lit) Color.White else GlassBorder, RoundedCornerShape(20.dp))
                            .clickable {
                                if (!running) return@clickable
                                if (lit && !isMine) {
                                    streak++
                                    score += 10 + streak.coerceAtMost(5) * 5
                                    callbacks.onScoreUpdate(score)
                                    callbacks.feedback.score()
                                    activeIdx = -1
                                } else {
                                    streak = 0
                                    score = (score - 15).coerceAtLeast(0)
                                    callbacks.onScoreUpdate(score)
                                    callbacks.feedback.error()
                                    activeIdx = -1
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (lit) {
                            Icon(
                                imageVector = if (isMine) Icons.Default.Warning else Icons.Default.Bolt,
                                contentDescription = if (isMine) "Mine" else "Target",
                                tint = ObsidianBg,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// 12. COLOR SWITCH TAP
@Composable
fun ColorSwitchGame(callbacks: GameSessionCallbacks) {
    val segColors = listOf(NeonCyan, NeonMagenta, CyberGold, AcidMint)
    var playerColorIdx by remember { mutableIntStateOf(0) }
    var ballY by remember { mutableFloatStateOf(0.76f) }
    var vel by remember { mutableFloatStateOf(0f) }
    var angle by remember { mutableFloatStateOf(0f) }
    var ringY by remember { mutableFloatStateOf(0.42f) }
    var scoredThisRing by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var active by remember { mutableStateOf(true) }
    var started by remember { mutableStateOf(false) }

    LaunchedEffect(active, started) {
        while (active) {
            delay(16)
            val dt = 0.016f
            angle = (angle + (110f + score * 4f) * dt) % 360f
            if (!started) continue
            vel += 1.45f * dt
            ballY += vel * dt
            if (ballY > 0.96f) {
                ballY = 0.96f; vel = 0f
            }
            if (ballY < 0.14f) {
                // Spawn next ring cleanly
                ballY = 0.78f; vel = 0f; scoredThisRing = false
                playerColorIdx = Random.nextInt(4)
            }
            val dist = abs(ballY - ringY)
            // Check crossing lower/upper ring rim
            if (dist in 0.10f..0.145f) {
                val hitAngle = if (ballY > ringY) 90f else 270f
                val rel = ((hitAngle - angle) % 360f + 360f) % 360f
                val seg = (rel / 90f).toInt().coerceIn(0, 3)
                if (seg != playerColorIdx) {
                    active = false
                    callbacks.onGameOver(score, false, "Wrong color gate!")
                }
            }
            if (!scoredThisRing && ballY < ringY) {
                scoredThisRing = true
                score += 10
                callbacks.onScoreUpdate(score)
                callbacks.feedback.score()
                callbacks.onStatusUpdate("Match & hop through!")
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianBg)
            .pointerInput(Unit) {
                detectTapGestures {
                    if (active) {
                        started = true
                        vel = -0.58f
                        callbacks.feedback.bounce()
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width; val h = size.height
            val cx = w / 2f; val ry = ringY * h
            val ringR = w * 0.24f
            for (i in 0 until 4) {
                drawArc(
                    color = segColors[i],
                    startAngle = angle + i * 90f,
                    sweepAngle = 90f,
                    useCenter = false,
                    topLeft = Offset(cx - ringR, ry - ringR),
                    size = Size(ringR * 2, ringR * 2),
                    style = Stroke(width = 24f)
                )
            }
            drawCircle(segColors[playerColorIdx].copy(alpha = 0.25f), 32f, Offset(cx, ballY * h))
            drawCircle(segColors[playerColorIdx], 18f, Offset(cx, ballY * h))
        }
        if (!started) {
            Text(
                "TAP TO HOP THROUGH MATCHING COLOR",
                style = MaterialTheme.typography.labelLarge,
                color = NeonCyan,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 26.dp)
            )
        }
    }
}

// 13. KNIFE HIT
@Composable
fun KnifeHitGame(callbacks: GameSessionCallbacks) {
    var discAngle by remember { mutableFloatStateOf(0f) }
    var stuckAngles by remember { mutableStateOf(listOf(0f, 120f, 240f)) }
    var score by remember { mutableIntStateOf(0) }
    var stage by remember { mutableIntStateOf(1) }
    var needed by remember { mutableIntStateOf(6) }
    var active by remember { mutableStateOf(true) }

    LaunchedEffect(active, stage) {
        while (active) {
            delay(16)
            val speed = (95f + stage * 22f) * (if (stage % 2 == 0) -1f else 1f)
            discAngle = (discAngle + speed * 0.016f) % 360f
            callbacks.onStatusUpdate("Stage $stage • Knives left: $needed")
        }
    }

    fun throwKnife() {
        if (!active) return
        val localAngle = ((90f - discAngle) % 360f + 360f) % 360f
        val collide = stuckAngles.any { a ->
            val diff = abs(a - localAngle) % 360f
            minOf(diff, 360f - diff) < 19f
        }
        if (collide) {
            active = false
            callbacks.onGameOver(score, false, "Blade collision on Stage $stage!")
            return
        }
        stuckAngles = stuckAngles + localAngle
        needed--
        score += 20
        callbacks.onScoreUpdate(score)
        callbacks.feedback.hit()
        if (needed <= 0) {
            stage++
            needed = (5 + stage).coerceAtMost(11)
            stuckAngles = listOf(0f, 180f)
            score += 60
            callbacks.onScoreUpdate(score)
            callbacks.feedback.win()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(14.dp))
            .background(NightIndigo)
            .pointerInput(Unit) { detectTapGestures { throwKnife() } }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.36f
            val r = size.width * 0.22f
            // Stuck knives
            stuckAngles.forEach { a ->
                val rad = ((a + discAngle) * PI / 180.0)
                val sx = cx + cos(rad).toFloat() * (r * 0.9f)
                val sy = cy + sin(rad).toFloat() * (r * 0.9f)
                val ex = cx + cos(rad).toFloat() * (r * 1.65f)
                val ey = cy + sin(rad).toFloat() * (r * 1.65f)
                drawLine(NeonCyan, Offset(sx, sy), Offset(ex, ey), strokeWidth = 10f)
                drawCircle(NeonMagenta, 7f, Offset(ex, ey))
            }
            // Core disc
            drawCircle(PlasmaViolet.copy(alpha = 0.25f), r * 1.2f, Offset(cx, cy))
            drawCircle(PlasmaViolet, r, Offset(cx, cy))
            drawCircle(CyberGold, r * 0.55f, Offset(cx, cy), style = Stroke(8f))
            // Ready knife at bottom
            drawLine(AcidMint, Offset(cx, size.height * 0.80f), Offset(cx, size.height * 0.91f), strokeWidth = 12f)
            drawCircle(AcidMint, 9f, Offset(cx, size.height * 0.91f))
        }
        Text(
            "TAP TO THROW ($needed LEFT)",
            style = MaterialTheme.typography.labelLarge,
            color = AcidMint,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp)
        )
    }
}
