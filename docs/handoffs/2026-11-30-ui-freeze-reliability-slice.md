# UI freeze and reliability slice handoff

**Workstream / task ID:** DATA-007 complete; DATA-003/004/005/006/008/009 and PB-005/009/010 in progress  
**Agent/tool used:** Codex, Gradle  
**Frontend skill used:** `C:\Users\Dariel\.codex\skills\next-shadcn-frontend\SKILL.md` (transferable component/state guidance only)  
**Date:** 2026-11-30  
**Status:** Verified slice; device-dependent acceptance remains open

## Summary

Froze and documented the user-approved UI without changing Compose visuals. Added true cancellable MediaStore observer debounce, deterministic accent-insensitive local search, Room-backed playlist operations, ordered playlist resolution that preserves missing references, defensive settings codecs, Media3 queue mutation APIs, safer paused queue restoration, and failed-track recovery selection.

## Changed files

- `docs/UI_VISUAL_BASELINE.md`, project/design/TODO docs — protected appearance, phone safeguards, and accurate implementation status.
- `android/core/database/.../LocalMusicDatabase.kt` — playlist-with-tracks observation and CRUD queries.
- `android/core/media/...` — playlist repository, reconciliation, search, metadata normalization, and observer debounce.
- `android/core/datastore/...` — testable safe serialization codecs.
- `android/core/player/.../PlaybackController.kt` — queue operations, defensive restore mapping, and bounded failure recovery.
- Core unit/instrumentation test sources — search, 10k mapping, missing references, settings corruption, queue edits/recovery, and Room persistence coverage.

## Decisions / assumptions

- The approved dark orange UI remains untouched and is now a documented visual freeze.
- Missing MediaStore items stay in playlists as `MediaAvailability.Missing`; user-owned playlist data is not silently deleted.
- Queue restoration always prepares paused and remaps the prior current ID after unavailable items are removed.
- Device-only tasks remain unchecked until executed on an emulator or non-destructively on the phone.

## Verification

- `gradlew testDebugUnitTest lintDebug :app:assembleDebug :core:database:assembleDebugAndroidTest` — pass, including new reliability tests, the 10,000-song correctness fixture, lint, debug APK, and Room test APK compilation.
- UI diff — no Compose design-system or screen layout file changed in this slice.
- Physical device — not modified; no font/display setting, uninstall, install, or connected test was performed.

## Risks / blockers

- Room instrumentation tests are compiled but still require emulator execution.
- MediaStore removable-volume, process-death, notification/lockscreen, corrupt-file, rapid-skip, audio interruption, and long-running playback checks remain device work.
- Playlist UI integration remains pending; the data/repository contract is ready.

## Next owner / next task

- Run API 32 and API 36 emulator acceptance, then wire playlist management and queue controls using the frozen component language.
