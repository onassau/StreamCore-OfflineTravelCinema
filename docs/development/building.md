# Building the app

[Handbook](../README.md) · [Maintainer guide](../../AGENTS.md) · [Security checks](../continuous-security.md)

An Android app of its own, package `nl.streamcore.offline`. It has no permission to use the internet; the checks stop a build that asks for it.

## Before you begin

- JDK 17
- Android SDK 35
- Gradle 8.9

## Building and testing

```sh
gradle :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

GitHub also runs all four apps together in the [Ecosystem Integration Gate](https://github.com/onassau/StreamCore/blob/develop/docs/ecosystem-gate.md). [What was tested beyond that](../technical/testing.md)

## Pictures and drawings of the documentation

| What | Tool |
| --- | --- |
| Screens | [The real apps with invented titles](../../tools/render/README.md) |
| Product panels | `node tools/showcase.mjs <fonts> <screens>` |
| Drawings | `python3 tools/explain.py` |
| Version tables and badges | `python3 tools/docs-check.py --write`, from `docs/versions.json` |

## Where it is going

![Now: your phone, your tablet, trips that fill themselves and the TV. Next: storage on Android TV. Later: watching together.](../diagrams/tour/roadmap.svg)

Next: storage on an Android TV, and positions that go back to your other devices after a trip. Later: watching together on two tablets. These are plans, not claims about what exists. [Roadmap of all apps](https://github.com/onassau/StreamCore/blob/develop/docs/development/roadmap.md)

## Next

[Branches](../branches.md) · [Releasing](../release-process.md) · [Architecture](../technical/architecture.md)
