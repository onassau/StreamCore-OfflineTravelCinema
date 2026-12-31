# Installing and connecting the app

<img src="../images/showcase/start.webp" alt="Link once, then two taps per film. The menu of a film, and the Offline library." width="100%">

Connect it once. After that it is two taps per film.

![Install next to StreamCore, allow once, open the three dots at a film.](../diagrams/tour/start.svg)

## Before you begin

- A phone or tablet with Android 10 or later, and room for your films. 500 MB always stays free for the device.
- The **test build** of StreamCore, from build 122. The stable StreamCore v0.8.1 does not know this add-on yet.
- Your own subscription in StreamCore, or the demo.

## Installing

There is no signed release yet, so you install a test build of both apps. You need a free GitHub account for the download.

1. Open the newest successful run of [StreamCore](https://github.com/onassau/StreamCore/actions/workflows/android.yml?query=branch%3Adevelop+is%3Asuccess), download the app under **Artifacts** and install it.
2. Do the same for [this app](https://github.com/onassau/StreamCore-OfflineTravelCinema/actions/workflows/android.yml?query=branch%3Adevelop+is%3Asuccess).
3. Open StreamCore. It finds the add-on. Select **Trust and pair**.
4. This app opens and tells in one sentence what it does. Select **Allow and return**.

You are done when the three dots of a film have **Make available offline**. [Making your first title available](../features/make-available-offline.md)

## Settings

| Where | What it does | Default |
| --- | --- | --- |
| This app, **When to fetch > On Wi-Fi only** | Mobile data stays untouched | on |
| This app, **When to fetch > Only while charging** | Waits for the charger | off |
| StreamCore, **Settings > Add-ons > Watch without internet** | The same two switches, and [**Save locally**](../features/save-locally.md) | Save locally is off |
| The same page | [**My other devices may make titles available here**](../features/another-device.md) | |

## Test builds

A test build has the newest functions first, and faults too. It is not a release.

- All test builds have the same signature. A newer one installs over an older one and keeps your films.
- A test build from before 28 December 2026 has a temporary signature and has to be removed once.
- Every changed app gets its own build number. You see it at the top of the app.

> Removing the app also deletes the films in it.

![Tested, then signed after approval by the owner, then an update for your installed app.](../diagrams/tour/versions.svg)

## All apps and versions

<!-- versions -->
| App | Signed release | Development version | Test build |
| --- | --- | --- | --- |
| [StreamCore](https://github.com/onassau/StreamCore/tree/develop) | [v0.8.1 (build 113)](https://github.com/onassau/StreamCore/releases/tag/v0.8.1) | [see its develop branch](https://github.com/onassau/StreamCore/tree/develop#readme) | [latest from develop](https://github.com/onassau/StreamCore/actions/workflows/android.yml?query=branch%3Adevelop+is%3Asuccess) |
| [Metadata Companion](https://github.com/onassau/StreamCore-MetadataCompanion/tree/develop) | [v0.8.1 (build 22)](https://github.com/onassau/StreamCore-MetadataCompanion/releases/tag/v0.8.1) | [see its develop branch](https://github.com/onassau/StreamCore-MetadataCompanion/tree/develop#readme) | [latest from develop](https://github.com/onassau/StreamCore-MetadataCompanion/actions/workflows/android.yml?query=branch%3Adevelop+is%3Asuccess) |
| [Synced Devices Mesh](https://github.com/onassau/StreamCore-SyncedDevicesMesh/tree/develop) | [v0.8.1 (build 22)](https://github.com/onassau/StreamCore-SyncedDevicesMesh/releases/tag/v0.8.1) | [see its develop branch](https://github.com/onassau/StreamCore-SyncedDevicesMesh/tree/develop#readme) | [latest from develop](https://github.com/onassau/StreamCore-SyncedDevicesMesh/actions/workflows/android.yml?query=branch%3Adevelop+is%3Asuccess) |
| [Offline Travel Cinema](https://github.com/onassau/StreamCore-OfflineTravelCinema/tree/develop) | not yet | **v0.1.0 (build 2)** | [latest from develop](https://github.com/onassau/StreamCore-OfflineTravelCinema/actions/workflows/android.yml?query=branch%3Adevelop+is%3Asuccess) |
<!-- /versions -->

What each part needs of StreamCore: build 122 to make titles available, 123 for trips and the kids screen, 124 for another device, 126 for trips that fill themselves, and 127 to take over how far you were on another device. [Which versions work together](https://github.com/onassau/StreamCore/blob/develop/docs/compatibility.md)

## Related

[Privacy and protection](privacy.md) · [Troubleshooting](troubleshooting.md) · [What is tested](../technical/testing.md)
