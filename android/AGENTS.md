# Android (`android/`)

Offline-first Jetpack Compose app powered by PowerSync Kotlin SDK (SQLite).

## Commands

- Check: `./gradlew :android:app:ktlintCheck :android:modules:ping:ktlintCheck :android:app:testDebugUnitTest :android:modules:ping:testDebugUnitTest :android:app:assembleDebug --quiet`
- Format: `./gradlew :android:app:ktlintFormat :android:modules:ping:ktlintFormat`

## Rules & Gotchas

- One Gradle library module per capability under `android/modules/<name>/`.
- Only `*Module.kt` is `public`; everything else in a capability module must be `internal` (enforced by `AndroidModuleBoundaryTest` via Konsist).
- Reads always come from local PowerSync SQLite (`watch()` returning `Flow`). Writes go to local SQLite first and upload via `uploadData()`.
- AGP 9 has built-in Kotlin — do not apply `kotlin-android`.
- Emulator defaults to `10.0.2.2` for host services (`SERVER_URL` / `POWERSYNC_URL` are configurable).
