# Paddla - Project plan and progress

Implementation plan for the Paddla Americano tournament app, with a record of what has been done and when, and a
change log of changes to this plan. Requirements are in [REQUIREMENTS.md](REQUIREMENTS.md), project rules in
[CLAUDE.md](CLAUDE.md).

**Keep this file up to date:** at the end of each step, update the status table, add the details under
"Progress log" and add an entry to the "Change log" for anything that changed in the plan.

## Working rules (from CLAUDE.md and agreed decisions)
- One feature branch per step, never commit directly to `main`.
- Tests are written together with the code and must pass before a change is committed.
- Test names: `<method> - should <what> - <when>`. Max line length 120. Small, single-responsibility classes.
- All data in memory, no file storage.
- Ask before introducing a third-party dependency. Pre-approved: AndroidX libraries and JUnit, and the
  `org.jlleitschuh.gradle.ktlint` Gradle plugin (ktlint). Anything else (mocking, assertion libraries, DI, ...)
  needs approval first.
- Commits use the repo-local git identity set for this project; pushing and pull requests are done by the user.

## Status overview
Last updated: 2026-12-26

| # | Step | Branch | Status | Date | Commit |
|---|------|--------|--------|------|--------|
| 0 | Requirements | `feature/requirements` | Done, merged (PR #1) | 2026-12-02 | `b74fbf5` |
| 1 | UI mockups | `feature/mockups` | Done, approved, merged (PR #2) | 2026-12-09 | `83db853` |
| 2 | Project scaffold | `feature/scaffold` | Done, merged (PR #3) | 2026-12-09 | `9024e6b` |
| 3 | Setup domain | `feature/setup-domain` | Done, merged | 2026-12-16 | `aabfdbe` |
| 4 | Setup screen | `feature/setup-screen` | Done, merged (PR #7) | 2026-12-16 | `bb0de4e` |
| 5 | Round generator and Round screen | `feature/round-generator` | Done, merged (PR #8) | 2026-12-23 | `05df287` |
| 6 | Scoring, standings and Leaderboard | `feature/scoring-standings` | Done, merged (PR #9) | 2026-12-25 | `7c40508` |
| 7 | Tournament flow and Final standings | `feature/tournament-flow` | Done, merged (PR #10) | 2026-12-25 | `0e2c5c2` |
| 8 | Landscape, localization, hardening | `feature/polish` | Done, merged | 2026-12-26 | `55d5460` |

All planned steps are done. Remaining items are listed under "Open items and notes".

## Plan
Each step ends with something that can be shown or tested. Plan approved 2026-12-09, revised 2026-12-16: each
domain step is followed immediately by its screen(s), so it can be tried out in the app.

### Step 1 - UI mockups
HTML sources in `docs/mockups/src/`, rendered to PNG in `docs/mockups/`.
Screens: Setup, Round (scoring), Leaderboard, Final standings. Portrait for all, landscape for Round and
Leaderboard, a Swedish Setup variant and a Setup validation error state.
**Verify:** user reviews and approves the images.

### Step 2 - Project scaffold
Gradle (Kotlin DSL) project, minSdk 37, Compose, placeholder screen, `values` and `values-sv` strings, ktlint,
one passing unit test.
**Verify:** `gradlew build ktlintCheck` is green; the app runs on an Android 17 emulator in English and Swedish,
portrait and landscape.

### Step 3 - Setup domain
Pure Kotlin: `Player`, `TournamentConfig` (points per match default 24, rounds default N-1, courts default N/4 with
override), `SetupValidator` (FR-1..5: non-empty unique names, at least 5 players, value ranges).
**Verify:** unit tests for valid and invalid names, 4/5/8/9 players, default calculations.

### Step 4 - Setup screen
Compose Setup screen from the approved mockups (portrait, Swedish variant, validation error state), wired to
`SetupValidator`. An AndroidX `SetupViewModel` holds the setup state so it survives rotation and language change
(NFR-4). Screens are switched by state in the `ViewModel` (no navigation library). Start leads to a placeholder
Round screen.
**Demo:** enter players, adjust courts, points and rounds, see validation, press Start.
**Verify:** unit tests for the `ViewModel`; Compose UI tests; manual check in both orientations and both languages,
including that input survives rotation.

### Step 5 - Round generator and Round screen
`RoundGenerator` produces matches (two teams of two per court) and the sitting-out list per round. Avoids repeated
partners, minimizes repeated opponents, spreads sit-outs evenly (FR-7, FR-8). Small classes: pairing history,
sit-out rotation, team assignment. Round screen with court cards and the sitting-out list, no score entry yet and
Next round not gated.
**Demo:** press Start and page through the generated rounds for 5 to 16 players.
**Verify:** unit tests over 5..16 players: everyone plays once per round, nobody sits out twice before everyone
has sat out once, no partner repeats for N-1 rounds when N is a multiple of 4; Compose UI tests; manual check.

### Step 6 - Scoring, standings and Leaderboard
`MatchResult` (one score entered, the other derived, bounds 0..total), per-player point accumulation, `Standings`
with ranking and tiebreakers: head-to-head, then points difference, then shared position (FR-10..12, 14, 15).
Score entry and correction on the Round screen, the Next round gate (FR-9), and the Leaderboard screen reachable
at any time (FR-13).
**Demo:** enter scores round by round and watch the live ranking.
**Verify:** unit tests incl. 2-way and 3-way ties and score correction before the next round; Compose UI tests
for entry, derived score and disabled Next round; manual playthrough.

### Step 7 - Tournament flow and Final standings
`Tournament` state machine (Setup -> InRound -> Finished) consolidating the state held by the earlier steps, Final
standings screen (FR-16) and a new-tournament action.
**Demo:** a complete tournament from start to finish.
**Verify:** unit tests for the transitions; test that state survives a configuration change; UI tests; manual
end-to-end runs with 5, 8 and 10 players.

### Step 8 - Landscape, localization, hardening
Landscape layouts per mockups, complete Swedish translations, process-kill behaviour documented, accessibility
pass, short manual test script in `docs/`.
**Verify:** full test suite and ktlint green; manual script run in both languages and orientations.

## Progress log

### 2026-12-02 - Step 0: Requirements
- Wrote [REQUIREMENTS.md](REQUIREMENTS.md): FR-1..16, NFR-1..5, out-of-scope list.
- Adjusted with the user: NFR-2 now covers portrait and landscape and English (default) plus Swedish; NFR-4 added
  (state survives configuration changes).
- Committed on `feature/requirements` (`b74fbf5`) with repo-local git identity. Merged by the user as PR #1
  (2026-12-09).

### 2026-12-09 - Step 1: UI mockups
- Eight PNGs in `docs/mockups/` (2x scale), HTML sources and `styles.css` in `docs/mockups/src/`:
  `setup-portrait`, `setup-portrait-sv`, `setup-portrait-error`, `round-portrait`, `round-landscape`,
  `leaderboard-portrait`, `leaderboard-landscape`, `final-portrait`.
- Rendered with headless Edge (already installed, nothing new added).
- User approved the mockups. Commit `83db853` on `feature/mockups`, merged by the user as PR #2.

### 2026-12-09 - Step 2: Project scaffold
- Gradle project with version catalog and wrapper 9.9.3: AGP 9.5.3, Kotlin 2.4.21, Compose BOM 2026.12.00,
  activity-compose 1.13.0, core-ktx 1.19.1, JUnit 4.13.2, ktlint plugin 15.0.0 (ktlint 1.8.0).
- Package `se.consid.paddla`. minSdk 37, targetSdk 37, compileSdk 37.1.
- Placeholder Compose screen with English and Swedish strings, per-app language config, `.editorconfig`
  (120 columns, Android Studio code style), `.gitattributes`, extended `.gitignore`.
- Unit test `StringResourcesTest`: English and Swedish string keys must match.
- Verified: `gradlew build ktlintCheck` successful; app runs on an Android 17 emulator (API 37.0) in English and
  Swedish, portrait and landscape.
- Commit `9024e6b` on `feature/scaffold`, branched from `main` at the time (before PR #2 was merged). Pushed by
  the user.

### 2026-12-16 - Step 3: Setup domain
- Package `se.consid.paddla.domain.setup`, pure Kotlin: `Player`, `SetupDefaults` (defaults and limits),
  `SetupInput`, `PlayerNameValidator`, `SetupValidator`, `SetupError`, `SetupResult`, `TournamentConfig`.
- Defaults: courts = players / 4 (rounded down), points per match 24, rounds = players - 1. Unset values in
  `SetupInput` mean "use the default". Errors carry data (index, name, missing count, limits) so the UI can show
  localized messages.
- 34 unit tests: valid and blank names, duplicates (case and whitespace), 3/4/5/8/9 players, defaults, overrides,
  range limits, sit-out counts.
- A test caught a defect: with no players the derived default rounds (-1) produced a spurious rounds error. Fixed by
  only range-checking rounds when the user entered a value.
- Verified: `gradlew build ktlintCheck` successful (35 unit tests in total, 0 failures). ktlint required the
  `TournamentConfig` signature on one line and a few function bodies reformatted.
- Commits `aabfdbe` and `20e8e49` on `feature/setup-domain`, branched from `main`. Merged into `main` by the user.

### 2026-12-16 - Step 4: Setup screen
- Compose Setup screen from the mockups: player list with add (Done key or button) and remove, courts, points and
  rounds steppers, inline messages (duplicate name, players missing, sit-outs per round), Start button enabled only
  when the setup is valid. English and Swedish strings (including a plural for the sit-out hint).
- State: `SetupUiState` (pure, holds input and derived values, uses the step 3 validator) and `SetupViewModel`
  (keeps it across rotation and language change). `AppViewModel` switches to a temporary `RoundPlaceholderScreen`
  (summary of the setup and a Back button, to be replaced in step 5). No navigation library.
- Status bar fix: green `AppHeader` behind the status bar with light icons (edge-to-edge).
- Added AndroidX dependencies (pre-approved): `lifecycle-viewmodel-compose` 2.11.1, Compose `ui-test-junit4` and
  `ui-test-manifest` (BOM), `androidx.test` runner 1.7.0 and ext-junit 1.3.0. `StringResourcesTest` now also compares
  plurals.
- Tests: 32 new unit tests (67 in total) and 7 Compose UI tests in `androidTest` (start gating, messages, remove,
  steppers, start and back, state survives activity recreation).
- Verified: `gradlew build ktlintCheck` and `connectedDebugAndroidTest` (7 of 7) successful; on the emulator in English
  and Swedish, portrait and landscape, duplicate-name error, start and back, rotation keeps state. No app crash in
  `logcat -b crash`. UI tests need a running emulator: `gradlew.bat connectedDebugAndroidTest` in the user's terminal.
- A first UI test run failed because the test did not scroll to a stepper before clicking; fixed in the test, not the
  app.
- Commit `bb0de4e` on `feature/setup-screen`, branched from `feature/plan-update` (the revised plan is not merged
  yet, so that branch is the base). Not pushed.

### 2026-12-16 - Plan revision
- User asked for the UI screen directly after each domain step. Revised plan approved: steps 4-8 as in the plan
  section above. Step 3 is merged into `main`. Step 4 (Setup screen) is next, waiting for the go-ahead.
- Also on `main`: the CI workflow file and the Gradle toolchain migration, both added by the user.

### 2026-12-23 - Step 5: Round generator and Round screen
- Package `se.consid.paddla.domain.round`: `Team`/`Match`/`Round`, `SitOutRotation`, `CircleSchedule`,
  `PairingCounts`, `ScheduleOptimizer`, `TournamentPlanner`.
- All rounds are planned at Start: sit-outs first, then simulated annealing over the whole schedule. Repeated
  partners count before repeated opponents. This replaced a first round-by-round generator, which left opponents
  uneven (some pairs met 4 times, others never).
- Round screen with court cards, sitting-out list and Next round (disabled on the last round). `RoundViewModel`
  keeps the rounds across rotation and language change. The placeholder screen is gone; Back to setup remains
  until step 7 and discards the generated rounds.
- Measured over 20 tournaments per player count (5..16, default courts and rounds): no partner was repeated.
  8 players meet every opponent exactly twice; otherwise pairs typically meet 0..3 or 1..3 times, at most 4.
- Planning takes about 0.8 s on the emulator (debug build, 8 to 32 players) and runs on the UI thread. Move it
  off the UI thread if it is noticeable on a phone.
- Verified: `gradlew build ktlintCheck` and the 10 UI tests successful; screen checked on the emulator in English
  portrait and Swedish landscape.

### 2026-12-25 - Step 6: Scoring, standings and Leaderboard
- Package `se.consid.paddla.domain.scoring`: `MatchResult`, `ScoredMatch`, `PlayerTotals`, `HeadToHead`, `Standings`.
- Head-to-head is matches won minus lost against the other players on the same points, counting only matches where
  they were on opposite teams. It is applied once to the whole tied group, then points difference, then shared
  position.
- Round screen: score boxes and a score dialog, Next round disabled until all scores are in. Scores live in
  `RoundUiState`, so earlier rounds cannot be edited. New Leaderboard screen.
- Navigation: bottom bar in portrait, side rail in landscape (`TournamentScaffold`). The "1 left" pill in the mockup
  was left out; the text under Next round says the same.
- Verified: `gradlew build ktlintCheck` and 15 UI tests successful; checked on the emulator in English portrait and
  Swedish landscape.
- Found on the emulator: the score dialog was lost on rotation. Fixed and covered by a UI test that rotates.

### 2026-12-25 - Step 7: Tournament flow and Final standings
- `se.consid.paddla.domain.tournament`: `Tournament` (Setup -> InRound -> Finished -> Setup) and
  `TournamentProgress` (moved from the UI layer). `TournamentViewModel` replaces `RoundViewModel`; `AppViewModel` now
  only holds the selected tab. The setup input stays in `SetupViewModel`.
- The last round has a Finish tournament button, so its scores can be corrected until it is pressed.
- Final standings screen with podium and table, and New tournament, which returns to Setup with the same players and
  settings. Players sharing a position are never split between podium and table.
- Back to setup is removed (FR-6).
- Verified: `gradlew build ktlintCheck` (126 unit tests) and 18 UI tests successful; end-to-end runs on the emulator
  with 5, 8 and 10 players, where the final points matched the matches played; final screen checked in English
  portrait and Swedish landscape.

### 2026-12-26 - Step 8: Landscape, localization, hardening
- Landscape: Round and Leaderboard in two columns as in the mockups; Final standings also in two columns (no mockup);
  a compact score dialog that stays above the keyboard.
- Swedish was already complete; added a test that both languages use the same format arguments.
- Accessibility: screen titles are headings, scores, leaderboard lines and steppers have spoken descriptions,
  decorative symbols are skipped, setup messages are announced, larger contrast on the silver and bronze steps, and
  two layout fixes for the largest font size.
- Launcher icon: an adaptive icon with a ball, with a monochrome variant.
- [docs/manual-test.md](docs/manual-test.md): manual test script, including the process death behaviour.
- Verified: `gradlew build ktlintCheck` (127 unit tests) and 21 UI tests successful; on the emulator: landscape
  screens, largest font size, launcher icon, and `am kill` (app reopens on an empty Setup screen).
- Not verified: TalkBack was not listened to. The manual script was not run in full.
- Commit on `feature/polish`, merged into `main` by the user as `55d5460` (same content as the branch).

### 2026-12-26 - Security hardening (review findings 1 and 2)
From [docs/exercises/EXCERCISE_2_2.md](docs/exercises/EXCERCISE_2_2.md), branch `feature/supply-chain-hardening`.
- CI actions are pinned to commit SHAs, the same commits the `v4` tags pointed to. `.github/dependabot.yml` proposes
  updates monthly, and CI now also runs on `dependabot/**` branches.
- `distributionSha256Sum` is set for the Gradle download, and `gradle/verification-metadata.xml` holds SHA-256
  checksums for libraries and plugins. The Windows `aapt2` entry was added by hand. Sources and javadoc JARs are
  trusted without a checksum.
- Verified: `build ktlintCheck assembleDebugAndroidTest` with the normal and an empty Gradle home (all tasks rerun);
  a wrong distribution checksum and a wrong artifact checksum both fail the build.
- Not verified: CI on GitHub, a Windows build, Android Studio sync, and `connectedDebugAndroidTest` with a device
  (it may need more checksums).

### 2026-12-26 - Setup limits and background planning (review issues 1 and 2)
From [docs/exercises/EXCERCISE_2_3.md](docs/exercises/EXCERCISE_2_3.md), branch `feature/setup-limits-and-planning`.
- At most 32 players and 15 characters per name. The name field stops at the limit, the 33rd player is refused, and
  long names are cut with "…" in the player list.
- Rounds are planned on `Dispatchers.Default` behind a dialog that cannot be dismissed.
- Added `kotlinx-coroutines-test` 1.9.0 for unit tests (approved by the user). Its checksums were already listed.
- Verified: `build ktlintCheck assembleDebugAndroidTest` with the normal and an empty Gradle home, and 21 UI tests.
  On the emulator at the largest font: 32 long names, the planning dialog, and rotation right after Start.
- Planning 32 players, 8 courts and 31 rounds takes about 0.7 s (1.0 s the first time; debug build, emulator).
- Not verified: a real phone. With long, wide names at the largest font, the court cards wrap names over several
  lines.

## Updating checksums
- **Dependency change:** run
  `bash gradlew --write-verification-metadata sha256 build ktlintCheck assembleDebugAndroidTest` and review the diff.
  It only adds entries, so remove old versions by hand. When AGP changes, also replace the Windows `aapt2` entry.
  Dependencies already in the local Gradle cache are recorded as cached; use an empty `GRADLE_USER_HOME` to download
  them again.
- **Gradle upgrade:** `bash gradlew wrapper --gradle-version <version> --gradle-distribution-sha256-sum <checksum>`.

## Open items and notes
- **No way to abandon a tournament** before the last round, other than closing the app. Not in the requirements.
- **Setup in landscape** is the portrait layout, scrolling.
- **Planning** has not been timed on a phone.
- **Duplicate player names** are treated as the same name ignoring case and surrounding whitespace (as in the
  error mockup). Implemented in step 3; confirmed by the user.
- **Setup value ranges (step 3, confirmed by the user 2026-12-16):** courts 1..players/4, points per match 1..99, rounds 1..99. At most 32 players and
  15 characters per name (confirmed by the user 2026-12-26). Courts
  cannot exceed what the players fill, so surplus players always sit out rather than courts going unused.
- **Running Gradle:** in WSL: `bash gradlew build ktlintCheck` (`gradlew` is not executable in git).
- **Environment:** Android SDK in `~/Android/Sdk` (platform 37.1), SDK path in the git-ignored `local.properties`.
  UI tests use the Windows emulator AVD `Medium_Phone_API_37.0`: build with `assembleDebug assembleDebugAndroidTest`,
  then install and run with the Windows `adb.exe` (`am instrument`).
- **Branches:** `main` contains all steps, 0 to 8. New branches start from `main`.
- **Still to verify (step 8):** listen through the app with TalkBack and run [docs/manual-test.md](docs/manual-test.md)
  in full, in both languages and orientations.

## Change log
Changes to this plan and to project decisions, newest first.

| Date | Change | Reason |
|------|--------|--------|
| 2026-12-26 | Added limits of 32 players and 15 characters per name; planning moved off the UI thread; added `kotlinx-coroutines-test`. | Code review issues 1 and 2. |
| 2026-12-26 | Pinned CI actions to commit SHAs, added Dependabot for them, and added checksum verification of Gradle and dependencies. | Security review findings 1 and 2. |
| 2026-12-26 | Step 8: two-column Final standings and compact landscape score dialog; darker silver and bronze steps than the mockup. | Usability in landscape; contrast. |
| 2026-12-25 | Step 7: added a Finish tournament button; New tournament keeps the players and settings. | FR-12 needs the last round to stay correctable; the same group often plays again. |
| 2026-12-25 | Step 6: chose the head-to-head definition; added a navigation rail in landscape. | FR-15 did not define head-to-head; the landscape mockups had no navigation. |
| 2026-12-23 | Step 5: all rounds are planned at Start instead of one at a time; FR-9 and FR-12 reworded to "shown". | User request, to reduce uneven opponents. |
| 2026-12-23 | Gradle builds and unit tests now run in WSL; UI tests run on the Windows emulator from WSL. | Android SDK installed in WSL. |
| 2026-12-16 | Step 4: added a temporary placeholder Round screen with a Back button, and `AppViewModel` for screen switching. | Gives Start somewhere to go and lets the setup be edited again while the real Round screen does not exist; the Back button goes away when step 7 enforces FR-6. |
| 2026-12-16 | Plan revised from 10 to 8 steps: each domain step now includes its screen(s). Old steps 4-6 (domain only) and 7-9 (screens) merged into new steps 4-7; old step 10 became step 8. State is built up per step instead of in one state step; screens switch by `ViewModel` state, no navigation library. | User request, so every step can be tested in the app. |
| 2026-12-16 | Step 3: chose value ranges (courts 1..players/4, points 1..99, rounds 1..99) and name comparison ignoring case and whitespace. | The requirements left ranges open; confirmed by the user the same day. |
| 2026-12-15 | Created `PLAN.md` with plan, progress log and this change log. | User request. |
| 2026-12-09 | Step 2: `compileSdk` set to 37.1 (user installed platform 37.1); minSdk and targetSdk stay 37. | Compose 1.13.1 requires compileSdk 37.1 or later. |
| 2026-12-09 | Step 2: added `.editorconfig`, `.gitattributes`, `locales_config.xml` and a string-key parity test beyond the original scope. | Needed for ktlint rules, consistent line endings, per-app language support and a meaningful first test. |
| 2026-12-09 | Step 2: Gradle and emulator are run via the user's terminal instead of the assistant's restricted shell. | Java loopback socket failure in the restricted shell. |
| 2026-12-09 | Step 1: added a Setup validation error mockup (`setup-portrait-error`). | The plan listed validation messages on the Setup screen but no mockup showed them. |
| 2026-12-09 | Mockups approved as committed; landscape navigation rail left open. | User approval. |
| 2026-12-09 | Plan approved: 10 steps, PNG mockups in the repo, landscape for Round and Leaderboard only, AndroidX and JUnit pre-approved as dependencies. | User decisions. |
| 2026-12-09 | ktlint to be applied through the `org.jlleitschuh.gradle.ktlint` plugin. | User approved this third-party plugin. |
| 2026-12-02 | Requirements: NFR-2 changed to portrait and landscape, English (default) and Swedish; NFR-4 added (state survives configuration changes), old NFR-4 became NFR-5. | User request. |
| 2026-12-02 | Requirements created with Android 17 (API 37) as minimum platform. | User request. |
