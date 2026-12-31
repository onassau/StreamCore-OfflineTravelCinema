# Offline Travel Cinema handbook

[What this app does, in pictures](../README.md) · [What changed](../CHANGELOG.md) · [Handbook of StreamCore](https://github.com/onassau/StreamCore/blob/develop/docs/README.md)

This handbook reads from front to back: first you install the app, then you discover what it adds, then you look up a solution. The last two chapters are for people who want to know how it works inside.

![StreamCore opens the stream and passes on the content; this app stores it sealed and gives it back to the player](diagrams/tour/flow.svg)

## 1. Getting started

| Page | You learn |
| --- | --- |
| [Installing and connecting](guide/installation.md) | Download the test build, connect with StreamCore, settings |

## 2. Everything it adds

| Page | You learn |
| --- | --- |
| [Making titles available offline](features/make-available-offline.md) | Films, episodes and seasons, and when they are fetched |
| [Film night on the TV](features/film-night.md) | Ready during the day, on the big screen in the evening |
| [Ready on another device](features/another-device.md) | Choose on your phone, watch on the tablet |
| [Saving locally](features/save-locally.md) | A title as an ordinary file |
| [Trips](features/trips.md) | The departure check, the kids screen, and a trip that fills itself |

## 3. Settings and help

| Page | You learn |
| --- | --- |
| [The settings](guide/installation.md#settings) | Wi-Fi, charging and saving locally |
| [Privacy and protection](guide/privacy.md) | How your films are kept |
| [Troubleshooting](guide/troubleshooting.md) | A symptom, the cause and what to do |
| [Which versions work together](https://github.com/onassau/StreamCore/blob/develop/docs/compatibility.md) | StreamCore and the add-ons, per build |

## 4. How it works

| Page | Explains |
| --- | --- |
| [Architecture](technical/architecture.md) | Who does what, sealed storage and the contract |
| [What is tested](technical/testing.md) | On a test device, on a phone, and what is open |
| [The StreamCore half](https://github.com/onassau/StreamCore/blob/develop/docs/technical/offline.md) | How StreamCore opens the stream and plays the title |

## 5. Building along

| Page | Explains |
| --- | --- |
| [Building the app](development/building.md) | Tools, tests, pictures and plans |
| [Branches](branches.md) | Names and the way to `develop` and `main` |
| [Releasing](release-process.md) | Signing and test builds |
| [Security checks](continuous-security.md) | What is scanned before anything is published |

Something wrong or missing on a page? [Tell us](https://github.com/onassau/StreamCore-OfflineTravelCinema/issues).
