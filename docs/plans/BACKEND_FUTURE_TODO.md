# Future Backend TODO — Explicitly Deferred

**MVP contains no server-side backend.** The local Kotlin data layer is tracked separately in `DATA_TODO.md`.

## Do not implement before MVP release / explicit scope change

- [ ] BE-F01 Evaluate whether optional personal cloud locker solves a validated user need.
- [ ] BE-F02 Rights and privacy review for user music upload, storage, sharing and retention.
- [ ] BE-F03 Draft opt-in authentication, API contracts and offline-conflict resolution.
- [ ] BE-F04 Compare object storage options, lifecycle limits, quotas and cost.
- [ ] BE-F05 Design encrypted transport/storage, signed URLs and abuse prevention.
- [ ] BE-F06 Design account deletion, user export and explicit consent controls.
- [ ] BE-F07 Prototype with personal/rights-cleared sample audio only after approval.
- [ ] BE-F08 Consider future multi-device app sync without weakening offline playback.

**Potential stack only:** Kotlin/Ktor or Node.js/TypeScript server + PostgreSQL + object storage, chosen by a future ADR. No backend code in this planning pack.
