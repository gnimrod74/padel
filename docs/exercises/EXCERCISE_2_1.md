# Review of the project against CLAUDE.md

No source files were changed. The project mostly follows CLAUDE.md. `gradlew build ktlintCheck` passes and all 127
unit tests pass. The UI tests in `androidTest`, which need an emulator, were not run.

## Breaches

**1. Commits made directly to `main`** (rule: "Never commit code directly to `main`")
- `bb01eea` "Update PLAN.md: step 8 merged" was committed straight onto `main` and pushed. The reflog shows it as a
  plain `commit:`. It only touches `PLAN.md`, so it breaks the rule only if you count docs as code.
- `9ff8fe8` "Migrated to gradle toolchain" changes build configuration, and it is on `main` with no PR.
- **Fix:** turn on branch protection for `main` so it requires a PR and a passing check.
  `.github/workflows/push-feature-branch.yml` only runs on `feature/**`, so add a `pull_request` trigger.

**2. Test names that don't start with a method** (`<method> - should <what> - <when>`)
- UI tests: most names in `RoundScreenTest.kt` and `SetupScreenTest.kt`, such as `start button - …`,
  `duplicate name - …` and `final standings - …`.
- Unit tests: `StringResourcesTest.kt` (`strings - …`), `TournamentTest.kt` (`transitions - …`) and
  `SetupViewModelTest.kt:42` (three methods in one name).
- **Fix:** name the function under test, e.g. `addPlayer - should show an error - when the name exists in another
  case`. UI tests often have no single method, so you could instead add an exception for them to CLAUDE.md.

**3. One class, one responsibility**
- **Setup rules live in two places.** `SetupUiState.kt:29-37` and `:55` work out defaults, missing players, sit-outs
  and duplicates, which `SetupValidator.kt:7-25` and `TournamentConfig` also do. The UI never shows the validator's
  errors. It only checks whether the result is valid. **Fix:** let one domain class resolve the settings and report
  errors, and have `SetupUiState` only hold input and display that result. This is the one to fix first.
- **`TournamentPlanner.kt:31-38`** builds fake `Round`s with no matches just to feed `SitOutRotation`. **Fix:** have
  `SitOutRotation.select` take the previous sit-out lists.
- **`ScheduleOptimizer.kt:79-80`** repeats the ordering in `ScoredSchedule.compareTo` (`:15-16`). **Fix:** move
  `ScoredSchedule` to its own file and give it an `isWorseThan(partnerScore, opponentScore)` method, which still
  creates no objects in the loop.
- **Smaller, more a matter of taste:**
  - `TournamentProgress.kt:36-44` both tracks progress and assembles scored matches. That assembly could move into its
    own class.
  - `RoundScreen.kt:30-48` manages the score dialog as well as the layout. That could become a `ScoreEditor`
    composable.

**4. Tests written alongside the code**
- The domain and ViewModels are well covered, though `TournamentProgress` is tested only indirectly.
- Two pieces of display logic have thin coverage: `progress()` in `LeaderboardScreen.kt` (only the "after round" case
  is asserted) and `signed()` in `StandingsTable.kt` (no unit test).
- **Fix:** add `TournamentProgressTest`, and move both functions somewhere they can be unit tested.

## Minor
- **Line length:** `strings.xml:60` (both languages) and `ic_launcher_monochrome.xml:8` exceed 120 characters. ktlint
  only checks Kotlin. **Fix:** wrap them, or say in CLAUDE.md that the limit is for Kotlin.
- **Constant naming:** the Android style guide wants `UPPER_SNAKE_CASE`, but `PaddlaTheme.kt:8-17`,
  `StandingsTable.kt:27` (`LeaderBackground`) and `PodiumCard.kt:35` (`steps`) don't use it. PascalCase colors are
  normal in Compose, so only `steps` is worth renaming.
- **Shadowed name:** `PaddlaTheme.kt:11` names a color `Text`, the same as the Compose function. `TextColor` would be
  clearer.
- **Undeclared dependency:** the three ViewModels import `kotlinx.coroutines`, which arrives only transitively.
  Declaring it in `libs.versions.toml` would make it explicit, after approval under the third-party rule.

## Compliant
- The stack matches: Kotlin, Gradle Kotlin DSL, Compose and ktlint.
- All data is kept in memory, with no file storage.
- Classes and files are small. The longest source file is 120 lines.

## Outside CLAUDE.md
`TournamentViewModel.start()` plans all rounds on the UI thread. `PLAN.md` puts that at about 0.8 s on the emulator,
so consider moving it to a background dispatcher.
