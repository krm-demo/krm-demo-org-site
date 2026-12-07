# th-tool без Java: нативные бинарники и цепочка релизов core-utils

*[th-tool](https://github.com/krm-demo/core-utils/tree/main/th-tool){: .cmd} рендерит шаблоны [Thymeleaf](https://www.thymeleaf.org/){: .tech} из командной строки. Это программа на Java, а программа на Java полсекунды тратит только на запуск. Нативный бинарник, собранный [GraalVM](https://www.graalvm.org/){: .tech}, отвечает за 41 мс и вообще не требует Java. Здесь о том, как такие бинарники сами получаются из каждого релиза и попадают в `brew`, `scoop`, `apt` и `dnf`, и что делают вокруг них GitHub-воркфлоу [core-utils](https://github.com/krm-demo/core-utils).*

**Коротко.** Публичный релиз core-utils выкладывает th-tool на [Maven Central](https://central.sonatype.com/){: .tech}. Отдельный репозиторий, [th-tool-native](https://github.com/krm-demo/th-tool-native), берёт джарники оттуда, собирает бинарник для пяти систем, проверяет его всеми примерами справки и выпускает релиз. Ещё три репозитория (Homebrew, Scoop, apt/dnf) забирают этот релиз и публикуют. Каждый этап сразу запускает GitHub App, и вдобавок каждый сам ищет новую работу раз в 30 минут. От релиза до `brew install` проходит около 45 минут, и никто ничего не трогает руками.

## 1. Зачем нативный

`th-tool eval '1 + 2'` на Mac с процессором M-серии (замеры 5 декабря 2026):

| Как запущен th-tool | Время |
|---|---|
| на JVM (JDK 25), как его запускает [JBang](https://www.jbang.dev/){: .cmd} | ~570 мс |
| GraalVM 25 как обычная JVM | ~590 мс |
| JDK 25 с [AOT-кэшем](https://openjdk.org/jeps/483){: .tech} | ~290 мс |
| **нативный бинарник** | **~41 мс** |
| для сравнения: нативный «hello world» | 10 мс |
| для сравнения: `/bin/echo` | 7 мс |

![Шесть горизонтальных полос: две длинные, около 570 и 590, одна 290, короткая 41 и две совсем короткие, 10 и 7](figures/th-tool-native-startup.svg)

*Рис. 1.* Запуск и ответ `th-tool eval '1 + 2'` в миллисекундах, сверху вниз: JVM из JDK 25, GraalVM как JVM, JDK 25 с AOT-кэшем, нативный бинарник; затем для масштаба нативный «hello world» и `/bin/echo`.

GraalVM в роли JVM быстрее не становится: выигрыш даёт заблаговременная компиляция в [native-image](https://www.graalvm.org/latest/reference-manual/native-image/){: .cmd}, а не сама GraalVM. AOT-кэш JDK 25 вдвое ускоряет запуск и сохраняет JVM, но ему нужен тренировочный прогон и установленный JDK. Нативный бинарник весит 46 МБ и собирается примерно за 50 секунд.

Оставшиеся 41 мс уходят в основном на жадный запуск: для `1 + 2` th-tool загружает 3363 класса, из них 591 из [Jackson](https://github.com/FasterXML/jackson){: .tech}, 529 из [logback](https://logback.qos.ch/){: .tech} и 256 из [flexmark](https://github.com/vsch/flexmark-java){: .tech}, хотя этому выражению не нужен ни один из них.

## 2. От релиза до brew, scoop, apt и dnf

![Прямоугольники 1 и 2 ведут к большому прямоугольнику 3 с пятью строками внутри; из 3 стрелки расходятся к 4, 5 и 6, а из них к 7, 8 и 9. Изогнутые стрелки идут из 1 в 3 и из 3 в 4; на 3, 4, 5 и 6 нарисованы маленькие часы](figures/th-tool-native-chain.svg)

*Рис. 2.* Цепочка репозиториев. **1** core-utils (его воркфлоу `release-public`), **2** Maven Central, **3** th-tool-native с пятью сборками, **4** [homebrew-native](https://github.com/krm-demo/homebrew-native), **5** [scoop-native](https://github.com/krm-demo/scoop-native), **6** [linux-native](https://github.com/krm-demo/linux-native); **7–9** у пользователя `brew`, `scoop`, `apt`/`dnf`. Прямые стрелки: что переезжает (джарники, бинарники, пакеты). Изогнутые: GitHub App `krm-demo-release-bot` сразу запускает следующий этап (одна стрелка за все три канала). Часы: каждый этап ещё и сам ищет новую работу раз в 30 минут.

1. **`release-public`** в core-utils выкладывает th-tool на Maven Central и в конце запускает `poll.yml` в th-tool-native с новой версией.
2. **`poll.yml`** до 30 минут ждёт, пока Maven Central действительно начнёт отдавать джарник (метаданные появляются на несколько минут раньше файлов), и вызывает `build.yml`. Раз в 30 минут он и сам читает `maven-metadata.xml` th-tool и собирает новейшую версию, у которой ещё нет релиза.
3. **`build.yml`** собирает на пяти системах, проверяет каждый бинарник и создаёт GitHub-релиз с архивами, их контрольными суммами и `install.sh` (раздел 4).
4. Его последний шаг запускает три канала. Каждый проверяет установку и публикует: формулу в Homebrew-тапе, манифест в Scoop-бакете, подписанные репозитории apt и dnf на GitHub Pages. Потом каждый канал создаёт свой релиз `th-tool-<версия>`, так что **Watch → Custom → Releases** на этих репозиториях даёт письмо на каждом шаге.

Запуски идут через GitHub App **krm-demo-release-bot** с единственным правом «Actions: write» на этих четырёх репозиториях. Воркфлоу получает от него токен, который живёт час: нет личного токена, который мог бы истечь или утечь. Расписания остаются страховкой, потому что GitHub не обещает запускать их вовремя. Сбой App стоит задержки, а не релиза.

Всё ли синхронно? `scripts/sync-status.sh` в th-tool-native печатает новейшую версию на Maven Central рядом с тем, что отдают th-tool-native, Homebrew, Scoop, apt и dnf. `sync.yml` запускает его каждый час и падает (то есть присылает письмо), если какой-то канал отстаёт через три часа после появления джарника на Maven Central.

**Установка**, как написано в README каналов:

| Система | Установка |
|---|---|
| macOS, Linux с [Homebrew](https://brew.sh/){: .cmd} | `brew install krm-demo/native/th-tool` |
| Windows со [Scoop](https://scoop.sh/){: .cmd} | `scoop bucket add krm-demo-native https://github.com/krm-demo/scoop-native`, затем `scoop install krm-demo-native/th-tool` |
| любой Linux или macOS | скрипт `install.sh`, ниже |
| на JVM, где угодно | `jbang th-tool@krm-demo/core-utils` |

Любой Linux или macOS: `install.sh` кладёт `th-tool` в `~/.local/bin` и сверяет SHA-256 скачанного:

```sh
curl -fsSL https://raw.githubusercontent.com/krm-demo/th-tool-native/main/install.sh | sh
```

Ubuntu 22.04+ и Debian 12+ ([apt](https://wiki.debian.org/Apt){: .cmd}, amd64 и arm64):

```sh
sudo install -d -m 0755 /etc/apt/keyrings
curl -fsSL https://krm-demo.github.io/linux-native/key.gpg | sudo gpg --dearmor -o /etc/apt/keyrings/krm-demo-native.gpg
sudo curl -fsSL -o /etc/apt/sources.list.d/krm-demo-native.list https://krm-demo.github.io/linux-native/krm-demo-native.list
sudo apt update && sudo apt install th-tool
```

RHEL 9, Rocky/Alma 9 и Amazon Linux 2023 ([dnf](https://github.com/rpm-software-management/dnf){: .cmd}, x86_64 и aarch64):

```sh
sudo curl -fsSL -o /etc/yum.repos.d/krm-demo-native.repo https://krm-demo.github.io/linux-native/krm-demo-native.repo
sudo dnf install th-tool     # или: sudo yum install th-tool
```

Файл `Release` для apt, `repomd.xml` для dnf и каждый `.rpm` подписаны тем же ключом, что и джарники krm-demo на Maven Central. Тесты linux-native ставят пакет через `yum` на Red Hat UBI 9 и через `dnf` на Amazon Linux 2023. Бинарникам для Linux нужна glibc 2.34 или новее. `th-tool --version` в последней строке называет джарники и прогон воркфлоу, который собрал бинарник.

## 3. Почему GraalVM нет в core-utils

Нативные бинарники живут вне core-utils по решению владельца ([core-utils#42](https://github.com/krm-demo/core-utils/issues/42)): **core-utils собирает, тестирует и публикует на Maven Central, и на этом всё; ничто в нём не вызывает другие репозитории.**

- Бинарник собирается из того, что действительно получают пользователи: из джарников, которые отдаёт Maven Central, со сверкой SHA-256, а не из каталога сборки, так и не покинувшего раннер.
- Неудачная нативная сборка не задевает релиз библиотеки. Она краснеет в th-tool-native и там же пересобирается.
- Каждый этап опрашивает предыдущий, поэтому каждый репозиторий работает сам по себе. App только ускоряет цепочку.
- core-utils не нужны ни GraalVM, ни компилятор C, ни метаданные native-image. От нативного мира там осталась одна правка для `java.home` и строка «native binary» в `--version`.

## 4. Как собирается и проверяется бинарник

`build.yml` в th-tool-native собирает GraalVM Community 25 на пяти раннерах [GitHub Actions](https://github.com/features/actions){: .tech}:

| Цель | Раннер | Примечания |
|---|---|---|
| `linux-x64`, `linux-arm64` | `ubuntu-latest`, `ubuntu-24.04-arm` | внутри [Red Hat UBI 9](https://catalog.redhat.com/software/base-images){: .tech}, ради glibc 2.34+ |
| `macos-arm64`, `macos-x64` | `macos-latest`, `macos-15-intel` | |
| `windows-x64` | `windows-2022` | `th-tool.exe` в `.zip` |

- **Только джарники с Maven Central.** У [Gradle](https://gradle.org/){: .cmd}-сборки th-tool-native одна зависимость, `io.github.krm-demo:th-tool:<версия>`. Задание релиза проверяет, что `th-tool-<версия>.jar` имеет одинаковый SHA-256 на Maven Central и во всех пяти сборках.
- **Рефлексия.** Нативный бинарник может достать рефлексией только то, что было зарегистрировано при сборке, а шаблоны делают это постоянно: [OGNL](https://github.com/orphan-oss/ognl){: .tech} находит методы их значений рефлексией. `ThToolFeature` регистрирует все классы `org.krmdemo` и публичные классы `java.lang`, `java.util`, `java.time`, `java.nio.file` и ещё нескольких пакетов. То, до чего дотягиваются библиотеки (Thymeleaf, Jackson, logback, flexmark, picocli), записал трассирующий агент GraalVM, пока th-tool прогонял все примеры своей справки. Всё это лежит в `src/main/resources/META-INF/native-image` репозитория th-tool-native.
- **`NativeMain`** запускает th-tool с `java.home`, равным `(native)`: у нативного бинарника нет каталога JDK (раздел 5).
- **`-march=compatibility`**: бинарник работает на любом процессоре своей архитектуры, а не только на таких, как у раннера.
- **Проверка.** Тесты th-tool из тега core-utils той же версии прогоняют все примеры справки, только вместо JVM — нативным бинарником. Лишь после этого собираются архивы.

## 5. Что ломалось по дороге

- **Пустая конфигурация.** Трассирующий агент пишет по каталогу метаданных на каждый запуск th-tool. `native-image-configure generate` должен был их объединить, но выдал пустую конфигурацию. Сработала передача каталогов агента в native-image как есть (`-H:ConfigurationFileDirectories`). Сейчас `scripts/merge-metadata.py` сливает прогоны в один отсортированный `reachability-metadata.json`, так что дифф показывает только изменения.
- **`cu.rt` бросал NullPointerException** в нативном бинарнике. `java.home` там не задан, а сведения о среде выполнения в core-utils читали его без проверки. core-utils 21.36 сам показывает `(native)`, а `NativeMain` выставляет то же значение, чтобы бинарники старых релизов вели себя так же.
- **Windows.** GraalVM называет новые версии Windows по старой таблице, а примеры старых релизов сравнивают `os.name` с тем, что видит JVM, буква в букву. Отсюда раннер `windows-2022`.
- **Переменные репозитория читаются при старте прогона.** App включается переменной `RELEASE_BOT_APP_ID`. Прогон, начавшийся до того, как её задали, так и прошёл без App, и следующий этап ждал своего расписания.
- **Расписание нового репозитория** впервые сработало примерно через пять часов после его создания. GitHub не обещает запусков по расписанию и выключает их после 60 дней без активности в публичном репозитории. Поэтому этапы запускают друг друга сами, а расписание — только страховка.

## 6. Воркфлоу core-utils и его GitHub Pages

![Семь пронумерованных прямоугольников слева, перед 1, 3, 4 и 5 закрашенные точки, перед 6 и 7 пустые; стрелки ведут к прямоугольникам от a до g справа, изогнутая — из 7 в g](figures/core-utils-workflows.svg)

*Рис. 3.* Воркфлоу core-utils (слева) и то, что они создают (справа). Закрашенная точка: каждый push в `main` (и каждый pull request); пустая: запуск вручную. **1** `build`, **2** `dependabot-merge`, **3** `os-matrix` (с `os-test` и `os-matrix-macos`), **4** `main-pages`, **5** `pages`, **6** `release-internal`, **7** `release-public`. На GitHub Pages: **a** `/os-matrix/`, **b** `/main/`, **c** каталог релизов, **d** `/<версия>/` и `/latest/`. В других местах: **e** GitHub pre-release, **f** Maven Central, **g** th-tool-native (рис. 2). Пунктир: 6 вызывает 5, а 7 берёт бандл из e.

| Воркфлоу | Когда | Что делает |
|---|---|---|
| `build` | push, pull request | компилирует, гоняет все тесты, JavaDoc и покрытие |
| `dependabot-merge` | после `build` | сливает pull request от [Dependabot](https://docs.github.com/en/code-security/dependabot){: .tech}, когда `build` зелёный, причём ровно тот коммит, что проверен |
| `os-matrix` | push, pull request | core-utils и th-tool на Ubuntu, Red Hat UBI 9, macOS и Windows; джарники в том виде, в каком их получают пользователи, через JBang; все примеры справки в bash и zsh (и в cmd.exe на Windows) |
| `os-matrix-macos` | вместе с `os-matrix` | часть для macOS в отдельном воркфлоу: если раннер macOS не стартовал за 10 минут, сторож отменяет его, а `os-matrix` остаётся зелёным с предупреждением |
| `main-pages` | push в `main` | отчёты о тестах, покрытие и JavaDoc последней сборки и бейджи README |
| `pages` | push в `main`, вызов из `release-internal` | каталог релизов; документация нового релиза |
| `release-internal` | вручную | один раз собирает и тестирует, подписывает и публикует следующую внутреннюю версию: GitHub Packages, GitHub pre-release с подписанным бандлом для Maven Central, документацию |
| `release-public` | вручную, с подтверждением | выкладывает бандл внутреннего релиза на Maven Central без повторной сборки, проверяет его через JBang, запускает th-tool-native |

Как устроена сама работа (задачи как GitHub issues, несколько сессий одновременно, решает CI, а выпускает владелец), описано в [How core-utils is built](https://github.com/krm-demo/core-utils/blob/main/docs/how-it-is-built.md).

Что показывают [GitHub Pages core-utils](https://krm-demo.github.io/core-utils/):

- [`/`](https://krm-demo.github.io/core-utils/): каталог релизов, отрендеренный самим th-tool;
- [`/latest/`](https://krm-demo.github.io/core-utils/latest/): документация новейшего релиза; `/<версия>/`: JavaDoc, отчёт о тестах и покрытие каждого релиза;
- [`/main/`](https://krm-demo.github.io/core-utils/main/): то же для последнего коммита `main`, бейджи, тестовый сайт, отрендеренный th-tool этого коммита, и галерея графиков и формул;
- [`/os-matrix/`](https://krm-demo.github.io/core-utils/os-matrix/): что видит th-tool на каждой из четырёх систем (окружение, системные свойства, сведения о сборке и среде выполнения).

## 7. Что можно сделать дальше

- **Ленивый запуск.** 41 мс против 10 мс нативного «hello world» — это почти целиком жадный запуск: Jackson, logback и flexmark загружаются для выражения, которому не нужен ни один из них. Если загружать их при первом обращении, бинарник приблизится к нижней границе.
- **Другие утилиты тем же путём.** Тап, бакет и репозитории apt/dnf названы `native`, а не `th-tool`: другая утилита core-utils может пройти тот же путь со своим репозиторием-сборщиком.

## Литература

1. [krm-demo/th-tool-native](https://github.com/krm-demo/th-tool-native): сборщик, его README и [релизы](https://github.com/krm-demo/th-tool-native/releases).
2. [krm-demo/homebrew-native](https://github.com/krm-demo/homebrew-native), [krm-demo/scoop-native](https://github.com/krm-demo/scoop-native), [krm-demo/linux-native](https://github.com/krm-demo/linux-native): каналы.
3. [core-utils#42](https://github.com/krm-demo/core-utils/issues/42): GraalVM нет в core-utils; [core-utils#48](https://github.com/krm-demo/core-utils/issues/48): krm-demo-release-bot.
4. [How core-utils is built](https://github.com/krm-demo/core-utils/blob/main/docs/how-it-is-built.md), [GitHub Pages core-utils](https://krm-demo.github.io/core-utils/) и [th-tool everywhere](https://github.com/krm-demo/core-utils/blob/main/docs/th-tool-everywhere.md).
5. [GraalVM Native Image](https://www.graalvm.org/latest/reference-manual/native-image/), [метаданные достижимости](https://www.graalvm.org/latest/reference-manual/native-image/metadata/) и [трассирующий агент](https://www.graalvm.org/latest/reference-manual/native-image/metadata/AutomaticMetadataCollection/).
6. [JEP 483: Ahead-of-Time Class Loading & Linking](https://openjdk.org/jeps/483).
7. [GitHub Apps: аутентификация в воркфлоу](https://docs.github.com/en/apps/creating-github-apps/authenticating-with-a-github-app/making-authenticated-api-requests-with-a-github-app-in-a-github-actions-workflow).
