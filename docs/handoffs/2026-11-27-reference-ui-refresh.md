# Handoff — Reference-faithful UI refresh

## Tasks

- UI-002 historical reference audit
- UI-003 original light-theme palette
- UI-006 library/search shell

## Files and decisions

- Reworked the Compose design system, app shell, library categories, details and Now Playing around the internal orange-player reference.
- Added five offline bottom destinations, All/Favorites tabs, drawer actions, local artwork loading, responsive placeholders, mini-player, waveform seek presentation and Settings content.
- Added Coil Compose 3.6.3 without a network fetcher; the merged app retains no `INTERNET` permission.
- Forced the approved light-only scheme while leaving persisted theme data compatible for a later dark pass.
- Kept Google branding and reference artwork out of runtime assets.
- Fixed Media3 snapshot persistence so controller state is captured on its application thread before DataStore I/O. The previous implementation crashed after selecting a song.

## Verification

- `testDebugUnitTest lintDebug :app:assembleDebug` — passed.
- `:app:connectedDebugAndroidTest` — passed on Infinix X6880, Android API 35; library chrome, search/back, Settings selection persistence and permission retry covered.
- Physical render inspected with denied permission and a populated MediaStore library.
- Physical 200% font render inspected; bottom navigation switches to icon-only mode to prevent label overlap.
- Physical landscape render inspected; app chrome, list and navigation remained reachable.
- Physical song selection produced synchronized mini-player and Now Playing UI. A crash found during this check was repaired and the process remained alive after playback started.
- Merged manifest checked for `INTERNET` and broad storage permissions.

## Remaining risks and next owners

- UI-007 remains unchecked until album and artist detail screens receive explicit device navigation/overflow acceptance.
- UI-008 remains unchecked because the queue affordance exists but the queue surface is not implemented.
- UI-009 playlist editing is not implemented.
- UI-010 Settings presentation exists, but its complete permission/rescan acceptance remains pending.
- UI-011/UI-012 remain unchecked pending the complete state matrix, TalkBack pass and formal contrast measurements.
- Dark mode is intentionally deferred by product decision.
