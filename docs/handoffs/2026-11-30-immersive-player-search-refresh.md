# Immersive player and search refresh handoff

**Workstream / task ID:** UI-008, FE-006, FE-008, FE-009 (implementation in progress; acceptance remains unchecked)  
**Agent/tool used (optional):** Codex, Gradle, ADB screenshot inspection  
**Frontend skill used / skill path / fallback:** `C:\Users\Dariel\.codex\skills\next-shadcn-frontend\SKILL.md`  
**Date:** 2026-11-30  
**Status:** In progress

## Summary

Implemented the reference-driven floating bottom navigation and mini-player, dark local search with persistent recent history, immersive Now Playing surface, animated vinyl fallback, minimal seek and volume controls, queue/favorite/output actions, spring navigation transitions, collapse gestures, and Light/Dark/System theme rendering. Unsupported lyrics and streaming metadata were not fabricated.

## Changed files

- `android/core/designsystem/.../Components.kt` — floating chrome, load-aware artwork fallback, minimal seek control, and reusable transport styling.
- `android/core/designsystem/.../LocalMusicTheme.kt` — semantic light and dark schemes.
- `android/core/datastore/.../SettingsRepository.kt` — persistent bounded search history.
- `android/feature/library/.../SecondaryScreens.kt` — dark reference-style search and multi-entity local results.
- `android/feature/player/.../NowPlayingScreen.kt` — immersive player, vinyl fallback, system volume, favorite, queue, and collapse gesture.
- `android/app/.../MainActivity.kt` — theme selection, floating chrome visibility, search routing, and spring player transitions.
- `docs/DESIGN_SYSTEM.md` and related UI/frontend TODOs — synchronized component and acceptance rules.

## Decisions / assumptions

- The existing orange Local Music identity remains; reference screenshots are structural guidance only.
- Search and Now Playing remain dark media surfaces in either app theme.
- Lyrics and “Best Part” are absent because no verified local metadata contract exists.
- No additional image or blur dependency was introduced; artwork remains local-only through Coil.

## Verification

- `gradlew testDebugUnitTest lintDebug :app:assembleDebug` — passed on Windows with Android SDK from `%LOCALAPPDATA%\Android\Sdk`.
- Merged-manifest inspection — `READ_MEDIA_AUDIO` plus API-32-limited legacy audio permission only; no `INTERNET` or all-files permission.
- Infinix X6880 physical device — installed twice with `adb install -r`; no uninstall performed.
- Infinix X6880 physical device — inspected library/floating chrome, immersive no-art vinyl player, minimal seek/volume controls, and search screen via screenshots.
- Infinix X6880 physical device — Android back and downward swipe both collapsed Now Playing to the library.
- Device font scale — `0.85` before and after both installs and UI checks; no system setting was changed.

## Risks / blockers

- True shared-bounds artwork morphing is not yet implemented; the current transition is an interruptible spring slide/fade.
- Backdrop translucency is visually approximated; Compose does not provide a portable backdrop-blur primitive for this shell.
- Landscape, app-only 200% font scale, TalkBack traversal, reduced-motion, and sustained frame timing still require dedicated acceptance runs.
- Persistent history result selection and all four entity result routes need a full device test before FE-006 is checked.

## Next owner / next task

- Complete UI-008/FE-006/FE-008/FE-009 acceptance with targeted Compose tests, landscape and app-only large-font screenshots, TalkBack checks, and performance tracing.
