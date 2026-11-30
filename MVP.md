# MVP — Offline-First Android Music Player

## Objective

Ship a stable, privacy-respecting, native Android music player that immediately feels familiar to former Google Play Music users while working without internet or accounts.

## Non-negotiables

- Native **Kotlin**, **Jetpack Compose**, **Material 3** with a custom nostalgic design system.
- Local-first: core flows work in airplane mode after device songs are indexed.
- No cloud backend, login, paid music, ads, analytics SDKs or subscription requirements in MVP.
- Playback must continue when app moves to background or screen locks, subject to Android OS rules.
- No copyrighted Google branding or misleading affiliation.
- Accessibility, permission-denial path and predictable state restoration.

## In scope (P0)

| Area | Scope | Acceptance test |
|---|---|---|
| First launch | Intro, clear explanation and just-in-time audio permission | Denial shows useful empty state and retry; no crash |
| Scan | Discover device audio via MediaStore; index metadata and artwork references | New or removed tracks reconcile on rescan; duplicates handled by stable media IDs |
| Library | Songs, Albums, Artists, Playlists tabs; search and basic sorting | Navigating/searching works fully offline |
| Playback | Play/pause, skip, previous, seek, shuffle, repeat off/all/one | Controls affect currently playing media and queue correctly |
| Queue | Play now, play next, add to queue, remove/reorder queue | Queue survives activity recreation; defined behavior after process death |
| Playlists | Create/rename/delete app playlists; add/remove/reorder songs | Playlist operations persist and tolerate files being deleted |
| Favorites | Favorite/unfavorite; favorites collection | Favorites persist and update everywhere |
| Player UI | Persistent mini player, full Now Playing, artwork, metadata, controls | Player reflects the same state in library, notification and lock screen |
| Background | Foreground media playback service, media session and notification/lockscreen support | Audio and controls work with app backgrounded and screen off |
| Settings | Theme light/dark/system; rescan; library counts; app info | Settings persist; no network dependence |
| Design | Orange-accented navigation, typography, album grids, familiar gestures | Meets design checklist and readable at supported font scales |

## Explicitly out of MVP

- Commercial music catalog, radio, paid subscriptions, song store or copyrighted content provision.
- Cloud locker, Google integration, cross-device syncing, account management.
- Streaming, Chromecast, Android Auto, podcasts, live lyrics, advanced equalizer, metadata rewriting, smart AI recommendations.
- iOS, web, desktop.
- Unneeded `INTERNET` permission.

## Release definition of done

1. All P0 tasks complete with traceable acceptance evidence.
2. Playback stable across 60+ minutes of backgrounded device usage and typical interruptions.
3. Airplane mode: scan existing library, browse, edit app playlists, play and search.
4. Permission denial, empty library, corrupted file, deleted file, audio focus loss, headset disconnect and low-memory recovery handled gracefully.
5. Pass accessibility audits for control labels, contrast, and scalable text; no critical UI overflow.
6. No unapproved network calls, secret tokens or third-party copyrighted branding.
7. Signed internal test APK/AAB tested on at least two Android API levels and one physical device.

## Milestones

- M0 Plan + design references and contracts
- M1 Device library discovery and persistence
- M2 Playback core and session integration
- M3 Library, playlist and queue UI
- M4 Nostalgic design polish and settings
- M5 QA and internal release

## Product metric candidates

Time to first playback; scan success; crash-free sessions; resume reliability; search latency (test with 1k/10k songs); battery behavior; offline feature coverage. Establish baselines using real devices; do not invent targets or percentages.
