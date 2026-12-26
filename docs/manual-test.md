# Paddla - manual test script

About 15 minutes. Run it once in English and once in Swedish (Android settings > Apps > Paddla > Language), and
rotate the device where a step says **rotate**.

## Setup
1. Start the app. The player list is empty and Start tournament is disabled.
2. Add four players. A message says one more is needed.
3. Add an existing name in another case. It is refused with a message.
4. Add players up to nine. Courts is 2, points 24, rounds 8, and one player sits out each round.
5. Change points per match and rounds with the steppers. Set rounds to 3. **Rotate**: nothing is lost.
6. Type a name longer than 15 characters: the field stops at 15.
7. Add players up to 32. A message says that is the maximum and Add is disabled, also with the keyboard's Done key.
   With the largest font size, long names are cut with "…" and every remove button stays visible.
8. Remove players down to nine, then press Start tournament. "Planning rounds…" is shown until the first round
   appears; it cannot be dismissed with Back or by tapping outside it.

## Round
1. Each court shows two teams; one player is listed as sitting out. Next round is disabled.
2. Tap a score. Only 0 to the points per match can be saved; the other team gets the rest.
3. With the dialog open, **rotate**: it stays open with what you typed. Save and Cancel are visible in both
   orientations with the keyboard up.
4. Tap the other team's score and correct it.
5. In landscape, courts are on the left; sitting out and Next round are on the right.
6. Enter the remaining score and press Next round.

## Leaderboard
1. Open Leaderboard with a round half scored. The header says the round is in progress.
2. Points are the sum of each player's matches. Tied players share a position.
3. **Rotate**: in landscape the ranking is in two columns. The system Back gesture returns to Round.

## Finish
1. Play to the last round. The button reads Finish tournament and needs all scores.
2. Final standings show a podium and a table. **Rotate**: all players can be reached.
3. Press New tournament. Setup has the same players and settings.

## Process death (expected behaviour)
Paddla keeps everything in memory (NFR-3). Rotation, language change and switching to another app keep the
tournament, but it is **lost** when the app process ends: when you swipe the app away from Recents, force stop it,
restart the device, or when Android reclaims memory while Paddla is in the background. The app then opens on an empty
Setup screen. There is no warning and no way to recover the tournament.

To check: start a tournament, go to the home screen, run `adb shell am kill se.consid.paddla`, then open Paddla
again. It should open on an empty Setup screen without crashing.

## Accessibility
With TalkBack on: screen titles are headings; scores are read with their team; a leaderboard line is read as
position, name, points and difference; buttons with symbols (remove, plus, minus) are read by their purpose.
With the largest font size, every button and player can still be reached by scrolling.
