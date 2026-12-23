# Undercover

A pass-the-phone party word game for 4-12 players, built offline for one phone.

- Lobby: add 4-12 player names (saved for next time, CLEAR ALL), pick 1-4 undercovers (auto rule: 1 for 4-6, 2 for 7-9, 3 for 10-12, still adjustable), choose a word pack (Food, Animals, Places, Objects, Screen, Sports, School, Arabic, Mixed, plus your own My Words pairs), a round timer (off, 30s, 60s, 90s, 120s), a Play To target (off, 5, 10 or 15 points) and a 5-step guided TUTORIAL
- 176 original word pairs across the packs (including an Arabic word pack), never the same pair twice in one match, plus custom pairs you add yourself in My Words
- Color dot per player in the lobby, speaking order, vote buttons and scores
- Quit asks before leaving an active match; names, settings, play-to target, custom words and the last 60 rounds are saved between app launches
- Private pass-the-phone reveal with a card flip: civilians see their word, undercovers see their similar word (or no word at all when "Undercover sees the word" is off)
- Speaking order with how many undercovers are still hiding, an optional countdown timer that beeps in the last 10 seconds and shows TIME'S UP, each player describes their word in one sentence
- Secret pass-the-phone voting with a tally, voted-out reveal, word pair shown when an undercover is caught, tie handling
- Win rules: civilians win when every undercover is out; undercovers win when they equal or outnumber civilians or survive to the final two
- Career stats in the lobby (matches, rounds, best score, civilian and undercover wins), recent word pairs avoided across matches, clearable round history
- Scoring across rounds: civilians +2 each, undercovers +3 each; round-end shows +points THIS ROUND, match end has a ROUND BY ROUND scoreboard, a shareable result card, round history, match standings, play again with the same players
- Mystery/noir look: deep ink and purple, gold and crimson accents, bold serif type, card flips
- Sound and haptic toggles, how-to-play, Ask Pally share button, no ads, no accounts, no internet needed

Version 1.3 / versionCode 4. Package com.ace.undercover. Kotlin + Jetpack Compose, minSdk 26, target 35.
Built by GitHub Actions (.github/workflows/build.yml -> release tag latest, gauntlet.yml -> emulator check).
