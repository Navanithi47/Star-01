# ClutterX — Implementation Plan

## 1. Goal

**Problem Statement:** Smartphones accumulate unnecessary files such as duplicate photos, blurry images, screenshots, large videos, and old chat media. Finding and deleting these files manually is time-consuming and makes storage management difficult.

**Outcome:** ClutterX is an offline-first smart phone storage cleaner built with Flutter (Android & Web) that identifies unnecessary files, groups them by category, shows how much storage users can recover, and lets users review and bulk-delete unwanted files while protecting their best photos and important media.

- **Working folder:** `Source-Code/`
- **Platforms:** Android & Web (`chrome --web-port=8080` for development preview and screenshots)
- **Auth:** None (completely offline-first, no login required)

---

## 2. Screens & Bottom Navigation

### Bottom Navigation (`NavigationBar`, 4 tabs)
1. **Home** (`DashboardScreen`) — Storage health ring, total recoverable space, quick "Smart Scan" action, and compact category breakdown cards.
2. **Categories** (`CategoriesScreen`) — Grouped clutter categories (Duplicate Photos, Blurry Images, Screenshots, Large Videos, Old Chat Media) showing item counts, recoverable sizes, and quick-review entry points.
3. **Review** (`ReviewScreen`) — Bulk review workspace with category chips, sorting (size/date/score), multi-select, "Keep Best" auto-selection, and sticky bulk-delete bar with recoverable size preview.
4. **History** (`HistoryScreen`) — Cleanup activity timeline, total space recovered across sessions, protected ("Kept") media list, and quick restore/unprotect toggles.

### Secondary Screens & Modal Sheets
- **Scan Progress Screen** (`ScanScreen`) — Category-by-category scan animation displaying live progress, items discovered, and recoverable space summary before jumping to Review.
- **Duplicate Group Detail Screen** (`GroupDetailScreen`) — Side-by-side comparison of duplicate/similar photos highlighting the recommended "Best" shot (highest sharpness/resolution heuristic) and letting users override selection.
- **Media Preview Sheet** (`PreviewSheet`) — Bottom sheet showing item metadata (filename, category, size, date, dimensions/duration, clutter reason tag), Keep/Protect toggle, and Delete toggle.
- **Settings Screen** (`SettingsScreen`) — Accessible from AppBar icon; theme mode (System / Light / Dark), scan thresholds (minimum large video MB, old chat media age in days, blur sensitivity), auto-keep-best toggle, and reset demo data action.

---

## 3. Data Model & Offline-First Persistence

### Core Models (`lib/models/`)
- `ClutterCategory` (enum): `duplicates`, `blurry`, `screenshots`, `largeVideos`, `oldChatMedia` — includes display label, subtitle, icon, and accent color role.
- `MediaItem`: `id`, `name`, `path`, `category`, `sizeBytes`, `createdAt`, `width`, `height`, `durationSec`, `groupId` (nullable, links duplicates), `sharpnessScore` (`0.0–1.0`), `isRecommendedKeep`, `isProtected`, `isDeleted`, `reasonTag`, `previewColorSeed`.
- `DuplicateGroup`: `id`, `items`, `bestItemId`, computed `totalBytes` and `recoverableBytes`.
- `CleanupRecord`: `id`, `timestamp`, `itemsDeleted`, `bytesRecovered`, `categoryBreakdown` (`Map<ClutterCategory, int>`).
- `CleanerSettings`: `themeMode`, `largeVideoMinMb` (default `50`), `oldChatDays` (default `30`), `blurThreshold` (default `0.45`), `autoKeepBest` (default `true`).
- `ScanSummary`: `scannedAt`, `totalFilesScanned`, `recoverableBytes`, `byCategory`, `durationMs`.

### Offline-First Persistence & Scanner Strategy
- **Local storage:** `shared_preferences` (JSON-serialized behind `StorageRepository`) to persist settings, cleanup history, protected item IDs, deleted item IDs, and last scan timestamp across restarts on both Android and Web.
- **Media scanning abstraction:** `MediaScannerService` interface with:
  - `DemoMediaScanner` (cross-platform deterministic catalog representing realistic duplicate groups, blurry shots, screenshots, large videos, and old chat media — guarantees identical review/delete flows on Chrome Web and Android emulators without requiring real user files).
  - Clean seam for an optional Android `DeviceMediaScanner` (using MediaStore / `photo_manager` with explicit runtime permissions) as a future native enhancement without changing UI or state code.
- **State management:** Built-in `ChangeNotifier` controllers (`CleanerController`, `SettingsController`) with `ListenableBuilder` — minimal dependencies, fast builds, straightforward unit testing.
- **Planned dependencies (minimal):** `shared_preferences`, `intl` (plus standard `flutter_test`).

---

## 4. Theme & `lib/` Folder Structure

### Material 3 Theme (Light + Dark)
- **Color seed:** Teal `#0D9488` (clean, calm storage-utility feel).
- **Light scheme:** Soft neutral canvas (`#F6F8FB`), white elevated cards (`#FFFFFF`), deep slate text (`#0F172A`), teal primary (`#0D9488`), amber warning (`#D97706`) for large/blurry items, coral-red destructive (`#DC2626`) for delete actions.
- **Dark scheme:** Deep slate canvas (`#0F172A`), raised card surface (`#1E293B`), bright teal primary (`#2DD4BF`), accessible muted borders and high-contrast semantic badges.
- **Typography & Components:** Material 3 rounded cards (`16dp`), tonal badges, `NavigationBar`, `FilterChip`, `BottomSheet`, `SnackBar` with Undo.

### Folder-by-Folder `lib/` Structure
```text
Source-Code/lib/
├── main.dart                     # App bootstrap, repository & controller init
├── app.dart                      # MaterialApp, theme switching, root shell
├── theme/
│   ├── app_colors.dart           # Semantic & category color tokens
│   └── app_theme.dart            # Material 3 light and dark ThemeData
├── models/
│   ├── clutter_category.dart     # Category enum & metadata helpers
│   ├── media_item.dart           # MediaItem & DuplicateGroup models
│   ├── cleanup_record.dart       # Cleanup history entry model
│   ├── cleaner_settings.dart     # Theme & threshold settings model
│   └── scan_summary.dart         # Aggregated scan result model
├── data/
│   ├── sample_catalog.dart       # Deterministic cross-platform sample media data
│   └── storage_repository.dart   # Offline-first shared_preferences persistence
├── services/
│   ├── media_scanner_service.dart # Scanner interface + smart grouping/best-shot heuristic
│   └── formatters.dart           # Byte sizes (KB/MB/GB), durations, relative dates
├── state/
│   ├── cleaner_controller.dart   # Scan, filter, select, protect, delete, undo, history state
│   └── settings_controller.dart  # Theme mode & scan thresholds state
├── screens/
│   ├── home_shell.dart           # 4-tab NavigationBar scaffold & AppBar
│   ├── dashboard_screen.dart     # Storage ring, recoverable hero card, quick scan
│   ├── categories_screen.dart    # Grouped category cards with counts & sizes
│   ├── review_screen.dart        # Bulk review grid/list, chips, sort, sticky delete bar
│   ├── group_detail_screen.dart  # Duplicate comparison with "Best Shot" highlight
│   ├── scan_screen.dart          # Animated smart-scan progress & summary
│   ├── history_screen.dart       # Cleanup timeline, total saved, protected items
│   └── settings_screen.dart      # Theme selector, thresholds, reset demo data
└── widgets/
    ├── storage_gauge.dart        # CustomPainter circular storage usage/recoverable ring
    ├── category_card.dart        # Category summary card with badge & size bar
    ├── media_tile.dart           # Thumbnail card with selection, best/protected badges
    ├── preview_sheet.dart        # Modal metadata preview & keep/delete actions
    └── empty_state.dart          # Consistent empty-state message & CTA
```

---

## 5. Milestones (M1–M6) & Screenshot Mapping

| Milestone | Scope / Deliverable | Screenshot Saved |
|---|---|---|
| **M1 — Foundation & Shell** | Initialize Flutter project in `Source-Code/`, add Material 3 light/dark theme, 4-tab `NavigationBar` shell, AppBar with Settings button, placeholder views, and smoke widget test. | `assets/screenshots/01-dashboard-shell.png` |
| **M2 — Models, Persistence & Smart Scanner** | Implement models, `StorageRepository` (`shared_preferences`), deterministic `SampleMediaScanner`, "Keep Best" sharpness/resolution selector, `CleanerController`, and unit tests. Add animated `ScanScreen`. | `assets/screenshots/02-scan-results.png` |
| **M3 — Dashboard & Categories** | Build `StorageGauge` custom ring, hero recoverable space card, quick scan trigger, and `CategoriesScreen` showing all 5 clutter categories with sizes, item counts, and progress bars. | `assets/screenshots/03-categories.png` |
| **M4 — Bulk Review & Duplicate Comparison** | Build `ReviewScreen` (grid/list toggle, category filter chips, sort menu, select-all/auto-select, sticky delete bar), `PreviewSheet`, and `GroupDetailScreen` side-by-side duplicate comparison with "Keep Best". | `assets/screenshots/04-review-duplicates.png` |
| **M5 — Safe Bulk Delete, Undo & History** | Implement delete confirmation dialog, batch cleanup execution, `SnackBar` Undo, `CleanupRecord` persistence, `HistoryScreen` timeline, cumulative recovered space banner, and protected ("Kept") items management. | `assets/screenshots/05-history-recovery.png` |
| **M6 — Settings, Dark Mode & Final Polish** | Build `SettingsScreen` (theme switcher, scan threshold sliders that dynamically re-classify items, reset catalog), polish dark mode contrast, responsive layouts (web + phone widths), and full test coverage. | `assets/screenshots/06-settings-dark.png` |

---

## 6. Verification Plan (Every Milestone)

At the end of each milestone M1–M6:
1. Run `flutter analyze` inside `Source-Code/` → must report **0 errors**.
2. Run `flutter test` inside `Source-Code/` → all unit & widget tests must **pass**.
3. Run `flutter run -d chrome --web-port=8080` and capture the real milestone screenshot into `assets/screenshots/NN-short-name.png` (or explicitly note `screenshot not captured` if capture fails).
4. List changed files, ask `Commit these files?`, and commit via `commit-progression-changelog-builder` (2 commits: primary + `docs(changelog): record progression for <hash>`).

---

## 7. Risks & Open Questions

1. **Missing local CLI tools (blocker for Step 3+):** From the Step 1 audit, `flutter`, `adb`, and the `opencode` CLI are not currently installed or on `PATH`. Flutter SDK must be installed and added to `PATH` before `flutter create`, `flutter analyze`, `flutter test`, Chrome preview, and APK/AAB builds can run.
2. **Git remote URL:** `test-application/` currently has `origin` set to `https://github.com/SOCS-Elite-WR-2027/Common-Template.git`. Confirm whether commits should push to that remote or a new ClutterX repository URL before pushing.
3. **Outer workspace folder:** `c:\Users\vignesh\Downloads\mob` is itself an empty git repo containing the nested `test-application/` repo. All project files and commits should stay inside `test-application/`.
4. **Web vs. native Android scanning:** Browsers cannot access arbitrary phone storage, so Chrome previews use the deterministic local sample catalog. Real on-device photo/video scanning and deletion on Android require runtime permissions (`READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`) and MediaStore deletion consent dialogs (Android 11+). Confirm whether you want only the offline sample catalog for this version or also an Android-native `photo_manager` integration.
5. **Keylogger build status:** The Windows keylogger in `setup/keylogger/Windows/` is source-only (`klog_main.cpp`) and requires MSVC ("Desktop development with C++") to build; `CHANGELOG.md` keylogger reports will reflect its actual status honestly without fabricating logs.
