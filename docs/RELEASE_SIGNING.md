# Permanent Android release signing and in-app updates

Before the first public signed release, the repository owner must configure four GitHub Actions repository secrets:

- `JD_SIGNING_KEYSTORE_BASE64`
- `JD_SIGNING_STORE_PASSWORD`
- `JD_SIGNING_KEY_ALIAS`
- `JD_SIGNING_KEY_PASSWORD`

A private signing-key backup bundle is supplied separately. Keep it private. Never add the keystore, Base64 value, or passwords to commits, issues, repository files, or public releases.

## One-time setup

1. Open GitHub: **Settings → Secrets and variables → Actions**.
2. Add each secret above using the matching value from the private key bundle's `GitHub-Actions-Secrets.txt`.
3. Back up the original `.jks` file and the secret values in at least two secure locations you control.
4. Open **Actions → Publish signed Android release → Run workflow**.
5. The workflow reconstructs the source archive and verifies its SHA-256, runs unit tests, builds the signed APK, generates `update.json`, and publishes the APK plus metadata to GitHub Releases.

The updater reads the public releases API and only considers the newest non-draft release. It checks the release tag, app ID, version code, asset size and SHA-256 before inspecting the APK package/version and invoking Android's installer.

## Permanent-key rule

Reuse the exact same keystore and passwords for every future release. If the key is lost or replaced, Android will reject future APKs as in-place updates unless a supported signing-key rotation is configured.

## First-install migration

Earlier 0.4.1-alpha and 0.5.0-alpha debug APKs were signed with different temporary CI keys. The first permanent 0.6.0-alpha release cannot update either older debug build in place. Uninstall an earlier debug build before installing the first signed APK. This clears private queue/settings/partial data; completed files in the public Downloads folder remain.

## Android confirmation

JD Downloader cannot silently install an APK. Android always displays its own confirmation screen and may require a one-time permission to allow installs from JD Downloader.
