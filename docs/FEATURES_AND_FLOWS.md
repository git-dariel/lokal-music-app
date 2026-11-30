# Features and User Flows

## Primary screens

1. Welcome / permission
2. Library: Songs, Artists, Albums, Playlists
3. Search
4. Album detail
5. Artist detail
6. Playlist detail / edit
7. Persistent mini-player
8. Full-screen Now Playing
9. Playback queue
10. Settings

## Flow A — First launch

Install → welcome → explain audio permission → request platform appropriate permission → MediaStore scan → index and group songs → library (or empty state). If denied: visible permission rationale and retry; no settings dead end.

## Flow B — Play a song

Library or search → tap song → produce queue based on active list ordering → MediaController → MediaSessionService → playback → mini-player / notification / lockscreen update. Lock screen or minimize → audio continues.

## Flow C — Album and artist browse

Album/Artist tab → open detail → Play / Shuffle / track action → consistent queue. Missing album art uses generated safe placeholder (not third-party downloaded art).

## Flow D — Playlist editing

Playlists → create named playlist → Add songs → reorder or remove → persist via Room. Playlist deletion prompts confirmation; removal from playlist never deletes physical audio.

## Flow E — Queue

Tap Now Playing queue → see order → drag reorder, remove, play next; queue action updates Media3 playlist. Track disappears: mark unavailable or skip with transient message.

## Flow F — Favorite

Favorite track from row/Now Playing → persist in Room → all views update. Favorites collection appears in playlists/library as an app-defined collection.

## Flow G — Refresh and library change

Rescan → query MediaStore → upsert changed metadata → remove stale references from browse results while preserving playlist entries as unavailable placeholders where practical → show scan summary.

## Error states

- No tracks: message and optional rescan; never imply permission denied if permission granted.
- Permission denied: rationale and retry/system settings guidance as appropriate.
- Corrupt or unsupported file: skip with recoverable error; do not crash playback service.
- Audio focus lost / phone call: pause or duck per Media3 behavior.
- Wired headset removed / Bluetooth disconnected: pause per platform behavior and user safety.
- Process death: restore library, playlists and queue snapshot without surprise playback.
- Long list: virtualized rendering, asynchronous artwork decode, cancel obsolete searches.

## Navigation principle

A music control must always be reachable within one tap from library via mini-player when playback exists.
