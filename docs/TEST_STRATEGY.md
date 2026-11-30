# Testing and Acceptance Strategy

## Test layers

1. JVM unit: queue algorithms, library grouping, playlist operations, sort/search normalization, playback reducer logic.
2. Room tests: CRUD, ordering transactions, migrations, missing refs and duplicate content.
3. Instrumentation: MediaStore permission and query handling, service lifecycle, controller-session state, notifications.
4. Compose UI: screen states, navigation, accessibility labels, large-font layouts and dark mode.
5. Device/manual: Bluetooth, headphones, calls, app background, battery restrictions, landscape, storage removal.

## Required scenario matrix

| Scenario | Expected behavior |
|---|---|
| First launch, permission granted | Scan and browse |
| First launch, permission denied | Explanation and retry, no crash |
| Permission revoked in settings | Graceful empty/access state |
| Airplane mode | Scan/browse/play/edit favorites and playlists |
| 0 / 1 / 1,000 / 10,000 items | Correct empty and large-library handling |
| Missing artwork | Original fallback graphic |
| Unicode/very long metadata | No layout overflow or search failure |
| Corrupt/unplayable audio | Error and safe skip |
| File deleted while queued | Safe next track and clear messaging |
| Background + lockscreen | Playback/transport works |
| Headphones disconnected | Expected pause/noisy behavior |
| Phone call interruption | Appropriate audio focus behavior |
| Process killed/restarted | No surprising autoplay; durable data |
| Playlist rename/reorder/delete | Correct persistent updates |
| Screen reader / 200% text | Navigable accessible controls |
| Recent Android foreground-service rules | Compatible manifest/service behavior |

## Test devices

- One physical Android device and at least two API versions/emulator configurations.
- Include current Android version plus an older supported target; fix exact API bounds during implementation.

## Quality gates

No P0 crashes; no data loss in app playlists; no network access in MVP; playback state consistent across UI/service; all P0 requirements traced to tests. Run formatting/lint, compile, unit tests and instrumented test subset before a release candidate.

## Evidence template

Record OS/API/device, build version, scenario, steps, expected, actual, log link (redacted), pass/fail and owner. Never mark complete solely because code exists.
