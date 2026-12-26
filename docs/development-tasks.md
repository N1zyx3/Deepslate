# Development tasks (P2 improvements)

This file documents the local development helpers added in the P2 pass.

## Publishing workflows

Generate one manual `workflow_dispatch` workflow per version in `settings.gradle`:

```bash
./gradlew generatePublishWorkflows
```

This creates `.github/workflows/publish_<version>.yml` with `loader` and `dry_run` inputs.

## Build and collect artifacts

```bash
./gradlew buildAndCollect+All        # build every node and collect jars into build/libs/
./gradlew buildAndCollect+26.3       # build a single node and collect its jar
```

Collected jars are printed in sorted order.

## IDE metadata

```bash
./gradlew generateIdeFiles
```

Writes `versions/active.txt` (from `stonecutter.gradle`) and local `.idea/runConfigurations/*.xml`
Gradle run configurations for client/server/datagen of every version.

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
which is a program argument).

## Test assets

Set `test_assets` in root `gradle.properties` (comma-separated Modrinth slugs, optionally
`slug@version_number`) and run:

```bash
./gradlew downloadTestAssets        # all versions
./gradlew :26.3:downloadTestAssets  # one version
```

Files are downloaded into `versions/<version>/run/mods` (or the node `run/mods` directory).

## Dependency update check

```bash
./gradlew checkDependencyUpdates
```

Queries Fabric Maven (Fabric API) and Modrinth (YACL, Mod Menu) for every node and reports newer
versions without modifying `gradle.properties`.
