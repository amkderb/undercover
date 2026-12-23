#!/usr/bin/env bash
set -uo pipefail

OUT=gauntlet
APK=gauntlet-apk/undercover.apk
PKG=com.ace.undercover

adb() { timeout "${ADB_TIMEOUT:-45}" adb "$@"; }

mkdir -p "$OUT"
ADB_TIMEOUT=90 adb wait-for-device
adb shell input keyevent 82 || true
adb shell settings put global hide_error_dialogs 1 || true
adb shell wm size 1080x2340 > "$OUT/wmsize.txt" 2>&1 || true
sleep 2
ADB_TIMEOUT=300 adb install -r "$APK" > "$OUT/install.txt" 2>&1 || { cat "$OUT/install.txt"; exit 1; }
adb shell pm clear "$PKG" > "$OUT/clear.txt" 2>&1 || true
adb logcat -c || true
sleep 3

SIZE=$(adb shell wm size | tr -d '\r' | grep -o '[0-9]*x[0-9]*' | tail -1)
W=${SIZE%x*}
H=${SIZE#*x}
echo "screen ${W}x${H}" > "$OUT/screen.txt"
: > "$OUT/checks.txt"
: > "$OUT/taps.txt"

check() {
  local name="$1" needle="$2" file="$3"
  if grep -qF -- "$needle" "$file" 2>/dev/null; then
    echo "$name: YES" >> "$OUT/checks.txt"
  else
    echo "$name: NO" >> "$OUT/checks.txt"
  fi
}

check_or() {
  local name="$1" a="$2" b="$3" file="$4"
  if grep -qF -- "$a" "$file" 2>/dev/null || grep -qF -- "$b" "$file" 2>/dev/null; then
    echo "$name: YES" >> "$OUT/checks.txt"
  else
    echo "$name: NO" >> "$OUT/checks.txt"
  fi
}

launch() {
  adb shell am force-stop "$PKG" || true
  sleep 1
  adb shell am start -W -n "$PKG/.MainActivity" "$@" > "$OUT/last_start.txt" 2>&1 || true
}

shot() {
  sleep "$2"
  adb exec-out screencap -p > "$OUT/$1.png" 2>/dev/null || true
  if [ ! -s "$OUT/$1.png" ]; then
    sleep 2
    adb exec-out screencap -p > "$OUT/$1.png" 2>/dev/null || true
  fi
  echo "shot $1"
}

dump_ui() {
  rm -f "$OUT/$1.xml"
  adb shell rm -f /sdcard/ui.xml >/dev/null 2>&1 || true
  for _d in 1 2 3; do
    adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 || true
    adb pull /sdcard/ui.xml "$OUT/$1.xml" >/dev/null 2>&1 || true
    if [ -s "$OUT/$1.xml" ]; then return 0; fi
    sleep 2
  done
}

kb_shown() {
  if adb shell dumpsys input_method 2>/dev/null | tr -d '\r' | grep -q 'mInputShown=true'; then echo yes; else echo no; fi
}

kb_off() {
  if [ "$(kb_shown)" = "yes" ]; then
    adb shell input keyevent 4 || true
    sleep 1
    echo "keyboard closed with BACK" >> "$OUT/taps.txt"
  fi
}

scroll_down() {
  adb shell input swipe $((W / 2)) $((H * 78 / 100)) $((W / 2)) $((H * 38 / 100)) 320 || true
  sleep 2
}

scroll_top() {
  for _t in 1 2 3; do
    adb shell input swipe $((W / 2)) $((H * 35 / 100)) $((W / 2)) $((H * 86 / 100)) 250 || true
  done
  sleep 2
}

tap_text() {
  local want="$1"
  local mode="${2:-exact}"
  dump_ui last
  local coords
  coords=$(python3 - "$OUT/last.xml" "$want" "$mode" "$H" "$W" <<'PY'
import sys, re, xml.etree.ElementTree as ET
path, want, mode, H, W = sys.argv[1], sys.argv[2], sys.argv[3], int(sys.argv[4]), int(sys.argv[5])
try:
    root = ET.parse(path).getroot()
except Exception:
    print(''); sys.exit(0)
parent = {c: p for p in root.iter() for c in p}

def own_bounds(n):
    m = re.match(r'\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]', n.get('bounds') or '')
    if not m:
        return None
    x1, y1, x2, y2 = (int(m.group(i)) for i in (1, 2, 3, 4))
    if x2 > x1 and y2 > y1:
        return (x1, y1, x2, y2)
    return None

def bounds(n):
    cur = n
    for _ in range(6):
        if cur is None:
            return None
        b = own_bounds(cur)
        if b is not None:
            return b
        cur = parent.get(cur)
    return None

best_exact = None
best_any = None
for n in root.iter('node'):
    txt = (n.get('text') or '').strip()
    desc = (n.get('content-desc') or '').strip()
    b = bounds(n)
    if b is None:
        continue
    x1, y1, x2, y2 = b
    cx, cy = (x1 + x2) // 2, (y1 + y2) // 2
    if not (10 <= cx < W - 10 and 10 <= cy < H - 10):
        continue
    area = (x2 - x1) * (y2 - y1)
    for cand in (txt, desc):
        if not cand:
            continue
        if cand == want:
            if best_exact is None or area > best_exact[0]:
                best_exact = (area, cx, cy)
        if mode != 'exact' and want.lower() in cand.lower():
            if best_any is None or area > best_any[0]:
                best_any = (area, cx, cy)
best = best_exact if best_exact is not None else (best_any if mode != 'exact' else None)
if best is not None:
    print(f"{best[1]} {best[2]}")
PY
)
  coords=$(echo "$coords" | tr -d '\r' | tail -1)
  if [ -n "$coords" ]; then
    adb shell input tap $coords
    sleep 1
    echo "tapped [$want] at $coords" | tee -a "$OUT/taps.txt"
    return 0
  else
    echo "NOT FOUND: [$want]" | tee -a "$OUT/taps.txt"
    return 1
  fi
}

tap_scroll() {
  local want="$1" tries="${2:-4}"
  for _j in $(seq 1 "$tries"); do
    if tap_text "$want" exact; then return 0; fi
    scroll_down
  done
  return 1
}

scroll_up() {
  adb shell input swipe $((W / 2)) $((H * 40 / 100)) $((W / 2)) $((H * 82 / 100)) 300 || true
  sleep 2
}

tap_up_scroll() {
  local want="$1" tries="${2:-4}"
  for _j in $(seq 1 "$tries"); do
    if tap_text "$want" exact; then return 0; fi
    scroll_up
  done
  return 1
}

# ---------- 1. lobby ----------
launch
shot 01-lobby 2
dump_ui 01-lobby
check "lobby title" "UNDERCOVER" "$OUT/01-lobby.xml"
check "lobby tagline" "PASS · DISCUSS · VOTE" "$OUT/01-lobby.xml"
check "lobby players label" "PLAYERS" "$OUT/01-lobby.xml"
check "lobby player count" "0 / 12 players" "$OUT/01-lobby.xml"
check "lobby undercover count" "UNDERCOVERS: 1" "$OUT/01-lobby.xml"
check "lobby auto rule" "AUTO: 1 FOR 4-6" "$OUT/01-lobby.xml"
check "lobby word pack" "WORD PACK" "$OUT/01-lobby.xml"
check "lobby pack summary" "PACK: FOOD" "$OUT/01-lobby.xml"
check "lobby timer summary" "TIMER: 60S" "$OUT/01-lobby.xml"
: > "$OUT/01b-lobby-all.xml"
for _i in 1 2 3 4 5 6 7 8; do
  scroll_down
  dump_ui "lobby-s$_i"
  cat "$OUT/lobby-s$_i.xml" >> "$OUT/01b-lobby-all.xml" 2>/dev/null || true
done
check "lobby start button" "START GAME" "$OUT/01b-lobby-all.xml"
check "lobby how to play" "HOW TO PLAY" "$OUT/01b-lobby-all.xml"
check "lobby history" "HISTORY (0)" "$OUT/01b-lobby-all.xml"
check "lobby ask pally" "ASK PALLY" "$OUT/01b-lobby-all.xml"
check "lobby version" "UNDERCOVER v1.4" "$OUT/01b-lobby-all.xml"
check "lobby play to" "PLAY TO" "$OUT/01b-lobby-all.xml"
check "lobby my words" "MY WORDS" "$OUT/01b-lobby-all.xml"
check "lobby add words" "ADD CUSTOM WORDS" "$OUT/01b-lobby-all.xml"
check "lobby timer 30 chip" "30s" "$OUT/01b-lobby-all.xml"
check "lobby pack count" "PAIRS" "$OUT/01b-lobby-all.xml"
check "lobby career" "CAREER" "$OUT/01b-lobby-all.xml"
check "lobby career matches" "MATCHES PLAYED" "$OUT/01b-lobby-all.xml"
check "lobby pack sports" "Sports" "$OUT/01b-lobby-all.xml"
check "lobby pack school" "School" "$OUT/01b-lobby-all.xml"
check "lobby pack arabic" "Arabic" "$OUT/01b-lobby-all.xml"
check "lobby pack movies" "Movies" "$OUT/01b-lobby-all.xml"
check "lobby pack anime" "Anime" "$OUT/01b-lobby-all.xml"
check "lobby pack ramadan" "Ramadan" "$OUT/01b-lobby-all.xml"
check "lobby pack egypt" "Egypt" "$OUT/01b-lobby-all.xml"
check "lobby timer tick note" "TICK SOUND IN THE LAST 10 SECONDS" "$OUT/01b-lobby-all.xml"
check "lobby tutorial button" "TUTORIAL" "$OUT/01b-lobby-all.xml"
check "lobby settings toggle word" "Undercover sees the word" "$OUT/01b-lobby-all.xml"
scroll_top

# ---------- 2. add 4 players ----------
add_player() {
  local nm="$1"
  tap_text "Player name field" exact || tap_text "Player name" exact || true
  sleep 1
  adb shell input text "$nm" || true
  sleep 1
  tap_text "ADD PLAYER" exact || true
  sleep 2
}

scroll_top
add_player "Maya"
add_player "Sam"
add_player "Leo"
add_player "Zoe"
scroll_top
sleep 1
shot 02-players 1
dump_ui 02-players
check "players count 4" "4 / 12 players" "$OUT/02-players.xml"
check "player Maya" "Maya" "$OUT/02-players.xml"
check "player Sam" "Sam" "$OUT/02-players.xml"
check "player Leo" "Leo" "$OUT/02-players.xml"
check "player Zoe" "Zoe" "$OUT/02-players.xml"

# pack select
tap_scroll "Animals" 4 || true
sleep 1
dump_ui 02b-pack
check "pack switched" "PACK: ANIMALS" "$OUT/02b-pack.xml"

# custom word pair
tap_scroll "ADD CUSTOM WORDS" 8 || true
sleep 1
dump_ui 02c-words-dialog
check "custom words dialog" "ADD WORD PAIR" "$OUT/02c-words-dialog.xml"
tap_text "Civilian word field" exact || true
sleep 1
adb shell input text "Sunrise" || true
sleep 1
tap_text "Undercover word field" exact || true
sleep 1
adb shell input text "Sunset" || true
sleep 1
kb_off
sleep 1
tap_text "SAVE PAIR" exact || true
sleep 2
dump_ui 02d-words-saved
check "custom pair saved" "CUSTOM PAIRS: 1" "$OUT/02d-words-saved.xml"
: > "$OUT/02e-mywords-all.xml"
scroll_top
for _j in 1 2 3 4 5 6 7 8; do
  scroll_down
  dump_ui "02e-s$_j"
  cat "$OUT/02e-s$_j.xml" >> "$OUT/02e-mywords-all.xml" 2>/dev/null || true
done
check "my words chip" "My Words" "$OUT/02e-mywords-all.xml"
scroll_top

# ---------- 3. round 1 reveal ----------
tap_scroll "START GAME" 5 || true
sleep 2
dump_ui last
if ! grep -qF "REVEAL 1 OF 4" "$OUT/last.xml"; then
  scroll_top
  tap_scroll "START GAME" 5 || true
  sleep 2
fi
shot 03-handover 1
dump_ui 03-handover
check "reveal handover" "PASS THE PHONE TO" "$OUT/03-handover.xml"
check "reveal counter" "REVEAL 1 OF 4" "$OUT/03-handover.xml"
check "reveal card front" "TAP TO REVEAL" "$OUT/03-handover.xml"
check "reveal button" "REVEAL MY WORD" "$OUT/03-handover.xml"
check "reveal screen stays on" "SCREEN STAYS ON" "$OUT/03-handover.xml"
check "reroll pair button" "RE-ROLL PAIR" "$OUT/03-handover.xml"
tap_text "RE-ROLL PAIR" exact || true
sleep 1
dump_ui 03b-reroll
check "reroll keeps handover" "REVEAL MY WORD" "$OUT/03b-reroll.xml"
check "reroll card front" "TAP TO REVEAL" "$OUT/03b-reroll.xml"

reveal_all() {
  local tag="$1"
  for i in 1 2 3 4; do
    dump_ui last
    if [ "$tag" = "r1" ] && [ "$i" = "1" ] && ! grep -qF "REVEAL MY WORD" "$OUT/last.xml"; then
      # make sure we are on the handover
      sleep 1
    fi
    tap_text "REVEAL MY WORD" exact || true
    sleep 1
    if [ "$tag" = "r1" ] && [ "$i" = "1" ]; then
      adb exec-out screencap -p > "$OUT/04-reveal-card.png" 2>/dev/null || true
    fi
    dump_ui "reveal-$tag-$i"
    tap_text "DONE - HIDE" exact || true
    sleep 1
  done
}

reveal_all "r1"
sleep 1
dump_ui 05-order
check "speaking order" "SPEAKING ORDER" "$OUT/05-order.xml"
check "undercovers hiding count" "UNDERCOVERS STILL HIDING" "$OUT/05-order.xml"
check "one sentence rule" "ONE sentence" "$OUT/05-order.xml"
check "timer shown" "TIMER" "$OUT/05-order.xml"
check "start timer button" "START TIMER" "$OUT/05-order.xml"
check "start voting button" "START VOTING" "$OUT/05-order.xml"
check "order screen stays on" "SCREEN STAYS ON" "$OUT/05-order.xml"

# count roles across the four private reveals
UC=0
CIV=0
for f in "$OUT"/reveal-r1-*.xml; do
  if grep -qF "YOU ARE THE UNDERCOVER" "$f" 2>/dev/null; then UC=$((UC + 1)); fi
  if grep -qF "YOUR WORD" "$f" 2>/dev/null; then CIV=$((CIV + 1)); fi
done
if [ "$UC" = "1" ]; then echo "one undercover card: YES" >> "$OUT/checks.txt"; else echo "one undercover card: NO" >> "$OUT/checks.txt"; fi
if [ "$CIV" = "3" ]; then echo "three civilian cards: YES" >> "$OUT/checks.txt"; else echo "three civilian cards: NO" >> "$OUT/checks.txt"; fi

# timer start/pause
tap_text "START TIMER" exact || true
sleep 2
dump_ui 05b-timer
check "timer running" "PAUSE TIMER" "$OUT/05b-timer.xml"
tap_text "PAUSE TIMER" exact || true
sleep 1

vote_all() {
  for _v in 1 2 3 4 5; do
    dump_ui last
    if ! grep -qF "WHO IS THE UNDERCOVER?" "$OUT/last.xml"; then break; fi
    TARGET=""
    for cand in Maya Sam Leo Zoe; do
      if grep -qF "Vote $cand" "$OUT/last.xml"; then TARGET="$cand"; break; fi
    done
    if [ -z "$TARGET" ]; then break; fi
    tap_text "Vote $TARGET" exact || true
    sleep 1
  done
}

finish_round() {
  local tag="$1"
  for turn in 1 2 3 4; do
    sleep 1
    dump_ui last
    if grep -qF "CIVILIANS WIN" "$OUT/last.xml" || grep -qF "UNDERCOVERS WIN" "$OUT/last.xml"; then break; fi
    if grep -qF "START VOTING" "$OUT/last.xml"; then
      tap_text "START VOTING" exact || true
      sleep 1
    fi
    vote_all
    sleep 1
    dump_ui "vote-result-$tag-$turn"
    if [ "$tag" = "r1" ] && [ "$turn" = "1" ]; then
      adb exec-out screencap -p > "$OUT/07-vote-result.png" 2>/dev/null || true
      check "vote result header" "VOTED OUT" "$OUT/vote-result-$tag-$turn.xml"
    fi
    tap_text "CONTINUE" exact || true
    sleep 2
  done
}

finish_round "r1"
sleep 1
shot 08-round-end 1
dump_ui 08-round-end
check "round 1 complete" "ROUND 1 COMPLETE" "$OUT/08-round-end.xml"
check_or "round 1 winner" "CIVILIANS WIN" "UNDERCOVERS WIN" "$OUT/08-round-end.xml"
check_or "round points" "+2 POINTS EACH" "+3 POINTS EACH" "$OUT/08-round-end.xml"
check "round civilian word" "CIVILIAN WORD" "$OUT/08-round-end.xml"
check "round undercover word" "UNDERCOVER WORD" "$OUT/08-round-end.xml"
check "round scores" "SCORES" "$OUT/08-round-end.xml"
check "round this round gains" "SCORES · THIS ROUND" "$OUT/08-round-end.xml"
check "next round button" "NEXT ROUND" "$OUT/08-round-end.xml"
check "end match button" "END MATCH" "$OUT/08-round-end.xml"

# vote result role checks across the files
ROLE_OK=0
for f in "$OUT"/vote-result-r1-*.xml; do
  if grep -qF "CIVILIAN" "$f" 2>/dev/null || grep -qF "UNDERCOVER!" "$f" 2>/dev/null || grep -qF "TIED VOTE" "$f" 2>/dev/null; then ROLE_OK=1; fi
done
if [ "$ROLE_OK" = "1" ]; then echo "vote result role shown: YES" >> "$OUT/checks.txt"; else echo "vote result role shown: NO" >> "$OUT/checks.txt"; fi

# ---------- 4. round 2: next round keeps players + scores ----------
tap_text "NEXT ROUND" exact || true
sleep 2
dump_ui 08b-round2-start
check "round 2 started" "REVEAL 1 OF 4" "$OUT/08b-round2-start.xml"
check "round 2 match round" "MATCH ROUND 2" "$OUT/08b-round2-start.xml"
reveal_all "r2"
sleep 1
dump_ui 08c-order2
check "round 2 speaking order" "SPEAKING ORDER" "$OUT/08c-order2.xml"
finish_round "r2"
sleep 1
dump_ui 08d-round2-end
check "round 2 complete" "ROUND 2 COMPLETE" "$OUT/08d-round2-end.xml"
if grep -qE 'text="[2-9] pts"' "$OUT/08d-round2-end.xml"; then
  echo "scores accumulated: YES" >> "$OUT/checks.txt"
else
  echo "scores accumulated: NO" >> "$OUT/checks.txt"
fi
shot 08e-round2-end 1

# ---------- 5. match end ----------
tap_text "END MATCH" exact || true
sleep 2
shot 09-match-end 1
dump_ui 09-match-end
check "match over" "MATCH OVER" "$OUT/09-match-end.xml"
check "standings" "STANDINGS" "$OUT/09-match-end.xml"
check "rounds played stat" "ROUNDS PLAYED" "$OUT/09-match-end.xml"
check "top score" "TOP SCORE" "$OUT/09-match-end.xml"
check "round by round" "ROUND BY ROUND" "$OUT/09-match-end.xml"
check "play again same players" "PLAY AGAIN (SAME PLAYERS)" "$OUT/09-match-end.xml"
check "share result" "SHARE RESULT CARD" "$OUT/09-match-end.xml"
check "share result image" "SHARE RESULT CARD" "$OUT/09-match-end.xml"
rm -f "$OUT/09-match-end-low.xml"
for _i in 1 2 3 4 5; do
  scroll_down
  dump_ui "09-match-end-s$_i"
  cat "$OUT/09-match-end-s$_i.xml" >> "$OUT/09-match-end-low.xml" 2>/dev/null || true
done
check "new lobby button" "NEW LOBBY" "$OUT/09-match-end-low.xml"
scroll_top

tap_text "SHARE RESULT CARD" exact || true
sleep 2
adb shell dumpsys window 2>/dev/null | grep -iE "mCurrentFocus|mFocusedApp" > "$OUT/09d-share-focus.txt" || true
if grep -qiE "intentresolver|chooser|resolver|share" "$OUT/09d-share-focus.txt"; then echo "share result opens chooser: YES" >> "$OUT/checks.txt"; else echo "share result opens chooser: NO" >> "$OUT/checks.txt"; fi
adb shell input keyevent 4 || true
sleep 1
dump_ui 09d-after-share
check "back from share to match end" "MATCH OVER" "$OUT/09d-after-share.xml"

tap_text "PLAY AGAIN (SAME PLAYERS)" exact || true
sleep 2
dump_ui 09b-play-again
check "play again round 1" "REVEAL 1 OF 4" "$OUT/09b-play-again.xml"
check "play again match round 1" "MATCH ROUND 1" "$OUT/09b-play-again.xml"
tap_text "QUIT" exact || true
sleep 2
dump_ui 09c-quit-dialog
check "quit confirm dialog" "QUIT MATCH?" "$OUT/09c-quit-dialog.xml"
tap_text "QUIT MATCH" exact || true
sleep 2

# ---------- 6. lobby again: history + how to play ----------
scroll_top
dump_ui 10-lobby-return
check "lobby names kept" "4 / 12 players" "$OUT/10-lobby-return.xml"
: > "$OUT/10b-lobby-all.xml"
for _i in 1 2 3 4 5 6 7 8; do
  scroll_down
  dump_ui "lobby2-s$_i"
  cat "$OUT/lobby2-s$_i.xml" >> "$OUT/10b-lobby-all.xml" 2>/dev/null || true
done
check "history count 2" "HISTORY (2)" "$OUT/10b-lobby-all.xml"
check "player career card" "PLAYER CAREER" "$OUT/10b-lobby-all.xml"
check "player career undercover line" "AS UNDERCOVER" "$OUT/10b-lobby-all.xml"
check "player career caught line" "CAUGHT" "$OUT/10b-lobby-all.xml"

tap_scroll "HISTORY (2)" 6 || true
sleep 2
shot 10-history 1
dump_ui 10-history
check "history dialog" "ROUND HISTORY" "$OUT/10-history.xml"
check "history round 1" "ROUND 1" "$OUT/10-history.xml"
check "history round 2" "ROUND 2" "$OUT/10-history.xml"
check "history clear button" "CLEAR HISTORY" "$OUT/10-history.xml"
tap_text "CLOSE" exact || true
sleep 1

tap_scroll "HOW TO PLAY" 4 || true
sleep 1
dump_ui 11-howto
: > "$OUT/11-howto-all.xml"
cat "$OUT/11-howto.xml" >> "$OUT/11-howto-all.xml" 2>/dev/null || true
for _i in 1 2 3 4; do
  adb shell input swipe $((W / 2)) $((H * 70 / 100)) $((W / 2)) $((H * 45 / 100)) 300 || true
  sleep 1
  dump_ui "11-howto-s$_i"
  cat "$OUT/11-howto-s$_i.xml" >> "$OUT/11-howto-all.xml" 2>/dev/null || true
done
check "how to play dialog" "HOW TO PLAY" "$OUT/11-howto-all.xml"
check "how to play text" "4 to 12 players" "$OUT/11-howto-all.xml"
check "how to play scoring" "Undercovers win: +3" "$OUT/11-howto-all.xml"
check "how to play packs" "Sports, School, Arabic" "$OUT/11-howto-all.xml"
check "how to play tutorial" "5 step walkthrough" "$OUT/11-howto-all.xml"
check "how to play reroll" "RE-ROLL PAIR" "$OUT/11-howto-all.xml"
check "how to play share image" "SHARE RESULT CARD" "$OUT/11-howto-all.xml"
tap_text "GOT IT" exact || true
sleep 1

# ---------- 7. tutorial ----------
scroll_up
tap_scroll "TUTORIAL" 5 || true
sleep 1
dump_ui 12-tutorial-1
check "tutorial open" "TUTORIAL" "$OUT/12-tutorial-1.xml"
check "tutorial step 1" "STEP 1 OF 5" "$OUT/12-tutorial-1.xml"
tap_text "NEXT" exact || true
sleep 1
dump_ui 12-tutorial-2
check "tutorial step 2" "STEP 2 OF 5" "$OUT/12-tutorial-2.xml"
for _s in 3 4 5; do
  tap_text "NEXT" exact || true
  sleep 1
done
shot 12-tutorial-5 1
dump_ui 12-tutorial-5
check "tutorial step 5" "STEP 5 OF 5" "$OUT/12-tutorial-5.xml"
tap_text "DONE" exact || true
sleep 2
dump_ui 12b-after-tutorial
rm -f "$OUT/12c-after-tutorial-all.xml"
for _i in 1 2 3 4 5; do
  scroll_down
  dump_ui "12c-after-tutorial-s$_i"
  cat "$OUT/12c-after-tutorial-s$_i.xml" >> "$OUT/12c-after-tutorial-all.xml" 2>/dev/null || true
done
check "tutorial closed" "START GAME" "$OUT/12c-after-tutorial-all.xml"

# ---------- logs ----------
adb logcat -d | grep -i "FATAL EXCEPTION" > "$OUT/crash.txt" || true
adb logcat -d > "$OUT/logcat.txt" || true
PID=$(adb shell pidof "$PKG" | tr -d '\r' || true)
echo "pid: $PID" > "$OUT/pid.txt"
if [ -n "$PID" ]; then echo "app alive at end: YES" >> "$OUT/checks.txt"; else echo "app alive at end: NO" >> "$OUT/checks.txt"; fi
if [ -s "$OUT/crash.txt" ]; then echo "crash: YES" >> "$OUT/checks.txt"; else echo "crash: NO" >> "$OUT/checks.txt"; fi
echo "--- checks ---"
cat "$OUT/checks.txt" || true
echo "--- taps ---"
cat "$OUT/taps.txt" || true
exit 0
