# Releasing Offline Travel Cinema

`feature/*` → PR → `develop` → `release/vX.Y.Z` → sign, test, publish → PR → `main` → PR → `develop`

Nothing is published without the owner starting and approving the workflow. The first signed release is v0.1.0, of 31 December 2026.

## Every release

1. On `develop`: `versionName` and a higher `versionCode` in `app/build.gradle.kts`, `docs/versions.json`, and `docs/releases/v<versionName>.md`. Its first line is the release title: `# StreamCore-OfflineTravelCinema v<versionName> — <subject>`.
2. Create `release/v<versionName>` from verified `develop`, with the history of `main` included.
3. Wait until **Android CI** and **Ecosystem Integration Gate** are green as push runs on that branch. The [Ecosystem Integration Gate](https://github.com/onassau/StreamCore/blob/develop/docs/ecosystem-gate.md) tests this app together with the versions of the other three that would be published now.
4. Optional: run **Signed preview APK** there. It delivers the signed APK as an artifact for a test on real devices and publishes nothing.
5. Run **Signed release APK** there, tick the confirmation, and approve the `offlinecinema-signing` environment after checking branch and commit. The tag and the release appear only after signing, certificate check, installation test and scans.
6. Merge the release branch into `main` by PR, then bring `main` back into `develop` by PR. Never move the tag.

Both workflows first check that the environment waits for a required reviewer, and stop when it does not. They build without secrets, sign in a separate job that does not check out source, install the APK on an Android 10 emulator, and upgrade in place from the previous release when there is one. The scanner digest in both workflows must match `tools/security_scan.py`.

## Signing identity

| What | Where |
| --- | --- |
| Environment `offlinecinema-signing` | Owner approval required; only `release/v*` branches |
| `OFFLINECINEMA_SIGNING_KEYSTORE_B64`, `OFFLINECINEMA_SIGNING_KEYSTORE_PASSWORD` | Secrets of that environment only |
| `OFFLINECINEMA_CERT_SHA256` | Variable of that environment: the fingerprint below |
| Key | Owner only: PKCS#12, alias `offlinecinema-release` |

Certificate SHA-256: `4fb4dc78365da6ffd66c0a95d8528e9a5162db39583b58efc02f24ac05dfe144`

The owner gave this public fingerprint and confirmed the names above on 29 December 2026 (RSA 3072, valid until 15 May 2054). It stands in both workflows and on this page. The variable may be written with or without colons. The first APK signed with it is the [signed preview of 30 December 2026](https://github.com/onassau/StreamCore-OfflineTravelCinema/actions/runs/52641358548), after approval by the owner; it was not published. `tools/test_release_signing.py` proves in Android CI, with throwaway keys, that a wrong key, a missing secret or another fingerprint never gives an APK.

The key belongs to this app only. Never create a replacement: Android refuses updates from another signer.

## Test builds

Every repository has one key for its test builds, apart from the release key. Android CI signs the debug APK with it, so a newer test build installs over an older one and keeps its data.

- **Every changed app gets its own build number** (since 30 December 2026). Raise `versionCode` in `app/build.gradle.kts` and in `docs/versions.json` in the same pull request as the change, also when `versionName` stays the same. The app shows both at the top of its screen, so two builds can be told apart. Build 1 was still used for several builds, among them the signed preview of 30 December 2026 with the old logo; from build 2 on a number stands for one version of the app. A change in documentation or CI only needs no new number.

- The key is the repository secret `TEST_SIGNING_KEYSTORE_B64`. Its certificate is pinned in `tools/test-signing-certificate.txt`, and another key stops the build.
- Without the secret, as in a fork or a Dependabot run, the APK has a temporary signature and the run shows a warning. Such a build does not install over another one.
- The secret is available to every workflow run on a branch of this repository. It must therefore never sign a release, and the release key never signs a test build.
- When the key is lost or leaked, make a new one, replace the secret and the certificate, and remove the installed test app once.
