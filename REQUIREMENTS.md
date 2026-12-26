# Paddla - Requirements

Android app for running a padel tournament in the *Americano* format: tracking scores and who plays
with/against whom.

## 1. Tournament setup
- **FR-1** The user enters player names before the tournament starts. Names must be non-empty, unique and
  at most 15 characters.
- **FR-2** The tournament requires at least 5 players and allows at most 32. When the player count is not a multiple of 4, the surplus
  players sit out each round, rotating fairly so sit-outs are spread evenly.
- **FR-3** The number of courts defaults to the number of players ÷ 4 (rounded down) and can be overridden by the user.
- **FR-4** The user configures the total points per match (default 24). Each match always totals this number.
- **FR-5** The user configures the number of rounds. The default is N-1 for N players.
- **FR-6** The player list cannot be edited once the tournament has started.

## 2. Round generation
- **FR-7** Each round assigns players to courts as two teams of two.
- **FR-8** Pairings avoid repeating the same partner and minimize repeated opponents across rounds.
- **FR-9** All rounds are planned when the tournament starts, to balance partners and opponents (FR-8). The next round
  is only shown once all scores of the current round are entered.

## 3. Scoring
- **FR-10** For each match the user enters one team's score; the other team's score is calculated as
  (total points - entered score). Entered scores must be within 0..total.
- **FR-11** Every player receives the points scored by their team in each match.
- **FR-12** Scores of the current round can be corrected until the next round is shown.

## 4. Standings
- **FR-13** A live leaderboard is available at any time during the tournament.
- **FR-14** Players are ranked by total individual points, descending.
- **FR-15** Ties are broken by (a) head-to-head result, then (b) points difference. Players still tied share
  the same position.
- **FR-16** After the final round the final standings are shown.

## 5. Non-functional
- **NFR-1** Platform: Android, minimum Android 17 (API level 37).
- **NFR-2** Supports both portrait and landscape orientation, and multiple languages: English (default) and Swedish (localized UI strings).
- **NFR-3** All data is kept in memory; no file storage. A tournament is lost if the app process is killed.
- **NFR-4** The tournament state survives configuration changes (screen rotation, language change). It is lost
  only if the app process is killed.
- **NFR-5** Native UI with Jetpack Compose; Kotlin; Gradle (Kotlin DSL); ktlint for formatting.

## 6. Out of scope (v1)
- Multiple simultaneous tournaments
- History of past tournaments
- Sharing or export
- Accounts and networking
- Mexicano or other formats
