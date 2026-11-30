# Architecture — Android Offline-First

## Chosen stack

- Kotlin, Jetpack Compose, Material 3 customized theme, Navigation Compose.
- AndroidX Media3 ExoPlayer, `MediaSession`, `MediaSessionService`, `MediaController`.
- Android MediaStore and `ContentResolver` for audio discovery and content URIs.
- Room for app playlists/favorites, scan cache (as needed), preferences via DataStore.
- Kotlin coroutines, `Flow` / `StateFlow`, ViewModel, lifecycle-aware state collection.
- Dependency injection: Hilt preferred, confirm installed compatibility in implementation ADR.
- Gradle Kotlin DSL and convention plugins when project complexity justifies them.

## Component diagram

```mermaid
flowchart TD
  UI[Compose UI + ViewModels] --> DOMAIN[Use cases + repository contracts]
  UI --> CONTROLLER[Media3 MediaController]
  DOMAIN --> LIB[Library repository]
  DOMAIN --> PLAYLIST[Playlist repository]
  LIB --> MEDIASTORE[Android MediaStore]
  LIB --> ROOM[Room cache]
  PLAYLIST --> ROOM
  CONTROLLER --> SERVICE[MediaSessionService + ExoPlayer]
  SERVICE --> CONTENT[ContentResolver / content URIs]
  SERVICE --> SESSION[System media notification / headset / lock screen]
  PREF[DataStore settings] --> UI
```

## Modules (planned)

```text
:app                         // Application, navigation, DI entrypoint
:core:designsystem           // Compose tokens and reusable components
:core:model                  // Song, Album, Artist, Playlist, Queue state
:core:database               // Room entities, DAO, migrations
:core:media                  // MediaStore gateway, metadata/artwork access
:core:player                 // Media3 service, session, controller abstractions
:core:datastore              // Preferences and settings
:feature:library             // Browse, search, artist and album detail
:feature:player              // Mini and Now Playing UI
:feature:playlists           // Playlist management and favorites
:feature:settings            // Settings and permission help
```

Do not over-modularize prematurely: start with boundaries and consolidate low-value modules until build and team needs justify splits.

## Architectural rules

1. UI is a **projection** of state; service/player is authoritative for playback.
2. MediaStore is authoritative for existing device files; Room owns app-defined playlists and favorites. Store content URI/media ID references; reconcile missing items.
3. Do **not** write to arbitrary user audio metadata in MVP.
4. MediaSessionService holds player ownership beyond Activity lifetime. Connect UI through MediaController and lifecycle-aware subscriptions.
5. Use immutable state models, explicit error states, IO dispatchers and cancellation.
6. All library browsing and core playback work without network.
7. Dispatch system controls and UI controls to the same session command path.

## Playback lifecycle

- User selects song → use case determines queue → controller submits media items → service plays using content URIs.
- Media3 service maintains session and appropriate foreground playback notification.
- Headset, Bluetooth, lockscreen, notification and Compose dispatch compatible session actions.
- Audio focus, noisy intents and interruptions follow Media3 recommendations; test varied devices.
- Persist a serializable queue snapshot, current media ID and position when practical. After process death, restore state defensively and do **not** unexpectedly auto-play.

## Background work

- Initial indexing from MediaStore queried off main thread.
- Manual refresh and change observer with debounce; avoid perpetual background scans.
- WorkManager only if a proven deferred indexing requirement arises; not mandatory MVP.

## Future cloud boundary (not implemented)

Optional API and object storage may be added as a separate data source with consent and lawful rights. Never make cloud dependency part of local playback.

## Performance budgets to measure

Cold startup, initial scan by 1k/10k items, scroll performance, player start latency, library search responsiveness, battery use and artwork memory. Record actual measurements in QA artifacts.
