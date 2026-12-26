# Changelog

All notable changes to Deepslate are documented in this file.

## [Unreleased]

### Added

- Per-version publish workflow generator (`generatePublishWorkflows`).
- `buildAndCollect+All` / `buildAndCollect+<version>` tasks that build nodes and collect jars into root `build/libs/`.
- Issue templates (bug report with `latest.log` request, feature request) and a pull request template.
- Dependency update report task (`checkDependencyUpdates`) for Fabric Maven and Modrinth.
- Generated IDE metadata: `versions/active.txt` and IDEA Gradle run configurations (`generateIdeFiles`).
- Gitignored `personal.properties` generation and `runClient` wiring (`generatePersonalProperties`).
- Modrinth test-asset download task (`downloadTestAssets`) driven by `test_assets`.
- Access widener placeholder (`deepslate.accesswidener`) and access transformer placeholder.
- MixinExtras compile-time dependency.
- Debug-aware `DeepslateLogger` helpers and platform-independent `CommonEntrypoint` / `ClientEntrypoint`.
- Config helpers (`reload`, `save`, `isEnabled`, `isDebugLogging`).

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
