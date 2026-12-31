# Making titles available offline

<img src="../images/showcase/ready.webp" alt="Two taps, watch anywhere. The three dots of a film, a film on its way and one that is ready." width="100%">

Put films and episodes on your phone or tablet at home, and watch them on the plane, in the car or on the campsite.

![At home the film goes to your device; on the road it needs no internet.](../diagrams/tour/ready.svg)

## Before you begin

[Install the app and connect it](../guide/installation.md) with StreamCore.

## Making a title available

1. In StreamCore, open the three dots of a film, a version or an episode.
2. Select **Make available offline**. You see the real size as soon as it is known.

You are done when the line at the title says that it is ready. Until then it shows the progress; tap it to pause or remove.

**A whole season.** The three dots of a season take all of it. StreamCore tells the size and the free space first.

![A film that is ready, a season on its way, and the Offline library](../images/offline.webp)

*Invented titles of the demo.*

## Watching

Press play as always. StreamCore uses the title on the device when it is ready, and continues where you were. Without internet StreamCore opens in the **Offline** library: the **Library** tab, then **Offline**. It shows what is ready, what is on its way, and how much space it takes.

## It arranges itself

<img src="../images/showcase/library.webp" alt="Everything that is ready, in one place. The Offline library and a title in it." width="100%">

![It continues with the screen off, waits while somebody watches, and goes on where it stopped.](../diagrams/tour/queue.svg)

You can leave your phone alone. Titles come in one by one, also with the screen off and after a restart. Under **When to fetch** in this app you choose Wi-Fi only (on by default) and only while charging.

| Rule | How |
| --- | --- |
| Watching comes first | A transfer through the account that somebody watches with stops at once, and continues afterwards |
| One connection | One title at a time |
| An interruption costs little | It goes on where it stopped when the server supports that, otherwise it starts again |
| A half title does not count | Ready only when the length is right and the file is not protected |
| Titles stay until you remove them | No expiry, no need to go online |
| Not possible | Live TV, protected or segmented streams (HLS), and servers that do not tell the size |

## Making room

Select **Remove** at a title, in StreamCore or in this app. Nothing is removed by itself, unless you ask for that at [a series that stays ahead](trips.md#always-three-episodes-ahead).

## Limits

- Films and episodes. No live TV, no protected streams, and no streams that consist of loose parts (HLS).
- The film is kept as your provider sends it; nothing is converted.
- Only store what you are allowed to keep.

## Related

[Film night on the TV](film-night.md) · [Ready on another device](another-device.md) · [Why a title waits](../guide/troubleshooting.md#the-title-waits) · [How it works](../technical/architecture.md)
