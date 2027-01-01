# Kide

Kide is the desktop IDE of Davils: an open engine that everything else extends as a plugin. The engine and the plugin
SDK are open source; some plugins of Davils will need a license.

Kide is in development and has no release yet. Today it starts, shows its splash screen, opens a window, has settings
for its look, its language and its log, and runs plugins. What the window holds comes from them.

## Modules

| Module | Purpose |
|---|---|
| `kide-sdk/kide-sdk-core` | The plugin SDK: what a plugin compiles against. It hands on [Kaddon](https://github.com/davils-com/kaddon), the addon system every plugin is built on, Kiro, Compose and the HTTP client |
| `kide-sdk/kide-sdk-manifest` | The manifest `META-INF/kide/plugin.yaml` and the icon of a plugin |
| `kide-sdk/kide-sdk-archive` | Packs a plugin into one archive and checks it as Kide does |
| `kide-sdk/kide-sdk-gradle` | The Gradle plugin `com.davils.kide.plugin`, which packs, checks and signs a plugin |
| `kide-sdk/kide-sdk-testing` | `testPlugin`, which runs a plugin in a test |
| `kide-engine/kide-engine-core` | The engine: the application on [Kiro](https://github.com/davils-com/kiro), its splash screen and its window |
| `kide-engine/kide-engine-desktop` | The program for the desktop |
| `kide-plugin/kide-plugin-git` | The plugin Git, a tool window at the right and a page behind an entry in the menu; empty so far |
| `kide-plugin/kide-plugin-mail` | The plugin Mail, which reads over IMAP and sends over SMTP for several accounts |
| `kide-plugin/kide-plugin-terminal` | The plugin Terminal, the shells of the computer in a tool window at the bottom |

A plugin compiles against the SDK and never against the engine.

The engine is built from the layers `app`, `data`, `domain`, `infrastructure` and `presentation`, with a package for
each window below `presentation/window`. [AGENTS.md](AGENTS.md#structure-of-the-engine) says what belongs where.

## Run

Kide needs JDK 25.

```bash
./gradlew :kide-engine:kide-engine-desktop:run
```

Kiro 1.0.0 has no release yet. Until then, publish it from its own repository to this machine first:

```bash
./gradlew kreateLocalPublish -Pkreate.local=false
```

That builds the native code of Kiro for the platform it runs on and needs CMake and Ninja.

## Plugins

The page "Installed plugins" of the settings shows what is installed. Drop the file of a plugin on it or choose the file
there. Kide checks it, shows its publisher and what it asks for, and installs it when you agree. A plugin runs at once,
without a restart, and can be switched off, updated with a newer file and removed on the same page.

| Start Kide with | To |
|---|---|
| `--safe-mode` | Start without plugins, such as after one that causes trouble |
| `--allow-unsigned-plugins` | Take plugins nobody signed for this one start, while you develop one |

"Allow unsigned plugins" on the same page does that for good. It is off until you turn it on. Once you turn it off, the
plugins nobody signed stop, and the page says why.

Kide comes without plugins, also without those in this repository. Build them, turn on "Allow unsigned plugins" and
install the two files on the same page:

```bash
./gradlew :kide-plugin:kide-plugin-git:packPlugin :kide-plugin:kide-plugin-mail:packPlugin :kide-plugin:kide-plugin-terminal:packPlugin
```

They lie in `build/kide` of each plugin and end in `-unsigned.jar`.

### Your first plugin

A plugin is a project of its own. Its `build.gradle.kts` names Kotlin and the plugin of the SDK, which adds the SDK
itself:

```kotlin
plugins {
    kotlin("jvm") version "2.5.0"
    kotlin("plugin.compose") version "2.5.0"
    kotlin("plugin.serialization") version "2.5.0"
    id("com.davils.kide.plugin") version "1.0.0"
}
```

`src/main/resources/META-INF/kide/plugin.yaml` says what the plugin is. An `icon.svg` beside it is its picture:

```yaml
id: com.acme.hello
name: Hello
version: 1.0.0
entry: com.acme.hello.HelloPlugin
sdk: ^1.0
capabilities: [kide.files, kide.pages]
```

And one class describes the plugin:

```kotlin
class HelloPlugin : Plugin<Hello>({
    val settings = settings(defaults = HelloSettings(), title = Message.of("Hello")) {
        text(HelloSettings::name, label = Message.of("Name")) { value -> copy(name = value) }
    }

    start { Hello(files = files, scope = scope, settings = settings.get()) }
    stop { hello -> hello.close() }

    val page = page(HelloRoute, id = "hello", title = Message.of("Hello")) { hello -> HelloPage(hello) }
    val greetings = toolWindow(
        route = GreetingsRoute,
        id = "greetings",
        title = Message.of("Greetings"),
        icon = IconKey("message-square"),
        place = ToolWindowPlace.Bottom,
        badge = { hello -> hello.unread.map { count -> Badge.Count(count) } },
    ) { hello -> GreetingsPage(hello) }
    menu(Menus.Main) {
        item(page, icon = IconKey("activity"))
        item(greetings)
    }
    menuBar {
        into(MenuBarSection.ViewTools) { item(page) }
        menu(id = "hello", title = Message.of("Hello")) {
            action(id = "greet", title = Message.of("Greet"), isEnabled = { hello -> hello.canGreet }) { hello ->
                hello.greet()
            }
            toggle(id = "loud", title = Message.of("Loud"), isOn = { hello -> hello.isLoud }) { hello, isOn ->
                hello.speak(isOn)
            }
        }
    }
    tray { hello -> item(label = "Hello", onClick = hello::greet) }

    inject(Slots.Projects.Toolbar) { hello ->
        Button(onClick = { page.search(hello.name) }) { Text("My projects") }
    }
})
```

The settings of a plugin stand under "Plugins" and are found by the search. Plugins that belong together name the same
`topic` in `settings`, a `SettingsTopic`, and share a dropdown there as soon as there are two of them.

`menuBar` adds to the menu bar of Kide. `into` puts entries into one of its menus; `MenuBarSection` names every place
there, and those of Kide always come first. `menu` adds a menu of its own beside "Window". Both take pages, actions,
marks with `toggle`, one of several with `choice`, commands of the keyboard, submenus with `group` and lists that change
with `entries`. What an entry shows follows the state of the plugin, and an entry that cannot be chosen now is grey
instead of gone. Every action gets the project of its window in `project` and is grey without one, unless it says
`needsProject = false`. If an action fails, the bell says which one; if the state of an entry fails, only that entry
turns grey.

`tray` adds entries to the menu of the tray, between those of Kide. One entry stands there itself, two or more share a
submenu with the name of the plugin.

`inject` adds something to a page of Kide, beside what stands there. `Slots` names the places: the toolbar, the rows and
the section of the page with the projects, the page "New project", what a project shows without a tab and the pages of the
appearance, the themes, the language and the log. `page` reads what the page shows in `state` and does there what the user can do,
such as to search or to open a project. Every such change needs `kide.pages` among the `capabilities` and passes the
same checks as a click; in the settings it waits until the user applies it. Kide limits the room and shows the name of
the plugin above each section. If the content throws, Kide builds the window again without it. A tab or a tool window
that throws is taken out alone: a message with "Reload" stands in its place, and everything else keeps its state.

`theme` adds a theme to those the user can choose under "Themes". A `ColorScheme` of Kiro names as many of the twelve base
colors as it likes, and single roles and the colors of a terminal where they should differ; the rest follows from them:

```kotlin
theme(
    id = "night-meadow",
    scheme = ColorScheme(name = "Night meadow", isDark = true, base = mapOf(BaseColor.Accent to Mint)),
)
```

`Menus.Main` is the menu in the window of a project and `Menus.Start` the one beside the list of the projects. In a
project every `page` opens as a tab.

`toolWindow` adds a tool window, an icon in the strip at the right or at the bottom of a project that opens beside the
tabs. Its content is free, and so are the buttons in its head with `actions`. `badge` marks the icon. `place` says where
it stands first and where the user may move it: `Right` and `Bottom` allow both strips, `RightOnly` and `BottomOnly` keep
it at theirs. Every tool window can go into a window of its own and its icon can be hidden, but it never becomes a tab.
Keep what must survive that in the state of the plugin or in `rememberSaveable`: a plain `remember` begins anew in
another window.

`notices` in `start` tells the user something, with a page to open if there is one. It stands behind the bell in the
title bar until the user removes it or Kide ends:

```kotlin
notices.show(Notice(title = Message.of("The build failed"), level = NoticeLevel.Error, route = ReportRoute))
```

With `outside` the system shows a short message of its own while the user works in another application. It may appear on
a locked screen, so it names nothing that belongs to the user.

`start` runs once and creates the state of the plugin, here `Hello`. Every page, menu, shortcut and entry of the tray
gets that same object until the plugin is unloaded. In `start` everything Kide offers is at hand: `files`, `data`,
`log`, `events`, `windows`, `plugins` and `scope`, which ends with the plugin. `files` needs `kide.files` among the
`capabilities` of the manifest. `service<PluginData>()` names the directory `data` stands for on the disk, for a program
that is given a file of the plugin. What a library of the plugin logs through SLF4J goes into the log of Kide.

A plugin that is made of more than one part describes them with `services`: how long each lives, how it is closed and what
stands in for it in a test. Kide creates a service when it is first asked for, `early` ones side by side before `start`,
and closes them all when the plugin is unloaded:

```kotlin
services {
    early<Config<GitSettings>> { settings.get() }
    live { single<Git> { GitProcess(files = service()) } }
    mock { single<Git> { GitMock() } }
    perProject<Repository>(close = Repository::close) { Repository(git = service(), project = service()) }
}
start { Commits(git = service(), services = this) }
```

`service()` finds them in `start` and in another service, `currentService()` in a page, `of(project)` and `of(window)`
those of a place. `perProject` and `perWindow` end with the project and with the window, `factory` creates one for each
call, and `expiry` lets what was looked up be looked up again. `openSession()` opens a place for what is described with
`perSession`, such as a tab, which ends with `close()` or with its project. `allServices()` finds every service of a type,
and `on(HostSystem.Linux) { }` describes what there is only on one system. What Kide offers is found the same way, such as
`service<Projects>()`, and needs the same capability. A plugin never sees what Kide or another plugin is made of.

A plugin with `kide.secrets` among its capabilities keeps passwords, tokens and keys in `secrets`, never in a file or in
its settings. Kide encrypts them with a key in the keychain of the system and keeps nothing where there is none. A name
is no secret and may stand in the log:

```kotlin
secrets.write(name = "accounts/work", secret = password)
secrets.read("accounts/work") { password -> connect(password) }
```

They stay when the plugin is updated, and go when the user removes it with its data.

`openSettings` takes the user from a page of the plugin to one it has in the settings, such as for a login:

```kotlin
openSettings(AccountRoute(id = "work"))
```

A plugin with `kide.projects` among its capabilities sees the open projects in `projects`, and with `kide.files` it
reaches their files through `files`. A page asks for the project of its window with `currentProject()`.
`projectTemplate` adds a kind of project to the page "New project"; the plugin describes the files, and Kide writes all
of them or none:

```kotlin
projectTemplate(id = "notes", title = Message.of("Notes")) { _ -> text(path = "README.md", text = "# $name\n") }
```

With `kide.projects` a plugin also remembers something for each project, outside its directory. `state` takes the
definition and gives access to it, and Kide reads the file of an earlier version through its migrations:

```kotlin
val opened = state(configuration<OpenNotes>(id = "open-notes"))
```

A plugin with `kide.terminals` among its capabilities works with the terminals of a project. `terminals` adds profiles,
snippets and kinds of links to them, and `service<Terminals>()` opens one, shows or starts a command in it and waits for
its end. What a terminal shows stays with the user; a plugin learns only the code its own command ended with:

```kotlin
terminals {
    snippet(id = "status", title = Message.of("Status"), text = "git status")
    link(id = "issue", pattern = Regex("#[0-9]+")) { hello, text -> hello.openIssue(text) }
}
```

```kotlin
val terminal = service<Terminals>().open(project, TerminalRequest(command = "./gradlew check", isStarted = true))
val code = terminal?.end()
```

A test runs the plugin as Kide does, with its files in a directory of its own:

```kotlin
testPlugin(HelloPlugin(), settings = "name: Ada") {
    state.greet() shouldBe "Hello Ada"
    open(HelloRoute) shouldBe true
    tray.choose("Hello") shouldBe true
    openProject("Nori")
    menuBar.choose("Hello", "Greet") shouldBe true
}
```

The settings of a plugin outlive its releases. A later version of them takes a definition with a migration, and a test
checks that none is lost. The directory `configurations` of the plugin holds the versions and a sample of each; run the
test once with `KIRO_FREEZE_CONFIGURATIONS=true` to add a new one:

```kotlin
testPlugin(HelloPlugin()) { configurations.verify() }
```

With `mode = ServiceMode.Mock` it runs with its services for a test, and `replacements` puts others in the place of single
ones, also of those of Kide:

```kotlin
testPlugin(GitPlugin(), mode = ServiceMode.Mock, replacements = { single<Clock> { StoppedClock } }) {
    services.service<Git>().branch shouldBe "main"
}
```

`menuBar` reads the menu bar as the user sees it and chooses an entry by the way to it, the menus of Kide under their
English names. `Window` draws the page or the tool window that `open` opened, `notices` holds what the plugin told the
user, and `Added` draws what the plugin adds to a page within `runComposeUiTest`, and `pages` says what the page shows
and what the plugin did there:

```kotlin
setContent { Added(Slots.Projects.Toolbar) }
onNodeWithText("My projects").performClick()
pages.projects.calls shouldBe listOf(PageCall("search", "Ada"))
```

`./gradlew checkPlugin` finds what Kide would refuse. `./gradlew assemble` writes the archive to `build/kide`, signed
once there is a key. Create one and keep it out of the repository:

```bash
keytool -genkeypair -alias acme -keyalg EC -groupname secp256r1 -dname "CN=ACME" -validity 1095 -storetype PKCS12 -keystore acme.p12 -ext KeyUsage=digitalSignature -ext ExtendedKeyUsage=codeSigning
```

Name it as `KIDE_SIGNING_KEYSTORE` and its password as `KIDE_SIGNING_PASSWORD` in the environment. Kide refuses a plugin
once the certificate has expired.

### Plugins for administrators

`plugins.yaml` in the directory of the policy, `/etc/xdg/kide/policy` on Linux, decides for every user:

```yaml
policy:
  userTrust: false
  unsigned: false
  publishers:
    - |
      -----BEGIN CERTIFICATE-----
      ...
      -----END CERTIFICATE-----
  blockedPublishers: ["<SHA-256 fingerprint of a certificate>"]
  blockedPlugins: [com.acme.hello]
```

`userTrust` says whether a user may accept a publisher that is not named here. `unsigned: false` forbids unsigned plugins:
the setting is locked and `--allow-unsigned-plugins` has no effect.

## Projects

The first start asks for the theme and the language. Then the start window lists the last projects, sorts them by name,
place or time, finds them, opens a directory and creates a new project. The menu at its side leads to the installed
plugins and to the settings. Every project opens in a window of its own; the menu with its
name in the title bar leads back to the list or closes the project.

A project is a directory. Kide keeps what belongs to it in `.kide/project.yaml`, a file made to be checked in: it holds
no path of your computer, no time and no secret. An existing directory opens as it is, without a new file. The list of
the last projects stays with you, in `~/.local/state/kide` on Linux, and removing an entry never touches the directory.

An administrator skips the questions of the first start with `isCompleted: true` in `onboarding.yaml`.

### Tabs and tool windows

The menu at the left of a project opens a page as a tab, or brings it to the front when it is open. Ctrl and a click open
it beside the others. The icons at the right and at the bottom open the tool windows of the plugins.

The menu goes from the title bar to the bottom of the window. Drag its edge to change its width, up to where only its
icons are left; a double click on the edge brings the usual width back. The button at its top and Alt+1 collapse
it to its icons and expand it again, and in a narrow window it collapses by itself. Its icons never go away. Each
project keeps the width and whether the menu is collapsed.

The title bar holds three buttons. The magnifier opens the command palette, which finds the pages, the tool windows, the
commands, the settings and the recent projects. The bell shows what Kide and its plugins have to say, with the number of
what is unread, and the gear opens the settings.

Drag a tab onto another group, onto an edge, onto a strip or out of the window; areas show where it lands. A tool window
goes to the other strip, if its plugin allows that, or out of the window, and never becomes a tab. Outside, both become a
window of their own that shows just that one page or tool window, without tabs and without a margin around it. "Back to
the project" in its title bar puts it back, and what opens from there becomes a tab of the project. The menu of a tab or
an icon, on a right click, does the same without dragging.

The three dots at the end of a strip list its tool windows and hide or show the icon of each. A tool window whose icon is
hidden still opens from the menu and from the command palette, which brings the icon back.

| Shortcut | Does |
|---|---|
| Alt, or F10 | Go into the menu bar, on Windows and Linux |
| Ctrl+Shift+N | Create a project |
| Ctrl+O | Open a project |
| Ctrl+Q | Quit Kide |
| Alt+1 | Collapse the menu to its icons, or expand it |
| Ctrl+P | Search the menu |
| Ctrl+Shift+P | Open the command palette |
| Ctrl+W | Close the tab |
| Ctrl+Tab, Ctrl+Shift+Tab | Next and previous tab |
| Ctrl+K, then an arrow to the right or down | Put the tab beside or below the others |
| Ctrl+K, then O | Open the tab in its own window |
| Ctrl+K, then I | Put a window back into the project |
| Ctrl+Shift+F12 | Hide the tool windows |

On macOS Cmd stands for Ctrl, except with Tab. Each of them can be changed in `shortcuts.yaml`.
Kide keeps the arrangement of each project on this computer, never in the directory of the project. The next start brings
it back, with every window at its place, or in the middle of the project when its screen is gone. A tab of a plugin that
is not there keeps its place until the plugin is back. If the file with the arrangement is damaged, Kide puts it aside,
begins with an empty one and says so.

### Terminal

The plugin Terminal opens the shells of the computer at the bottom of a project, in its folder. The arrow beside the plus
lists what it found: the shell of the login, those in `/etc/shells` and in `PATH`, and on Windows PowerShell, the command
prompt, Git Bash and WSL. Nothing runs while it looks. Terminals lie in tabs and beside each other, and after a restart
their tabs, splits, shells and folders come back, never what they showed. The colors follow the theme of Kide.

| macOS | Windows and Linux | What it does |
|---|---|---|
| Cmd+T, Cmd+W | Ctrl+Shift+T, Ctrl+Shift+W | Open a terminal and close it |
| Cmd+D, Cmd+Shift+D | Ctrl+Shift+D, Ctrl+Shift+E | Another one at the right or below |
| Cmd+Shift+Enter | Ctrl+Shift+Enter | Show only this terminal, and all again |
| Cmd+Shift+], Cmd+Shift+[ | Ctrl+PageDown, Ctrl+PageUp | Next and previous terminal |
| Cmd+C, Cmd+V, Cmd+A | Ctrl+Shift+C, Ctrl+Shift+V, Ctrl+Shift+A | Copy, paste and select all |
| Cmd+K | Ctrl+Shift+K | Clear the output |
| Cmd+Plus, Cmd+Minus, Cmd+0 | Ctrl+Plus, Ctrl+Minus, Ctrl+0 | Larger, smaller and usual text |
| Cmd+Up, Cmd+Down | Ctrl+Shift+Up, Ctrl+Shift+Down | Previous and next command |
| Cmd+Shift+A | Ctrl+Shift+O | Select the output of the command |
| Cmd+F | Ctrl+Shift+F | Find in the output and the history, also with a regular expression |
| Cmd+Shift+M | Ctrl+Shift+M | Select and copy with the keyboard |
| Cmd+Shift+L | Ctrl+Shift+L | Choose a link, a path or a hash with the keyboard |
| Cmd+B | Ctrl+Shift+B | Bookmark the line |
| Cmd+Shift+Up, Cmd+Shift+Down | Ctrl+Shift+PageUp, Ctrl+Shift+PageDown | Previous and next bookmark |
| Shift+PageUp, Shift+PageDown, Shift+Home, Shift+End | The same | Move through the history |

Drag to select, with Alt as a rectangle, click twice for a word and three times for a line. Ctrl or Cmd with a click opens
a link, and Kide shows where it leads first. Kide asks before several lines are pasted, before a program writes to the
clipboard and before a terminal closes in which a program runs. No program can read the clipboard.

The menu of a terminal has the rest: give it a name, lock it against typing, type in all shown terminals at once, save
what it shows as text or as a page, record it, and insert a snippet from the settings. It saves an arrangement of tabs
and splits and opens it again. Kide tells when a command that took longer than 30 seconds ends, and on request when a
terminal shows something new or has gone quiet, each only while you do not see it. Naming, locking, typing everywhere,
saving and recording take a shortcut in `shortcuts.yaml`.

Programs show pictures in the ways of Kitty, Sixel and iTerm2, texts of another size and several cursors. "Show pictures
from programs" in the settings turns the pictures off.

Zsh, Bash, Fish, PowerShell, Elvish and Nushell tell Kide where a command begins and ends, and the command prompt of
Windows tells where its prompt stands. Kide then marks each command as running, done or failed, jumps between them and
says how each ended and how long it took, selects what one wrote, and a click into the line you type moves the cursor
there. For that Kide starts the shell with a small file of its own, which reads yours first and changes none of them.
"Work together with the shell" in the settings turns it off, and a profile with arguments goes without it.

Profiles for a shell with arguments, a folder and variables of its own stand in the file of the settings:

```yaml
defaultProfile: work
profiles:
  - id: work
    name: Work
    shell: /bin/bash
    arguments: [--norc]
    folder: ~/work
    variables: { STAGE: test }
    look: ghostty
    hosts: [build-server]
```

`look` takes the colors of another terminal from its settings, which Kide only reads: `kitty`, `ghostty`, `alacritty`,
`konsole` or `windows-terminal`. Without it, or when its settings are missing, the colors of Kide apply. With `folders`
and `hosts` a terminal takes the colors of a profile as long as it is in one of these folders or on one of these
computers.

An administrator decides what a terminal may do, as with every setting: `allowedShells` names the shells that start,
`clipboard: forbid` keeps programs from writing to the clipboard, and `areLinksOpened`, `isPictureShown`, `isSavable` and
`isRecordable` turn off links, pictures, saving and recording.

## Menu bar

A project has a menu bar at the top left: "File", "Edit", "View", "Navigate", the menus of plugins, "Window" and "Help".
Where the title bar has no room for them, they stand behind one button. What cannot be done now is grey and stays at its
place. The start window, the settings and a page in a window of its own have no bar, but their shortcuts work.

Alt or F10 leads into the bar, the arrows move in it, Enter chooses and Escape leads back to where you were. While Alt
is held, a letter of each menu is underlined; Alt with that letter opens it, unless a shortcut such as Alt+1 has the
same keys. "Edit" works with the text field you used last and copies nothing out of a field for a password.

On macOS it is the menu bar of the system, the same for every window. "Settings", "About Kide" and "Quit" are in the
menu "Kide" there, and the entries of "Edit" show no keys, because the text field handles them itself.

"About Kide" shows the edition, the version, Java and the operating system, and copies them for a report.

## Tray

While Kide runs, its icon stands in the tray. A click on it brings the window to the front, and its menu opens Kide or
the settings, holds what the plugins add and quits Kide. Kide still ends when its last project or the start window
closes. On Linux the desktop decides whether there is a tray: KDE Plasma, Xfce and Cinnamon have one, GNOME needs the
extension AppIndicator.

## Settings

"Settings" at the side of the start window opens the settings, and so do the gear in the title bar of a project and
Ctrl+Alt+S, or Cmd+Option+S on macOS. They are there once the first start is done. A change waits in the
bar that floats above the page until you apply or reset it, and Kide asks before you leave a page or close the window
with changes in it. Kide stores the settings as YAML, in `~/.config/kide` on Linux; a file changed by hand applies at
once.

Pages that belong together share a dropdown, and the line above a page says where it is. The search at the top left,
also behind Ctrl+F, finds every setting by its name, those of plugins included. While you type, only what matches stays
visible; Enter goes to the setting and Escape shows everything again.

| File | Holds |
|---|---|
| `appearance.yaml` | `mode`, which is `system`, `light` or `dark`, `textScale`, where 1.0 is 14 points, and `interfaceScale`, where 1.0 is 100 % |
| `onboarding.yaml` | `isCompleted`, whether the first start is done |
| `language.yaml` | The language and the region |
| `logging.yaml` | The level of the log, its files, how long they are kept and what is masked |
| `shortcuts.yaml` | The shortcuts |

### Files of another version

A later Kide reads every file an earlier one wrote. A file of a newer Kide is read but never changed, so that nothing in
it is lost when you go back, and a file with a mistake stays as it is while the last valid values or the defaults
apply. What Kide remembers by itself, such as the size of a window or the arrangement of a project, starts anew when
its file is damaged, and the old one stays beside it with `refused` in its name. The bell in a project tells each of it.

### For administrators

The same files in `/etc/xdg/kide` set defaults for every user of a Linux computer. Those in `/etc/xdg/kide/policy`
enforce a value: Kide shows it, and the user cannot change it. This `logging.yaml` enforces the level and a year of
logs:

```yaml
level: info
sinks:
  file:
    retention:
      maxAge: 365d
```

The files of a policy belong to the administrator and must not be writable for anyone else. A policy Kide cannot read
stops the start, so that nothing runs without it.

## Log

Kide writes its log to `~/.local/state/kide/logs/kide.log` on Linux, one JSON object per line after the Elastic Common
Schema. The settings show the place on this computer. A new file begins every day and at 32 MiB, old ones are compressed
and are deleted after 30 days or once all of them take more than 1 GiB. Passwords, tokens and personal data are masked.

The console shows the same records in color, one part of a line per color, when it is a terminal.

- The first records of a start, until the settings are open, go to the console only.
- A second Kide of the same user cannot write to the same file and logs to the console.
- After a crash Kide keeps a report without the message of the error in `~/.local/state/kide/crashes`, at most 20 of
  them and for 30 days.
- The log is not protected against changes by somebody who can write to the file. Send it to a central system where you
  need that.

## Language

Kide speaks English and German. French, Spanish, Italian, Dutch, Polish, Turkish and Arabic are drafts that nobody who
speaks the language has reviewed yet. It follows the language of the system. Choose another one in the settings
or in `language.yaml`:

```yaml
language: fr
region: FR
```

An administrator sets the language for every user with the same file in the shared directory, `/etc/xdg/kide` on Linux,
and enforces it with the one in `/etc/xdg/kide/policy`.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) and the binding rules in [AGENTS.md](AGENTS.md). Report a security problem as
[SECURITY.md](SECURITY.md) describes, never as an issue.

## License

[Apache License 2.0](LICENSE). The name and the logo are trademarks of Davils and not covered by it, see
[NOTICE](NOTICE).
