# Changelog

## 0.6.0-alpha
- Added in-app GitHub release updater with numeric version checks and auto-download on unmetered networks.
- Added metered-data confirmation, trusted-host and release-tag checks, APK package/version/size/SHA-256 verification.
- Added Android PackageInstaller session and unknown-source permission flow; the system installer asks the user to approve.
- Added permanent release signing configuration and signed GitHub Release workflow.
- Improved automatic retry after failed update checks and rejected malformed latest release metadata.
- Added updater unit tests and signing migration documentation.
- Preserved creator credit: Created by Madhuranga Yasanath.

## 0.5.0-alpha
- Added persistent SQLite queue, HTTP/HTTPS background service, per-download pause/resume/retry/cancel, range resume, partial recovery, SHA-256 verification, and SAF destination selection.

## 0.4.1-alpha
- Added creator credit and updated app metadata.
