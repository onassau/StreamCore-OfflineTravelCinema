# Branching

The same strategy as [StreamCore](https://github.com/onassau/StreamCore/blob/develop/docs/branches.md) and its other add-ons.

| Ref | Purpose and rule |
| --- | --- |
| `main` | Default branch and release line. Receives reviewed releases and governance changes by PR. |
| `develop` | Integrated, technically verified development line. Every increment lands here by PR. |
| `feature/v000-topic`, `fix/*`, `chore/*` | One bounded change, started from verified `develop`, PR to `develop`. |
| `release/vX.Y.Z` | Reviewed candidate cut from `develop` with `main` history included; PR to `main` after publication. |

- Merge with a merge commit after `Android CI required gates` is green. Green CI is not physical acceptance and not approval to publish.
- Never force-push or delete `main`, `develop` or a release branch.

The files in `.github/rulesets/` describe this protection. GitHub does not apply them by itself; they are imported in Settings → Rules.
