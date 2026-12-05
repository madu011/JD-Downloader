# JD Downloader

**Created by Madhuranga Yasanath**

Independent Android download manager with an integrated browser and persistent HTTP/HTTPS download queue.

## Version 0.5.0-alpha

### Download manager
- Paste one or multiple direct HTTP/HTTPS file links.
- Import URL lists from plain-text files (maximum 2 MiB).
- Accept shared links from other Android apps.
- Resolve redirects, filenames, MIME types, and common extensions.
- Keep download records in a persistent SQLite queue.
- Pause, resume, retry, and cancel each download.
- Resume partial downloads only after validating a server byte-range response and its `Content-Range`.
- Save partial data privately across process restarts.
- Show progress, bytes, speed, and estimated time remaining when available.
- Optional SHA-256 verification for completed files.
- Configure ordinary concurrent downloads from 1 to 5.
- Background transfer notification through an Android foreground service.

### Browser
- Integrated WebView browser.
- Capture file downloads into the same persistent queue.
- Optional compact host-based ad/tracker blocking list.
- Safe Browsing where supported, third-party cookies disabled, mixed content blocked, local file/content access disabled, and SSL errors rejected.
- The blocker is not a full EasyList/AdGuard filter engine.

### Storage
- Default destination: `Download/JD Downloader`.
- Select another writable folder through Android Storage Access Framework, including supported SD-card locations.
- Show storage capacity where Android exposes the information.

### MEGA
The MEGA tab detects public MEGA links and opens them in the official MEGA app or browser. **Native MEGA downloads are not part of this build.** They require official SDK integration and testing against MEGA's supported Android APIs. The app does not rotate IPs, proxies, VPNs, or accounts to evade transfer limits. When MEGA denies a transfer because its allowance is exhausted, use the provider's permitted wait/account options.

## Background execution limits
This release uses a foreground `dataSync` service for HTTP/HTTPS transfers. Android 15+ limits `dataSync` foreground services to six hours per app per 24-hour period. On service timeout the app pauses and checkpoints transfers; reopen and resume when Android permits. A future release should move long transfers to Android User-Initiated Data Transfer Jobs (UIDT) where supported.

## Important limitations
- Direct HTTP/HTTPS downloads only; no JDownloader 2 plugin ecosystem, CAPTCHA workflow, or host-link decryption service.
- Resume depends on the remote server supporting byte ranges and reliable file validators.
- CI compilation and unit tests do not replace testing on a physical Android device, including OEM battery controls, storage permissions, network interruption, and long transfers.
- Native MEGA SDK downloading is not implemented.

## Build
GitHub Actions reconstructs the verified source bundle from `.source/parts/`, verifies its SHA-256, runs JVM unit tests, builds the debug APK, and publishes the artifact `JD-Downloader-debug-apk`.

The complete source bundle is available as `JD-Downloader-0.5.0-source.tar.xz` in this project handoff. To reconstruct from repository parts manually:

```sh
cat .source/parts/*.b64 | base64 --decode > JD-Downloader-0.5.0-source.tar.xz
sha256sum -c JD-Downloader-0.5.0-source.tar.xz.sha256
tar -xJf JD-Downloader-0.5.0-source.tar.xz
```

Package: `com.madhuranga.jddownloader`  
Minimum Android: 8.0 (API 26)

All in-app UI and repository documentation are in English. JD Downloader is not affiliated with JDownloader or MEGA.
