# Approved UI Visual Baseline

**Approved:** 2026-11-30  
**Status:** Visually frozen by user approval

## Protected appearance

Reliability and MVP completion work must preserve:

- dark mode as the first-run default with orange brand accents;
- the current compact orange top chrome and dark content surfaces;
- the floating dark mini-player and bottom-navigation pills;
- the large rounded green-gray active-navigation bubble behind both icon and label;
- the five existing library destinations and their established density;
- the fixed immersive Now Playing composition and fade-only open/close transition;
- the local-artwork treatment, rotating vinyl fallback, minimal seek bar, and minimal volume slider;
- the dark local-search composition and existing shared component proportions.

No Google wordmark, logo, screenshot, bundled proprietary artwork, streaming feature, or copied recording is part of the product.

## Change policy

Allowed without a redesign approval:

- functional wiring that does not recompose the approved shell;
- crash, state, clipping, inset, focus, TalkBack, contrast, and platform-compatibility fixes;
- new MVP dialogs/sheets built from the existing tokens and component language;
- responsive fixes that preserve hierarchy and recognizable proportions.

Requires separate user approval:

- new palette, typography scale, navigation treatment, player hierarchy, component shape language, or motion direction;
- moving, adding, or removing persistent shell elements for aesthetic reasons;
- replacing the current dark-default presentation.

## Physical-device safeguards

- Never change the physical phone's font scale or display size. The last observed Infinix X6880 font scale is `0.85`.
- Never uninstall the app for routine testing.
- Update the physical phone only with `adb install -r`.
- Never run `connectedDebugAndroidTest` on the personal phone because test orchestration may reset or remove app state.
- Run destructive, permission-matrix, 200% font, display-size, and process-death automation on emulators or Compose previews.

## Evidence

The approved implementation and physical-device checks are recorded in:

- `docs/handoffs/2026-11-30-immersive-player-search-refresh.md`
- `docs/handoffs/2026-11-30-player-layout-stability-fix.md`

Future handoffs must explicitly state whether the protected appearance remained unchanged.
