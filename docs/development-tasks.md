# Development tasks

Local helpers operate on nodes from the supported matrix in `settings.gradle`.
A node is written as `<minecraftVersion>-<loader>`, for example `26.3-fabric`.
See [`infrastructure-guide.md`](infrastructure-guide.md) for adding or removing nodes.

## Matrix validation

```bash
./gradlew validateMatrix
./gradlew printMatrix
```

`validateMatrix` checks the active node, loader build scripts and source directories, orphan
tables in `stonecutter.properties.toml` and source boundaries in `src/main`/`src/client`.
`printMatrix` prints the node list as JSON.

## Build and collect artifacts

```bash
./gradlew build                              # every node
./gradlew :26.3-fabric:build                 # one node
./gradlew buildAndCollect+All                # every node into root build/libs/
./gradlew buildAndCollect+26.3-fabric        # one node into root build/libs/
```

Jars are named `deepslate-<modVersion>+<mcVersion>-<loader>.jar`.

## IDE metadata

```bash
./gradlew generateIdeFiles
```

Writes `versions/active.txt` from `stonecutter.gradle` and local
`.idea/runConfigurations/*.xml` Gradle run configurations for client and server of every node.
Stale generated run configurations are removed.

## Personal run settings

```bash
./gradlew generatePersonalProperties
```

Creates the gitignored `personal.properties` template. Supported keys:

- `player.name`, `player.uuid`
- `quick_play.world` (passed as `--quickPlaySingleplayer`)
- `alt_accounts`
- `hot_swap`

The values are passed to `runClient` as `deepslate.dev.*` system properties (except the world,
which is a program argument). The common node script consumes this file for every loader.

## Test assets

Set `test_assets` at the top of `stonecutter.properties.toml` (comma-separated Modrinth slugs,
optionally `slug@version_number`) and run:

```bash
./gradlew downloadTestAssets                 # every node
./gradlew :26.3-fabric:downloadTestAssets     # one node
```

Files are downloaded into `versions/<node>/run/mods` using the node's loader and game version
when querying Modrinth.

## Dependency update check

```bash
./gradlew checkDependencyUpdates             # every node
./gradlew :26.3-fabric:checkDependencyUpdates
```

Reports newer dependencies for each node without modifying TOML. Fabric uses Fabric Maven for
Fabric API and Modrinth for YACL/Mod Menu. Other loaders provide their own checker task in
`build-<loader>.gradle`.

## Publishing

```bash
./gradlew publish+All
./gradlew publish+26.3-fabric
./gradlew publishTest
./gradlew :26.3-fabric:publishTest
```

Publishing metadata is assembled per node by `gradle/node-common.gradle`; loader-specific
relations come from the loader's TOML section. CI workflows are node-agnostic and read the matrix
at runtime.
