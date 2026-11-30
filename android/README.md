# Local Music Android Project

Native Kotlin/Jetpack Compose Android project for the offline-first Local Music MVP.

The current dark-default UI is approved and visually frozen. Preserve `../docs/UI_VISUAL_BASELINE.md` while completing reliability and MVP behavior.

```text
android/
  app/                         # Android application and navigation
  core/
    designsystem/              # Compose theme/components
    model/                     # Domain entities
    database/                  # Room
    datastore/                 # Preferences
    media/                     # MediaStore adapter
    player/                    # Media3 service + controller
  feature/
    library/                   # Songs, artists, albums, search
    playlists/                 # Playlist and favorites screens
    player/                    # Player and queue UI
    settings/                  # Preferences and permissions
  build-logic/                 # Optional shared Gradle configuration
```

## Build

From this directory on Windows PowerShell:

```powershell
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
.\gradlew.bat testDebugUnitTest lintDebug :app:assembleDebug
```

The app uses `dev.dariel.localmusic`, `minSdk 24`, `targetSdk 36`, and compile SDK 37.2 because the pinned stable Compose and AndroidX Hilt artifacts require that compile API. The MVP manifest intentionally omits `INTERNET` and broad storage permissions.

The UI workflow used the transferable guidance from `C:\Users\Dariel\.codex\skills\next-shadcn-frontend\SKILL.md`; no React, Tailwind or web runtime is included.

## Physical phone testing

Do not change the phone font/display scale, uninstall the app, or run `connectedDebugAndroidTest` on the personal phone. Use `adb install -r app/build/outputs/apk/debug/app-debug.apk` for non-destructive updates. Use emulators/previews for destructive and large-font scenarios.
