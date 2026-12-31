# What is tested

Every pull request runs the unit tests, lint, a check that no APK asks for internet access, and the security scan. This page tells what was seen beyond that, and what was not.

## On an emulator, 28 December 2026

The code that became StreamCore build 122 and this app, build 1, on an Android 14 emulator with a test server.

| What | Result |
| --- | --- |
| Linking in one step from the start screen of StreamCore | Works |
| The real size before the first tap | Works |
| A transfer while this app has no internet permission | Works |
| Only mobile data | Waits, and starts by itself on Wi-Fi |
| Wi-Fi off and on during a transfer | Continues where it stopped |
| A restart of the device during a transfer | Continues where it stopped, without opening an app |
| An update of the app during a transfer | Continues |
| Playing starts during a transfer | The transfer stops within a second, and continues after closing the player |
| Airplane mode | StreamCore opens on the Offline library and the film plays |
| A whole season | Three episodes came in one after the other |

Ten device tests cover the queue, the sealed storage and writing an ordinary file. In that last one the file is byte for byte the original.

## On a phone, 31 December 2026

The owner used StreamCore v0.9.3 (build 164) with this app (build 2) on an own phone, with a real provider, and reported these as good:

| What | Result |
| --- | --- |
| A whole film, with the screen off | Comes in and is ready |
| A restart of the phone halfway | It goes on where it was |
| Watching while something is fetched | Watching goes first |
| **Save locally**, and the file in another player | Works |
| A film that is ready, on the TV | Plays |

Not tried yet in that round: airplane mode, the departure check, the kids screen, another device, three episodes ahead, and removing titles.

## Earlier, on a phone

The owner ran three separate trial apps on an Android 17 phone. A transfer went on for seven hours at night without errors, until the phone was restarted. Sealed storage was read faster than a film needs. These were trials, not this app.

## Still to confirm on a real phone

- Airplane mode after a restart, with smooth picture and sound. The emulator is too slow to judge that.
- Brands that stop apps in the background more strictly than Android itself.
- A tablet, and Android 10 to 13. There a visible service does the transfer; that was not run on a device.
