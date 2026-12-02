# Paddla
Android app to keep track of scoring and who's competing with/against who in a Padel tournament of *Americano*.  

# Tech stack
- Kotlin
- Android
- [Gradle](https://gradle.org) for building and testing, using Kotlin DSL
- [Jetpack Compose](https://developer.android.com/develop/ui/compose/documentation) for Native UI
- [ktlint](https://ktlint.github.io/ktlint/latest/) for code formatting/linting
- 
# Code conventions
- Follow [Kotlin in Android](https://developer.android.com/kotlin/style-guide) style guide
- Max line length is 120 characters
- Test cases should be named `<method> - should <what> - <when>`, example: `getPlayers - should return empty list - when there are no player entries`
  
# Architecture
- Keep classes small and compact, one class - one responsibility
- Tests should be written at the same time as the code it tests
- All data kept in memory, no file storage

# Rules
- Always ask before introducing a 3pp
- Never commit code directly to `main`, use feature branches
- Tests must be passing before a change can be committed
