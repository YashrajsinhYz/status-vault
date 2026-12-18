# Privacy Policy

StatusVault is designed to be local-first and private by design.

- **Data Accessed:** Read-only access to the WhatsApp/WhatsApp Business media directory explicitly selected by the user via Android's Storage Access Framework.
- **Why:** To display locally available status photos and videos and copy user-selected items into the device gallery.
- **Where Saved Media Lives:** Images are saved to `Pictures/StatusVault/Images/` and videos to `Movies/StatusVault/Videos/` via Android MediaStore.
- **Local Database:** Metadata for saved items, favorites, and collections is stored locally in a Room database (`status_vault.db`).
- **Preferences:** Theme mode, default sort order, and the granted folder URI are stored locally in DataStore Preferences.
- **Network Activity:** StatusVault does **not** declare the `INTERNET` permission. No data or media leaves your device.
- **Third-Party SDKs / Ads:** None. No advertising, analytics, or account SDKs are included.
