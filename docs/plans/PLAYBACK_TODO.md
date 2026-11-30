# Media Playback TODO — Kotlin / Media3

**Owner:** audio/platform agent  
**Dependencies:** service contract, current Media3 SDK compatibility, data-domain IDs.

- [x] PB-001 Verify target SDK and current Media3 service/foreground manifest requirements. **Acceptance:** validated configuration notes.
- [ ] PB-002 Implement ExoPlayer owned by MediaSessionService. **Acceptance:** play continues without Activity.
- [ ] PB-003 Expose single MediaController-based player interface and reactive state. **Acceptance:** library, mini-player and Now Playing agree.
- [ ] PB-004 Play/pause/next/previous/seek and media-item error handling. **Acceptance:** unit/instrumentation tests.
- [ ] PB-005 Queue append, play next, reorder, remove and clear. **Implementation:** controller commands and deterministic queue tests are present. **Acceptance remaining:** MediaController integration/device verification.
- [ ] PB-006 Shuffle/repeat off/all/one and correct UI state. **Acceptance:** all modes covered by tests.
- [ ] PB-007 Audio focus, phone interruption, noisy/headset unplug and Bluetooth disconnect. **Acceptance:** device matrix pass.
- [ ] PB-008 Notification, lockscreen and external media controller commands. **Acceptance:** controls work in background.
- [ ] PB-009 Persist safe last-queue snapshot and position. **Implementation:** missing IDs are discarded, current item is remapped, and restore is paused. **Acceptance remaining:** process-death device test.
- [ ] PB-010 Test corrupt/unsupported/deleted audio and repeated rapid skips. **Implementation:** failed-item recovery skips known failures and stops when all items fail, with unit tests. **Acceptance remaining:** corrupt-media and rapid-skip device test.
- [ ] PB-011 Measure playback startup and long-running reliability on physical device. **Acceptance:** evidence logged.
