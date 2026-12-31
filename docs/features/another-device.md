# Ready on another device

<img src="../images/showcase/away.webp" alt="Chosen on your phone, ready on the tablet. Choosing the tablet for a film, and the message that it is ready there." width="100%">

Choose on your phone what the tablet must have. The tablet fetches it itself and tells you when it is ready.

![You choose the film on your phone, the tablet fetches it, and your phone hears that it is ready.](../diagrams/tour/away.svg)

## Before you begin

- Offline Travel Cinema on the tablet.
- [Synced Devices Mesh](https://github.com/onassau/StreamCore-SyncedDevicesMesh/blob/develop/docs/guide/installation.md) on both devices, paired once.
- StreamCore from build 124 on both, with the same source.

Does your phone keep nothing itself? Then it needs no Offline Travel Cinema. Switch on **Make titles available on another device** there, under **Settings > Add-ons > Synchronization between devices**.

## Choosing a title

1. In StreamCore on your phone, open the three dots of a film.
2. Select **Make available on another device**, and choose the tablet.

You are done when the line at the film says that it is ready there.

The three dots of a season have it too: the next three episodes, or the whole season. On the page of a [trip](trips.md) one button sends every title of the trip. The trip itself goes along; a trip that is already planned there stays.

![Choosing a tablet for a film and for a season, and the progress for each device](../images/away.webp)

## Following it

A line at the film and the Offline library tell for each device what is ready. The answer comes when something changes, not for every percent. Take a title off the list to stop fetching it there. What is ready stays until somebody removes it on the tablet.

**When it arrives.** The devices find each other when both are on and reachable; until then the wish waits. If StreamCore is closed on the tablet, Android decides when it may work, and that can take a while. The rules of the tablet for Wi-Fi and charging count there.

## Continuing where the tablet stopped

When something was finished on the tablet, or nobody has watched for ten minutes, its next answer also tells where it stopped. The Offline library on your phone shows that at the tablet, with **Continue here**. One tap takes the positions of that tablet over. It never happens by itself, because somebody else may have been watching. What you watched on the phone later stays. This counts for titles that you asked for, until three weeks after you asked, and needs StreamCore build 127 on both.

## Who decides on the tablet

On the tablet the owner can switch off **My other devices may make titles available here**.

## What the messages mean

| You see | Meaning |
| --- | --- |
| Waiting until this device can be reached | The tablet is off, elsewhere, or not linked any more |
| Watching offline is not set up there yet | Offline Travel Cinema is missing or not linked there, or the owner switched this off |
| Not found | The tablet does not have this source or title, or its StreamCore is older than build 124 |
| The rest is not available there | The source of the tablet does not have those episodes |

## What travels

There goes: which title, as a token that only means something to a device with the same source; the numbers of the episodes; and the name, departure, length and chosen language of the trip. Back come the states and, for those titles only, how far they were watched and when. No address, account, password or video. Titles are never copied from tablet to tablet.

## Limits

- Released with v0.1.0 and StreamCore v0.9.3. Not tested between two physical devices yet.
- Titles are never copied from one device to the other: each fetches from its own subscription.

## Related

[Making titles available offline](make-available-offline.md) · [Synced Devices Mesh](https://github.com/onassau/StreamCore-SyncedDevicesMesh/blob/develop/docs/README.md) · [Devices that do not find each other](https://github.com/onassau/StreamCore-SyncedDevicesMesh/blob/develop/docs/guide/troubleshooting.md#reaching-each-other)
