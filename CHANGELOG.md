# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## Unreleased

### Added

- **The plugin SDK in `kide-sdk-core`.** It hands on Kaddon, the addon system every plugin is built on, and `Sdk.version`
  names the version of the SDK that a plugin declares its range for.
- **The engine in `kide-engine-core` and `kide-engine-desktop`**, a desktop program that shows a splash screen and then
  an empty window. It ends in order when its window closes or the process is asked to end.
- **A splash screen of code.** Symbols of source code rise like embers and build the phoenix of Kide from the bottom to
  the top as the addons of the engine start. It names the edition, Community, and shows the phoenix at once where the
  user asks for less motion.
- **Nine languages.** The engine speaks English and German, and French, Spanish, Italian, Dutch, Polish, Turkish and
  Arabic as drafts. It follows the language of the system or the one in `language.yaml`, which an administrator can
  enforce.
- **Settings** in a window of their own, behind the gear in the title bar and Ctrl+Alt+S. They hold the font size from 8
  to 32 points, the scale of the whole interface, the language and the log. A change applies at once and is kept; an
  administrator can set defaults and enforce values.
- **A log on the disk.** Kide writes JSON after the Elastic Common Schema, masks secrets and personal data, begins a new
  file every day and at 32 MiB and keeps 30 days and at most 1 GiB. Level, days and size are settings. Broken settings
  of the log leave the defaults in force.
