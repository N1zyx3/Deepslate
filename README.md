# Deepslate

A lightweight multi-version mod for **Minecraft 26.1.2, 26.2, 26.3 and 26.4.1**, built with [Stonecutter](https://stonecutter.kikugie.dev/) from one shared source tree.

The build is organized as a matrix of independent `(Minecraft, loader)` nodes. Fabric is currently enabled for all four Minecraft versions; NeoForge and Forge are present in the matrix as disabled loaders and can be enabled without changing shared code, root tasks or CI.

## Requirements

- Java 25
- Fabric Loader 0.20.1+
- [Fabric API](https://modrinth.com/mod/fabric-api) (required)
- [Yet Another Config Lib](https://modrinth.com/mod/yacl) (required)
- [Mod Menu](https://modrinth.com/mod/modmenu) (optional — adds the config button)

## Configuration

Deepslate stores its config in `config/deepslate.json5`. Open it in-game from the Mod Menu config button. The config directory is provided by the loader-neutral `Platform` interface.

## Nodes and versions

| Node | Minecraft | Loader |
|---|---|---|
| `26.1.2-fabric` | 26.1.2 | Fabric |
| `26.2-fabric` | 26.2 | Fabric |
| `26.3-fabric` | 26.3 | Fabric |
| `26.4.1-fabric` | 26.4.1 | Fabric |

The supported matrix lives in `settings.gradle`, and all metadata/version values live in `stonecutter.properties.toml`. Adding or removing a Minecraft version or a loader is described in [`docs/en/infrastructure-guide.md`](docs/en/infrastructure-guide.md) (also available in [Russian](docs/ru/infrastructure-guide.md)).

## Build

```bash
./gradlew validateMatrix          # validate matrix, TOML, active node and source boundaries
./gradlew printMatrix             # print the node matrix as JSON
./gradlew build                   # build every node
./gradlew :26.3-fabric:build      # build one node
./gradlew :26.3-fabric:runClient  # launch a client for one node
./gradlew :26.3-fabric:runServer  # launch a server for one node
./gradlew :26.3-fabric:runDatagen # launch Fabric datagen for one node
./gradlew stonecutterSwitchTo26.3-fabric
./gradlew buildAndCollect+All     # build and collect jars into build/libs/
./gradlew buildAndCollect+26.3-fabric
```

Jars are written to `versions/<node>/build/libs/` as `deepslate-<version>+<mc>-<loader>.jar`. Collected jars are copied to the root `build/libs/`.

CI builds every node from the matrix automatically; adding or removing a node does not require editing workflow files.

### Development helpers

- `./gradlew generateIdeFiles` updates `versions/active.txt` and IDEA run configurations for every node.
- `./gradlew generatePersonalProperties` creates the gitignored `personal.properties` template used by `runClient` for player name, UUID, quick-play world, alt accounts and hot swap.
- `./gradlew downloadTestAssets` downloads Modrinth entries listed in `test_assets` (slugs or `slug@version`) for each node, using its loader and game version.
- `./gradlew checkDependencyUpdates` reports newer dependencies for every node without editing TOML.
- `./gradlew validateMatrix` checks the active node, loader build scripts/sources, orphan property tables and shared-source boundaries.

## Publishing

Publishing uses [`me.modmuss50.mod-publish-plugin`](https://modmuss50.github.io/mod-publish-plugin/) and sends releases to Modrinth and CurseForge. Project IDs and release type live at the top of `stonecutter.properties.toml`; publish relations (`requires`, `optional`, `incompatible`, `embedded`) live in each loader section. Release notes come from [`CHANGELOG.md`](CHANGELOG.md).

```bash
./gradlew publish+All                      # build and publish every node
./gradlew publish+26.3-fabric              # build and publish one node
./gradlew publishTest                      # dry-run every node
./gradlew :26.3-fabric:publishTest         # dry-run one node
./gradlew publish+26.3-fabric -Ptest_publish=true
```

Real publishing requires the `MODRINTH_API_KEY` and `CURSEFORGE_API_KEY` environment variables (or GitHub Actions secrets with the same names). Manual workflows `publish_all.yml` and `publish_specific.yml` accept `dry_run`, and `publish_specific.yml` additionally accepts a `node` input (see `./gradlew printMatrix`).

## Further documentation

- English: [`docs/en/infrastructure-guide.md`](docs/en/infrastructure-guide.md) — how to add/remove Minecraft versions and loaders, source rules, TOML fields, troubleshooting; [`docs/en/development-tasks.md`](docs/en/development-tasks.md) — local development helpers.
- Russian: [`docs/ru/infrastructure-guide.md`](docs/ru/infrastructure-guide.md) — добавление и удаление версий Minecraft и загрузчиков, правила исходников, поля TOML, диагностика; [`docs/ru/development-tasks.md`](docs/ru/development-tasks.md) — локальные помощники разработки.

## License

Deepslate is licensed under the MIT License. See [LICENSE](LICENSE).
