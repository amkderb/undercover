package com.ace.undercover

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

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
    val game = remember { UndercoverGame(ctx.applicationContext) }
    DisposableEffect(Unit) {
        onDispose { game.release() }
    }
    BackHandler(enabled = game.phase != Phase.SETUP) {
        game.newLobby()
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
}
