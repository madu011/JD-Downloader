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

## MEGA integration status

MEGA file/folder links are not downloaded natively yet. The next milestone is a separate Android-native MEGA integration with link parsing, folder listing, persistent jobs, pause/resume/cancel, retry scheduling and integrity checks, implemented independently against supported MEGA interfaces. When MEGA reports that transfer quota is exhausted, the app will preserve the job and wait for the service's quota reset or the user's valid account quota. It will not rotate IP addresses or proxies to evade transfer limits.

## Current limitations

This is an early native Android implementation. It is not a complete JDownloader 2 or MegaBasterd port.

- The Android Download Manager owns normal HTTP/HTTPS transfers. Resume/retry behavior depends on Android and the remote server; the app does not yet implement its own multi-part transfer engine.
- The current build saves to `Download/JD Downloader`; arbitrary SAF folder selection and removable SD-card destination selection are not implemented yet.
- The current UI does not yet expose per-download pause, resume or cancel controls.
- Host-specific JDownloader plugins, link decryption, captcha workflows and archive extraction are not included.
- The current browser's host list is intentionally small and will need safe updates and testing.

## Language

All in-app text and repository documentation are English-only.
