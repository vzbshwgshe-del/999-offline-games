package com.example.games.wordquiz

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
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
import com.example.ui.theme.TextOnNeon
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.random.Random

// 31. ANAGRAM BLITZ
@Composable
fun AnagramBlitzGame(callbacks: GameSessionCallbacks) {
    val puzzle = remember { OfflineContent.anagramSets.random() }
    val letters = remember(puzzle) { puzzle.letters.toList().shuffled() }
    var picked by remember { mutableStateOf<List<Int>>(emptyList()) }
    var found by remember { mutableStateOf<Set<String>>(emptySet()) }
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(60) }
    var active by remember { mutableStateOf(true) }

    LaunchedEffect(active) {
        while (active && timeLeft > 0) {
            delay(1000); timeLeft--
            callbacks.onStatusUpdate("Time: ${timeLeft}s • Found: ${found.size}")
        }
        if (active) {
            active = false
            callbacks.onGameOver(score, found.size >= 4, "Built ${found.size} valid words!")
        }
    }

    val currentWord = picked.map { letters[it] }.joinToString("")

    fun submit() {
        if (!active || currentWord.length < 3) return
        if (currentWord in puzzle.validWords && currentWord !in found) {
            found = found + currentWord
            score += currentWord.length * 25
            callbacks.onScoreUpdate(score)
            callbacks.feedback.match()
        } else {
            callbacks.feedback.error()
        }
        picked = emptyList()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Build 3+ letter words", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Box(
                modifier = Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(14.dp))
                    .background(NightIndigo).border(1.5.dp, AcidMint, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (currentWord.isEmpty()) "TAP LETTERS BELOW" else currentWord,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (currentWord.isEmpty()) TextSecondary else AcidMint
                )
            }
            Text(
                if (found.isEmpty()) "Found: none yet" else "Found: ${found.joinToString(", ")}",
                style = MaterialTheme.typography.bodySmall,
                color = NeonCyan,
                textAlign = TextAlign.Center
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
            letters.forEachIndexed { idx, ch ->
                val used = idx in picked
                Box(
                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp))
                        .background(if (used) NightIndigo else ElevatedSlate)
                        .border(1.5.dp, if (used) GlassBorder.copy(alpha = 0.2f) else AcidMint, RoundedCornerShape(12.dp))
                        .clickable(enabled = !used) { picked = picked + idx; callbacks.feedback.tap() },
                    contentAlignment = Alignment.Center
                ) {
                    if (!used) Text(ch.toString(), style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NeonActionButton("Clear", { picked = emptyList() }, Modifier.weight(1f), CyberGold)
            NeonActionButton("Submit", { submit() }, Modifier.weight(2f), AcidMint, enabled = currentWord.length >= 3)
        }
    }
}

// 32. SPELLING BEE
@Composable
fun SpellingBeeGame(callbacks: GameSessionCallbacks) {
    val puzzle = remember { OfflineContent.beeSets.random() }
    val center = puzzle.center
    val outer = remember(puzzle) { puzzle.letters.toList().filter { it != center }.distinct().take(6) }
    var word by remember { mutableStateOf("") }
    var found by remember { mutableStateOf<Set<String>>(emptySet()) }
    var score by remember { mutableIntStateOf(0) }

    fun submit() {
        if (word.length < 3 || center !in word) { callbacks.feedback.error(); word = ""; return }
        if (word in puzzle.validWords && word !in found) {
            found = found + word
            score += if (word.length >= 6) word.length * 40 else word.length * 20
            callbacks.onScoreUpdate(score)
            callbacks.feedback.match()
            callbacks.onStatusUpdate("Found ${found.size}/${puzzle.validWords.size} words!")
            if (found.size >= 8) {
                callbacks.onGameOver(score + 200, true, "Spelling Bee Champion! ${found.size} words!")
            }
        } else {
            callbacks.feedback.error()
        }
        word = ""
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Must include center letter '$center'", style = MaterialTheme.typography.bodyMedium, color = CyberGold)
            Box(
                modifier = Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(14.dp))
                    .background(NightIndigo).border(1.5.dp, CyberGold, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(word.ifEmpty { "SPELL A WORD" }, style = MaterialTheme.typography.titleLarge, color = if (word.isEmpty()) TextSecondary else TextPrimary)
            }
            Text(
                if (found.isEmpty()) "Goal: find 8 words" else found.joinToString(" • "),
                style = MaterialTheme.typography.bodySmall,
                color = AcidMint,
                textAlign = TextAlign.Center
            )
        }
        // Center + Outer cluster
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                outer.take(2).forEach { HexBtn(it, false) { word += it; callbacks.feedback.tap() } }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                outer.getOrNull(2)?.let { HexBtn(it, false) { word += it; callbacks.feedback.tap() } }
                HexBtn(center, true) { word += center; callbacks.feedback.tap() }
                outer.getOrNull(3)?.let { HexBtn(it, false) { word += it; callbacks.feedback.tap() } }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                outer.drop(4).take(2).forEach { HexBtn(it, false) { word += it; callbacks.feedback.tap() } }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NeonActionButton("⌫", { if (word.isNotEmpty()) word = word.dropLast(1) }, Modifier.weight(1f), CoralAlert)
            NeonActionButton("ENTER", { submit() }, Modifier.weight(2f), CyberGold, enabled = word.length >= 3)
            NeonActionButton("Finish", { callbacks.onGameOver(score, found.size >= 4, "Found ${found.size} words!") }, Modifier.weight(1f), AcidMint)
        }
    }
}

@Composable
private fun HexBtn(letter: Char, isCenter: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(62.dp)
            .clip(CircleShape)
            .background(if (isCenter) CyberGold else ElevatedSlate)
            .border(2.dp, if (isCenter) Color.White else GlassBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            letter.toString(),
            style = MaterialTheme.typography.headlineSmall,
            color = if (isCenter) TextOnNeon else TextPrimary
        )
    }
}

// 33. MATH SPRINT
@Composable
fun MathSprintGame(callbacks: GameSessionCallbacks) {
    data class Eq(val text: String, val answer: Int, val choices: List<Int>)
    fun makeEq(lvl: Int): Eq {
        val op = Random.nextInt(3)
        val a = Random.nextInt(2, 10 + lvl * 2)
        val b = Random.nextInt(2, 9 + lvl)
        val (txt, ans) = when (op) {
            0 -> "$a + $b = ?" to (a + b)
            1 -> "${a + b} − $a = ?" to b
            else -> "$a × $b = ?" to (a * b)
        }
        val opts = mutableSetOf(ans)
        while (opts.size < 4) {
            val delta = Random.nextInt(-10, 11)
            opts.add(ans + if (delta == 0) 1 else delta)
        }
        return Eq(txt, ans, opts.shuffled())
    }

    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(45) }
    var eq by remember { mutableStateOf(makeEq(1)) }
    var active by remember { mutableStateOf(true) }

    LaunchedEffect(active) {
        while (active && timeLeft > 0) {
            delay(1000); timeLeft--
            callbacks.onStatusUpdate("Time: ${timeLeft}s • Streak: $streak")
        }
        if (active) {
            active = false
            callbacks.onGameOver(score, score >= 200, "Final score: $score points!")
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            eq.text,
            style = MaterialTheme.typography.displaySmall,
            color = AcidMint
        )
        Spacer(Modifier.height(34.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            eq.choices.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { opt ->
                        NeonActionButton(
                            text = opt.toString(),
                            accent = NeonCyan,
                            modifier = Modifier.weight(1f).height(64.dp),
                            onClick = {
                                if (!active) return@NeonActionButton
                                if (opt == eq.answer) {
                                    streak++
                                    score += 20 + streak.coerceAtMost(6) * 5
                                    callbacks.onScoreUpdate(score)
                                    callbacks.feedback.score()
                                } else {
                                    streak = 0
                                    callbacks.feedback.error()
                                }
                                eq = makeEq(1 + score / 150)
                            }
                        )
                    }
                }
            }
        }
    }
}

// 34. TRIVIA CHALLENGE
@Composable
fun TriviaChallengeGame(callbacks: GameSessionCallbacks) {
    val questions = remember { OfflineContent.triviaQuestions.shuffled().take(10) }
    var idx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var picked by remember { mutableIntStateOf(-1) }
    val q = questions[idx]

    LaunchedEffect(picked) {
        if (picked != -1) {
            delay(850)
            if (idx < questions.lastIndex) {
                idx++
                picked = -1
            } else {
                callbacks.onGameOver(score, score >= 600, "Answered ${score / 100}/10 correctly!")
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Text(
                "${q.category.uppercase()} • Q${idx + 1}/${questions.size}",
                style = MaterialTheme.typography.labelLarge,
                color = AcidMint
            )
            Box(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                    .background(NightIndigo).border(1.5.dp, GlassBorder, RoundedCornerShape(18.dp)).padding(20.dp)
            ) {
                Text(q.question, style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            q.options.forEachIndexed { i, opt ->
                val bg = when {
                    picked == -1 -> ElevatedSlate
                    i == q.answerIndex -> AcidMint
                    i == picked -> CoralAlert
                    else -> NightIndigo
                }
                val fg = if (picked != -1 && (i == q.answerIndex || i == picked)) TextOnNeon else TextPrimary
                Box(
                    modifier = Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(14.dp))
                        .background(bg).border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
                        .clickable(enabled = picked == -1) {
                            picked = i
                            if (i == q.answerIndex) {
                                score += 100
                                callbacks.onScoreUpdate(score)
                                callbacks.feedback.match()
                            } else {
                                callbacks.feedback.error()
                            }
                        }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(opt, style = MaterialTheme.typography.titleMedium, color = fg)
                }
            }
        }
    }
}
