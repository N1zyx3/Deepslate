# Customizing the Template for Your Own Mod

This guide is for people who have never seen this template before and want to build their own
mod on top of it. It does not cover the version/loader infrastructure (see
[`infrastructure-guide.md`](infrastructure-guide.md) for that) — only what you need to change
and where to put your own code.

## 1. The Template in a Minute

The template (currently a demo mod called **Deepslate**) supports multiple Minecraft versions
and loaders from one source tree:

| Layer | Location | What goes here |
|---|---|---|
| Shared code | `src/main/java` | Game logic independent of the loader and client |
| Shared resources | `src/main/resources` | Assets, language files, icon |
| Shared client code | `src/client/java` | Client-only features (rendering, screens, key bindings) |
| Loader adapters | `src/loader/fabric`, `src/loader/neoforge` | Entry points, metadata, mixin configs, `Platform` implementations |
| Build configuration | `stonecutter.properties.toml`, `settings.gradle` | Mod ID, dependency versions, version matrix |

Three things to remember:

1. **One mod — multiple nodes.** A node (`26.4.1-fabric`, `26.4.1-neoforge`) is a
   **Minecraft × loader** pair. Sources are shared, while loader specifics live in the
   loader's directory.
2. **`src/main` and `src/client` must not import loader APIs** (`net.fabricmc.*`,
   `net.neoforged.*`, `net.minecraftforge.*`), and `src/main` must not reference
   `net.n1zy.client.*`. `./gradlew validateMatrix` checks this.
3. **Metadata and versions are not hardcoded in build scripts.** They live in
   `stonecutter.properties.toml` and are substituted into resources as `${name}`
   (for example `${mod_id}`, `${version}`, `${java_version}`).

## 2. Step 1. Choose Your Identifiers

Pick:

- **mod id** — a short lowercase name using Latin letters, digits, `_` and `-`
  (for example `mycoolmod`). It becomes the jar name prefix, the asset namespace
  (`assets/<modid>/...`), the Modrinth/CurseForge ID and the config file name.
- **Java package** (group) — a reverse-domain name such as `com.example.mycoolmod`.
  The template uses `net.n1zy`.
- **mod name** — the display name, for example `My Cool Mod`.

Avoid changing `mod.id` after release: it would break existing saves that reference the
namespace and old config files.

## 3. Step 2. Rename Metadata in `stonecutter.properties.toml`

The top block of the file holds the mod metadata. Replace the values:

```toml
mod.id = "mycoolmod"
mod.version = "1.0.0"
mod.name = "My Cool Mod"
mod.description = "Short description of the mod."
mod.authors = "YourName"
mod.license = "MIT"
mod.homepage = "https://github.com/you/mycoolmod"
mod.sources = "https://github.com/you/mycoolmod"
mod.icon = "assets/mycoolmod/icon.png"
group = "com.example.mycoolmod"
```

Below it is the publishing block. You can keep the placeholders until you publish, but replace
them with your real Modrinth/CurseForge project IDs before an actual release:

```toml
mod.modrinth_id = "mycoolmod"
mod.curseforge_id = "0000000"
mod.version_type = "release" # release, beta or alpha
```

Leave the `[fabric]`, `[neoforge]` and `[<loader>."<version>"]` sections alone unless you
change dependencies. See section 5 of [`infrastructure-guide.md`](infrastructure-guide.md) for
adding dependencies.

## 4. Step 3. Rename the Java Package and Classes

The template package is `net.n1zy`. To move to your own (for example
`com.example.mycoolmod`):

1. Rename the directories:
   - `src/main/java/net/n1zy` → `src/main/java/com/example/mycoolmod`
   - `src/client/java/net/n1zy/client` → `src/client/java/com/example/mycoolmod/client`
   - `src/loader/fabric/java/net/n1zy` → `src/loader/fabric/java/com/example/mycoolmod`
   - `src/loader/neoforge/java/net/n1zy` → `src/loader/neoforge/java/com/example/mycoolmod`
2. In `.java` files, replace `package` declarations and all `import` statements referencing
   `net.n1zy` with your package.
3. Rename the `Deepslate` class (and `DeepslateLogger`, `DeepslateConfig`,
   `DeepslateConfigScreen`, `DeepslateFabric`, `DeepslateNeoForge`, etc.) to your own name —
   optional, but otherwise the old mod name stays in the codebase. If you rename it, update
   all references and the file name.
4. In `src/main/java/.../Deepslate.java` (the main mod class), change `MOD_ID`:

   ```java
   public static final String MOD_ID = "mycoolmod";
   ```

   It must **match** `mod.id` in `stonecutter.properties.toml`. `Deepslate.id("path")`, the
   logger and loader metadata all derive from `MOD_ID`, so you do not need to change the ID
   anywhere else.
5. In `settings.gradle`, update:
   - the import-boundary check `def clientImport = ~/^\s*import\s+(?:static\s+)?net\.n1zy\.client\./`
     — replace `net.n1zy` with your package (otherwise `validateMatrix` checks the wrong
     package);
   - `rootProject.name = 'mycoolmod'` at the end of the file.
6. Optional: in `settings.gradle`, replace the `"Deepslate ${node} ..."` run configuration
   names inside `generateIdeFiles` with your mod name.

**Do not forget paths in resources and build scripts that reference the package or name:**

- `src/loader/fabric/resources/fabric.mod.json` — class names in `entrypoints`
  (`com.example.mycoolmod.fabric.MyModFabric`, etc.);
- `src/loader/*/resources/*mixins*.json` — the `"package"` field must point to the
  `...mixin` and `...client.mixin` packages where your mixin classes live;
- `build-fabric.gradle` — `fabricModJsonPath` and `accessWidenerPath` point to files in
  `src/loader/fabric/resources`; if you did not rename those directories/files, the paths
  keep working.

## 5. Step 4. Rename Resources and Files

Besides Java code, "deepslate" appears in paths and file names:

| Item | Where | Replace with |
|---|---|---|
| Assets directory | `src/main/resources/assets/deepslate/` | `assets/<modid>/` |
| Language keys | `assets/<modid>/lang/*.json` (`deepslate.config.*`) | keys with your own prefix, e.g. `mycoolmod.config.*` (and update `Component.translatable(...)` in code) |
| Icon | `mod.icon = "assets/deepslate/icon.png"` in TOML | your path, e.g. `assets/mycoolmod/icon.png` (replace the file with your own icon too) |
| Access widener | `src/loader/fabric/resources/deepslate.accesswidener` | keep it or rename it; if renamed, update `accessWidenerPath` in `build-fabric.gradle` and `"accessWidener"` in `fabric.mod.json` |
| Mixin configs | `src/loader/{fabric,neoforge}/resources/deepslate.mixins.json`, `deepslate.client.mixins.json` | if renamed, update references in `fabric.mod.json` (`"mixins"`) and `META-INF/neoforge.mods.toml` (`[[mixins]] config=...`) |
| Mod config file | created as `config/deepslate.json5` from `Deepslate.MOD_ID` | renames automatically together with `MOD_ID` |

If you rename the `src/loader/<loader>/resources` directory, remember `build-fabric.gradle`:
`fabricModJsonPath` and `accessWidenerPath` are explicit paths. `build-neoforge.gradle` reads
`src/loader/neoforge/resources/META-INF/accesstransformer.cfg` by explicit path too.

After renaming, make sure no old names remain:

```bash
rg -i "deepslate|n1zy" --glob '!build/**' --glob '!versions/**'
```

(or `git grep -i "deepslate"` if `rg` is not installed). Replace leftovers in `README.md`,
`CHANGELOG.md`, `LICENSE`, `.github/ISSUE_TEMPLATE/*` and comments. Exceptions you do **not**
have to touch: the `deepslate.dev.*` system properties in `gradle/node-common.gradle` (an
internal template detail) and the history in `CHANGELOG.md`.

## 6. Step 5. Check That Everything Builds and Runs

```bash
./gradlew validateMatrix                    # validates TOML, active node and source boundaries
./gradlew :26.4.1-fabric:build              # Fabric build
./gradlew :26.4.1-neoforge:build            # NeoForge build
./gradlew :26.4.1-fabric:runClient          # launch the Fabric client
./gradlew :26.4.1-neoforge:runClient        # launch the NeoForge client
```

If the active node for your IDE is not the one you want, switch it:

```bash
./gradlew stonecutterSwitchTo26.4.1-fabric
```

Built jars are placed in `versions/<node>/build/libs/` and named
`<modid>-<version>+<mc>-<loader>.jar`. To build and copy them into the root `build/libs/`, run
`./gradlew buildAndCollect+All`.

## 7. Where to Put Your Code

| What you are adding | Where |
|---|---|
| Shared game logic (blocks, items, mechanics, commands) | `src/main/java` in your package |
| Shared resources (models, textures, recipes, localization) | `src/main/resources` |
| Client-side code (screens, HUD, rendering, key bindings) | `src/client/java` |
| Mixin into a shared class | `src/main/java/.../mixin` + add the class to `*mixins.json` (each loader has its own config!) |
| Client mixin | `src/client/java/.../client/mixin` + add to `*.client.mixins.json` of each loader |
| Code using loader APIs (Fabric events, NeoForge `@Mod`, registrations in its API) | `src/loader/fabric/java` or `src/loader/neoforge/java` |
| Loader metadata/configs | `src/loader/<loader>/resources` |

If shared code needs a loader capability (config directory, checking whether another mod is
loaded, mod version, etc.), add a method to `src/main/java/.../platform/Platform.java` and
implement it in `FabricPlatform` and `NeoForgePlatform`. The compiler will immediately tell
you if an adapter was forgotten. Call it from shared code through `Deepslate.platform()`.

Shared entry points:

- `CommonEntrypoint.init()` — shared server/common initialization (called from the Fabric and
  NeoForge entry points after installing `Platform`);
- `ClientEntrypoint.init()` — shared client initialization.

Put your own initialization there rather than into the loader entry points.

### Mixins

Mixin classes are shared, while mixin configs are per loader:

- common: `src/main/java/<package>/mixin/` + `deepslate.mixins.json` in
  `src/loader/fabric/resources` and `src/loader/neoforge/resources`;
- client: `src/client/java/<package>/client/mixin/` + `deepslate.client.mixins.json` in both
  resource directories.

When you add a mixin, register it in the `mixins` (or `client`) array **in both** config files,
otherwise it will not apply on one of the loaders. Configs support placeholders such as
`${java_version}`.

## 8. What You Can Remove from the Template

The template ships demo functionality that you can delete if your mod does not need it:

- **YACL config and settings screen:** `DeepslateConfig`, `DeepslateConfigScreen`,
  `ModMenuIntegration`, and the `DeepslateConfig` calls in `CommonEntrypoint` /
  `DeepslateLogger`. Then remove the YACL dependency from `build-fabric.gradle`,
  `build-neoforge.gradle` and `stonecutter.properties.toml`, the `requires`/`optional`
  entries, and the YACL/Mod Menu mentions in `fabric.mod.json` and `neoforge.mods.toml`.
  Remember the `ModMenuIntegration` entrypoint in `fabric.mod.json` as well.
- **Fabric datagen:** `DeepslateFabricDataGenerator`, the `fabric-datagen` entrypoint in
  `fabric.mod.json`, and the `fabricApi { configureDataGeneration { ... } }` block in
  `build-fabric.gradle` (if you do not plan to generate data).
- **Example mixins:** `ExampleMixin`, `ExampleClientMixin` and their entries in
  `*mixins.json` — add your new mixins in their place.

Whenever you remove something from the template, run `./gradlew validateMatrix build`.

## 9. Publishing

- The mod version is `mod.version` in `stonecutter.properties.toml`; the final node version is
  `<mod.version>+<mc>-<loader>`.
- Release notes come from `CHANGELOG.md`.
- Project IDs are `mod.modrinth_id` and `mod.curseforge_id`; release type is
  `mod.version_type`.
- Publishing relations are configured in the `[fabric]` and `[neoforge]` sections
  (`requires`, `optional`, `incompatible`, `embedded`).
- Before a real release, replace the `mod.curseforge_id = "0000000"` placeholder with your ID.
- Dry run: `./gradlew publishTest`. Real publishing requires the `MODRINTH_API_KEY` and
  `CURSEFORGE_API_KEY` environment variables (or GitHub Actions secrets with the same names).

## 10. First-Mod Checklist

- [ ] `mod.id`, `group` and `mod.*` in `stonecutter.properties.toml` are replaced.
- [ ] `net.n1zy` packages and directories are renamed; `MOD_ID` matches `mod.id`.
- [ ] `clientImport` and `rootProject.name` in `settings.gradle` are updated.
- [ ] Entry point class names in `fabric.mod.json` and mixin config `package` fields are updated.
- [ ] The `assets/<modid>/` directory, language keys and icon are replaced.
- [ ] `./gradlew validateMatrix` passes without errors.
- [ ] `./gradlew build` builds every node, and the client launches on both Fabric and NeoForge.
- [ ] `README.md`, `CHANGELOG.md`, `LICENSE` and issue templates are replaced with your own.
