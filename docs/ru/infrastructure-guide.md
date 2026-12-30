# Инфраструктура версий и загрузчиков

Документ описывает, как в проекте добавлять, отключать и удалять версии Minecraft и загрузчики (Fabric, NeoForge, Forge), а также как расширять сборку.

## 1. Модель

Узел (node) — это одна пара **Minecraft × загрузчик**, например `26.4.1-fabric` или `26.4.1-neoforge`.

- `settings.gradle` содержит матрицу поддерживаемых пар и создаёт из неё узлы Stonecutter.
- У каждого загрузчика свой build-скрипт `build-<loader>.gradle`. Stonecutter назначает его узлам этого загрузчика.
- `gradle/node-common.gradle` содержит общие для всех загрузчиков конвенции: Java, исходники, раскрытие плейсхолдеров, публикацию, сбор артефактов, тестовые ассеты и `validateNode`.
- `stonecutter.properties.toml` хранит метаданные мода, версии загрузчиков и зависимостей.
- `gradle.properties` хранит только параметры Gradle, `java.version` и версии build-плагинов (`loom_version`, `publish_plugin_version`, `neoforge_toolchain_version`).
- `stonecutter.gradle` хранит активный узел для IDE и общих исходников.

Сейчас `fabric` и `neoforge` включены для `26.4.1`. `forge` перечислен в матрице с пустым списком версий: это отключённый загрузчик.

### Каталоги

| Путь | Назначение |
|---|---|
| `src/main/java`, `src/main/resources` | Общий код и ресурсы без API загрузчиков |
| `src/client/java`, `src/client/resources` | Общий клиентский код; `src/main` не должен ссылаться на `net.n1zy.client` |
| `src/loader/<loader>/java` | Точка входа, реализация `Platform`, миксины и интеграции конкретного загрузчика |
| `src/loader/<loader>/resources` | Метаданные, конфиги миксинов, access widener/transformer загрузчика |
| `build-<loader>.gradle` | Тулчейн, зависимости и особенности сборки загрузчика |
| `gradle/node-common.gradle` | Общие конвенции узла |
| `stonecutter.properties.toml` | Значения для узлов |
| `versions/<node>/build/` | Сгенерированные исходники и артефакты; не редактировать |

### Правила исходников

1. В `src/main` и `src/client` запрещены импорты `net.fabricmc.*`, `net.neoforged.*`, `net.minecraftforge.*`. Это проверяет `validateMatrix`.
2. В `src/main` запрещены импорты `net.n1zy.client.*`: общий серверный код не должен зависеть от клиентского.
3. Всё, что использует API загрузчика, живёт в `src/loader/<loader>`.
4. Условия Stonecutter (`//? if >=26.3 { ... }`) отвечают за различия версий Minecraft. Загрузчик выбирается каталогом и build-скриптом, а не условием в общем коде.
5. Если общему коду нужна возможность загрузчика, добавьте метод в `net.n1zy.platform.Platform` и реализуйте его в каждом адаптере. Компиляция сразу покажет забытый загрузчик.

## 2. Команды

```bash
./gradlew validateMatrix                     # проверить матрицу, TOML, активный узел и границы исходников
./gradlew printMatrix                        # вывести JSON-список узлов
./gradlew build                              # собрать все узлы
./gradlew :26.3-fabric:build                 # собрать один узел
./gradlew :26.3-fabric:runClient             # запустить клиент узла
./gradlew :26.3-fabric:runServer             # запустить сервер узла
./gradlew :26.3-fabric:runDatagen            # datagen (если тулчейн загрузчика его поддерживает)
./gradlew stonecutterSwitchTo26.3-fabric     # сделать узел активным для IDE

./gradlew buildAndCollect+All                # собрать все узлы и сложить jar в build/libs
./gradlew buildAndCollect+26.3-fabric        # собрать и сложить один узел
./gradlew publish+All                        # опубликовать все узлы
./gradlew publish+26.3-fabric                # опубликовать один узел
./gradlew publishTest                        # dry-run публикации всех узлов
./gradlew :26.3-fabric:publishTest           # dry-run публикации одного узла
./gradlew checkDependencyUpdates             # проверить обновления зависимостей всех узлов
./gradlew :26.3-fabric:checkDependencyUpdates
./gradlew downloadTestAssets                 # скачать test_assets для всех узлов
./gradlew generateIdeFiles                   # active.txt и IDEA run-конфигурации
./gradlew generatePersonalProperties         # создать personal.properties, если его нет
```

Имена артефактов включают загрузчик: `deepslate-<version>+<mc>-<loader>.jar`.

## 3. Добавить версию Minecraft

Пример: добавить `26.5` для Fabric.

1. В `settings.gradle` добавьте версию в список нужного загрузчика:

   ```groovy
   fabric: ['26.1.2', '26.2', '26.3', '26.4.1', '26.5'],
   ```

   Версию можно добавить только части загрузчиков — матрица не обязана быть полной.

2. В `stonecutter.properties.toml` добавьте блок для каждого нового узла:

   ```toml
   [fabric."26.5"]
   fabric_api = "0.xxx.x+26.5"
   yacl = "x.y.z+26.5-fabric"
   modmenu = "x.y.z"
   minecraft_range = ">=26.5 <26.6"
   ```

   Для другого загрузчика добавьте его блок `[<loader>."26.5"]` с его обязательными ключами.

3. Выполните `./gradlew validateMatrix`. При необходимости поправьте код Stonecutter-условиями `//? if >=26.5 { ... }` и проверьте сборку:

   ```bash
   ./gradlew :26.5-fabric:build
   ```

Build-скрипты, CI, задачи публикации и IDE-конфигурации менять не нужно: они строятся по матрице.

### Удалить версию Minecraft

1. Уберите версию из списков в `settings.gradle`.
2. Удалите блоки `[<loader>."<version>"]` из `stonecutter.properties.toml`.
3. Если удалённый узел был активным, переключите `stonecutter.active` в `stonecutter.gradle` на существующий узел.
4. Выполните `./gradlew validateMatrix`.

Валидатор сообщит об оставшихся TOML-таблицах удалённых узлов и о неверном активном узле.

## 4. Добавить загрузчик

Пример: включить NeoForge для `26.3`.

1. **Матрица.** В `settings.gradle` заполните список:

   ```groovy
   neoforge: ['26.3'],
   ```

2. **Build-скрипт.** Создайте `build-neoforge.gradle`. Он должен:
   - применить официальный Gradle-плагин тулчейна NeoForge для выбранной версии MC;
   - применить `maven-publish` и `me.modmuss50.mod-publish-plugin`;
   - прочитать значения узла через `sc.properties.tags(mcVersion, 'neoforge')`;
   - заполнить `ext.loaderId`, `ext.modLoaders`, `ext.requiredNodeKeys`, `ext.loaderExpansion`;
   - применить `gradle/node-common.gradle`;
   - объявить репозитории, зависимость Minecraft/NeoForge, общие библиотеки и исходники;
   - зарегистрировать задачу `checkDependencyUpdates`, если она должна участвовать в корневой проверке.

   Каркас:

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
       // Репозитории библиотек
   }

   dependencies {
       // Minecraft/NeoForge и библиотеки в синтаксисе выбранного тулчейна.
   }

   tasks.register('checkDependencyUpdates') {
       group = 'verification'
       description = "Checks NeoForge dependencies for node ${mcVersion}-neoforge."
       doLast {
           // Проверка версий NeoForge/библиотек; при отсутствии проверок можно ничего не делать.
       }
   }
   ```

   Имена плагина, конфигураций и координат зависят от официального тулчейна, поддерживающего нужную версию Minecraft. Важен контракт с `gradle/node-common.gradle`, а не конкретные координаты.

   Поля `ext`:

   | Поле | Что означает |
   |---|---|
   | `loaderId` | Имя каталога `src/loader/<id>`, тег TOML и loader-id для Modrinth |
   | `modLoaders` | Список загрузчиков для `publishMods.modLoaders` |
   | `requiredNodeKeys` | Ключи TOML, которые обязательны для каждого узла загрузчика (кроме общих) |
   | `loaderExpansion` | Плейсхолдеры для шаблонов ресурсов, например `${loader}`, `${yacl}`, `${minecraft_range}` |

   `node-common.gradle` сам добавляет `mod_*`, `version` и `java_version`.

3. **Исходники загрузчика.** Создайте `src/loader/neoforge`:
   - `java/...` — точка входа, `Platform`, клиентские интеграции, миксины;
   - `resources/...` — метаданные (`META-INF/neoforge.mods.toml` или актуальный формат), конфиги миксинов, access transformer.

   Точка входа должна установить платформу и вызвать общий код:

   ```java
   Deepslate.setPlatform(new NeoForgePlatform());
   CommonEntrypoint.init();
   ```

   Клиентская точка входа вызывает `ClientEntrypoint.init()`.

4. **TOML.** Добавьте секции загрузчика:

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

   Ключи `requires`, `optional`, `incompatible`, `embedded` читаются из секции загрузчика и используются при публикации.

5. **Проверка.**

   ```bash
   ./gradlew validateMatrix :26.3-neoforge:build
   ```

Общий код, `build-fabric.gradle`, CI и агрегатные задачи при добавлении загрузчика не меняются. Если общему коду понадобилась новая возможность загрузчика, расширьте `Platform` и реализуйте метод во всех адаптерах.

### Удалить или отключить загрузчик

**Временно отключить:** очистите список версий в `settings.gradle` (`neoforge: []`). Файлы можно оставить; узлы исчезнут из сборки, публикации и CI.

**Удалить полностью:**

1. Удалите загрузчик из `supported` в `settings.gradle` (или оставьте пустой список, если хотите сохранить имя в матрице).
2. Удалите `build-<loader>.gradle`.
3. Удалите `src/loader/<loader>`.
4. Удалите секции `[<loader>]` и `[<loader>."<version>"]` из `stonecutter.properties.toml`.
5. Если удалённый узел был активным, переключите `stonecutter.active`.
6. Удалите версию плагина/репозиторий загрузчика из `gradle.properties`/`settings.gradle`, если они больше не нужны.
7. Выполните `./gradlew validateMatrix build`.

## 5. Типовые изменения

### Добавить или обновить зависимость

- Общая для всех версий загрузчика — ключ в секции `[<loader>]`.
- Зависящая от версии Minecraft — ключ в `[<loader>."<version>"]`.
- Добавьте ключ в `requiredNodeKeys` и в `loaderExpansion`, если он используется в метаданных, и прочитайте его в `dependencies`.

### Добавить плейсхолдер в метаданные

1. Добавьте значение в `ext.loaderExpansion` (или используйте готовый `mod_*`, `version`, `java_version`).
2. Используйте `${имя}` в `fabric.mod.json`, `*.mods.toml`, `*mixins*.json`, `pack.mcmeta` или языковых файлах. Эти файлы автоматически раскрываются в `processResources`.

### Изменить publish-метаданные

- Общие ID и тип релиза — в корне TOML (`mod.modrinth_id`, `mod.curseforge_id`, `mod.version_type`).
- Связи зависимостей — в секции загрузчика: `requires`, `optional`, `incompatible`, `embedded`.
- Версия и имя файла публикации — из `version` узла; версия имеет вид `<mod.version>+<mc>-<loader>`.

### Добавить вкладку/интеграцию только для одного загрузчика

Разместите код в `src/loader/<loader>/java`, ресурсы — в `src/loader/<loader>/resources`. Общий код не должен о ней знать, кроме вызова через `Platform` или общий интерфейс.

## 6. Диагностика

| Ошибка | Причина и действие |
|---|---|
| `Missing property '...' for node '...'` | В TOML нет ключа для этого узла или загрузчик не добавил его в `requiredNodeKeys`/`loaderExpansion` |
| `table for node '...' is not in the matrix` | В TOML осталась секция удалённой пары; удалите её или верните версию в матрицу |
| `Active node '...' is not in the supported matrix` | Исправьте `stonecutter.active` в `stonecutter.gradle` |
| `Missing build script for node` / `Missing loader sources` | Для включённого в матрицу загрузчика нет `build-<loader>.gradle` или `src/loader/<loader>` |
| `Shared source boundary violations` | В `src/main`/`src/client` попал импорт API загрузчика или `src/main` ссылается на `net.n1zy.client` |
| `Missing property (xxx) for Groovy template expansion` | В ресурсе используется `${xxx}`, которого нет в `loaderExpansion`/`mod_*` |
| `Orphaned tables` | В TOML есть секция неизвестного загрузчика или удалённого узла |

Перед коммитом изменений инфраструктуры достаточно выполнить:

```bash
./gradlew validateMatrix build
```
