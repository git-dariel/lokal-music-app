<div align="center">

# Lokal Music

**An offline-first, privacy-first native Android music player.**

[![Platform](https://img.shields.io/badge/Platform-Android%20(API%2024%2B)-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Material 3](https://img.shields.io/badge/UI-Material%203-FF6D00?style=for-the-badge&logo=materialdesign&logoColor=white)](https://m3.material.io)
[![License](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)](LICENSE)

*Inspired by the 2013–2020 Google Play Music Android experience — built from scratch with modern Kotlin, Jetpack Compose, Media3, and Room. Zero internet, zero accounts, zero tracking.*

[Features](#-features) • [Architecture](#-architecture) • [Getting Started](#-getting-started) • [Documentation](#-documentation) • [Contributing](#-contributing)

</div>

---

## Features

- **100% Offline & Privacy-First** — No `INTERNET` permission, no accounts, no analytics, and no cloud dependencies. Your music stays on your device.
- **Immersive Now Playing UI** — Dark-default orange-accented Material 3 interface with full-bleed album art, vinyl fallback, minimal seekbars, and smooth fade transitions.
- **Persistent Mini-Player & Navigation** — Floating mini-player and bottom navigation bar that stay in sync with the active playback session.
- **Media3 Background Playback** — Powered by `MediaSessionService` for reliable background audio, lockscreen controls, notification media controls, and audio focus handling.
- **Smart Local Library** — Indexes device audio via `MediaStore` with fast offline search, sorting, and browsing by **Songs**, **Albums**, **Artists**, and **Playlists**.
- **Playlists & Favorites** — Create, rename, and delete playlists, reorder tracks, and manage favorites persisted locally in `Room`.
- **Queue Management** — Play now, play next, add to queue, and reorder/remove tracks with state restoration.

---

## Architecture

The Android project lives under [`android/`](android/) and follows a clean `UI → Domain → Data` dependency direction:

```text
android/
├── app/                         # Application entry point & navigation
├── core/
│   ├── designsystem/            # Compose theme, colors, typography & shared components
│   ├── model/                   # Domain entities
│   ├── database/                # Room database (playlists, favorites, metadata cache)
│   ├── datastore/               # User preferences
│   ├── media/                   # MediaStore adapter
│   └── player/                  # Media3 MediaSessionService + controller
├── feature/
│   ├── library/                 # Songs, artists, albums, local search
│   ├── playlists/               # Playlist & favorites screens
│   ├── player/                  # Now Playing & queue UI
│   └── settings/                # Theme, rescan & permissions
└── build-logic/                 # Shared Gradle configuration
```

### Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Kotlin |
| **UI** | Jetpack Compose + Material 3 |
| **Playback** | AndroidX Media3 (`MediaSessionService`) |
| **Local Storage** | Room + DataStore + `MediaStore` |
| **Concurrency** | Kotlin Coroutines & Flow |

---

## Getting Started

### Prerequisites

- Android Studio (latest stable) or Android SDK (`minSdk 24`, `targetSdk 36`, `compileSdk 37.2`)
- JDK 17+

### Build & Test

From the `android/` directory on Windows PowerShell:

```powershell
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
.\gradlew.bat testDebugUnitTest lintDebug :app:assembleDebug
```

To install the debug APK on a connected device without wiping data:

```powershell
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## Documentation

| Document | Description |
|---|---|
| [`MVP.md`](MVP.md) | MVP scope, acceptance criteria, and release gates |
| [`docs/PRD.md`](docs/PRD.md) | Product requirements, personas, and user stories |
| [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) | Modular architecture and data flow |
| [`docs/DESIGN_SYSTEM.md`](docs/DESIGN_SYSTEM.md) | Design language, layouts, and accessibility |
| [`docs/UI_VISUAL_BASELINE.md`](docs/UI_VISUAL_BASELINE.md) | Approved visual baseline (visually frozen) |
| [`docs/PLAYBACK_AND_LIBRARY.md`](docs/PLAYBACK_AND_LIBRARY.md) | Media3 & MediaStore implementation contracts |
| [`docs/DATA_MODEL.md`](docs/DATA_MODEL.md) | Room entities and indexing rules |
| [`docs/SECURITY_PRIVACY.md`](docs/SECURITY_PRIVACY.md) | Permissions, privacy, and IP guidelines |
| [`docs/plans/MASTER_PLAN.md`](docs/plans/MASTER_PLAN.md) | Workstream plans and TODOs |

---

## Contributing & Governance

- **License:** Distributed under the [MIT License](LICENSE).
- **Security:** See [SECURITY.md](SECURITY.md) for our privacy guarantees and vulnerability reporting process.
- **Code of Conduct:** Please read [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) before contributing.
- **Agent Guidelines:** See [AGENTS.md](AGENTS.md) for repository invariants and task discipline.

---

<div align="center">

*This project is an original offline music player inspired by classic Android music experiences. It is not affiliated with or endorsed by Google.*

</div>
