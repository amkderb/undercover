package com.ace.undercover

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UndercoverTheme {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppRoot() {
    val ctx = LocalContext.current
    val view = LocalView.current
    val game = remember { UndercoverGame(ctx.applicationContext) }
    DisposableEffect(game.phase) {
        view.keepScreenOn = game.phase == Phase.REVEAL || game.phase == Phase.ORDER || game.phase == Phase.VOTE
        onDispose { }
    }
    DisposableEffect(Unit) {
        onDispose {
            view.keepScreenOn = false
            game.release()
        }
    }
    BackHandler(enabled = game.phase != Phase.SETUP) {
        game.requestQuit()
    }
    NoirBackground {
        when (game.phase) {
            Phase.SETUP -> LobbyScreen(game)
            Phase.REVEAL -> RevealScreen(game)
            Phase.ORDER -> OrderScreen(game)
            Phase.VOTE -> VoteScreen(game)
            Phase.VOTE_RESULT -> VoteResultScreen(game)
            Phase.ROUND_END -> RoundEndScreen(game)
            Phase.MATCH_END -> MatchEndScreen(game)
        }
    }
    if (game.confirmQuit) {
        AlertDialog(
            onDismissRequest = { game.cancelQuit() },
            containerColor = Card,
            title = {
                Text("QUIT MATCH?", color = Gold, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Black)
            },
            text = {
                Text("Leave this match? Scores and the current round will be lost.", color = Cream)
            },
            confirmButton = {
                TextButton(onClick = { game.confirmQuitNow() }) {
                    Text("QUIT MATCH", color = Crimson, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { game.cancelQuit() }) {
                    Text("CANCEL", color = Gold, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
