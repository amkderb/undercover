package com.ace.undercover

import android.content.Context
import android.media.ToneGenerator
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class Phase { SETUP, REVEAL, ORDER, VOTE, VOTE_RESULT, ROUND_END, MATCH_END }

data class Player(
    val name: String,
    val word: String,
    val isUndercover: Boolean,
    val alive: Boolean = true,
    val score: Int = 0,
    val color: Int = 0
)

data class RoundRecord(
    val number: Int,
    val winner: String,
    val civilianWord: String,
    val undercoverWord: String,
    val votedOut: List<String>,
    val undercovers: List<String>
)

data class VoteReveal(
    val tie: Boolean,
    val eliminatedName: String?,
    val wasUndercover: Boolean
)

data class RoundPoints(
    val number: Int,
    val winner: String,
    val gains: List<Pair<String, Int>>
)

data class PlayerCareer(
    val name: String,
    val matches: Int = 0,
    val wins: Int = 0,
    val best: Int = 0,
    val rounds: Int = 0,
    val ucPlays: Int = 0,
    val ucCaught: Int = 0
)

class UndercoverGame(context: Context) {
    private val prefs = context.getSharedPreferences("undercover", Context.MODE_PRIVATE)
    private val sfx = SoundFx()

    var phase by mutableStateOf(Phase.SETUP)
        private set
    var names by mutableStateOf(listOf<String>())
        private set
    var undercoverCount by mutableStateOf(1)
        private set
    var undercoverManual by mutableStateOf(false)
        private set
    var pack by mutableStateOf(Pack.FOOD)
        private set
    var timerSeconds by mutableStateOf(60)
        private set
    var undercoverKnowsWord by mutableStateOf(true)
        private set
    var soundOn by mutableStateOf(true)
        private set
    var hapticsOn by mutableStateOf(true)
        private set
    var targetScore by mutableStateOf(0)
        private set
    var myPairs by mutableStateOf(listOf<Pair<String, String>>())
        private set
    var targetReached by mutableStateOf(false)
        private set
    var confirmQuit by mutableStateOf(false)
        private set

    var players by mutableStateOf(listOf<Player>())
        private set
    var matchRound by mutableStateOf(1)
        private set
    var turnNo by mutableStateOf(1)
        private set
    var civilianWord by mutableStateOf("")
        private set
    var undercoverWord by mutableStateOf("")
        private set
    var revealIndex by mutableStateOf(0)
        private set
    var cardFlipped by mutableStateOf(false)
        private set
    var speakingOrder by mutableStateOf(listOf<Int>())
        private set
    var timerLeft by mutableStateOf(60)
        private set
    var timerRunning by mutableStateOf(false)
        private set
    var votes by mutableStateOf<Map<Int, Int>>(emptyMap())
        private set
    var voterPos by mutableStateOf(0)
        private set
    var voteReveal by mutableStateOf<VoteReveal?>(null)
        private set
    var roundWinner by mutableStateOf("")
        private set
    var lastPoints by mutableStateOf(0)
        private set
    var roundVotedOut by mutableStateOf(listOf<String>())
        private set
    var history by mutableStateOf(listOf<RoundRecord>())
        private set
    var lastVotesSummary by mutableStateOf("")
        private set
    var roundLog by mutableStateOf(listOf<RoundPoints>())
        private set
    var careerMatches by mutableStateOf(0)
        private set
    var careerRounds by mutableStateOf(0)
        private set
    var careerBest by mutableStateOf(0)
        private set
    var careerCivWins by mutableStateOf(0)
        private set
    var careerUcWins by mutableStateOf(0)
        private set
    var playerCareers by mutableStateOf(listOf<PlayerCareer>())
        private set

    private var usedPairs = mutableSetOf<String>()
    private var recentPairs = mutableSetOf<String>()

    init {
        soundOn = prefs.getBoolean("sound", true)
        hapticsOn = prefs.getBoolean("haptics", true)
        undercoverKnowsWord = prefs.getBoolean("knows_word", true)
        timerSeconds = prefs.getInt("timer", 60)
        timerLeft = timerSeconds
        targetScore = prefs.getInt("target", 0).let { if (it in listOf(0, 5, 10, 15)) it else 0 }
        myPairs = (prefs.getString("mypairs", "") ?: "")
            .split("\n")
            .mapNotNull { line ->
                val p = line.split("|")
                if (p.size == 2 && p[0].isNotBlank() && p[1].isNotBlank()) p[0].trim() to p[1].trim() else null
            }
            .take(60)
        val savedPack = packFromName(prefs.getString("pack", ""))
        pack = when {
            savedPack == null -> Pack.FOOD
            savedPack == Pack.MYWORDS && myPairs.isEmpty() -> Pack.FOOD
            else -> savedPack
        }
        names = (prefs.getString("names", "") ?: "")
            .split("\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .take(12)
        loadHistory()
        careerMatches = prefs.getInt("c_matches", 0)
        careerRounds = prefs.getInt("c_rounds", 0)
        careerBest = prefs.getInt("c_best", 0)
        careerCivWins = prefs.getInt("c_civ", 0)
        careerUcWins = prefs.getInt("c_uc", 0)
        loadPlayerCareers()
        recentPairs = (prefs.getString("recent", "") ?: "")
            .split("\n")
            .map { it.trim() }
            .filter { it.contains("|") }
            .take(12)
            .toMutableSet()
        clampAuto()
    }

    private fun packFromName(n: String?): Pack? = Pack.values().firstOrNull { it.name == n }

    fun pairsFor(p: Pack): List<Pair<String, String>> =
        if (p == Pack.MYWORDS) myPairs else p.pairs()

    private fun saveLobby() {
        prefs.edit()
            .putString("names", names.joinToString("\n"))
            .putString("pack", pack.name)
            .putInt("target", targetScore)
            .putString("mypairs", myPairs.joinToString("\n") { it.first + "|" + it.second })
            .apply()
    }

    private fun saveHistory() {
        val kept = history.takeLast(60)
        val enc = kept.joinToString("\u0001") { r ->
            listOf(
                r.number.toString(),
                r.winner,
                r.civilianWord,
                r.undercoverWord,
                r.votedOut.joinToString("\u0003"),
                r.undercovers.joinToString("\u0003")
            ).joinToString("\u0002")
        }
        prefs.edit().putString("history", enc).apply()
    }

    private fun saveCareer() {
        prefs.edit()
            .putInt("c_matches", careerMatches)
            .putInt("c_rounds", careerRounds)
            .putInt("c_best", careerBest)
            .putInt("c_civ", careerCivWins)
            .putInt("c_uc", careerUcWins)
            .apply()
    }

    private fun loadPlayerCareers() {
        val raw = prefs.getString("p_careers", "") ?: ""
        if (raw.isBlank()) return
        playerCareers = raw.split("\n").mapNotNull { line ->
            val p = line.split("|")
            if (p.size < 7) return@mapNotNull null
            PlayerCareer(
                name = p[0],
                matches = p[1].toIntOrNull() ?: 0,
                wins = p[2].toIntOrNull() ?: 0,
                best = p[3].toIntOrNull() ?: 0,
                rounds = p[4].toIntOrNull() ?: 0,
                ucPlays = p[5].toIntOrNull() ?: 0,
                ucCaught = p[6].toIntOrNull() ?: 0
            )
        }.take(40)
    }

    private fun savePlayerCareers() {
        val enc = playerCareers.take(40).joinToString("\n") { c ->
            listOf(
                c.name, c.matches.toString(), c.wins.toString(), c.best.toString(),
                c.rounds.toString(), c.ucPlays.toString(), c.ucCaught.toString()
            ).joinToString("|")
        }
        prefs.edit().putString("p_careers", enc).apply()
    }

    private fun updatePlayerCareer(name: String, change: (PlayerCareer) -> PlayerCareer) {
        val idx = playerCareers.indexOfFirst { it.name.equals(name, true) }
        playerCareers = if (idx < 0) {
            playerCareers + change(PlayerCareer(name))
        } else {
            playerCareers.mapIndexed { i, c -> if (i == idx) change(c) else c }
        }
    }

    fun careerFor(name: String): PlayerCareer? =
        playerCareers.firstOrNull { it.name.equals(name, true) }

    private fun saveRecent() {
        val kept = recentPairs.toList().takeLast(12).toMutableSet()
        recentPairs = kept
        prefs.edit().putString("recent", kept.joinToString("\n")).apply()
    }

    fun clearHistory() {
        history = emptyList()
        saveHistory()
        soundTap()
    }

    private fun loadHistory() {
        val raw = prefs.getString("history", "") ?: ""
        if (raw.isBlank()) return
        history = raw.split("\u0001").mapNotNull { line ->
            val p = line.split("\u0002")
            if (p.size < 6) return@mapNotNull null
            RoundRecord(
                number = p[0].toIntOrNull() ?: return@mapNotNull null,
                winner = p[1],
                civilianWord = p[2],
                undercoverWord = p[3],
                votedOut = if (p[4].isEmpty()) emptyList() else p[4].split("\u0003"),
                undercovers = if (p[5].isEmpty()) emptyList() else p[5].split("\u0003")
            )
        }
    }

    fun release() {
        sfx.release()
    }

    fun autoUndercoverFor(n: Int): Int = when {
        n >= 10 -> 3
        n >= 7 -> 2
        else -> 1
    }

    fun maxUndercovers(n: Int): Int = maxOf(1, (n - 1) / 2).coerceAtMost(4)

    fun soundFlip() {
        if (soundOn) sfx.play(ToneGenerator.TONE_PROP_BEEP)
    }

    fun soundTap() {
        if (soundOn) sfx.play(ToneGenerator.TONE_PROP_PROMPT)
    }

    fun soundWin() {
        if (soundOn) sfx.play(ToneGenerator.TONE_PROP_ACK)
    }

    fun soundFail() {
        if (soundOn) sfx.play(ToneGenerator.TONE_PROP_NACK)
    }

    fun soundTick() {
        if (soundOn) sfx.play(ToneGenerator.TONE_PROP_BEEP2)
    }

    private fun clampAuto() {
        val n = maxOf(4, names.size)
        val max = maxUndercovers(n)
        if (!undercoverManual) {
            undercoverCount = autoUndercoverFor(n).coerceIn(1, max)
        } else {
            undercoverCount = undercoverCount.coerceIn(1, max)
        }
        timerLeft = timerSeconds
    }

    fun addName(raw: String) {
        val nm = raw.trim().replace("\n", " ").take(18)
        if (nm.isEmpty() || names.size >= 12) return
        names = names + nm
        clampAuto()
        saveLobby()
        soundTap()
    }

    fun removeName(index: Int) {
        if (index in names.indices) {
            names = names.filterIndexed { i, _ -> i != index }
            clampAuto()
            saveLobby()
        }
    }

    fun clearNames() {
        if (names.isEmpty()) return
        names = emptyList()
        undercoverManual = false
        clampAuto()
        saveLobby()
        soundTap()
    }

    fun choosePack(p: Pack) {
        if (p == Pack.MYWORDS && myPairs.isEmpty()) return
        pack = p
        saveLobby()
        soundTap()
    }

    fun addPair(civRaw: String, ucRaw: String) {
        val a = civRaw.trim().replace("\n", " ").take(24)
        val b = ucRaw.trim().replace("\n", " ").take(24)
        if (a.isEmpty() || b.isEmpty()) return
        if (myPairs.size >= 60) return
        if (myPairs.any { it.first.equals(a, true) && it.second.equals(b, true) }) return
        myPairs = myPairs + (a to b)
        saveLobby()
        soundTap()
    }

    fun removePair(index: Int) {
        if (index !in myPairs.indices) return
        myPairs = myPairs.filterIndexed { i, _ -> i != index }
        if (pack == Pack.MYWORDS && myPairs.isEmpty()) pack = Pack.FOOD
        saveLobby()
    }

    fun setTarget(n: Int) {
        if (n !in listOf(0, 5, 10, 15)) return
        targetScore = n
        saveLobby()
        soundTap()
    }

    fun setTimer(sec: Int) {
        timerSeconds = sec
        timerLeft = sec
        timerRunning = false
        prefs.edit().putInt("timer", sec).apply()
        soundTap()
    }

    fun changeUndercover(delta: Int) {
        undercoverManual = true
        val max = maxUndercovers(maxOf(4, names.size))
        undercoverCount = (undercoverCount + delta).coerceIn(1, max)
        soundTap()
    }

    fun autoUndercovers() {
        undercoverManual = false
        clampAuto()
        soundTap()
    }

    fun setKnowsWord(on: Boolean) {
        undercoverKnowsWord = on
        prefs.edit().putBoolean("knows_word", on).apply()
    }

    fun setSound(on: Boolean) {
        soundOn = on
        prefs.edit().putBoolean("sound", on).apply()
    }

    fun setHaptics(on: Boolean) {
        hapticsOn = on
        prefs.edit().putBoolean("haptics", on).apply()
    }

    fun startMatch() {
        if (names.size !in 4..12) return
        players = names.mapIndexed { i, n -> Player(n, "", false, true, 0, i) }
        matchRound = 1
        turnNo = 1
        targetReached = false
        roundVotedOut = emptyList()
        roundLog = emptyList()
        usedPairs = mutableSetOf()
        startRoles()
        soundTap()
    }

    private fun startRoles() {
        val pool = pairsFor(pack)
        if (pool.isEmpty()) return
        var avail = pool.filter { "${it.first}|${it.second}" !in usedPairs && "${it.first}|${it.second}" !in recentPairs }
        if (avail.isEmpty()) {
            avail = pool.filter { "${it.first}|${it.second}" !in usedPairs }
        }
        if (avail.isEmpty()) {
            usedPairs = mutableSetOf()
            avail = pool
        }
        val pair = avail.random()
        usedPairs.add("${pair.first}|${pair.second}")
        recentPairs.add("${pair.first}|${pair.second}")
        saveRecent()
        civilianWord = pair.first
        undercoverWord = pair.second
        val maxUc = maxUndercovers(players.size)
        val ucCount = undercoverCount.coerceIn(1, maxUc).coerceAtMost(maxOf(1, players.size - 2))
        val ucSet = players.indices.shuffled().take(ucCount).toSet()
        players = players.mapIndexed { i, p ->
            val uc = i in ucSet
            p.copy(
                word = if (uc) (if (undercoverKnowsWord) undercoverWord else "") else civilianWord,
                isUndercover = uc,
                alive = true
            )
        }
        revealIndex = 0
        cardFlipped = false
        votes = emptyMap()
        voterPos = 0
        voteReveal = null
        roundWinner = ""
        roundVotedOut = emptyList()
        speakingOrder = players.indices.toList()
        timerLeft = timerSeconds
        timerRunning = false
        phase = Phase.REVEAL
    }

    fun flipCard() {
        if (phase == Phase.REVEAL) {
            cardFlipped = true
            soundFlip()
        }
    }

    fun rerollPair() {
        if (phase != Phase.REVEAL || revealIndex != 0 || cardFlipped) return
        val pool = pairsFor(pack)
        if (pool.size < 2) return
        val cur = "$civilianWord|$undercoverWord"
        var avail = pool.filter { "${it.first}|${it.second}" !in usedPairs && "${it.first}|${it.second}" !in recentPairs && "${it.first}|${it.second}" != cur }
        if (avail.isEmpty()) avail = pool.filter { "${it.first}|${it.second}" !in usedPairs && "${it.first}|${it.second}" != cur }
        if (avail.isEmpty()) avail = pool.filter { "${it.first}|${it.second}" != cur }
        if (avail.isEmpty()) return
        val pair = avail.random()
        recentPairs.remove(cur)
        usedPairs.add("${pair.first}|${pair.second}")
        recentPairs.add("${pair.first}|${pair.second}")
        saveRecent()
        civilianWord = pair.first
        undercoverWord = pair.second
        players = players.map { p ->
            if (p.isUndercover) p.copy(word = if (undercoverKnowsWord) undercoverWord else "")
            else p.copy(word = civilianWord)
        }
        soundTap()
    }

    fun revealNext() {
        if (phase != Phase.REVEAL) return
        if (revealIndex < players.size - 1) {
            revealIndex += 1
            cardFlipped = false
        } else {
            startTurn()
        }
        soundTap()
    }

    private fun startTurn() {
        speakingOrder = players.indices.filter { players[it].alive }.shuffled()
        timerLeft = timerSeconds
        timerRunning = false
        cardFlipped = false
        phase = Phase.ORDER
    }

    fun toggleTimer() {
        if (timerSeconds <= 0) return
        if (timerLeft <= 0) timerLeft = timerSeconds
        timerRunning = !timerRunning
        soundTap()
    }

    fun resetTimer() {
        timerLeft = timerSeconds
        timerRunning = false
    }

    fun tickTimer() {
        if (!timerRunning) return
        if (timerLeft > 1) {
            timerLeft -= 1
            if (timerLeft <= 10) soundTick()
        } else {
            timerLeft = 0
            timerRunning = false
            soundFail()
        }
    }

    fun startVoting() {
        if (phase != Phase.ORDER) return
        timerRunning = false
        votes = emptyMap()
        voterPos = 0
        phase = Phase.VOTE
        soundTap()
    }

    fun currentVoter(): Int? {
        val voters = speakingOrder.filter { players.getOrNull(it)?.alive == true }
        return voters.getOrNull(voterPos)
    }

    fun castVote(target: Int) {
        if (phase != Phase.VOTE) return
        val voters = speakingOrder.filter { players.getOrNull(it)?.alive == true }
        if (voterPos >= voters.size) return
        val voter = voters[voterPos]
        if (target == voter) return
        if (target !in players.indices || !players[target].alive) return
        votes = votes + (voter to target)
        soundTap()
        if (voterPos < voters.size - 1) {
            voterPos += 1
        } else {
            tallyVotes(voters)
        }
    }

    private fun tallyVotes(voters: List<Int>) {
        val counts = LinkedHashMap<Int, Int>()
        for (i in voters) counts[i] = 0
        for ((_, t) in votes) counts[t] = (counts[t] ?: 0) + 1
        val max = counts.values.maxOrNull() ?: 0
        val leaders = counts.filter { it.value == max }.keys.toList()
        lastVotesSummary = counts.filter { it.value > 0 }
            .entries.sortedByDescending { it.value }
            .joinToString("  ") { "${players[it.key].name}: ${it.value}" }
        if (leaders.size != 1) {
            voteReveal = VoteReveal(tie = true, eliminatedName = null, wasUndercover = false)
            phase = Phase.VOTE_RESULT
        } else {
            val out = leaders.first()
            val p = players[out]
            roundVotedOut = roundVotedOut + p.name
            players = players.mapIndexed { i, pl -> if (i == out) pl.copy(alive = false) else pl }
            voteReveal = VoteReveal(tie = false, eliminatedName = p.name, wasUndercover = p.isUndercover)
            phase = Phase.VOTE_RESULT
        }
    }

    fun continueAfterVote() {
        if (phase != Phase.VOTE_RESULT) return
        val vr = voteReveal
        if (vr == null || vr.tie) {
            nextTurn()
            return
        }
        val alive = players.indices.filter { players[it].alive }
        val uc = alive.count { players[it].isUndercover }
        val civ = alive.size - uc
        if (uc == 0) {
            finishRound("CIVILIANS")
        } else if (uc >= civ || alive.size <= 2) {
            finishRound("UNDERCOVERS")
        } else {
            nextTurn()
        }
    }

    private fun nextTurn() {
        turnNo += 1
        startTurn()
    }

    private fun finishRound(winner: String) {
        roundWinner = winner
        if (winner == "CIVILIANS") {
            lastPoints = 2
            players = players.map { p -> if (!p.isUndercover) p.copy(score = p.score + 2) else p }
            soundWin()
        } else {
            lastPoints = 3
            players = players.map { p -> if (p.isUndercover) p.copy(score = p.score + 3) else p }
            soundFail()
        }
        targetReached = targetScore > 0 && players.any { it.score >= targetScore }
        val gains = players.map { p ->
            p.name to when {
                winner == "CIVILIANS" && !p.isUndercover -> 2
                winner == "UNDERCOVERS" && p.isUndercover -> 3
                else -> 0
            }
        }
        roundLog = roundLog + RoundPoints(matchRound, winner, gains)
        history = history + RoundRecord(
            number = matchRound,
            winner = winner,
            civilianWord = civilianWord,
            undercoverWord = undercoverWord,
            votedOut = roundVotedOut,
            undercovers = players.filter { it.isUndercover }.map { it.name }
        )
        saveHistory()
        careerRounds += 1
        if (winner == "CIVILIANS") careerCivWins += 1 else careerUcWins += 1
        saveCareer()
        players.forEach { p ->
            val caughtNow = p.isUndercover && roundVotedOut.contains(p.name)
            updatePlayerCareer(p.name) { c ->
                c.copy(
                    rounds = c.rounds + 1,
                    ucPlays = c.ucPlays + if (p.isUndercover) 1 else 0,
                    ucCaught = c.ucCaught + if (caughtNow) 1 else 0
                )
            }
        }
        savePlayerCareers()
        phase = Phase.ROUND_END
    }

    fun nextRound() {
        if (phase != Phase.ROUND_END) return
        if (targetReached) {
            recordCareerMatch()
            phase = Phase.MATCH_END
            soundTap()
            return
        }
        matchRound += 1
        turnNo = 1
        startRoles()
        soundTap()
    }

    fun endMatch() {
        if (phase == Phase.ROUND_END) {
            recordCareerMatch()
            phase = Phase.MATCH_END
            soundTap()
        }
    }

    private fun recordCareerMatch() {
        careerMatches += 1
        val top = players.maxOfOrNull { it.score } ?: 0
        if (top > careerBest) careerBest = top
        saveCareer()
        players.forEach { p ->
            updatePlayerCareer(p.name) { c ->
                c.copy(
                    matches = c.matches + 1,
                    wins = c.wins + if (top > 0 && p.score == top) 1 else 0,
                    best = maxOf(c.best, p.score)
                )
            }
        }
        savePlayerCareers()
    }

    fun playAgainSamePlayers() {
        if (players.isEmpty()) return
        players = players.mapIndexed { i, p -> Player(p.name, "", false, true, 0, i) }
        matchRound = 1
        turnNo = 1
        targetReached = false
        roundVotedOut = emptyList()
        roundLog = emptyList()
        usedPairs = mutableSetOf()
        startRoles()
        soundTap()
    }

    fun requestQuit() {
        if (phase == Phase.SETUP || phase == Phase.MATCH_END) {
            newLobby()
        } else {
            confirmQuit = true
        }
    }

    fun confirmQuitNow() {
        confirmQuit = false
        newLobby()
    }

    fun cancelQuit() {
        confirmQuit = false
    }

    fun newLobby() {
        phase = Phase.SETUP
        players = emptyList()
        speakingOrder = emptyList()
        votes = emptyMap()
        voteReveal = null
        timerRunning = false
        cardFlipped = false
        confirmQuit = false
        soundTap()
    }
}
