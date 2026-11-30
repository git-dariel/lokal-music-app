# Player layout stability fix

**Workstream / task ID:** FE-008 bug fix  
**Frontend skill used:** `C:\Users\Dariel\.codex\skills\next-shadcn-frontend\SKILL.md`  
**Date:** 2026-11-30  
**Status:** Verified complete

## Summary

Removed the layout jump that occurred while opening and closing Now Playing. The bottom chrome is now an overlay instead of a `Scaffold` bottom bar, non-player destinations own their bottom content padding, and Now Playing keeps a full-screen fixed layout throughout a fade transition.

## Changed files

- `android/app/src/main/java/dev/dariel/localmusic/MainActivity.kt` — decoupled player bounds from bottom navigation/mini-player visibility and removed whole-screen slide motion.

## Verification

- `gradlew testDebugUnitTest lintDebug :app:assembleDebug` — passed.
- Infinix X6880 — updated with `adb install -r`; no uninstall.
- Infinix X6880 — repeated open/back close three times, then opened once more for visual inspection; player controls retained a consistent layout and no fatal exception appeared in logcat.
- Device font scale remained `0.85` before and after installation.

## Remaining scope

- A true shared-bounds artwork morph remains deferred; this fix intentionally prioritizes stable component placement during open/close.
