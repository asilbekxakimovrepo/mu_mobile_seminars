# PermissionsApp — Seminar 11 (Permissions mini-project)

Single settings screen with three items — **Camera**, **Location**, **Photos & Videos** — each
managing its own runtime permission.

## Flow (per item)
- Tap an item → if already granted, its screen opens.
- If not granted → the system permission dialog appears.
- Denied → a Snackbar: *"<item> permission denied. You have N tries left."* (N starts at 2).
- After the tries are used up → the next tap opens the app's **system Settings** page.
- Grant it in Settings, come back, tap again → the item's screen opens.

## Optional screens (included)
- **Camera:** opens the camera, shows the captured photo.
- **Location:** shows last-known latitude / longitude.
- **Photos & Videos:** pick a photo and a video, shown in boxes.

## Notes
- Media permissions follow the API level: API 34+ uses `READ_MEDIA_IMAGES/VIDEO/VISUAL_USER_SELECTED`,
  API 33 the first two, below that `READ_EXTERNAL_STORAGE`. Test the media item on an **API 34+** device/emulator.
- Change the number of tries via `MAX_TRIES` in `MainActivity.kt`.
- Open in Android Studio → Gradle sync → run. (I couldn't compile this from my side — it needs the Android SDK — so confirm the build on your machine; if anything is red, send it over.)
