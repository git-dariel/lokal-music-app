# UI/UX TODO — Frontend Skill Required

**Owner:** UI/UX agent/designer  
**Primary spec:** `docs/DESIGN_SYSTEM.md`  
**Rule:** Discover/read locally installed frontend skill before starting tasks; log exact invocation or fallback.

**Approved baseline:** the current interface is visually frozen per `docs/UI_VISUAL_BASELINE.md`. Remaining items are validation and missing functional states, not authorization to redesign approved screens.

## Design foundations
- [x] UI-001 Discover skill and record path/name + applicable checklist. **Acceptance:** handoff cites skill guidance or justified fallback.
- [x] UI-002 Audit the internal historical reference without shipping Google's art. **Acceptance:** design system identifies reusable hierarchy and explicitly excludes copied branding/assets.
- [x] UI-003 Confirm original branding direction and design-token palette. **Acceptance:** semantic light/dark roles, dark immersive media surfaces, and accessible orange accents documented.
- [x] UI-004 Define typography, spacing, corners, iconography and motion. **Acceptance:** reusable token sheet.

## Screen designs
- [x] UI-005 First-launch and permission/empty states. **Acceptance:** denied path and retry designed.
- [x] UI-006 Reference-faithful Songs/Albums/Artists/Playlists/Search shell. **Acceptance:** contextual tabs, five-item floating pill navigation, dark local search, responsive grids/lists, local artwork and floating mini-player validated.
- [ ] UI-007 Artwork-led album and artist detail. **Acceptance:** gradient hero, play/shuffle, numbered tracks, missing artwork and metadata overflow validated.
- [ ] UI-008 Immersive Now Playing + playback queue. **Acceptance:** artwork/neutral backdrop, animated vinyl fallback, collapse gestures, minimal draggable seek bar, volume/output/queue, and labeled transport actions are visually and functionally validated.
- [ ] UI-009 Playlist creation/editing + favorites. **Acceptance:** visible create/add actions; searchable multi-select sheets with full-row targets, checkboxes, counts and long-list behavior; reorder; and destructive action confirmation. **Progress:** create/add pickers are device-verified; full reorder and destructive-action acceptance remains.
- [ ] UI-010 Settings and theme behavior. **Acceptance:** rescan, permission, library counts and About validated; Light/Dark/System persistence and rendering verified.

## QA and handoff
- [ ] UI-011 Create state matrix for light/dark, 200% app text, portrait/landscape, no-artwork/error/empty. Never modify a physical device's system font scale.
- [ ] UI-012 Accessibility check for TalkBack labels, contrast and touch targets.
- [ ] UI-013 Document floating navigation, mini-player, search, animated fallback, minimal seek, and immersive-player acceptance; hand off to `FRONTEND_TODO.md`.
