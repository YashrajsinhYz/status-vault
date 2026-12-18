# Testing Strategy

## Unit Tests

Run with:
```bash
./gradlew testDebugUnitTest
```

Covered areas:
- `FormatUtilsTest` — File size, duration, and relative time formatting.
- `StatusRepositoryImplTest` — Duplicate detection (source URI & metadata), stale record cleanup, save flow, bulk save summaries (saved / skipped / failed).

## Device Compatibility Matrix

Record real-device results after installing `app-debug.apk`:

| Device Model | Android Version | WhatsApp Package | `.Statuses` Accessible | Image Read/Save | Video Read/Play/Save | Share Intent | Notes |
|---|---|---|---|---|---|---|---|
| _Pending real device_ | - | `com.whatsapp` | Pending | Pending | Pending | Pending | - |
| _Pending real device_ | - | `com.whatsapp.w4b` | Pending | Pending | Pending | Pending | - |
