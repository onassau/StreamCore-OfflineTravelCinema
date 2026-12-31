# Installing and connecting the app

<img src="../images/showcase/start.webp" alt="Link once, then two taps per film. The menu of a film, and the Offline library." width="100%">

Connect it once. After that it is two taps per film.

![Install next to StreamCore, allow once, open the three dots at a film.](../diagrams/tour/start.svg)

## Before you begin

- A phone or tablet with Android 10 or later, and room for your films. 500 MB always stays free for the device.
- [StreamCore v0.9.3](https://github.com/onassau/StreamCore/releases/tag/v0.9.3). The older release v0.8.1 does not know this add-on.
- Your own subscription in StreamCore, or the demo.

## Installing

1. Open [Offline Travel Cinema v0.1.0](https://github.com/onassau/StreamCore-OfflineTravelCinema/releases/tag/v0.1.0) and download the app under **Assets**.
2. Open the file. If Android asks, allow your browser or file manager to install apps.
3. Open StreamCore. It finds the add-on. Select **Trust and pair**.
4. This app opens and tells in one sentence what it does. Select **Allow and return**.

You are done when the three dots of a film have **Make available offline**. [Making your first title available](../features/make-available-offline.md)

## From a test build to the release

The test build and the release have the same name for Android, but another signature. They cannot stand next to each other, and one does not install over the other.

1. In the test build, [save locally](../features/save-locally.md) what you want to keep.
2. Remove the test build. **That deletes the films in it.**
3. Install the release and link it again: open StreamCore and select **Trust and pair**.

You are done when StreamCore offers **Make available offline** again.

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
| [StreamCore](https://github.com/onassau/StreamCore/tree/develop) | [v0.9.3 (build 169)](https://github.com/onassau/StreamCore/releases/tag/v0.9.3) | [see its develop branch](https://github.com/onassau/StreamCore/tree/develop#readme) | [latest from develop](https://github.com/onassau/StreamCore/actions/workflows/android.yml?query=branch%3Adevelop+is%3Asuccess) |
| [Metadata Companion](https://github.com/onassau/StreamCore-MetadataCompanion/tree/develop) | [v0.8.6 (build 28)](https://github.com/onassau/StreamCore-MetadataCompanion/releases/tag/v0.8.6) | [see its develop branch](https://github.com/onassau/StreamCore-MetadataCompanion/tree/develop#readme) | [latest from develop](https://github.com/onassau/StreamCore-MetadataCompanion/actions/workflows/android.yml?query=branch%3Adevelop+is%3Asuccess) |
| [Synced Devices Mesh](https://github.com/onassau/StreamCore-SyncedDevicesMesh/tree/develop) | [v0.8.2 (build 25)](https://github.com/onassau/StreamCore-SyncedDevicesMesh/releases/tag/v0.8.2) | [see its develop branch](https://github.com/onassau/StreamCore-SyncedDevicesMesh/tree/develop#readme) | [latest from develop](https://github.com/onassau/StreamCore-SyncedDevicesMesh/actions/workflows/android.yml?query=branch%3Adevelop+is%3Asuccess) |
| [Offline Travel Cinema](https://github.com/onassau/StreamCore-OfflineTravelCinema/tree/develop) | [v0.1.0 (build 2)](https://github.com/onassau/StreamCore-OfflineTravelCinema/releases/tag/v0.1.0) | **v0.1.0 (build 2)** | [latest from develop](https://github.com/onassau/StreamCore-OfflineTravelCinema/actions/workflows/android.yml?query=branch%3Adevelop+is%3Asuccess) |
<!-- /versions -->

What each part needs of StreamCore: build 122 to make titles available, 123 for trips and the kids screen, 124 for another device, 126 for trips that fill themselves, and 127 to take over how far you were on another device. [Which versions work together](https://github.com/onassau/StreamCore/blob/develop/docs/compatibility.md)

## Related

[Privacy and protection](privacy.md) · [Troubleshooting](troubleshooting.md) · [What is tested](../technical/testing.md)
