# `domain/` — Architecture & Boundaries

ClutterX uses a simple **MVVM + Repository** architecture:

```text
Compose UI (ui/)
    -> ViewModel exposing immutable StateFlow<UiState>
        -> domain/repository/* interfaces (MediaRepository, PreferencesRepository)
            <- data/ & media/ implementations (MediaStore, DataStore/SharedPreferences)
```

## Rules
- Keep Android framework types (`Uri`, `Context`, `Cursor`, `Bitmap`) out of `domain/` and UI state.
- Represent media URIs as `String` in `MediaItem.contentUri`.
- Never invent or return fake scan results from production repositories.
- Models live in `domain/model/`, pure classification logic in `domain/classification/`, and repository contracts in `domain/repository/`.
