# Top navigation hamburger removal handoff

**Workstream / task ID:** Approved UI baseline amendment  
**Agent/tool used (optional):** Codex; Gradle; ADB  
**Frontend skill used / skill path / fallback:** `C:\Users\Dariel\.codex\skills\next-shadcn-frontend\SKILL.md`; transferable shared-component and compact-navigation guidance only  
**Date:** 2026-12-06  
**Status:** Verified complete

## Summary

Removed the hamburger action from the shared library top bar at the user's request. Search remains on the right and the freed leading space is used by the section title. No other approved UI component was redesigned.

## Changed files

- `android/core/designsystem/src/main/java/dev/dariel/localmusic/core/designsystem/Components.kt` — removed the menu callback and navigation icon from `LocalMusicTopBar`.
- `android/feature/library/src/main/java/dev/dariel/localmusic/feature/library/LibraryScreen.kt` — stopped providing a drawer-open action to the top bar.
- `docs/DESIGN_SYSTEM.md` — documented the no-hamburger top-bar contract.
- `docs/UI_VISUAL_BASELINE.md` — recorded the user-approved baseline amendment.

## Decisions / assumptions

- Superseded on 2026-12-12: the navigation drawer and its edge-swipe gesture were permanently removed at the user's request. Scan music, permission help, and About remain in Settings; playlist creation remains on the Playlists `+` action.
- The top-bar height, orange color, title styling, search action, and inset behavior remain unchanged.

## Verification

- `ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk; gradlew :app:assembleDebug lintDebug` — passed.
- `adb -s 13195704BC015416 install -r android/app/build/outputs/apk/debug/app-debug.apk` — succeeded without uninstalling the existing app.
- Infinix X6880, API 35 — visually confirmed the top bar has the section title on the left, no hamburger, and search on the right; `artifacts/device/top-nav-no-hamburger.png` records the result.
- Device `font_scale` remained `0.85` before and after installation.
- Package `firstInstallTime` remained `2026-11-27 23:15:45`; only `lastUpdateTime` changed, confirming an in-place update.

## Risks / blockers

- None known.

## Next owner / next task

- Continue offline-MVP reliability work without changing the amended visual baseline.
