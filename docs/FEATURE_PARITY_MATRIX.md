# Google Play Music Historical Feature Parity Matrix

This is a **planning comparison**, not a claim that all historical features existed in every app version or country. Google Play Music evolved over time.

Legend: **MVP**, **P1**, **P2**, **Not planned / rights required**.

| Historical / related feature | Status | Notes |
|---|---|---|
| Local device audio playback | MVP | MediaStore + Media3 |
| Songs / Albums / Artists | MVP | Main navigation |
| Genres | P1 | Metadata quality varies |
| Playlists | MVP | App-owned playlists |
| Thumbs Up collection | MVP | Favorites equivalent |
| Search music library | MVP | Offline |
| Album cover display | MVP | Embedded/local artwork |
| Play/pause/skip/seek | MVP | Full controls |
| Shuffle and Repeat | MVP | Media3 |
| Play Next / Add to Queue | MVP | Unified queue |
| Mini-player / Now Playing | MVP | Familiar layout |
| Background / notification controls | MVP | MediaSessionService |
| Lock screen / Bluetooth transport | MVP | Media session |
| Downloaded-only filtering | MVP* | All indexed tracks are local in offline MVP |
| Recently added / recently played | P1 | Metadata/history |
| Sorting modes | MVP | Simple first set |
| Edit song metadata | P2 | Avoid unsafe file writes |
| Equalizer | P1 | Native/device compatibility |
| Sleep timer | P1 | Modern enhancement |
| Gapless/crossfade | P1 | Modern enhancement |
| Lyrics | P2 | Licensing and local sources |
| Instant Mix / recommendations | P2 | Start with on-device deterministic rules |
| Podcast directory/player | P2 | Independent feature and data source |
| Google Cast / Android Auto | P2 | Integration and testing |
| Upload 50,000 songs to cloud | P2, re-scoped | User-owned cloud locker; requires backend/storage |
| Cloud music sync | P2 | Consent and privacy design |
| Google Play purchased songs | Not planned | Google Play Music store discontinued |
| Google All Access commercial streams | Rights required | Licensing/provider needed |
| Commercial radio stations | Rights required | Licensing/provider needed |
| Song/album purchases | Rights required | Store and licenses needed |
| Google accounts / Google branding | Not planned | Distinct product identity |

*All playable songs are local, so 'downloaded only' is not a meaningful separate filter at MVP launch.*
