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
import com.example.ui.theme.PlasmaViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.random.Random

// 35. MISSING LETTER
@Composable
fun MissingLetterGame(callbacks: GameSessionCallbacks) {
    val words = remember { OfflineContent.words5.shuffled().take(12) }
    var idx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }

    val word = words[idx]
    val hidePos = remember(idx) { Random.nextInt(word.length) }
    val correct = word[hidePos]
    val options = remember(idx) {
        val s = mutableSetOf(correct)
        while (s.size < 4) s.add(('A'..'Z').random())
        s.shuffled()
    }
    val masked = word.mapIndexed { i, ch -> if (i == hidePos) '_' else ch }.joinToString(" ")

    Column(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text("WORD ${idx + 1} / ${words.size}", style = MaterialTheme.typography.labelLarge, color = AcidMint)
        Text(masked, style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            options.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { ch ->
                        NeonActionButton(
                            text = ch.toString(),
                            accent = NeonCyan,
                            modifier = Modifier.weight(1f).height(64.dp),
                            onClick = {
                                if (ch == correct) {
                                    streak++
                                    score += 50 + streak * 10
                                    callbacks.onScoreUpdate(score)
                                    callbacks.feedback.score()
                                } else {
                                    streak = 0
                                    callbacks.feedback.error()
                                }
                                callbacks.onStatusUpdate("Streak: $streak")
                                if (idx < words.lastIndex) idx++ else callbacks.onGameOver(score, score >= 400, "Completed all 12 words!")
                            }
                        )
                    }
                }
            }
        }
    }
}

// 36. TRUE OR FALSE
@Composable
fun TrueFalseGame(callbacks: GameSessionCallbacks) {
    val facts = remember { OfflineContent.trueFalseFacts.shuffled().take(12) }
    var idx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var lives by remember { mutableIntStateOf(3) }
    var statusMsg by remember { mutableStateOf("") }

    fun answer(userVal: Boolean) {
        val correct = facts[idx].second
        if (userVal == correct) {
            score += 75
            statusMsg = "Correct!"
            callbacks.onScoreUpdate(score)
            callbacks.feedback.match()
        } else {
            lives--
            statusMsg = "Wrong!"
            callbacks.feedback.error()
        }
        callbacks.onStatusUpdate("Lives: $lives • $statusMsg")
        if (lives <= 0) {
            callbacks.onGameOver(score, false, "Ran out of lives at fact #${idx + 1}!")
        } else if (idx >= facts.lastIndex) {
            callbacks.onGameOver(score + lives * 50, true, "Cleared all 12 facts!")
        } else {
            idx++
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text("FACT ${idx + 1} / ${facts.size} • LIVES: $lives", style = MaterialTheme.typography.labelLarge, color = AcidMint)
        Box(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                .background(NightIndigo).border(1.5.dp, AcidMint.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(facts[idx].first, style = MaterialTheme.typography.headlineSmall, color = TextPrimary, textAlign = TextAlign.Center)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            NeonActionButton("FALSE", { answer(false) }, Modifier.weight(1f).height(64.dp), CoralAlert)
            NeonActionButton("TRUE", { answer(true) }, Modifier.weight(1f).height(64.dp), AcidMint)
        }
    }
}

// 37. SEQUENCE QUIZ
@Composable
fun SequenceQuizGame(callbacks: GameSessionCallbacks) {
    data class SeqQ(val terms: List<Int>, val answer: Int, val choices: List<Int>, val hint: String)
    val puzzles = remember {
        listOf(
            SeqQ(listOf(2, 4, 6, 8), 10, listOf(9, 10, 11, 12), "+2"),
            SeqQ(listOf(3, 6, 12, 24), 48, listOf(36, 42, 48, 54), "×2"),
            SeqQ(listOf(1, 1, 2, 3, 5), 8, listOf(7, 8, 9, 10), "Fibonacci"),
            SeqQ(listOf(1, 4, 9, 16), 25, listOf(20, 24, 25, 28), "Squares"),
            SeqQ(listOf(10, 15, 21, 28), 36, listOf(34, 35, 36, 38), "Triangular"),
            SeqQ(listOf(5, 10, 15, 20), 25, listOf(24, 25, 26, 30), "+5"),
            SeqQ(listOf(2, 6, 18, 54), 162, listOf(108, 124, 162, 180), "×3"),
            SeqQ(listOf(100, 90, 81, 73), 66, listOf(64, 65, 66, 68), "−10, −9, −8..."),
            SeqQ(listOf(2, 5, 11, 23), 47, listOf(45, 46, 47, 49), "×2 + 1"),
            SeqQ(listOf(1, 8, 27, 64), 125, listOf(100, 112, 125, 144), "Cubes")
        ).shuffled()
    }
    var idx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    val p = puzzles[idx]

    Column(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text("SEQUENCE ${idx + 1} / ${puzzles.size}", style = MaterialTheme.typography.labelLarge, color = PlasmaViolet)
        Text(
            "${p.terms.joinToString(", ")}, ?",
            style = MaterialTheme.typography.headlineMedium,
            color = NeonCyan,
            textAlign = TextAlign.Center
        )
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            p.choices.shuffled().chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { opt ->
                        NeonActionButton(
                            text = opt.toString(),
                            accent = PlasmaViolet,
                            modifier = Modifier.weight(1f).height(62.dp),
                            onClick = {
                                if (opt == p.answer) {
                                    score += 100
                                    callbacks.onScoreUpdate(score)
                                    callbacks.feedback.match()
                                } else {
                                    callbacks.feedback.error()
                                }
                                if (idx < puzzles.lastIndex) idx++ else callbacks.onGameOver(score, score >= 600, "Score: $score / 1000")
                            }
                        )
                    }
                }
            }
        }
    }
}

// 38. ODD ONE OUT
@Composable
fun OddOneOutGame(callbacks: GameSessionCallbacks) {
    val puzzles = remember { OfflineContent.oddOnePuzzles.shuffled().take(10) }
    var idx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var picked by remember { mutableIntStateOf(-1) }
    val p = puzzles[idx]

    LaunchedEffect(picked) {
        if (picked != -1) {
            delay(850)
            if (idx < puzzles.lastIndex) {
                idx++
                picked = -1
            } else {
                callbacks.onGameOver(score, score >= 600, "Spotted ${score / 100}/10 patterns!")
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("PUZZLE ${idx + 1} / ${puzzles.size}", style = MaterialTheme.typography.labelLarge, color = AcidMint)
            Text("Tap the item that does NOT belong", style = MaterialTheme.typography.titleMedium, color = TextSecondary)
            if (picked != -1) {
                Text(p.reason, style = MaterialTheme.typography.bodyMedium, color = CyberGold, textAlign = TextAlign.Center)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            p.items.chunked(2).forEachIndexed { rowIdx, pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEachIndexed { colIdx, label ->
                        val itemIdx = rowIdx * 2 + colIdx
                        val bg = when {
                            picked == -1 -> ElevatedSlate
                            itemIdx == p.oddIndex -> AcidMint.copy(alpha = 0.25f)
                            itemIdx == picked -> CoralAlert.copy(alpha = 0.25f)
                            else -> NightIndigo
                        }
                        val brd = when {
                            picked == -1 -> GlassBorder
                            itemIdx == p.oddIndex -> AcidMint
                            itemIdx == picked -> CoralAlert
                            else -> GlassBorder.copy(alpha = 0.3f)
                        }
                        Box(
                            modifier = Modifier.weight(1f).height(92.dp).clip(RoundedCornerShape(18.dp))
                                .background(bg).border(2.dp, brd, RoundedCornerShape(18.dp))
                                .clickable(enabled = picked == -1) {
                                    picked = itemIdx
                                    if (itemIdx == p.oddIndex) {
                                        score += 100
                                        callbacks.onScoreUpdate(score)
                                        callbacks.feedback.match()
                                    } else {
                                        callbacks.feedback.error()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, style = MaterialTheme.typography.titleLarge, color = TextPrimary, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}
