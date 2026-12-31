# Как адаптировать шаблон под свой мод

Гайд для тех, кто впервые видит этот шаблон и хочет сделать на его основе собственный мод.
Он не описывает инфраструктуру версий и загрузчиков (для этого есть
[`infrastructure-guide.md`](infrastructure-guide.md)) — здесь только то, что нужно поменять
и куда класть свой код.

## 1. Как устроен шаблон за минуту

Шаблон (сейчас в нём демо-мод **Deepslate**) поддерживает несколько версий Minecraft и
загрузчиков из одного дерева исходников:

| Слой | Где лежит | Что сюда кладут |
|---|---|---|
| Общий код | `src/main/java` | Игровая логика, не зависящая от загрузчика и клиента |
| Общие ресурсы | `src/main/resources` | Ассеты, языковые файлы, иконка |
| Общий клиент | `src/client/java` | Клиентские фичи (рендер, экраны, клавиши) |
| Адаптеры загрузчиков | `src/loader/fabric`, `src/loader/neoforge` | Точки входа, метаданные, миксин-конфиги, реализации `Platform` |
| Конфигурация сборки | `stonecutter.properties.toml`, `settings.gradle` | ID мода, версии зависимостей, матрица версий |

Важно понимать три вещи:

1. **Один мод — несколько узлов.** Узел (`26.4.1-fabric`, `26.4.1-neoforge`) — это пара
   «Minecraft × загрузчик». Исходники общие, а специфика загрузчика лежит в его каталоге.
2. **В `src/main` и `src/client` нельзя импортировать API загрузчиков**
   (`net.fabricmc.*`, `net.neoforged.*`, `net.minecraftforge.*`), а `src/main` не может
   ссылаться на `net.n1zy.client.*`. Это проверяет `./gradlew validateMatrix`.
3. **Значения метаданных и версий не хардкодятся в build-скриптах**, а лежат в
   `stonecutter.properties.toml` и подставляются в ресурсы как `${имя}`
   (например, `${mod_id}`, `${version}`, `${java_version}`).

## 2. Шаг 1. Выберите идентификаторы

Придумайте:

- **mod id** — короткое имя в нижнем регистре: латиница, цифры, `_` и `-`
  (например, `mycoolmod`). Оно попадёт в имя файла мода, неймспейс ассетов
  (`assets/<modid>/...`), ID в Modrinth/CurseForge и имя конфига.
- **Java-пакет** (group) — reverse-domain, например `com.example.mycoolmod`.
  В шаблоне это `net.n1zy`.
- **название мода** — отображаемое имя, например `My Cool Mod`.

Менять `mod.id` после публикации не стоит: у игроков сломаются сохранения со ссылками на
неймспейс и старые конфиги.

## 3. Шаг 2. Переименуйте метаданные в `stonecutter.properties.toml`

Верхний блок файла — метаданные мода. Замените значения:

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

Ниже — блок публикации. Пока вы не публикуете мод, можно оставить заглушки, но перед
реальным релизом замените их на свои ID проектов Modrinth/CurseForge:

```toml
mod.modrinth_id = "mycoolmod"
mod.curseforge_id = "0000000"
mod.version_type = "release" # release, beta или alpha
```

Не трогайте секции `[fabric]`, `[neoforge]` и `[<loader>."<версия>"]`, если вы не меняете
зависимости. О том, как их добавлять, см. раздел 5 в
[`infrastructure-guide.md`](infrastructure-guide.md).

## 4. Шаг 3. Переименуйте пакет и классы Java

В шаблоне пакет — `net.n1zy`. Чтобы перейти на свой (например, `com.example.mycoolmod`):

1. Переименуйте каталоги:
   - `src/main/java/net/n1zy` → `src/main/java/com/example/mycoolmod`
   - `src/client/java/net/n1zy/client` → `src/client/java/com/example/mycoolmod/client`
   - `src/loader/fabric/java/net/n1zy` → `src/loader/fabric/java/com/example/mycoolmod`
   - `src/loader/neoforge/java/net/n1zy` → `src/loader/neoforge/java/com/example/mycoolmod`
2. В `.java`-файлах замените объявления `package` и все `import` с `net.n1zy` на новый пакет.
3. Переименуйте класс `Deepslate` (и `DeepslateLogger`, `DeepslateConfig`,
   `DeepslateConfigScreen`, `DeepslateFabric`, `DeepslateNeoForge` и т. д.) на своё имя —
   необязательно, но иначе в проекте останется чужое название. Если переименовываете,
   обновите все ссылки на класс и его файл.
4. В `src/main/java/.../Deepslate.java` (главный класс мода) замените `MOD_ID`:

   ```java
   public static final String MOD_ID = "mycoolmod";
   ```

   Он должен **совпадать** с `mod.id` в `stonecutter.properties.toml`. Через `MOD_ID`
   работают `Deepslate.id("path")`, логгер и метаданные загрузчиков, поэтому менять ID
   в других местах не нужно.
5. В `settings.gradle` поправьте:
   - правило проверки импортов `def clientImport = ~/^\s*import\s+(?:static\s+)?net\.n1zy\.client\./`
     — замените `net.n1zy` на свой пакет (иначе `validateMatrix` будет проверять не тот
     пакет);
   - `rootProject.name = 'mycoolmod'` в конце файла.
6. Необязательно: в `settings.gradle` в `generateIdeFiles` имена `"Deepslate ${node} ..."`
   можно заменить на своё название мода.

**Не забудьте про пути в ресурсах и build-скриптах**, которые указывают на пакет/имя:

- `src/loader/fabric/resources/fabric.mod.json` — имена классов в `entrypoints`
  (`com.example.mycoolmod.fabric.MyModFabric` и т. д.);
- `src/loader/*/resources/*mixins*.json` — поле `"package"` должно указывать на пакеты
  `...mixin` и `...client.mixin`, где лежат ваши классы миксинов;
- `build-fabric.gradle` — `fabricModJsonPath` и `accessWidenerPath` указывают на файлы
  в `src/loader/fabric/resources`; если вы не переименовывали каталоги/resources,
  пути остаются рабочими.

## 5. Шаг 4. Переименуйте ресурсы и файлы

Помимо Java-кода, «deepslate» встречается в путях и именах файлов:

| Что | Где | На что заменить |
|---|---|---|
| Каталог ассетов | `src/main/resources/assets/deepslate/` | `assets/<modid>/` |
| Языковые ключи | `assets/<modid>/lang/*.json` (`deepslate.config.*`) | ключи со своим префиксом, например `mycoolmod.config.*` (и обновите `Component.translatable(...)` в коде) |
| Иконка | `mod.icon = "assets/deepslate/icon.png"` в TOML | свой путь, например `assets/mycoolmod/icon.png` (сам файл замените на свою иконку) |
| Access widener | `src/loader/fabric/resources/deepslate.accesswidener` | можно оставить или переименовать; при переименовании поправьте `accessWidenerPath` в `build-fabric.gradle` и поле `"accessWidener"` в `fabric.mod.json` |
| Конфиги миксинов | `src/loader/{fabric,neoforge}/resources/deepslate.mixins.json`, `deepslate.client.mixins.json` | при переименовании обновите ссылки в `fabric.mod.json` (`"mixins"`) и `META-INF/neoforge.mods.toml` (`[[mixins]] config=...`) |
| Конфиг мода | создаётся как `config/deepslate.json5` из `Deepslate.MOD_ID` | переименуется автоматически вместе с `MOD_ID` |

Если вы переименовываете каталог `src/loader/<loader>/resources`, не забудьте про
`build-fabric.gradle`: `fabricModJsonPath` и `accessWidenerPath` заданы явными путями.
`build-neoforge.gradle` читает `src/loader/neoforge/resources/META-INF/accesstransformer.cfg`
по явному пути.

После всех переименований проверьте, что не осталось старых имён:

```bash
rg -i "deepslate|n1zy" --glob '!build/**' --glob '!versions/**'
```

(или `git grep -i "deepslate"`, если `rg` не установлен). Остатки в `README.md`,
`CHANGELOG.md`, `LICENSE`, `.github/ISSUE_TEMPLATE/*` и в комментариях поправьте под
себя. Исключения, которые **не обязательно** трогать: имена системных свойств
`deepslate.dev.*` в `gradle/node-common.gradle` (это внутренняя деталь шаблона) и
история в `CHANGELOG.md`.

## 6. Шаг 5. Проверьте, что всё собирается и запускается

```bash
./gradlew validateMatrix                    # проверит TOML, активный узел и границы исходников
./gradlew :26.4.1-fabric:build              # сборка под Fabric
./gradlew :26.4.1-neoforge:build            # сборка под NeoForge
./gradlew :26.4.1-fabric:runClient          # запуск клиента Fabric
./gradlew :26.4.1-neoforge:runClient        # запуск клиента NeoForge
```

Если активный узел не тот, что нужно для IDE, переключите его:

```bash
./gradlew stonecutterSwitchTo26.4.1-fabric
```

Готовые jar лежат в `versions/<node>/build/libs/` и называются
`<modid>-<version>+<mc>-<loader>.jar`. Собрать и скопировать их в корневой `build/libs/`
можно командой `./gradlew buildAndCollect+All`.

## 7. Куда добавлять свой код

| Что вы добавляете | Куда |
|---|---|
| Общая игровая логика (блоки, предметы, механики, команды) | `src/main/java` в своём пакете |
| Общие ресурсы (модели, текстуры, рецепты, локализация) | `src/main/resources` |
| Клиентский код (экраны, HUD, рендер, клавиши) | `src/client/java` |
| Миксин на общий класс | `src/main/java/.../mixin` + добавить класс в `*mixins.json` (конфиг есть у каждого загрузчика!) |
| Клиентский миксин | `src/client/java/.../client/mixin` + добавить в `*.client.mixins.json` у каждого загрузчика |
| Код с API загрузчика (события Fabric, `@Mod` NeoForge, регистрация в его API) | `src/loader/fabric/java` или `src/loader/neoforge/java` |
| Метаданные/конфиги загрузчика | `src/loader/<loader>/resources` |

Если общему коду нужна возможность загрузчика (путь к конфигам, проверка наличия другого
мода, версия мода и т. п.), добавьте метод в `src/main/java/.../platform/Platform.java`
и реализуйте его в `FabricPlatform` и `NeoForgePlatform`. Компилятор сразу покажет, если
какой-то адаптер забыт. Оборачивать реализацию в `Deepslate.platform()` можно из любого
общего кода.

Общие точки входа:

- `CommonEntrypoint.init()` — общая серверная/инициализация (вызывается из точек входа
  Fabric и NeoForge после установки `Platform`);
- `ClientEntrypoint.init()` — общая клиентская инициализация.

Добавляйте свою инициализацию именно туда, а не в точки входа загрузчиков.

### Миксины

Классы миксинов общие, а конфиги миксинов — у каждого загрузчика свои:

- общий: `src/main/java/<пакет>/mixin/` + `deepslate.mixins.json` в
  `src/loader/fabric/resources` и `src/loader/neoforge/resources`;
- клиентский: `src/client/java/<пакет>/client/mixin/` + `deepslate.client.mixins.json`
  в обоих каталогах ресурсов.

При добавлении миксина пропишите его имя в массиве `mixins` (или `client`) **в обоих**
файлах конфигов, иначе на одном из загрузчиков он не применится. В конфигах доступны
плейсхолдеры вроде `${java_version}`.

## 8. Чего в шаблоне можно не оставлять

Шаблон содержит демо-функциональность — её можно удалить, если она не нужна вашему моду:

- **Конфиг на YACL и экран настроек:** `DeepslateConfig`, `DeepslateConfigScreen`,
  `ModMenuIntegration`, вызовы `DeepslateConfig` в `CommonEntrypoint`/`DeepslateLogger`.
  Тогда уберите зависимость YACL из `build-fabric.gradle`, `build-neoforge.gradle` и
  `stonecutter.properties.toml`, а также `requires`/`optional` и упоминания YACL/Mod Menu
  в `fabric.mod.json` и `neoforge.mods.toml`. Если YACL вам не нужен — не забудьте и про
  `ModMenuIntegration` в `entrypoints` `fabric.mod.json`.
- **Datagen Fabric:** `DeepslateFabricDataGenerator`, entrypoint `fabric-datagen` в
  `fabric.mod.json` и блок `fabricApi { configureDataGeneration { ... } }` в
  `build-fabric.gradle` (если не планируете генерировать данные).
- **Примеры миксинов:** `ExampleMixin`, `ExampleClientMixin` и их записи в
  `*mixins.json` — новые миксины добавляйте на их место.

Удаляя что-либо из шаблона, всегда запускайте `./gradlew validateMatrix build`.

## 9. Публикация

- Версия мода — `mod.version` в `stonecutter.properties.toml`; итоговая версия узла имеет
  вид `<mod.version>+<mc>-<loader>`.
- Текст изменений берётся из `CHANGELOG.md`.
- ID проектов — `mod.modrinth_id` и `mod.curseforge_id`; тип релиза — `mod.version_type`.
- Зависимости для публикации задаются в секциях `[fabric]` и `[neoforge]`
  (`requires`, `optional`, `incompatible`, `embedded`).
- Перед реальной публикацией замените заглушку `mod.curseforge_id = "0000000"` на свой ID.
- Сухой прогон: `./gradlew publishTest`. Реальная публикация требует переменных окружения
  `MODRINTH_API_KEY` и `CURSEFORGE_API_KEY` (или одноимённых GitHub Actions secrets).

## 10. Чек-лист первого мода

- [ ] `mod.id`, `group`, `mod.*` в `stonecutter.properties.toml` заменены.
- [ ] Пакеты и каталоги `net.n1zy` переименованы; `MOD_ID` совпадает с `mod.id`.
- [ ] В `settings.gradle` обновлены `clientImport` и `rootProject.name`.
- [ ] Имена entrypoints в `fabric.mod.json`, пакеты в миксин-конфигах обновлены.
- [ ] Каталог `assets/<modid>/`, языковые ключи и иконка заменены.
- [ ] `./gradlew validateMatrix` проходит без ошибок.
- [ ] `./gradlew build` собирает все узлы, клиент запускается на Fabric и NeoForge.
- [ ] `README.md`, `CHANGELOG.md`, `LICENSE` и шаблоны issue заменены на свои.
