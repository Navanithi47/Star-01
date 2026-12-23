# ClutterX — Tooling & Version Decisions

This document records the environment audit and version choices made when scaffolding the native Android (Kotlin + Jetpack Compose) project inside `test-application/Source-Code/`.

## Workspace Note

- Existing template files (`IMPLEMENTATION_PLAN.md`, `PROMPT.md`, `setup/`, `Source-Code/README.md`, etc.) were preserved without modification.
- `Source-Code/` previously contained only a Flutter placeholder `README.md`; no Android or Flutter source code existed.

## Environment Audit (2026-12-23)

| Tool | Observed Status |
|---|---|
| Git | Installed (`C:\Program Files\Git\cmd\git.exe`) |
| Python | Installed (`Python 3.14.2`) |
| `JAVA_HOME` | `C:\Program Files (x86)\Java\jdk-1.8` (Java 8 — too old for AGP 8+) |
| JDK 21 (JBR) | Installed at `C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2024.2.1\jbr` (`21.0.3`) |
| Android Studio | `C:\Program Files\Android\Android Studio` present, but `jbr\bin\java.exe` is missing |
| Android SDK / `adb` | Missing (`ANDROID_HOME` and `ANDROID_SDK_ROOT` unset; `%LOCALAPPDATA%\Android\Sdk` not found) |
| Cached Gradle Wrapper | `gradle-8.7-bin` (plus `8.4`, `8.2`, `8.0.2`, `5.4.1`) in `~/.gradle/wrapper/dists` |
| Cached AGP | `8.3.0` and `8.2.2` in `~/.gradle/caches` |

## Version Decisions

| Component | Version | Why |
|---|---|---|
| App Name | `ClutterX` | Product name (*Less Clutter. More Space.*) |
| Package / `applicationId` | `com.example.clutterx` | Placeholder defined once in `app/build.gradle.kts` (`appPackageId`) for easy renaming |
| Gradle | `8.7` | Already cached locally; fully compatible with AGP `8.3.0` |
| Android Gradle Plugin | `8.3.0` | Already cached locally; stable release supporting API 34 |
| Kotlin | `1.9.24` | Stable release paired with AGP `8.3.0` |
| Compose Compiler Extension | `1.5.14` | Official compatibility match for Kotlin `1.9.24` |
| Compose BOM | `2024.06.00` | Stable Material 3 Compose bundle compatible with Kotlin `1.9.24` |
| Navigation Compose | `2.7.7` | Stable Compose navigation library compatible with Compose BOM `2024.06.00` |
| Lifecycle / ViewModel Compose | `2.8.2` | Standard MVVM lifecycle and state support |
| Kotlin Coroutines | `1.8.1` | On-device asynchronous scanning and background analysis |
| JVM Target | `17` | Required baseline for AGP `8.3.0`; compiles cleanly on JDK 17 or JDK 21 |
| `minSdk` | `26` (Android 8.0) | Covers broad device range with `java.time` and adaptive icons while keeping scoped-storage handling manageable |
| `compileSdk` / `targetSdk` | `34` (Android 14) | Native ceiling for AGP `8.3.0`; includes `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`, and `READ_MEDIA_VISUAL_USER_SELECTED` |

## Changing the Package Name Later

1. Update `val appPackageId = "com.example.clutterx"` in `app/build.gradle.kts` (controls both `namespace` and `applicationId`).
2. Rename the source folders under `app/src/main/java/` and `app/src/test/java/` to match the new package.
3. Update `package` declarations and imports in Kotlin files (in Android Studio / IntelliJ, use **Refactor -> Rename**).
4. Keep `android:name=".MainActivity"` relative in `AndroidManifest.xml` so it tracks `namespace` automatically.

## Local Build Prerequisites

Before running Gradle Android builds on this machine:

1. Install the Android SDK (Platform 34, Build-Tools `34.0.0`, and Platform-Tools) via Android Studio SDK Manager or `sdkmanager`.
2. Set `ANDROID_HOME` (or create an untracked `local.properties` containing `sdk.dir=C:\\path\\to\\Android\\Sdk`).
3. Set `JAVA_HOME` for the build shell to JDK 17 or 21, e.g.:
   ```powershell
   $env:JAVA_HOME = "C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2024.2.1\jbr"
   ```
4. Never commit `local.properties`, keystores, APKs, or AABs (already ignored in `.gitignore`).
