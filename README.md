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
| `--allow-unsigned-plugins` | Take plugins nobody signed, while you develop one |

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
    menu(Menus.Main) { item(page, icon = IconKey("activity")) }
    tray { hello -> item(label = "Hello", onClick = hello::greet) }

    inject(Slots.Projects.Toolbar) { hello ->
        Button(onClick = { page.search(hello.name) }) { Text("My projects") }
    }
})
```

The settings of a plugin stand under "Plugins" and are found by the search. Plugins that belong together name the same
`topic` in `settings`, a `SettingsTopic`, and share a dropdown there as soon as there are two of them.

`tray` adds entries to the menu of the tray, between those of Kide. One entry stands there itself, two or more share a
submenu with the name of the plugin.

`inject` adds something to a page of Kide, beside what stands there. `Slots` names the places: the toolbar, the rows and
the section of the page with the projects, the page "New project", the first page of a project and the pages of the
appearance, the language and the log. `page` reads what the page shows in `state` and does there what the user can do,
such as to search or to open a project. Every such change needs `kide.pages` among the `capabilities` and passes the
same checks as a click; in the settings it waits until the user applies it. Kide limits the room and shows the name of
the plugin above each section. If the content throws, Kide builds the window again without it.

`Menus.Main` is the menu in the window of a project and `Menus.Start` the one beside the list of the projects.

`start` runs once and creates the state of the plugin, here `Hello`. Every page, menu, shortcut and entry of the tray
gets that same object until the plugin is unloaded. In `start` everything Kide offers is at hand: `files`, `data`,
`log`, `events`, `windows`, `plugins` and `scope`, which ends with the plugin. `files` needs `kide.files` among the
`capabilities` of the manifest. What a library of the plugin logs through SLF4J goes into the log of Kide.

A plugin with `kide.projects` among its capabilities sees the open projects in `projects`, and with `kide.files` it
reaches their files through `files`. A page asks for the project of its window with `currentProject()`.
`projectTemplate` adds a kind of project to the page "New project"; the plugin describes the files, and Kide writes all
of them or none:

```kotlin
projectTemplate(id = "notes", title = Message.of("Notes")) { _ -> text(path = "README.md", text = "# $name\n") }
```

A test runs the plugin as Kide does, with its files in a directory of its own:

```kotlin
testPlugin(HelloPlugin(), settings = "name: Ada") {
    state.greet() shouldBe "Hello Ada"
    open(HelloRoute) shouldBe true
    tray.choose("Hello") shouldBe true
}
```

`Added` draws what the plugin adds to a page within `runComposeUiTest`, and `pages` says what the page shows and what
the plugin did there:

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

`userTrust` says whether a user may accept a publisher that is not named here, and `unsigned` whether
`--allow-unsigned-plugins` has an effect.

## Projects

The first start asks for the theme and the language. Then the start window lists the last projects, sorts them by name,
place or time, finds them, opens a directory and creates a new project. The menu at its side leads to the installed
plugins and to the settings. Every project opens in a window of its own; the menu with its
name in the title bar leads back to the list or closes the project.

A project is a directory. Kide keeps what belongs to it in `.kide/project.yaml`, a file made to be checked in: it holds
no path of your computer, no time and no secret. An existing directory opens as it is, without a new file. The list of
the last projects stays with you, in `~/.local/state/kide` on Linux, and removing an entry never touches the directory.

An administrator skips the questions of the first start with `isCompleted: true` in `onboarding.yaml`.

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
