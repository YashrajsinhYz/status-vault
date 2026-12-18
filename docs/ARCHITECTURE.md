# Architecture Overview

StatusVault uses a single Gradle application module (`:app`) with strict package-level separation following MVVM + Clean Architecture principles.

## Layers

- **`app/`** — Application entry (`StatusVaultApp`), `MainActivity`, Hilt modules (`AppModule.kt`), and Navigation Compose graph (`StatusVaultNavHost.kt`).
- **`core/`** — Design system tokens (`AppColors`, `AppTypography`, `AppSpacing`, `AppShapes`, `StatusVaultTheme`), reusable UI components, `AppError` / `AppResult`, `FormatUtils`, and `PreferencesDataStore`.
- **`domain/`** — Pure Kotlin models, repository interfaces (`StatusRepository`, `SavedMediaRepository`, `CollectionRepository`, `PreferencesRepository`), and use cases (`ScanStatuses`, `SaveStatus`, `BulkSaveStatuses`, `DetectDuplicates`, `GetSavedMedia`, `DeleteSavedMedia`).
- **`data/`** — Room database (`StatusVaultDatabase`, `SavedMediaDao`, `CollectionDao`, entities), `WhatsAppStatusDataSource`, `MediaStoreDataSource`, and repository implementations.
- **`platform/`** — Android platform integration helpers (`ShareManager`).
- **`feature/`** — Screen-level UI and ViewModels: `onboarding`, `recent`, `viewer`, `saved`, `collections`, `settings`.

## Data Flow

1. UI observes immutable `StateFlow` state exposed by Hilt-injected ViewModels using `collectAsStateWithLifecycle()`.
2. ViewModels invoke domain use cases or repository interfaces.
3. Repositories coordinate `WhatsAppStatusDataSource`, `MediaStoreDataSource`, Room DAOs, and DataStore on `Dispatchers.IO`.
4. Neither UI composables nor ViewModels perform direct filesystem IO or Room queries.
