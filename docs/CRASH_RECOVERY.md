# Crash Recovery Design

This document defines required behavior before a native MEGA download engine is released.

## State model

Each job must have a durable state such as queued, resolving, downloading, paused-by-user, waiting-for-network, waiting-for-quota, verifying, completed, failed, or cancelled. State changes must be transactional.

## File safety

Never write directly to the final destination. Use a temporary file and persist verified checkpoints. After a restart, validate the partial file against the SDK's resumable-transfer metadata. Do not trust a database progress percentage without checking the actual partial data. Rename to the final file only after the SDK integrity verification succeeds.

## Failure isolation

A failed job must not crash or cancel unrelated jobs. Bound worker count and memory use. All SDK callbacks must be lifecycle-safe and must not hold references to a destroyed Activity. Convert SDK and I/O failures into typed queue states and readable English error messages.

## Quota pause

Quota exhaustion is not a transient network failure. Save the current safe checkpoint, mark the job as waiting for quota, stop aggressive retries, and continue only when allowed by MEGA or when valid account quota is available. Do not switch IP, proxy, VPN, or account to evade a limit.

## Required test matrix

- app process terminated during metadata lookup;
- process terminated while receiving data;
- device restarted with active and partial jobs;
- network disconnected and restored;
- destination permission revoked;
- disk becomes full;
- duplicate links and duplicate output names;
- malformed file/folder links;
- expired or invalid decryption key;
- quota exhausted;
- incomplete or modified partial file;
- one job fails while other jobs continue.

## Release gate

Do not advertise the MEGA downloader as stable until the test matrix passes on supported Android versions and at least one physical device. CI compilation alone is not sufficient.
