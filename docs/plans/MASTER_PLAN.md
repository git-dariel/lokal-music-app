# Master Development Plan

**Current phase:** M1/M2 reliability completion on a buildable Android vertical slice. The approved UI is visually frozen.  
**Ownership:** Continue offline-MVP data, playback, QA, and functional integration without redesigning the approved shell.

## Milestone dependencies

```mermaid
flowchart LR
  M0[M0 Docs + Design] --> M1[M1 MediaStore + Room]
  M0 --> M2[M2 Media3 Service]
  M1 --> M3[M3 Compose Library]
  M2 --> M3
  M3 --> M4[M4 UI Polish + Settings]
  M4 --> M5[M5 QA + Release]
```

## Workstreams

| Workstream | File | Depends on |
|---|---|---|
| UI/UX | `UI_UX_TODO.md` | Design principles and feature list |
| Android frontend | `FRONTEND_TODO.md` | UI contracts, repository/player interfaces |
| Local data and discovery | `DATA_TODO.md` | Architecture and permission decision |
| Playback/service | `PLAYBACK_TODO.md` | Architecture and Media3 interfaces |
| Future backend | `BACKEND_FUTURE_TODO.md` | Not active before MVP release |
| QA/security | `QA_SECURITY_TODO.md` | Parallel test design; integration after features |
| Release | `RELEASE_TODO.md` | Complete P0 QA |

## Ordered execution

### M0 — Foundation
- [ ] Finalize original app name and legal-safe icon direction.
- [x] Confirm Android SDK versions, Gradle/Kotlin/Compose/Media3 compatibility from installed toolchain.
- [x] Run frontend skill discovery and produce first UI concepts.
- [x] Finalize repository interfaces and data model.
- [x] Create skeleton Android project and local build checks.

### M1 — Local library
- [x] Implement permissions and baseline MediaStore access.
- [x] Persist favorites and playlists in Room. **DAO and repository instrumentation passed on API 35; playlist create/add/relaunch/detail integration was device-verified.**
- [ ] Reconcile rescans and unavailable media. **Debounce and missing-reference preservation implemented; device rescan matrix remains.**
- [ ] Verify airplane-mode browsing.

### M2 — Audio playback
- [x] Implement baseline Media3 service/session/controller.
- [ ] Queue, seek, shuffle, repeat, focus and system controls. **Queue APIs and deterministic tests added; device/system-control matrix remains.**
- [ ] Persist safe playback snapshot. **Paused restore is implemented; process-death acceptance remains.**

### M3 — UX and feature integration
- [ ] Compose browse/search, album/artist, playlist and player screens.
- [ ] Wire all screens to one media state.
- [ ] Add robust empty/error states.

### M4 — Polish
- [ ] Orange-inspired design QA and original branding.
- [ ] Theme settings, accessibility and responsive layouts.
- [ ] Optimize large library lists and artwork.

### M5 — Internal release
- [ ] Pass full device/audio interruption matrix.
- [ ] Verify no internet permission/calls in release package.
- [ ] Run signing/build/release checklist and gather feedback.

## Parallelism rules

UI/UX can advance with wireframes while data and playback APIs are designed. Compose implementation can use fake repositories/player adapters until real services land. Do not bypass integrated testing or check off future-cloud tasks as MVP.

## Task statuses

Unchecked `[ ]` means not yet verified; checked `[x]` only after tests and a handoff entry. For blocked tasks, append `BLOCKED: reason` and owner. Never mark tasks done based solely on planning documents.
