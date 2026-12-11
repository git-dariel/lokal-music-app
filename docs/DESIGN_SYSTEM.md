# Design System — Immersive Local Player

## Direction and reference boundary

Local Music uses the user-supplied player, search, mini-player, and floating-navigation screenshots as internal layout references. The product borrows their hierarchy, density, dark translucent chrome, and media-first presentation without shipping third-party names, logos, screenshots, proprietary artwork, or streaming-only features. It remains an original offline music player.

The frontend guidance used for this pass is `C:\Users\Dariel\.codex\skills\next-shadcn-frontend\SKILL.md`. Only transferable guidance applies: shared tokens and components, strong visual hierarchy, complete UI states, responsive behavior, accessibility, and visual verification. No React, Tailwind, shadcn, or web code is imported.

## Approved visual freeze

As of 2026-11-30, the implemented UI is the approved product baseline. Do not restyle or recompose its colors, density, hierarchy, spacing, component proportions, bottom navigation, mini-player, search, or Now Playing screen during reliability work. Permitted changes are defect fixes, clipping/inset corrections, accessibility semantics, and platform compatibility that preserve the observed appearance. New MVP behavior may use existing tokens and component patterns, but any intentional visual change requires a separate approval. The auditable baseline and device-testing safeguards live in `docs/UI_VISUAL_BASELINE.md`.

## Color roles

The library follows the stored Light, Dark, or System preference, with Dark as the first-run default. The immersive player and search use dark media surfaces in both themes to preserve the reference composition.

| Token | Light | Dark | Use |
|---|---:|---:|---|
| `brand.orange` | `#FF5722` | `#FF5722` | Progress, primary playback, favorite, and focused accents |
| `brand.orangeAccessible` | `#D84315` | `#FF5722` | Orange surfaces carrying white content |
| `surface.base` | `#FAFAFA` | `#09090B` | Library background |
| `surface.content` | `#FFFFFF` | `#141416` | Lists, tabs, and panels |
| `surface.floating` | `#F2131316` | `#F2131316` | Floating mini-player and navigation pill |
| `surface.selected` | `#3B3B3F` | `#3B3B3F` | Selected navigation destination |
| `text.primary` | `#171717` | `#F4F4F5` | Library titles and primary content |
| `text.media` | `#FFFFFF` | `#FFFFFF` | Search/player content over dark media surfaces |
| `text.secondary` | `#6D6D6D` | `#A1A1AA` | Metadata and supporting copy |

Use semantic Material roles outside reference-specific dark media surfaces. White-on-orange chrome uses the accessible orange role. Selected state never relies on color alone.

## Foundations

- Typography: Android system/Roboto with compact 11sp navigation labels, 13–14sp metadata, 15–16sp item titles, and 20–24sp player/screen titles.
- Spacing: 4dp base with 8/12/16/20/24dp composition steps.
- Shapes: 10–18dp media artwork, 32–38dp floating pills, circular transport and utility controls.
- Touch: at least 48dp for every action, with explicit TalkBack labels.
- Motion: stable fade-only player expansion/collapse with fixed internal bounds; continuous linear rotation only for the playing vinyl fallback.
- Artwork: local `content://` artwork through Coil. No network image fetcher and no `INTERNET` permission.

## App chrome

- `LocalMusicTopBar`: compact 56dp orange library bar with a left-aligned section title, no hamburger action, and search on the right. System status-bar insets are consumed once; no duplicate top gap. The library shell has no navigation drawer or edge-swipe drawer gesture; Scan Music, permission help, and About remain explicit Settings actions.
- `ContextTabRow`: semantic surface with orange selection indicator. Songs exposes All and Favorites only.
- `LocalMusicBottomBar`: floating 76dp dark translucent pill, subtle light border, and five local destinations. The active destination uses one large rounded bubble behind both its enlarged icon and label, matching the approved reference hierarchy. It respects the system navigation inset.
- `MiniPlayer`: 72dp dark floating pill immediately above navigation, with artwork, title, artist, play/pause, and next.
- The mini-player and bottom bar remain visible on library, details, and search, then fade away on Now Playing.

## Components

- `MediaArtwork(uri, contentDescription, modifier, shape)` loads local art and renders the original fallback when unavailable.
- `SongRow`, `AlbumGridTile`, `ArtistRow`, and `PlaylistRow` retain dense local-library layouts and immutable callback APIs.
- `MinimalSeekBar(positionMs, durationMs, onSeek)` is a slim volume-style track with a 14dp draggable thumb. Tap and drag both seek; no synthetic waveform is shown.
- `PlaybackTransport` owns previous, play/pause, and next semantics and accepts a surface-appropriate content color.
- `VinylOrArtwork` shows embedded artwork when available. Otherwise it draws a neutral vinyl that rotates only while playback is active and resumes from its retained angle.
- `SongSelectionSheet` is a full-height searchable song picker. Every result is a full-row target with a checkbox; existing playlist members are visibly disabled, and the pinned action area reports the selection count.
- `PlaylistSelectionSheet` is a full-height searchable playlist picker. It shows a playlist icon, name, song count, and checkbox for every row, keeps actions pinned for long lists, and provides a visually distinct New playlist action.

## Screen hierarchy

- Songs: compact app bar, All/Favorites tabs, dense track list, floating player chrome.
- Albums: adaptive art grid; detail uses an artwork/gradient hero, floating play action, and numbered tracks.
- Artists: compact rows; detail uses an art-led hero, shuffle action, and songs.
- Playlists: compact rows, honest empty states, and an orange floating add action above the player chrome. Playlist detail repeats that action for adding songs through the searchable multi-select sheet. Add-from-player uses the playlist picker rather than an ambiguous text-only dialog.
- Search: black media surface, rounded dark input with “Artists, Songs, Albums and More,” persistent recent searches, Clear/remove actions, and immediate local song/album/artist/playlist results.
- Now Playing: edge-to-edge artwork-derived blurred backdrop or neutral fallback, drag handle, source label, large artwork/vinyl, metadata, favorite/overflow, minimal seek control, elapsed/remaining time, transport, system volume, audio settings, queue, and output label. Unsupported lyrics or “Best Part” metadata is not fabricated.
- Bottom navigation is hidden while Now Playing is expanded. Tap expands; downward swipe or Android back collapses without creating a second player.

## Playback context rules

- A song selected from All Songs queues the visible All Songs order.
- A song selected from Favorites queues only the visible favorites.
- A search song result queues only the current matching songs.
- Album, artist, and playlist selections queue only that album, artist, or playlist in its displayed order.
- Missing local files are skipped when playback starts, but saved playlist references remain in Room so user data is not silently deleted.

## Responsive and complete states

- Lists stay single-column; album grids use adaptive cells. Long metadata ellipsizes without displacing controls.
- At 200% app font scale, content may wrap or truncate while 48dp controls remain reachable. System font settings must never be changed for testing.
- Landscape compacts artwork before transport controls. Scrollable surfaces retain the primary actions.
- Library screens cover loading, permission-denied/retry, empty, error, missing artwork, and unavailable media states.
- Reduced-motion users receive platform-managed duration scaling; playback state never depends on animation completion.

## Accessibility, privacy, and IP checklist

- TalkBack labels cover navigation, artwork, playback, seek, favorite, queue, and overflow actions.
- Focus order follows screen content, mini-player, then bottom navigation.
- No cloud, account, streaming, analytics, lyrics service, network artwork, or broad-storage permission is introduced.
- Reference screenshots remain design research only and are never packaged into the app.
