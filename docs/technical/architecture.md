# Architecture

Offline Travel Cinema keeps films and episodes on the device for [StreamCore](https://github.com/onassau/StreamCore). StreamCore decides **what** is kept and plays it. This app decides **when** it comes in, and stores it sealed.

<img src="../images/showcase/flow.webp" alt="StreamCore decides, this app keeps. The menu of a film in StreamCore, and the storage of the add-on." width="100%">

![StreamCore opens the stream and passes on the content; this app stores it sealed and gives it back to the player.](../diagrams/tour/flow.svg)

## Who does what

| | StreamCore | Offline Travel Cinema |
| --- | --- | --- |
| Knows | Sources, accounts, addresses, catalog, progress | A title, a poster, a size, and whose signature may ask |
| Does | Opens the stream, shows every button, plays | Queue, rules for Wi-Fi and charging, sealed storage, saving as a file |
| Never has | The keys of stored films | A server address, a password, or the permission to use the internet |

StreamCore works fully without this app and shows nothing about it then.

## Bringing a title in

1. StreamCore keeps a ticket: which source and which stream stand behind an id. For an account the ticket holds no user name or password. It is encrypted.
2. This app gets the id, a card (title, season, episode, year) and a small poster.
3. When the rules allow it, this app asks StreamCore for the content of that id from a certain byte. StreamCore makes the address at that moment, opens it and passes the bytes through a pipe.
4. The bytes are stored in sealed blocks. After an interruption it continues at the last complete block when the server supports that, and otherwise starts again.
5. Only when the length is right, the last block opens and the film is not protected, the title is ready. A half film never looks ready.

**One connection, and watching comes first.** StreamCore tells its own service through which account somebody watches. A transfer through that account stops at once and continues afterwards.

**With the screen off.** On Android 14 and later the transfer is a user-initiated data transfer job; before that a visible service. The part of StreamCore that opens streams runs in a process of its own, because Android puts a process that showed a screen to sleep a minute after the screen goes off.

**After a restart.** Android allows neither of these until an app is opened. An ordinary job that Android remembers itself therefore always stands beside it, and carries on until then in shorter rounds. It does not depend on a message about the restart, which some brands hold back.

**No estimate for Android.** Android holds back a job that it expects not to finish in time on the present connection. A film is large, so no size is given; every part that arrives is kept.

## Sealed storage

- Every film has its own 256-bit key. On disk it is only kept wrapped, by a key in the Android Keystore that never leaves it.
- A film is stored in blocks of 64 KB with AES-256-GCM. The number of the block and the size of the film are part of the check, so a changed, moved or missing block is noticed.
- The player gets a file descriptor. A block is opened when the player asks for it, also when seeking. No unsealed copy is ever on disk.
- Everything is in the private storage of the app and left out of backups. Films stay until you remove them: there is no expiry and no need to go online.

What it does not protect against: somebody who can unlock the device can watch in StreamCore, and may save a film with **Save locally**.

## Save locally

Off until you switch it on in StreamCore, under Settings → Add-ons → Watch without internet. It then appears at every title that is ready. Android asks for the screen lock, you choose a place, and an ordinary film file is written there. That file is outside the protection of this app.

## Trust between the apps

The owner allows one StreamCore, once, in this app. Its package and signing certificate are pinned and checked on every call; StreamCore does the same with this app. A test build and a signed release have different certificates, so choose the add-on again after switching.

## The contract

`IOfflineCall.aidl` and `OfflineWire.kt` are the same files in both apps; StreamCore defines them. Version 1. One call carries a number and a bundle, so a new operation never breaks an older app.

| Operation | Number | Direction |
| --- | --- | --- |
| List, add, remove, pause, resume | 1–5 | StreamCore → this app |
| Open for playback, poster, rules | 6–8 | StreamCore → this app |
| Fetch from a byte | 50 | This app → StreamCore |

Which versions work together: [compatibility](https://github.com/onassau/StreamCore/blob/develop/docs/compatibility.md).

## Limits

- Films and episodes only. No live TV, no protected or encrypted streams, no HLS, no conversion to another format.
- 500 MB always stays free for the device.
- One title at a time.
