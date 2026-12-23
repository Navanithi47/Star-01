# Changelog

All notable commit-by-commit progressions for this project are documented in this file (most recent first).

---

## [d716396] - 2026-12-23 21:21:25 IST

- **Progression**: `18ee169` --> `56bb310` --> `d716396`
- **Old Commit Hash**: `18ee169` (changelog commit: `56bb310`)
- **New Commit Hash**: `d716396`
- **Timestamp (IST)**: `2026-12-23 21:21:25 IST`
- **Commit Message**: `chore(agents): register commit-progression-changelog-builder skill at root`

### Progression Summary
Registered commit-progression-changelog-builder in .agents/skills.json at the workspace root.
Allows Antigravity sessions started anywhere in the repository to discover the skill without duplicating files.

### Keylogger Report
Newest log is 2026-12-23__15-37-41.log in test-application/setup/keylogger/Windows/logs/.
Did not inspect or fabricate contents beyond file presence for this config commit.

---

## [18ee169] - 2026-12-23 14:18:30 IST

- **Progression**: `c59eb48` --> `c19a9e1` --> `18ee169`
- **Old Commit Hash**: `c59eb48` (changelog commit: `c19a9e1`)
- **New Commit Hash**: `18ee169`
- **Timestamp (IST)**: `2026-12-23 14:18:30 IST`
- **Commit Message**: `feat(backend): add cleanup history persistence and device storage provider`

### Progression Summary
Added CleanupRecord, DeviceStorageInfo, CleanupHistoryRepository, and SharedPrefsCleanupHistoryRepository with JSON persistence.
Added DeviceStorageProvider using Android StatFs to read overall device storage capacity and free space.
Wired cleanup history recording into AppContainer, CleanupViewModel, and ClutterXApp.
Added CleanupRecordTest covering DeviceStorageInfo and CleanupRecord formatting.

### Keylogger Report
Newest log remains 2026-12-22__23-01-19.log (3.0 KB, modified 2026-12-22 23:21:39).
It records the prior evening's OpenCode troubleshooting session, not today's 2026-12-23 work.
No new keylogger session log exists for this commit.

---

## [c59eb48] - 2026-12-23 13:55:32 IST

- **Progression**: `4566cc0` --> `dc13df9` --> `c59eb48`
- **Old Commit Hash**: `4566cc0` (changelog commit: `dc13df9`)
- **New Commit Hash**: `c59eb48`
- **Timestamp (IST)**: `2026-12-23 13:55:32 IST`
- **Commit Message**: `docs(project): add complete README and release test checklist`

### Progression Summary
Updated test-application/Source-Code/README.md with ClutterX architecture, features, Android scoped-storage limitations, privacy guarantees, and build/test commands.
Added TEST_AND_RELEASE_CHECKLIST.md covering all 12 unit test suites, manual API 29/34+ verification matrix, accessibility checks, and signed release steps.
Completed full ClutterX frontend and backend integration without inventing sample data or bypassing Android permissions.

### Keylogger Report
Newest log remains 2026-12-22__23-01-19.log (3.0 KB, modified 2026-12-22 23:21:39).
It records the prior evening's OpenCode troubleshooting session, not today's 2026-12-23 work.
No new keylogger session log exists for this commit.

---

## [4566cc0] - 2026-12-23 13:50:55 IST

- **Progression**: `5e311f4` --> `c8ca360` --> `4566cc0`
- **Old Commit Hash**: `5e311f4` (changelog commit: `c8ca360`)
- **New Commit Hash**: `4566cc0`
- **Timestamp (IST)**: `2026-12-23 13:50:55 IST`
- **Commit Message**: `feat(ui): complete review screens, thumbnails, cleanup workflow, and settings`

### Progression Summary
Added memory-bounded on-device MediaThumbnail loader with 16 MB LRU cache.
Added CleanupViewModel and SettingsViewModel wired through ClutterXApp with System/Light/Dark theme switching.
Connected DuplicateReviewScreen, CategoryDetailsScreen (blurry/screenshots/old media), LargeVideosScreen, CleanupReviewScreen, and SettingsScreen (with SAF folder picker).
Added CleanupReview route, updated DashboardUiState to mark all 5 categories live, and updated NavigationRoutesTest.

### Keylogger Report
Newest log remains 2026-12-22__23-01-19.log (3.0 KB, modified 2026-12-22 23:21:39).
It records the prior evening's OpenCode troubleshooting session, not today's 2026-12-23 work.
No new keylogger session log exists for this commit.

---

## [5e311f4] - 2026-12-23 13:48:43 IST

- **Progression**: `2006fa4` --> `efa5bef` --> `5e311f4`
- **Old Commit Hash**: `2006fa4` (changelog commit: `efa5bef`)
- **New Commit Hash**: `5e311f4`
- **Timestamp (IST)**: `2026-12-23 13:48:43 IST`
- **Commit Message**: `feat(data,media): add preferences, SAF folder scanner, and safe deletion workflow`

### Progression Summary
Added SharedPreferencesRepository and ThemePreference for offline-first storage of thresholds, theme, onboarding, and SAF tree URIs.
Added SafFolderScanner to scan only user-granted ACTION_OPEN_DOCUMENT_TREE folders via DocumentsContract.
Added DeleteMediaUseCase, AndroidMediaDeleter (MediaStore.createDeleteRequest on API 30+ and DocumentsContract.deleteDocument for SAF), and DeleteMediaUseCaseTest.
Wired preferences, SAF scanning, duplicate/blur detectors, and deletion into AppContainer and MediaStoreRepository.

### Keylogger Report
Newest log remains 2026-12-22__23-01-19.log (3.0 KB, modified 2026-12-22 23:21:39).
It records the prior evening's OpenCode troubleshooting session, not today's 2026-12-23 work.
No new keylogger session log exists for this commit.

---

## [2006fa4] - 2026-12-23 13:46:40 IST

- **Progression**: `309479e` --> `6a6d082` --> `2006fa4`
- **Old Commit Hash**: `309479e` (changelog commit: `6a6d082`)
- **New Commit Hash**: `2006fa4`
- **Timestamp (IST)**: `2026-12-23 13:46:40 IST`
- **Commit Message**: `feat(detectors): add exact duplicate, blur, screenshot, video, and old media detectors`

### Progression Summary
Added ExactDuplicateGrouper (size pre-filter + streaming SHA-256) and BlurCandidateDetector (downscaled Laplacian variance heuristic) off the main thread.
Refined MediaCategoryClassifier with conservative multi-signal screenshot detection, configurable large-video thresholds (100/250/500 MB), and timezone-safe old-media age filters (6m/1y/2y).
Wired duplicate and blur analysis phases into MediaStoreRepository with live ScanProgress updates and post-delete cache revalidation.
Added unit tests in ExactDuplicateGrouperTest, LaplacianSharpnessTest, and MediaCategoryClassifierTest.

### Keylogger Report
Newest log remains 2026-12-22__23-01-19.log (3.0 KB, modified 2026-12-22 23:21:39).
It records the prior evening's OpenCode troubleshooting session, not today's 2026-12-23 work.
No new keylogger session log exists for this commit.

---

## [309479e] - 2026-12-23 13:45:07 IST

- **Progression**: `7ec4297` --> `5dbfcdc` --> `309479e`
- **Old Commit Hash**: `7ec4297` (changelog commit: `5dbfcdc`)
- **New Commit Hash**: `309479e`
- **Timestamp (IST)**: `2026-12-23 13:45:07 IST`
- **Commit Message**: `feat(domain): add ScanMediaUseCase with concurrency guard and tests`

### Progression Summary
Added ScanMediaUseCase and ScanAggregator to coordinate MediaStore scans off the main thread.
Prevented duplicate simultaneous scans via Mutex and wired cancelActiveScan() for safe cancellation and retry.
Handled empty libraries, mid-scan SecurityException permission changes, query failures, and disappearing rows.
Added ScanMediaUseCaseTest covering aggregation, deduplication, concurrency guard, cancellation, and failure recovery.

### Keylogger Report
Newest log remains 2026-12-22__23-01-19.log (3.0 KB, modified 2026-12-22 23:21:39).
It records the prior evening's OpenCode troubleshooting session, not today's 2026-12-23 Prompt 8 work.
No new keylogger session log exists for this commit.

---

## [7ec4297] - 2026-12-23 10:39:41 IST

- **Progression**: `5dcb304` --> `9c1eb52` --> `7ec4297`
- **Old Commit Hash**: `5dcb304` (changelog commit: `9c1eb52`)
- **New Commit Hash**: `7ec4297`
- **Timestamp (IST)**: `2026-12-23 10:39:41 IST`
- **Commit Message**: `feat(media): add chunked MediaStore scanner and repository`

### Progression Summary
Added ScanProgress and observeScanProgress() to the MediaRepository interface.
Added MediaRowMapper to validate rows, handle missing metadata, and exclude hidden/private directories (Android/data, Android/obb, dot-folders).
Added MediaStoreScanner with API 30+ Bundle pagination, chunked API 26-29 iteration, CancellationSignal wired to coroutine Job, and graceful error handling.
Added MediaStoreRepository running scans off the main thread on dispatchers.io with unit tests in MediaRowMapperTest.

### Keylogger Report
Newest log remains 2026-12-22__23-01-19.log (3.0 KB, modified 2026-12-22 23:21:39).
It records the prior evening's OpenCode troubleshooting session, not today's 2026-12-23 Prompt 7 work.
No new keylogger session log exists for this commit.

---

## [5dcb304] - 2026-12-23 10:36:38 IST

- **Progression**: `b14b7f4` --> `9bdf454` --> `5dcb304`
- **Old Commit Hash**: `b14b7f4` (changelog commit: `9bdf454`)
- **New Commit Hash**: `5dcb304`
- **Timestamp (IST)**: `2026-12-23 10:36:38 IST`
- **Commit Message**: `feat(permissions): implement version-aware media permission onboarding`

### Progression Summary
Declared only photo/video permissions in AndroidManifest.xml (READ_EXTERNAL_STORAGE maxSdk=32, READ_MEDIA_IMAGES, READ_MEDIA_VIDEO, READ_MEDIA_VISUAL_USER_SELECTED).
Added pure Kotlin MediaPermissionResolver and AndroidMediaPermissions with ON_RESUME refresh and App Settings intent.
Updated OnboardingScreen to explain why media access is needed and handle NOT_REQUESTED, GRANTED, LIMITED, DENIED, and PERMANENTLY_DENIED states.
Added MediaPermissionResolverTest and MANUAL_TEST_CHECKLIST.md covering Android 8-14+ states.

### Keylogger Report
Newest log remains 2026-12-22__23-01-19.log (3.0 KB, modified 2026-12-22 23:21:39).
It records the prior evening's OpenCode troubleshooting session, not today's 2026-12-23 Prompt 6 work.
No new keylogger session log exists for this commit.

---

## [b14b7f4] - 2026-12-23 10:30:30 IST

- **Progression**: `afe6d97` --> `ee6ed5a` --> `b14b7f4`
- **Old Commit Hash**: `afe6d97` (changelog commit: `ee6ed5a`)
- **New Commit Hash**: `b14b7f4`
- **Timestamp (IST)**: `2026-12-23 10:30:30 IST`
- **Commit Message**: `feat(nav): add 8-screen typed navigation and bottom bar shell`

### Progression Summary
Added typed routes for Onboarding, Home, Scan Results, Category Details, Duplicate Review, Large Videos, Settings, and About & Privacy.
Added bottom NavigationBar exclusively for main destinations (Home, Results, Settings) with state-preserving tab switching.
Added shared ScreenContentState/ClutterXStateShell supporting Loading, Empty, Error, and Ready states across all 8 screens.
Used clearly labelled placeholder states with zero fake device data, replaced HomePlaceholderScreen, and added NavigationRoutesTest.

### Keylogger Report
Newest log remains 2026-12-22__23-01-19.log (3.0 KB, modified 2026-12-22 23:21:39).
It records the prior evening's OpenCode troubleshooting session, not today's 2026-12-23 Prompt 5 work.
No new keylogger session log exists for this commit.

---

## [afe6d97] - 2026-12-23 10:26:54 IST

- **Progression**: `98596d6` --> `faaf912` --> `afe6d97`
- **Old Commit Hash**: `98596d6` (changelog commit: `faaf912`)
- **New Commit Hash**: `afe6d97`
- **Timestamp (IST)**: `2026-12-23 10:26:54 IST`
- **Commit Message**: `feat(ui): add Material 3 design system and reusable components`

### Progression Summary
Extended ClutterX Material 3 theme with Spacing, Shape, and light/dark semantic colors (warning, success, error containers).
Added reusable UI components: top bar, primary/secondary/destructive buttons, storage progress bar, category tile, empty state, permission card, loading view, and confirmation dialog.
Added ClutterXScreenContainer for responsive horizontal padding and readable max width across phone and tablet screens.
Updated HomePlaceholderScreen to use the new design system with zero fake data and zero extra dependencies.

### Keylogger Report
Newest log remains 2026-12-22__23-01-19.log (3.0 KB, modified 2026-12-22 23:21:39).
It records the prior evening's OpenCode troubleshooting session, not today's 2026-12-23 Prompt 4 work.
No new keylogger session log exists for this commit.

---

## [98596d6] - 2026-12-23 10:24:15 IST

- **Progression**: `46cfb5c` --> `65e58a1` --> `98596d6`
- **Old Commit Hash**: `46cfb5c` (changelog commit: `65e58a1`)
- **New Commit Hash**: `98596d6`
- **Timestamp (IST)**: `2026-12-23 10:24:15 IST`
- **Commit Message**: `feat(domain): add MVVM boundaries, core models, classifier, and unit tests`

### Progression Summary
Defined pure Kotlin domain models: MediaCategory, MediaItem, DuplicateGroup, StorageBreakdown, ScanSummary, and CleanupSelection.
Added FileSizeFormatter (SI/binary bytes and durations), ClassificationThresholds, and MediaCategoryClassifier.
Defined MediaRepository and PreferencesRepository interfaces with zero fake scan data in production code.
Added unit tests covering formatting, model helpers, and category classification rules.

### Keylogger Report
Newest log remains 2026-12-22__23-01-19.log (3.0 KB, modified 2026-12-22 23:21:39).
It records the prior evening's OpenCode troubleshooting session, not today's 2026-12-23 Prompt 3 work.
No new keylogger session log exists for this commit.

---

## [46cfb5c] - 2026-12-23 10:22:50 IST

- **Progression**: `d5beb09` --> `f7ef914` --> `46cfb5c`
- **Old Commit Hash**: `d5beb09` (changelog commit: `f7ef914`)
- **New Commit Hash**: `46cfb5c`
- **Timestamp (IST)**: `2026-12-23 10:22:50 IST`
- **Commit Message**: `feat(foundation): add package structure, theme, and Compose root`

### Progression Summary
Added ClutterX package structure: data, domain, media, permissions, navigation, ui, and util (di intentionally omitted).
Split Material 3 light/dark theme into Color.kt, Type.kt, and Theme.kt and added ClutterXApp root with NavHost and HomePlaceholderScreen.
Added DispatcherProvider for testable coroutines, updated MainActivity and strings.xml, and added FoundationTest.
Gradle 8.7 resolved AGP 8.3.0 and Kotlin 1.9.24 with zero script errors; full build is blocked only by missing Android SDK (ANDROID_HOME/local.properties).

### Keylogger Report
Newest log remains 2026-12-22__23-01-19.log (3.0 KB, modified 2026-12-22 23:21:39).
It records the prior evening's OpenCode troubleshooting session, not today's 2026-12-23 Prompt 2 work.
No new keylogger session log exists for this commit.

---

## [d5beb09] - 2026-12-23 10:18:46 IST

- **Progression**: `7a3197c` --> `e80090b` --> `d5beb09`
- **Old Commit Hash**: `7a3197c` (changelog commit: `e80090b`)
- **New Commit Hash**: `d5beb09`
- **Timestamp (IST)**: `2026-12-23 10:18:46 IST`
- **Commit Message**: `feat(android): scaffold ClutterX Kotlin Compose project`

### Progression Summary
Scaffolded the native Android (Kotlin + Jetpack Compose) ClutterX project under test-application/Source-Code/.
Configured Gradle 8.7, AGP 8.3.0, Kotlin 1.9.24, Compose BOM 2024.06.00, minSdk 26, and targetSdk 34 in libs.versions.toml.
Added MainActivity, Material 3 light/dark theme, manifest, resources, SmokeTest, and VERSION_DECISIONS.md while preserving all existing files.
Offline Gradle check resolved AGP 8.3.0 but needs network/SDK setup to fetch Kotlin 1.9.24 and Android SDK Platform 34.

### Keylogger Report
Newest log is 2026-12-22__23-01-19.log (3.0 KB, modified 2026-12-22 23:21:39).
It records the prior evening's OpenCode VS Code/PowerShell troubleshooting session, not today's 2026-12-23 Prompt 1 work.
No new keylogger session log exists yet for this commit.

---

## [7a3197c] - 2026-12-22 22:54:12 IST

- **Progression**: `ed046bb` --> `c513841` --> `7a3197c`
- **Old Commit Hash**: `ed046bb` (changelog commit: `c513841`)
- **New Commit Hash**: `7a3197c`
- **Timestamp (IST)**: `2026-12-22 22:54:12 IST`
- **Commit Message**: `chore(setup): add agent skill and keylogger tooling`

### Progression Summary
Added the setup/ agent configuration (AGENTS.md, COMMIT_COMMAND.md, README.md).
Committed the commit-progression-changelog-builder skill and update_changelog.py script.
Added the Windows keylogger source and helper scripts while ignoring binaries and .log files.

### Keylogger Report
Checked newest keylog 2026-12-22__22-22-43.log in test-application/setup/keylogger/Windows/logs/.
The log file is still 0 bytes (empty), so no keystroke activity was recorded for this session.
Committed changes complete the third staged group of setup and tooling files.

---

## [ed046bb] - 2026-12-22 22:53:31 IST

- **Progression**: `d294180` --> `9ec6dac` --> `ed046bb`
- **Old Commit Hash**: `d294180` (changelog commit: `9ec6dac`)
- **New Commit Hash**: `ed046bb`
- **Timestamp (IST)**: `2026-12-22 22:53:31 IST`
- **Commit Message**: `docs(plan): add project folders and implementation plan`

### Progression Summary
Added project directory placeholders (apk, assets, screenshots, Source-Code).
Committed IMPLEMENTATION_PLAN.md outlining the implementation details.
Established the folder structure expected by the template repository.

### Keylogger Report
Checked newest keylog 2026-12-22__22-22-43.log in test-application/setup/keylogger/Windows/logs/.
The log file is still 0 bytes (empty), so no keystroke activity was recorded for this session.
Committed changes reflect the second staged group of project folders and plan docs.

---

## [d294180] - 2026-12-22 22:53:17 IST

- **Progression**: `0138824` --> `d294180`
- **Old Commit Hash**: `0138824`
- **New Commit Hash**: `d294180`
- **Timestamp (IST)**: `2026-12-22 22:53:17 IST`
- **Commit Message**: `chore(docs): add core config and documentation files`

### Progression Summary
Added core project config and documentation under test-application/.
Committed .gitignore, README.md, CHANGELOG.md, PROMPT.md, and opencode.json.
Prepared the repository for the remaining project folders and setup tooling.

### Keylogger Report
Checked newest keylog 2026-12-22__22-22-43.log in test-application/setup/keylogger/Windows/logs/.
The log file is currently 0 bytes (empty), so no keystroke activity was recorded for this session.
Committed changes reflect the first staged group of core config and docs.

---

## [a2b4a70] - 2026-12-10 23:51:22 IST

- **Progression**: `a46535e` --> `57bde24` --> `a2b4a70`
- **Old Commit Hash**: `a46535e`
- **New Commit Hash**: `a2b4a70`
- **Timestamp (IST)**: `2026-12-10 23:51:22 IST`
- **Commit Message**: `chore(template): single-copy agent layout and 5-step build prompt`

### Progression Summary
Removed the duplicate root .agents/, keylogger/ and .opencode/commands copies so setup/ is the single home for the agent.
Added a root opencode.json that registers the nested skill, loads setup/AGENTS.md and defines /commit from setup/COMMIT_COMMAND.md.
Renamed the app folder SRC/ to Source-Code/ and rewrote PROMPT.md as a five-step build plan with commit checkpoints, screenshots, APK and AAB output.
Deleted the 53.63 MB apk/app-release.apk artifact and repointed setup docs, SKILL.md and update_changelog.py to setup/ paths.

### Keylogger Report
setup/keylogger/Windows/logs/2026-12-10__22-20-26.log (6.8 KB) covers this session in VS Code on application-02.
It records the OpenCode chat asking which files matter, the request to stop duplicating the agent, and the SRC to Source-Code rename.
It also shows edits to PROMPT.md, README.md and COMMIT_COMMAND.md, plus typing /commit.
A newer log, 2026-12-10__23-00-00.log, is empty, and no root keylogger/ logs exist because that folder was removed.

---

## [a46535e] - 2026-12-10 22:34:40 IST

- **Progression**: `None (Initial Commit)` --> `a46535e`
- **Old Commit Hash**: `None (Initial Commit)`
- **New Commit Hash**: `a46535e`
- **Timestamp (IST)**: `2026-12-10 22:34:40 IST`
- **Commit Message**: `first commit on the opencode`

### Progression Summary
Added the commit-progression-changelog-builder skill and the /commit slash command.
Documented the mandatory two-commit changelog workflow in AGENTS.md and PROMPT.md.
Promoted the keylogger to keylogger/ with logs/.gitkeep tracked and binaries/logs ignored.
Captured the initial project template (docs, assets, APK) in the repository's first commit.

### Keylogger Report
keylogger/Windows/logs/ contains only .gitkeep; no promoted-keylogger .log exists for this session.
The active keylogger is klog_main.exe (pid 11636) running from setup/keylogger/Windows/, writing to setup logs.
Its newest log, 2026-12-10__22-20-26.log, records the VS Code edits and git add/commit typing behind this commit.
No root-path keylog matched this commit; start the promoted keylogger/Windows copy to populate that folder.

---
