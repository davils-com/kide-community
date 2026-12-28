# Contributing to Kide

Thank you for helping to build Kide. This document explains how a change gets in. The binding rules for code, tests and
the build are in [AGENTS.md](AGENTS.md); read it before your first change.

## Code of Conduct

Everyone who takes part follows the [Code of Conduct](CODE_OF_CONDUCT.md).

## How to Contribute

1. Open an issue for anything larger than a small fix, so the approach can be agreed on first. Security problems are
   never reported as an issue; see [SECURITY.md](SECURITY.md).
2. Branch from `develop` and keep the change to one concern.
3. Run `./gradlew check` until it is green. It needs JDK 25, network access and, until Kiro has a release, a local build
   of Kiro, see [README.md](README.md).
4. Open a pull request against `develop` and describe what changed and why.

## The Public API Is a Gate

`kide-sdk/kide-sdk-core/api` records the binary API of the SDK. A deliberate change is recorded with
`./gradlew kreateApiDump`, gets an entry in [CHANGELOG.md](CHANGELOG.md) and, when it breaks compatibility, waits for the
next major version. The engine has no API that others may rely on.

## Changing a Dependency

Every dependency, the classpath of `build-logic` included, is locked and verified. A new dependency other than a library
of JetBrains or Davils needs the approval of a maintainer. AGENTS.md names the commands that refresh the locks and the
verification metadata; review what they changed.

## Snapshots and Releases

`gradle.properties` holds the version in development. Every push to `develop` publishes the SDK as a `-SNAPSHOT` to
`https://repo.davils.com/snapshots`. A release is the tag of that version without a `v`, such as `1.0.0`, pushed on a
commit of `main`; the pipeline signs the SDK, publishes it to `https://repo.davils.com/releases` and attests it. A
release needs a released Kiro in the catalog. Before the tag, the version gets its section in
[CHANGELOG.md](CHANGELOG.md).

## Commit Messages

Conventional Commits in English with the module as scope, such as `feat(sdk): name the version of the SDK` or
`fix(engine): end the process after a failed start`. A breaking change is marked with `!` and a `BREAKING CHANGE:`
footer.
