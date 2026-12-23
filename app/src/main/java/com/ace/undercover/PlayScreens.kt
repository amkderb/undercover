package com.ace.undercover

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun CardFace(
    title: String,
    big: String,
    subtitle: String,
    borderColor: Color,
    bg: Color,
    titleColor: Color = Gold
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = bg,
        border = BorderStroke(2.dp, borderColor),
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                title,
                color = titleColor,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(14.dp))
            val bigSize = when {
                big == "?" -> 84.sp
                big.length > 12 -> 26.sp
                big.length > 8 -> 34.sp
                else -> 44.sp
            }
            Text(
                big,
                color = Cream,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Black,
                fontSize = bigSize,
                textAlign = TextAlign.Center,
                lineHeight = (bigSize.value * 1.12f).sp,
                maxLines = 3
            )
            Spacer(Modifier.height(16.dp))
            Text(
                subtitle,
                color = Muted,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun RevealScreen(game: UndercoverGame) {
    val player = game.players.getOrNull(game.revealIndex) ?: return
    val view = LocalView.current
    val rotation by animateFloatAsState(
        targetValue = if (game.cardFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "cardFlip"
    )

    Column(
        Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PlayTopBar(game)
        Spacer(Modifier.height(10.dp))
        Text("PASS THE PHONE TO", color = Muted, fontSize = 12.sp, letterSpacing = 2.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            ColorDot(playerColor(player.color), 14)
            Spacer(Modifier.width(8.dp))
            Text(
                player.name.uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = Gold,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center
            )
        }
        Text(
            "REVEAL ${game.revealIndex + 1} OF ${game.players.size}",
            color = Crimson,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            letterSpacing = 1.5.sp
        )
        Text(
            "SCREEN STAYS ON",
            color = Muted,
            fontSize = 10.sp,
            letterSpacing = 1.sp
        )
        Spacer(Modifier.height(14.dp))

        Box(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 8.dp)
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 14f * density
                },
            contentAlignment = Alignment.Center
        ) {
            if (rotation <= 90f) {
                CardFace(
                    title = "TAP TO REVEAL",
                    big = "?",
                    subtitle = "${player.name.uppercase()} ONLY",
                    borderColor = Gold,
                    bg = Card
                )
            } else {
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 180f }
                ) {
                    if (player.isUndercover) {
                        CardFace(
                            title = "YOU ARE THE UNDERCOVER",
                            big = if (player.word.isNotEmpty()) player.word else "NO WORD",
                            subtitle = if (player.word.isNotEmpty()) "YOUR SECRET WORD · BLEND IN" else "BLEND IN · DO NOT GET CAUGHT",
                            borderColor = Crimson,
                            bg = CrimsonDeep,
                            titleColor = Crimson
                        )
                    } else {
                        CardFace(
                            title = "YOUR WORD",
                            big = player.word,
                            subtitle = "DESCRIBE IT WITHOUT SAYING IT",
                            borderColor = Gold,
                            bg = Card,
                            titleColor = Gold
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        NoirButton(
            text = if (game.cardFlipped) "DONE - HIDE" else "REVEAL MY WORD",
            onClick = {
                if (game.hapticsOn) {
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                }
                if (game.cardFlipped) game.revealNext() else game.flipCard()
            },
            modifier = Modifier.fillMaxWidth()
        )
        if (game.revealIndex == 0 && !game.cardFlipped) {
            Spacer(Modifier.height(8.dp))
            NoirButton(
                "RE-ROLL PAIR",
                onClick = { game.rerollPair() },
                primary = false,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 11.sp
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun OrderScreen(game: UndercoverGame) {
    val alive = game.speakingOrder.filter { game.players.getOrNull(it)?.alive == true }
    LaunchedEffect(game.phase, game.timerRunning, game.timerLeft) {
        if (game.phase == Phase.ORDER && game.timerRunning && game.timerLeft > 0) {
            delay(1000)
            game.tickTimer()
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        PlayTopBar(game)
        Spacer(Modifier.height(10.dp))
        Text("SPEAKING ORDER", style = MaterialTheme.typography.headlineMedium, color = Gold)
        Text(
            "Each player says ONE sentence about their word. Do not say the word itself.",
            color = Muted,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "UNDERCOVERS STILL HIDING: ${alive.count { game.players.getOrNull(it)?.isUndercover == true }}",
            color = Crimson,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 1.sp
        )
        Text(
            "SCREEN STAYS ON",
            color = Muted,
            fontSize = 10.sp,
            letterSpacing = 1.sp
        )
        Spacer(Modifier.height(12.dp))

        NoirCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                alive.forEachIndexed { i, idx ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${i + 1}",
                            color = Crimson,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Serif,
                            fontSize = 16.sp,
                            modifier = Modifier.width(26.dp)
                        )
                        ColorDot(playerColor(game.players[idx].color), 10)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            game.players[idx].name,
                            color = Cream,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        NoirCard(Modifier.fillMaxWidth()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (game.timerSeconds > 0) {
                    SectionLabel("TIMER")
                    Text(
                        formatTime(game.timerLeft),
                        color = if (game.timerLeft <= 10 && game.timerLeft > 0) Crimson else Gold,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Black,
                        fontSize = 44.sp
                    )
                    if (game.timerLeft <= 0) {
                        Text(
                            "TIME'S UP",
                            color = Crimson,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            letterSpacing = 1.5.sp
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NoirButton(
                            if (game.timerRunning) "PAUSE TIMER" else "START TIMER",
                            onClick = { game.toggleTimer() },
                            primary = false,
                            modifier = Modifier.weight(1f),
                            fontSize = 12.sp
                        )
                        NoirButton(
                            "RESET",
                            onClick = { game.resetTimer() },
                            primary = false,
                            modifier = Modifier.weight(1f),
                            fontSize = 12.sp
                        )
                    }
                } else {
                    SectionLabel("NO TIMER")
                    Spacer(Modifier.height(4.dp))
                    Text("TAKE YOUR TIME", color = Cream, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        NoirButton(
            "START VOTING",
            onClick = { game.startVoting() },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
fun VoteScreen(game: UndercoverGame) {
    val voters = game.speakingOrder.filter { game.players.getOrNull(it)?.alive == true }
    val voterIdx = game.currentVoter()
    val voter = voterIdx?.let { game.players.getOrNull(it) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        PlayTopBar(game)
        Spacer(Modifier.height(10.dp))
        if (voter != null && voterIdx != null) {
            Text("PASS THE PHONE TO", color = Muted, fontSize = 12.sp, letterSpacing = 2.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                ColorDot(playerColor(voter.color), 14)
                Spacer(Modifier.width(8.dp))
                Text(
                    voter.name.uppercase(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Gold,
                    fontFamily = FontFamily.Serif
                )
            }
            Text(
                "VOTE ${game.voterPos + 1} OF ${voters.size}",
                color = Crimson,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 1.5.sp
            )
            Spacer(Modifier.height(18.dp))
            Text("WHO IS THE UNDERCOVER?", style = MaterialTheme.typography.titleLarge, color = Cream)
            Text("Tap a name to cast your vote.", color = Muted, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))

            voters.forEach { idx ->
                if (idx != voterIdx) {
                    val p = game.players[idx]
                    val shape = RoundedCornerShape(16.dp)
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .clip(shape)
                            .background(Card)
                            .border(1.dp, CardEdge, shape)
                            .clickable { game.castVote(idx) }
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ColorDot(playerColor(p.color), 11)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "Vote ${p.name}",
                                color = Gold,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif,
                                fontSize = 17.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VoteResultScreen(game: UndercoverGame) {
    val vr = game.voteReveal
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PlayTopBar(game)
        Spacer(Modifier.height(16.dp))
        if (vr == null || vr.tie) {
            Text("TIED VOTE", style = MaterialTheme.typography.headlineLarge, color = Gold)
            Spacer(Modifier.height(6.dp))
            Text(
                "No one is out this turn. Talk it through and vote again.",
                color = Cream,
                textAlign = TextAlign.Center
            )
        } else {
            Text("VOTED OUT", color = Muted, fontSize = 12.sp, letterSpacing = 2.sp)
            Text(
                vr.eliminatedName?.uppercase() ?: "",
                style = MaterialTheme.typography.headlineLarge,
                color = Cream,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(14.dp))
            NoirCard(Modifier.fillMaxWidth()) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (vr.wasUndercover) {
                        Text(
                            "UNDERCOVER!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Crimson,
                            fontFamily = FontFamily.Serif
                        )
                        Text("They were caught.", color = Cream)
                        Spacer(Modifier.height(12.dp))
                        Text("CIVILIAN WORD", color = Gold, fontSize = 11.sp, letterSpacing = 1.5.sp)
                        Text(game.civilianWord, style = MaterialTheme.typography.titleLarge, color = Cream)
                        Spacer(Modifier.height(8.dp))
                        Text("UNDERCOVER WORD", color = Crimson, fontSize = 11.sp, letterSpacing = 1.5.sp)
                        Text(game.undercoverWord, style = MaterialTheme.typography.titleLarge, color = Cream)
                    } else {
                        Text(
                            "CIVILIAN",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Gold,
                            fontFamily = FontFamily.Serif
                        )
                        Text(
                            "They were innocent. The undercover is still hiding.",
                            color = Cream,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            if (game.lastVotesSummary.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    "VOTES: ${game.lastVotesSummary}",
                    color = Muted,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        NoirButton(
            "CONTINUE",
            onClick = { game.continueAfterVote() },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
fun RoundEndScreen(game: UndercoverGame) {
    val civWin = game.roundWinner == "CIVILIANS"
    val sorted = game.players.sortedByDescending { it.score }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PlayTopBar(game)
        Spacer(Modifier.height(12.dp))
        Text(
            "ROUND ${game.matchRound} COMPLETE",
            color = Muted,
            fontSize = 12.sp,
            letterSpacing = 2.sp
        )
        Text(
            if (civWin) "CIVILIANS WIN" else "UNDERCOVERS WIN",
            style = MaterialTheme.typography.headlineLarge,
            color = if (civWin) Gold else Crimson,
            fontFamily = FontFamily.Serif,
            textAlign = TextAlign.Center
        )
        Text(
            if (civWin) "+2 POINTS EACH" else "+3 POINTS EACH",
            color = Cream,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )
        if (game.targetReached) {
            Spacer(Modifier.height(6.dp))
            Text(
                "TARGET ${game.targetScore} POINTS REACHED",
                color = Gold,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
                letterSpacing = 1.5.sp
            )
        }
        Spacer(Modifier.height(14.dp))

        NoirCard(Modifier.fillMaxWidth()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SectionLabel("THE WORDS")
                Spacer(Modifier.height(8.dp))
                Text("CIVILIAN WORD", color = Gold, fontSize = 11.sp, letterSpacing = 1.5.sp)
                Text(game.civilianWord, style = MaterialTheme.typography.titleLarge, color = Cream)
                Spacer(Modifier.height(8.dp))
                Text("UNDERCOVER WORD", color = Crimson, fontSize = 11.sp, letterSpacing = 1.5.sp)
                Text(game.undercoverWord, style = MaterialTheme.typography.titleLarge, color = Cream)
                Spacer(Modifier.height(10.dp))
                Text(
                    "UNDERCOVERS: ${game.players.filter { it.isUndercover }.joinToString(", ") { it.name }}",
                    color = Muted,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        NoirCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                SectionLabel("SCORES · THIS ROUND")
                Spacer(Modifier.height(6.dp))
                sorted.forEachIndexed { i, p ->
                    val gain = when {
                        civWin && !p.isUndercover -> 2
                        !civWin && p.isUndercover -> 3
                        else -> 0
                    }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ColorDot(playerColor(p.color), 10)
                            Spacer(Modifier.width(8.dp))
                            Text("${i + 1}. ${p.name}", color = Cream, fontWeight = FontWeight.Bold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (gain > 0) {
                                Text(
                                    "+$gain THIS ROUND",
                                    color = Gold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                                Spacer(Modifier.width(8.dp))
                            }
                            Text("${p.score} pts", color = Gold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        NoirButton(
            if (game.targetReached) "FINAL RESULTS" else "NEXT ROUND",
            onClick = { game.nextRound() },
            modifier = Modifier.fillMaxWidth()
        )
        if (!game.targetReached) {
            Spacer(Modifier.height(8.dp))
            NoirButton(
                "END MATCH",
                onClick = { game.endMatch() },
                primary = false,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
fun StatRow(label: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Muted, fontSize = 12.sp, letterSpacing = 1.sp)
        Text(value, color = Cream, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun MatchEndScreen(game: UndercoverGame) {
    val ctx = LocalContext.current
    val sorted = game.players.sortedByDescending { it.score }
    val top = sorted.firstOrNull()?.score ?: 0
    val thisMatch = game.history.takeLast(game.matchRound.coerceAtMost(game.history.size))
    val civWins = thisMatch.count { it.winner == "CIVILIANS" }
    val ucWins = thisMatch.count { it.winner == "UNDERCOVERS" }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PlayTopBar(game, subtitle = "MATCH COMPLETE")
        Spacer(Modifier.height(12.dp))
        Text("MATCH OVER", style = MaterialTheme.typography.headlineLarge, color = Gold)
        Spacer(Modifier.height(8.dp))
        if (top > 0) {
            val leaders = sorted.filter { it.score == top }.map { it.name }
            Text(
                if (leaders.size == 1) "WINNER: ${leaders.first().uppercase()}" else "TIE: ${leaders.joinToString(" & ") { it.uppercase() }}",
                color = Crimson,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
                textAlign = TextAlign.Center
            )
            Text("TOP SCORE: $top PTS", color = Cream, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        Spacer(Modifier.height(14.dp))

        NoirCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                SectionLabel("STANDINGS")
                Spacer(Modifier.height(6.dp))
                sorted.forEachIndexed { i, p ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ColorDot(playerColor(p.color), 10)
                            Spacer(Modifier.width(8.dp))
                            Text("${i + 1}. ${p.name}", color = Cream, fontWeight = FontWeight.Bold)
                        }
                        Text("${p.score} pts", color = Gold, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        NoirCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                SectionLabel("MATCH STATS")
                Spacer(Modifier.height(4.dp))
                StatRow("ROUNDS PLAYED", "${thisMatch.size}")
                StatRow("CIVILIAN WINS", "$civWins")
                StatRow("UNDERCOVER WINS", "$ucWins")
            }
        }

        if (game.roundLog.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            NoirCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    SectionLabel("ROUND BY ROUND")
                    Spacer(Modifier.height(6.dp))
                    game.roundLog.forEach { r ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                "R${r.number}",
                                color = Gold,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Serif,
                                fontSize = 13.sp,
                                modifier = Modifier.width(34.dp)
                            )
                            Column(Modifier.weight(1f)) {
                                Text(
                                    if (r.winner == "CIVILIANS") "CIVILIANS WIN" else "UNDERCOVERS WIN",
                                    color = if (r.winner == "CIVILIANS") Gold else Crimson,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    r.gains.joinToString("  ") { "${it.first} +${it.second}" },
                                    color = Cream,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        NoirButton(
            "PLAY AGAIN (SAME PLAYERS)",
            onClick = { game.playAgainSamePlayers() },
            modifier = Modifier.fillMaxWidth(),
            fontSize = 12.sp
        )
        Spacer(Modifier.height(8.dp))
        NoirButton(
            "SHARE RESULT CARD",
            onClick = {
                val board = sorted.mapIndexed { i, p ->
                    val medal = when {
                        i == 0 -> "1."
                        i == 1 -> "2."
                        i == 2 -> "3."
                        else -> "${i + 1}."
                    }
                    "$medal ${p.name} - ${p.score} pts"
                }.joinToString("\n")
                val head = if (top > 0) {
                    val leaders = sorted.filter { it.score == top }.map { it.name }
                    if (leaders.size == 1) "Winner: ${leaders.first()}!" else "Tie: ${leaders.joinToString(" & ")}!"
                } else ""
                val card = buildString {
                    append("UNDERCOVER - MATCH OVER\n")
                    if (head.isNotEmpty()) append(head + "\n")
                    append(board)
                    append("\nRounds played: ${thisMatch.size}  |  Civilians $civWins · Undercovers $ucWins")
                }
                val rows = sorted.mapIndexed { i, p -> "${i + 1}.  ${p.name}   ${p.score} PTS" }
                shareResultImage(
                    ctx = ctx,
                    winner = if (head.isNotEmpty()) head.uppercase() else "MATCH OVER",
                    rowLines = rows,
                    footer = "ROUNDS PLAYED: ${thisMatch.size}  ·  CIVILIANS $civWins  ·  UNDERCOVERS $ucWins",
                    fallbackText = card
                )
            },
            primary = false,
            modifier = Modifier.fillMaxWidth(),
            accent = Crimson
        )
        Spacer(Modifier.height(8.dp))
        NoirButton(
            "NEW LOBBY",
            onClick = { game.newLobby() },
            primary = false,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
    }
}
