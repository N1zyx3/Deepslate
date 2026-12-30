# Задачи разработки

Локальные помощники работают с узлами из поддерживаемой матрицы в `settings.gradle`.
Узел записывается как `<minecraftVersion>-<loader>`, например `26.3-fabric`.
О добавлении и удалении узлов см. [`infrastructure-guide.md`](infrastructure-guide.md).

## Проверка матрицы

```bash
./gradlew validateMatrix
./gradlew printMatrix
```

`validateMatrix` проверяет активный узел, build-скрипты и каталоги исходников загрузчиков,
лишние таблицы в `stonecutter.properties.toml` и границы исходников в `src/main`/`src/client`.
`printMatrix` выводит список узлов в формате JSON.

## Сборка и сбор артефактов

```bash
./gradlew build                              # все узлы
./gradlew :26.3-fabric:build                 # один узел
./gradlew buildAndCollect+All                # все узлы в корневой build/libs/
./gradlew buildAndCollect+26.3-fabric        # один узел в корневой build/libs/
```

Jar-файлы называются `deepslate-<modVersion>+<mcVersion>-<loader>.jar`.

## Метаданные IDE

```bash
./gradlew generateIdeFiles
```

Записывает `versions/active.txt` из `stonecutter.gradle` и локальные
`.idea/runConfigurations/*.xml` Gradle-конфигурации запуска клиента и сервера каждого узла.
Устаревшие сгенерированные конфигурации запуска удаляются.

## Личные настройки запуска

```bash
./gradlew generatePersonalProperties
```

Создаёт шаблон `personal.properties`, игнорируемый Git. Поддерживаемые ключи:

- `player.name`, `player.uuid`
- `quick_play.world` (передаётся как `--quickPlaySingleplayer`)
- `alt_accounts`
- `hot_swap`

Значения передаются в `runClient` как системные свойства `deepslate.dev.*` (кроме мира,
который передаётся аргументом программы). Общий скрипт узла читает этот файл для каждого загрузчика.

## Тестовые ассеты

Задайте `test_assets` в начале `stonecutter.properties.toml` (слаги Modrinth через запятую,
при необходимости `slug@version_number`) и выполните:

```bash
./gradlew downloadTestAssets                 # все узлы
./gradlew :26.3-fabric:downloadTestAssets     # один узел
```

Файлы скачиваются в `versions/<node>/run/mods` с использованием загрузчика и версии игры узла
при запросе к Modrinth.

## Проверка обновлений зависимостей

```bash
./gradlew checkDependencyUpdates             # все узлы
./gradlew :26.3-fabric:checkDependencyUpdates
```

Сообщает о более новых зависимостях для каждого узла без изменения TOML. Fabric использует
Fabric Maven для Fabric API и Modrinth для YACL/Mod Menu. Другие загрузчики предоставляют
собственную задачу проверки в `build-<loader>.gradle`.

## Публикация

```bash
./gradlew publish+All
./gradlew publish+26.3-fabric
./gradlew publishTest
./gradlew :26.3-fabric:publishTest
```

Метаданные публикации собираются для каждого узла в `gradle/node-common.gradle`;
специфичные для загрузчика связи берутся из его секции TOML. CI-воркфлоу не зависят от узлов
и читают матрицу во время выполнения.
