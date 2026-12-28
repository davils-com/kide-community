# Kide

Kide is the desktop IDE of Davils: an open engine that everything else extends as a plugin. The engine and the plugin
SDK are open source; some plugins of Davils will need a license.

Kide is in development and has no release yet. Today it starts, shows its splash screen and opens an empty window. It
does not load plugins yet.

## Modules

| Module | Purpose |
|---|---|
| `kide-sdk/kide-sdk-core` | The plugin SDK, published as `com.davils:kide-sdk-core`: what a plugin compiles against. It hands on [Kaddon](https://github.com/davils-com/kaddon), the addon system every plugin is built on, and names the version of the SDK |
| `kide-engine/kide-engine-core` | The engine: the application on [Kiro](https://github.com/davils-com/kiro), its splash screen and its window |
| `kide-engine/kide-engine-desktop` | The program for the desktop |

A plugin compiles against the SDK and never against the engine.

The engine is built from the layers `app`, `data`, `domain`, `infrastructure` and `presentation`, with one package per
window. [AGENTS.md](AGENTS.md#structure-of-the-engine) says what belongs where.

## Run

Kide needs JDK 25.

```bash
./gradlew :kide-engine:kide-engine-desktop:run
```

Kiro has no release yet. Until it has one, publish it from its own repository to this machine first:

```bash
./gradlew kreateLocalPublish -Pkreate.local=false
```

That builds the native code of Kiro for the platform it runs on and needs CMake and Ninja.

## Language

Kide speaks English and German. French, Spanish, Italian, Dutch, Polish, Turkish and Arabic are drafts that nobody who
speaks the language has reviewed yet. It follows the language of the system. To choose another one, write it to
`language.yaml` in the directory of the configuration, which is `~/.config/kide` on Linux:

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
