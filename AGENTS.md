# AGENTS.md — Agent-neutral project instructions

This repo contains a buildable Android implementation under `android/` plus planning and evidence documents. Never claim a task is complete unless actual code and acceptance evidence exist.

## Governing documents

Read `README.md`, `MVP.md`, `docs/PRD.md`, `docs/ARCHITECTURE.md`, `docs/DESIGN_SYSTEM.md`, `docs/plans/MASTER_PLAN.md`, then your specific workstream TODO.

## Tool independence

Use whichever authorized coding assistants and tools are actually available on the current machine, including Codex, Claude Code, other CLI agents, Android Studio and standard local tools. **Never hardcode a particular AI vendor as mandatory.** Discover tool capabilities and choose an appropriate available option. Avoid assuming global skill paths.

## Mandatory UI skill rule

Before any UI/UX exploration, component design, screen coding, CSS-like styling, layout or visual polish: discover and read the locally installed **frontend skill / frontendskill** (if present). Follow `docs/FRONTEND_SKILL_WORKFLOW.md`; document the exact skill path/name used. If missing, follow `docs/DESIGN_SYSTEM.md` and explicitly record the fallback; do not invent a skill invocation.

## Core technical invariants

- Android first; Kotlin + Jetpack Compose; AndroidX Media3 and MediaSessionService; MediaStore; Room; coroutines + Flow; DI chosen via ADR.
- Offline-first and privacy-first. MVP requires no internet or account.
- MediaStore/system content is the authoritative source for actual media files; Room stores app-owned playlists, favorites and metadata cache, not duplicate physical files.
- All audio playback and controls share a single player/service state; no separate Compose-only player.
- Keep UI → domain → data dependency direction; platform APIs behind interfaces where appropriate.
- No broad storage permissions without policy-backed justification; use current Android audio permission practices.
- App must not impersonate Google, copy brand assets, or redistribute recordings without rights.

## Workstream ownership

- UI/UX: design system, flow mockups, states, accessibility — `UI_UX_TODO.md`.
- Android frontend: Compose screens, navigation, presentation state — `FRONTEND_TODO.md`.
- Playback: Media3 player, media sessions, audio focus — `PLAYBACK_TODO.md`.
- Library/data: MediaStore, Room, indexing/search — `DATA_TODO.md`.
- Backend/cloud: **none in MVP**; future architecture only — `BACKEND_FUTURE_TODO.md`.
- QA/security: tests, privacy, device matrix — `QA_SECURITY_TODO.md`.
- Release: build signing, packaging, observability — `RELEASE_TODO.md`.

## Task discipline

1. Choose an unchecked TODO with satisfied dependencies.
2. State affected modules/files and scope; do not silently expand scope.
3. Produce small reviewable changes with test coverage.
4. Run relevant checks and record outcomes; mark checkbox only after acceptance criteria met.
5. Update docs/ADR when architecture or behavior changes.
6. Handoff per `docs/handoffs/HANDOFF_TEMPLATE.md`: task, files, decisions, tests, risks, next owner.

## Safety, privacy and quality

Do not upload or index personal audio to external services without explicit informed consent. Do not request all-files access for convenience. Do not add commercial streaming, tracking or network dependencies to MVP. Avoid arbitrary background rescans when battery-costly.
