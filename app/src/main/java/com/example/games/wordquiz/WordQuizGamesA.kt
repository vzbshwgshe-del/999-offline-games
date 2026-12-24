package com.example.games.wordquiz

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
import com.example.ui.theme.HighSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NightIndigo
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextOnNeon
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.random.Random

// 27. WORD GUESS (5-letter deduction)
@Composable
fun WordGuessGame(callbacks: GameSessionCallbacks) {
    val target = remember { OfflineContent.words5.random() }
    var guesses by remember { mutableStateOf<List<String>>(emptyList()) }
    var current by remember { mutableStateOf("") }
    var finished by remember { mutableStateOf(false) }

    fun keyColor(ch: Char): Color {
        var best = ElevatedSlate
        for (g in guesses) {
            g.forEachIndexed { i, c ->
                if (c == ch) {
                    if (target[i] == ch) return AcidMint
                    if (ch in target) best = CyberGold
                    else if (best == ElevatedSlate) best = ObsidianBg
                }
            }
        }
        return best
    }

    fun submit() {
        if (finished || current.length != 5) return
        val next = guesses + current
        guesses = next
        if (current == target) {
            finished = true
            val pts = (7 - next.size) * 100
            callbacks.onScoreUpdate(pts)
            callbacks.onGameOver(pts, true, "Guessed '$target' in ${next.size}/6 tries!")
        } else if (next.size >= 6) {
            finished = true
            callbacks.onGameOver(0, false, "The secret word was $target.")
        } else {
            callbacks.feedback.flip()
            callbacks.onScoreUpdate(next.size * 10)
            callbacks.onStatusUpdate("Attempt ${next.size + 1} / 6")
        }
        current = ""
    }

    val rows = listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")

    Column(
        modifier = Modifier.fillMaxSize().padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth(0.88f)) {
            for (r in 0 until 6) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val word = when {
                        r < guesses.size -> guesses[r]
                        r == guesses.size -> current
                        else -> ""
                    }
                    val submitted = r < guesses.size
                    for (c in 0 until 5) {
                        val ch = word.getOrNull(c)
                        val bg = when {
                            !submitted -> NightIndigo
                            ch == target[c] -> AcidMint
                            ch != null && ch in target -> CyberGold
                            else -> HighSlate
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(bg)
                                .border(1.5.dp, if (ch != null && !submitted) AcidMint else GlassBorder, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (ch != null) {
                                Text(
                                    ch.toString(),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (submitted && (bg == AcidMint || bg == CyberGold)) TextOnNeon else TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
        // Compact on-screen keyboard
        Column(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
            rows.forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally)) {
                    row.forEach { ch ->
                        val kc = keyColor(ch)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(kc)
                                .border(1.dp, GlassBorder.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .clickable {
                                    if (!finished && current.length < 5) {
                                        current += ch; callbacks.feedback.tap()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                ch.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (kc == AcidMint || kc == CyberGold) TextOnNeon else TextPrimary
                            )
                        }
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NeonActionButton("⌫", { if (current.isNotEmpty()) current = current.dropLast(1) }, Modifier.weight(1f), CoralAlert)
                NeonActionButton("ENTER", { submit() }, Modifier.weight(2f), AcidMint, enabled = current.length == 5)
            }
        }
    }
}

// 28. HANGMAN
@Composable
fun HangmanGame(callbacks: GameSessionCallbacks) {
    val pair = remember { OfflineContent.generalWords.random() }
    val word = pair.first
    val category = pair.second
    var guessed by remember { mutableStateOf<Set<Char>>(emptySet()) }
    var misses by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    fun pick(ch: Char) {
        if (finished || ch in guessed) return
        val next = guessed + ch
        guessed = next
        if (ch in word) {
            callbacks.feedback.score()
            val revealedCount = word.count { it in next }
            callbacks.onScoreUpdate(revealedCount * 25)
            if (revealedCount == word.length) {
                finished = true
                callbacks.onGameOver((6 - misses) * 80 + word.length * 20, true, "Saved '$word'!")
            }
        } else {
            misses++
            callbacks.feedback.error()
            if (misses >= 6) {
                finished = true
                callbacks.onGameOver(0, false, "The word was $word.")
            }
        }
        callbacks.onStatusUpdate("Hint: $category • Shield: ${6 - misses}/6")
    }

    val letters = ('A'..'Z').toList()

    Column(
        modifier = Modifier.fillMaxSize().padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("CATEGORY: ${category.uppercase()}", style = MaterialTheme.typography.labelLarge, color = AcidMint)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(6) { i ->
                    Box(
                        modifier = Modifier
                            .size(width = 34.dp, height = 10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(if (i < 6 - misses) AcidMint else CoralAlert.copy(alpha = 0.25f))
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                word.forEach { ch ->
                    val show = ch in guessed || finished
                    Box(
                        modifier = Modifier
                            .size(width = 34.dp, height = 46.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(NightIndigo)
                            .border(1.5.dp, if (show) AcidMint else GlassBorder, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (show) ch.toString() else "_",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (ch in guessed) AcidMint else CoralAlert
                        )
                    }
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            letters.chunked(7).forEach { chunk ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)) {
                    chunk.forEach { ch ->
                        val used = ch in guessed
                        val good = used && ch in word
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        good -> AcidMint
                                        used -> CoralAlert.copy(alpha = 0.25f)
                                        else -> ElevatedSlate
                                    }
                                )
                                .border(1.dp, if (used) Color.Transparent else GlassBorder, RoundedCornerShape(10.dp))
                                .clickable(enabled = !used && !finished) { pick(ch) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                ch.toString(),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (good) TextOnNeon else if (used) TextSecondary else TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

// 29. WORD SCRAMBLE
@Composable
fun WordScrambleGame(callbacks: GameSessionCallbacks) {
    val pool = remember { OfflineContent.generalWords.shuffled() }
    var round by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(60) }
    var active by remember { mutableStateOf(true) }
    val targetPair = pool[round % pool.size]
    val target = targetPair.first
    val scrambled = remember(round) {
        var s = target.toList().shuffled()
        if (s.joinToString("") == target) s = s.reversed()
        s
    }
    var pickedIndices by remember(round) { mutableStateOf<List<Int>>(emptyList()) }

    LaunchedEffect(active) {
        while (active && timeLeft > 0) {
            delay(1000)
            timeLeft--
            callbacks.onStatusUpdate("Time: ${timeLeft}s • Word ${round + 1}")
        }
        if (active) {
            active = false
            callbacks.onGameOver(score, score >= 150, "Unscrambled $round words!")
        }
    }

    fun tapTile(i: Int) {
        if (!active || i in pickedIndices) return
        val next = pickedIndices + i
        pickedIndices = next
        callbacks.feedback.tap()
        if (next.size == target.length) {
            val guess = next.map { scrambled[it] }.joinToString("")
            if (guess == target) {
                score += target.length * 20
                callbacks.onScoreUpdate(score)
                callbacks.feedback.match()
                round++
            } else {
                callbacks.feedback.error()
                pickedIndices = emptyList()
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text("CLUE: ${targetPair.second.uppercase()}", style = MaterialTheme.typography.labelLarge, color = AcidMint)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            target.indices.forEach { slot ->
                val ch = pickedIndices.getOrNull(slot)?.let { scrambled[it] }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(NightIndigo)
                        .border(2.dp, if (ch != null) AcidMint else GlassBorder, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(ch?.toString() ?: "", style = MaterialTheme.typography.titleLarge, color = AcidMint)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            scrambled.forEachIndexed { idx, ch ->
                val used = idx in pickedIndices
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (used) ObsidianBg else ElevatedSlate)
                        .border(1.5.dp, if (used) GlassBorder.copy(alpha = 0.2f) else NeonCyan, RoundedCornerShape(12.dp))
                        .clickable(enabled = !used) { tapTile(idx) },
                    contentAlignment = Alignment.Center
                ) {
                    if (!used) Text(ch.toString(), style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NeonActionButton("Clear", { pickedIndices = emptyList(); callbacks.feedback.tap() }, Modifier.weight(1f), CyberGold)
            NeonActionButton("Skip", { round++; callbacks.feedback.flip() }, Modifier.weight(1f), NeonMagenta)
        }
    }
}

// 30. WORD SEARCH
@Composable
fun WordSearchGame(callbacks: GameSessionCallbacks) {
    val size = 7
    val words = remember { listOf("NEON", "GAME", "STAR", "CODE", "PLAY") }
    val (grid, wordCells) = remember {
        val g = Array(size) { CharArray(size) { ' ' } }
        val locs = mutableMapOf<String, Set<Int>>()
        val dirs = listOf(0 to 1, 1 to 0, 1 to 1)
        for (word in words) {
            var placed = false
            var attempts = 0
            while (!placed && attempts++ < 100) {
                val (dr, dc) = dirs.random()
                val r = Random.nextInt(size)
                val c = Random.nextInt(size)
                val er = r + dr * (word.length - 1)
                val ec = c + dc * (word.length - 1)
                if (er !in 0 until size || ec !in 0 until size) continue
                val fits = word.indices.all { k ->
                    val ch = g[r + dr * k][c + dc * k]
                    ch == ' ' || ch == word[k]
                }
                if (fits) {
                    val cells = mutableSetOf<Int>()
                    word.indices.forEach { k ->
                        g[r + dr * k][c + dc * k] = word[k]
                        cells.add((r + dr * k) * size + (c + dc * k))
                    }
                    locs[word] = cells
                    placed = true
                }
            }
        }
        val flat = buildList {
            for (r in 0 until size) for (c in 0 until size) {
                add(if (g[r][c] == ' ') ('A'..'Z').random() else g[r][c])
            }
        }
        flat to locs
    }

    var foundWords by remember { mutableStateOf<Set<String>>(emptySet()) }
    var foundCells by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var startCell by remember { mutableIntStateOf(-1) }

    fun tapCell(idx: Int) {
        if (startCell == -1) {
            startCell = idx; callbacks.feedback.tap(); return
        }
        val r1 = startCell / size; val c1 = startCell % size
        val r2 = idx / size; val c2 = idx % size
        val dr = (r2 - r1).coerceIn(-1, 1)
        val dc = (c2 - c1).coerceIn(-1, 1)
        if ((r1 != r2 && c1 != c2 && kotlin.math.abs(r2 - r1) != kotlin.math.abs(c2 - c1)) || (r1 == r2 && c1 == c2)) {
            startCell = idx; callbacks.feedback.tap(); return
        }
        val path = mutableListOf<Int>()
        var cr = r1; var cc = c1
        while (true) {
            path.add(cr * size + cc)
            if (cr == r2 && cc == c2) break
            cr += dr; cc += dc
        }
        val forward = path.map { grid[it] }.joinToString("")
        val backward = forward.reversed()
        val matchWord = words.firstOrNull { it !in foundWords && (it == forward || it == backward) }
        if (matchWord != null) {
            foundWords = foundWords + matchWord
            foundCells = foundCells + path
            val pts = foundWords.size * 100
            callbacks.onScoreUpdate(pts)
            callbacks.feedback.match()
            callbacks.onStatusUpdate("Found ${foundWords.size}/${words.size}: $matchWord!")
            if (foundWords.size == words.size) {
                callbacks.onGameOver(pts + 150, true, "Discovered every hidden word!")
            }
        } else {
            callbacks.feedback.error()
        }
        startCell = -1
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            words.forEach { w ->
                val done = w in foundWords
                Text(
                    w,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                    color = if (done) AcidMint else TextSecondary
                )
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth(0.96f).aspectRatio(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (r in 0 until size) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (c in 0 until size) {
                        val idx = r * size + c
                        val isFound = idx in foundCells
                        val isStart = idx == startCell
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    when {
                                        isStart -> NeonCyan
                                        isFound -> AcidMint.copy(alpha = 0.28f)
                                        else -> NightIndigo
                                    }
                                )
                                .border(1.dp, if (isFound) AcidMint else GlassBorder, RoundedCornerShape(8.dp))
                                .clickable { tapCell(idx) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                grid[idx].toString(),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isStart) TextOnNeon else if (isFound) AcidMint else TextPrimary
                            )
                        }
                    }
                }
            }
        }
        Text(
            "Tap start letter, then end letter",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}
