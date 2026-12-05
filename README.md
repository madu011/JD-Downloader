# JD Downloader

**Created by Madhuranga Yasanath**

Independent Android download manager with an integrated browser and persistent download queue.

## Current version: 0.6.0-alpha

- Multiple direct HTTP/HTTPS links and TXT import
- Persistent SQLite download queue
- Per-file pause, resume, retry, and cancel
- HTTP byte-range resume after validating server response and saved validators
- App-private partial files and process-restart recovery
- Progress, speed, ETA, queue notifications, concurrency (1–5)
- Optional SHA-256 file verification
- Storage Access Framework folder selection, including supported SD cards
- Integrated browser and basic ad/tracker host blocking
- In-app GitHub release updater: numeric version checks, automatic verified download on unmetered networks, metered-data confirmation, APK package/version/SHA-256 verification, then Android PackageInstaller
- Android's own user installation confirmation is always required
- MEGA public links are handed to the official MEGA app/browser; native MEGA downloads are not included

## GitHub Actions

- **Android APK Build** verifies the checked-in source archive, runs JVM tests, builds a debug APK, and publishes a short-lived testing artifact.
- **Publish signed Android release** builds a signed APK, creates matching `update.json` metadata, and publishes both to a GitHub Release.

Before the first signed release, configure the four repository Actions secrets in [docs/RELEASE_SIGNING.md](docs/RELEASE_SIGNING.md). A private signing-key backup bundle is supplied separately; never commit it or publish it.

## First signed-release migration

Earlier 0.4.1-alpha and 0.5.0-alpha debug APKs used different temporary CI signing certificates. Android cannot update those old builds in place with the new permanent release key. Uninstall an earlier debug build before installing the first signed release. This clears private queue/settings/partial data, but completed files in the public Downloads folder remain. Every future release must reuse the same permanent key.

## Limitations

- No JDownloader 2 plugin ecosystem, host-specific decryption, or CAPTCHA workflows.
- Resume depends on the remote HTTP server supporting byte ranges and consistent validators.
- Native MEGA SDK downloads and MEGA folder selection inside JD Downloader are not implemented.
- CI and JVM tests do not replace real-device testing for storage permissions, long transfers, OEM battery controls, and installer prompts.
- Android 15+ limits dataSync foreground services to six hours per app per 24 hours; transfers are checkpointed and may need resuming after OS timeout.

Package: `com.madhuranga.jddownloader`  
Minimum Android: 8.0 (API 26)

JD Downloader is independent and not affiliated with JDownloader or MEGA.
