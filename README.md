# JD Downloader

**Created by Madhuranga Yasanath**

Android download manager with a persistent HTTP/HTTPS queue, integrated browser, and a separate Seal-style video/audio downloader.

## Current source version: 0.7.0-alpha

- Persistent SQLite queue for direct HTTP/HTTPS downloads, multiple links and TXT import.
- Per-file pause, resume, retry, and cancel; validated HTTP byte-range resume and app-private partial files.
- Speed, progress, ETA, notifications, concurrency controls, optional SHA-256 verification.
- Integrated browser with download capture, basic ad/tracker host blocking, and one-tap page handoff to Video Downloader.
- Video/audio extractor powered by yt-dlp via youtubedl-android: quality selection, MP3 audio-only, optional playlists, FFmpeg merging, foreground progress, cancellation, and saving to Downloads or the chosen SAF folder.
- In-app GitHub release updater verifies `update.json`, APK SHA-256, package name and version code before handing installation to Android. Android still requires user confirmation.
- MEGA public links open through the official MEGA app or browser; native MEGA downloads are not included.

## Video compatibility and responsible use

Video extraction supports sites implemented by the current yt-dlp engine, not every website. Site changes, login-only pages, DRM, region restrictions, and site access controls can prevent downloads. The app does not defeat DRM or access controls and does not strip or erase watermarks. It saves the source-provided file; a watermark remains when it is part of that source. Use this feature only for media you own, have permission to save, or are otherwise allowed to download.

## GitHub Actions

- **Android APK Build** verifies the source archive, runs JVM tests, builds a debug APK and publishes a testing artifact.
- **Publish signed Android release** reconstructs the same source archive, verifies its SHA-256, builds a signed APK, creates `update.json`, and publishes both to GitHub Releases.

Before the first signed release, configure the four repository Actions secrets in [docs/RELEASE_SIGNING.md](docs/RELEASE_SIGNING.md). Keep the private keystore and passwords out of the repository.

## First signed-release migration

Earlier 0.4.1-alpha, 0.5.0-alpha and 0.6.0-alpha debug APKs used temporary CI debug signing certificates. Android cannot update these old builds in place with the permanent release key. The first signed release may require uninstalling an older debug build first; uninstalling clears app-private queue/settings/partial data, but completed files in the public Downloads folder remain. Every future signed release must reuse the same permanent key.

## Limitations

- The yt-dlp extractor set is broad but not universal; supported sites can change at any time.
- No watermark removal, DRM bypass, login/session circumvention, JDownloader 2 CAPTCHA service, or host-specific decryption service is included.
- Native MEGA SDK downloads and MEGA quota circumvention are not implemented.
- Ordinary HTTP resume depends on the server supporting byte ranges and consistent validators. Video downloads may need restarting if Android terminates the foreground service.
- GitHub CI and JVM tests do not replace physical-device testing of background behavior, storage selection, notifications, video compatibility, or OEM battery policies.

Package: `com.madhuranga.jddownloader`  
Minimum Android: 8.0 (API 26)

## Open-source licensing

The app uses `youtubedl-android` and its FFmpeg companion; the combined project is licensed under GPL-3.0. The complete license and third-party notices are included in the source. Redistributions of APKs must comply with the corresponding-source and license requirements. See `LICENSE` and `THIRD_PARTY_NOTICES.md`.

JD Downloader is independent and is not affiliated with JDownloader, yt-dlp, Seal, or MEGA.