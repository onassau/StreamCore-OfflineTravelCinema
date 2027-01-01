<img src="docs/images/showcase/hero.webp" alt="Your films, also without internet. The Offline library, a film that is ready and the storage of the add-on." width="100%">

# StreamCore Offline Travel Cinema

**Your films. Ready before you leave.**

[![Signed release](docs/badges/release.svg)](https://github.com/onassau/StreamCore-OfflineTravelCinema/releases/tag/v0.1.0)
[![Development version](docs/badges/development.svg)](https://github.com/onassau/StreamCore-OfflineTravelCinema/tree/develop)
[![Android CI (develop)](https://github.com/onassau/StreamCore-OfflineTravelCinema/actions/workflows/android.yml/badge.svg?branch=develop)](https://github.com/onassau/StreamCore-OfflineTravelCinema/actions/workflows/android.yml)

An add-on for [StreamCore](https://github.com/onassau/StreamCore/tree/develop#readme). It puts films and episodes from your own subscription on your phone or tablet, so everybody can watch on the plane, in the car and on the campsite. No internet needed. For Android phones and tablets, version 10 or later. Free and open source, in English and Dutch.

<!-- version -->
| | Stable | In development |
| --- | --- | --- |
| Branch | [`main`](https://github.com/onassau/StreamCore-OfflineTravelCinema/tree/main) | [`develop`](https://github.com/onassau/StreamCore-OfflineTravelCinema/tree/develop) |
| Version | **v0.1.0** (build 2) | **v0.1.0** (build 2) |
| Get it | [**Download the app**](https://github.com/onassau/StreamCore-OfflineTravelCinema/releases/tag/v0.1.0) | [Test build](https://github.com/onassau/StreamCore-OfflineTravelCinema/actions/workflows/android.yml?query=branch%3Adevelop+is%3Asuccess) |
| What’s new | [Changes in v0.1.0](CHANGELOG.md#v010--ready-before-you-leave-signed-release--build-2) | [Changes in v0.1.0](CHANGELOG.md#v010--ready-before-you-leave-signed-release--build-2) |
<!-- /version -->

New here? Go to [Get started](#get-started). Do you have the test build? Remove it first; that also deletes the films in it. [How that works](docs/guide/installation.md#from-a-test-build-to-the-release)

| | |
| --- | --- |
| **Two taps** | In the three dots of every film and episode, with the real size |
| **It arranges itself** | It waits for Wi-Fi and goes on after an interruption |
| **On the big screen too** | A film that is ready plays on your TV, without a hitch |
| **Sealed** | Stored encrypted, by an app that cannot go online |

## What Offline Travel Cinema adds

<img src="docs/images/showcase/ready.webp" alt="Two taps, watch anywhere. The three dots of a film, a film on its way and one that is ready." width="100%">

### Two taps, watch anywhere

Open the three dots of a film or episode and choose **Make available offline**. One quiet line shows how far it is. A whole season goes in one go. After that you just press play, with or without internet.

![At home the film goes to your device; on the road it needs no internet.](docs/diagrams/tour/ready.svg)

[Read more about making titles available](docs/features/make-available-offline.md) · In StreamCore: the three dots of a title

<img src="docs/images/showcase/library.webp" alt="Everything that is ready, in one place. The Offline library and a title in it." width="100%">

### It arranges itself

Put on a few titles in the evening and leave your phone alone. It waits for Wi-Fi, and for the charger if you like. Is somebody watching through the same subscription? Then that comes first. Everything that is ready stands together, with how far you were.

![It continues with the screen off, waits while somebody watches, and goes on where it stopped.](docs/diagrams/tour/queue.svg)

[Read more about when it fetches](docs/features/make-available-offline.md#it-arranges-itself) · In StreamCore: the **Library** tab, **Offline**. In this app: **When to fetch**

<img src="docs/images/showcase/tv.webp" alt="Film night, without a hitch. A film that is ready with the button Play on the TV, and the remote." width="100%">

### Film night on the TV

Make the film ready during the day. In the evening tap **Play on the TV**: your phone gives it to the TV over your own Wi-Fi. A hiccup at your provider cannot interrupt it any more, and your phone is the remote.

![The film comes in during the day, the TV plays it in the evening, your phone is the remote.](docs/diagrams/tour/night.svg)

[Read more about film night](docs/features/film-night.md) · In StreamCore: a title that is ready, **Play on the TV**

<img src="docs/images/showcase/away.webp" alt="Chosen on your phone, ready on the tablet. Choosing the tablet for a film, and the message that it is ready there." width="100%">

### Chosen on your phone, ready on the tablet

Pick a film, the next episodes or the whole trip on your phone, and choose the tablet. It fetches them itself and tells you when they are ready. This works together with [Synced Devices Mesh](https://github.com/onassau/StreamCore-SyncedDevicesMesh/tree/develop#readme) on both devices.

![You choose the film on your phone, the tablet fetches it, and your phone hears that it is ready.](docs/diagrams/tour/away.svg)

[Read more about another device](docs/features/another-device.md) · In StreamCore: the three dots of a title

<img src="docs/images/showcase/keep.webp" alt="An ordinary file? Your call. The menu of a film that is ready with Save locally, and the switch in the settings." width="100%">

### An ordinary file? Your call

Would you rather have a film as an ordinary file? Switch on **Save locally**. It then stands at every title that is ready, and asks for your screen lock first. Only keep what you are allowed to keep.

![A title that is ready, the screen lock, and a file in the place you choose.](docs/diagrams/tour/keep.svg)

[Read more about saving locally](docs/features/save-locally.md) · In StreamCore: **Settings > Add-ons > Watch without internet**

<img src="docs/images/showcase/trip.webp" alt="Packed, checked, on your way. Planning a trip, the departure check and the screen for a child." width="100%">

### Ready for the trip

Say when you leave and how long you are on the road. StreamCore tells whether there is enough to watch and whether it fits. The departure check really plays a piece of every title, so you know at home that it works. Then hand over the kids screen: only the titles you chose, and how many episodes still fit before you arrive.

![Plan the trip, check that every title plays, and give your child a simple screen.](docs/diagrams/tour/trip.svg)

[Read more about trips](docs/features/trips.md) · In StreamCore: the **Library** tab, **Offline**, then **Plan a trip**

<img src="docs/images/showcase/fill.webp" alt="The trip packs itself. A suggestion for the trip, and a series that stays three episodes ahead." width="100%">

### The trip packs itself

Tap **Fill the trip for me** and get titles for the whole journey: the next episodes, your watchlist and your favorites. Pick the language your children understand, and a film without it is noticed at home. For a series there is **Always three episodes ahead**: after every episode the next one comes in by itself.

![A suggestion for the trip, a check of your language, and the next three episodes ready.](docs/diagrams/tour/fill.svg)

[Read more about a trip that fills itself](docs/features/trips.md#a-trip-that-fills-itself) · In StreamCore: the page of your trip

## Everything it can do

| Feature | Where you switch it on or find it |
| --- | --- |
| [Films, episodes and seasons offline](docs/features/make-available-offline.md) | StreamCore: the three dots of a title |
| [Only on Wi-Fi, only while charging](docs/features/make-available-offline.md#it-arranges-itself) | This app: **When to fetch** |
| [Film night on the TV](docs/features/film-night.md) | StreamCore: a title that is ready |
| [Ready on another device](docs/features/another-device.md) | StreamCore: the three dots of a title, with Mesh |
| [Save locally](docs/features/save-locally.md) | StreamCore: **Settings > Add-ons > Watch without internet** |
| [Plan a trip, with a departure check](docs/features/trips.md) | StreamCore: **Library**, **Offline**, **Plan a trip** |
| [Kids screen](docs/features/trips.md) | StreamCore: **Library**, **Offline**, **Kids screen** |
| [Fill the trip, three episodes ahead](docs/features/trips.md#a-trip-that-fills-itself) | StreamCore: the page of your trip, or the three dots of a season |
| Remove titles | StreamCore or this app, at every title: **Remove** |

## Get started

<img src="docs/images/showcase/start.webp" alt="Link once, then two taps per film. The menu of a film, and the Offline library." width="100%">

Link it once. After that it is two taps per film.

![Install next to StreamCore, allow once, open the three dots at a film.](docs/diagrams/tour/start.svg)

1. **Install.** Put [this app](https://github.com/onassau/StreamCore-OfflineTravelCinema/releases/tag/v0.1.0) next to [StreamCore v0.9.4](https://github.com/onassau/StreamCore/releases/tag/v0.9.4). [Step by step](docs/guide/installation.md)
2. **Connect.** Open StreamCore. It finds the add-on; choose **Trust and pair**.
3. **Choose a film** and tap **Make available offline**.

## Latest release notes

**v0.1.0 (build 2), stable, 31 December 2026**

The first release.

- Films, episodes and whole seasons ready without internet, in two taps.
- It waits for Wi-Fi, goes on after an interruption and never gets in the way of somebody who watches.
- Stored encrypted, by an app without internet access.
- Trips, the kids screen, film night on the TV and titles on another device, together with StreamCore.

Getting films ready, saving locally and playing on the TV were tried on a real phone on 31 December 2026, with test builds. Trips, the kids screen and another device were tested on a test device only. [What is tested](docs/technical/testing.md) · [The full release notes](docs/releases/v0.1.0.md) · [All changes, version by version](CHANGELOG.md)

## Privacy

<img src="docs/images/showcase/sealed.webp" alt="Sealed, and without internet access. The setup page and the storage of the add-on." width="100%">

Every film is locked with its own key, and only StreamCore on this device can open it. This app cannot go online, so it cannot send anything. It never sees the address or password of your provider. No ads, no tracking, no account. Films stay until you remove them.

![Every block has a seal; the app never has internet access, an address or a password.](docs/diagrams/tour/sealed.svg)

[How your films are kept](docs/guide/privacy.md)

## The handbook

| Chapter | For |
| --- | --- |
| [1. Getting started](docs/README.md#1-getting-started) | Installing and connecting |
| [2. Everything it adds](docs/README.md#2-everything-it-adds) | One page per feature |
| [3. Settings and help](docs/README.md#3-settings-and-help) | Privacy, and what to do when something fails |
| [4. How it works](docs/README.md#4-how-it-works) | The technical side, for the curious |
| [5. Building along](docs/README.md#5-building-along) | For developers |

[StreamCore](https://github.com/onassau/StreamCore/tree/develop#readme) · [Metadata Companion](https://github.com/onassau/StreamCore-MetadataCompanion/tree/develop#readme) · [Synced Devices Mesh](https://github.com/onassau/StreamCore-SyncedDevicesMesh/tree/develop#readme) · [Which versions work together](https://github.com/onassau/StreamCore/blob/develop/docs/compatibility.md) · [Report a problem](https://github.com/onassau/StreamCore-OfflineTravelCinema/issues) · [Support the project](https://github.com/onassau/StreamCore/blob/develop/SUPPORT.md)

> The panels show the real apps with invented films; the drawn pictures are illustrations.

Made by **oNassau**.
