# Playlist reliability and UI integration handoff

**Workstream / task ID:** DATA-005, DATA-006, DATA-009, FE-007  
**Agent/tool used (optional):** Codex; Gradle; ADB; AndroidJUnitRunner  
**Frontend skill used / skill path / fallback:** `C:\Users\Dariel\.codex\skills\next-shadcn-frontend\SKILL.md`; transferable component hierarchy and state guidance only, with the approved native Compose visual baseline preserved  
**Date:** 2026-12-06  
**Status:** Verified complete

## Summary

Connected the existing Room playlist repository to the frozen Compose UI. Users can create, rename, delete, open, add songs to, remove songs from, and reorder playlists. Added device instrumentation for durable playlist ordering and DataStore recreation. The approved dark orange shell, mini-player, bottom navigation, and Now Playing layout were not redesigned.

## Changed files

- `android/app/src/main/java/dev/dariel/localmusic/MainActivity.kt` — added type-safe playlist-detail navigation.
- `android/core/designsystem/src/main/java/dev/dariel/localmusic/core/designsystem/Components.kt` — made the existing playlist overflow affordance interactive without changing its visual treatment.
- `android/feature/library/src/main/java/dev/dariel/localmusic/feature/library/LibraryScreen.kt` — added playlist create, rename, delete, and open flows.
- `android/feature/library/src/main/java/dev/dariel/localmusic/feature/library/LibraryViewModel.kt` — connected playlist mutations to the repository.
- `android/feature/library/src/main/java/dev/dariel/localmusic/feature/library/SecondaryScreens.kt` — added playlist detail, playback, remove, and ordering actions.
- `android/feature/player/src/main/java/dev/dariel/localmusic/feature/player/NowPlayingScreen.kt` — added an Add to playlist action to the existing overflow menu.
- `android/feature/player/build.gradle.kts` — added the existing media module dependency required by the playlist picker.
- `android/core/media/src/androidTest/java/dev/dariel/localmusic/core/media/RoomPlaylistRepositoryTest.kt` — covers create, rename, add, move, remove, delete, and ordering durability.
- `android/core/datastore/src/androidTest/java/dev/dariel/localmusic/core/datastore/DataStoreSettingsRepositoryTest.kt` — verifies theme, search history, and playback snapshot after repository recreation.
- `android/core/media/build.gradle.kts` and `android/core/datastore/build.gradle.kts` — added existing Android test dependencies.
- `artifacts/device/` — phone screenshots for the playlist flow and unchanged approved shell.

## Decisions / assumptions

- The UI visual baseline in `docs/UI_VISUAL_BASELINE.md` remains frozen.
- Validation used the user's Infinix phone only. No emulator or `connectedDebugAndroidTest` was used.
- Local Music was updated only with `adb install -r`; it was never uninstalled.
- Device font/display settings were not changed.

## Verification

- `gradlew testDebugUnitTest lintDebug :app:assembleDebug` — passed.
- `gradlew :core:media:assembleDebugAndroidTest :core:datastore:assembleDebugAndroidTest` — passed.
- `adb -s 13195704BC015416 shell am instrument -w -r dev.dariel.localmusic.core.database.test/androidx.test.runner.AndroidJUnitRunner` — Room DAO tests passed on Infinix X6880, API 35.
- `adb -s 13195704BC015416 shell am instrument -w -r dev.dariel.localmusic.core.media.test/androidx.test.runner.AndroidJUnitRunner` — playlist CRUD/order test passed, 1/1.
- `adb -s 13195704BC015416 shell am instrument -w -r dev.dariel.localmusic.core.datastore.test/androidx.test.runner.AndroidJUnitRunner` — DataStore recreation test passed, 1/1.
- Phone UI — created `Road_Test`, relaunched the app, added the current song from Now Playing, observed the count change from 0 to 1, and opened the persisted playlist detail successfully.
- `adb install -r` — app update succeeded. `firstInstallTime` remained `2026-11-27 23:15:45`; `lastUpdateTime` became `2026-12-06 02:58:46`.
- `adb shell settings get system font_scale` — `0.85` before and after validation.
- Merged-manifest audit — no `INTERNET` or `MANAGE_EXTERNAL_STORAGE`; only `READ_MEDIA_AUDIO` plus API-32-scoped legacy read permission.

## Risks / blockers

- Device interaction evidence covers create, relaunch persistence, add, count update, and detail display. Rename/delete/reorder behavior is covered by repository instrumentation and compiled UI actions; expanded gesture-by-gesture UI automation remains part of broader FE-012 journey coverage.
- Physical add/remove/rescan of MediaStore tracks remains under DATA-008 and is not claimed here.

## Next owner / next task

- Continue DATA-008 with the real add/remove/rescan device matrix, then playback process-death and system-control acceptance without changing the frozen UI.
