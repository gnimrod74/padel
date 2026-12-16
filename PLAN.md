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
Last updated: 2026-12-16

| # | Step | Branch | Status | Date | Commit |
|---|------|--------|--------|------|--------|
| 0 | Requirements | `feature/requirements` | Done, merged (PR #1) | 2026-12-02 | `b74fbf5` |
| 1 | UI mockups | `feature/mockups` | Done, approved, merged (PR #2) | 2026-12-09 | `83db853` |
| 2 | Project scaffold | `feature/scaffold` | Done, merged (PR #3) | 2026-12-09 | `9024e6b` |
| 3 | Setup domain | `feature/setup-domain` | Done, not yet pushed | 2026-12-16 | `aabfdbe` |
| 4 | Round generator | `feature/round-generator` | Not started | | |
| 5 | Scoring and standings | `feature/scoring-standings` | Not started | | |
| 6 | Tournament state | `feature/tournament-state` | Not started | | |
| 7 | Setup screen | `feature/setup-screen` | Not started | | |
| 8 | Round and scoring screen | `feature/round-screen` | Not started | | |
| 9 | Leaderboard and final standings | `feature/leaderboard` | Not started | | |
| 10 | Landscape, localization, hardening | `feature/polish` | Not started | | |

Next up: step 4 (waiting for the user's go-ahead).

## Plan
Each step ends with something that can be shown or tested. Plan approved 2026-12-09.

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

### Step 4 - Round generator
`RoundGenerator` produces matches (two teams of two per court) and the sitting-out list per round. Avoids repeated
partners, minimizes repeated opponents, spreads sit-outs evenly (FR-7, FR-8). Small classes: pairing history,
sit-out rotation, team assignment.
**Verify:** unit tests over 5..16 players: everyone plays once per round, nobody sits out twice before everyone
has sat out once, no partner repeats for N-1 rounds when N is a multiple of 4. Sample schedule printout to eyeball.

### Step 5 - Scoring and standings
`MatchResult` (one score entered, the other derived, bounds 0..total), per-player point accumulation, `Standings`
with ranking and tiebreakers: head-to-head, then points difference, then shared position (FR-10..12, 14, 15).
**Verify:** unit tests incl. 2-way and 3-way ties and score correction before the next round.

### Step 6 - Tournament state
`Tournament` state machine (Setup -> InRound -> Finished), gate for the next round (FR-9), in-memory holder exposed
through an AndroidX `ViewModel` so state survives rotation and language change (NFR-3, NFR-4).
**Verify:** unit tests for transitions and the gate; test that state survives a configuration change.

### Step 7 - Setup screen
Compose UI from the approved mockup, wired to the setup domain and state holder.
**Demo:** enter players, adjust options, see validation, press Start.
**Verify:** Compose UI tests; manual check in both orientations and both languages.

### Step 8 - Round and scoring screen
Court cards, score entry, sit-out list, Next round, score correction.
**Demo:** play a full tournament by hand, round by round.
**Verify:** Compose UI tests; manual playthrough.

### Step 9 - Leaderboard and final standings
Live leaderboard reachable from the round screen, final standings after the last round (FR-13, FR-16).
**Demo:** a complete tournament start to finish.
**Verify:** UI tests; manual end-to-end runs with 5, 8 and 10 players.

### Step 10 - Landscape, localization, hardening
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
- Commit `aabfdbe` on `feature/setup-domain`, branched from `main`. Not pushed.

## Open items and notes
- **Landscape navigation:** the landscape mockups have no Round/Leaderboard navigation. A navigation rail is
  suggested; decide in step 10 (or earlier when step 8 or 9 needs it).
- **Status bar contrast:** the clock and icons are white on the light background. Fix in step 7.
- **Launcher icon:** none yet. Add in step 10.
- **Duplicate player names** are treated as the same name ignoring case and surrounding whitespace (as in the
  error mockup). Implemented in step 3; confirmed by the user.
- **Setup value ranges (step 3, confirmed by the user 2026-12-16):** courts 1..players/4, points per match 1..99, rounds 1..99. Courts
  cannot exceed what the players fill, so surplus players always sit out rather than courts going unused.
- **Running Gradle:** it does not work in the restricted shell used by the assistant (Java `Selector.open()` fails
  with "Unable to establish loopback connection"), so Gradle and the emulator are run in the user's terminal.
  Command: `$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'; .\gradlew.bat build ktlintCheck`.
- **Environment:** Android SDK in `C:\Android\Sdk` (platforms 37.0 and 37.1), emulator AVD
  `Medium_Phone_API_37.0`, SDK path in the git-ignored `local.properties`.
- **Branches:** `main` contains requirements (PR #1), mockups (PR #2), the scaffold (PR #3) and this file (PR #4).
  Step branches start from `main`.

## Change log
Changes to this plan and to project decisions, newest first.

| Date | Change | Reason |
|------|--------|--------|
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
