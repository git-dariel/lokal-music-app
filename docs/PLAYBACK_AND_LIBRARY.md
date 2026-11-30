# Playback and Library Contracts

## Local file discovery

- Use `MediaStore.Audio.Media` through `ContentResolver` to find device-indexed audio.
- Require appropriate permissions based on OS version (`READ_MEDIA_AUDIO` on Android 13+; legacy read permission where applicable).
- Query audio content URI, ID, title, artist, album, album ID, duration, track number, date added and available content metadata.
- Prefer content URIs over raw filesystem paths.
- Be deliberate about short sounds/voice recordings: provide an audio-duration filter or excluded folders as future configurable behavior; do not silently lose valid songs.
- Album art: load via appropriate content art URI / embedded metadata where available, cache efficiently, fallback to original geometric artwork.
- Reconcile incremental scans without wiping playlists/favorites.

## Stable references

Use `(volume, mediaStoreId)` or canonical content URI as media identity and handle deletion/re-index changes gracefully. Do not assume MediaStore IDs survive all storage migrations; document recovery fallback if introduced.

## Playback engine

- AndroidX Media3 ExoPlayer inside `MediaSessionService`.
- Single player instance; app UI uses `MediaController` tied to session.
- Use supported Media3 playlist operations for enqueue/reorder/shuffle/repeat.
- Foreground media playback permissions and notification behavior must match the current targeted Android SDK. Verify manifest declarations at implementation time, including media playback service type and relevant foreground service permissions.
- Favor Media3-provided media notification integration rather than custom competing state.

## Queue rules

- Tapping Song X in Album Y enqueues tracks from the active Album Y view in visible sort order, starting at X.
- 'Play Next' inserts immediately after current track.
- 'Add to Queue' appends unless currently active queue is empty.
- Remove current: advance to next available track; clear player gracefully at end.
- Repeat Off/All/One and shuffle reflected in player state and UI.
- Persist queue identifiers, index, position as a best-effort restart snapshot. No unexpected auto-resume on process recreation.

## Interruptions

Media focus, transient call, noisy output, Bluetooth disconnect, headphones removal, app background, task removal, service lifecycle, sleep mode, invalid URI and audio decoder failure must be tested on emulators and physical devices.

## Audio format contract

Playback support depends on Android device decoders and Media3 configuration. Never promise universal lossless/ALAC support without testing decoder compatibility. MVP: standard local formats supported by target devices, starting with MP3/AAC; FLAC should be validated where supported.

## Library search

Local search across title, artist, album; case-insensitive normalization; debounced queries and Flow updates. Measure responsiveness on 1k and 10k media-item test corpora.
