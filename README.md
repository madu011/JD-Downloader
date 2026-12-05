# JD Downloader

JD Downloader is an English-only Android download manager prototype with an integrated browser.

## Current app features

- Paste one or more HTTP/HTTPS links into the link grabber
- Add multiple links to the Android download queue
- Import URL lists from a plain-text `.txt` file
- Receive shared links from another app
- Open HTTP/HTTPS links in the integrated JD Browser
- Browse websites with back, forward, reload and home controls
- Basic host-based ad and tracker blocking in the integrated browser (toggle on/off)
- Capture browser file downloads and send them to the Android download queue
- Show each download's status, progress percentage, transferred bytes and estimated live speed
- Use Android Download Manager for background transfer, system notifications and supported automatic retry/resume
- Save files to the public `Download/JD Downloader` folder
- Show available, used and total space for primary shared storage
- Simple animated queue-row entrance

## Build the debug APK

The repository includes `.github/workflows/android.yml`. Open **Actions → Android APK Build → Run workflow** to build the debug APK. The APK is uploaded as an artifact named `JD-Downloader-debug-apk`.

You can also open the repository in Android Studio and build the `app` debug variant.

## Browser privacy and ad blocking notes

- The browser uses Android WebView Safe Browsing where supported, blocks mixed content, rejects SSL certificate errors, disables file/content access and rejects third-party cookies.
- The current blocker uses a small built-in host list. It is a basic tracker/ad-domain blocker, not a full EasyList/AdGuard filter engine; first-party ads, cosmetic hiding and some anti-adblock scripts may still appear.
- JavaScript is enabled for modern websites. Do not enter sensitive credentials on websites you do not trust.

## MEGA download-only status

MEGA upload is explicitly out of scope. The future MEGA module is download-only and is described in [docs/MEGA_FEATURE_MAP.md](docs/MEGA_FEATURE_MAP.md). Planned capabilities include file/folder link parsing, folder preview and selection, persistent jobs, pause/resume/cancel, conservative retry handling, supported resume checkpoints, integrity verification, and crash recovery.

**Native MEGA downloading is not implemented in the current 0.4.0-alpha APK.** When MEGA reports quota exhaustion, the planned behavior is to preserve the job and wait until the service permits the transfer or the user's valid account quota is available. The app will not rotate IPs, proxies, VPN routes, or accounts to evade limits.

## Current limitations

This is an early native Android implementation. It is not a complete JDownloader 2 or MegaBasterd port.

- The Android Download Manager owns normal HTTP/HTTPS transfers. Resume/retry behavior depends on Android and the remote server; the app does not yet implement its own multi-part transfer engine.
- The current build saves to `Download/JD Downloader`; arbitrary SAF folder selection and removable SD-card destination selection are not implemented yet.
- The current UI does not yet expose per-download pause, resume or cancel controls for normal HTTP/HTTPS jobs.
- Host-specific JDownloader plugins, link decryption, captcha workflows and archive extraction are not included.
- The current browser's host list is intentionally small and will need safe updates and testing.
- Successful CI compilation is not the same as real-device runtime testing.

## Language

All in-app text and repository documentation are English-only.

## Creator

Created by **Madhuranga Yasanath**.

