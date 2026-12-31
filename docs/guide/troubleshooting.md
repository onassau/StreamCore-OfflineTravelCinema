# Troubleshooting

Look for the symptom. At every title the app tells in one line why it waits.

## Connecting

### There is no "Make available offline" in the three dots

**Cause.** The add-on is not connected, StreamCore is the stable version, or it is live TV.

**Solution.** Check **Settings > Add-ons > Watch without internet** in StreamCore. You need [StreamCore from build 122](installation.md#before-you-begin).

### StreamCore does not find the add-on after an update

**Cause.** You changed from a test build to a signed version, or the other way round. Those have different signatures.

**Solution.** Choose the add-on again and allow access again.

## Fetching

### The title waits

| It says | What to do |
| --- | --- |
| waiting: someone is watching | Nothing. It goes on by itself afterwards |
| waiting for Wi-Fi | Connect to Wi-Fi, or switch off **On Wi-Fi only** |
| waiting for the charger | Connect the charger, or switch off **Only while charging** |
| the server does not answer, trying again | Nothing. Your provider is away for a moment |
| too many connections, trying again | Something else uses your account. A provider keeps counting a closed connection for a while |
| waiting for StreamCore | Open StreamCore once |
| not enough storage | Remove something. 500 MB always stays free |

### The title failed

| It says | Meaning |
| --- | --- |
| refused by the provider | Your account may not open it now. Try whether it plays in StreamCore |
| no longer at the provider | The provider took it away. Choose another version |
| the source is gone or switched off | Switch the source on again in StreamCore |
| this kind of stream cannot be stored | It is protected, or consists of loose parts. Choose another version |
| file damaged, try again | Select **Try now** |

### It stops when the screen goes off

**Cause.** Some brands stop apps in the background more strictly than Android itself.

**Solution.** Allow both apps to work in the background in the battery settings of Android.

## Watching

### A title does not play on the TV

[What the TV needs](../features/film-night.md#before-you-begin)

### A title has the wrong language

**Solution.** Remove it and make another version available. You can hear the languages in the player first.

### My films are gone after reinstalling

**Cause.** Removing the app deletes the films and their keys.

**Solution.** Make them available again. To keep a film outside the app, use [**Save locally**](../features/save-locally.md).

## Reporting a problem

Open an [issue](https://github.com/onassau/StreamCore-OfflineTravelCinema/issues) with the version and build of both apps, your device, the steps, and the line that the app shows. Leave out the name of your provider.
