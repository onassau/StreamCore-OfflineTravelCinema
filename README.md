<img src="docs/images/showcase/hero.webp" alt="Your films, also without internet. The Offline library, a film that is ready and the storage of the add-on." width="100%">

# StreamCore Offline Travel Cinema

**Your films. Ready before you leave.**

[![Android CI (develop)](https://github.com/onassau/StreamCore-OfflineTravelCinema/actions/workflows/android.yml/badge.svg?branch=develop)](https://github.com/onassau/StreamCore-OfflineTravelCinema/actions/workflows/android.yml)
[![Development version](docs/badges/development.svg)](https://github.com/onassau/StreamCore-OfflineTravelCinema/tree/develop)

An optional add-on for [StreamCore](https://github.com/onassau/StreamCore), the IPTV Media Library for Android. It puts films and episodes of your own sources on your phone or tablet, so the children can watch on the plane, in the car and on the campsite.

**There is no signed release yet.** This is a development version. [Architecture](docs/architecture.md) · [Versions](#versions)

Android 10 or later. Free and open source. No ads, no tracking, no account. In Dutch and English.

| | |
| --- | --- |
| **Two taps** | In the three dots of every film and episode, with the real size beforehand |
| **It arranges itself** | Continues with the screen off, waits for Wi-Fi, goes on after an interruption |
| **Plays like always** | StreamCore picks the film on your device by itself and remembers where you were |
| **Sealed** | Stored encrypted, by an app that has no internet access |

<img src="docs/images/showcase/ready.webp" alt="Two taps, watch anywhere. The three dots of a film, a film on its way and one that is ready." width="100%">

### Two taps, watch anywhere

Open the three dots of a film or episode and tap **Make available offline**. One quiet line shows how far it is and when it is ready. The three dots of a season take all of it. After that you just press play, with or without internet.

![At home the film goes to your device; on the road it needs no internet.](docs/diagrams/tour/ready.svg)

<img src="docs/images/showcase/library.webp" alt="Everything that is ready, in one place. The Offline library and a title in it." width="100%">

### It arranges itself

Put on a few titles in the evening and leave your phone alone. It waits for Wi-Fi, and for the charger if you want. Is somebody watching through the same account? Then that comes first and it waits. What was interrupted goes on where it stopped, if your provider supports that.

![It continues with the screen off, waits while somebody watches, and goes on where it stopped.](docs/diagrams/tour/queue.svg)

[How a film comes in](docs/architecture.md#bringing-a-title-in)

<img src="docs/images/showcase/sealed.webp" alt="Sealed, and without internet access. The setup page and the storage of the add-on." width="100%">

### Sealed, and without internet access

Films are stored in sealed blocks, each film with its own key. Only StreamCore on this device can open them. This app cannot go online and never sees a server address or password: StreamCore opens the stream and passes on the content. Films stay until you remove them.

![Every block has a seal; the app never has internet access, an address or a password.](docs/diagrams/tour/sealed.svg)

[Sealed storage](docs/architecture.md#sealed-storage)

<img src="docs/images/showcase/trip.webp" alt="Packed, checked, on your way. Planning a trip, the departure check and the screen for a child." width="100%">

### Ready for the trip

Say when you leave and how long you are on the road. StreamCore tells whether there is enough to watch and whether it fits. The departure check plays a piece of every title from your device, so you know at home that it works. Then hand over the kids screen: only the titles you chose, and how many episodes still fit before you arrive.

![Plan the trip, check that every title plays, and give your child a simple screen.](docs/diagrams/tour/trip.svg)

This part is in StreamCore, from build 123. [How it works](https://github.com/onassau/StreamCore/blob/develop/docs/offline.md#a-trip)

<img src="docs/images/showcase/fill.webp" alt="The trip packs itself. A suggestion for the trip, and a series that stays three episodes ahead." width="100%">

### The trip packs itself

Tap **Fill the trip for me** and StreamCore suggests titles for the whole journey: the next episodes, your watchlist and your favorites. Choose the language your children understand, and a film without that sound is noticed at home. For a series there is **Always three episodes ahead**: after every episode the next one comes in by itself, in a hotel too.

![A suggestion for the trip, a check of your language, and the next three episodes ready.](docs/diagrams/tour/fill.svg)

This part is in StreamCore, from build 126. [How it works](https://github.com/onassau/StreamCore/blob/develop/docs/offline.md#a-trip-that-fills-itself)

<img src="docs/images/showcase/tv.webp" alt="Film night, without a hitch. A film that is ready with the button Play on the TV, and the remote." width="100%">

### Film night on the TV

Make the film ready during the day. In the evening, tap **Play on the TV**: your phone or tablet gives it to the TV over your own Wi-Fi. Your provider and your internet have nothing to do with it any more, so they cannot interrupt it. Your phone is the remote.

![The film comes in during the day, the TV plays it in the evening, your phone is the remote.](docs/diagrams/tour/night.svg)

This part is in StreamCore, from build 125, and has not been tested on a physical TV yet. [How it works](https://github.com/onassau/StreamCore/blob/develop/docs/offline.md#on-the-tv)

<img src="docs/images/showcase/away.webp" alt="Chosen on your phone, ready on the tablet. Choosing the tablet for a film, and the message that it is ready there." width="100%">

### Chosen on your phone, ready on the tablet

Pick a film, the next episodes or your whole trip on your phone, and choose the tablet. The tablet fetches the titles itself and reports back when they are ready. Needs StreamCore from build 124 and [Synced Devices Mesh](https://github.com/onassau/StreamCore-SyncedDevicesMesh) on both devices; this add-on only on the tablet. [How it works](https://github.com/onassau/StreamCore/blob/develop/docs/offline.md#on-another-device)

![You choose the film on your phone, the tablet fetches it, and your phone hears that it is ready.](docs/diagrams/tour/away.svg)

<img src="docs/images/showcase/keep.webp" alt="An ordinary file? Your call. The menu of a film that is ready with Save locally, and the switch in the settings." width="100%">

### Save locally

Do you want a film as an ordinary file? Switch on **Save locally** in StreamCore, under Settings → Add-ons → Watch without internet. Then it stands at every title that is ready. Your device asks for your screen lock first.

![A title that is ready, the screen lock, and a file in the place you choose.](docs/diagrams/tour/keep.svg)

Only store what you are allowed to keep.

<img src="docs/images/showcase/flow.webp" alt="StreamCore decides, this app keeps. The menu of a film in StreamCore, and the storage of the add-on." width="100%">

### StreamCore decides, this app keeps

Every button is in StreamCore. This app holds the films, sealed, and never learns where they came from.

![StreamCore opens the stream of your provider; this app stores the film and gives it back to the player.](docs/diagrams/tour/flow.svg)

[Architecture](docs/architecture.md)

## Get started

<img src="docs/images/showcase/start.webp" alt="Link once, then two taps per film. The menu of a film, and the Offline library." width="100%">

Link it once. After that it is two taps per film.

![Install next to StreamCore, allow once, open the three dots at a film.](docs/diagrams/tour/start.svg)

1. Install a [test build of StreamCore](https://github.com/onassau/StreamCore/actions/workflows/android.yml?query=branch%3Adevelop+is%3Asuccess) from build 122 and a test build of this app.
2. Open StreamCore. It finds the add-on; tap **Trust and link** and allow access.
3. Open a film and tap **Make available offline**.

## Versions

<!-- versions -->
| App | Signed release | Development version | Test build |
| --- | --- | --- | --- |
| [StreamCore](https://github.com/onassau/StreamCore/tree/develop) | [v0.8.1 (build 113)](https://github.com/onassau/StreamCore/releases/tag/v0.8.1) | [see its develop branch](https://github.com/onassau/StreamCore/tree/develop#versions) | [latest from develop](https://github.com/onassau/StreamCore/actions/workflows/android.yml?query=branch%3Adevelop+is%3Asuccess) |
| [Metadata Companion](https://github.com/onassau/StreamCore-MetadataCompanion/tree/develop) | [v0.8.1 (build 22)](https://github.com/onassau/StreamCore-MetadataCompanion/releases/tag/v0.8.1) | [see its develop branch](https://github.com/onassau/StreamCore-MetadataCompanion/tree/develop#versions) | [latest from develop](https://github.com/onassau/StreamCore-MetadataCompanion/actions/workflows/android.yml?query=branch%3Adevelop+is%3Asuccess) |
| [Synced Devices Mesh](https://github.com/onassau/StreamCore-SyncedDevicesMesh/tree/develop) | [v0.8.1 (build 22)](https://github.com/onassau/StreamCore-SyncedDevicesMesh/releases/tag/v0.8.1) | [see its develop branch](https://github.com/onassau/StreamCore-SyncedDevicesMesh/tree/develop#versions) | [latest from develop](https://github.com/onassau/StreamCore-SyncedDevicesMesh/actions/workflows/android.yml?query=branch%3Adevelop+is%3Asuccess) |
| [Offline Travel Cinema](https://github.com/onassau/StreamCore-OfflineTravelCinema/tree/develop) | not yet | **v0.1.0 (build 2)** | [latest from develop](https://github.com/onassau/StreamCore-OfflineTravelCinema/actions/workflows/android.yml?query=branch%3Adevelop+is%3Asuccess) |
<!-- /versions -->

![Tested, then signed after approval by the owner, then an update for your installed app.](docs/diagrams/tour/versions.svg)

A test build is a debug build, not a release. Open the newest successful run and download the APK under **Artifacts**; this needs a GitHub login. All test builds have [the same test signature](docs/release-process.md#test-builds), so a newer one installs over an older one and keeps your films. An older test build with a temporary signature has to be removed once. Removing the app also deletes the films in it.

Needs StreamCore build 122 or later, build 123 for trips and the kids screen, build 124 for titles on another device, and build 126 for trips that fill themselves. [Compatibility per build](https://github.com/onassau/StreamCore/blob/develop/docs/compatibility.md)

**What is tested:** both apps together on an Android 14 emulator, with a test server. What still has to be confirmed on a real phone is in the [test overview](docs/testing.md).

> The panels show the real apps on a test system, with fictional films; the drawn pictures are illustrations.

## Where it is going — roadmap

![Now: your phone, your tablet, trips that fill themselves and the TV. Next: storage on Android TV. Later: watching together.](docs/diagrams/tour/roadmap.svg)

Next: storage on an Android TV, and positions that go back to your other devices after a trip. Later: watching together on two tablets. These are plans, not claims about what exists.

## For developers

Independent Android application, package `nl.streamcore.offline`. JDK 17, Android SDK 35, Gradle 8.9:

```sh
gradle :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

[Architecture](docs/architecture.md) · [Tests](docs/testing.md) · [Branches](docs/branches.md) · [Releasing](docs/release-process.md) · [Security checks](docs/continuous-security.md) · [Maintainer guide](AGENTS.md)

## Help

[Report a problem](https://github.com/onassau/StreamCore-OfflineTravelCinema/issues) · [StreamCore](https://github.com/onassau/StreamCore) · [Metadata Companion](https://github.com/onassau/StreamCore-MetadataCompanion) · [Synced Devices Mesh](https://github.com/onassau/StreamCore-SyncedDevicesMesh)

Made by **oNassau**.
