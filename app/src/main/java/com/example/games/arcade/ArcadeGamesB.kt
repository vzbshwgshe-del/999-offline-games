package com.example.games.arcade

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RotateRight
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.games.GameSessionCallbacks
import com.example.ui.components.NeonActionButton
import com.example.ui.theme.AcidMint
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NightIndigo
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlasmaViolet
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

// 5. PONG SOLO
@Composable
fun PongSoloGame(callbacks: GameSessionCallbacks) {
    var playerX by remember { mutableFloatStateOf(0.5f) }
    var aiX by remember { mutableFloatStateOf(0.5f) }
    var bx by remember { mutableFloatStateOf(0.5f) }
    var by by remember { mutableFloatStateOf(0.5f) }
    var vx by remember { mutableFloatStateOf(0.40f) }
    var vy by remember { mutableFloatStateOf(0.58f) }
    var playerPts by remember { mutableIntStateOf(0) }
    var aiPts by remember { mutableIntStateOf(0) }
    var active by remember { mutableStateOf(true) }
    var tick by remember { mutableIntStateOf(0) }

    LaunchedEffect(active) {
        while (active) {
            delay(16)
            val dt = 0.016f
            bx += vx * dt; by += vy * dt
            if (bx < 0.03f) { bx = 0.03f; vx = abs(vx); callbacks.feedback.bounce() }
            if (bx > 0.97f) { bx = 0.97f; vx = -abs(vx); callbacks.feedback.bounce() }
            // AI follows ball smoothly
            val aiSpeed = 0.50f * dt
            aiX = (aiX + (bx - aiX).coerceIn(-aiSpeed, aiSpeed)).coerceIn(0.13f, 0.87f)
            // Player paddle
            if (vy > 0 && by in 0.87f..0.92f && abs(bx - playerX) < 0.14f) {
                vy = -(abs(vy) + 0.02f).coerceAtMost(0.95f)
                vx = ((bx - playerX) / 0.14f * 0.65f).coerceIn(-0.78f, 0.78f)
                by = 0.87f
                callbacks.feedback.bounce()
            }
            // AI paddle
            if (vy < 0 && by in 0.08f..0.13f && abs(bx - aiX) < 0.14f) {
                vy = (abs(vy) + 0.02f).coerceAtMost(0.95f)
                vx = ((bx - aiX) / 0.14f * 0.65f).coerceIn(-0.78f, 0.78f)
                by = 0.13f
                callbacks.feedback.bounce()
            }
            if (by > 0.98f) {
                aiPts++
                callbacks.feedback.error()
                bx = 0.5f; by = 0.5f; vx = 0.38f * if (Random.nextBoolean()) 1 else -1; vy = 0.56f
                if (aiPts >= 7) {
                    active = false
                    callbacks.onGameOver(playerPts * 100, false, "Final score: $playerPts – $aiPts")
                }
            } else if (by < 0.02f) {
                playerPts++
                callbacks.onScoreUpdate(playerPts * 100)
                callbacks.feedback.score()
                bx = 0.5f; by = 0.5f; vx = 0.38f * if (Random.nextBoolean()) 1 else -1; vy = -0.56f
                if (playerPts >= 7) {
                    active = false
                    callbacks.onGameOver(playerPts * 100 + 250, true, "Beat the AI $playerPts – $aiPts!")
                }
            }
            callbacks.onStatusUpdate("You $playerPts  –  $aiPts AI (First to 7)")
            tick++
        }
    }

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(14.dp))
            .background(NightIndigo)
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    playerX = (change.position.x / size.width).coerceIn(0.13f, 0.87f)
                }
            }
    ) {
        tick.let {}
        val w = size.width
        val h = size.height
        // Center dashed line
        for (i in 0 until 14) {
            drawRect(GlassBorder.copy(alpha = 0.4f), Offset(i * (w / 14f) + 6f, h / 2f - 2f), Size(w / 22f, 4f))
        }
        val pw = w * 0.24f
        drawRoundRect(NeonMagenta, Offset(aiX * w - pw / 2f, h * 0.08f), Size(pw, 18f), CornerRadius(9f, 9f))
        drawRoundRect(NeonCyan, Offset(playerX * w - pw / 2f, h * 0.89f), Size(pw, 18f), CornerRadius(9f, 9f))
        drawCircle(AcidMint.copy(alpha = 0.3f), 26f, Offset(bx * w, by * h))
        drawCircle(Color.White, 12f, Offset(bx * w, by * h))
    }
}

// 6. FALLING BLOCKS (TETROMINO)
private data class Tetro(val cells: List<Pair<Int, Int>>, val color: Color)

private val TETRO_SHAPES = listOf(
    Tetro(listOf(-1 to 0, 0 to 0, 1 to 0, 2 to 0), NeonCyan),
    Tetro(listOf(0 to 0, 1 to 0, 0 to 1, 1 to 1), CyberGold),
    Tetro(listOf(-1 to 0, 0 to 0, 1 to 0, 0 to 1), PlasmaViolet),
    Tetro(listOf(-1 to 0, 0 to 0, 1 to 0, 1 to 1), NeonMagenta),
    Tetro(listOf(-1 to 0, 0 to 0, 1 to 0, -1 to 1), AcidMint),
    Tetro(listOf(0 to 0, 1 to 0, -1 to 1, 0 to 1), CoralAlert),
    Tetro(listOf(-1 to 0, 0 to 0, 0 to 1, 1 to 1), Color(0xFF4CC9F0))
)

@Composable
fun FallingBlocksGame(callbacks: GameSessionCallbacks) {
    val cols = 10
    val rows = 18
    var board by remember { mutableStateOf(List(rows) { MutableList<Color?>(cols) { null }.toList() }) }
    var piece by remember { mutableStateOf(TETRO_SHAPES.random()) }
    var px by remember { mutableIntStateOf(4) }
    var py by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var linesCleared by remember { mutableIntStateOf(0) }
    var active by remember { mutableStateOf(true) }

    fun canPlace(cells: List<Pair<Int, Int>>, nx: Int, ny: Int): Boolean = cells.all { (cx, cy) ->
        val x = nx + cx
        val y = ny + cy
        x in 0 until cols && y in 0 until rows && board[y][x] == null
    }

    fun lockPiece() {
        val next = board.map { it.toMutableList() }.toMutableList()
        piece.cells.forEach { (cx, cy) ->
            val x = px + cx; val y = py + cy
            if (y in 0 until rows && x in 0 until cols) next[y][x] = piece.color
        }
        val kept = next.filter { row -> row.any { it == null } }.toMutableList()
        val cleared = rows - kept.size
        repeat(cleared) { kept.add(0, MutableList(cols) { null }) }
        if (cleared > 0) {
            linesCleared += cleared
            score += cleared * cleared * 100
            callbacks.onScoreUpdate(score)
            callbacks.feedback.match()
        } else {
            callbacks.feedback.hit()
        }
        board = kept.map { it.toList() }
        val nextP = TETRO_SHAPES.random()
        if (!canPlace(nextP.cells, 4, 1)) {
            active = false
            callbacks.onGameOver(score, false, "Cleared $linesCleared lines")
        } else {
            piece = nextP; px = 4; py = 1
        }
    }

    fun stepDown() {
        if (!active) return
        if (canPlace(piece.cells, px, py + 1)) py++ else lockPiece()
    }

    fun move(dx: Int) {
        if (active && canPlace(piece.cells, px + dx, py)) {
            px += dx; callbacks.feedback.tap()
        }
    }

    fun rotate() {
        if (!active) return
        val rot = piece.cells.map { (cx, cy) -> -cy to cx }
        if (canPlace(rot, px, py)) {
            piece = piece.copy(cells = rot); callbacks.feedback.flip()
        }
    }

    fun hardDrop() {
        if (!active) return
        while (canPlace(piece.cells, px, py + 1)) py++
        lockPiece()
    }

    LaunchedEffect(active) {
        while (active) {
            val delayMs = (540L - linesCleared * 18L).coerceAtLeast(160L)
            delay(delayMs)
            stepDown()
            callbacks.onStatusUpdate("Lines: $linesCleared")
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .aspectRatio(cols.toFloat() / rows.toFloat())
                    .clip(RoundedCornerShape(12.dp))
                    .background(NightIndigo)
            ) {
                val cw = size.width / cols
                val ch = size.height / rows
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        val color = board[r][c]
                        if (color != null) {
                            drawRoundRect(color, Offset(c * cw + 2f, r * ch + 2f), Size(cw - 4f, ch - 4f), CornerRadius(4f, 4f))
                        } else {
                            drawRect(GlassBorder.copy(alpha = 0.14f), Offset(c * cw, r * ch), Size(cw - 1f, ch - 1f))
                        }
                    }
                }
                piece.cells.forEach { (cx, cy) ->
                    drawRoundRect(piece.color, Offset((px + cx) * cw + 2f, (py + cy) * ch + 2f), Size(cw - 4f, ch - 4f), CornerRadius(4f, 4f))
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NeonActionButton("◀", { move(-1) }, Modifier.weight(1f), NeonCyan)
            NeonActionButton("", { rotate() }, Modifier.weight(1f), PlasmaViolet, icon = Icons.Default.RotateRight)
            NeonActionButton("DROP", { hardDrop() }, Modifier.weight(1.2f), CyberGold)
            NeonActionButton("▶", { move(1) }, Modifier.weight(1f), NeonCyan)
        }
    }
}

// 7. ASTEROID DODGE
private data class Meteor(val x: Float, val y: Float, val r: Float, val isOrb: Boolean)

@Composable
fun AsteroidDodgeGame(callbacks: GameSessionCallbacks) {
    var shipX by remember { mutableFloatStateOf(0.5f) }
    var score by remember { mutableIntStateOf(0) }
    var active by remember { mutableStateOf(true) }
    var items by remember { mutableStateOf(emptyList<Meteor>()) }
    var tick by remember { mutableIntStateOf(0) }

    LaunchedEffect(active) {
        var frame = 0
        while (active) {
            delay(18)
            frame++
            val dt = 0.018f
            val speed = 0.42f + (score / 600f).coerceAtMost(0.45f)
            val list = items.map { it.copy(y = it.y + speed * dt) }.filter { it.y < 1.08f }.toMutableList()
            val spawnRate = (26 - score / 200).coerceAtLeast(10)
            if (frame % spawnRate == 0) {
                val orb = Random.nextFloat() < 0.22f
                list.add(Meteor(Random.nextFloat() * 0.86f + 0.07f, -0.05f, if (orb) 0.032f else Random.nextFloat() * 0.035f + 0.038f, orb))
            }
            if (frame % 12 == 0) {
                score += 5
                callbacks.onScoreUpdate(score)
            }
            val hitList = mutableListOf<Meteor>()
            for (m in list) {
                val distSq = (m.x - shipX) * (m.x - shipX) + (m.y - 0.84f) * (m.y - 0.84f)
                val rad = m.r + 0.038f
                if (distSq < rad * rad) {
                    if (m.isOrb) {
                        score += 50
                        callbacks.onScoreUpdate(score)
                        callbacks.feedback.score()
                        hitList.add(m)
                    } else {
                        active = false
                        callbacks.onGameOver(score, false, "Struck by an asteroid!")
                        break
                    }
                }
            }
            list.removeAll(hitList)
            items = list
            callbacks.onStatusUpdate("Dodge rocks • Grab cyan cores")
            tick++
        }
    }

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianBg)
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    shipX = (change.position.x / size.width).coerceIn(0.08f, 0.92f)
                }
            }
    ) {
        tick.let {}
        val w = size.width; val h = size.height
        items.forEach { m ->
            val mx = m.x * w; val my = m.y * h; val mr = m.r * w
            if (m.isOrb) {
                drawCircle(NeonCyan.copy(alpha = 0.25f), mr * 1.4f, Offset(mx, my))
                drawCircle(NeonCyan, mr, Offset(mx, my))
            } else {
                drawCircle(NeonMagenta.copy(alpha = 0.22f), mr * 1.2f, Offset(mx, my))
                drawCircle(PlasmaViolet, mr, Offset(mx, my))
                drawCircle(Color.White.copy(alpha = 0.35f), mr * 0.45f, Offset(mx - mr * 0.22f, my - mr * 0.22f))
            }
        }
        val sx = shipX * w; val sy = h * 0.84f
        val path = Path().apply {
            moveTo(sx, sy - 26f); lineTo(sx - 20f, sy + 20f); lineTo(sx + 20f, sy + 20f); close()
        }
        drawPath(path, AcidMint)
    }
}

// 8. LANE RACER
private data class RoadObj(val lane: Int, val y: Float, val isCoin: Boolean)

@Composable
fun LaneRacerGame(callbacks: GameSessionCallbacks) {
    var lane by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var objs by remember { mutableStateOf(emptyList<RoadObj>()) }
    var active by remember { mutableStateOf(true) }
    var tick by remember { mutableIntStateOf(0) }

    LaunchedEffect(active) {
        var frame = 0
        while (active) {
            delay(18)
            frame++
            val dt = 0.018f
            val speed = 0.56f + (score / 1000f).coerceAtMost(0.6f)
            val list = objs.map { it.copy(y = it.y + speed * dt) }.filter { it.y < 1.12f }.toMutableList()
            val gap = (34 - score / 180).coerceAtLeast(16)
            if (frame % gap == 0) {
                val coin = Random.nextFloat() < 0.35f
                list.add(RoadObj(Random.nextInt(3), -0.1f, coin))
            }
            if (frame % 10 == 0) {
                score += 5; callbacks.onScoreUpdate(score)
            }
            val collected = mutableListOf<RoadObj>()
            for (o in list) {
                if (o.lane == lane && o.y in 0.76f..0.90f) {
                    if (o.isCoin) {
                        score += 40; callbacks.onScoreUpdate(score); callbacks.feedback.score()
                        collected.add(o)
                    } else {
                        active = false
                        callbacks.onGameOver(score, false, "Crash in lane ${lane + 1}!")
                        break
                    }
                }
            }
            list.removeAll(collected)
            objs = list
            callbacks.onStatusUpdate("Tap left or right side to switch")
            tick++
        }
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(NightIndigo)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        if (active) {
                            lane = (offset.x / (size.width / 3f)).toInt().coerceIn(0, 2)
                            callbacks.feedback.tap()
                        }
                    }
                }
        ) {
            tick.let {}
            val w = size.width; val h = size.height
            val lw = w / 3f
            // Lane dividers scrolling
            val dashH = h / 10f
            val scroll = (tick * 12f) % dashH
            for (c in 1..2) {
                for (i in -1..10) {
                    drawRect(NeonCyan.copy(alpha = 0.25f), Offset(c * lw - 2f, i * dashH + scroll), Size(4f, dashH * 0.55f))
                }
            }
            objs.forEach { o ->
                val cx = o.lane * lw + lw / 2f
                val cy = o.y * h
                if (o.isCoin) {
                    drawCircle(CyberGold.copy(alpha = 0.3f), 30f, Offset(cx, cy))
                    drawCircle(CyberGold, 16f, Offset(cx, cy))
                } else {
                    drawRoundRect(NeonMagenta, Offset(cx - lw * 0.27f, cy - 34f), Size(lw * 0.54f, 68f), CornerRadius(14f, 14f))
                    drawRoundRect(ObsidianBg.copy(alpha = 0.55f), Offset(cx - lw * 0.19f, cy - 12f), Size(lw * 0.38f, 22f), CornerRadius(6f, 6f))
                }
            }
            // Player car
            val px = lane * lw + lw / 2f
            val py = h * 0.83f
            drawRoundRect(NeonCyan, Offset(px - lw * 0.27f, py - 38f), Size(lw * 0.54f, 76f), CornerRadius(14f, 14f))
            drawRoundRect(Color.White.copy(alpha = 0.7f), Offset(px - lw * 0.19f, py - 18f), Size(lw * 0.38f, 22f), CornerRadius(6f, 6f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NeonActionButton("◀ LEFT", { if (lane > 0) { lane--; callbacks.feedback.tap() } }, Modifier.weight(1f), NeonCyan)
            NeonActionButton("RIGHT ▶", { if (lane < 2) { lane++; callbacks.feedback.tap() } }, Modifier.weight(1f), NeonCyan)
        }
    }
}
