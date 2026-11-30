# Frontend Skill Workflow — Agent Agnostic

## Purpose

Use the user's locally installed **frontend skill / frontendskill** as the design quality workflow for this native Android project's **Jetpack Compose UI**. Do not assume the skill was designed for React/HTML; translate design principles to Compose while keeping Kotlin-only implementation.

## Mandatory discovery before UI work

1. Inspect the current agent's available installed skills/commands and local skill directories, using only machine-supported commands.
2. Locate a skill named `frontend`, `frontendskill`, `frontend-design`, or equivalent; **read its actual SKILL.md/instructions fully**.
3. Record exact path/name/version (if available) in handoff notes.
4. Follow the skill's applicable design steps (visual hierarchy, typography, layout, states, interaction quality, responsive/adaptive behavior); translate output to Compose components and Material3 semantic tokens.
5. If the skill is not installed or incompatible, **do not fabricate tool calls**. Use `docs/DESIGN_SYSTEM.md`, record fallback and proceed with manual UI design review.

## Multi-agent compatibility

- Codex: inspect supported skill registry or local skill files and invoke per Codex documentation.
- Claude Code: inspect available skills/commands and invoke per Claude Code documentation.
- Any other agent: use its skill/command discovery; if no dynamic skill support, read skill instructions as reference where allowed.
- The implementation **must not** import web-only frontend components, React, CSS or Tailwind into the Kotlin app.

## UI delivery contract for each screen

- References to design tokens and at least one design rationale.
- Layout states: default, loading, empty, permission-denied, error, long metadata, no artwork.
- Light/dark variants and 200% font scale checks.
- Component inventory and navigation/interaction notes.
- Compose implementation plan, screenshot previews (when code exists), accessible labels and test IDs.
- Review against original-inspired **feel** but require distinct original branding.

## Workflow

Research internal design references → write wireframe notes → tokens & component map → Compose implementation → emulator screenshots → usability/a11y review → fix → mark TODO done with evidence.

## Prompt for any locally available coding agent

> Read AGENTS.md, docs/DESIGN_SYSTEM.md, and docs/FRONTEND_SKILL_WORKFLOW.md. Discover and read the installed frontend skill before UI work. Design the Android Kotlin Jetpack Compose music library and player to evoke old Google Play Music through orange top bar, tabs, artwork and persistent mini-player, but use original app branding. Deliver default/empty/error/dark/large-text states, accessibility notes and implementation/tests. Do not use React or add cloud dependencies. Update the UI_UX and FRONTEND TODO files with verified evidence.
