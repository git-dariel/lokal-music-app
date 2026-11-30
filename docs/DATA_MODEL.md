# Local Data Model (Proposed)

## Ownership model

- **MediaStore** owns the real music-file inventory.
- **Room** owns app-created playlists, playlist membership, favorites, optional recently played and cache.
- **DataStore** owns app preferences.
- **MediaSessionService** owns live playback state.

## Proposed domain models

```text
SongRef { mediaStoreVolume, mediaStoreId, contentUri }
Song { ref, title, artistName, albumId, albumName, durationMs, trackNumber,
       dateAdded, artworkUri?, mimeType?, availability }
Album { albumId, title, artistName, songs, artworkUri? }
Artist { artistKey, displayName, albums, songs }
Playlist { id(UUID), name, createdAt, updatedAt, orderedTrackRefs }
Favorite { songRef, favoritedAt }
PlaybackSnapshot { orderedTrackRefs, currentIndex, positionMs, repeatMode, shuffleEnabled }
AppSettings { themeMode, sortModes, lastScanTime, libraryView }
```

## Suggested Room tables

- `playlists(id PK, name, created_at, updated_at)`
- `playlist_tracks(playlist_id FK, position, media_volume, media_id, content_uri, added_at)`
- `favorites(media_volume, media_id, content_uri, created_at)`
- `recent_plays(id, media_volume, media_id, played_at)` — optional later phase
- `media_cache(...)` — optional performance optimization; not authoritative

## Data migration rules

- Define Room migrations from the first schema version.
- Protect user-created playlists and favorites across refreshes.
- Use transactions for reordering and multi-item updates.
- Preserve missing track references with unavailable state where feasible; don't delete entire playlists when music disappears.
- Avoid storing raw audio bytes in Room.

## Search and grouping

Group MediaStore records by stable album/artist keys with handling for Unknown Artist and compilation metadata. SQLite/Room cache can accelerate large libraries after profiling; avoid redundant mirroring until justified.

## Testing

Verify schema migration, duplicate filenames across folders, SD card changes, track deletion, playlist reordering and Unicode metadata.
