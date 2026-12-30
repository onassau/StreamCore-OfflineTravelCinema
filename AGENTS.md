# Offline Travel Cinema maintainer guide

Owner-authorized 28 December 2026, as a separate add-on because keeping media on the device is not part of StreamCore itself. One branch per increment, started from verified `develop` and merged back by PR; see [branching](docs/branches.md). Integrate approved work when all mandatory checks succeed. Signed publication is always started and approved by the owner; a debug build is never official.

Branch names (confirmed by the owner, 30 December 2026, the same in all four repositories): `feature/vX.Y.Z-topic`, `fix/vX.Y.Z-topic`, `chore/topic`, `release/vX.Y.Z`. Never push work on an automatically assigned name such as `claude/...`; see [branching](docs/branches.md).

Updates of building blocks (owner decision, 30 December 2026): Dependabot for security leaks only, ordinary updates by hand once per version on one `chore/vX.Y.Z-updates` branch. See [updates and forks](docs/branches.md#updates-of-building-blocks--owner-decision-30-december-2026).

What always holds:

- **No internet permission.** This app cannot fetch anything itself. CI checks the built APK. StreamCore opens the stream and passes on the content only.
- **Never an address or credential** in the contract, on disk, in a log, an error or a test. StreamCore keeps the ticket; this app keeps an id and a card.
- **Sealed on disk, no plain copy.** The one exception is **Save locally**, which the user starts, after the screen lock.
- **Not over-protected** (owner decision, 27 December 2026): films stay until the user removes them. No expiry, no forced check online, no warning at every download. One sentence at setup.
- **Watching comes first.** One connection per account; a transfer waits by itself.
- A half film never looks ready. No live TV, no protected streams, no conversion.
- StreamCore works fully without this app. StreamCore names no add-on; the contract is generic and additive.
- "Lokaal bewaren" / "Save locally" is the name of the export (owner decision, 28 December 2026). It is documented, in the settings, and also behind a combination of taps. No hidden function: app stores forbid those.
- The support note with Liberapay and Buy Me a Coffee stays in the app (owner decision, 27 December 2026).

`app/src/main/aidl/nl/streamcore/ipc/IOfflineCall.aidl` and `app/src/main/java/nl/streamcore/ipc/OfflineWire.kt` are defined by StreamCore and must stay identical. Change them there first.

Preserve the scanner, unit, lint and device checks. No force pushes, release-tag changes or signing changes. APK names follow the other apps: `StreamCore-OfflineTravelCinema-v<versionName>-b<versionCode>-debug.apk`. Every change to the app raises `versionCode`, also when `versionName` stays the same; see [test builds](docs/release-process.md#test-builds).

## Documentation

The README on `develop` follows the standard of the [three other apps](https://github.com/onassau/StreamCore/blob/develop/AGENTS.md): per section one panel with real screens, a few plain sentences and one drawing. Panels come from `tools/showcase.mjs`, drawings from `tools/explain.py`, screens from [tools/render](tools/render/README.md). Only fictional titles.

Versions and badges come from `docs/versions.json`; run `python3 tools/docs-check.py --write` after a change. Which versions work together stands only in [StreamCore](https://github.com/onassau/StreamCore/blob/develop/docs/compatibility.md); update it there by PR after a meaningful change. Never claim a physical test that was not done.
