# Trips

<img src="../images/showcase/trip.webp" alt="Packed, checked, on your way. Planning a trip, the departure check and the screen for a child." width="100%">

Going away for longer? Say when you leave and how long you are on the road. StreamCore helps you pack. You do not need a trip to watch offline: [two taps per title](make-available-offline.md) are enough.

![Plan the trip, check that every title plays, and give your child a simple screen.](../diagrams/tour/trip.svg)

## Planning a trip

In the Offline library, tap **Plan a trip**. Choose when you leave and how long you are on the road. Two bars tell whether there is enough to watch and whether it fits. While the length of a title is not known yet, a film counts as 100 minutes and an episode as 30, and the total gets a "±". What you make available offline from then on comes along by itself.

![Planning a trip, the departure check, and the screen for a child](../images/travel.webp)

## The departure check

The **departure check** plays a piece at the start, the middle and the end of every title, without sound or picture on the screen. It reads from the device only, so the result is the same in airplane mode. You see the length and the languages of the audio, and whether the battery needs the charger. A title that this device cannot play is found at home. The result belongs to that one file: a title that is fetched again is checked again.

## The kids screen

An adult chooses which titles may be seen; nothing appears there by itself. The child sees those posters, large, and one button that goes on where it was. During the trip it tells how many episodes still fit before you arrive. It stays after a restart of the app. The lock in the corner asks for the screen lock of the device; without a screen lock you hold it for three seconds. It closes off StreamCore, not the device: pin the app in Android if your child should stay in it.

## Back home

After the arrival time you keep everything, or remove the titles of the trip in one go. Nothing goes by itself.

The trip and the checks are kept encrypted on this device. The add-on does not know about them.

## A trip that fills itself

<img src="../images/showcase/fill.webp" alt="The trip packs itself. A suggestion for the trip, and a series that stays three episodes ahead." width="100%">

![A suggestion for the trip, a check of your language, and the next three episodes ready.](../diagrams/tour/fill.svg)

On the page of your trip, select **Fill the trip for me**. StreamCore makes a suggestion for the time that is still open. It takes turns between what is on the device already, the next episodes and the films you did not finish, your watchlist and your favorites, so that no single series fills the trip. Films you have seen stay out. Everything is chosen except what is known to lack the wished sound; tap a title to change that. The size follows title by title, because the provider sees no more than one connection.

![Three episodes ahead, a suggestion for the trip, and a warning about the sound](../images/fill.webp)

## Always three episodes ahead

You find this in the three dots of a season. The next three episodes that you did not watch are ready. When you have watched one, the next is added. With StreamCore open that happens at once; otherwise Android gives a turn when there is a network. The rules for Wi-Fi and charging count as always, and in a hotel its Wi-Fi is Wi-Fi. Two things to know:

- **Watched episodes stay**, unless you switch on **Take watched episodes off this device**. Then only what you watched after that moment goes, and nothing goes while a stored title plays.
- **An episode that you remove yourself does not come back**, until you switch it off and on again.

StreamCore knows where you are from the positions of your own profile, so remembering positions must be on.

## The right sound

Choose a language on the trip page; without it, the language you set in the player counts. For a film StreamCore reads the first part of the stream before it is fetched, at most once a week and never while the account is in use. If the sound is missing, it looks at the confirmed versions of the same film and offers the one that has it. For a season only the first episode is checked. Languages can be read from MKV files. For other files, and for a track without a language, StreamCore does not know, and then it asks nothing.

## Limits

- Released with v0.1.0 and StreamCore v0.9.3. In test builds of StreamCore it is there from build 123, and filling a trip from build 126.
- The departure check and the kids screen still have to be tried on a real trip.

## Related

[Making titles available offline](make-available-offline.md) · [Sending a trip to the tablet](another-device.md) · [Profiles in StreamCore](https://github.com/onassau/StreamCore/blob/develop/docs/features/profiles.md)
