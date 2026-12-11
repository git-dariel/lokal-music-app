# Android Frontend TODO — Kotlin + Jetpack Compose

**Owner:** Android UI/frontend agent  
**Dependencies:** architecture contracts; UI/UX skill-backed screens.  
**No React / Expo / JavaScript runtime.**

**Visual freeze:** preserve `docs/UI_VISUAL_BASELINE.md`. Reliability work must not redesign the approved shell.

- [x] FE-001 Set up Compose app shell, Material3 customized theme, navigation and lifecycle dependencies. **Acceptance:** debug build and navigation smoke test.
- [x] FE-002 Build design-system components (`OrangeAppBar`, `LibraryTabs`, `SongRow`, `AlbumGridTile`, `MiniPlayer`). **Acceptance:** previews and screen-reader semantics.
- [x] FE-003 Permission onboarding and empty states. **Acceptance:** deny/retry instrumentation path.
- [ ] FE-004 Songs/Albums/Artists/Playlists library with lazy scrolling. **Acceptance:** 1k-song UI fixture remains responsive.
- [ ] FE-005 Album/artist detail, play/shuffle and overflow actions. **Acceptance:** queue ordering follows selected context.
- [ ] FE-006 Local search + persistent recent history across songs, albums, artists, and playlists. **Acceptance:** real-time query changes don't freeze UI; clear/remove and result navigation are device-verified.
- [x] FE-007 Playlist create/rename/delete/add/remove/reorder and favorites. **Acceptance:** repository durability passed on API 35; playlist creation, relaunch persistence, add-from-player, count update, and detail display were device-verified.
- [ ] FE-008 Immersive player, animated no-art vinyl, minimal seekbar, transport, volume/output, collapse gesture, and queue sheet. **Acceptance:** UI mirrors the single media-session state and behavior is device-verified.
- [ ] FE-009 Floating mini-player/navigation visible across applicable routes. **Acceptance:** expand/collapse animation, destination state, insets, and playback state restoration are device-verified.
- [ ] FE-010 Settings with theme, permission help, rescan and about. **Acceptance:** DataStore persistence.
- [ ] FE-011 Light/dark, large text, landscape and tablet-window layout QA. **Acceptance:** UI tests/screenshots and no critical clipping.
- [ ] FE-012 Compose UI tests and performance passes. **Acceptance:** tested semantics, screenshots and user journeys.
- [x] FE-013 Playlist discovery and selection UX. **Acceptance:** Playlists and playlist-detail add actions, searchable full-height song/playlist pickers, full-row checkbox selection, duplicate-safe batch insertion, and add-from-Now-Playing were build-tested and verified in place on the API 35 phone without changing system font/display settings.

**Frontend skill dependency:** follow `docs/FRONTEND_SKILL_WORKFLOW.md` for FE-002 through FE-012 and record design QA.
