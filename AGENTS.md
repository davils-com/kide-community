# AGENTS.md

Binding rules for every agent and every person working in this repository. Kide is the desktop IDE of Davils: an open
engine that everything else extends as a plugin. Plugins are addons of [Kaddon](https://github.com/davils-com/kaddon)
and compile against the SDK; the engine is an application on [Kiro](https://github.com/davils-com/kiro). Kide is
published under the Apache License 2.0, with security first, and is used in critical infrastructure. Some plugins of
Davils will be licensed; they never live in this repository.

## Repository

| Module | Artifact | Purpose |
|---|---|---|
| `kide-sdk` | - | The parent folder of the modules of the SDK, without a build file of its own |
| `kide-sdk/kide-sdk-core` | `com.davils:kide-sdk-core` | What a plugin compiles against: the DSL of `Plugin`, with Kaddon, Kiro and Compose handed on |
| `kide-sdk/kide-sdk-manifest` | `com.davils:kide-sdk-manifest` | `META-INF/kide/plugin.yaml`, the icon and the packages Kide shares, for the engine and the tools |
| `kide-sdk/kide-sdk-archive` | `com.davils:kide-sdk-archive` | Packs a plugin into one archive and checks it as Kide does |
| `kide-sdk/kide-sdk-gradle` | `com.davils:kide-sdk-gradle` | The Gradle plugin `com.davils.kide.plugin`: packs, checks and signs |
| `kide-sdk/kide-sdk-testing` | `com.davils:kide-sdk-testing` | `testPlugin`, which runs a plugin in a test as Kide does |
| `kide-engine` | - | The parent folder of the modules of the engine, without a build file of its own |
| `kide-engine/kide-engine-core` | - | The engine: the application and its addons, the splash screen and the window; never published |
| `kide-engine/kide-engine-desktop` | - | The program: `main` and nothing else; never published |
| `kide-plugin` | - | The parent folder of the plugins of Kide itself, without a build file of its own |
| `kide-plugin/kide-plugin-git` | - | The plugin Git: a tool window at the right and a page in the menu; never published |
| `kide-plugin/kide-plugin-mail` | - | The plugin Mail: reads over IMAP and sends over SMTP with kourier; never published |
| `kide-plugin/kide-plugin-terminal` | - | The plugin Terminal: shells in a tool window at the bottom, with tabs, splits and profiles; never published |
| `build-logic` | - | One convention plugin per Kreate concern, composed by the plugins below |

The dependencies run one way: `kide-engine-desktop` → `kide-engine-core` → `kide-sdk-core` → `kide-sdk-manifest`. The
SDK hands on the public API of Kaddon, Kiro and Compose, so a plugin can do what the engine can. It never depends on the
engine, and a plugin never compiles against the engine.

The plugins below `kide-plugin` are plugins like every other one: they use the SDK only, no module depends on them, and
Kide is not delivered with them. The build packs each into an archive the user installs.

The root package of a module is `com.davils.kide.<module name without kide- and with dots>`, such as
`com.davils.kide.sdk.core`. The parent folder plays no part in it. `kide-sdk-manifest` has a `module-info.java` with the
same name, which exports only packages with public API. The modules of the SDK that hand on Compose have none, because
Compose is not made of Java modules, and neither do the tools built on them. Every module is a plain JVM module for
JDK 25, because Kide runs on the desktop only.

## Structure of the engine

Every module of the engine that holds more than `main` is built from the same five layers below its root package, and no
source file lies outside of them. The layers and their packages are fixed: a new one needs the approval of a maintainer.
Within them every topic with more than one file has a package of its own, as [Packages](#packages) demands.
A package appears in Git with its first file.

```
app/                        engine() and runToExit(): how the application is put together
  addon/                    the installation of the addons of the engine, one file or package per addon
  module/                   what the container holds, one module of Kontext per topic
    sample/                 what the mocks show with `--mock`
data/
  dto/                      data as a file, a process or a server holds it
  mapper/                   between a DTO and a model
  source/                   the interface of a source of data, which speaks in DTOs
  service/                  the real implementation of a source
  mock/                     the implementation of a source without the outside world
  repository/               what the use cases ask for data, which speaks in models
domain/
  model/                    the values and the rules of Kide
  usecase/                  one action of the user or one value to watch per class
infrastructure/             technical helpers that know nothing of the features of Kide
presentation/
  composable/               what several windows show: composables of Kide and what belongs to them
  window/
    <window>/               one package per window, named after it, such as start, project and settings
      <Window>Window.kt     the window: its kind, its size, its icon
      <Window>WindowController.kt   the controller of the window itself, if the window has state or actions
      <Name>Route.kt        the route and the destination of a page
      page/                 every page of the window, one file per page and nothing else
      composable/           the composables of this window alone, one package per topic
      controller/           the controllers of the pages and their states, one package per page
      slot/                 what a plugin gets of the pages of the window: `Plugin<Name>Page` around the controller
  menubar/                  the menu bar, its actions and what they do in every window
  tray/                     the menu of the tray
```

**A layer holds only its type and knows only what this table names.** The types come from `core.data`, `core.domain` and
`core.controller` of Kiro. The generated `resources`, `texts`, `RELEASE` and `IS_RELEASE` are open to every layer, and the
table speaks of the packages of the engine, not of libraries.

| Layer | Type of its classes | May know |
|---|---|---|
| `domain/model` | `DomainModel` | nothing |
| `domain/usecase` | `UseCase` or `WatchUseCase`, one per action, with its `<Name>Input` | `domain/model`, `data/repository` |
| `data/dto` | `DataTransferObject` | nothing |
| `data/mapper` | `ToDomainMapper`, `ToDtoMapper` or `Mapper` | `data/dto`, `domain/model` |
| `data/source` | an interface that extends `DataSource` | `data/dto` |
| `data/service` | `Service` and the source it implements, with its helpers beside it | `data/dto`, `data/source`, `infrastructure` |
| `data/mock` | `Mock` and the source it implements | `data/dto`, `data/source` |
| `data/repository` | `Repository<<Name>Source>` | `data/dto`, `data/mapper`, `data/source`, `domain/model` |
| `infrastructure` | free | nothing |
| `presentation` | `Controller`, `ControllerState`, pages and routes | `domain`, `infrastructure`; never another window |
| `app` | free | every layer, `data/mock` only in `app/module`; nothing knows `app` but `main` |

**These rules are binding, without exceptions.** The compiler enforces the types, and `ArchitectureTest` runs
`ArchitectureCheck` of Kiro in every `check` and reports the rest: a class without the type of its package, a type or a
name ending such as `Repository` outside of its layer, a layer that knows too much, a mock outside of `app/module` and
the tests, a scope or an `init` block in a controller. A violation breaks the build. Never suppress one, never widen the packages
`ArchitectureTest` leaves out and never add a type of your own beside those of Kiro: change the code. A new module of
the engine gets an `ArchitectureTest` with its first layer.

- **The way of a value is fixed:** source, repository, use case, controller, page. A DTO ends at the repository, which
  turns it into a model with a mapper; a mapper is a class, never a loose function.
- **A value that changes is a `LiveValue`** on that whole way. A `Flow` with a `current()` beside it is one, built by
  hand.
- **The presentation knows no repository.** Every action of the user and every value a page shows is a use case, also
  where it only passes a call on. A use case without an input is called as `reset()`.
- **The chain is built in `app/module` alone**, by [the container](#the-container). A destination takes a function that
  returns its controller. Only `app` names a service, and only `app/module` and a test name a mock.

### The container

Kontext builds everything the engine is made of. The addon `Kontext` of Kiro opens the container, and `app/module`
describes what it holds.

- **Every topic is one module** in `app/module/<Topic>Module.kt`, and `engineModule` includes them all. A new class
  goes into the module of its topic, with its constructor where that is possible: `singleOf(::EngineWindows)`. Nobody
  passes a dependency by hand, and no function builds a chain beside the modules.
- **A source that reaches outside of the windows has two variants:** the service in `Profiles.LIVE` and the mock in
  `Profiles.MOCK`. The appearance, the language and the notices live in the windows of Kide and are the same in both.
- **Three scopes live as long as a window:** `Scopes.Start`, `Scopes.Project` and `Scopes.Settings`, with the
  `WindowHandle` and, for a project, its `ProjectKey`. Controllers belong to a scope, and the settings keep their draft
  there. A scope closes with its window. What differs between scopes is declared in them and not in the root as well.
- **`EngineContainer` is for what is described before the start**, such as destinations, window kinds and the tray:
  they ask it when they are used. A class the container builds takes its dependencies through its constructor and never
  knows the container.
- **Work in the background is a `Follower`** declared beside its topic. The engine starts all of them once the windows
  are there and ends them with the engine.
- An instance of an addon is bound in `engineAddons`. What other addons add to Kide arrives through `EnginePoints`.
- `EngineModuleTest` creates every definition in both profiles in every `check`, so that a missing or ambiguous
  dependency never reaches a user.

`./gradlew :kide-engine:kide-engine-desktop:run --args=--mock` starts Kide with sample data. It keeps nothing, has
folders of its own and says so in every title bar. A release refuses it.

**Pages and controllers:**

- A page is a composable `<Name>Page` that takes its controller, reads its state with `collectAsState` and calls its
  functions. It holds no logic and never sees a use case.
- A controller is a class `<Name>Controller` that extends `StatefulController<<Name>State>` of Kiro, or `Controller`
  where it has no state. A destination, a window kind and the splash screen accept nothing else. It gets its use cases
  through its constructor and changes its state only through `update`, `updateIf`, `reset` and `observe`. Every action
  of the user is a function of it. It never touches Compose.
- **A controller has no `init` block and no `CoroutineScope`.** Its work begins in `onStart`, runs with `launch` and
  `observe` and ends in `onStop`. Kiro starts it, stops it and cancels what is left; nothing in Kide does that by hand.
  A test does it with `started` of the fixtures.
- The controller of a page is created for its destination, that of a window for its window kind. A page finds the
  controller of its window with `controllerOf`, never through a global value.
- The state is an immutable `internal data class <Name>State` that is a `ControllerState`; what follows from it is a
  computed property.
- A page or a window without state and actions says so with `NoController`.
- **A composable lies where it is used.** One of a single window lies in `window/<window>/composable`, one of several
  windows in `presentation/composable`; it moves up in the same change that lets a second window use it. The shared
  package knows no window, and a window knows no other. A value that two windows share, such as the size of the splash
  window, lies directly in `window`.
- **`page/` holds pages only**, one file `<Name>Page.kt` each. A `private` composable that only this page uses may stay
  in its file; everything else moves to `composable/`, such as `composable/onboarding`. `PresentationTest` enforces
  both rules.

Tests mirror the packages of what they test.

## Verify

```bash
./gradlew check
```

Nothing is done until it is green. `check` compiles with warnings as errors, runs Detekt with type resolution, the
Kreate rule set and `allRules`, the tests, Kover verification, the API and semver check, the license header check, the
changelog check, every Trivy scan and the Kreate assurance gate, which blocks on every finding. It needs the network.
The build runs on JDK 25; toolchains are never downloaded.

**Until Kiro 1.0.0 is released** the modules resolve its local build, which `kreateLocalPublish` puts there, and
`kreate.local.only=kiro` in `gradle.properties` keeps every other library on its release. Gradle writes no lock state for
a configuration that resolves a local build, so those class paths are not locked yet. Their advisories are audited all
the same, from the resolved graph; the scan of the lockfiles by Trivy does not see them. With the release, write the
locks and remove `kreate.local.only`. Every build needs that local build of Kiro, also one of the SDK alone, because
`build-logic` holds its Gradle plugin; `-Pkreate.local=false` works again with the release.

## Code rules

Enforced by Detekt with the Kreate rule set, the `libraries` rule set, `allRules` and warnings as errors, without
a baseline. Build scripts and `build-logic` follow the same rules, although Detekt does not analyse them.

- **License header first.** Every `.kt`, `.kts`, `.java`, `.properties` and YAML file starts with the Apache 2.0
  header, byte for byte as in the existing files; only the files Gradle generates in `gradle/` are exempt.
  `kreateLicenseHeaderCheck` and Detekt enforce it.
- **No comments.** No `//`, no `/* */` other than the license header. Names, types and tests carry the intent.
- **KDoc on public API only**, with `@param`, `@return`, `@throws` and `@since`, and never on internal or private
  declarations; protected members of public open or abstract classes are API and get KDoc. A new declaration gets
  the version it first ships in; existing `@since` values never change. KDoc states what a caller must know:
  behaviour on invalid input, the limits that apply, thread safety and every security consideration.
- **No `else`.** Return early; a `when` over a sealed type or an enum is exhaustive without `else ->`.
- **At most two chained calls.** Name intermediate results and computed conditions.
- **Named arguments** wherever a call passes two or more values of which the meaning is not obvious from the call.
- **One top-level type per file**, named after it; a file of functions is named after its role, such as
  `Hosts.kt`.
- **One package per topic, without exception.** As soon as a second file belongs to the same topic, the files of that
  topic move into a package of their own, in the same change that adds the second file. See
  [Packages](#packages).
- **No package for a single file.** A subpackage holds at least two files. A file that would stand alone in a
  package lives in the parent package instead. Exceptions are the root package of a module, an `internal` package, the
  packages of the structure of the engine and a package of tests that mirrors one of the sources.
- **No `!!`, no `lateinit`.** Model absence as a type or return early.
- **Explicit API.** Everything is `internal` unless a consumer needs it.
- **Names.** No type, file, function or property carries the name of Kide as a prefix: `Sdk`, never `KideSdk`. The
  package says where a declaration comes from. The ids of the Gradle plugins in `build-logic` keep their `kide.` prefix.
- **No `@DavilsInternal`.** Kide uses only the public API of the libraries of Davils.
- **Immutable values.** Public types are immutable; public collections are copied with `immutableList()`,
  `immutableSet()` or `immutableMap()` of Kore, never stored from `toList()` or `+`.
- **No public `data class`.** It freezes `copy` and `componentN` into the binary API. Write a regular class with
  `equals`, `hashCode` and `toString`; `value class` stays allowed.
- **Explicit return types** on public functions with an expression body or a result; a block body that returns
  nothing omits `: Unit`, which the compiler rejects as redundant.
- **Kotlin first**, Java only where Kotlin offers no equivalent, such as for `module-info.java`. Experimental Kotlin API
  is allowed only through a local `@OptIn` and never appears in a public signature.
- **Nothing global.** No mutable singletons and no static configuration. The program holds its `Application` and passes
  it on. Detekt does not enforce this rule; reviews do.
- **Never Material.** The interface is built from the components of Kiro and the foundation of Compose; `kide.compose`
  excludes every group of Material.
- **A workaround always comes with two issues on GitHub**, opened in the same change. One lies in the repository that
  has the problem, usually a library of Davils, and describes it with a way to reproduce it. The other lies in Kide,
  names the workaround and says what has to change here once the first one is solved. Each links the other. No
  workaround without both. A vulnerability is never reported in a public issue; it goes into a private advisory.

## Packages

A package that collects the files of several topics side by side becomes unreadable. This rule is strict: it holds for
every module and for every change, no reviewer waives it, and a change that breaks it is not merged.

- **Two files are enough.** One file of a topic lies directly in its package, such as `data/dto/LanguageRecord.kt`. With
  the second one the topic gets a package, such as `data/dto/log` with `LogRecord.kt` and `LogFileRecord.kt`. Nobody
  waits for a third file and nobody leaves the move for later.
- **The topic decides, not the name.** Files belong together when they describe or do one thing, also when their names
  do not begin alike: `Protocol`, `LogKeeping` and `LogVerbosity` are all `domain/model/log`.
- **The package is named after the topic**: one word in lower case, and the same word in every layer. The log is `log`
  in `data/dto`, `domain/model` and `controller`, never `logging` in one of them.
- **A package that holds one topic only is already its package.** `composable/phoenix` is not divided again, and the files of
  a window that describe the window itself, such as `SettingsWindow.kt` and `SettingsMenu.kt`, stay in its root. The
  same holds for `Engine.kt`, `EngineShell.kt` and `Exits.kt` in `app`, and for the routes of a window, which the
  structure of the engine places in its root.
- **The layers come first.** A topic is a package within a layer, never a package across layers or beside them. It
  needs no approval of a maintainer, unlike a new layer.
- **What several topics share stays above them**, such as `domain/model/Setting.kt`.
- **No collective packages.** `util`, `common`, `misc` and `helper` name no topic.
- **The tests move along**, into the same package as what they test.

Detekt does not enforce this rule. Before a change is done, look through every package it adds a file to, and
divide the package if two of its files share a topic.

## Security rules

- **Nothing leaks.** `toString` and log records show ids, names, counts and states, never a configuration value, the
  message of an exception or a secret.
- **No plugin runs unchecked.** Every archive passes `PluginGate` at the installation and at every start: limits,
  manifest, signature, trust, the blocks of the policy, digest and version of the SDK. The checks come from the archive
  and the loader of Kaddon and are never written a second time here.
- **A class space is no sandbox**, and no text of Kide says so. Whoever trusts a publisher gives it the rights of the
  user.
- **No key and no password in the repository**, not for a test either; a test creates its own.
- **Known advisories are lifted.** `kide.lifted-versions` constrains a transitive library of Davils to the release that
  fixes it when Kiro or Kaddon still name an older one, and always all modules of krypt together, because they check the
  signature of a plugin. Remove a constraint once both name that release.

## Translations

Every text the engine shows comes from `src/main/translations`, never from a literal in the code. The plugin of Kiro,
which `kide.translations` applies, checks the files and generates `EngineTexts` and `EngineLanguages` from them.

- **English is the source.** `en.yaml` defines the keys and the variables, and a comment in it says where the text is
  shown. Every other file has the same keys.
- **The languages are those of Kiro**: English and German, and French, Spanish, Italian, Dutch, Polish, Turkish and
  Arabic as drafts. A language Kiro adds is added here as well, so that the texts of Kiro and of Kide never mix.
- **Names stay as they are**: Kide, Davils and the editions, such as Community. They are constants of `Product` and
  `Edition`, and a text takes them as a variable.
- **Kide shows drafts**, with `isDraftAllowed` in `TranslationAddon.kt`. A draft loses its mark in `kide.translations`
  only when a person who speaks the language reviewed it.
- **A reviewed translation is confirmed.** When an English text changes, compare the translations with it, correct them
  and only then run `./gradlew :kide-engine:kide-engine-core:kiroTranslationsReview`, which writes `translations.lock`.
  It is never run to silence the check. The lock covers the reviewed languages; the drafts are corrected in the same
  change, because nothing reports them.
- **Pass a `Message`, not its text.** It becomes text where it is shown, so that it follows the language.
- **The user decides.** The language is that of the system unless `language.yaml` in the directory of the configuration
  names another one; an administrator can enforce it. A test keeps its files in a directory of its own, with `portable`.

## Settings

Kide keeps its settings with `Config` of Kiro, one YAML file per topic in the directory of the configuration. The
window of the settings changes them when the user applies the changes, and so does anyone who edits a file, at once.

- **An administrator has the last word.** From weak to strong: the defaults in the code, the shared directory, the files
  of the user, the environment (`LOGGING_...`, for the log only) and the policy. A page locks an enforced value and says
  so. It never offers a change that cannot take effect.
- **`SettingsEntrance` is the only way into the window.** The menu of the start window, the gear, the shortcut, the
  tray, the menu bar and the menu of macOS all go through it, and it opens nothing before the onboarding is passed. An
  entry that would do nothing is not shown, in the menu bar it is grey. A new way uses it as well.
- **Nothing applies before the user says so.** A destination of the settings wraps its source in a draft of
  `data/service/draft`, such as `AppearanceDraftService`, and calls `guardDraft`. A `write…` then only records an edit
  in the `DraftService` of the window, `records` shows it, and an edit that leads back to the stored value is none. The
  bar that floats above the page, an `ActionBar` of Kiro, applies or resets all of them, and leaving the page or closing
  the window asks first. `SettingsForm` keeps what is scrolled or focused clear of the bar. A new page does the same;
  only an action with a question of its own, such as installing a plugin, is done at once.
- **A change is saved or refused, never lost.** A source returns whether the value was saved. A refused one stays in the
  draft, and the bar says so.
- **Only the changed value is written.** The defaults stay in the code, so that a later release can change them.
- **The window is an addon of its own**, in `SettingsAddon.kt`: it contributes the window, its pages, its menu and
  the shortcut. The page of a plugin is described with `settings` of the SDK and drawn by Kide, so that every page looks
  alike and locks enforced values.
- **Two topics become a dropdown, on every level.** Nothing gathers in the root of the menu: as soon as two pages or two
  dropdowns belong together, they share one, and it may lie in another one. `topic` of the SDK does it: it shows a
  dropdown from two entries on and the entry alone before that. The pages of plugins stand under
  `SettingsTopic.Plugins`, and several plugins share a dropdown below it when they name the same `topic`.
- **Every heading can be found.** `SettingsField` and `Findable` take the label of a setting as a `Message` and hide
  themselves while the user searches for something else. A new setting is added to `SettingsHeadings` as well;
  `SettingsHeadingsTest` fails until it is. The headings of plugins come from what they describe.
- **The search belongs to the window**, in `SettingsWindowController`. The menu shows at most ten hits with the way to
  them, the page only what matches. The breadcrumb above the page comes from the menu and is never written by hand.
- **The font size is in points and the scale in percent.** Kiro keeps both as factors; 14 points are the factor 1. Only
  the mappers convert.

## Files Kide keeps

Settings, what Kide remembers in `state://` and `.kide/project.yaml` all are configurations of Konfig, wherever they
lie. Logs, crash reports, the archives of plugins and the files of a new project are none.

- **No file goes past Konfig.** `ArchitectureTest` names the two classes that write something else, `PluginStore` and
  `ProjectWriter`, and fails for every other one. A new file for settings gets a `ConfigDefinition` in a top-level value
  and is opened by `ConfigAddon.kt` or, below `state://`, by `StateFile`.
- **A version is frozen as soon as it is on `develop`.** `configurations/` of the engine holds `versions.lock`, the
  schema of every version and samples of real files. `ConfigurationsTest` finds every definition by itself and fails
  when a model changes without a new version, a migration in both directions or a sample. To add a version, raise
  `version`, write `migrate`, add a sample and run the test once with `KIRO_FREEZE_CONFIGURATIONS=true`. Never change a
  frozen version, a schema or a sample; a sample holds nothing of a real person. A schema holds the name of its class,
  so a class that is renamed or moves keeps the former name with `@SerialName`, as `AppearanceFileRecord` does.
- **A renamed or moved file names its former place** with `formerly` of Kiro, so that nobody loses it.
- **A newer file is read and never written to**, a broken one never stops Kide. A broken file of the settings stays as
  it is, as somebody edits it; one below `state://` goes aside to `<name>.refused.yaml`, and Kide starts anew. Both are
  told in the bell, through `FileSource`, and logged. Only a policy Kide cannot read and a broken or newer
  `.kide/project.yaml` keep something from opening.
- **A plugin has the same means:** `settings` of the SDK takes a definition with migrations, and
  `configurations.verify()` in `testPlugin` checks its versions.

## Onboarding

- **The first start asks for the theme and the language**, in the start window, before anything else can be opened
  there. `redirectWhen` of Kiro holds every other page back until it is done. Whoever closes the window begins again at
  the next start.
- **A choice applies at once.** This is the one place where a setting has no draft: the user is meant to see it. Every
  page of the settings keeps [its rule](#settings).
- **Whoever skips it takes the defaults.** The step on the screen and every later one follow the system again; what a
  step before settled stays, and so does an enforced value.
- **An administrator can skip it** with `isCompleted: true` in `onboarding.yaml`, and enforced values are locked.
- A step is a value of `OnboardingStep` with a part in `composable/onboarding`. Ask only for what everybody has to
  decide.
- **One scene for all steps.** `OnboardingStage` stands behind every step and only its figure changes, so that the
  symbols of the phoenix really fly on into the sun, the moon and the globe. A new step adds a figure to
  `OnboardingFigures` and never a scene of its own. The figures are computed; no picture of somebody else comes in.
- **A language is not a country.** The globe turns to a region and writes in the script of the language, without a flag
  or a border. A language missing from `LanguageRegions` leaves the globe spinning.
- **Motion never holds anybody up.** Every button works at once and every flight can be interrupted. The end is saved
  with the click on the last button and the phoenix leaves after it, so closing the window meanwhile loses nothing.
- **Less motion shows the result.** Where the system asks for it there is no flight, no typing and no circle. Text keeps
  its contrast: below 900 dp the scene turns pale behind it.

## Projects

A project is a directory. Kide keeps what belongs to it in `.kide/` within it, and nothing else of its own.

- **Everything in `.kide/` can be checked in, always.** YAML in UTF-8 with LF, keys in a fixed order and only what
  differs from the default. Never write an absolute path, a time, a secret, a name of the user or anything only this
  computer knows into it. That is why Kide creates no `.gitignore`. What does not fit goes to `state://` or `config://`.
- **Opening changes no file.** Whoever opens a directory and closes it again finds it as it was. `.kide/project.yaml`
  appears with a new project or with the first change to it.
- **The directory of a project is not watched**, as nothing in Kide needs it yet. Whoever turns it on checks first that
  the watcher survives Git, which creates and deletes directories in it faster than they can be registered.
- **Whether the directory is there is asked, not watched.** `ProjectService.check` looks every two seconds while a
  project is open and whenever a window gets the focus. A project whose directory is gone stays open under a notice,
  and Kide never creates the directory again. A new directory at the same place is mounted anew. The
  look at the disk needs no lock; only mounting takes the one that opening and closing share.
- **Kide runs no Git** and nothing else out of a project when it opens one. The files of a project come from strangers:
  their size is limited, a name with control characters is refused, and a broken or newer file is reported and left
  alone.
- **A new project is created whole or not at all.** `ProjectWriter` fills a directory beside the target and renames it
  at the end. A directory with content is never written into.
- **The list of the last projects belongs to the user**, in `state://projects.yaml`, as it holds paths. Paths and names
  of projects never go into the log; `ProjectLog` knows only the key.
- **What is taken off the list leaves nothing behind.** The list has no history. What Kide keeps for a project outside
  of it lies in `state://projects/<key>`, which only `ProjectStates` names, and goes with the entry. What belongs to no
  entry goes at the next start once it is a day old. The directory of the project itself is never touched.
- **A plugin sees projects through `projects` of the SDK** and brings its own kind with `projectTemplate`: it describes
  files, Kide writes them.

## Windows

- **The start window holds the onboarding and the projects.** `StartShell` puts `Menus.Start` beside the pages, with the
  settings at its end, and nothing beside the onboarding. The window closes when a project opens, and "Close project" brings
  it back when no other project is open.
- **Every project has a window of its own.** A project that is open already comes to the front. Its pages are
  `Menus.Main`, so a page of a plugin is seen only within a project. `currentProject()` names the one of its window.
- **A project shows a workspace of Kiro.** `projectWindow` declares it: tabs in the middle, tool windows at the right
  and at the bottom, never at the left, where the menu stands. A plugin narrows that with `RightOnly` and `BottomOnly`.
  Without a tab it shows `HomePage`. Kide builds nothing of this itself: what is missing goes into `docking` or
  `workspace` of Kiro.
- **The menu of a project never goes away.** It spans the whole height, so the strip at the bottom begins beside it, and
  it collapses to its icons, by the user or in a narrow window. The button for that stands at its top, in both states at
  the same place, and never in the title bar. `rememberMenuState` ties the sidebar of Kiro to
  `ProjectController`, both ways, because its edge and its icons open and close it as well. `ProjectMenus` keeps what
  the user chose in `state://projects/<key>/menu.yaml`; that a narrow window collapsed it is no choice and is not kept.
- **An entry of the menu opens a page as a tab.** A plugin that has a tool window and an entry gives the entry a page of
  its own, as Git does, for a tool window never becomes a tab.
- **A tool window never becomes a tab, and a popped-out window holds one view without tabs.** These are the `DockRules` of
  Kiro, which are its defaults; Kide checks neither by itself. An arrangement that was kept before is changed to follow
  them when it is loaded.
- **A popped-out window holds its content and nothing around it**: no margin, no head and no tab bar. What a tool window
  has in its head stands in the title bar there, through `ViewActions` of Kiro. Space within the content is up to the
  plugin.
- **A window opened from another one starts with `SUB_WINDOW_SIZE`**, 1280 by 720, the settings and every popped-out
  window included. The user can make it larger and smaller.
- **The title bar of a project ends with the command palette, the bell and the gear**, in this order, in
  `EngineTitleBar`. `CommandPalette` lists what is there already: the menu, the tool windows, the shortcuts, what
  plugins add to the menu bar, the index of the settings and the recent projects. It has no entries of its own, so
  nothing is registered twice, and it shows nothing twice.
- **A popped-out window belongs to its project.** `EngineWindows` finds the project through its owner, so it is never a
  main window, takes the focus for its project and closes with it. It is the only window besides the start window and
  those of the projects whose place is kept.
- **The arrangement lies in `state://projects/<key>/workspace.yaml`**, a configuration that `ProjectLayout`
  writes. `FormerLayout` takes a `workspace.layout` of an earlier Kide over once and deletes it when the new file is
  there. Nothing that goes wrong there keeps a project from opening; `LayoutProblem` says what it was, and a notice
  tells the user.
- **Every page stands in the same frame, in the middle.** `PageColumn` gives it the width of `PAGE_WIDTH` at most, its
  edges and its gaps, and what stands outside of a page, such as the breadcrumb or a notice, takes `pageFrame()`. A
  larger window adds room at both sides and changes no size; the title is a `PageHeading` everywhere. No page has a
  width of its own. This holds for the pages of Kide; a popped-out window has no frame. The onboarding keeps the size of
  the start window, `STAGE`, for its text and its figure.
- **`EngineWindows` alone opens and closes both kinds**, one change at a time. No window knows another one.

## Notices

- **The bell in the title bar holds them**, in every window of a project. The engine has no tool window; all of them come
  from plugins.
- **`NoticeService` keeps them for this run**, at most 200, newest first. Nothing writes them to the disk, and the log
  names the plugin and the level only.
- **The engine tells what the user would otherwise miss**: a refused or crashed plugin, a missing directory, an
  arrangement that was not read or saved, a view that failed. `EngineNotices` watches the sources for that; no service
  shows a notice itself.
- **A plugin tells with `notices` of the SDK**, which goes through `PluginHandles`. When it is unloaded, its notices become
  plain text without a page, or they would hold its classes.

## Plugins

Kide is the engine that draws. Every feature of the product is a plugin: an addon of Kaddon in an archive, loaded,
switched off, updated and removed while Kide runs. An addon of the engine itself is called an addon, never a plugin.

- **One coherent DSL.** A plugin is one class that extends `Plugin<S>` and describes everything in one block. What it
  can do is a function of `PluginBuilder`; what it gets while it runs is a property of `PluginScope`. No second way
  beside it.
- **Nothing is created twice.** A plugin gets the files, the log, the events and its scope from Kide. What a new
  service needs is added to `PluginScope`, so that no plugin builds its own.
- **A plugin has a container of its own, and never sees the one of Kide.** `services` describes it, and the SDK hides
  Kontext behind `Services`, `ServicesBuilder` and `ServiceMode`; no public type of the SDK names a type of Kontext.
  What an inline function of the SDK touches stays out of a package `internal`, which no plugin can load.
  `ServiceOffer` lists what Kide offers, each behind the capability it needs. A new offer is one line there and one in
  the documentation of `Services`. A scope ends with its project or its window, a session also with `close()`, and the
  container with the plugin.
- **Passwords, tokens and keys go to `secrets` of the SDK**, never into a file, the settings, a log or a `toString`.
  `OwnSecrets` puts the id of the plugin before every name, `PluginSecrets` keeps them in the vault of Kiro. The vault
  opens when it is first used, so that the start of Kide never waits for the keychain, and it has no passphrase as a way
  out. A test never touches the keychain of the computer: `engineIn` uses a `KeychainMock`. No type of Krypt stands in
  the SDK, because a plugin may bring a Krypt of its own.
- **The engine opens no connection.** It has no HTTP client and the SDK offers none. A plugin may connect with a library
  of its own and names `kide.network`, which Kide shows before the installation. Ask before anything else of Kide opens a
  connection.
- **One state per loaded plugin.** `start` creates it, and pages, menus, the menu bar, shortcuts and the tray all get
  the same object.
- **YAML in `META-INF/kide`.** `plugin.yaml` is the only manifest and `icon.svg` beside it the picture, which needs no
  entry. A key nobody knows is refused.
- **Unloading leaves nothing.** Whatever observes something of a plugin ends with it, or its classes stay in memory.
  `InstalledPluginsTest` fails when a class space is not released.
- **A broken plugin never stops Kide.** It is shown with the reason, the log has the details, and `--safe-mode` starts
  without plugins.
- **A plugin adds to a page and never changes what stands there.** `inject` puts its content at a `Slot`; no slot hands
  out, hides, replaces or reorders anything of Kide. A new place is a constant in `Slots` and one `ActionSlot`,
  `SectionSlot` or `SectionArea` on the page. These limit the height, name the plugin and keep the order of the ids.
- **What a plugin does on a page is what the user can do there.** The SDK has an interface per page with a `state` and
  fixed functions. `Plugin<Name>Page` in the package `slot` of the window calls the controller of the page, so the same
  checks hold: a busy page, a missing directory, an enforced value, a draft. Every change runs through `PageAccess`,
  which asks for `kide.pages`; reading needs nothing. It ends with the page.
- **The installed plugins and the onboarding have no slot and no functions**, or a plugin could install others, trust a
  publisher or answer for the user. Never add one.
- **What a plugin adds may crash the window, not Kide.** Compose cannot contain a failure within a page. `PluginPages`
  asks the workspace first which view was drawn: only that one fails and shows "Reload". Otherwise it finds the plugin
  through the classes in the failure, puts its shown views aside, and only without one of them takes out what it adds to
  pages; then Kiro builds the window again. If no plugin is found there, the same goes for all of them once. Switching
  the plugin off and on tries again. The log names the plugin and the class of the failure, never its message, which may
  hold data of the user. A plugin that hangs still blocks Kide; only `--safe-mode` helps then.
- **A page is a tab and a tool window is a page.** `toolWindow` takes a route, as `page` does, and `place` is where it
  stands first and where it may go. A page can go to a strip and into a window of its own, a tool window to the strips
  its place allows and into a window, but never among the tabs.
- **The plugins of Kide live below `kide-plugin`**, one module each, with `META-INF/kide/plugin.yaml`, an `icon.svg` and
  its texts in the languages of Kide. `kide.plugin` packs and checks them with `kide-sdk-archive`, as a plugin outside
  of this repository does with `com.davils.kide.plugin`. A library a plugin brings along is declared with `packed(...)`,
  so that all it needs goes into the archive; `packPlugin` refuses one declared in another way. A tool window without a
  feature yet says so and pretends nothing.
- **Unsigned plugins need a decision.** `PluginRegister.unsigned` joins the setting, the start and the policy, and the
  policy wins. When it ends, `PluginRunner.halt` stops what runs without a signature and what needs it.
- **What the manifest of a running plugin needs is not unloaded.** `PluginRunner` checks it, because Kaddon does not yet:
  davils-com/kaddon#1 and davils-com/kide-community#6.
- **Shared packages are named once**, in `SdkPackages`. The engine shares them and the Gradle plugin leaves them out.
- **Only local files.** Kide downloads no plugin. A plugin comes through the file dialog or by drag and drop.
- **Virtual time.** The deadlines of Kaddon run on the clock of the caller. A test loads and unloads a plugin on a real
  dispatcher, never on the one of `runComposeUiTest`.

## Terminal

- **Kiro emulates, Kide decides.** `kiro-platform-terminal` has the emulator, the processes and the search for shells,
  `kiro-ui-terminal` draws. The plugin below `kide-plugin` holds sessions, tabs, splits, profiles, settings and
  commands. Both modules of Kiro come with `kide-sdk-core`, because a plugin cannot bring libraries in native code.
- **A session outlives its tab being drawn.** `TerminalSession` owns the program and belongs to the board of a project,
  `TerminalPane` what a person does in it. `TerminalBoard` holds all of a project and saves tabs, splits, profiles and
  folders with `state`. Output is never saved.
- **What a program says is never trusted.** An answer to it holds only fixed signs and numbers, never text it sent
  before. Its clipboard requests ask, and a request while a question is open is dropped, so the text of a question
  cannot be swapped. Only known kinds of links open, and only with Ctrl or Cmd.
- **Nothing of a terminal reaches the log:** no input, output, command, title or path, only the kind of the shell, how
  long it ran and how it ended. `toString` of everything that holds such words leaves them out, and a test checks it.
- **The files of a user are never changed.** `ShellIntegration` starts a shell with a file of Kide that reads those of
  the user and then adds marks, and `ShellScripts` writes these files into the data of the plugin. A shell that cannot
  get them starts without. `Looks` only reads the settings of other terminals.
- **Other plugins reach terminals only through `Terminals`** of the SDK, behind `kide.terminals`. One plugin offers them
  with `offer`. `TerminalExchange` brings both sides together, and nothing in it hands out what a terminal shows.
- **What an administrator may forbid is checked where it happens**, not only in the menu: links, saving, recording and
  the shells ask `TerminalOptions` at that moment. Pictures are decided when a terminal opens.
- **Tests start no shell.** They take `FakeStarter` and `FakeProcess`, and the clipboard and links of the test, never
  those of the computer. Real shells run in the tests of Kiro.

## Log

- **The console is declared in the code, the file in the defaults.** `LoggingAddon.kt` holds the console, which also
  takes the records when the file cannot be written. `LoggingDefaults.kt` holds the file, because the settings can
  change only what the code does not declare.
- **The console is for people, the file for machines.** `ConsoleTheme.kt` gives every part of a line its own color and
  keeps red for the level, the message and the type of a failure. The console writes to the standard output, because an
  IDE paints all of the standard error red. Colors appear only in a terminal, and in a run through Gradle, which sets
  `FORCE_COLOR`; a pipe or a service gets plain text.
- **SLF4J ends in the log of Kide.** `install(Slf4j)` connects it, for the libraries of the engine and of the plugins.
- **The defaults are chosen for critical infrastructure**: every batch reaches the disk before the next one, one process
  writes a file at a time, secrets and personal data are masked, and the format is JSON after the Elastic Common Schema.
- **Nothing hidden shortens the time the log is kept.** The number of files has no limit, because one would delete
  records before the days the user chose are over. Age and total size have one.
- **Broken settings never silence the log.** Kide starts with the defaults, says so on the page and does not overwrite
  the file. A broken policy refuses the start.
- **`LogSettings.kt` copies the settings by hand**, because Kheck has no `copy`. Its test fails when a release of Kheck
  adds an option that the copy would lose.
- **The log is not sealed yet.** Whoever can write the file can change it unnoticed.

## End of the program

`main` ends the process with the exit code of `runToExit`, through `ShutdownRuntime` of Knot.

**A window without a place of its own opens in the middle of the screen.** Kiro does that for every window, also for one
of a plugin. Never give a window a fixed position, only its size. The start window and each project remember their
size and whether they fill the screen, never their place, in `state://windows.yaml` and
`state://projects/<key>/window.yaml` (`WindowSizes`); a new project starts with the size used last.

**A child window opens in the middle of the window it was opened from, always.** Every window but the start window and
those of the projects is a child, also the settings and a window of a plugin. Kiro lets every kind of window choose,
Kide does not: a child has `origin = WindowOrigin.Parent` and `memory = WindowMemory.Forget`. Never save, restore or set
the position of a child, and never add a setting for it.

**Kide never runs without a main window.** The start window and those of the projects are the main windows. They have
`closing = WindowClosing.Children`: the windows opened from one are asked first, and they close together or not at all,
so it stays visible while another one asks. With the last main window `MainWindowAddon.kt` stops the program, also when
the settings or a window of a plugin would keep it running.

## Menu bar

- **`EngineMenuBar` describes the bar, `WindowCommands` does what it says.** Kiro draws it in the title bar of a project
  on Windows and Linux and hands it to the system on macOS. `EngineWindows.hasMenuBar` alone decides which windows show
  it. The commands are there in every window, so that a shortcut works where no bar is.
- **An entry is a command of the keyboard wherever there is one.** Its title, its keys and what it does are described
  once, in a `ShortcutAction` and its handler, and the bar, the shortcut and the palette share them. A new command of
  Kide goes into `EngineActions` and never holds its action in the menu.
- **Grey, never gone.** An entry that cannot be chosen now stays at its place. A list without items holds one grey entry
  that says so. Before the onboarding is passed only "About Kide" and "Quit" work.
- **macOS has a menu of its own for the application.** Settings, About and Quit are there and nowhere else, so
  `isNative` leaves them out of the bar. Never add one of them twice.
- **A plugin only adds.** Every section of the menus of Kide is a `MenuBarSection` of the SDK, where Kide stands first
  and the plugins follow in the order of their ids. A new section gets its value there in the same change. A menu of a
  plugin stands before "Window".
- **A broken entry of a plugin stays alone.** If its state fails, the entry is grey; if its action fails, a notice names
  it. The log names the id of the action, never its title.
- **`EngineMenu` does the work outside of the click**, one after another, and `EngineWindows` opens and closes the
  windows. Quitting asks every window first, like the tray.

## Tray

- **The tray is a way to Kide, never a place to hide in.** `DesktopAddon.kt` describes it and `engineMenu` its entries.
  It keeps nothing running: Kide ends with its last main window. Quitting asks every window first, like closing it.
- **A plugin adds its entries with `tray` of the SDK.** They stand between those of Kide. From two entries on a plugin
  gets a submenu with its name, so that no plugin floods the menu.

## Splash screen

- **It shows the real start.** Its steps are addons of the engine and its phoenix grows with their progress; nothing is
  invented. `MINIMUM_DURATION` only keeps it on the screen long enough for the phoenix to be complete.
- **Nothing jumps.** `StartLook.Settled` and `SplashScaling.Fixed` in `DesktopAddon.kt` keep its colors and its size from
  the first picture to the last. Everything else of Kide still follows the settings at once.
- **The phoenix is drawn from the logo.** `silhouetteOf` reads `kide.png`, so a new logo changes the scene as well. The
  small logo at the top is the one of Davils, `davils.png`.
- **A logo is drawn with `kideLogo()` or `davilsLogo()`**, never with `painterResource`. `LogoPainter` halves the picture
  step by step, as Compose leaves details out when it makes a large picture small at once.
- **It has a controller like every page**, given to `content` in `DesktopAddon.kt`. The other `content` of Kiro, which
  draws the start directly, is not used.
- **It respects the user.** Where the system asks for less motion, the phoenix is there at once.
- **The edition** is `Product.edition`. It is Community here; Professional and Enterprise come with their plugins.

## Tests

- Kotest `FunSpec` only, Kotest assertions only, no mocking library; fakes live in a `fixture` package next to the tests
  that use them, or come from `kiro-application-testing` and `knot-testing`.
- One `context` per behaviour or function; test names read as sentences. No mutable variable in a spec lambda.
- Tests live in `src/unitTest/kotlin`. `src/test` is rejected by the build.
- Composables are tested with `runComposeUiTest`. A test never opens a window and never ends the process: the engine is
  tested with a `RecordingShutdownRuntime`.
- Every change ships with its tests; a fixed weakness ships with a test that would have caught it.

## Build

- Every module applies exactly one plugin and declares nothing but its description and its dependencies:

  | Plugin | For |
  |---|---|
  | `kide.sdk-library` | A module of the SDK, with publishing, API validation and documentation |
  | `kide.sdk-ui-library` | A module of the SDK that also hands on Compose |
  | `kide.gradle-plugin` | The Gradle plugin of the SDK |
  | `kide.engine-library` | A module of the engine, with Compose and without publishing |
  | `kide.application` | The program, with its main class |
  | `kide.plugin` | A plugin of Kide, packed into an archive by `packPlugin` and checked by `checkPlugin` |

- Every other plugin in `build-logic` configures one concern and applies `kide.base`. A new concern gets a plugin of its
  own, never a block in a composing plugin.
- **`GenerateRelease` is the only class and the only task of `build-logic`.** It turns the version in
  `gradle.properties` into an `internal` constant, because the build constants of Kreate are public and would become
  part of the API of the SDK. It goes once Kreate can generate them as `internal`. Everything else Kreate cannot express
  is added to Kreate.
- **The plugin of Kiro reaches the modules through `build-logic`.** Its task `kiroPlugin` resolves the plugin and hands
  on the file, because Kreate admits a local build only in the dependencies of a build, never in the class path of a
  build script. With the release of Kiro, name `kiro-application-gradle` in the bundle `build-logic` instead and remove
  the task and `build-logic/gradle.properties`.
- `kide.native-platform` leaves out the native code of Kiro for every platform but the one that builds.
- Dependencies are declared in `gradle/libs.versions.toml`, grouped and commented. Libraries of JetBrains and of Davils
  may be added when they are needed; every other dependency needs the approval of a maintainer.
- Only `repo.davils.com` serves `com.davils`, through `exclusiveContent`; `androidx` comes from Google and everything
  else from Maven Central.
- After a dependency changes, refresh the locks and the verification metadata and review what changed. The command needs
  the release of Kiro, because `build-logic` holds its plugin and Kreate writes no locks from a local build:

  ```bash
  ./gradlew -Pkreate.local=false :kide-sdk:kide-sdk-core:dependencies :kide-engine:kide-engine-core:dependencies :kide-engine:kide-engine-desktop:dependencies :kide-plugin:kide-plugin-git:dependencies :kide-plugin:kide-plugin-mail:dependencies :kide-plugin:kide-plugin-terminal:dependencies :build-logic:dependencies --write-locks --write-verification-metadata pgp,sha256 --export-keys --no-configuration-cache
  ```

  `kreateResolveAndLockAll` can then take the place of the `dependencies` tasks of the modules.

## Public API

The `api` folder of every module of the SDK is the contract with every plugin. `kreateApiCheck` fails on every
unrecorded change and `kreateApiSemverCheck` on a version that does not match it. A deliberate change is recorded with
`./gradlew kreateApiDump` and gets a `CHANGELOG.md` entry. A breaking change needs a major version and a commit marked
as breaking. Deprecate before removing, for at least one minor release.

## Releases

The version lives in `gradle.properties` and nowhere else. Every build without a release tag is a `-SNAPSHOT`. A release
is a tag without a `v`, such as `1.0.0`, that equals that version and sits on a commit of `main`; `kreateReleaseGuard`
refuses every other combination. Only the SDK is published, to `https://repo.davils.com`, never to Maven Central.

## Git

Work on `develop`, release from `main`. Conventional Commits in English with the module as scope, such as
`feat(sdk): ...` or `fix(engine): ...`. Small, signed commits, one concern each. Commit only when asked. No
`Co-Authored-By` trailer and no other attribution to tools or AI assistants.
