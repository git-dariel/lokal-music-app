# Product Requirements Document (PRD)

## Product summary

A native Android music app restoring the familiar experience of a personal, offline music library. The original Google Play Music is visual/interaction inspiration, not an official affiliation.

## Problem

Modern music apps commonly prioritize streaming accounts and recommendations. Users with personal device collections want quick search, simple album browsing, reliable offline playback and clear controls.

## Primary user

Android music listener with owned/local audio files who wants an attractive, fast, privacy-respecting offline player.

## Product principles

1. Music belongs to the user's device; app never requires login.
2. Playback first; browsing should take at most a few interactions.
3. Familiar orange-accented visual feel, with original identity/assets.
4. Accessibility and predictable offline behavior are foundational.
5. No silent data egress or hidden library uploads.

## User stories and acceptance

- As a new user, I can grant music access and see songs grouped by albums/artists; denial leads to an explanatory retry page.
- As a listener, I can start any song, leave the app, lock my phone and still use play/pause/skip.
- As a collector, I can use search and browse by song, album and artist without network.
- As a playlist maker, I can add songs, reorder and save a playlist; edits survive restart.
- As a listener, I can shuffle, repeat and manage the queue; UI and media notification stay in sync.
- As a user with deleted or corrupted songs, I receive an actionable notice and playback skips appropriately.
- As an accessibility user, I can operate all playback actions with TalkBack and enlarged text.

## Functional requirements

| ID | Requirement | P |
|---|---|---|
| FR-01 | Runtime permission education and request | 0 |
| FR-02 | MediaStore discovery and refresh | 0 |
| FR-03 | Songs, Albums, Artists tabs | 0 |
| FR-04 | In-app playlists: CRUD and reorder | 0 |
| FR-05 | Persistent favorites | 0 |
| FR-06 | Fast local search and sorting | 0 |
| FR-07 | Playback, seeking, shuffle, repeat | 0 |
| FR-08 | Persistent playback queue | 0 |
| FR-09 | Media3 media session, notification and lock screen | 0 |
| FR-10 | Mini-player and full player | 0 |
| FR-11 | Light/dark/system and settings | 0 |
| FR-12 | Error/empty/loading states | 0 |
| FR-13 | Recently added / recently played views | 1 |
| FR-14 | Imported playlist formats / full metadata editing | 2 |
| FR-15 | Cloud user library | future |

## Nonfunctional requirements

- **Performance:** asynchronous scans and database writes; scrolling remains responsive for larger libraries; profile instead of claiming numeric results in advance.
- **Reliability:** durable playlist data, proper media interruptions and lifecycle handling.
- **Privacy:** offline-only MVP, minimal permissions, no user tracking, no file uploads.
- **Compatibility:** select exact min/target SDK after toolchain verification; support current Android permission behavior.
- **Accessibility:** semantic labels, color contrast, large text, hit targets, TalkBack focus.
- **Maintainability:** modular boundaries, repository interfaces, testable playback coordination.

## MVP exclusions

Licensing-dependent streaming, radio, music purchase, personal cloud locker, social features, cross-device sync, podcasts, native lyrics syncing, Chromecast and Android Auto.

## Risks and mitigation

- Device vendor background restrictions → service and real-device testing.
- Large libraries/artwork decode memory → paging, thumbnail sizing, lazy loading.
- Deleted/renamed media → reconcile by MediaStore identity, graceful missing-file handling.
- Trademark confusion → original name/icon/brand art.
- Permission model differences → test Android API-specific paths.

## Success / release gates

See `MVP.md` and `docs/TEST_STRATEGY.md`; product metrics established after measurement, never fabricated.
