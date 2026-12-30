# Version and Loader Infrastructure

This document describes how to add, disable, and remove Minecraft versions and loaders (Fabric, NeoForge, Forge) in the project, as well as how to extend the build.

## 1. Model

A node is a single **Minecraft × loader** pair, for example `26.4.1-fabric` or `26.4.1-neoforge`.

- `settings.gradle` contains the matrix of supported pairs and creates Stonecutter nodes from it.
- Each loader has its own build script, `build-<loader>.gradle`. Stonecutter assigns it to that loader's nodes.
- `gradle/node-common.gradle` contains conventions shared by all loaders: Java, sources, placeholder expansion, publishing, artifact collection, test assets, and `validateNode`.
- `stonecutter.properties.toml` stores mod metadata, loader versions, and dependency versions.
- `gradle.properties` stores only Gradle options, `java.version`, and build plugin versions (`loom_version`, `publish_plugin_version`, `neoforge_toolchain_version`).
- `stonecutter.gradle` stores the active node for the IDE and shared sources.

Currently `fabric` and `neoforge` are enabled for `26.4.1`. `forge` is listed in the matrix with an empty version list: it is a disabled loader.

### Directories

| Path | Purpose |
|---|---|
| `src/main/java`, `src/main/resources` | Shared code and resources without loader APIs |
| `src/client/java`, `src/client/resources` | Shared client code; `src/main` must not reference `net.n1zy.client` |
| `src/loader/<loader>/java` | Loader entry point, `Platform` implementation, mixins, and integrations |
| `src/loader/<loader>/resources` | Loader metadata, mixin configs, access widener/transformer |
| `build-<loader>.gradle` | Loader toolchain, dependencies, and build specifics |
| `gradle/node-common.gradle` | Shared node conventions |
| `stonecutter.properties.toml` | Values for nodes |
| `versions/<node>/build/` | Generated sources and artifacts; do not edit |

### Source Rules

1. `src/main` and `src/client` must not import `net.fabricmc.*`, `net.neoforged.*`, or `net.minecraftforge.*`. `validateMatrix` checks this.
2. `src/main` must not import `net.n1zy.client.*`: shared server code must not depend on client code.
3. Everything that uses loader APIs lives in `src/loader/<loader>`.
4. Stonecutter conditions (`//? if >=26.3 { ... }`) handle Minecraft version differences. The loader is selected by directory and build script, not by a condition in shared code.
5. If shared code needs a loader capability, add a method to `net.n1zy.platform.Platform` and implement it in every adapter. Compilation will immediately reveal any forgotten loader.

## 2. Commands

```bash
./gradlew validateMatrix                     # validate the matrix, TOML, active node, and source boundaries
./gradlew printMatrix                        # print the JSON node list
./gradlew build                              # build all nodes
./gradlew :26.3-fabric:build                 # build one node
./gradlew :26.3-fabric:runClient             # run a node's client
./gradlew :26.3-fabric:runServer             # run a node's server
./gradlew :26.3-fabric:runDatagen            # datagen (if the loader toolchain supports it)
./gradlew stonecutterSwitchTo26.3-fabric     # make a node active for the IDE

./gradlew buildAndCollect+All                # build all nodes and collect jars into build/libs
./gradlew buildAndCollect+26.3-fabric        # build and collect one node
./gradlew publish+All                        # publish all nodes
./gradlew publish+26.3-fabric                # publish one node
./gradlew publishTest                        # dry-run publishing for all nodes
./gradlew :26.3-fabric:publishTest           # dry-run publishing for one node
./gradlew checkDependencyUpdates             # check dependency updates for all nodes
./gradlew :26.3-fabric:checkDependencyUpdates
./gradlew downloadTestAssets                 # download test_assets for all nodes
./gradlew generateIdeFiles                   # active.txt and IDEA run configurations
./gradlew generatePersonalProperties         # create personal.properties if missing
```

Artifact names include the loader: `deepslate-<version>+<mc>-<loader>.jar`.

## 3. Add a Minecraft Version

Example: add `26.5` for Fabric.

1. In `settings.gradle`, add the version to the desired loader's list:

   ```groovy
   fabric: ['26.1.2', '26.2', '26.3', '26.4.1', '26.5'],
   ```

   A version can be added for only some loaders — the matrix does not have to be complete.

2. In `stonecutter.properties.toml`, add a block for each new node:

   ```toml
   [fabric."26.5"]
   fabric_api = "0.xxx.x+26.5"
   yacl = "x.y.z+26.5-fabric"
   modmenu = "x.y.z"
   minecraft_range = ">=26.5 <26.6"
   ```

   For another loader, add its `[<loader>."26.5"]` block with its required keys.

3. Run `./gradlew validateMatrix`. If necessary, adjust the code with Stonecutter conditions `//? if >=26.5 { ... }` and verify the build:

   ```bash
   ./gradlew :26.5-fabric:build
   ```

Build scripts, CI, publishing tasks, and IDE configurations do not need changes: they are generated from the matrix.

### Remove a Minecraft Version

1. Remove the version from the lists in `settings.gradle`.
2. Remove the `[<loader>."<version>"]` blocks from `stonecutter.properties.toml`.
3. If the removed node was active, switch `stonecutter.active` in `stonecutter.gradle` to an existing node.
4. Run `./gradlew validateMatrix`.

The validator will report remaining TOML tables for removed nodes and an invalid active node.

## 4. Add a Loader

Example: enable NeoForge for `26.3`.

1. **Matrix.** In `settings.gradle`, populate the list:

   ```groovy
   neoforge: ['26.3'],
   ```

2. **Build script.** Create `build-neoforge.gradle`. It must:
   - apply the official NeoForge toolchain Gradle plugin for the selected MC version;
   - apply `maven-publish` and `me.modmuss50.mod-publish-plugin`;
   - read node values via `sc.properties.tags(mcVersion, 'neoforge')`;
   - populate `ext.loaderId`, `ext.modLoaders`, `ext.requiredNodeKeys`, `ext.loaderExpansion`;
   - apply `gradle/node-common.gradle`;
   - declare repositories, the Minecraft/NeoForge dependency, shared libraries, and sources;
   - register a `checkDependencyUpdates` task if it should participate in the root check.

   Skeleton:

   ```groovy
   plugins {
       id '<official-neoforge-toolchain-plugin>' version "${neoforge_toolchain_version}"
       id 'maven-publish'
       id 'me.modmuss50.mod-publish-plugin' version "${publish_plugin_version}"
   }

   def mcVersion = sc.current.version
   sc.properties.tags(mcVersion, 'neoforge')

   def nodeValue = { String key ->
       def value = sc.properties.getOrNull(key)
       if (value == null || value.toString().trim().isEmpty()) {
           throw new GradleException("Missing property '${key}' for NeoForge node ${mcVersion}-neoforge")
       }
       value.toString()
   }

   ext.loaderId = 'neoforge'
   ext.modLoaders = ['neoforge']
   ext.requiredNodeKeys = ['loader', 'neoforge', 'yacl', 'minecraft_range']
   ext.loaderExpansion = [
       loader         : nodeValue('loader'),
       neoforge       : nodeValue('neoforge'),
       yacl           : nodeValue('yacl'),
       minecraft_range: nodeValue('minecraft_range'),
   ]

   apply from: rootProject.file('gradle/node-common.gradle')

   repositories {
       maven { url = 'https://maven.neoforged.net/releases' }
       // Library repositories
   }

   dependencies {
       // Minecraft/NeoForge and libraries using the selected toolchain syntax.
   }

   tasks.register('checkDependencyUpdates') {
       group = 'verification'
       description = "Checks NeoForge dependencies for node ${mcVersion}-neoforge."
       doLast {
           // Check NeoForge/library versions; if there are no checks, do nothing.
       }
   }
   ```

   Plugin names, configurations, and coordinates depend on the official toolchain supporting the required Minecraft version. The contract with `gradle/node-common.gradle` matters, not specific coordinates.

   `ext` fields:

   | Field | Meaning |
   |---|---|
   | `loaderId` | Directory name `src/loader/<id>`, TOML tag, and Modrinth loader-id |
   | `modLoaders` | Loader list for `publishMods.modLoaders` |
   | `requiredNodeKeys` | TOML keys required for every node of the loader (in addition to shared ones) |
   | `loaderExpansion` | Placeholders for resource templates, for example `${loader}`, `${yacl}`, `${minecraft_range}` |

   `node-common.gradle` adds `mod_*`, `version`, and `java_version` itself.

3. **Loader sources.** Create `src/loader/neoforge`:
   - `java/...` — entry point, `Platform`, client integrations, mixins;
   - `resources/...` — metadata (`META-INF/neoforge.mods.toml` or the current format), mixin configs, access transformer.

   The entry point must set the platform and invoke shared code:

   ```java
   Deepslate.setPlatform(new NeoForgePlatform());
   CommonEntrypoint.init();
   ```

   The client entry point calls `ClientEntrypoint.init()`.

4. **TOML.** Add the loader sections:

   ```toml
   [neoforge]
   loader = "x.y.z"
   requires = "yacl"
   optional = ""
   incompatible = ""
   embedded = ""

   [neoforge."26.3"]
   neoforge = "x.y.z"
   yacl = "x.y.z"
   minecraft_range = ">=26.3 <26.4"
   ```

   The keys `requires`, `optional`, `incompatible`, and `embedded` are read from the loader section and used during publishing.

5. **Verification.**

   ```bash
   ./gradlew validateMatrix :26.3-neoforge:build
   ```

Shared code, `build-fabric.gradle`, CI, and aggregate tasks do not change when adding a loader. If shared code needs a new loader capability, extend `Platform` and implement the method in every adapter.

### Remove or Disable a Loader

**Temporarily disable:** clear the version list in `settings.gradle` (`neoforge: []`). Files can remain; nodes disappear from the build, publishing, and CI.

**Remove completely:**

1. Remove the loader from `supported` in `settings.gradle` (or leave an empty list if you want to keep the name in the matrix).
2. Remove `build-<loader>.gradle`.
3. Remove `src/loader/<loader>`.
4. Remove the `[<loader>]` and `[<loader>."<version>"]` sections from `stonecutter.properties.toml`.
5. If the removed node was active, switch `stonecutter.active`.
6. Remove the loader's plugin version/repository from `gradle.properties`/`settings.gradle` if they are no longer needed.
7. Run `./gradlew validateMatrix build`.

## 5. Common Changes

### Add or Update a Dependency

- Shared by all versions of a loader — a key in the `[<loader>]` section.
- Minecraft version-dependent — a key in `[<loader>."<version>"]`.
- Add the key to `requiredNodeKeys` and `loaderExpansion` if it is used in metadata, and read it in `dependencies`.

### Add a Placeholder to Metadata

1. Add the value to `ext.loaderExpansion` (or use an existing `mod_*`, `version`, `java_version`).
2. Use `${name}` in `fabric.mod.json`, `*.mods.toml`, `*mixins*.json`, `pack.mcmeta`, or language files. These files are expanded automatically in `processResources`.

### Change Publish Metadata

- Shared IDs and release type — in the TOML root (`mod.modrinth_id`, `mod.curseforge_id`, `mod.version_type`).
- Dependency relations — in the loader section: `requires`, `optional`, `incompatible`, `embedded`.
- Publish version and file name — from the node's `version`; the version has the form `<mod.version>+<mc>-<loader>`.

### Add a Tab/Integration for Only One Loader

Place code in `src/loader/<loader>/java` and resources in `src/loader/<loader>/resources`. Shared code must not know about it except through a `Platform` call or a shared interface.

## 6. Troubleshooting

| Error | Cause and action |
|---|---|
| `Missing property '...' for node '...'` | TOML has no key for this node, or the loader did not add it to `requiredNodeKeys`/`loaderExpansion` |
| `table for node '...' is not in the matrix` | TOML still contains a section for a removed pair; remove it or restore the version to the matrix |
| `Active node '...' is not in the supported matrix` | Fix `stonecutter.active` in `stonecutter.gradle` |
| `Missing build script for node` / `Missing loader sources` | A loader enabled in the matrix has no `build-<loader>.gradle` or `src/loader/<loader>` |
| `Shared source boundary violations` | `src/main`/`src/client` imports a loader API, or `src/main` references `net.n1zy.client` |
| `Missing property (xxx) for Groovy template expansion` | A resource uses `${xxx}` that is not in `loaderExpansion`/`mod_*` |
| `Orphaned tables` | TOML contains a section for an unknown loader or a removed node |

Before committing infrastructure changes, it is enough to run:

```bash
./gradlew validateMatrix build
```
