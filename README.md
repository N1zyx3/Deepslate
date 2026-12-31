# Deepslate

A lightweight mod for **Minecraft 26.4.1**, built with [Stonecutter](https://stonecutter.kikugie.dev/) from one shared source tree.

The build is organized as a matrix of independent `(Minecraft, loader)` nodes. Fabric and NeoForge are enabled for Minecraft 26.4.1; Forge is present in the matrix as a disabled loader and can be enabled without changing shared code, root tasks or CI.

## Requirements

- Java 25
- Fabric Loader 0.20.1+ or NeoForge 26.4.1.7-beta+
- [Fabric API](https://modrinth.com/mod/fabric-api) (required on Fabric)
- [Yet Another Config Lib](https://modrinth.com/mod/yacl) (required)
- [Mod Menu](https://modrinth.com/mod/modmenu) (optional on Fabric — adds the config button)

## Configuration

Deepslate stores its config in `config/deepslate.json5`. Open it in-game from the Mod Menu config button. The config directory is provided by the loader-neutral `Platform` interface.

## Nodes and versions

| Node | Minecraft | Loader |
|---|---|---|
| `26.4.1-fabric` | 26.4.1 | Fabric |
| `26.4.1-neoforge` | 26.4.1 | NeoForge |

The supported matrix lives in `settings.gradle`, and all metadata/version values live in `stonecutter.properties.toml`. Adding or removing a Minecraft version or a loader is described in the [English wiki](https://github.com/N1zyx3/Deepslate/wiki/en/infrastructure-guide) (also available in [Russian](https://github.com/N1zyx3/Deepslate/wiki/ru/infrastructure-guide)).

## Build

```bash
./gradlew validateMatrix          # validate matrix, TOML, active node and source boundaries
./gradlew printMatrix             # print the node matrix as JSON
./gradlew build                   # build every node
./gradlew :26.4.1-fabric:build      # build one node
./gradlew :26.4.1-fabric:runClient  # launch a client for one node
./gradlew :26.4.1-fabric:runServer  # launch a server for one node
./gradlew :26.4.1-fabric:runDatagen # launch Fabric datagen for one node
./gradlew stonecutterSwitchTo26.4.1-fabric
./gradlew buildAndCollect+All       # build and collect jars into build/libs/
./gradlew buildAndCollect+26.4.1-fabric
```

Jars are written to `versions/<node>/build/libs/` as `deepslate-<version>+<mc>-<loader>.jar`. Collected jars are copied to the root `build/libs/`.

CI builds every node from the matrix automatically; adding or removing a node does not require editing workflow files.

### Development helpers

- `./gradlew generateIdeFiles` updates IDEA run configurations for every node.
- `./gradlew generatePersonalProperties` creates the gitignored `personal.properties` template used by `runClient` for player name, UUID, quick-play world, alt accounts and hot swap.
- `./gradlew downloadTestAssets` downloads Modrinth entries listed in `test_assets` (slugs or `slug@version`) for each node, using its loader and game version.
- `./gradlew checkDependencyUpdates` reports newer dependencies for every node without editing TOML.
- `./gradlew validateMatrix` checks the active node, loader build scripts/sources, orphan property tables and shared-source boundaries.

## Publishing

Publishing uses [`me.modmuss50.mod-publish-plugin`](https://modmuss50.github.io/mod-publish-plugin/) and sends releases to Modrinth and CurseForge. Project IDs and release type live at the top of `stonecutter.properties.toml`; publish relations (`requires`, `optional`, `incompatible`, `embedded`) live in each loader section. Release notes come from [`CHANGELOG.md`](CHANGELOG.md).

```bash
./gradlew publish+All                      # build and publish every node
./gradlew publish+26.4.1-fabric            # build and publish one node
./gradlew publishTest                        # dry-run every node
./gradlew :26.4.1-fabric:publishTest         # dry-run one node
./gradlew publish+26.4.1-fabric -Ptest_publish=true
```

Real publishing requires the `MODRINTH_API_KEY` and `CURSEFORGE_API_KEY` environment variables (or GitHub Actions secrets with the same names). Manual workflows `publish_all.yml` and `publish_specific.yml` accept `dry_run`, and `publish_specific.yml` additionally accepts a `node` input (see `./gradlew printMatrix`).

## Further documentation

- [English wiki](https://github.com/N1zyx3/Deepslate/wiki): [Customization Guide](https://github.com/N1zyx3/Deepslate/wiki/en/customization-guide) — adapting the template for your own mod (rename IDs/packages/resources, where to put code, checklist); [Infrastructure Guide](https://github.com/N1zyx3/Deepslate/wiki/en/infrastructure-guide) — how to add/remove Minecraft versions and loaders, source rules, TOML fields, troubleshooting; [Development Tasks](https://github.com/N1zyx3/Deepslate/wiki/en/development-tasks) — local development helpers.
- [Russian wiki](https://github.com/N1zyx3/Deepslate/wiki/ru/customization-guide): [Руководство по кастомизации](https://github.com/N1zyx3/Deepslate/wiki/ru/customization-guide) — адаптация шаблона под свой мод (переименование ID/пакетов/ресурсов, куда класть код, чек-лист); [Инфраструктура](https://github.com/N1zyx3/Deepslate/wiki/ru/infrastructure-guide) — добавление и удаление версий Minecraft и загрузчиков, правила исходников, поля TOML, диагностика; [Задачи разработки](https://github.com/N1zyx3/Deepslate/wiki/ru/development-tasks) — локальные помощники разработки.

## License

Deepslate is licensed under the MIT License. See [LICENSE](LICENSE).
