# JD Downloader

JD Downloader is an English-only Android download manager prototype.

## Current app features

- Paste one or more HTTP/HTTPS links into the link grabber
- Add multiple links to the Android download queue
- Import URL lists from a plain-text `.txt` file
- Receive links shared from another app or opened from a browser
- Show each download's status, progress percentage, transferred bytes and estimated live speed
- Use Android Download Manager for background transfer, system notifications and supported automatic retry/resume
- Save files to the public `Download/JD Downloader` folder
- Show available, used and total space for the primary shared storage volume
- Simple animated queue-row entrance

## Build the debug APK

The repository includes `.github/workflows/android.yml`. Open **Actions → Android APK Build → Run workflow** to build the debug APK. The APK is uploaded as an artifact named `JD-Downloader-debug-apk`.

You can also open the repository in Android Studio and build the `app` debug variant.

## Current limitations

This is an early native Android implementation. It is not a complete JDownloader 2 port.

- The Android Download Manager owns the actual transfer engine. Resume/retry behavior depends on Android and the remote server; the app does not yet implement its own torrent-style chunk engine.
- The current build saves to `Download/JD Downloader`; arbitrary SAF folder selection and removable SD-card destination selection are not implemented yet.
- The current UI does not yet expose per-download pause, resume or cancel controls.
- Host-specific JDownloader plugins, link decryption, captcha workflows, archive extraction and a native MEGA engine are not included.
- MEGA links are not downloaded inside this app yet. Use the official MEGA app/browser for those links.
- MEGA quota limits are not bypassed; no IP rotation or quota evasion is implemented.

## Language

All in-app text and repository documentation are English-only.
