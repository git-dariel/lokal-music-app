# CLAUDE.md

Agent entrypoint for Claude Code or any assistant that reads this filename. **`AGENTS.md` is the canonical instruction file** and takes precedence over this summary.

1. Read `AGENTS.md` and `README.md`.
2. Use `docs/plans/MASTER_PLAN.md` and the workstream TODO; do not start implementing tasks that are blocked.
3. Use the locally installed frontend skill for every UI/UX task, if discoverable; see `docs/FRONTEND_SKILL_WORKFLOW.md`.
4. Respect Kotlin, Compose, Media3, MediaStore, Room and offline-first constraints.
5. Log decisions, verification and handoffs; do not mark documentation-only planning as completed implementation.

No specific AI agent, model, or vendor is required for this project.
