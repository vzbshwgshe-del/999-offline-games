package com.example.games.arcade

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.games.DPadControl
import com.example.games.GameSessionCallbacks
import com.example.ui.theme.AcidMint
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NightIndigo
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlasmaViolet
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// 1. SNAKE
@Composable
fun SnakeGame(callbacks: GameSessionCallbacks) {
    val grid = 16
    var snake by remember { mutableStateOf(listOf(8 to 8, 7 to 8, 6 to 8)) }
    var dir by remember { mutableStateOf(1 to 0) }
    var pendingDir by remember { mutableStateOf(1 to 0) }
    var food by remember { mutableStateOf(12 to 8) }
    var score by remember { mutableIntStateOf(0) }
    var alive by remember { mutableStateOf(true) }

    fun setDir(d: Pair<Int, Int>) {
        if (d.first != -dir.first || d.second != -dir.second) {
            pendingDir = d
            callbacks.feedback.tap()
        }
    }

    LaunchedEffect(alive) {
        callbacks.onStatusUpdate("Swipe or use arrows")
        while (alive) {
            val speed = (190L - (score / 10) * 6L).coerceAtLeast(85L)
            delay(speed)
            dir = pendingDir
            val head = snake.first()
            val next = (head.first + dir.first) to (head.second + dir.second)
            if (next.first !in 0 until grid || next.second !in 0 until grid || snake.contains(next)) {
                alive = false
                callbacks.onGameOver(score, false, "Length reached ${snake.size}")
                break
            }
            val newSnake = mutableListOf(next)
            newSnake.addAll(snake)
            if (next == food) {
                score += 10
                callbacks.onScoreUpdate(score)
                callbacks.feedback.score()
                val empties = buildList {
                    for (x in 0 until grid) for (y in 0 until grid) {
                        if (!newSnake.contains(x to y)) add(x to y)
                    }
                }
                if (empties.isEmpty()) {
                    alive = false
                    callbacks.onGameOver(score + 500, true, "Board conquered!")
                } else {
                    food = empties.random()
                }
            } else {
                newSnake.removeAt(newSnake.lastIndex)
            }
            snake = newSnake
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            var dragX by remember { mutableFloatStateOf(0f) }
            var dragY by remember { mutableFloatStateOf(0f) }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(NightIndigo)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { dragX = 0f; dragY = 0f },
                            onDragEnd = {
                                if (abs(dragX) > abs(dragY) && abs(dragX) > 20f) {
                                    setDir(if (dragX > 0) 1 to 0 else -1 to 0)
                                } else if (abs(dragY) > 20f) {
                                    setDir(if (dragY > 0) 0 to 1 else 0 to -1)
                                }
                            }
                        ) { _, dragAmount ->
                            dragX += dragAmount.x
                            dragY += dragAmount.y
                        }
                    }
            ) {
                val cell = size.width / grid
                for (i in 1 until grid) {
                    drawLine(GlassBorder.copy(alpha = 0.22f), Offset(i * cell, 0f), Offset(i * cell, size.height), 1f)
                    drawLine(GlassBorder.copy(alpha = 0.22f), Offset(0f, i * cell), Offset(size.width, i * cell), 1f)
                }
                // Food glow
                val fx = (food.first + 0.5f) * cell
                val fy = (food.second + 0.5f) * cell
                drawCircle(NeonMagenta.copy(alpha = 0.28f), cell * 0.6f, Offset(fx, fy))
                drawCircle(NeonMagenta, cell * 0.34f, Offset(fx, fy))
                // Snake segments
                snake.forEachIndexed { idx, (x, y) ->
                    val alpha = (1f - idx * 0.025f).coerceAtLeast(0.45f)
                    val color = if (idx == 0) AcidMint else NeonCyan.copy(alpha = alpha)
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(x * cell + 2f, y * cell + 2f),
                        size = Size(cell - 4f, cell - 4f),
                        cornerRadius = CornerRadius(cell * 0.25f, cell * 0.25f)
                    )
                }
            }
        }
        DPadControl(
            onUp = { setDir(0 to -1) },
            onDown = { setDir(0 to 1) },
            onLeft = { setDir(-1 to 0) },
            onRight = { setDir(1 to 0) },
            accentColor = NeonCyan
        )
    }
}

// 2. BRICK BREAKER
private data class Brick(val col: Int, val row: Int, var hp: Int, val color: Color)

@Composable
fun BrickBreakerGame(callbacks: GameSessionCallbacks) {
    val cols = 7
    val rows = 5
    var level by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var lives by remember { mutableIntStateOf(3) }
    var paddleX by remember { mutableFloatStateOf(0.5f) }
    var ballX by remember { mutableFloatStateOf(0.5f) }
    var ballY by remember { mutableFloatStateOf(0.75f) }
    var vx by remember { mutableFloatStateOf(0.42f) }
    var vy by remember { mutableFloatStateOf(-0.62f) }
    var active by remember { mutableStateOf(true) }
    var tick by remember { mutableIntStateOf(0) }

    val rowColors = listOf(NeonMagenta, PlasmaViolet, CyberGold, NeonCyan, AcidMint)
    val bricks = remember {
        mutableStateOf(
            buildList {
                for (r in 0 until rows) for (c in 0 until cols) {
                    add(Brick(c, r, if (r == 0) 2 else 1, rowColors[r % rowColors.size]))
                }
            }
        )
    }

    LaunchedEffect(active) {
        while (active) {
            delay(16)
            val dt = 0.016f
            var nx = ballX + vx * dt
            var ny = ballY + vy * dt
            if (nx < 0.03f) {
                nx = 0.03f; vx = abs(vx); callbacks.feedback.bounce()
            } else if (nx > 0.97f) {
                nx = 0.97f; vx = -abs(vx); callbacks.feedback.bounce()
            }
            if (ny < 0.03f) {
                ny = 0.03f; vy = abs(vy); callbacks.feedback.bounce()
            }
            // Paddle check
            val paddleW = 0.24f
            if (vy > 0 && ny >= 0.87f && ny <= 0.91f && nx in (paddleX - paddleW / 2 - 0.02f)..(paddleX + paddleW / 2 + 0.02f)) {
                val offset = (nx - paddleX) / (paddleW / 2)
                vx = (offset * 0.72f).coerceIn(-0.78f, 0.78f)
                vy = -(0.62f + level * 0.05f)
                ny = 0.87f
                callbacks.feedback.bounce()
            }
            // Brick check
            val brickW = 1f / cols
            val brickH = 0.058f
            val topPad = 0.08f
            val hitBrick = bricks.value.firstOrNull { b ->
                val bx = b.col * brickW
                val by = topPad + b.row * brickH
                nx in bx..(bx + brickW) && ny in by..(by + brickH)
            }
            if (hitBrick != null) {
                vy = -vy
                val remaining = bricks.value.mapNotNull { b ->
                    if (b === hitBrick) {
                        if (b.hp > 1) b.copy(hp = b.hp - 1) else null
                    } else b
                }
                bricks.value = remaining
                score += 20
                callbacks.onScoreUpdate(score)
                callbacks.feedback.hit()
                if (remaining.isEmpty()) {
                    level++
                    score += 100
                    callbacks.onScoreUpdate(score)
                    callbacks.feedback.win()
                    bricks.value = buildList {
                        for (r in 0 until rows) for (c in 0 until cols) {
                            add(Brick(c, r, if (r < level.coerceAtMost(3)) 2 else 1, rowColors[(r + level) % rowColors.size]))
                        }
                    }
                    nx = 0.5f; ny = 0.75f; vy = -(0.62f + level * 0.05f)
                }
            }
            if (ny > 0.98f) {
                lives--
                callbacks.feedback.error()
                if (lives <= 0) {
                    active = false
                    callbacks.onGameOver(score, false, "Reached Level $level")
                } else {
                    nx = paddleX; ny = 0.80f; vx = 0.42f * (if (Random.nextBoolean()) 1 else -1)
                    vy = -(0.62f + level * 0.05f)
                }
            }
            ballX = nx; ballY = ny
            callbacks.onStatusUpdate("Lvl $level • Lives: $lives")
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
                    paddleX = (change.position.x / size.width).coerceIn(0.12f, 0.88f)
                }
            }
    ) {
        tick.let {}
        val w = size.width
        val h = size.height
        val brickW = w / cols
        val brickH = h * 0.058f
        val topPad = h * 0.08f
        bricks.value.forEach { b ->
            drawRoundRect(
                color = if (b.hp > 1) b.color else b.color.copy(alpha = 0.78f),
                topLeft = Offset(b.col * brickW + 3f, topPad + b.row * brickH + 3f),
                size = Size(brickW - 6f, brickH - 6f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            if (b.hp > 1) {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.65f),
                    topLeft = Offset(b.col * brickW + 4f, topPad + b.row * brickH + 4f),
                    size = Size(brickW - 8f, brickH - 8f),
                    cornerRadius = CornerRadius(6f, 6f),
                    style = Stroke(2f)
                )
            }
        }
        // Paddle
        val pw = w * 0.24f
        drawRoundRect(
            color = NeonCyan,
            topLeft = Offset(paddleX * w - pw / 2f, h * 0.89f),
            size = Size(pw, 18f),
            cornerRadius = CornerRadius(9f, 9f)
        )
        // Ball
        drawCircle(NeonMagenta.copy(alpha = 0.35f), 20f, Offset(ballX * w, ballY * h))
        drawCircle(Color.White, 11f, Offset(ballX * w, ballY * h))
    }
}

// 3. FLAPPY NEON
private data class Gate(val x: Float, val gapY: Float, var passed: Boolean = false)

@Composable
fun FlappyNeonGame(callbacks: GameSessionCallbacks) {
    var birdY by remember { mutableFloatStateOf(0.45f) }
    var vel by remember { mutableFloatStateOf(0f) }
    var started by remember { mutableStateOf(false) }
    var active by remember { mutableStateOf(true) }
    var score by remember { mutableIntStateOf(0) }
    var gates by remember {
        mutableStateOf(listOf(Gate(0.95f, 0.42f), Gate(1.48f, 0.56f), Gate(2.0f, 0.34f)))
    }
    var tick by remember { mutableIntStateOf(0) }
    val gapSize = 0.27f

    LaunchedEffect(active, started) {
        if (!started) {
            callbacks.onStatusUpdate("Tap to fly!")
            return@LaunchedEffect
        }
        callbacks.onStatusUpdate("Thread the laser gates")
        while (active) {
            delay(16)
            val dt = 0.016f
            vel += 1.48f * dt
            birdY += vel * dt
            if (birdY < 0.03f || birdY > 0.96f) {
                active = false
                callbacks.onGameOver(score, false, "Passed $score laser gates")
                break
            }
            var newScore = score
            val nextGates = gates.map { g ->
                val nx = g.x - 0.34f * dt
                var passed = g.passed
                if (!passed && nx < 0.22f) {
                    passed = true
                    newScore++
                    callbacks.onScoreUpdate(newScore)
                    callbacks.feedback.score()
                }
                g.copy(x = nx, passed = passed)
            }.toMutableList()
            score = newScore
            if (nextGates.first().x < -0.15f) {
                nextGates.removeAt(0)
                val lastX = nextGates.last().x
                nextGates.add(Gate(lastX + 0.53f, Random.nextFloat() * 0.46f + 0.26f))
            }
            val hit = nextGates.any { g ->
                g.x in 0.16f..0.28f && (birdY - 0.025f < g.gapY - gapSize / 2 || birdY + 0.025f > g.gapY + gapSize / 2)
            }
            gates = nextGates
            if (hit) {
                active = false
                callbacks.onGameOver(score, false, "Hit a laser gate!")
            }
            tick++
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(14.dp))
            .background(NightIndigo)
            .pointerInput(Unit) {
                detectTapGestures {
                    if (active) {
                        started = true
                        vel = -0.56f
                        callbacks.feedback.bounce()
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            tick.let {}
            val w = size.width
            val h = size.height
            gates.forEach { g ->
                val gx = g.x * w
                val pw = w * 0.10f
                val topH = (g.gapY - gapSize / 2) * h
                val botY = (g.gapY + gapSize / 2) * h
                drawRoundRect(PlasmaViolet.copy(alpha = 0.85f), Offset(gx, 0f), Size(pw, topH), CornerRadius(8f, 8f))
                drawRoundRect(PlasmaViolet.copy(alpha = 0.85f), Offset(gx, botY), Size(pw, h - botY), CornerRadius(8f, 8f))
                drawRect(NeonMagenta, Offset(gx - 4f, topH - 8f), Size(pw + 8f, 8f))
                drawRect(NeonMagenta, Offset(gx - 4f, botY), Size(pw + 8f, 8f))
            }
            val bx = w * 0.22f
            val by = birdY * h
            drawCircle(NeonCyan.copy(alpha = 0.3f), 34f, Offset(bx, by))
            drawCircle(NeonCyan, 20f, Offset(bx, by))
            drawCircle(Color.White, 8f, Offset(bx + 6f, by - 5f))
        }
        if (!started) {
            Text(
                "TAP ANYWHERE TO LAUNCH",
                style = MaterialTheme.typography.labelLarge,
                color = NeonCyan,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 36.dp)
            )
        }
    }
}

// 4. SPACE SHOOTER
private data class Bullet(val x: Float, val y: Float)
private data class Enemy(val x: Float, val y: Float, val hp: Int, val color: Color)

@Composable
fun SpaceShooterGame(callbacks: GameSessionCallbacks) {
    var shipX by remember { mutableFloatStateOf(0.5f) }
    var score by remember { mutableIntStateOf(0) }
    var lives by remember { mutableIntStateOf(3) }
    var active by remember { mutableStateOf(true) }
    var bullets by remember { mutableStateOf(emptyList<Bullet>()) }
    var enemies by remember { mutableStateOf(emptyList<Enemy>()) }
    var tick by remember { mutableIntStateOf(0) }

    LaunchedEffect(active) {
        var frame = 0
        while (active) {
            delay(20)
            frame++
            val dt = 0.02f
            val bList = bullets.map { it.copy(y = it.y - 1.1f * dt) }.filter { it.y > 0f }.toMutableList()
            if (frame % 9 == 0) {
                bList.add(Bullet(shipX, 0.84f))
                if (frame % 27 == 0) callbacks.feedback.laser()
            }
            val eList = enemies.map { it.copy(y = it.y + (0.14f + score / 1500f) * dt) }.toMutableList()
            val spawnEvery = (42 - score / 150).coerceAtLeast(18)
            if (frame % spawnEvery == 0) {
                val color = listOf(NeonMagenta, CyberGold, PlasmaViolet).random()
                eList.add(Enemy(Random.nextFloat() * 0.8f + 0.1f, -0.04f, if (Random.nextFloat() < 0.25f) 2 else 1, color))
            }
            // Collisions
            val deadB = mutableSetOf<Int>()
            val deadE = mutableSetOf<Int>()
            val updatedE = eList.toMutableList()
            for (bi in bList.indices) {
                for (ei in updatedE.indices) {
                    if (ei in deadE) continue
                    val b = bList[bi]
                    val e = updatedE[ei]
                    if (abs(b.x - e.x) < 0.065f && abs(b.y - e.y) < 0.055f) {
                        deadB.add(bi)
                        val nhp = e.hp - 1
                        if (nhp <= 0) {
                            deadE.add(ei)
                            score += 25
                            callbacks.onScoreUpdate(score)
                            callbacks.feedback.hit()
                        } else {
                            updatedE[ei] = e.copy(hp = nhp)
                        }
                        break
                    }
                }
            }
            val survivedE = updatedE.filterIndexed { i, _ -> i !in deadE }.toMutableList()
            val leaked = survivedE.count { it.y > 0.92f }
            if (leaked > 0) {
                lives -= leaked
                survivedE.removeAll { it.y > 0.92f }
                callbacks.feedback.error()
                if (lives <= 0) {
                    active = false
                    callbacks.onGameOver(score, false, "Fleet breached defenses!")
                }
            }
            bullets = bList.filterIndexed { i, _ -> i !in deadB }
            enemies = survivedE
            callbacks.onStatusUpdate("Shields: ${lives.coerceAtLeast(0)}")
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
        val w = size.width
        val h = size.height
        // Subtle starfield
        for (i in 0..24) {
            val sx = ((i * 73) % 100) / 100f * w
            val sy = (((i * 41) + tick * 2) % 100) / 100f * h
            drawCircle(TextSecondary.copy(alpha = 0.25f), 2f, Offset(sx, sy))
        }
        bullets.forEach { b ->
            drawRoundRect(AcidMint, Offset(b.x * w - 4f, b.y * h - 14f), Size(8f, 22f), CornerRadius(4f, 4f))
        }
        enemies.forEach { e ->
            val ex = e.x * w
            val ey = e.y * h
            drawCircle(e.color.copy(alpha = 0.25f), 32f, Offset(ex, ey))
            drawRoundRect(e.color, Offset(ex - 22f, ey - 16f), Size(44f, 32f), CornerRadius(10f, 10f))
            if (e.hp > 1) {
                drawRoundRect(Color.White.copy(alpha = 0.7f), Offset(ex - 22f, ey - 16f), Size(44f, 32f), CornerRadius(10f, 10f), style = Stroke(3f))
            }
        }
        // Starfighter triangle
        val sx = shipX * w
        val sy = h * 0.88f
        val path = Path().apply {
            moveTo(sx, sy - 28f)
            lineTo(sx - 24f, sy + 20f)
            lineTo(sx, sy + 10f)
            lineTo(sx + 24f, sy + 20f)
            close()
        }
        drawPath(path, NeonCyan)
    }
}
