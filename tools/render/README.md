# Screens of the README

Photographs the real screens without a device (Robolectric, native graphics), with invented titles. Nothing of this reaches an APK.

This app:

```sh
gradle -I tools/render/own/own.init.gradle.kts -Drender.own="$PWD/tools/render/own" \
  -Drender.posters="$(realpath ../StreamCore/Demo-data/posters)" :app:testDebugUnitTest --tests '*OwnRenderTest'
```

StreamCore with a shelf in memory in the place of this app. It uses the render test of the [Metadata Companion](https://github.com/onassau/StreamCore-MetadataCompanion/tree/develop/tools/render); run it in the StreamCore checkout:

```sh
gradle -I ../StreamCore-MetadataCompanion/tools/render/render.init.gradle.kts \
  -I ../StreamCore-OfflineTravelCinema/tools/render/core.init.gradle.kts \
  -Drender.companion="$(realpath ../StreamCore-MetadataCompanion)" \
  -Drender.offline="$(realpath ../StreamCore-OfflineTravelCinema)" \
  :app:testDebugUnitTest --tests '*OfflineRenderTest'
```

Add `-Drender.language=en` for the English app. The pictures appear in `build/render/`. `node tools/showcase.mjs <folder with @fontsource/inter> <folder with all pictures>` makes the panels, `python3 tools/explain.py` the drawings.
