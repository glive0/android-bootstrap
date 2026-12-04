# OpalLive Android Bootstrap — Handover & Acceptance Checklist (OB-502 / AN-51)

## 1. Architecture & Module Summary
- **5-Module Acyclic Graph:** `:app`, `:core:model`, `:core:navigation`, `:core:designsystem`, `:core:telemetry`, enforced by `verifyModuleBoundaries` (`config/module-boundary-policy.toml`).
- **Zero Prohibited Dependencies:** Zero RootEncoder, CameraX/`camera2`, RTMP/SRT/WHIP, or `CAMERA`/`RECORD_AUDIO`/`INTERNET` permissions.

## 2. Epic & Story Traceability
| Epic | Story | Jira | Scope Delivered |
|---|---|---|---|
| `EP-1` (`AN-1`) | `OB-101`–`OB-104` | `AN-6`–`AN-9` | 5-module Gradle 9.7.0 / AGP 9.3.1 / Kotlin 2.4.21 foundation, supply-chain locks + SHA-256 verification, core models/lifecycle, bounded diagnostics & redaction |
| `EP-2` (`AN-2`) | `OB-201`–`OB-203` | `AN-10`–`AN-12` | Light & Dark (`DEC-10` Approved) Royal Amethyst tokens, bundled `Inter` typography, 10 reusable Material 3 components |
| `EP-3` (`AN-3`) | `OB-301` | `AN-13` | `@Serializable` `OpalRoute`, `OpalAppShell` (`currentWindowAdaptiveInfoV2()`), `DEC-19` Option A secondary nav |
| `EP-4` (`AN-5`) | `OB-401`–`OB-402` | `AN-14`–`AN-15` | Canonical `EventScreen` (Case 1, Case 2, 4 fixtures, `DEC-09` Snackbars, Debug switcher) + `Library`, `Profile`, `Notifications`, `Chat` placeholders |
| `EP-5` (`AN-4`) | `OB-501`–`OB-502` | `AN-16`–`AN-17` | 60-case Light/Dark/fontScale matrix, UI Automator `2.4.1`, `instrumentation.yml`, R8 `release`/`releaseSmoke`, Kover `0.9.11` XML, `release-validation.yml` |

## 3. Product Owner Decision Register Alignment (`DEC-01`–`DEC-20`)
- `DEC-01`–`DEC-02`: Studio & streaming excluded.
- `DEC-03`–`DEC-04`, `DEC-10`: `IMPLEMENTATION_GUIDE.md` canonical; Light & Dark Royal Amethyst both approved (`DEC-10` Approved 2026-12-04).
- `DEC-05`–`DEC-09`: Deterministic local fixtures, Compact/Medium/Expanded breakpoints, `Inter` typography, greenfield repo, neutral `DEC-09` Snackbar.
- `DEC-11`–`DEC-20`: `IMPLEMENTATION_GUIDE.md` + Penpot Page `10` canonical; `DEC-16` empty `28x28 dp` logo slot; `DEC-17` branch/PR policy; `DEC-18` `OB-202` variants; `DEC-19` Option A secondary nav; `DEC-20` 4 Jira fixtures + `Q3 Town Hall` placeholder.

## 4. Verification Commands
```bash
./gradlew --dependency-verification=strict ktlintCheck lintDebug verifyModuleBoundaries :buildSrc:test testDebugUnitTest :app:assembleDebug
./gradlew --dependency-verification=strict :app:assembleRelease :app:assembleReleaseSmoke :app:koverXmlReport
./gradlew --dependency-verification=strict :core:designsystem:connectedDebugAndroidTest :app:connectedDebugAndroidTest
```
