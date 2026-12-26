# Deepslate

A lightweight multi-version Fabric mod for **Minecraft 26.1.2, 26.2, 26.3 and 26.4.1**, built with [Stonecutter](https://stonecutter.kikugie.dev/) from a single shared source tree.

## Requirements

- Fabric Loader 0.20.1+
- Java 25
- [Fabric API](https://modrinth.com/mod/fabric-api) (required)
- [Yet Another Config Lib](https://modrinth.com/mod/yacl) (required)
- [Mod Menu](https://modrinth.com/mod/modmenu) (optional — adds the config button)

## Configuration

Deepslate stores its config in `config/deepslate.json5`. Open it in-game from the Mod Menu config button.

## Versions

| Minecraft | Fabric API       |
|-----------|------------------|
| 26.1.2    | 0.155.3+26.1.2   |
| 26.2      | 0.161.0+26.2     |
| 26.3      | 0.166.2+26.3     |
| 26.4.1    | 0.170.1+26.4.1   |

All build metadata and dependency versions live in the root `gradle.properties`.
Per-version dependencies use the `deps.<name>.<minecraft_version>` keys.

## Build

```bash
./gradlew build                    # validate properties and build every registered version
./gradlew :26.3:build              # build a single version
./gradlew :26.3:runClient          # run a specific version
./gradlew validateProperties       # check that all per-node keys exist for every version
./gradlew stonecutterSwitchTo26.2  # switch the shared src/ to 26.2
./gradlew buildAndCollect+All      # build every version and collect jars into build/libs/
./gradlew buildAndCollect+26.3     # build and collect a single version
```

Jars are written to `versions/<version>/build/libs/`.
Collected jars from `buildAndCollect+*` are written to the root `build/libs/`.

CI builds every version declared in `settings.gradle` in a separate matrix job.

### Development helpers

- `./gradlew generatePublishWorkflows` generates `.github/workflows/publish_<version>.yml` for every version in `settings.gradle`.
- `./gradlew generateIdeFiles` updates `versions/active.txt` and local IDEA Gradle run configurations.
- `./gradlew generatePersonalProperties` creates the gitignored `personal.properties` template used by `runClient` for player name, UUID, quick-play world, alt accounts and hot swap.
- `./gradlew downloadTestAssets` downloads the Modrinth entries listed in `test_assets` (slugs or `slug@version`) into each node's `run/mods`.
- `./gradlew checkDependencyUpdates` reports newer Fabric API, YACL and Mod Menu versions without editing `gradle.properties`.
- Access widener support is wired through `src/main/resources/deepslate.accesswidener` (empty placeholder in the `official` namespace for unobfuscated 26.x); MixinExtras is available as a compile-time dependency (bundled by Fabric Loader 0.20.1+).

See [`docs/development-tasks.md`](docs/development-tasks.md) for details.

## Publishing

Publishing uses [`me.modmuss50.mod-publish-plugin`](https://modmuss50.github.io/mod-publish-plugin/) and sends releases to Modrinth and CurseForge. Project IDs, release type and platform dependencies live in the root `gradle.properties` (`mod.modrinth_id`, `mod.curseforge_id`, `mod.version_type`, `mod.depends_*`). Release notes come from [`CHANGELOG.md`](CHANGELOG.md).

```bash
./gradlew publish+All                      # build and publish every version
./gradlew publish+26.3                     # build and publish a single version
./gradlew publishTest                      # dry-run every version without uploading
./gradlew publish+26.3 -Ptest_publish=true # dry-run a single version
```

Real publishing requires the `MODRINTH_API_KEY` and `CURSEFORGE_API_KEY` environment variables (or GitHub Actions secrets with the same names). Manual workflows `publish_all.yml` and `publish_specific.yml` accept `loader` and `dry_run` inputs (plus `version` for a single release).

## License

Deepslate is licensed under the MIT License. See [LICENSE](LICENSE).
