# Decisions and Assumptions (ADR log)

## ADR-001 — Kotlin native, not React Native

**Accepted:** Android-first **Kotlin + Jetpack Compose** is the user-selected platform and UI approach. Media3 and platform media integrations benefit from native support. Revisit multiplatform only after Android release.

## ADR-002 — Offline-only MVP

**Accepted:** No backend server, user accounts, cloud syncing, internet requirement, licensed streams or subscription catalog in MVP. Any future cloud work remains separate.

## ADR-003 — Media3 player owner

**Proposed/strong preference:** `MediaSessionService` + ExoPlayer owns live playback state; Compose observes/controls via MediaController. Validate APIs against installed library versions when development starts.

## ADR-004 — MediaStore and Room boundaries

**Proposed:** MediaStore for files; Room for playlists/favorites and optional caches. Avoid duplicating audio files or requesting all-files access.

## ADR-005 — Historical inspiration, original branding

**Accepted:** Evoke the orange Google Play Music aesthetic via layout/design values, but create an original legal product identity. No use of Google's app name/logo in shipped branding.

## ADR-006 — Agents and frontend skill

**Accepted:** All locally available supported coding agents may participate; no mandatory Codex. Discover/read local frontend skill before UI tasks; use documented fallback if absent.

## Open decisions (do not block planning)

- Final public app name and new icon.
- Min/target SDK after checking SDK/tooling and current Play policy.
- DI framework selection after version compatibility check.
- Whether to add a genre tab and recently-added collection within MVP after usability validation.
- How aggressive automatic MediaStore rescan should be.
- Which optional audio formats to promise after physical-device testing.
- Whether to support scoped user-selected music folders in first release.

## Decision updates

For any change, add a new ADR entry: status, context, options, chosen option, implications, date, owner and test impact.

## ADR-007 — Initial Android implementation baseline

**Accepted 2026-11-27:** Use the working name **Local Music**, application ID `dev.dariel.localmusic`, `minSdk 24`, `targetSdk 36`, compile SDK 37.2, Hilt, and the modular structure documented in `docs/ARCHITECTURE.md`. Compile SDK 37.2 is build-time only and is required by the selected stable Compose/AndroidX artifacts; target SDK remains 36.

**Identity:** A song is referenced by `(MediaStore volume name, MediaStore ID)` and serialized as `volume:id`. MediaStore remains authoritative for files. Room version 1 owns playlists, ordered playlist references, and favorites. Missing MediaStore items remain valid app-owned references until reconciliation/UI behavior is completed.

**Verification impact:** Build, lint, JVM tests, Compose navigation/permission tests, and manifest checks are required before foundation tasks are complete. Background playback and queue behavior still require dedicated audio tests before their TODOs can be checked.
