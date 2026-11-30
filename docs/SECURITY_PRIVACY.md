# Security, Privacy and Rights

## MVP privacy contract

All music reading, library views, playlist edits and playback happen locally. No account or remote API. No network permission unless separately justified and explicitly scoped in a later release.

## Permission strategy

- Request audio-library access just in time, with clear purpose.
- Use `READ_MEDIA_AUDIO` on Android 13+ and OS-appropriate legacy read permissions on older supported Android.
- Avoid `MANAGE_EXTERNAL_STORAGE` and broad storage permissions.
- Use MediaStore content URIs, not direct filesystem scraping or hidden APIs.
- Provide meaningful experience when access denied or revoked.

## User data

- Room and DataStore stay in app-private storage.
- No telemetry/analytics by default; optional crash reporting only after a separate privacy decision.
- Do not export user audio files or artwork to third-party services.
- Backup/export feature requires scoped access and explicit user initiation (post-MVP).

## Threat/abuse cases

Unexpected upload, untrusted metadata strings, huge/invalid cover art, malformed audio, dangerous intents, content URI exposure, Android exported components, accidental deletion of physical audio, unauthorized service command access. Mitigate through platform contracts, bounds, explicit intent/export settings, dependency hygiene and fuzz/negative tests.

## Copyright / trademark

The app can take high-level UX inspiration but must ship **distinct original app branding, icon, logo, illustrations and copy**. Do not claim Google affiliation. Do not redistribute copyrighted song catalogs or screenshot assets. Embedded album artwork is shown from users' locally accessible music for personal use, not rehosted.

## Future backend rules

No cloud sync or sharing without explicit opt-in, transport/storage protection, legal rights review, account deletion/export policies and user-visible controls. A `backend` TODO exists as future planning only.
