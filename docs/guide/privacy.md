# Privacy and protection

<img src="../images/showcase/sealed.webp" alt="Sealed, and without internet access. The setup page and the storage of the add-on." width="100%">

This app cannot go online. It never sees the address or password of your provider, and it keeps every film locked.

![Every block has a seal; the app never has internet access, an address or a password.](../diagrams/tour/sealed.svg)

## Who knows what

| | StreamCore | This app |
| --- | --- | --- |
| Your sources, accounts and addresses | Yes, on your device | Never |
| Which titles are ready | Yes | Yes: a name, a poster and a size |
| Permission to use the internet | Yes, to open your stream | No. Every version is checked for that before it is published |
| The keys of your films | No | Yes, locked in the secure storage of Android |

## How your films are kept

- Every film has a key of its own. Only StreamCore on this device can open it.
- There is no unlocked copy on your device, also not while you watch.
- Films stay until you remove them. They do not expire, and you never have to go online for them.
- They are left out of Android backups.

## What it does not protect against

Somebody who can unlock your device can watch in StreamCore. If you switched on [**Save locally**](../features/save-locally.md), such a person can also save a film, after the screen lock. That file is no longer protected.

## With a TV or another device

- On the [TV](../features/film-night.md) the film crosses your own Wi-Fi unencrypted, because TVs do not offer anything else. It is not stored there.
- To [another device](../features/another-device.md) goes which title you want, never the video, an address or an account.

No advertising, no tracking, no account. Only keep what you are allowed to keep.

## Related

[How sealed storage works](../technical/architecture.md#sealed-storage) · [Privacy of StreamCore](https://github.com/onassau/StreamCore/blob/develop/docs/guide/privacy.md)
