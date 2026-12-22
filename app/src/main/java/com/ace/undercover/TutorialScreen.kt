package com.ace.undercover

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TutorialScreen(onDone: () -> Unit, onSkip: () -> Unit) {
    var step by remember { mutableStateOf(1) }
    val total = 5

    Column(
        Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "TUTORIAL",
                color = Gold,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
                letterSpacing = 2.sp
            )
            Text(
                "STEP $step OF $total",
                color = Crimson,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.5.sp
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (i in 1..total) {
                Box(
                    Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (i <= step) Gold else CardEdge)
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        NoirCard(Modifier.fillMaxWidth().weight(1f)) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                when (step) {
                    1 -> TutorialStep(
                        "GET READY",
                        "4 to 12 players share one phone. Add their names, pick a word pack and a timer. 1, 2 or 3 players are secretly undercovers.",
                        "PLAYERS: 4 TO 12\nPACK: FOOD  ·  TIMER: 60S\nUNDERCOVERS: 1"
                    )
                    2 -> TutorialStep(
                        "SECRET WORDS",
                        "Pass the phone around. Everyone taps to flip their card in private. Civilians all get the same word. Undercovers get a close, sneaky one.",
                        "YOUR WORD: PIZZA\nUNDERCOVER WORD: FLATBREAD"
                    )
                    3 -> TutorialStep(
                        "DESCRIBE IT",
                        "Take turns saying ONE sentence about your word. Never say the word itself. Listen hard: someone is bluffing.",
                        "SPEAKING ORDER\nMaya · Sam · Leo · Zoe\n\"It's round and comes in a box...\""
                    )
                    4 -> TutorialStep(
                        "VOTE IN SECRET",
                        "Pass the phone again and vote. The player with the most votes is out. A tie means nobody is out and you vote again.",
                        "VOTED OUT: SAM\nUNDERCOVER! or CIVILIAN\nPIZZA vs FLATBREAD"
                    )
                    else -> TutorialStep(
                        "WIN THE MATCH",
                        "Civilians win when every undercover is out. Undercovers win when they equal or outnumber the civilians. Civilians score +2 each, undercovers +3. First past the Play To target takes the match.",
                        "CIVILIANS: +2 EACH\nUNDERCOVERS: +3 EACH\nPLAY TO: 10 POINTS"
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (step > 1) {
                NoirButton(
                    "BACK",
                    onClick = { step -= 1 },
                    primary = false,
                    modifier = Modifier.weight(1f),
                    fontSize = 12.sp
                )
            } else {
                NoirButton(
                    "SKIP",
                    onClick = onSkip,
                    primary = false,
                    modifier = Modifier.weight(1f),
                    fontSize = 12.sp
                )
            }
            NoirButton(
                if (step == total) "DONE" else "NEXT",
                onClick = {
                    if (step == total) onDone() else step += 1
                },
                modifier = Modifier.weight(1f),
                fontSize = 12.sp
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun TutorialStep(title: String, body: String, sample: String) {
    Text(
        title,
        style = MaterialTheme.typography.headlineMedium,
        color = Gold,
        fontFamily = FontFamily.Serif,
        textAlign = TextAlign.Center
    )
    Spacer(Modifier.height(12.dp))
    Text(
        body,
        color = Cream,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        textAlign = TextAlign.Center
    )
    Spacer(Modifier.height(16.dp))
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardEdge)
            .padding(14.dp)
    ) {
        Text(
            sample,
            color = Gold,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
