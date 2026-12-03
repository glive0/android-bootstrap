# OpalLive Android Bootstrap

Greenfield Android application foundation for **OpalLive**, following the approved five-module acyclic architecture and Royal Amethyst UX baseline.

## Prerequisites
- **JDK:** 17 (e.g., Microsoft OpenJDK 17 LTS)
- **Gradle Wrapper:** 9.7.0 (`./gradlew` / `.\gradlew.bat`)
- **Android SDK:** `platforms;android-37.1` (`compileSdk` API 37.1, `targetSdk` 36, `minSdk` 26)

Set `sdk.dir` in `local.properties` (git-ignored) or set `ANDROID_HOME`.

## Module Structure
- `:app` — Application entry (`OpalApplication`), Hilt root, adaptive shell, navigation host, feature screens
- `:core:designsystem` — Royal Amethyst tokens, bundled Inter typography, reusable Compose components (no Hilt)
- `:core:navigation` — Pure Kotlin `@Serializable` route contracts
- `:core:telemetry` — Local bounded diagnostics, sensitive-data redaction, reporter abstractions
- `:core:model` — Pure Kotlin domain and error models

## Local Verification Commands
```powershell
.\gradlew.bat :app:assembleDebug :app:assembleRelease
```
