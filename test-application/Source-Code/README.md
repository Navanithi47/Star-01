# ClutterX

**Less Clutter. More Space.**

ClutterX is an offline-first, privacy-first native Android storage-cleanup app built with **Kotlin**, **Gradle**, and **Jetpack Compose (Material 3)**. It helps users find exact duplicate photos, likely blurry images, screenshots, large videos, and older media, review candidates safely, and delete only what they explicitly approve.

---

## Features

- **Version-Aware Permission Onboarding:** Requests only photo and video permissions (`READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`, `READ_MEDIA_VISUAL_USER_SELECTED` on Android 14+; `READ_EXTERNAL_STORAGE` scoped with `maxSdkVersion="32"` on Android 8.0–12L). Handles granted, limited, denied, and permanently denied states with a System Settings shortcut.
- **Chunked On-Device MediaStore Scanner:** Queries visible images and videos off the main thread in 200-row pages (`Bundle` pagination on API 30+, chunked cursors on API 26–29), supports cancellation (`CancellationSignal`), and excludes hidden dot-folders and private app directories (`Android/data`, `Android/obb`).
- **Exact Duplicate Detection:** Size pre-filter followed by streaming SHA-256 hashing (`8 KB` buffer via `ContentResolver.openInputStream`). Recommends a "keep" copy based on resolution and date without ever auto-selecting or auto-deleting. Prevents selecting every copy in a group.
- **Blurry Photo Candidate Detection:** Memory-bounded on-device Laplacian variance sharpness heuristic on downscaled `RGB_565` bitmaps (`<= 256px` edge). Results are presented strictly as *possible blurry candidates*.
- **Screenshot Identification:** Conservative multi-signal detection using folder path, bucket name, filename prefix, and image format.
- **Large Videos & Old Media Filters:** Configurable thresholds (`100 MB` / `250 MB` / `500 MB` for videos; `6 months` / `1 year` / `2 years` for old media using `dateModifiedEpochSeconds`, excluding unknown/future timestamps).
- **Optional User-Selected Folders (SAF):** `ACTION_OPEN_DOCUMENT_TREE` picker in Settings with persisted URI permissions and one-tap removal/revocation.
- **Safe Deletion & Cleanup Review:** Validates every selected URI before deletion, uses `MediaStore.createDeleteRequest` on Android 11+ for system confirmation and `DocumentsContract.deleteDocument` for SAF files, re-queries media after deletion, and reports deleted, skipped (stale), and failed items separately.
- **Material 3 Light & Dark Themes:** System, Light, and Dark theme switcher with responsive layouts (`<600dp` compact vs `>=600dp` expanded).

---

## Architecture (MVVM + Repository)

```text
Compose UI (ui/screens/, ui/components/, ui/theme/)
    -> ViewModels (ScanViewModel, CleanupViewModel, SettingsViewModel)
        -> Use Cases (ScanMediaUseCase, DeleteMediaUseCase)
            -> Domain Models & Classifiers (domain/model/, domain/classification/)
                -> Repository Interfaces (MediaRepository, PreferencesRepository)
                    <- Data & Media (MediaStoreRepository, SharedPreferencesRepository,
                                     MediaStoreScanner, SafFolderScanner,
                                     ExactDuplicateDetector, BlurCandidateDetector,
                                     AndroidMediaDeleter)
```

Android framework types (`Uri`, `Context`, `Cursor`, `Bitmap`) are kept out of `domain/` and UI state.

---

## Android Limitations & Privacy Guarantees

- **On-device only:** No network calls, no analytics SDKs, no ads, no accounts, and no media uploads.
- **System confirmation preserved:** ClutterX never deletes files silently or in the background and never bypasses Android's `MediaStore.createDeleteRequest` confirmation dialog.
- **Scoped storage respected:** ClutterX cannot inspect or delete another app's private data (`Android/data`, `Android/obb`) or automatically scan third-party chat folders. Users can optionally grant access to a specific folder via Android's Storage Access Framework.
- **Scope of storage totals:** Totals shown on Home reflect media ClutterX can currently access under granted permissions—not necessarily the device's full used/free storage.

---

## Build, Run & Test

See [VERSION_DECISIONS.md](VERSION_DECISIONS.md) for SDK/JDK prerequisites and how to rename `com.example.clutterx`.

```powershell
# From test-application/Source-Code/
# Ensure JAVA_HOME points to JDK 17 or 21 and ANDROID_HOME (or local.properties) is set:
gradle testDebugUnitTest
gradle assembleDebug
gradle lint
```

---

## Known Limitations (Current Environment)

- Full Gradle compilation and unit-test execution require installing the Android SDK (Platform `34`, Build-Tools `34.0.0`) and setting `ANDROID_HOME` or `local.properties` on this machine.
- On-device UI instrumentation tests and physical/emulator verification have not yet been executed in this environment.

---

## Roadmap

- Add instrumented Compose UI tests (`androidTest`) for onboarding, duplicate selection guard, and cleanup review.
- Add optional perceptual hashing (dHash/pHash) for near-duplicate photos behind a user toggle.
- Configure release signing and ProGuard/R8 shrinking rules for Play Store distribution.
