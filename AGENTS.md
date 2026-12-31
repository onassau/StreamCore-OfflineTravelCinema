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

## Documentation standard — owner decision, 26 and 31 December 2026

The documentation of all four apps is one book. A reader starts at the README, which sells the app, and follows links to the handbook, which explains it.

**The README on `develop` is a product page** for people who are not technical. The order is the same in every app:

1. Panel, name, one sentence, badges.
2. What the app is, in a few sentences, and its versions: name, version and build of `main` and `develop`, each with a link to the [changelog](CHANGELOG.md).
3. One section per feature: a panel with real screens, a few plain sentences, one drawing that explains the idea ("before → after" or three steps, few words, readable on a phone), a link to the page of the handbook, and where to find it in the app.
4. A table with everything it can do, get started in three steps, the latest release notes, privacy, and the chapters of the handbook.

Not on the README: building, tests, architecture, contracts, AI, names of files or classes.

**A feature belongs to the app that brings it**, also when StreamCore shows it. Screens, panels and pages of what an add-on adds live in the repository of that add-on. StreamCore names each add-on briefly and links to it.

**The handbook in `docs/` follows the writing style of Home Assistant.** [The table of contents](docs/README.md) has five chapters in every app: getting started, everything you can do, settings and help, how it works, building along.

- A page that explains how to do something: what you need before you begin, numbered steps, "You are done when…", limits, related pages. Troubleshooting: the symptom, the cause, the solution.
- Headings in sentence case, labels of the app in **bold** and in the words of the English app, places as **Settings > X > Y**.
- `guide/` for getting started and help, `features/` for one page per feature, `technical/` for how it works, `development/` for building, `history/` for the archive. Every page can be reached from the README. An old design goes to the archive with a note on top; content does not disappear.
- Never overwrite newer documentation without a reason; add to it.

**What stays the same**

- Panels come from `tools/showcase.mjs`, drawings from `tools/explain.py`. Update them when the screen or the behavior changes. Only fictional titles, sources and devices.
- Screens come from [tools/render](tools/render/README.md).

Trips, the departure check and the kids screen stay in the app, but are not the headline of the README (owner feedback, 31 December 2026).

Versions and badges come from `docs/versions.json`; run `python3 tools/docs-check.py --write` after a change. Which versions work together stands only in [StreamCore](https://github.com/onassau/StreamCore/blob/develop/docs/compatibility.md); update it there by PR after a meaningful change. Never claim a physical test that was not done.
