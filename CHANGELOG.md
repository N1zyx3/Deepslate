# Changelog

All notable changes to Deepslate are documented in this file.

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
