# Code review of Paddla

All main source files were read. Nothing was built or run, and no code was changed.

The code is in good shape: files are small, the domain layer is separate from the UI, and nothing was found that should
crash in normal use. Paths below are relative to `app/src/main/kotlin/se/consid/paddla/`.

## 1. Functions doing more than one thing

### High
- `domain/round/ScheduleOptimizer.kt:25-50` `optimize`: setup, cooling, picking a swap, accept or reject, tracking the
  best.

### Medium
- `domain/round/TournamentPlanner.kt:16-29` `plan`: shuffling, running attempts, picking the best, mapping to `Round`s.
- `ui/round/RoundScreen.kt:22-64` `RoundScreen`: dialog state, the dialog, the header, orientation layout.
- `ui/round/ScoreDialog.kt:29-58` `ScoreDialog`: parsing, range validation, two dialog layouts.
- `domain/setup/SetupValidator.kt:5-20` `validate`: applying defaults, validating, building the config.

### Low
- `ui/final/FinalStandingsScreen.kt:36-78`: computing the podium and two full layouts.
- `domain/round/PairingCounts.kt:31-37` `change`: updates the table and returns the score delta.
- `domain/tournament/TournamentProgress.kt:36-44` `standings`: builds scored matches and ranks them.
- `ui/leaderboard/StandingsTable.kt:33-62`, `:81-102`: leader rule, semantics and column width inside layout code.
- `ui/setup/PlayersCard.kt:100-110` `PlayersMessages`: three unrelated messages.

## 2. Unclear naming

### UI
- `ui/AppViewModel.kt:12,16` `AppViewModel`, `select`: only holds the selected tab. Suggest `TabViewModel`,
  `selectTab`.
- `ui/AppRoot.kt:38,53` `Setup`, `InRound` composables: same names as the `Tournament` states. Suggest `SetupRoute`,
  `RunningTournament`.
- `ui/round/*`, `ui/leaderboard/LeaderboardScreen.kt:30` `state: TournamentProgress`: called `progress` elsewhere.
  Suggest `progress`.
- `ui/leaderboard/LeaderboardScreen.kt:75` `progress()`: returns a subtitle, and clashes with the type. Suggest
  `progressSubtitle`.
- `ui/round/RoundActions.kt:45` `hint`: vague. Suggest `remainingScoresHint`.
- `ui/round/RoundScreen.kt:31` `editedCourt`: 0 means none, a magic value. Suggest nullable, or a named constant.
- `ui/round/CourtCard.kt:81` `Team.label`: vague, and `RoundScreen` uses it too. Suggest `displayName`, in its own
  file.
- `ui/setup/SetupUiState.kt:20,22,77` `draft`, `duplicateDraft`, `input()`: unclear. Suggest `nameDraft`,
  `rejectedName`, `toSetupInput`.
- `ui/final/PodiumCard.kt:35,56`, `ui/final/FinalStandingsScreen.kt:86` `steps`, `Pod`, `Others`: vague, and `steps`
  is also a constant. Suggest `PODIUM_STEPS`, `PodiumStep`, `RemainingStandings`.
- `ui/PaddlaTheme.kt:11-14` `Text`, `Line`, `Tint`, `Muted`: `Text` clashes with the Compose function. Suggest
  `TextColor`, `OutlineColor` etc.

### Domain
- `domain/round/PairingCounts.kt:20,31` `count`, `change`, `sign`: don't say what is added or removed. Suggest
  `updateMatch`, `updatePair`, `delta`.
- `domain/round/PairingCounts.kt:14-16` `partnerScore`, `opponentScore`: read like match scores, but are penalties.
  Suggest `partnerRepeatPenalty` etc.
- `domain/round/SitOutRotation.kt:11` `previous`, `count`: vague. Suggest `previousRounds`, `sitOutCount`.
- `domain/scoring/HeadToHead.kt:12` `balance`: unclear measure. Suggest `netWinsAgainst`.
- `domain/scoring/PlayerTotals.kt:6` `difference`: difference of what? Suggest `pointDifference`.
- `domain/setup/SetupDefaults.kt:4` `SetupDefaults`: also holds limits and calculations, and `defaultCourts` only
  repeats `maxCourts`. Suggest `SetupRules`.

## 3. Error handling for external calls

**The app has no external calls:** no network, files, database or other services, so nothing is missing in the usual
sense. The nearest risks are internal:

- **Planning** (`ui/TournamentViewModel.kt:21-25`): the one heavy operation runs on the UI thread, with no loading state
  and no handling if it fails.
- **Silently ignored input** (`domain/tournament/TournamentProgress.kt:50`, `domain/tournament/Tournament.kt:13-21`):
  an invalid score or transition does nothing. This is documented, but it would hide bugs.
- **Unshown validation errors** (`ui/setup/SetupUiState.kt:47-48`): `SetupResult.Invalid.errors` is thrown away, so an
  error the UI doesn't recompute itself only shows as a disabled Start button.
- **Implicit guarantee** (`ui/final/PodiumCard.kt:57`): `steps[standing.position - 1]` is safe only because of how
  `Podium.of` filters.

## 4. Code that is hard to follow

- `domain/round/ScheduleOptimizer.kt:8-10`, `domain/round/TournamentPlanner.kt:8-9`: the weight, temperatures, attempt
  count and iteration count have no rationale.
- `domain/round/ScheduleOptimizer.kt:42`: the acceptance formula is only explained in general terms in the class
  comment.
- `domain/round/ScheduleOptimizer.kt:44` and `:77`: swaps are accepted on a weighted cost (partners × 4), but the best
  schedule is chosen partners-first. Nothing says why these differ.
- `domain/round/PairingCounts.kt:36`: `2 * old * sign + 1` is the change in a square, which the reader has to derive.
- `domain/scoring/Standings.kt:16-29`: nested grouping plus a mutable `position` updated inside `mapIndexed`.
- `ui/final/Podium.kt:15-20`: the `runningReduce` chain.
- `ui/final/PodiumCard.kt:44-45`: index reordering to put the winner in the middle.
- `ui/round/ScoreDialog.kt:32-42`: `score?.let(onSave) ?: Unit` and composables stored in variables.
- `ui/leaderboard/StandingsTable.kt:97`: `12.sp.toDp() * 4` uses unexplained numbers.

## The 5 most serious problems

1. **Planning blocks the UI thread** (`ui/TournamentViewModel.kt:23`). `PLAN.md` records about 0.8 s on the emulator
   for 8 to 32 players, and it hasn't been tried on a phone. Move it to a background dispatcher, show progress and block
   a second tap on Start.
2. **No limit on player count or name length, and the round limit can be bypassed**
   (`domain/setup/SetupValidator.kt:9,15`, `ui/setup/SetupUiState.kt:31-32`). With more than 100 players, the default
   number of rounds exceeds the maximum of 99. Very large lists also make problem 1 worse. A long name can probably push
   the remove button off screen (`ui/setup/PlayersCard.kt:56`).
3. **Setup rules exist in two places** (`ui/setup/SetupUiState.kt:28-44` and `domain/setup/SetupValidator.kt`).
   Defaults and limits can drift apart, as the round limit already has. Let the domain layer resolve settings and report
   errors.
4. **Finish and New tournament act on a single tap** (`ui/round/RoundActions.kt:27`,
   `ui/final/FinalStandingsScreen.kt:59,72`). A mistap on Finish locks the last round's scores, and one on New
   tournament erases the results for good. This falls outside the four categories, but ranks above the remaining style
   issues.
5. **The optimizer is hard to change safely** (`domain/round/ScheduleOptimizer.kt:25-50`). It has a long loop, two
   different measures of "better" and unexplained constants. Split out the move and acceptance steps, and document the
   values.

Problems 1 and 2 should be fixed now. Problems 3 to 5 are worth doing but aren't urgent.
