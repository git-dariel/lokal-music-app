# Initial Android Foundation Handoff

**Date:** 2026-11-27  
**Status:** Verified tasks below are complete; playback behavior tasks remain open.

## UI-001 — Frontend skill discovery

- **Skill:** `C:\Users\Dariel\.codex\skills\next-shadcn-frontend\SKILL.md`.
- **Applied guidance:** shared semantic tokens/components, complete loading/empty/error/disabled states, dark/responsive variants and compact hierarchy.
- **Native constraint:** React, Tailwind, shadcn and web runtime instructions were intentionally not used.
- **Verification:** path and workflow recorded in `android/README.md`; physical-device screenshot reviewed.

## UI-004 — Visual foundations

- **Files:** `core/designsystem` theme, typography, spacing, components and light/dark/200% previews.
- **Verification:** `lintDebug` and `assembleDebug` passed; dark permission screen visually inspected on an API 35 device.

## UI-005 — Permission and empty states

- **Behavior:** local-only rationale, allow/retry action, scan loading, empty-library and retryable scan error states.
- **Verification:** denied callback Compose test passed; manual grant/revoke launches completed without crash on API 35.

## FE-001 — Compose shell and navigation

- **Files:** Gradle project, Hilt application/activity, type-safe Navigation Compose routes and app scaffold.
- **Verification:** debug APK built; connected test navigated Library → Search → back on Infinix X6880/API 35.

## FE-002 — Design-system components

- **Components:** `OrangeAppBar`, `LibraryTabs`, `SongRow`, `AlbumGridTile`, `ArtistRow`, `PlaylistRow`, `ArtworkPlaceholder`, `MiniPlayer`.
- **Verification:** previews compile; content descriptions and 48dp-capable controls are present; lint passed.

## FE-003 — Permission onboarding

- **Behavior:** API-aware permission request wired from Compose through the permission manager.
- **Verification:** denial/retry instrumentation test passed; physical grant and revoke launches passed.

## DATA-001 — Domain identity

- **Decision:** stable song key is `(volumeName, mediaStoreId)`; album keys are volume-scoped; MediaStore owns files and Room owns app playlists/favorites.
- **Verification:** `SongId` round-trip/malformed-input JVM tests passed; ADR-007 records deletion/reconciliation behavior.

## DATA-002 — Permission gate

- **Behavior:** `READ_MEDIA_AUDIO` on API 33+, `READ_EXTERNAL_STORAGE` only through API 32; no all-files access.
- **Verification:** grant/deny/revoke exercised on API 35; merged manifest inspected.

## PB-001 — Playback configuration

- **Configuration:** target SDK 36, compile SDK 37.2, Media3 1.11.1, foreground media playback service and permissions.
- **Verification:** merged manifest contains the MediaSessionService and media playback service type; it contains neither `INTERNET` nor `MANAGE_EXTERNAL_STORAGE`.

## Commands and evidence

- `.\gradlew.bat testDebugUnitTest lintDebug :app:assembleDebug` — pass.
- `.\gradlew.bat :app:connectedDebugAndroidTest` — 3 tests pass on Infinix X6880/API 35.
- Debug APK: `android/app/build/outputs/apk/debug/app-debug.apk`.
- Initial denied-state screenshot captured and inspected from the physical device; temporary test audio was removed and audio permission revoked afterward.

## Remaining risks / next tasks

- MediaStore removable-volume coverage, Room DAO/migration tests, 1k/10k UI fixtures, background audio, notification/lockscreen synchronization, queue behavior and process restoration are not yet verified.
- The synthetic MediaStore track became searchable, but an automated background-playing assertion was not established; PB-002 onward remain unchecked.
- API 24/32 emulator coverage and TalkBack/contrast audits remain pending.
