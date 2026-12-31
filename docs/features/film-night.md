# Film night on the TV

<img src="../images/showcase/tv.webp" alt="Film night, without a hitch. A film that is ready with the button Play on the TV, and the remote." width="100%">

Make a film ready during the day and watch it on the TV in the evening. Your phone gives it to the TV over your own Wi-Fi, so a hiccup at your provider or your internet cannot interrupt it.

![The film comes in during the day, the TV plays it in the evening, your phone is the remote.](../diagrams/tour/night.svg)

## Before you begin

Good Wi-Fi, and the device stays on and at home, preferably on the charger. Its screen may be off. The TV must know the format of the file: the picture and the sound are never changed. An MKV for a TV that does not know MKV is [repacked while it plays](https://github.com/onassau/StreamCore/blob/develop/docs/technical/stream-to-device.md#mkv-for-a-tv-that-does-not-know-it). When the TV refuses a film, StreamCore tells what kind of file it is and whether the TV fetched it. On 31 December 2026 the owner played a film that was ready on the TV; an earlier version was refused by an LG TV.

## Playing on the TV

1. In StreamCore, open the title in the **Offline** library.
2. Select **Play on the TV** and choose your TV.

You are done when the film starts. Your phone is the remote. The next stored episode follows by itself.

**Stream to TV** in the three dots of a film does the same: StreamCore uses the title on the device when it is ready. [How a TV is found, and which TVs work](https://github.com/onassau/StreamCore/blob/develop/docs/features/stream-to-tv.md)

![A film that is ready, the button for the TV, and the remote](../images/film-night.webp)

**Your account stays free.** Making other titles ready goes on during the film, and somebody else can watch through the same account.

## What happens to the file

It leaves the sealed storage in parts, only while the TV plays, at a random address that ends with the session. It crosses your own network unencrypted, because TVs do not offer anything else. It is not stored on the TV.

## Related

[Making titles available offline](make-available-offline.md) · [Problems with a TV](https://github.com/onassau/StreamCore/blob/develop/docs/features/stream-to-tv.md#when-it-does-not-work) · [How streaming to a TV works](https://github.com/onassau/StreamCore/blob/develop/docs/technical/stream-to-device.md)
