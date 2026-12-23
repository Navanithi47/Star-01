# ClutterX Design System (`ui/components/`)

Trustworthy, restrained Material 3 components supporting light and dark themes and responsive Android screen widths (`compact < 600dp`, `expanded >= 600dp`).

| Component | File | Purpose |
|---|---|---|
| `ClutterXScreenContainer` | `ResponsiveLayout.kt` | Adaptive horizontal padding and max readable width (`680dp`) |
| `ClutterXTopBar` | `ClutterXTopBar.kt` | App bar with optional back navigation, subtitle, and actions |
| `ClutterXPrimaryButton`, `ClutterXSecondaryButton`, `ClutterXDestructiveButton` | `ClutterXButtons.kt` | 48dp+ touch target buttons with loading support |
| `StorageProgressBar` | `StorageProgressBar.kt` | Linear storage bar keeping numeric size labels unobstructed |
| `CategoryTile` | `CategoryTile.kt` | Rounded category summary card with optional share bar |
| `EmptyStateView` | `EmptyStateView.kt` | Calm empty state with optional primary/secondary actions |
| `PermissionExplanationCard` | `PermissionCard.kt` | Transparent permission prompt with on-device privacy note & optional status badge |
| `LoadingStateView` | `LoadingStateView.kt` | Indeterminate/determinate progress state with optional cancel action |
| `ClutterXConfirmationDialog` | `ConfirmationDialog.kt` | Confirmation dialog with optional destructive styling |

Theme tokens live in `ui/theme/`: `Color.kt`, `Type.kt`, `Spacing.kt`, `Shape.kt`, and `Theme.kt` (`ClutterXThemeTokens.semanticColors`).
