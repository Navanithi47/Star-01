# ClutterX — End-to-End Test Plan & Release Readiness Checklist

## 1. Automated Unit Tests (`app/src/test/`)
Run with `gradle testDebugUnitTest` once Android SDK Platform 34 is configured:

- `FoundationTest` — base route and coroutine dispatcher provider checks.
- `FileSizeFormatterTest` — SI/binary byte formatting, zero/negative handling, duration formatting.
- `MediaModelsTest` — `MediaItem`, `DuplicateGroup`, `StorageBreakdown`, `CleanupSelection`, `ScanSummary`.
- `StorageBreakdownTest` — aggregation totals, rounding, empty state.
- `MediaCategoryClassifierTest` — conservative screenshot detection, large-video boundaries, timezone-safe old-media boundaries, blur/duplicate flags.
- `NavigationRoutesTest` — typed route building/parsing and bottom-bar visibility rules.
- `MediaPermissionResolverTest` — API 26–32, API 33, API 34+ granted/limited/denied/permanently denied states; verifies no unrelated permissions.
- `MediaRowMapperTest` — hidden/private folder filtering (`Android/data`, `Android/obb`, dot-folders) and missing metadata fallbacks.
- `ScanMediaUseCaseTest` — deduplication, disappearing rows, empty library, concurrent scan guard (`Mutex`), cancellation + retry, permission revocation, and query failures.
- `ExactDuplicateGrouperTest` — identical content with different names, equal-size different files, interrupted stream read recovery.
- `LaplacianSharpnessTest` — sharp checkerboard vs. flat blurred luminance scoring and safe `inSampleSize` calculation.
- `DeleteMediaUseCaseTest` — pre-delete URI validation, stale URI skipping, and partial failure reporting.

## 2. Manual Device / Emulator Test Matrix (Test on API 29 & API 34+)
- [ ] **Startup & Onboarding:** Fresh install shows Onboarding; tapping Allow/Not now persists completion.
- [ ] **Permissions:** Verify Granted, Limited ("Select photos and videos" on API 34+), Denied once, and Permanently Denied -> Open Settings -> return `ON_RESUME` refresh.
- [ ] **Library Sizes:** Test with 0 media items, ~20 items, and 2,000+ items (scroll remains smooth, cancel scan works cleanly).
- [ ] **Permission Revoked Mid-Scan:** Revoke storage permission in Settings while scanning -> shows explanatory error without crashing.
- [ ] **Stale Media:** Delete a file externally via Files app after scan, then run Cleanup Review -> item is reported under skipped stale rather than crashing.
- [ ] **Rotation & Dark Mode:** Rotate screen during selection on Duplicate Review / Large Videos -> selection survives; switch System/Light/Dark in Settings.
- [ ] **SAF Folder:** Grant a folder via Settings -> scan includes visible media -> Remove revokes persisted URI permission.
- [ ] **Accessibility:** Test with TalkBack and largest system font scale (`200%`); verify touch targets (`>= 48dp`) and readable contrast.

## 3. Signed Release Checklist (Do Not Commit Secrets)
- [ ] Install Android SDK Platform `34`, Build-Tools `34.0.0`, and Platform-Tools.
- [ ] Run `gradle testDebugUnitTest lint assembleRelease`.
- [ ] Generate release keystore outside the repo (`*.jks` / `*.keystore` are gitignored).
- [ ] Enable `isMinifyEnabled = true` and verify `proguard-rules.pro` on a physical device.
- [ ] Verify `AndroidManifest.xml` merged manifest contains zero unexpected permissions.
