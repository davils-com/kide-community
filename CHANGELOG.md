# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## Unreleased

### Added

- **Windows remember their size.** The start window and each project open in the size they had last, maximized if they
  were, in the middle of the screen. A new project starts with the size used last.
- **Files that survive a new version.** Every file Kide keeps has a version, and a test holds each of them against
  samples of earlier ones. A file of a newer Kide is read and never changed, a broken one is kept while the defaults
  apply, and the bell tells both. `configurations.verify()` in `testPlugin` checks the settings of a plugin the same
  way.
- **New logos.** Kide has a new phoenix, and the splash screen shows the logo of Davils beside it. Small ones stay sharp.
- **Sample data with `--mock`.** A development build starts with made-up projects and plugins, keeps nothing and says so
  in every window. A release refuses it.
- **The plugin SDK in `kide-sdk-core`.** A plugin is one class that extends `Plugin` and describes its settings, its
  pages, its menus, its part of the menu bar, its shortcuts, its entries of the tray and its state in one block. It
  gets the files of Kide, its log, its events and its windows ready to use, and `Sdk.version` names the version of the
  SDK that it declares its range for.
- **Services of a plugin.** `services` of the SDK describes what a plugin is made of, for the plugin, for each project
  or for each window, with a variant for tests. `service()` and `currentService()` find them and what Kide offers, and
  Kide closes them when their place or the plugin ends. `testPlugin` chooses the variant and replaces single ones.
  `openSession()` adds a place the plugin ends itself, `allServices()` finds all of a type and `on()` chooses by
  operating system.
- **Secrets of a plugin.** With the capability `kide.secrets` a plugin keeps passwords, tokens and keys in `secrets`. Kide
  encrypts them with a key in the keychain of the system, hands each plugin only its own, and deletes them when the user
  removes a plugin with its data. `testPlugin` keeps them in memory.
- **Connections and web content of a plugin.** A plugin that connects to other computers names the capability
  `kide.network`, and Kide says so before the installation. The SDK hands on the web view of Kiro.
- **`openSettings` for plugins.** A plugin opens the settings of Kide on a page of its own.
- **The plugin Mail.** It reads mail over IMAP and sends it over SMTP, for several accounts. It stands in one tab with a
  command bar, the folders, the list and the reading pane, where a person also writes. The list groups mails by date and
  conversation, filters them and marks, moves, archives or deletes several at once, by mouse or keyboard. Drafts lie on
  the server, sent mails in the folder for them, and each account has a signature. Several accounts share one inbox,
  unless the user turns that off. Accounts and their logins are entered in the settings only, where a table shows them;
  the general page says when a mail counts as read and what an answer quotes. Passwords lie encrypted in the secrets of
  Kide. It keeps whom a person writes to as contacts and completes their addresses.
- **Plugins at run time.** The page "Installed plugins" installs an archive by drag and drop or from a file, shows its
  publisher, its icon and what it asks for, and switches, updates and removes a plugin without a restart. Only signed
  plugins run, from publishers the user or an administrator trusts. `--safe-mode` starts without plugins and
  `--allow-unsigned-plugins` takes unsigned ones for development, unless the policy forbids it.
- **`META-INF/kide/plugin.yaml` in `kide-sdk-manifest`**, the only manifest of a plugin, with `icon.svg` beside it.
- **The Gradle plugin `com.davils.kide.plugin` in `kide-sdk-gradle`**, which packs a plugin with its libraries, checks
  the archive as Kide does with `kide-sdk-archive` and signs it.
- **Resources of a plugin.** Compose finds the fonts, pictures and files in the archive of a plugin, also those of a library
  that Kide brings itself.
- **`testPlugin` in `kide-sdk-testing`**, which runs a plugin in a test as Kide does.
- **Themes.** "Appearance" in the settings has a page "Themes" that chooses one theme for the light and one for the dark
  appearance, creates, renames, changes, copies and deletes themes of the user, and imports and exports them as files. Each
  lies in `themes/<id>.yaml` beside the settings, names twelve base colors and, where it wants to, single roles and the
  colors of a terminal, and follows its file at run time. Colors that are hard to read are told beside them. An
  administrator can fix the themes, add their own and forbid those of the user. If a chosen theme is missing, Kide shows
  its own and says so. `theme` of the SDK adds the theme of a plugin.
- **Plugins on the pages of Kide.** `inject` of the SDK adds something to the page with the projects and to each of its
  rows, to "New project", to the first page of a project and to the settings of the appearance, the themes, the language
  and the log. A plugin reads what the page shows and, with the capability `kide.pages`, does there what the user can do. Kide
  limits the room and names the plugin above each section. `testPlugin` draws it and remembers what it does.
- **Windows that survive a plugin.** If what a plugin adds to a page fails, Kide builds the window again without it, and
  the page "Installed plugins" says so until the plugin is switched off and on.
- **Tabs, splits and windows in a project.** The menu opens every page as a tab. Tabs can be split in every direction,
  dragged into another group, onto an edge or out of the window, where each becomes a window of its own that holds just
  its content, without tabs and without a margin.
  All of it works with the keyboard and the menu of a tab as well. The menu at the side has a search and its groups
  as dropdowns, and goes down to the bottom of the window. Its edge changes its width, which each project keeps, and in
  a narrow window, with the button at its top or with Alt+1 it collapses to its icons, which never go away.
- **Tool windows.** Icons at the right and at the bottom open them. `toolWindow` of the SDK registers one, with a badge
  and buttons in its head if it likes, and `testPlugin` shows it. A tool window moves to the other strip or into a window
  of its own, slides open and shut, and never becomes a tab. With `ToolWindowPlace.RightOnly` and `BottomOnly` a plugin
  keeps it at one strip. The three dots at the end of a strip hide its icons and bring them back.
- **A menu bar** at the top left of a project, and the one of the system on macOS. It holds the projects, editing, the
  view, the way back and forward, the tabs and windows, the log and "About Kide". What cannot be done now is grey, a
  small window shows one button instead, and Alt or F10 and underlined letters lead through it without a mouse.
  `menuBar` of the SDK adds entries to every one of its menus and menus of a plugin's own, with marks, lists that
  change and the project of the window; `testPlugin` reads the bar and chooses its entries. An entry that fails is told
  in the bell.
- **New shortcuts:** Ctrl+Shift+N creates a project, Ctrl+O opens one and Ctrl+Q quits Kide, after every window was
  asked.
- **"About Kide"**, a dialog with the edition, the version, Java and the operating system, which copies them for a
  report.
- **A command palette** behind the magnifier in the title bar of a project and Ctrl+Shift+P. It finds the pages, the tool
  windows, the commands, what plugins add to the menu bar, the settings and the recent projects.
- **The plugins Git and Terminal** in `kide-plugin`, not delivered with Kide. Git has a tool window at the right and a
  page behind an entry in the menu and is empty so far. `packPlugin` writes their archives.
- **A terminal.** The plugin Terminal runs the shells of the computer at the bottom of a project, in tabs and beside each
  other, with the colors of the theme, a history, links, profiles and settings. Tabs, splits, shells and folders come back
  with the next start. It asks before several lines are pasted, before a program writes to the clipboard and before a
  running program ends. `folderOf` of `Projects` in the SDK names the directory of an open project for it, and the
  service `PluginData` the one of the data of a plugin.
- **Commands in the terminal.** Zsh, Bash, Fish, PowerShell, Elvish and Nushell tell where a command begins and ends,
  without a change to a file of the user. Kide marks how each ended, jumps between them, selects the output of one and
  moves the cursor to a click. A profile can take the colors of Kitty, Ghostty, Alacritty, Konsole or Windows Terminal.
- **Pictures in the terminal.** Programs show pictures in the ways of Kitty, Sixel and iTerm2, texts of another size and
  several cursors. A setting turns the pictures off.
- **More comfort in the terminal.** It finds text with a regular expression, selects and chooses links with the keyboard,
  keeps bookmarks, names and arrangements, inserts snippets, types in several terminals at once, locks one, and saves or
  records what it shows. Kide tells when a long command ends and, on request, when a terminal shows something new or goes
  quiet. Profiles and snippets are edited in the settings, and an administrator can turn off links, pictures, saving,
  recording, the clipboard and shells one by one.
- **Terminals for other plugins.** With the capability `kide.terminals` a plugin opens a terminal in a project, shows or
  starts a command, waits for its end, and adds profiles, snippets and kinds of links. It never reads what a terminal
  shows.
- **More for plugins.** `state` remembers something for each project, and the settings have fields for a font, a color,
  several lines and a list of items with fields of their own.
- **Messages of the system.** A notice with `outside` also appears outside of Kide while the user works in another
  application.
- **The arrangement of a project comes back** with the next start: its tabs, splits, tool windows and windows, each on
  its screen. What a missing plugin showed keeps its place until the plugin is back. A damaged file never keeps a
  project from opening.
- **Notices.** The bell in the title bar of a project holds what went wrong and what plugins say with `notices` of the
  SDK, counts what is unread and opens the page a notice is about.
- **A crash that stays in its place.** A tab or a tool window that fails is replaced by a message with "Reload". Every
  other one keeps its state, in every window.
- **Unsigned plugins as a setting.** "Allow unsigned plugins" is off at first and asks before it is turned on. Turning it
  off stops them. An administrator can forbid it.
- **The engine in `kide-engine-core` and `kide-engine-desktop`**, a desktop program that shows a splash screen and then
  the start window. It ends in order when its last project or the start window closes, whatever else is open, or the
  process is asked to end.
- **A first start with three steps**: a welcome, light or dark colors and the language. A choice applies at once.
  "Skip" ends it with the defaults, and an administrator can leave it out with `onboarding.yaml`.
- **A setup that carries the phoenix on.** It glides over from the splash screen, turns into the sun, the moon or a globe
  with every choice and flies off at the end. A new theme opens in a circle from the click, the globe turns to the
  region of the language, and where the system asks for less motion everything stands there at once.
- **Projects.** The start window lists the last ones in a table with their name, their place and their age, sorts, finds
  and opens them and creates new ones, completely or not at all. A menu at its side leads to the projects, the plugins
  and the settings, and a plugin adds its own entries with `Menus.Start`. Each project opens in a window of its own.
  What Kide keeps in a project, `.kide/project.yaml`, can be checked in; opening a directory changes nothing in it.
  When the directory of an open project is gone, a notice above its pages says so until it is back. A project taken off
  the list leaves nothing of it in the files of Kide.
- **Projects for plugins.** `projects` and `currentProject()` of the SDK name the open ones, `projectTemplate` adds a
  kind of project and `kide.projects` asks for the access. `testPlugin` opens and creates projects.
- **Layers the build enforces.** Every class of the engine has the type of its layer from Kiro, the controllers start
  and stop with their page, and `ArchitectureTest` breaks the build when a layer knows too much.
- **Windows in the middle of the screen.** Every window opens there, also one of a plugin, unless it has a place of its
  own. A window opened from another one always opens in the middle of that one, and its place is never kept.
- **Pages in the middle of their window.** Every page of every window has the same width at most, the same edges and the
  same title. A larger window leaves room at both sides, as a website does, and changes the size of nothing.
- **A splash screen of code.** Symbols of source code rise like embers and build the phoenix of Kide from the bottom to
  the top as the addons of the engine start. It names the edition, Community, and shows the phoenix at once where the
  user asks for less motion. The first window is built once the phoenix stands, so that its flight never stops halfway.
- **Nine languages.** The engine speaks English and German, and French, Spanish, Italian, Dutch, Polish, Turkish and
  Arabic as drafts. It follows the language of the system or the one in `language.yaml`, which an administrator can
  enforce.
- **Settings** in a window of their own, behind the menu of the start window, the gear in the title bar of a project and
  Ctrl+Alt+S, once the first start is done. They hold light or dark
  colors or those of the system, the font size from 8 to 32 points, the scale of the whole interface, the language and
  the log. An administrator can set defaults and enforce values.
- **A tray** with the phoenix. Its menu opens Kide and the settings and quits Kide, and a plugin adds its own entries
  with `tray` of the SDK.
- **Changes the user applies.** Nothing in the settings takes effect while it is being changed. A bar that floats above
  the page applies the changes or resets them, and Kide asks before a page or the window is left with changes in it.
- **A search in the settings.** It finds every page and every setting by its name, in the language of the application
  and also those of plugins, and shows up to ten hits with the way to them. While the user types, only what matches
  stays visible. Ctrl+F leads to it.
- **Dropdowns and a breadcrumb in the settings.** Pages that belong together share a dropdown as soon as there are two,
  on every level. Plugins share one with a `SettingsTopic` of the SDK. The breadcrumb says where the open page is.
- **A console to read.** Every part of a line of the log has its own color, and only what failed is red. What libraries
  log through SLF4J is part of the log.
- **A log on the disk.** Kide writes JSON after the Elastic Common Schema, masks secrets and personal data, begins a new
  file every day and at 32 MiB and keeps 30 days and at most 1 GiB. Level, days and size are settings. Broken settings
  of the log leave the defaults in force.
