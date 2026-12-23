# Wallpaper Change App

Android app for choosing photos and videos from the device gallery, previewing them, and applying or sharing them. The app uses a light-only sky-blue theme and keeps gallery media on the device.

## Features

- **Image Wallpapers:** Browse gallery photos, preview them, and set them on Home, Lock, or both screens.
- **Video Wallpapers:** Browse gallery videos, preview, and set a looping Android live wallpaper. Videos larger than **200 MiB (209,715,200 bytes)** are refused. Audio starts muted; the in-app sound switch can turn it on.
- **Daily Reminder:** WorkManager schedules “Aaj ka wallpaper set karo” once per day. Android 13+ asks for notification permission; notifications cannot be shown if the user or system blocks them.
- **Share:** Send the selected photo/video through Android's share sheet.
- **Gallery permissions:** Android asks for permission before the app can list local photos or videos. Android 14+ may grant access only to selected media.

**Android limitation:** Still images support Home, Lock, and Both. Video wallpapers use Android's live-wallpaper picker and generally apply to Home; Lock-screen video support and destination selection depend on the phone manufacturer and Android version.

## Build and test

The project uses Android Gradle Plugin 8.7.3, Gradle 8.9, Java 17, and Android SDK 35. In Android Studio, open this folder and sync Gradle, or from a machine with Java 17 and the Android SDK installed run:

```sh
./gradlew testDebugUnitTest assembleDebug
```

The CI workflow runs the unit tests and creates a debug APK. When signing secrets are configured, it also creates a signed release APK and AAB; download them from the `wallpaper-change-android` workflow artifact.

### Manual feature checks

1. Install the debug APK on Android 8.0 or newer, open the app, and allow gallery access. Confirm the Images and Videos tabs show the device's matching media.
2. Tap a photo. Confirm the full-screen preview opens, choose Home, Lock, or Home + Lock, apply it, and verify the selected destination.
3. Tap a short video and confirm it plays in preview with sound off. Turn sound on and verify the audio toggle persists.
4. Choose a video under 200 MiB and apply it; confirm Android's live-wallpaper setup opens. Try a video over 200 MiB; the app must reject it.
5. Use Share on a photo and a video and confirm Android's share sheet appears and the receiving app can open the item.
6. On Android 13+, allow notifications when prompted. Verify the reminder is scheduled in WorkManager; for a quicker device check, temporarily change the worker interval in `DailyReminderScheduler` to the platform minimum of 15 minutes, then restore 24 hours before release.
7. Run `./gradlew testDebugUnitTest`; the boundary tests verify exactly 200 MiB is accepted and 1 byte above it is rejected.

## Adding a new screen or feature

1. Create a focused package under `app/src/main/java/com/veerji8577/wallpaperchange/features/<feature>/` for behavior and `ui/screens/` or `ui/components/` for its screen and reusable UI. Keep platform services and UI out of `MainActivity`.
2. Add feature-specific models or data access under `core/model/` or `features/gallery/`; reuse `WallpaperMedia` and existing permission checks when working with gallery content.
3. Add a screen composable with its own file-level description, then connect it from `MainActivity.kt` or the relevant screen. Update the four-icon floating navigation only if the feature needs a top-level destination.
4. Put new colors, typography, spacing, corner radii, and elevations in `ui/theme/WallpaperTheme.kt`. Do not add one-off hard-coded theme values to screens.
5. Add a focused unit test under `app/src/test/` for logic, and append device/manual verification steps above for behavior that requires Android APIs.
6. Update this README's feature list and file map when responsibilities change, then run `./gradlew testDebugUnitTest assembleDebug`.

## File map

| File | What it does | Change it when |
|---|---|---|
| `MainActivity.kt` | App state, runtime permissions, feature navigation and apply/share wiring | Adding a top-level flow or changing app-level permissions |
| `core/model/WallpaperMedia.kt` | Gallery item types and 200 MiB boundary logic | Changing media metadata or the video-size policy |
| `WallpaperChangeApplication.kt` | Configures image and video thumbnail decoding | Changing Coil media decoders |
| `features/gallery/GalleryRepository.kt` | Reads images/videos from MediaStore | Changing gallery query or sort behavior |
| `features/wallpaper/WallpaperApplyManager.kt` | Applies images and launches Android live-wallpaper setup | Changing apply destinations or validation |
| `features/wallpaper/VideoWallpaperService.kt` | Video playback, loop behavior, and muted-by-default audio | Changing live wallpaper playback |
| `features/preview/VideoPreview.kt` and `ui/screens/WallpaperPreviewScreen.kt` | Full-screen media preview and apply controls | Changing preview or destination UI |
| `features/share/WallpaperShare.kt` | Shares a content URI securely | Changing share behavior |
| `features/notifications/DailyReminderScheduler.kt` and `DailyWallpaperReminderWorker.kt` | Schedules and posts the daily reminder | Changing reminder timing or notification content |
| `ui/screens/WallpaperGridScreen.kt` and `SettingsScreen.kt` | Gallery and settings screen layouts | Changing home/gallery/settings screens |
| `ui/screens/GalleryHeaderComponents.kt` and `WallpaperGridComponents.kt` | Search, banner, category chips, wallpaper cards, shimmer, and gallery states | Changing gallery controls or cards |
| `ui/screens/FloatingNavigationBar.kt` | Four-tab floating navigation and reusable gradient action button | Changing top-level navigation or primary action buttons |
| `ui/theme/WallpaperTheme.kt` | Colors, Poppins typography, rounded geometry, and theme | Any global visual refresh |
| `app/src/main/AndroidManifest.xml` | Android permissions and activity/service registration | Adding Android components or permissions |
| `app/build.gradle.kts` | SDK levels, dependencies, app ID, and release signing inputs | Changing Android tooling, dependencies, package or version |
| `.github/workflows/build.yml` | CI tests and debug/signed release artifact creation | Changing build or signing automation |

## Release signing and publishing

The workflow accepts these repository **Actions secrets** (secret values are never stored in source). It also recognizes the common shorter names `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` (or `KEY_NAME`), and `KEY_PASSWORD` as aliases:

| Secret | Value |
|---|---|
| `ANDROID_KEYSTORE_BASE64` | Base64-encoded `.jks`/`.keystore` file |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore password |
| `ANDROID_KEY_ALIAS` | Signing key alias |
| `ANDROID_KEY_PASSWORD` | Key password |

The workflow does not print or commit signing material. If these secret names are different in your repository, rename them in **Settings → Secrets and variables → Actions** or update the workflow's `secrets.*` references. If any are missing, CI uploads only an unsigned debug APK. Keep a safe offline backup of the keystore and passwords: future app updates must use the same signing identity. Increase `versionCode` in `app/build.gradle.kts` for every update.

| Publishing item | Current value / action |
|---|---|
| App name | Wallpaper Change App |
| Android application ID / package name | `com.veerji8577.wallpaperchange` |
| Version | `1.0` (`versionCode` 1) |
| Minimum Android version | Android 8.0 (API 26) |
| Play Store upload | Use the signed `.aab` from CI; signed APK is useful for direct installs/testing |
| Store listing still needed | Developer account, app icon/feature graphic, phone screenshots, description, support contact, privacy policy, and Data safety form |
| Permissions to disclose | Gallery image/video access and notifications; media remains on-device in this app |
