# Storage Access & Compatibility

## How StatusVault Accesses Statuses

1. Launches Android's `ActivityResultContracts.OpenDocumentTree()` with an optional initial URI hint on API 26+.
2. Persists read-only permission via `ContentResolver.takePersistableUriPermission()`.
3. Stores the granted tree URI in DataStore.
4. Uses `DocumentFile.fromTreeUri()` to locate `.Statuses` whether the user selected `.Statuses`, `Media`, `WhatsApp`, `com.whatsapp`, or `Android/media`.
5. Filters out dotfiles/nomedia entries and reads only supported image/video MIME types.
6. Copies selected files using buffered streams into `MediaStore`:
   - Images: `Pictures/StatusVault/Images/`
   - Videos: `Movies/StatusVault/Videos/`
   - Uses `IS_PENDING` on API 29+ and deletes incomplete records on failure.

## What StatusVault Deliberately Avoids

- No `MANAGE_EXTERNAL_STORAGE`
- No root access or hidden APIs
- No accessibility services or notification listeners
- No direct access to WhatsApp private databases or network endpoints

## Troubleshooting

- If `.Statuses` is not found or permission is revoked, StatusVault displays an actionable recovery card so the user can re-select the folder.
- On some Android 13/14+ devices, the system picker restricts `Android/data` and sometimes `Android/media` depending on OEM builds. If blocked, explain the limitation honestly and do not show fabricated data.
