# Идеи, которые стоит перенять у Mossy

> Сравнение с проектом Mossy (`D:\.Others\Programming\Mossy`, анализ — `C:\Users\Matrix\.opencode\knowledge\Mossy.md`).
> Цель: взять лучшее из обоих проектов, не копируя код (лицензия Mossy — CC BY-ND 4.0) и не таща закрытый плагин.

## Приоритеты

- **P0** — даёт максимум пользы при малых затратах, сделать первым.
- **P1** — важная инфраструктура, когда появится реальная функциональность/релизы.
- **P2** — приятные улучшения на будущее.

---

## 1. Публикация и релизы (главный пробел Deepslate)

| # | Идея | Приоритет | Как в Deepslate |
|---|---|---|---|
| 1.1 | Автопубликация в Modrinth и CurseForge | P1 | Подключить открытый `me.modmuss50.mod-publish-plugin`; ID проектов и тип релиза — в `gradle.properties` (`mod.modrinth_id`, `mod.curseforge_id`, `mod.version_type`) |
| 1.2 | Задачи `publish+All`, `publish+<mcVersion>` | P1 | Сгенерировать задачи по версиям из `settings.gradle`; сначала `build`, потом `publish` |
| 1.3 | Dry-run публикации | P1 | Задача `publishTest` / флаг `-Ptest_publish` — проверка метаданных без загрузки |
| 1.4 | Changelog из `CHANGELOG.md` | P1 | Добавить `CHANGELOG.md` и передавать его в publish-плагин |
| 1.5 | Диапазоны версий MC и зависимости для платформ | P1 | Уже есть `deps.minecraft_range.<mc>` — использовать в описании релиза; добавить `depends_*`/optional-зависимости |
| 1.6 | Генерация publish-воркфлоу по версиям/платформам | P2 | Задача/скрипт, создающий `.github/workflows/publish_<version>.yml` из `settings.gradle` |
| 1.7 | Отдельные ручные воркфлоу `publish_all.yml` и `publish_specific.yml` | P1 | `workflow_dispatch` с inputs (`version`, `loader`, `dry_run`), секреты `MODRINTH_API_KEY`, `CURSEFORGE_API_KEY` |
| 1.8 | `buildAndCollect+<mcVersion>` | P2 | Сборка всех node в один шаг с упорядоченным выводом артефактов |

## 2. CI/CD

| # | Идея | Приоритет | Как в Deepslate |
|---|---|---|---|
| 2.1 | Сборка всех версий из `settings.gradle` в матрице | P0 | Matrix по `26.1.2`, `26.2`, `26.3` вместо одного `./gradlew build`; сейчас всё падает в одну задачу |
| 2.2 | Кэширование Gradle/зависимостей в CI | P1 | `gradle/actions/setup-gradle` |
| 2.3 | Проверка согласованности `gradle.properties` (все per-node ключи заданы для всех версий) | P1 | Небольшая задача/скрипт, валящая сборку при пропуске ключа |
| 2.4 | Шаблоны issue (bug report с `latest.log`, feature request) и PR | P2 | `.github/ISSUE_TEMPLATE/`, `.github/pull_request_template.md` |
| 2.5 | Автообновление версий зависимостей | P2 | Renovate/Dependabot или Gradle-задача, сверяющая `deps.*` с Modrinth/Maven; вручную уже ведётся в `gradle.properties` |

## 3. Сборка и зависимости

| # | Идея | Приоритет | Как в Deepslate |
|---|---|---|---|
| 3.1 | Разделение обязательных и опциональных зависимостей | P0 | Сейчас YACL и Mod Menu — жёсткие `implementation`. Mod Menu логично сделать optional (`modCompileOnly`/`modLocalRuntime` или проверка наличия), YACL — либо required, либо optional с fallback |
| 3.2 | Конфигурации `modImplementation`/`modCompileOnly`-стиля | P1 | Уже есть Loom; не тащить `implementation` для модовых зависимостей без осознания |
| 3.3 | Единый helper для плейсхолдеров ресурсов | P1 | В `build.gradle` `expandProperties` дублирует список ключей; собирать его автоматически из `mod.*`/`deps.*` + `nodeProp` |
| 3.4 | Расширить `expand` на другие ресурсы | P1 | `deepslate.mixins.json`/`deepslate.client.mixins.json`, `pack.mcmeta`, lang-файлы — если появятся версионно-зависимые значения |
| 3.5 | Автогенерация `versions/active.txt` и IDEA run-конфигураций | P2 | Полезно для команды/IDE; Stonecutter уже частично даёт |
| 3.6 | `personal.properties` (ник, UUID, quick-play мир, alt-аккаунты, hot-swap) | P2 | Генерировать отдельный gitignored файл для тестовых запусков |
| 3.7 | Загрузка тестовых ассетов с Modrinth | P2 | Задача `downloadTestAssets` по списку `test_assets` |
| 3.8 | Заготовки Access Widener / Access Transformer | P2 | Создать пустые `src/main/resources/deepslate.accesswidener` (и подключать при необходимости) |
| 3.9 | MixinExtras | P2 | Добавить как зависимость, когда появятся сложные миксины |

## 4. Код и архитектура

| # | Идея | Приоритет | Как в Deepslate |
|---|---|---|---|
| 4.1 | Разделить версионно-зависимый код Stonecutter-ветвлениями | P1 | Правило уже описано в `AGENTS.md`; при появлении 26.2/26.x API-различий не плодить копии классов |
| 4.2 | Единый логгер с уровнями/префиксами | P2 | `Deepslate.LOGGER` уже есть; при росте кода добавить debug-хелперы, привязанные к `config.debugLogging` |
| 4.3 | Общая точка входа, независимая от Fabric | P2 | Если когда-то NeoForge/Forge — выделить `CommonEntrypoint`/`ClientEntrypoint` вместо `ModInitializer` прямо в `Deepslate` (как в Mossy) |
| 4.4 | Утилиты конфига (Codec-хелперы, reload-listener) | P2 | Сейчас YACL `ConfigClassHandler` покрывает нужное; добавлять только по мере надобности |

## 5. Документация и процесс

| # | Идея | Приоритет | Как в Deepslate |
|---|---|---|---|
| 5.1 | Актуальный `README.md` | P0 | Сейчас, судя по метаданным, остались заглушки `This is an example description!`, ссылки на fabric-example-mod — заменить на реальные |
| 5.2 | `CHANGELOG.md` | P1 | Вести по версиям, использовать при публикации |
| 5.3 | Корректная кодировка ru-локализации и docs | P1 | У Mossy это больное место (`�`); в Deepslate следить за UTF-8 |
| 5.4 | `AGENTS.md` только с Core Rules + Project Navigation | P0 | Уже соблюдается — не раздувать |

---

## 6. Чего Deepslate не хватает по сравнению с Mossy (сводка)

1. **Публикация:** Modrinth/CurseForge, `mod-publish-plugin`, changelog, dry-run, диапазоны версий в релизе, generate-publish-workflows.
2. **CI:** сборка по матрице всех версий, publish-воркфлоу, шаблоны issue/PR.
3. **Мультизагрузочность:** только Fabric; нет NeoForge/Forge (осознанный выбор под 26.x, но это сужает аудиторию).
4. **Автоматизация зависимостей:** ручное ведение `deps.*`; нет автообновления/проверки согласованности.
5. **Ресурсная магия:** `expand` пока только для `fabric.mod.json`.
6. **Тестовые запуски:** нет `personal.properties`, авто-генерации run-конфигов, загрузки тестовых ассетов.
7. **MixinExtras / AW-заготовки** — отсутствуют.
8. **Библиотека-экосистема:** у Mossy общие утилиты вынесены в MossyLib; у Deepslate всё в моде — это плюс по контролю, но при росте нескольких модов может понадобиться внутренний core-модуль.

## 7. Что не перенимать из Mossy

- **Закрытый Gradle-плагин** и зависимость от чужой MossyLib — потеря контроля и хрупкость.
- **CC BY-ND 4.0** — код Mossy нельзя использовать как основу; идеи и подходы — можно.
- **Противоречивые дефолты** в `gradle.properties` (Mossy: `forge.multi_versions = 1.20.1`, а `versions_specifications = 1.21.10`) — у Deepslate единый источник истины уже лучше; не ломать это.
- **Мёртвые фичи-заглушки** (`mod_enabled` нигде не используется) — в Deepslate конфиг реально применяется, сохранять это.
- **Непроверенные загрузчики** (Forge 1.20.1 не собирался) — не заявлять поддержку без CI-матрицы.

---

## 8. План внедрения (минимальный полезный пакет)

1. P0: обновить `README.md` и метаданные мода (убрать заглушки fabric-example-mod).
2. P0: сделать Mod Menu optional (или явно зафиксировать как required в документации); проверить, что YACL-зависимость корректно объявлена.
3. P0: CI-матрица по версиям из `settings.gradle` + проверка полноты `deps.*` в `gradle.properties`.
4. P1: `CHANGELOG.md` + `me.modmuss50.mod-publish-plugin` + задачи `publish+All` / `publish+<mcVersion>` / dry-run + ручные publish-воркфлоу.
5. P1: автоматический сбор `expandProperties` из `mod.*`, `deps.*` и `nodeProp`.
6. P2: issue/PR-шаблоны, `personal.properties`, тестовые ассеты, MixinExtras, AW-заготовка.
