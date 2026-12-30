# Changelog

All notable changes to Deepslate are documented in this file.

## [Unreleased]

### Added

- Node matrix (`<minecraftVersion>-<loader>`) in `settings.gradle`, with per-loader build scripts and shared conventions in `gradle/node-common.gradle`.
- Structured project and dependency catalog in `stonecutter.properties.toml`; supported matrix and loader operations are documented in `docs/en/infrastructure-guide.md` and `docs/ru/infrastructure-guide.md`.
- Loader-neutral `Platform` service and Fabric adapter in `src/loader/fabric`; shared code no longer imports Fabric APIs.
- Node-aware CI matrix, publishing tasks, IDE generation, dependency checks and test-asset download.
- `validateMatrix` and `printMatrix` tasks, including orphan TOML table and shared-source boundary checks.
- `buildAndCollect+All` / `buildAndCollect+<node>` tasks that build nodes and collect jars into root `build/libs/`.
- Issue templates (bug report with `latest.log` request, feature request) and a pull request template.
- Dependency update report task (`checkDependencyUpdates`) for Fabric Maven and Modrinth.
- Generated IDE metadata: `versions/active.txt` and IDEA Gradle run configurations (`generateIdeFiles`).
- Gitignored `personal.properties` generation and `runClient` wiring (`generatePersonalProperties`).
- Modrinth test-asset download task (`downloadTestAssets`) driven by `test_assets`.
- Access widener placeholder (`deepslate.accesswidener`) and access transformer placeholder.
- MixinExtras compile-time dependency.
- Debug-aware `DeepslateLogger` helpers and platform-independent `CommonEntrypoint` / `ClientEntrypoint`.
- Config helpers (`reload`, `save`, `isEnabled`, `isDebugLogging`).

### Changed

- Node-scoped commands now include the loader, for example `:26.3-fabric:build`, `publish+26.3-fabric` and `buildAndCollect+26.3-fabric`; jars are named `deepslate-<version>+<mc>-<loader>.jar`.
- Removed generated per-version publish workflows; `publish_all.yml` and `publish_specific.yml` are now node-agnostic.
- `gradle.properties` now stores only Gradle options, `java.version` and plugin versions.

### Removed

- The per-version publish workflow generator (`generatePublishWorkflows`).
- Generated per-version publish workflows (`publish_26.*.yml`).

## [1.0.0] - 2026-12-22

### Added

- Initial multi-version Fabric release for Minecraft 26.1.2, 26.2, 26.3 and 26.4.1.
- YACL-backed configuration screen with optional Mod Menu integration.
- Automated publishing to Modrinth and CurseForge through `me.modmuss50.mod-publish-plugin`.
- Per-version publish tasks (`publish+All`, `publish+<mcVersion>`), dry-run publishing (`publishTest` or `-Ptest_publish`), and manual GitHub Actions publish workflows.
- Multi-version CI matrix with Gradle caching.
- Automatic resource placeholder expansion for mod metadata, mixin configs, language files and per-node dependency versions.

### Changed

- Clarified dependency configurations for unobfuscated Minecraft 26.x (Loom does not create `mod*` configurations when remapping is disabled).
