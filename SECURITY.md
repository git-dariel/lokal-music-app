# Security Policy

## Privacy & Offline Guarantee

Lokal Music is designed to be **100% offline-first and privacy-first**:

- The MVP Android manifest intentionally omits the `INTERNET` permission.
- No user audio files, metadata, playlists, or usage analytics are uploaded or transmitted externally.
- Only standard Android media/audio permissions are requested, with graceful handling when denied.

## Supported Versions

| Version | Supported |
|---|---|
| `main` (active development) | ✅ |

## Reporting a Vulnerability

If you discover a security or privacy issue (for example, unintended data exposure, permission bypass, or unsafe file/URI handling):

1. **Do not** open a public GitHub issue with exploit details.
2. Report it privately via GitHub Security Advisories (**Security → Advisories → Report a vulnerability** on the repository) or contact the maintainer directly.
3. Include steps to reproduce, affected files/modules, and potential impact.

We will acknowledge receipt and work on a fix promptly.
