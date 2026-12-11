# Playlist Pickers and Context Queues

**Workstream / task ID:** FE-013; FE-005/FE-006 progress; UI-009 progress  
**Agent/tool used (optional):** Codex  
**Frontend skill used / skill path / fallback:** `C:\Users\Dariel\.codex\skills\next-shadcn-frontend\SKILL.md`; transferable shared-component, hierarchy, state, accessibility, and visual-verification guidance only  
**Date:** 2026-12-12  
**Status:** FE-013 verified complete; contextual-queue device matrix remains in progress

## Summary

Added visible playlist creation and song-add actions, reusable full-height searchable multi-select sheets, duplicate-safe ordered batch insertion, and context-scoped queue wiring. The approved dark/orange shell was preserved.

## Changed files

- `android/core/designsystem/.../Components.kt` — reusable song and playlist selection sheets with full-row checkbox targets, search, counts, empty states, and pinned actions.
- `android/core/database/.../LocalMusicDatabase.kt` — transactional duplicate-safe ordered batch track insertion.
- `android/core/media/.../PlaylistRepository.kt` — batch playlist-add interface.
- `android/feature/library/...` — playlist FABs, song picker, and visible-context play queues for Songs, Favorites, Search, album, artist, and playlist surfaces.
- `android/feature/player/.../NowPlayingScreen.kt` — searchable multi-playlist selection, New playlist action, and result feedback.
- `android/core/player/.../PlaybackController.kt` — unavailable-item filtering and selected-index remapping before queue replacement.
- `docs/DESIGN_SYSTEM.md` and `docs/UI_VISUAL_BASELINE.md` — approved picker patterns and visual-freeze amendment.

## Decisions / assumptions

- Saved playlist references for missing files remain in Room; playback filters unavailable items defensively.
- Selection output follows the displayed canonical order rather than checkbox-tap order.
- Existing playlist members are not duplicated and remain visibly unavailable for selection.
- No dependency, network permission, cloud behavior, or separate player was introduced.

## Verification

- `gradlew testDebugUnitTest lintDebug :core:media:assembleDebugAndroidTest :app:assembleDebug` — passed.
- `gradlew :app:assembleDebug` after forcing sheets to skip partial expansion — passed.
- `adb install -r android/app/build/outputs/apk/debug/app-debug.apk` on Infinix X6880, Android API 35 — succeeded without uninstalling; original first-install timestamp remained intact.
- `adb shell am instrument -w -r dev.dariel.localmusic.core.media.test/androidx.test.runner.AndroidJUnitRunner` — `OK (1 test)`; duplicate rejection and insertion order passed against Room on device.
- Physical device: playlist FAB and detail FAB visible above player chrome; full-height song picker selected and added one song with `Added 1 song`; Now Playing playlist picker showed search, New playlist, count, checkbox, pinned actions, and added the current song with `Added to 1 playlist`.
- Physical device font scale before and after validation — `0.85`; unchanged.
- Evidence: `artifacts/device/playlist-ux-list.png`, `playlist-ux-detail.png`, `playlist-ux-song-picker-full.png`, `playlist-ux-after-add.xml`, `playlist-ux-now-playing-picker.png`, and `playlist-ux-now-playing-after-add.xml`.

## Risks / blockers

- FE-005/FE-006 remain unchecked until the complete album, artist, favorites, playlist, and search context-order matrix is exercised on device.
- UI-009 remains unchecked until reorder and destructive-confirmation acceptance is fully validated.
- Do not run connected test orchestration on the personal phone; use explicit instrumentation or a future emulator for destructive automation.

## Next owner / next task

- Finish FE-005/FE-006 context-order device verification, then complete UI-009 reorder/destructive-action validation without changing the approved visual baseline.
