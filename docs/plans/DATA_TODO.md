# Local Data / Library TODO — Not a Server Backend

**Owner:** data/platform agent  
**In-scope:** MediaStore, Room, DataStore; all on device.

- [x] DATA-001 Finalize song/album/artist/playlist IDs and domain models. **Acceptance:** documented identity and deletion behavior.
- [x] DATA-002 Implement API-aware audio permission gate. **Acceptance:** grant/deny/revoke paths tested.
- [ ] DATA-003 Build MediaStore gateway for audio inventory and metadata. **Implementation:** multi-volume stable IDs, Unicode/unknown metadata, and no duration filter are present. **Acceptance remaining:** empty/removable-volume device matrix.
- [ ] DATA-004 Build async indexing/grouping and artwork URI handling. **Implementation:** IO query, deterministic mapper, local artwork URI, and 10k correctness fixture are present. **Acceptance remaining:** measured main-thread/profile evidence.
- [x] DATA-005 Create Room schema for playlists/favorites and migrations. **Acceptance:** v1 schema and in-memory DAO instrumentation tests passed on the API 35 Infinix X6880.
- [x] DATA-006 Implement playlist operations and stable ordering transactions. **Acceptance:** create/rename/delete/add/remove/reorder persistence instrumentation passed; create/add/open persistence was also verified through the phone UI.
- [x] DATA-007 Add local song/album/artist/playlist search and sorting. **Acceptance:** deterministic accent-insensitive search and grouping tests pass.
- [ ] DATA-008 Add rescan/reconciliation of new, changed and missing media. **Implementation:** cancellable observer debounce and unavailable playlist-reference preservation are covered by unit tests. **Acceptance remaining:** real add/remove/rescan matrix.
- [x] DATA-009 Add DataStore theme/library settings. **Acceptance:** theme, bounded search history, and safe playback snapshot survive repository recreation in API 35 device instrumentation.
- [ ] DATA-010 Profile large libraries and artwork memory, optimize only when measured. **Acceptance:** evidence report.
