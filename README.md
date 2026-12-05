# JD Downloader

An Android download manager prototype focused on reliable HTTP/HTTPS transfers.

## Features

- Multi-link queue and link parsing
- HTTP/HTTPS direct downloads
- Pause, resume and cancel controls
- Byte-range resume with partial-response validation
- Temporary `.part` files to avoid exposing incomplete downloads
- Download progress and speed indicators
- Browser download handoff and text link-list import
- User-selected storage folder (including supported external volumes)
- Storage capacity information
- Background download notifications
- MEGA link handoff to the official MEGA app/browser

## Build

The Android source archive is `JD-Downloader-source.tar.gz`. Extract it, then open the `JD_Downloader` directory in Android Studio, or run the included GitHub Actions workflow to build a debug APK.

## Important limitations

This is an independent direct HTTP/HTTPS downloader prototype, not a complete port of JDownloader 2. JDownloader host plugins, link decryption, captcha solving, and a native MEGA engine are not included. Resume depends on the remote server supporting HTTP byte ranges and stable validators. No quota bypass or IP rotation is provided.

## Language

The app interface and project documentation are English-only.
