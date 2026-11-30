# Local Music — Offline-First Android Music Player

**Status:** Android MVP development in progress; a buildable local-library and playback vertical slice lives in `android/`.  
**Platform:** Android first; native **Kotlin + Jetpack Compose**.  
**Experience:** An original, modernized music player that evokes the 2013–2020 Google Play Music Android experience without impersonating Google's product.

## Approved UI baseline

The current dark-default orange interface is approved and visually frozen. Preserve its colors, hierarchy, sizing, shared components, floating mini-player/navigation, full-item active navigation bubble, stable fade-only player transition, immersive Now Playing layout, local search, vinyl fallback, and minimal sliders. Only bug, clipping, accessibility, and platform-compatibility fixes may change UI code while keeping the same appearance. Any intentional redesign requires separate user approval. See `docs/UI_VISUAL_BASELINE.md`.

## What this package contains

- `MVP.md` — MVP scope, acceptance criteria, non-goals and release gates.
- `docs/PRD.md` — product requirements, personas, success metrics, user stories.
- `docs/ARCHITECTURE.md` — Kotlin modular architecture, data flow, dependency direction.
- `docs/FEATURES_AND_FLOWS.md` — screens, user journeys, edge cases.
- `docs/DESIGN_SYSTEM.md` — nostalgic-but-modern design language, screen layouts and accessibility.
- `docs/PLAYBACK_AND_LIBRARY.md` — Android audio/media implementation contracts.
- `docs/DATA_MODEL.md` — Room entities, indexing and source-of-truth rules.
- `docs/SECURITY_PRIVACY.md` — permissions, privacy and trademark/IP guidelines.
- `docs/TEST_STRATEGY.md` — automated and device-level quality checks.
- `docs/DECISIONS_AND_ASSUMPTIONS.md` — ADR-style decisions and open questions.
- `docs/FEATURE_PARITY_MATRIX.md` — historical-feature parity vs MVP vs later.
- `docs/FRONTEND_SKILL_WORKFLOW.md` — discovery and use of local frontend design skills, independent of coding agent.
- `docs/plans/MASTER_PLAN.md` and separate workstream TODO files — handoff-ready tasks and dependencies.
- `AGENTS.md`, `CLAUDE.md` — tool-neutral agent coordination instructions.
- `android/README.md` — Android project structure, build commands and current verification status.

## Recommended reading order

1. `MVP.md`
2. `docs/PRD.md`
3. `docs/ARCHITECTURE.md`
4. `docs/DESIGN_SYSTEM.md`
5. `docs/plans/MASTER_PLAN.md`
6. Relevant `docs/plans/*_TODO.md`

## Team / agent workflow

1. Read `AGENTS.md`, core documentation and current workstream TODO.
2. Discover all useful tools/skills **actually installed** on the machine (Codex, Claude Code, other agents, frontend skill, Android SDK, emulators).
3. For any UI task, **read and apply the installed frontend skill** following `docs/FRONTEND_SKILL_WORKFLOW.md` before producing designs or code.
4. Pick one unblocked task; document decisions and assumptions; implement only when development begins.
5. Validate acceptance criteria and add test evidence. Mark a TODO complete **only when verified**.
6. Record a concise handoff (`docs/handoffs/HANDOFF_TEMPLATE.md`).

## MVP at a glance

Fully offline local music library, song/artist/album/playlist browsing, scanning, playback, persistent queue, shuffle/repeat, favorites, background playback, notifications and lockscreen controls, familiar orange-inspired Compose UI. No user account, streaming licenses, external API or backend server required.

## IP and product identity

Do **not** use Google Play Music name, icon, proprietary source code, brand logos or third-party album art as the shipped app's identity. The historic app is a **design reference**; build original branding and visual assets. Personal artwork embedded in users' audio files can be displayed on-device.
