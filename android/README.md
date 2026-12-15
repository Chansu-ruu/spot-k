# Spot-K Android foundation

This folder is the Android/Kotlin implementation track. Phase 1 deliberately keeps
the learning rules in pure Kotlin so they can be verified without Android APIs.

## Modules

- `core/model`: immutable domain values and learning session state.
- `core/application`: use cases, ports, session planning, and review scheduling.
- `test-fixtures`: deterministic in-memory adapters used by tests.
- `app`: Android application module. It owns the Compose navigation shell, Hilt
  composition root, and replaceable demo adapters used before Room arrives.
- `tests`: dependency-free Kotlin test runner for the current foundation.

## Run Phase 1 tests

Run `android/scripts/run-phase1-tests.ps1` from PowerShell. The script uses the
Kotlin compiler bundled with Android Studio and creates only `android/build/`,
which is ignored by Git.

## Verify the Android shell

Run `android/scripts/verify-phase1.ps1` from PowerShell. It runs the pure Kotlin
domain tests, then builds the Compose/Hilt app, executes Android lint, and checks
that Android imports have not leaked into the core layers. The Gradle wrapper is
included, and the command is safe to run with `--offline` after Android Studio has
downloaded the listed dependencies. If `local.properties` is absent, the script
creates an ignored file pointing at the Android SDK installed by Android Studio.
