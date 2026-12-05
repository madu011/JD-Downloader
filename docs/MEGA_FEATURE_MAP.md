# MEGA download-only feature map

This is the implementation plan for a future Android-native MEGA download module. It is not a claim that native MEGA downloading is already implemented in the current APK. No MegaBasterd source code is copied into this project.

## Scope

- MEGA downloads only.
- No uploads, public-link publishing, cloud file management, or account file mutation.
- Use only supported interfaces and within MEGA's service rules.
- No IP, proxy, VPN, or multi-account rotation to evade transfer limits.
- A quota-exhausted response must pause the job, preserve its state, and resume only when MEGA permits it or the user's valid account quota is available.

## Planned download capabilities

1. **Link grabber**
   - Accept individual public file links and public folder links.
   - Import many links from text files and clipboard paste.
   - Validate link structure and report malformed links separately from network, authentication, quota, and server errors.
   - Resolve the filename, size, and link type when the supported interface provides that metadata.

2. **Folder inspection**
   - Preview a folder tree before downloading.
   - Select individual files, selected subfolders, or all files.
   - Preserve nested folder structure and sanitize unsafe file names.
   - Ask before queueing a large folder.

3. **Download queue**
   - Store jobs persistently across app restarts and device restarts.
   - Per-item pause, resume, retry, cancel, remove, and retry-failed actions.
   - Display state, percentage, transferred bytes, speed, and estimated remaining time where measurable.
   - Support bounded ordinary concurrency and user-configurable speed limits within supported API/service rules.

4. **Reliability and resume**
   - Resume only from protocol/API-supported checkpoints.
   - Reconcile saved jobs with partial files on restart.
   - Preserve partial progress only when the SDK confirms that it can be resumed safely.
   - Verify downloaded data using the selected SDK's documented integrity checks before marking a job complete.
   - Publish a temporary file to its final name only after successful verification.

5. **Storage and network controls**
   - Android Storage Access Framework destination selection, including supported removable storage.
   - Check free space before starting and during long transfers.
   - Optional Wi-Fi-only mode, metered-network warning, and user speed cap.
   - Handle network changes and lost storage permissions without crashing or losing job state.

6. **Optional file utilities**
   - Offer archive listing or extraction only after a completed, verified download.
   - Keep extraction jobs separate from transfer jobs and report insufficient space safely.

## Quota behavior

MEGA transfer limits are controlled by MEGA. When the service reports that the current transfer quota is exhausted, the app must:
- set a distinct `Waiting for MEGA quota` state;
- save queue metadata and the last verified checkpoint;
- avoid rapid retry loops;
- let the user retry manually or schedule a conservative retry;
- resume only when the service allows the transfer.

The app must not rotate IP addresses, proxy endpoints, VPN routes, or accounts to evade the limit. Parallel or chunked transfers must never be used to disguise or bypass a quota.

## Crash-resistance requirements

- Use a durable database as the source of truth for queue state.
- Use platform-supported background work with bounded concurrency and lifecycle-safe callbacks.
- Save progress checkpoints atomically.
- Never mark a partial file as complete.
- Write to a temporary file and publish only after final integrity verification.
- Recover jobs after activity recreation, process death, app restart, and device restart.
- Handle low storage, permission loss, cancellation, invalid links, malformed metadata, network changes, quota responses, and service errors as UI states rather than uncaught exceptions.
- Use bounded backoff for transient errors; quota exhaustion is a separate waiting state and must not be retried aggressively.
- Keep secrets out of logs and avoid plaintext credential storage.
- Test queue transitions, link parsing, file-name sanitization, process death, partial-file recovery, corrupt data, and nested folder paths.

## SDK and licensing gate

Before implementing the transfer engine, choose and pin a supported MEGA SDK/API version, verify Android ABI/build requirements and licence terms, and build a small device-tested proof of concept for an authorised public-link download. Do not copy MegaBasterd source code into this repository. Re-check licence obligations before redistributing any SDK code or binaries.

## Not implemented yet

All capabilities in this document are planned. The current 0.4.0-alpha APK does not contain a native MEGA download engine or crash-safe MEGA queue.
