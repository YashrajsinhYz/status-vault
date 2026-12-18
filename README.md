# StatusVault

**Save what matters. Share without interruptions.**

StatusVault is a native, privacy-first, ad-free Android utility built with Kotlin, Jetpack Compose, and Material 3 for discovering, viewing, saving, and organizing locally accessible WhatsApp and WhatsApp Business statuses.

## Key Features

- **Storage Access Framework (SAF) integration** — Read-only, user-granted folder access with persistable URI permissions (supports WhatsApp and WhatsApp Business). No `MANAGE_EXTERNAL_STORAGE` or root tricks.
- **Recent Statuses** — Adaptive grid with `All / Photos / Videos` filters, pull-to-refresh, video duration badges, saved indicators, multi-select, and controlled-concurrency bulk saving.
- **Full-Screen Media Viewer** — Swipeable pager with pinch-to-zoom / double-tap zoom for images and Media3 ExoPlayer playback with seek controls and proper lifecycle cleanup for videos.
- **Saved Media Library** — Backed by Room and MediaStore (`Pictures/StatusVault/Images/` and `Movies/StatusVault/Videos/`), featuring sorting (newest/oldest/largest), favorites, stale-record pruning, multi-select sharing, and bulk delete with confirmation.
- **Offline Collections** — Create, rename, and delete collections without ever deleting underlying saved media files.
- **Theme & Settings** — Light, Dark, and System default themes persisted via DataStore, folder reconnect, storage usage summary, and thumbnail cache clearing.
- **Zero Ads / Zero Tracking / Zero Network** — No `INTERNET` permission, no accounts, no analytics, and no backend.

## Tech Stack

- **Language:** Kotlin 2.0.21
- **UI:** Jetpack Compose + Material 3 + Navigation Compose
- **Architecture:** MVVM + Clean Architecture (single module, package-separated)
- **DI:** Hilt
- **Persistence:** Room + DataStore Preferences
- **Media:** Coil (images + video frames), AndroidX Media3 ExoPlayer
- **Platform APIs:** SAF (`OpenDocumentTree`), `ContentResolver`, `DocumentFile`, `MediaStore`, `ACTION_SEND` / `ACTION_SEND_MULTIPLE`
- **CI/CD:** GitHub Actions (`.github/workflows/android-ci.yml`)

## Package & Project Setup

- **Package Name / Application ID:** `com.status.saver`
- **Min SDK:** 23 (Android 6.0)
- **Compile / Target SDK:** 35 (Android 15)
- **JDK:** 17

## Build & Test Commands

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Run Android Lint
./gradlew lintDebug

# Build debug APK
./gradlew assembleDebug
```

## Known Limitations & Compatibility

- On Android 11+ (API 30+), scoped storage and OEM file picker customizations may restrict direct selection of `Android/media/com.whatsapp/WhatsApp/Media/.Statuses` on some devices. StatusVault detects this honestly and provides actionable recovery instructions instead of using policy-violating workarounds.
- Sharing to WhatsApp uses Android `ACTION_SEND` / `ACTION_SEND_MULTIPLE` intents. Direct automatic posting to WhatsApp Status is not supported by WhatsApp's public API; the user always completes the final post inside WhatsApp.
- StatusVault is an independent utility and is not affiliated with WhatsApp or Meta.

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Storage Access](docs/STORAGE_ACCESS.md)
- [Privacy Policy](docs/PRIVACY.md)
- [Testing](docs/TESTING.md)
