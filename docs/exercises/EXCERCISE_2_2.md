# Security review of the project

No source files were changed. There are no critical, high or medium issues. The app requests no network or storage
permissions, and no logging, WebView, database or file writes were found in its code. The items below are
low-severity hardening points.

Paths starting with `ui/` or `domain/` are relative to `app/src/main/kotlin/se/consid/paddla/`.

## Low

**1. CI actions are pinned to tags, not commits**
`.github/workflows/push-feature-branch.yml:21, 24, 30, 40`
- A tag such as `@v4` can be moved, so a compromised action would run in the build. The token is read-only
  (`contents: read`), which limits the damage.
- **Fix:** pin each action to a full commit SHA.

**2. Downloaded build tools and libraries aren't checked against known checksums**
`gradle/wrapper/gradle-wrapper.properties:3`, `gradle/` (no `verification-metadata.xml`)
- There is no `distributionSha256Sum` for the Gradle download and no dependency verification, so a tampered artifact
  would go unnoticed.
- **Fix:** add both.

**3. A JDK can be downloaded automatically during the build**
`settings.gradle.kts:15`, `gradle/gradle-daemon-jvm.properties:11-12`
- The build asks for Oracle JDK 26 and can fetch it through the third-party foojay service. CI installs Temurin 21
  (`push-feature-branch.yml:27`), so it probably downloads a second JDK on each uncached run. The CI logs were not
  checked to confirm this.
- **Fix:** use the same JDK vendor and version locally and in CI.

**4. No limit on name length or number of players**
`ui/setup/PlayersCard.kt:80-82`, `domain/setup/SetupValidator.kt:22-25`
- A very long pasted name can probably push the remove button off the row (`PlayersCard.kt:56`, the name has no
  `weight`). This comes from reading the code, not from running it.
- An extreme number of players could freeze the app, because planning runs on the UI thread
  (`ui/TournamentViewModel.kt:23`).
- This only affects the person typing.
- **Fix:** cap both in the validator and give the name `Modifier.weight(1f)`.

**5. Invisible characters get past name validation**
`domain/setup/PlayerNameValidator.kt:7-12`, `domain/setup/Player.kt:5`
- A name made of only zero-width spaces isn't treated as blank. "Anna" and "Anna" plus a zero-width character count
  as different players, as can two Unicode encodings of "Åsa". This could confuse the standings, but it can't inject
  anything.
- **Fix:** strip control and format characters and normalize to NFC before comparing.

## Informational
- **Round limit bypass:** `SetupValidator.kt:9, 15` checks only a rounds value the user has set. With more than 100
  players, the default (players − 1) exceeds the maximum of 99.
- **No code shrinking:** `app/build.gradle.kts` has no release build type with R8 enabled. This matters little for an
  app with no secrets.

## Checked and fine
- **Secrets:** a pattern search of the current files and git history found none.
- **Manifest:** `allowBackup="false"` is set, and only the launcher activity is the app's own and exported. In the
  existing merged release manifest, the one other exported component is a library receiver protected by the `DUMP`
  permission.
- **Injection:** names are only displayed as text and are never used as format strings or commands.
- **Scores:** range checks exist in both the UI and the domain layer.

## Not checked
Dependency versions were not checked against vulnerability databases.

## Suggested priority
If only a few things are fixed, start with 1, 2 and 4.
