# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## Unreleased

### Added

- **The plugin SDK in `kide-sdk-core`.** A plugin is one class that extends `Plugin` and describes its settings, its
  pages, its menus, its shortcuts and its state in one block. It gets the one HTTP client of Kide, its files, its log,
  its events and its windows ready to use, and `Sdk.version` names the version of the SDK that it declares its range
  for.
- **Plugins at run time.** The page "Plugins" installs an archive by drag and drop or from a file, shows its publisher,
  its icon and what it asks for, and switches, updates and removes a plugin without a restart. Only signed plugins run,
  from publishers the user or an administrator trusts. `--safe-mode` starts without plugins and
  `--allow-unsigned-plugins` takes unsigned ones for development, unless the policy forbids it.
- **`META-INF/kide/plugin.yaml` in `kide-sdk-manifest`**, the only manifest of a plugin, with `icon.svg` beside it.
- **The Gradle plugin `com.davils.kide.plugin` in `kide-sdk-gradle`**, which packs a plugin with its libraries, checks
  the archive as Kide does with `kide-sdk-archive` and signs it.
- **`testPlugin` in `kide-sdk-testing`**, which runs a plugin in a test with answers the test gives.
- **The example `examples/ping`**, a complete plugin with a page, settings, a shortcut and tests.
- **The engine in `kide-engine-core` and `kide-engine-desktop`**, a desktop program that shows a splash screen and then
  an empty window. It ends in order when its main window closes, whatever else is open, or the process is asked to end.
- **Layers the build enforces.** Every class of the engine has the type of its layer from Kiro, the controllers start
  and stop with their page, and `ArchitectureTest` breaks the build when a layer knows too much.
- **Windows in the middle of the screen.** Every window opens there, also one of a plugin, unless it has a place of its
  own. A window opened from another one always opens in the middle of that one, and its place is never kept.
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
