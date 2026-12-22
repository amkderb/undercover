# Undercover

A pass-the-phone party word game for 4-12 players, built offline for one phone.

- Lobby: add 4-12 player names, pick 1-4 undercovers (auto rule: 1 for 4-6, 2 for 7-9, 3 for 10-12, still adjustable), choose a word pack (Food, Animals, Places, Objects, Screen, Mixed) and a round timer (off, 60s, 90s, 120s)
- 110 original word pairs across the packs
- Private pass-the-phone reveal with a card flip: civilians see their word, undercovers see their similar word (or no word at all when "Undercover sees the word" is off)
- Speaking order with an optional countdown timer, each player describes their word in one sentence
- Secret pass-the-phone voting with a tally, voted-out reveal, word pair shown when an undercover is caught, tie handling
- Win rules: civilians win when every undercover is out; undercovers win when they equal or outnumber civilians or survive to the final two
- Scoring across rounds: civilians +2 each, undercovers +3 each; round history, match standings, play again with the same players
- Mystery/noir look: deep ink and purple, gold and crimson accents, bold serif type, card flips
- Sound and haptic toggles, how-to-play, Ask Pally share button, no ads, no accounts, no internet needed

Version 1.0 / versionCode 1. Package com.ace.undercover. Kotlin + Jetpack Compose, minSdk 26, target 35.
Built by GitHub Actions (.github/workflows/build.yml -> release tag latest, gauntlet.yml -> emulator check).
