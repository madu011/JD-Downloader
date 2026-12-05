# Changelog

## 0.5.0-alpha
- Replaced Android Download Manager-only handling with a persistent SQLite queue and app-owned HTTP/HTTPS foreground download service.
- Added per-download pause, resume, retry, and cancel.
- Added safe byte-range resume with response validation and conditional validators.
- Added process-restart queue recovery and app-private partial files.
- Added optional SHA-256 verification, improved filename handling, and collision-safe publishing.
- Added Android Storage Access Framework destination selection and storage information.
- Added adjustable concurrency, progress, speed, ETA, and queue notifications.
- Connected browser downloads to the same queue.
- Added tested link parsing and HTTP range validation.
- Preserved creator credit: Created by Madhuranga Yasanath.
- MEGA remains an official-app/browser handoff; native MEGA downloads are not included.

## 0.4.1-alpha
- Added creator credit to the app screens.
- Updated app version metadata.

## 0.4.0-alpha
- Added integrated browser, basic host-based ad/tracker blocking, and browser download handoff.
