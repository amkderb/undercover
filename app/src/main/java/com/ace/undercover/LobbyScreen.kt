package com.ace.undercover

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun LobbyScreen(game: UndercoverGame) {
    val ctx = LocalContext.current
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    var nameInput by remember { mutableStateOf("") }
    var showHow by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var showWords by remember { mutableStateOf(false) }
    var showTutorial by remember { mutableStateOf(false) }
    val canStart = game.names.size in 4..12

    if (showTutorial) {
        TutorialScreen(onDone = { showTutorial = false }, onSkip = { showTutorial = false })
        return
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Spacer(Modifier.height(14.dp))
        Text(
            "UNDERCOVER",
            style = MaterialTheme.typography.headlineLarge,
            color = Gold,
            fontFamily = FontFamily.Serif
        )
        Text(
            "PASS · DISCUSS · VOTE",
            color = Crimson,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 2.sp
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "A party game of hidden words for 4-12 players.",
            color = Muted,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(16.dp))

        NoirCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SectionLabel("PLAYERS")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (game.names.isNotEmpty()) {
                            Text(
                                "CLEAR ALL",
                                color = Crimson,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { game.clearNames() }
                                    .padding(end = 12.dp)
                            )
                        }
                        Text("${game.names.size} / 12 players", color = Muted, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { if (it.length <= 18) nameInput = it },
                        modifier = Modifier
                            .weight(1f)
                            .semantics { contentDescription = "Player name field" },
                        placeholder = { Text("Player name") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = {
                            game.addName(nameInput)
                            nameInput = ""
                            keyboard?.hide()
                            focus.clearFocus()
                        }),
                        colors = fieldColors()
                    )
                    Spacer(Modifier.width(8.dp))
                    NoirButton(
                        "ADD PLAYER",
                        onClick = {
                            game.addName(nameInput)
                            nameInput = ""
                            keyboard?.hide()
                            focus.clearFocus()
                        },
                        modifier = Modifier.width(116.dp),
                        fontSize = 11.sp
                    )
                }
                if (game.names.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        game.names.forEachIndexed { idx, nm ->
                            Row(
                                Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(CardEdge)
                                    .padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ColorDot(playerColor(idx), 10)
                                Spacer(Modifier.width(6.dp))
                                Text(nm, color = Cream, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(Modifier.width(6.dp))
                                Box(
                                    Modifier
                                        .size(24.dp)
                                        .clip(RoundedCornerShape(50))
                                        .clickable { game.removeName(idx) }
                                        .semantics { contentDescription = "remove $nm" },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("x", color = Crimson, fontWeight = FontWeight.Black, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
                if (!canStart) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "ADD AT LEAST 4 PLAYERS TO START",
                        color = Gold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        NoirCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                SectionLabel("GAME SETUP")
                Spacer(Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "UNDERCOVERS: ${game.undercoverCount}",
                            color = Cream,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            "AUTO: 1 FOR 4-6 · 2 FOR 7-9 · 3 FOR 10-12",
                            color = Muted,
                            fontSize = 10.sp
                        )
                        if (game.undercoverManual) {
                            Text(
                                "AUTO",
                                color = Gold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .clickable { game.autoUndercovers() }
                            )
                        }
                    }
                    SmallRoundButton("-") { game.changeUndercover(-1) }
                    Spacer(Modifier.width(8.dp))
                    SmallRoundButton("+") { game.changeUndercover(1) }
                }

                Spacer(Modifier.height(14.dp))
                SectionLabel("WORD PACK")
                Spacer(Modifier.height(4.dp))
                Text(
                    "PACK: ${game.pack.label.uppercase()} · ${game.pairsFor(game.pack).size} PAIRS",
                    color = Gold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Pack.values()
                        .filter { it != Pack.MYWORDS || game.myPairs.isNotEmpty() }
                        .forEach { p ->
                            NoirChip(p.label, game.pack == p) { game.choosePack(p) }
                        }
                }

                Spacer(Modifier.height(14.dp))
                SectionLabel("ROUND TIMER")
                Spacer(Modifier.height(4.dp))
                Text(
                    "TIMER: ${if (game.timerSeconds == 0) "OFF" else "${game.timerSeconds}S"}",
                    color = Gold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "TICK SOUND IN THE LAST 10 SECONDS",
                    color = Muted,
                    fontSize = 10.sp
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0, 30, 60, 90, 120).forEach { s ->
                        NoirChip(
                            if (s == 0) "Off" else "${s}s",
                            game.timerSeconds == s
                        ) { game.setTimer(s) }
                    }
                }

                Spacer(Modifier.height(14.dp))
                SectionLabel("PLAY TO")
                Spacer(Modifier.height(4.dp))
                Text(
                    "PLAY TO: ${if (game.targetScore == 0) "NO LIMIT" else "${game.targetScore} POINTS"}",
                    color = Gold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0, 5, 10, 15).forEach { n ->
                        NoirChip(
                            if (n == 0) "Off" else "$n pts",
                            game.targetScore == n
                        ) { game.setTarget(n) }
                    }
                }

                Spacer(Modifier.height(12.dp))
                ToggleRow(
                    "Undercover sees the word",
                    "Off: the undercover gets no word at all",
                    game.undercoverKnowsWord
                ) { game.setKnowsWord(it) }
                ToggleRow("Sound", "Card flips, votes and wins", game.soundOn) { game.setSound(it) }
                ToggleRow("Haptics", "Little taps on every move", game.hapticsOn) { game.setHaptics(it) }
            }
        }

        Spacer(Modifier.height(14.dp))

        NoirCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SectionLabel("MY WORDS")
                    Text("CUSTOM PAIRS: ${game.myPairs.size}", color = Muted, fontSize = 11.sp)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Add your own pair: one word for the civilians, a close one for the undercover.",
                    color = Muted,
                    fontSize = 11.sp
                )
                if (game.myPairs.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        game.myPairs.forEachIndexed { idx, pr ->
                            Row(
                                Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(CardEdge)
                                    .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${pr.first} / ${pr.second}",
                                    color = Cream,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Spacer(Modifier.width(6.dp))
                                Box(
                                    Modifier
                                        .size(22.dp)
                                        .clip(RoundedCornerShape(50))
                                        .clickable { game.removePair(idx) }
                                        .semantics { contentDescription = "remove pair ${pr.first}" },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("x", color = Crimson, fontWeight = FontWeight.Black, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                NoirButton(
                    "ADD CUSTOM WORDS",
                    onClick = { showWords = true },
                    primary = false,
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        NoirButton(
            "START GAME",
            onClick = { game.startMatch() },
            enabled = canStart,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        NoirButton(
            "TUTORIAL",
            onClick = { showTutorial = true },
            primary = false,
            modifier = Modifier.fillMaxWidth(),
            fontSize = 12.sp
        )

        Spacer(Modifier.height(10.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NoirButton(
                "HOW TO PLAY",
                onClick = { showHow = true },
                primary = false,
                modifier = Modifier.weight(1f),
                fontSize = 10.sp
            )
            NoirButton(
                "HISTORY (${game.history.size})",
                onClick = { showHistory = true },
                primary = false,
                modifier = Modifier.weight(1f),
                fontSize = 10.sp
            )
            NoirButton(
                "ASK PALLY",
                onClick = {
                    shareText(
                        ctx,
                        "We're playing Undercover, a pass-the-phone party word game for 4-12 players. You're invited to the next round!"
                    )
                },
                primary = false,
                accent = Crimson,
                modifier = Modifier.weight(1f),
                fontSize = 10.sp
            )
        }

        Spacer(Modifier.height(16.dp))

        NoirCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                SectionLabel("CAREER")
                Spacer(Modifier.height(4.dp))
                StatRow("MATCHES PLAYED", "${game.careerMatches}")
                StatRow("ROUNDS PLAYED", "${game.careerRounds}")
                StatRow("BEST MATCH SCORE", "${game.careerBest} PTS")
                StatRow("CIVILIAN WINS", "${game.careerCivWins}")
                StatRow("UNDERCOVER WINS", "${game.careerUcWins}")
            }
        }

        if (game.playerCareers.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            NoirCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    SectionLabel("PLAYER CAREER")
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Saved by name across every match",
                        color = Muted,
                        fontSize = 11.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    game.playerCareers
                        .sortedWith(
                            compareByDescending<PlayerCareer> { it.wins }
                                .thenByDescending { it.best }
                                .thenByDescending { it.matches }
                        )
                        .take(12)
                        .forEach { c ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(c.name, color = Cream, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(
                                    "${c.matches} MATCHES · ${c.wins} WINS · BEST ${c.best}",
                                    color = Gold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                            Text(
                                "${c.rounds} ROUNDS · ${c.ucPlays} AS UNDERCOVER · ${c.ucCaught} CAUGHT",
                                color = Muted,
                                fontSize = 10.sp
                            )
                        }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "UNDERCOVER v1.4 · OFFLINE PARTY GAME · NO ADS",
            color = Muted,
            fontSize = 10.sp,
            letterSpacing = 1.sp
        )
        Spacer(Modifier.height(12.dp))
    }

    if (showHow) {
        AlertDialog(
            onDismissRequest = { showHow = false },
            containerColor = Card,
            title = {
                Text("HOW TO PLAY", color = Gold, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Black)
            },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    val lines = listOf(
                        "4 to 12 players share one phone. One or more are undercovers and get a slightly different word.",
                        "Pick a word pack (Food, Animals, Places, Objects, Screen, Sports, School, Arabic, Movies, Anime, Ramadan, Egypt, Mixed or your own My Words), a round timer from 30 to 120 seconds and a Play To target.",
                        "Pass the phone: each player taps to reveal their word in private, then hides it.",
                        "Take turns saying ONE sentence describing your word. Never say the word itself.",
                        "The round timer ticks in the last 10 seconds and stops at TIME'S UP. The talking order shows how many undercovers are still hiding.",
                        "Everyone votes in secret by passing the phone. The player with the most votes is out. A tie means no one is out.",
                        "If an undercover is voted out, the two words are revealed. Keep going until every undercover is out or the undercovers equal the civilians.",
                        "Civilians win: +2 points each. Undercovers win: +3 points each. Scores carry across rounds until the match ends or someone reaches the Play To target.",
                        "Undercover variant: turn off 'Undercover sees the word' and the undercover gets no word at all.",
                        "Before the first reveal you can tap RE-ROLL PAIR for a fresh word pair. At match end SHARE RESULT CARD sends an image of the scoreboard.",
                        "New here? Tap TUTORIAL on the lobby for a 5 step walkthrough."
                    )
                    lines.forEach { line ->
                        Text(line, color = Cream, fontSize = 14.sp, lineHeight = 20.sp)
                        Spacer(Modifier.height(10.dp))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHow = false }) {
                    Text("GOT IT", color = Gold, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showHistory) {
        AlertDialog(
            onDismissRequest = { showHistory = false },
            containerColor = Card,
            title = {
                Text("ROUND HISTORY", color = Gold, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Black)
            },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    if (game.history.isEmpty()) {
                        Text("NO ROUNDS PLAYED YET", color = Muted, fontSize = 13.sp)
                    } else {
                        game.history.reversed().forEach { r ->
                            val winColor = if (r.winner == "CIVILIANS") Gold else Crimson
                            Text(
                                "ROUND ${r.number} · ${r.winner}",
                                color = winColor,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif,
                                fontSize = 14.sp
                            )
                            Text("${r.civilianWord} vs ${r.undercoverWord}", color = Cream, fontSize = 13.sp)
                            Text(
                                "Undercovers: ${r.undercovers.joinToString(", ")}",
                                color = Muted,
                                fontSize = 11.sp
                            )
                            Text(
                                "Voted out: ${if (r.votedOut.isEmpty()) "none" else r.votedOut.joinToString(", ")}",
                                color = Muted,
                                fontSize = 11.sp
                            )
                            Spacer(Modifier.height(10.dp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHistory = false }) {
                    Text("CLOSE", color = Gold, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                if (game.history.isNotEmpty()) {
                    TextButton(onClick = { game.clearHistory() }) {
                        Text("CLEAR HISTORY", color = Crimson, fontWeight = FontWeight.Bold)
                    }
                }
            }
        )
    }

    if (showWords) {
        var civ by remember { mutableStateOf("") }
        var uc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showWords = false },
            containerColor = Card,
            title = {
                Text("ADD WORD PAIR", color = Gold, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Black)
            },
            text = {
                Column {
                    Text(
                        "Two close words. Civilians get the first, the undercover gets the second.",
                        color = Muted,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = civ,
                        onValueChange = { if (it.length <= 24) civ = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { contentDescription = "Civilian word field" },
                        placeholder = { Text("Civilian word") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        ),
                        colors = fieldColors()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = uc,
                        onValueChange = { if (it.length <= 24) uc = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { contentDescription = "Undercover word field" },
                        placeholder = { Text("Undercover word") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = {
                            keyboard?.hide()
                            focus.clearFocus()
                        }),
                        colors = fieldColors()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    game.addPair(civ, uc)
                    keyboard?.hide()
                    focus.clearFocus()
                    showWords = false
                }) {
                    Text("SAVE PAIR", color = Gold, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    keyboard?.hide()
                    focus.clearFocus()
                    showWords = false
                }) {
                    Text("CANCEL", color = Muted, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
