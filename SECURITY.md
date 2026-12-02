# Security Policy

## Supported Versions

Only the latest build on `main` (and the `latest-apk` GitHub Release) receives active fixes and dependency updates.

## Secret & Signing Hygiene

- Never commit `.env`, `local.properties`, `debug.keystore`, or any API keys (`GEMINI_API_KEY`, `NVIDIA_API_KEY`, `FIREBASE_APPCHECK_DEBUG_TOKEN`) to the repository.
- GitHub Actions builds inject optional keys solely via **Repository Secrets** (`NVIDIA_API_KEY`, `GEMINI_API_KEY`, `DEBUG_KEYSTORE_BASE64`).
- Firestore security rules are verified against [firestore.rules](firestore.rules) and [firestore.test.js](firestore.test.js).

## Reporting a Vulnerability

Please do **not** open a public GitHub issue for sensitive security findings or leaked credentials.
Use **GitHub Security Advisories** (`Security → Advisories → Report a vulnerability`) on `Y900K/pss` to report issues privately.
