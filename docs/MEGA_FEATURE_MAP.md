# MEGA integration feature map

This document maps useful MegaBasterd-style workflows to a separate Android-native implementation. It is a feature plan, not a claim that these features already work in the app. No MegaBasterd source code is copied into this project.

## Planned user-facing capabilities

1. **Link grabber**
   - Accept individual MEGA file links and folder links.
   - Import multiple links from text files and explicit clipboard paste.
   - Detect malformed links and ask for missing decryption keys or folder passwords where supported.
   - Show link type, resolved filename and file size when the supported interface provides them.

2. **Folder handling**
   - List the folder tree before starting.
   - Let the user choose all files or selected files.
   - Preserve nested folder names when saving.
   - Offer an explicit confirmation before queuing an entire folder.

3. **Transfer queue**
   - Persist jobs across app restarts.
   - Provide per-item pause, resume, retry and cancel controls.
   - Use bounded concurrency and configurable speed limits.
   - Retry temporary network errors with capped exponential backoff.
   - Preserve partial progress only when the protocol allows it and verify completed data before publishing the final file.

4. **Uploads and file management**
   - Consider account-backed uploads and folder uploads only after a supported authentication/API path is confirmed.
   - Make public-link creation an explicit user choice.
   - Never store account credentials in plaintext.

5. **Streaming**
   - Consider secure in-app streaming for links the user is authorized to access.
   - Keep stream sessions separate from ordinary download jobs.

6. **Reliability and storage**
   - Check available disk space before starting a large transfer.
   - Write to a temporary file and publish it only after integrity verification.
   - Keep an understandable error state and a retry action instead of silently discarding queue entries.

## Transfer quota behavior

MEGA's transfer quota can depend on recent transfer use associated with the user's IP address and network conditions. When the service reports quota exhaustion, the app should pause that job, retain its queue state and retry later according to the service response. It must not rotate IP addresses, proxy endpoints or VPN routes to avoid the limit.

## Implementation and licensing

MegaBasterd is a separate GPL-3.0 desktop project. This repository will not copy its source code. Features will be implemented independently for Android and integrated only through an interface whose terms and technical support are verified first. If any GPL-licensed source is ever incorporated, the distribution and source-code obligations must be reviewed before release.

## Not implemented yet

All MEGA items above are planned only. Native MEGA file decryption, folder enumeration, account authentication, upload, streaming and verified resumable transfer are not part of the current APK.
