package com.example.games.boardcard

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

private data class Card(val rank: Int, val suit: Int) { // rank 1..13, suit 0..3
    val label: String get() = when (rank) { 1 -> "A"; 11 -> "J"; 12 -> "Q"; 13 -> "K"; else -> rank.toString() }
    val suitChar: String get() = listOf("♠", "♥", "♦", "♣")[suit]
    val isRed: Boolean get() = suit == 1 || suit == 2
    val bjVal: Int get() = rank.coerceAtMost(10)
}

private fun newDeck(): MutableList<Card> = buildList {
    for (s in 0..3) for (r in 1..13) add(Card(r, s))
}.shuffled().toMutableList()

@Composable
private fun PlayingCardView(card: Card?, modifier: Modifier = Modifier, faceDown: Boolean = false) {
    Box(
        modifier = modifier
            .size(width = 62.dp, height = 88.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (faceDown || card == null) ElevatedSlate else Color(0xFFF3F6FF))
            .border(1.5.dp, if (faceDown) CyberGold else GlassBorder, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (faceDown || card == null) {
            Text("◆", color = CyberGold, fontSize = 22.sp)
        } else {
            val col = if (card.isRed) Color(0xFFD92652) else Color(0xFF10172A)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(card.label, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = col)
                Text(card.suitChar, fontSize = 20.sp, color = col)
            }
        }
    }
}

// 47. BLACKJACK 21
@Composable
fun BlackjackGame(callbacks: GameSessionCallbacks) {
    var deck by remember { mutableStateOf(newDeck()) }
    var chips by remember { mutableIntStateOf(500) }
    var bet by remember { mutableIntStateOf(50) }
    var player by remember { mutableStateOf(emptyList<Card>()) }
    var dealer by remember { mutableStateOf(emptyList<Card>()) }
    var roundOver by remember { mutableStateOf(true) }
    var msg by remember { mutableStateOf("Tap Deal to begin!") }

    fun handVal(cards: List<Card>): Int {
        var sum = cards.sumOf { it.bjVal }
        var aces = cards.count { it.rank == 1 }
        while (aces > 0 && sum + 10 <= 21) { sum += 10; aces-- }
        return sum
    }

    fun deal() {
        val d = if (deck.size < 12) newDeck() else deck.toMutableList()
        val p = listOf(d.removeAt(0), d.removeAt(0))
        val dl = listOf(d.removeAt(0), d.removeAt(0))
        deck = d; player = p; dealer = dl; roundOver = false
        msg = "Hit or Stand?"
        callbacks.feedback.flip()
        if (handVal(p) == 21) {
            chips += (bet * 1.5f).toInt()
            roundOver = true
            msg = "Blackjack! +${(bet * 1.5f).toInt()}"
            callbacks.onScoreUpdate(chips)
            callbacks.feedback.win()
        }
    }

    fun stand() {
        if (roundOver) return
        val d = deck.toMutableList()
        val dl = dealer.toMutableList()
        while (handVal(dl) < 17 && d.isNotEmpty()) dl.add(d.removeAt(0))
        deck = d; dealer = dl; roundOver = true
        val pv = handVal(player); val dv = handVal(dl)
        when {
            dv > 21 || pv > dv -> { chips += bet; msg = "You win! +$bet"; callbacks.feedback.match() }
            pv == dv -> { msg = "Push (Tie)"; callbacks.feedback.tap() }
            else -> { chips -= bet; msg = "Dealer wins (-$bet)"; callbacks.feedback.error() }
        }
        callbacks.onScoreUpdate(chips)
        if (chips <= 0) {
            callbacks.onGameOver(0, false, "Out of chips!")
        }
    }

    fun hit() {
        if (roundOver) return
        val d = deck.toMutableList()
        val next = player + d.removeAt(0)
        deck = d; player = next
        callbacks.feedback.flip()
        if (handVal(next) > 21) {
            chips -= bet; roundOver = true; msg = "Bust! (-$bet)"
            callbacks.onScoreUpdate(chips); callbacks.feedback.error()
            if (chips <= 0) callbacks.onGameOver(0, false, "Busted out of chips!")
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text("CHIPS: $chips • $msg", style = MaterialTheme.typography.titleMedium, color = CyberGold)
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "DEALER (${if (roundOver && dealer.isNotEmpty()) handVal(dealer) else "?"})",
                style = MaterialTheme.typography.labelLarge, color = NeonMagenta
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                dealer.forEachIndexed { idx, c -> PlayingCardView(c, faceDown = !roundOver && idx == 1) }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("YOU (${if (player.isNotEmpty()) handVal(player) else 0})", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                player.forEach { PlayingCardView(it) }
            }
        }
        if (roundOver) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NeonActionButton("DEAL ($bet)", { deal() }, Modifier.weight(2f), AcidMint)
                NeonActionButton("CASH OUT", { callbacks.onGameOver(chips, chips >= 500, "Left table with $chips chips!") }, Modifier.weight(1f), CyberGold)
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NeonActionButton("HIT", { hit() }, Modifier.weight(1f), NeonCyan)
                NeonActionButton("STAND", { stand() }, Modifier.weight(1f), CyberGold)
            }
        }
    }
}

// 48. HIGHER OR LOWER
@Composable
fun HigherLowerGame(callbacks: GameSessionCallbacks) {
    var deck by remember { mutableStateOf(newDeck()) }
    var current by remember { mutableStateOf(deck.removeAt(0)) }
    var nextCard by remember { mutableStateOf<Card?>(null) }
    var streak by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }

    fun guess(higher: Boolean) {
        if (deck.isEmpty()) deck = newDeck()
        val drawn = deck.removeAt(0)
        val ok = (higher && drawn.rank >= current.rank) || (!higher && drawn.rank <= current.rank)
        nextCard = drawn
        if (ok) {
            streak++
            score += streak * 50
            callbacks.onScoreUpdate(score)
            callbacks.onStatusUpdate("Streak: $streak")
            callbacks.feedback.match()
            current = drawn
        } else {
            callbacks.onGameOver(score, streak >= 5, "Flipped ${drawn.label}${drawn.suitChar}. Streak ended at $streak!")
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text("STREAK: $streak", style = MaterialTheme.typography.headlineSmall, color = CyberGold)
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
            PlayingCardView(current, modifier = Modifier.size(width = 96.dp, height = 136.dp))
            PlayingCardView(nextCard, modifier = Modifier.size(width = 96.dp, height = 136.dp), faceDown = true)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            NeonActionButton("▼ LOWER", { guess(false) }, Modifier.weight(1f).height(60.dp), NeonMagenta)
            NeonActionButton("▲ HIGHER", { guess(true) }, Modifier.weight(1f).height(60.dp), AcidMint)
        }
    }
}

// 49. KLONDIKE SOLITAIRE (Quick Playable Stock + Tableau + 4 Foundations)
@Composable
fun SolitaireGame(callbacks: GameSessionCallbacks) {
    val init = remember {
        val d = newDeck()
        val cols = MutableList(5) { mutableListOf<Card>() }
        for (i in 0 until 5) repeat(i + 1) { cols[i].add(d.removeAt(0)) }
        Triple(d, cols.map { it.toList() }, List(4) { 0 }) // foundation heights per suit
    }
    var stock by remember { mutableStateOf(init.first.toList()) }
    var waste by remember { mutableStateOf<Card?>(null) }
    var tableau by remember { mutableStateOf(init.second) }
    var found by remember { mutableStateOf(init.third) } // 0..13 count per suit
    var score by remember { mutableIntStateOf(0) }

    fun drawStock() {
        if (stock.isNotEmpty()) {
            waste = stock.first()
            stock = stock.drop(1)
            callbacks.feedback.flip()
        } else {
            stock = newDeck()
            waste = null
            callbacks.feedback.tap()
        }
    }

    fun tryPlaceFoundation(card: Card): Boolean {
        return if (card.rank == found[card.suit] + 1) {
            val mut = found.toMutableList()
            mut[card.suit]++
            found = mut
            score += 50
            callbacks.onScoreUpdate(score)
            callbacks.feedback.match()
            if (mut.all { it >= 13 }) {
                callbacks.onGameOver(score + 500, true, "All 4 suit stacks completed!")
            }
            true
        } else false
    }

    fun tapWaste() {
        val w = waste ?: return
        if (tryPlaceFoundation(w)) { waste = null; return }
        // Try moving onto any valid tableau column (opposite color, rank - 1)
        val destIdx = tableau.indexOfFirst { col ->
            col.isEmpty() || (col.last().isRed != w.isRed && col.last().rank == w.rank + 1)
        }
        if (destIdx >= 0) {
            val mut = tableau.toMutableList()
            mut[destIdx] = mut[destIdx] + w
            tableau = mut
            waste = null
            score += 15
            callbacks.onScoreUpdate(score)
            callbacks.feedback.tap()
        } else callbacks.feedback.error()
    }

    fun tapColumn(colIdx: Int) {
        val col = tableau[colIdx]
        val top = col.lastOrNull() ?: return
        if (tryPlaceFoundation(top)) {
            val mut = tableau.toMutableList()
            mut[colIdx] = col.dropLast(1)
            tableau = mut
            return
        }
        val dest = tableau.indices.firstOrNull { i ->
            i != colIdx && (tableau[i].isEmpty() || (tableau[i].last().isRed != top.isRed && tableau[i].last().rank == top.rank + 1))
        }
        if (dest != null) {
            val mut = tableau.toMutableList()
            mut[colIdx] = col.dropLast(1)
            mut[dest] = tableau[dest] + top
            tableau = mut
            score += 15
            callbacks.onScoreUpdate(score)
            callbacks.feedback.tap()
        } else callbacks.feedback.error()
    }

    Column(modifier = Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.SpaceBetween) {
        // Top Row: Foundations + Stock/Waste
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                val suits = listOf("♠", "♥", "♦", "♣")
                found.forEachIndexed { s, h ->
                    Box(
                        modifier = Modifier.size(width = 44.dp, height = 60.dp).clip(RoundedCornerShape(8.dp))
                            .background(NightIndigo).border(1.dp, if (h > 0) CyberGold else GlassBorder, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${suits[s]}\n$h", style = MaterialTheme.typography.labelSmall, color = if (s == 1 || s == 2) NeonMagenta else NeonCyan)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier.size(width = 48.dp, height = 60.dp).clip(RoundedCornerShape(8.dp))
                        .background(ElevatedSlate).border(1.5.dp, CyberGold, RoundedCornerShape(8.dp)).clickable { drawStock() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (stock.isNotEmpty()) "${stock.size}" else "↻", color = CyberGold, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier.size(width = 48.dp, height = 60.dp).clip(RoundedCornerShape(8.dp))
                        .background(if (waste != null) Color(0xFFF3F6FF) else NightIndigo)
                        .border(1.dp, if (waste != null) AcidMint else GlassBorder, RoundedCornerShape(8.dp))
                        .clickable { tapWaste() },
                    contentAlignment = Alignment.Center
                ) {
                    val w = waste
                    if (w != null) Text("${w.label}${w.suitChar}", color = if (w.isRed) Color(0xFFD92652) else Color(0xFF10172A), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
        // Tableau
        Row(modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            tableau.forEachIndexed { idx, col ->
                Column(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(NightIndigo.copy(alpha = 0.7f))
                        .clickable { tapColumn(idx) }.padding(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    col.forEachIndexed { ci, card ->
                        val isTop = ci == col.lastIndex
                        Box(
                            modifier = Modifier.fillMaxWidth().height(if (isTop) 54.dp else 24.dp).clip(RoundedCornerShape(7.dp))
                                .background(Color(0xFFF3F6FF))
                                .border(1.dp, if (isTop) NeonCyan else GlassBorder, RoundedCornerShape(7.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "${card.label}${card.suitChar}",
                                color = if (card.isRed) Color(0xFFD92652) else Color(0xFF10172A),
                                fontSize = if (isTop) 14.sp else 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
        Text("Tap any card or drawn waste card to auto-stack", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}

// 50. NIM (Sticks vs Optimal AI)
@Composable
fun NimGame(callbacks: GameSessionCallbacks) {
    var rows by remember { mutableStateOf(listOf(1, 3, 5, 7)) }
    var active by remember { mutableStateOf(true) }
    var turnCount by remember { mutableIntStateOf(0) }

    fun aiMove(after: List<Int>) {
        if (after.all { it == 0 }) {
            // Player took last stick -> Player loses in misère Nim
            active = false
            callbacks.onGameOver(turnCount * 25, false, "You took the final stick!")
            return
        }
        val xor = after.fold(0) { acc, v -> acc xor v }
        val mut = after.toMutableList()
        if (after.count { it > 1 } <= 1) {
            // Misère endgame tactic: leave an odd number of 1-stick rows
            val bigIdx = after.indexOfFirst { it > 1 }
            val ones = after.count { it == 1 }
            if (bigIdx >= 0) mut[bigIdx] = if (ones % 2 == 0) 1 else 0
            else { val any = after.indexOfFirst { it > 0 }; mut[any] = 0 }
        } else if (xor != 0) {
            val idx = after.indexOfFirst { (it xor xor) < it }
            mut[idx] = after[idx] xor xor
        } else {
            val idx = after.indexOfFirst { it > 0 }
            mut[idx] = after[idx] - 1
        }
        rows = mut
        callbacks.feedback.flip()
        if (mut.all { it == 0 }) {
            active = false
            callbacks.onScoreUpdate(400)
            callbacks.onGameOver(400, true, "Outsmarted the AI — it took the last stick!")
        }
    }

    fun takeFrom(rowIdx: Int, take: Int) {
        if (!active || rows[rowIdx] < take) return
        val mut = rows.toMutableList()
        mut[rowIdx] -= take
        rows = mut
        turnCount++
        callbacks.feedback.tap()
        callbacks.onScoreUpdate(turnCount * 40)
        callbacks.onStatusUpdate("Remaining: ${mut.sum()} sticks")
        aiMove(mut)
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text("Force AI to take the LAST stick", style = MaterialTheme.typography.titleMedium, color = CyberGold)
        Column(verticalArrangement = Arrangement.spacedBy(18.dp), modifier = Modifier.fillMaxWidth()) {
            rows.forEachIndexed { rIdx, count ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.height(38.dp)) {
                        repeat(count) {
                            Box(
                                modifier = Modifier
                                    .width(14.dp).height(34.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(NeonCyan)
                            )
                        }
                        if (count == 0) Text("Empty", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (count >= 1) NeonActionButton("Take 1", { takeFrom(rIdx, 1) }, Modifier.height(40.dp), CyberGold)
                        if (count >= 2) NeonActionButton("Take 2", { takeFrom(rIdx, 2) }, Modifier.height(40.dp), NeonMagenta)
                        if (count >= 3) NeonActionButton("Take 3", { takeFrom(rIdx, 3) }, Modifier.height(40.dp), AcidMint)
                    }
                }
            }
        }
    }
}
