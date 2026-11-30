# Local Data / Library TODO — Not a Server Backend

**Owner:** data/platform agent  
**In-scope:** MediaStore, Room, DataStore; all on device.

- [x] DATA-001 Finalize song/album/artist/playlist IDs and domain models. **Acceptance:** documented identity and deletion behavior.
- [x] DATA-002 Implement API-aware audio permission gate. **Acceptance:** grant/deny/revoke paths tested.
- [ ] DATA-003 Build MediaStore gateway for audio inventory and metadata. **Implementation:** multi-volume stable IDs, Unicode/unknown metadata, and no duration filter are present. **Acceptance remaining:** empty/removable-volume device matrix.
- [ ] DATA-004 Build async indexing/grouping and artwork URI handling. **Implementation:** IO query, deterministic mapper, local artwork URI, and 10k correctness fixture are present. **Acceptance remaining:** measured main-thread/profile evidence.
- [ ] DATA-005 Create Room schema for playlists/favorites and migrations. **Implementation:** v1 schema and in-memory DAO instrumentation tests are present. **Acceptance remaining:** execute instrumentation on emulator.
- [ ] DATA-006 Implement playlist operations and stable ordering transactions. **Implementation:** create/rename/delete/add/remove/reorder repository is present. **Acceptance remaining:** persistence instrumentation and UI integration.
- [x] DATA-007 Add local song/album/artist/playlist search and sorting. **Acceptance:** deterministic accent-insensitive search and grouping tests pass.
- [ ] DATA-008 Add rescan/reconciliation of new, changed and missing media. **Implementation:** cancellable observer debounce and unavailable playlist-reference preservation are covered by unit tests. **Acceptance remaining:** real add/remove/rescan matrix.
- [ ] DATA-009 Add DataStore theme/library settings. **Implementation:** theme, bounded search history, and safe playback snapshot codecs are present with corruption/round-trip tests. **Acceptance remaining:** restart persistence instrumentation.
- [ ] DATA-010 Profile large libraries and artwork memory, optimize only when measured. **Acceptance:** evidence report.
