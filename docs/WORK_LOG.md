# Rowerowy Mistrz — Журнал разработки и точка возврата
### 28.12.2026 • после #174

Изменения с 3d7ba1a. Внутри 20 этапов размещены 130 материалов. Карта показывает главы и этапы. Для V1 добавлены необязательные закладки. Награды и старая история сохранены в прежней модели. Новые изображения главной, полицейского, велосипедиста, сигналов, разметки и рамы CITY. [CI №175](https://github.com/giksgiksik-debug/Rowerowy-mistrz-/actions/runs/52277012020) прошёл testDebugUnitTest, включая вход с главной и восстановление Activity. Кадры Robolectric не подтверждают поведение на физическом телефоне. [Аудит](RELEASE_AUDIT.md) и [план](RELEASE_PLAN.md). Подпись и монетизация без изменений.

### Регулировщик и пробный тест

База 8173901 (#168), ветка feature/audit-and-completion. Урок в Znaki drogowe, семь дополнительных сцен Za kierownicą, отдельные задания пробного теста. Старые идентификаторы сохранены. Медаль за исходные 10 перекрёстков остаётся у прошедших их учеников. Выбор из 10, 20 и 30 вопросов, разбор после последнего ответа. Учебная викторина не менялась.

OfficerTest проверяет выборку, соответствие вариантов, подсчёт и решения сцен. OfficerFramesTest проходит урок, сцены и пробные тесты через MainActivity. Кадры police-*.png входят в rider-frames.

### Главное меню

База 69996f7 (#166), ветка feature/audit-and-completion. Курс и четыре иллюстрированные плитки открывают прежние разделы. Рекомендации, ранг и коллекция наград доступны в Postępy i odznaki. Гараж показывает выбранную сборку. DashboardTest запускает MainActivity, проверяет навигацию и сохраняет home-*.png в rider-frames. Формат сохранений и настройки подписи не менялись.

### Garaż rowerowy

База d84557b (#160), ветка feature/audit-and-completion. Отдельный вход с главной, возврат из курса в гараж. Из звёзд 20 этапов и 6 глав вычисляются 32 награды. Необязательная строка bike в progress_v1 хранит выбранные детали. Сброс очищает и сборку. Для переноса данных при установке поверх предыдущей версии Android требует совместимую подпись APK.

После первых пяти этапов «Złóż sam» позволяет собрать выбранный комплект вручную, начиная с рамы. Незавершённое упражнение не заменяет сохранённый велосипед.

GarageTest проверяет выдачу наград, старые записи и комбинации. GarageFramesTest запускает MainActivity через Robolectric и сохраняет кадры в rider-frames. Сценарии Za kierownicą не менялись.

### Прямой вход в Za kierownicą

База 41132e6, ветка feature/audit-and-completion. Из Skrzyżowania открывается первая незавершённая миссия. Удалён отдельный список и экран упражнений с картой. Общие схемы используются курсом и пробным тестом. Проверки CI охватывают прямой вход, 10 миссий, возврат, восстановление прогресса и поворот экрана.

### 26 декабря 2026 — визуальная проверка Za kierownicą

Ветка `feature/audit-and-completion`. Кадры исходного рендера `5a0f740` получены через MainActivity в [CI №157](https://github.com/giksgiksik-debug/Rowerowy-mistrz-/actions/runs/51994010055). В [№158](https://github.com/giksgiksik-debug/Rowerowy-mistrz-/actions/runs/51995360243) проверена первая версия общей камеры и перспективной проекции транспорта, дорожных знаков и улицы. По кадрам исправлены обрезка высоких знаков в альбомном режиме, пересечение стойки с автомобилем и разрывы кромки дороги. Снимки в двух ориентациях выдаются отдельным артефактом `rider-frames`. На физическом устройстве требуется оценить плавность.

**Актуально на:** 26 декабря 2026 г.
**Рабочая ветка:** `feature/audit-and-completion` (пока не влита в `main`)
**Последний подтверждённый CI-запуск до расширения:** `success` для `e7a552e` ([Android CI №153](https://github.com/giksgiksik-debug/Rowerowy-mistrz-/actions/runs/51985568087)).

### 26 декабря 2026 — все перекрёстки

Для `50cf39e` прошёл [Android CI №154](https://github.com/giksgiksik-debug/Rowerowy-mistrz-/actions/runs/51990192572) с тестами входа в MainActivity, debug и R8. Следующая проверка охватывает поворот во время проезда на 320×568 dp. Внесены поправки к траектории выезда с кольца, T-6a и размещению шапки на низких экранах.

Ветка `feature/audit-and-completion`, база `e7a552e`. Добавлены все 10 ситуаций, полноэкранный вид с адаптивным размещением кнопок, сохранение этапа и позиции движения. Источники и сценарии перечислены в [RIDER.md](RIDER.md). Локально прошли 39 тестов JVM без Android-адаптера. Добавлены проверки входа из MainActivity в двух ориентациях для Android CI. После CI проверить на телефоне жесты, вырез экрана и плавность поворотов.

### 26 декабря 2026 — Za kierownicą

Локальные изменения на базе `f34807a` в `feature/audit-and-completion`. В «Skrzyżowania» добавлен вид от первого лица для двух равнозначных перекрёстков. Поворот камеры доступен свайпом и кнопками. Очерёдность берётся из каталога, прохождение отмечается после анимации по существующему ID задания. Карта сверху сохранена.

Прошли 39 JVM-тестов, включая 4 новых. Для локального запуска использована часть репозитория прогресса в памяти без Android-адаптера. Синтаксис изменённых Kotlin-файлов проверен отдельно. Следующий шаг — Android CI и проверка обоих маршрутов на устройстве, включая поворот экрана во время движения и TalkBack.

---

## 1. Хронология сделанного на ветке `feature/audit-and-completion`

1. **`e601056` — Базовая сборка модулей (Release Candidate 1.0.0, `versionCode = 2`)**
   - Расширен каталог знаков (`102` вертикальных знака, `7` элементов `S`/`P`, `5` уроков, `22` вопроса), добавлены модули `Skrzyżowania` (`8` сценариев) и `Test próbny`, локальное хранение прогресса `SharedPreferencesProgressRepository` (`LearningProgressCodec`), экран `AppInfoScreen` и ProGuard-правила для `AndroidSVG`.
   - Подтверждена установка и запуск debug APK на устройстве.

2. **`1e2ef0a` — Синхронизация документации, закон о шлемах 2026, очистка SVG, TalkBack и R8 CI**
   - **Правовая проверка шлема:** по официальному акту **Dz.U. 2025 poz. 1676** (`https://eli.gov.pl/eli/DU/2025/1676/ogl`, дата проверки `2026-12-06`) правило `pl.rule.helmet_safety_recommendation` в `RoadSignLearningCatalog.kt` обновлено с `SAFETY_RECOMMENDATION` на `LEGAL_REQUIREMENT` (Art. 33 ust. 1b i ust. 2 PoRD — обязательный шлем для велосипедистов до 16 лет и перевозимых детей до 7 лет с 3 июня 2026 г.). Добавлен вопрос `q.safety.helmet` (теперь `23` вопроса в модуле знаков и `31` в общем пуле теста).
   - **Очистка ассетов:** удалено `267` неиспользуемых SVG из `app/src/main/assets/road_signs/` (архивы сохранены в `assets/road-signs/archives/` и в истории Git). В APK попадают ровно `109` используемых SVG (`1.4M` вместо `2.9M`). Добавлен тест `noOrphanedSvgFilesRemainInAssets()`.
   - **Доступность (TalkBack) и касания:** скрыты декоративные символы и стрелки (`clearAndSetSemantics {}`), кнопка `ŹRÓDŁA` увеличена минимум до `48.dp × 48.dp`, добавлен хелпер `quizSignContentDescription()` (не раскрывает ответ в вопросах на узнавание знака).
   - **CI:** в `.github/workflows/android-ci.yml` добавлена проверка `gradle --no-daemon assembleRelease` для контроля R8/ProGuard.
   - **Документация:** актуализированы `docs/DEVELOPMENT_PLAN.md`, `docs/TECHNICAL_SPEC.md` и `README.md`.

3. **`b1da492` и `80abf06` — Детский редизайн, система мотивации и анимированные схемы**
   - **Палитра и карточки:** обновлены цвета в `RowerowyMistrzTheme.kt` (светлый фон `#F6FAFC`, изумрудный `#1D8A56`, солнечный `#FFC83D`, чёткие рамки `CardBorder` и скруглённые карточки).
   - **Мотивация (строго на реальном `LearningProgress`):** добавлен `LearningMotivation.kt` и тесты `LearningMotivationTest.kt`:
     - `5` рангов велосипедиста (*Start na ścieżce* → *Rowerowy Mistrz*) с подсчётом очков и шкалой прогресса;
     - `7` отрываемых наклеек-достижений (`AchievementBadgeSticker`);
     - умная карточка `NASTĘPNY KROK` (приоритет: повтор ошибок → следующая лекция → следующий сценарий → полный тест).
   - **Пошаговая анимация перекрёстков:** в `IntersectionDiagramSpec` добавлено поле `movementPhases` для всех 8 сценариев (проверяется в `IntersectionCatalogTest`).
   - *(В `80abf06` устранено дублирование `quizSignContentDescription` в `CommonUi.kt`; сборка `#47673554457` прошла успешно.)*

4. **`9f6060d` — 3D-иллюстрации и 2.5D изометрические перекрёстки**
   - Сгенерированы и добавлены в `app/src/main/res/drawable-nodpi/`:
     - `hero_cyclist_3d.jpg` — 3D-иллюстрация ребёнка в шлеме на велосипеде для баннера `WelcomeHeroCard` в `HomeScreen.kt`;
     - `module_signs_3d.jpg` — 3D-иконка дорожных знаков для карточки модуля `Znaki drogowe`.
   - Для модулей `Skrzyżowania`, `Test próbny`, наград и медалей в `AppIllustrations.kt` выполнена глянцевая 3D-стилизация на Compose `Canvas` с градиентами и тенями *(дополнительная генерация растровых картинок была остановлена из-за временной квоты модели генерации)*.
   - `IntersectionDiagram.kt` полностью переписан на **2.5D наклонную изометрическую диораму** (`IsoProjector`):
     - земляная основа с бордюрами, приподнятые тротуары, 3D-деревья, клумба на кольце, рельсы, стоп-линии и переходы (`P-10`, `P-11`);
     - 3D-столбики с миниатюрами реальных SVG-знаков (`RoadSignSvg`, включая составные `D-1 + T-6a` и `C-12 + A-7`) и графическим светофором (`S-1` / `S-2`);
     - 3D-модели велосипедиста, автомобиля, трамвая и пешехода с сортировкой глубины и плавной анимацией проезда по фазам после ответа (`↺ Powtórz ruch`).

5. **`1133a12` и `56f3843` — Журнал разработки и правила в `AGENTS.md`**
   - Создан `docs/WORK_LOG.md` и добавлена ссылка в `README.md`.
   - В `AGENTS.md` закреплено обязательное правило: перед началом любой задачи сверяться с `docs/WORK_LOG.md` и `README.md`, а по завершении работы обновлять `docs/WORK_LOG.md` и `README.md`.

6. **`2cb5432` — Подключение плагина скиллов `Superpowers` (`obra/superpowers` v7.0.2)**
   - В `.agents/plugins/superpowers/` установлены `plugin.json`, `LICENSE` (MIT), `README.md`, `assets/antigravity-logo.png` и `15` скиллов (`brainstorming`, `diagnosing-superpowers`, `dispatching-parallel-agents`, `executing-plans`, `finishing-a-development-branch`, `receiving-code-review`, `requesting-code-review`, `subagent-driven-development`, `systematic-debugging`, `test-driven-development`, `using-git-worktrees`, `using-superpowers`, `verification-before-completion`, `writing-plans`, `writing-skills`).

7. **`60c23cc` — Подключение набора скиллов `UI/UX Pro Max` (`nextlevelbuilder/ui-ux-pro-max-skill` v2.15.0)**
   - В `.agents/skills/` установлен основной скилл `ui-ux-pro-max` (`SKILL.md` для Antigravity, базы `data/` включая `stacks/jetpack-compose.csv`, скрипты поиска `scripts/search.py`, лицензия MIT) и `6` сопутствующих скиллов (`banner-design`, `brand`, `design`, `design-system`, `slides`, `ui-styling`).

8. **Интерактивные полноширинные карты перекрёстков (симулятор действий велосипедиста)**
   - В `IntersectionScenarios.kt` добавлена доменная модель прямых действий на карте (`InteractiveMapAction`, `InteractiveMapStep`, `InteractiveMapEngine`) и тесты в `IntersectionCatalogTest.kt`.
   - В `CommonUi.kt` (`RoadSignSvg` с `contentPadding` и прозрачным фоном) и `IntersectionDiagram.kt` (`InteractiveIntersectionMap`) изометрическая камера приближена (`scale * 0.50f`), убрана внешняя белая рамка и белые таблички под знаками — настоящие SVG-знаки стоят прямо на столбиках и показывают подсказку при нажатии.
   - В `IntersectionLearningScreen.kt` выбор текстовых вариантов A/B/C заменён на прямое взаимодействие с картой (нажатие на участника, линию `STOP` или велосипед/стрелку + дублирующие чипы действий для удобства и TalkBack); в `PracticeTestScreen.kt` поведение пробного теста сохранено без изменений.

9. **Точечные исправления после аудита (`2f2e90e`, CI `#51661518604` — `success`, APK проверен на устройстве)**
   - `PracticeTestScreen.kt`: сохранение `answersMap` и `sessionMissedIds` через `rememberSaveable` (`AnswersMapSaver`), детерминированный `Random(sessionSeed)` в `selectQuestions(...)`, пересчёт `summary` на экране `RESULT` после поворота экрана, фильтрация `missedQuestionIds` по актуальному пулу, учёт лимита `15` в `MISTAKES_REVIEW` и польское склонение `pluralPytania`.
   - `IntersectionDiagram.kt`: отключено повторное нажатие на хотспот `STOP ✓` после остановки; координаты интерактивных зон ограничены границами карты через `coerceIn(...)`.
   - `IntersectionLearningScreen.kt`: подпись `(+15 pkt)` показывается только при первом завершении сценария (`awardedPointsThisRun`).
   - `RoadSignGraphicLibrary.kt`: значение по умолчанию `reuseRightsVerified` изменено на `false` до индивидуальной проверки лицензий.
   - `RoadSignLearningScreen.kt`: дополнен `contentDescription` на миниатюре связанного знака (`Znak ${sign.code}: ${sign.namePl}`).
   - Артефакт `Rowerowy-Mistrz-debug-apk` (`12 989 772` Б, `app-debug.apk` `13 496 645` Б) скачан в `/storage/emulated/0/Download/Rowerowy-Mistrz-1.0.0-vc2-2f2e90e-debug.apk` и подтверждён запуском на устройстве.

10. **Полная переработка перекрёстков: 2D вид сверху + пошаговая игра «1., 2., 3.» (`602229a`, CI `#51665926273` — `success`, артефакт `Rowerowy-Mistrz-debug-apk`, `13 008 130` Б)**
    - `IntersectionScenarios.kt`: добавлен `TurnOrderGameEngine` (`STOP` при необходимости → поочерёдный выбор `1.`, `2.`, `3.`) и 2 новых сценария с 3 участниками (`intersection.equal_three_vehicles` и `intersection.priority_three_vehicles`), всего `10` сценариев (`33` вопроса в пуле `Test próbny`).
    - `IntersectionDiagram.kt`: 2.5D изометрическая диорама полностью заменена на чистый и читаемый 2D-вид сверху (как в учебнике): чёткие полосы, зебра, трамвайные рельсы, кольцо с направляющими стрелками, жёлтая лента главной дороги (`D-1` / `T-6a`), знаки и светофоры строго на углах вне дороги, различимые цвета каждого автомобиля/велосипедиста/трамвая/пешехода, мгновенная анимация проезда каждого выбранного участника и зелёные номера `1`, `2`, `3` на карте.
    - `IntersectionLearningScreen.kt`: пошаговый трекер (`STOP` → `1.` → `2.` → `3.`), кнопки участников с цветами 1:1 к карте, защита от случайных повторных нажатий, понятные подсказки при ошибке, повтор анимации и подробное правовое объяснение после финала.
    - `IntersectionCatalogTest.kt`: добавлен тест `turnOrderGameEngineHandlesThreeParticipantsAndStopPrerequisite()`.

11. **Единый пластилиновый 3D-стиль иллюстраций (`e2dc22a`, CI `#51668766255` — `success`, артефакт `Rowerowy-Mistrz-debug-apk`, `14 308 849` Б)**
    - Сгенерированы и добавлены в `app/src/main/res/drawable-nodpi/`:
      - `module_intersections_3d.jpg` (461 КБ) — 3D-мини-диорама перекрёстка со светофором, синим авто и мятным велосипедом;
      - `module_practice_test_3d.jpg` (425 КБ) — 3D-планшет теста с галочкой и жёлтым карандашом;
      - `celebration_trophy_3d.jpg` (440 КБ) — 3D-кубок победителя со звёздами.
    - `AppIllustrations.kt`: `ModuleVectorIcon` полностью переведён на единые 3D-рендеры (`module_signs_3d`, `module_intersections_3d`, `module_practice_test_3d`), добавлен `CelebrationTrophyIllustration`.
    - `HomeScreen.kt`, `RoadSignLearningScreen.kt`, `IntersectionLearningScreen.kt`, `PracticeTestScreen.kt`: кубок используется на карточке ранга и всех экранах результатов/завершения; карточки модулей увеличены до `72.dp` с аккуратной рамкой.

12. **Красочные награды и повышенная интерактивность перекрёстков (`ea2a82a`, CI `#51752770267` — `success`, артефакт `Rowerowy-Mistrz-debug-apk`, `14 350 721` Б)**
    - `AppIllustrations.kt`: каждая из 7 отрывных наград (`BadgeKind`) получила уникальную яркую палитру (изумруд, голубой, коралл, фиолетовый, бирюза, маджента, золото), глянцевый 3D-медальон с бликом, искры и собственную эмблему; добавлен `BadgeDetailDialog` при нажатии на любую отметку.
    - `HomeScreen.kt`: карточки наград стали кликабельными и открывают `BadgeDetailDialog`.
    - `IntersectionDiagram.kt`: добавлены мигающие поворотники на поворачивающих автомобилях, пульсирующие синие рамки неизученных знаков/светофоров, карточка подсказки со знаком SVG и советом `cyclistActionPl`, режим визуальной подсказки (`👁 Sprawdź prawą rękę` с зелёными/янтарными дугами и пульсацией главной дороги), шлейф и праздничный всплеск при правильном выборе, усиленная тряска при ошибке и повтор отдельного шага по нажатию на `1. ✓`/`2. ✓`/`3. ✓`.
    - `IntersectionLearningScreen.kt`: добавлены переключатель подсказки, бейдж `🔍 Dotknij znaku!` и кликабельные пилюли пройденных шагов в `OrderStepTracker`.

13. **Анимированный прогресс-бар в виде велодорожки (`5a94325`, CI `#51753875837` — `success`, артефакт `Rowerowy-Mistrz-debug-apk`, `14 361 295` Б)**
    - `CommonUi.kt`: добавлен общий компонент `BikeRouteProgressBar` — велодорожка с пунктирной разметкой, плавным градиентом (изумруд → мята → золото), контрольными точками, клетчатым финишным флагом на `100%` и велосипедным маркером, едущим вдоль шкалы (с золотым сиянием на финише и семантикой `ProgressBarRangeInfo`).
    - `HomeScreen.kt`: заменён `LinearProgressIndicator` в `RankAndProgressCard` на `BikeRouteProgressBar` и добавлена шкала из 5 этапов ранга (`Start na ścieżce` → `Rowerowy Mistrz`).
    - `RoadSignLearningScreen.kt`, `PracticeTestScreen.kt`: стандартные полосы прогресса в квизах заменены на `BikeRouteProgressBar`.

14. **Аудит лицензий SVG (Wikimedia Commons) и атрибуция в `AppInfoScreen` (`f85d377`)**
    - Создан `docs/ROAD_SIGN_LICENSES.csv` для всех `109` SVG (**`108/109` найдены на Wikimedia Commons**: `92` Public Domain, `1` CC0, `8` CC BY-SA 3.0, `7` CC BY-SA 2.5; `1` — `E-1c` — `CUSTOM_SCHEMATIC_PACK`).
    - Найдены точные совпадения по размеру байт для светофоров: `S-1` (`5042` Б, `File:Sygnalizator_S-1.svg`), `S-2` (`8313` Б, `File:Sygnalizator_S-2.svg`), `S-6` (`26037` Б, `File:Sygnalizator_S-6.svg`) — все **`Public domain`** (`--Szczepan`).
    - `E-1c` (`znak_e_1c.svg`, `1010` Б) — упрощённая схема из стартового пакета `znaki_ready.zip` (импорт `20dcd93`), отдельного `File:PL_road_sign_E-1c.svg` / `File:Znak_E-1c.svg` на Wikimedia Commons нет; перед коммерческим релизом желательно перерисовать чистым вектором без `<text>`.
    - В `AppInfoScreen.kt` добавлена карточка **«Źródła i licencje grafik znaków (SVG)»** с атрибуцией `CC BY-SA 2.5` (`odder`, `Patrol110`) и `CC BY-SA 3.0` (`Blackfish`, `Felix.leg` и соавторы Wikimedia Commons).

15. **Пилотный игровой режим «Trasa wyzwań» (4 коротких этапа, строго последовательная разблокировка, без звука)**
    - `GameCourse.kt`: доменная модель (`LearningStage`, `StageStep`, `StageRules`, `GameCourseCatalog`), 4 пробных этапа главы 1: треугольники `A`, переходы `D-6 / D-6a / D-6b / A-16`, приоритет `A-7 / B-20 / D-1 / D-2 / T-6a` и финальный мини-босс с 2 живыми перекрёстками (`intersection.priority_a7_vs_d1`, `intersection.stop_b20`). Следующий этап заблокирован до прохождения проверки предыдущего (`≥ 50%`, `1–3★`).
    - `LearningProgress.kt`, `LearningProgressRepository.kt`, `LearningMotivation.kt`: добавлено хранение `stageStars` с обратной совместимостью с `ROWEROWY_PROGRESS_V1`, сохранением лучшего результата (`recordStageResult`) и начислением `+5 pkt` за каждую звезду.
    - `GameCourseScreen.kt`: карта маршрута с пунктирной велодорожкой и замками, игровой движок этапов (`TheoryCard`, `ChoiceQuestion`, `TrueFalseQuestion`, `FindSignQuestion` с сеткой 2×2 SVG, встроенный `InteractiveIntersectionMap` с переиспользованием `OrderStepTracker`/`ParticipantOrderButton`), повтор ошибочных вопросов проверки, серия ответов (combo), экран результата с `1–3★`, тактильный отклик (`HapticFeedback`) **без аудиофайлов**.
    - `HomeScreen.kt`, `MainActivity.kt`: добавлена карточка запуска `GameCoursePromoCard` и маршрут `showGameCourse` (основные 3 модуля сохранены).
    - `GameCourseTest.kt`, `LearningProgressTest.kt`: юнит-тесты на целостность ссылок каталога, строгую блокировку, оценку звёзд, сериализацию и сохранение лучшего результата.

16. **Полный игровой курс «Trasa wyzwań» (6 глав, 20 этапов, 6 медалей, все 10 перекрёстков, без звука)**
    - `GameCourseChapters.kt` и `GameCourse.kt`: расширение с пилота (1 глава / 4 этапа) до полного курса:
      1. *Pierwsze metry* (4 этапа + `priority_a7_vs_d1`, `stop_b20`)
      2. *Drogi i szlaki rowerowe* (3 этапа: `C-13/C-13a/C-16`, `C-13+C-16` poziomy/pionowy, `R`)
      3. *Zakazy, nakazy i strefy* (3 этапа: `B`, `C`, `D-40/D-42/D-47/B-43`)
      4. *Kolej i tabliczki* (3 этапа: `A-9/G-1a/G-3/G-4`, `T-1/T-6a/T-22/T-27`, `bent_priority_t6a`)
      5. *Mistrz skrzyżowań* (4 этапа: `equal_right_hand`, `equal_free_right`, `equal_three_vehicles`, `priority_three_vehicles`, `roundabout_c12_a7`, `traffic_lights_s2`, `tram_and_left_turn`)
      6. *Karta rowerowa — finał* (3 этапа: возраст и тротуар, оснащение и шлем `Dz.U. 2025 poz. 1676`, выпускной финал на 6 вопросов)
    - `GameCourseScreen.kt`, `HomeScreen.kt`: цветные заголовки глав с `BikeRouteProgressBar`, полка **«Medale rozdziałów»** (6 медалей), уведомление о новом медали при завершении последнего этапа главы, строгая сквозная блокировка этапов 1→20.
    - `GameCourseTest.kt`: проверяет 6 глав, 20 этапов, уникальность ID, валидность всех SVG-знаков, **10/10 сценариев перекрёстков**, межглавную блокировку и медали глав.

17. **Навигация «Назад на шаг» (`← Wstecz` / `Dalej →`) внутри этапов (`a2b6477`)**
    - `GameCourseScreen.kt`: закреплена нижняя панель `← Wstecz` / `Dalej →`, добавлен `BackHandler` на возврат на шаг назад внутри этапа (включая экран перед проверкой `CheckpointIntroCard`), направленная анимация слайда (`forward`/`backward`) и сохранение ответов в `RecordedStepAnswer` без повторного начисления очков (`gradedIndices`).

18. **Редизайн перекрёстков — «Живой мультяшный мини-городок» (Вариант 1)**
    - `IntersectionDiagram.kt`: солнечный градиент газона с полосами стрижки, тёплые плиточные тротуары с тенью бордюра, красная польская велодорожка (`P-11`), фонтан с кольцом цветов и волнами в центре кольца (`ROUNDABOUT`), цветные мини-домики с крышами и дымоходами по углам, скамейки, цветущие кустики и плавно колышущиеся деревья.
    - Живая анимация и интерактив: бегущие пунктирные стрелки траекторий (`dashPhase`), мягкие конусы фар и зеркала у машин, глянец крыши, поворот головы велосипедиста влево-вправо после `STOP` (`headLook`), шагающий пешеход, обновлённый трамвай с окнами и пантографом, а при ошибке — весёлая мини-анимация торможения **«Почти столкнулись!»** (короткий выезд, отскок, красные стоп-сигналы, клубы белого дыма и восклицательный знак `!`). Все подписи и API сохранены, без аудиофайлов.

19. **Исправление анимации проезда и закруглённые кварталы в стиле Mini Motorways**
    - `IntersectionDiagram.kt`:
      - Заменён `phaseProgress.animateTo(...)` на покадровый цикл **`withFrameNanos`** (`1450ms` + пауза `160ms` перед стартом) — теперь машины гарантированно проезжают плавно даже при отключённой/урезанной системной шкале анимаций Android.
      - Добавлена **последовательная очередь** фаз (быстрые нажатия больше не обрывают движение), **автоматический полный повтор `1 → 2 → 3`** сразу после решения перекрёстка, верхняя плашка **`▶ N. Jedzie: …`** и заметная зелёная кнопка **`▶ Pokaż przejazd`**.
      - Убраны острые `90°` углы и мелкий шум — добавлены плавные **закруглённые угловые кварталы и бордюры**, аккуратные плоские 3D-домики, мягкие многослойные деревья и увеличенные машинки с шинами и тёмным контуром.

---

## 2. Ключевые файлы проекта для быстрого возврата

- Главный экран, мотивация и навигация: `app/src/main/java/pl/rowerowymistrz/app/ui/home/HomeScreen.kt`, `app/src/main/java/pl/rowerowymistrz/app/MainActivity.kt`
- 3D-графика и общие компоненты: `app/src/main/java/pl/rowerowymistrz/app/ui/components/AppIllustrations.kt`, `CommonUi.kt`, `app/src/main/res/drawable-nodpi/`
- Изометрические схемы перекрёстков: `app/src/main/java/pl/rowerowymistrz/app/ui/intersections/IntersectionDiagram.kt`, `IntersectionLearningScreen.kt`
- Модели и логика мотивации/прогресса: `app/src/main/java/pl/rowerowymistrz/app/domain/progress/LearningMotivation.kt`, `LearningProgress.kt`, `LearningProgressRepository.kt`
- Образовательный контент: `app/src/main/java/pl/rowerowymistrz/app/domain/education/RoadSignLearningCatalog.kt`, `IntersectionScenarios.kt`, `PracticeTestEngine.kt`, `RoadSignSvgAssets.kt`
- Тесты и CI: `app/src/test/java/pl/rowerowymistrz/app/...`, `.github/workflows/android-ci.yml`

---

## 3. Что осталось сделать дальше (чек-лист возврата)

1. **Протестировать сборку `#47680079303` (`9f6060d`) на реальном устройстве:**
   - проверить внешний вид `HomeScreen` с 3D-баннером, карточкой `NASTĘPNY KROK` и лентой наклеек;
   - проверить все 8 сценариев в изометрии (не перекрывают ли знаки дороги/транспорт на узких экранах и при крупном системном шрифте, как работает анимация проезда);
   - проверить работу в модуле `Test próbny` и с TalkBack.
2. **Доработать графику по итогам теста (по желанию):**
   - догенерировать отдельные 3D-рендеры для модулей `Skrzyżowania`, `Test próbny` и кубка на экран результатов, когда обновится квота генератора изображений;
   - при необходимости оптимизировать тяжёлые SVG `pl_road_sign_g_1b.svg` и `pl_road_sign_g_1c.svg` (~180 КБ каждый) с визуальной проверкой.
3. **Юридическая и редакционная финализация:**
   - провести поштучную проверку всех знаков и ассетов до статуса `ContentReviewStatus.READY` (сейчас `LEGAL_TEXT_REVIEWED`);
   - сверить точный школьный объём экзамена на *karta rowerowa*.
4. **Интеграция и релиз:**
   - по готовности открыть PR и влить `feature/audit-and-completion` в `main`;
   - в версии `1.1+` рассмотреть добавление сценариев перекрёстков/разметки, Compose UI-тестов (`androidTest`), миграцию прогресса на Room/DataStore и настройку release signing при публикации.

## 2026-12-28 • Trasa wyzwań po #171

Route i StudyDeck łączą lekcje z mapą. Baza tylko do odczytu. Wspólny wektor policjanta, opcjonalne pole cards w V1. Pokrycie i źródła w ROUTE.md. RouteTest oraz DashboardTest w Android CI sprawdzają kompletność, zapis i kadry obu orientacji. Weryfikacja sprzętowa pozostaje otwarta.

### 28.12.2026 • после #176

Локальный профиль, отдельное хранение имени, выдача сертификата за 130 материалов и 20 этапов, дата и звёзды финала в V1. Добавлены проверки миграции, поворота, удаления имени и PDF. Системный выбор файла и печать требуют приёмки на устройстве. Freemium только в плане.

### 28.12.2026 • после #179

Владелец утвердил границу freemium. Начиная с 37d15bf бесплатны первая глава и 24 позиции справочника. Доступ централизован, отдельные режимы сохранены. Добавлены экран родителя и адаптер для постоянного товара Play. Тестовый магазин существует только в исходниках тестов. Артефакты CI не настроены на покупки. Реальных транзакций нет, ключи подписи не менялись. В предпросмотре сертификата исправлены границы белого фона и размер в альбомной ориентации. См. RELEASE_AUDIT и RELEASE_PLAN.

### Clay UI • после #182

База ac0600b, feature/audit-and-completion. С ac94dca экраны используют общую тему, объёмные панели и кнопки с реакцией на нажатие, фокус, чипы, диалоги и иконки. [Покрытие](CLAY_COVERAGE.md). Первый прогон #183 нашёл выход кнопки продолжения за видимую область после ответа. Уменьшена высота контейнера вариантов без растяжения знаков, тест прокручивает к кнопке. Дополнительные кадры для обоих направлений экрана и диалогов. Сохранены модель доступа, содержимое PDF, нормативные изображения, идентификаторы и прогресс. Для приёмки нужны кадры CI и проверка на реальном телефоне.

Кадры #184 (b490867) проверены через вход с главной, включая 17 ситуаций, сертификат и диалоги. В следующей итерации выровнен фон иллюстрированных плиток, осветлены полупрозрачные эмблемы, добавлены рельеф полей, звёзды и одинаковая окраска ожидания в режиме езды. Проверка границ органов управления расширена на 320×568, 568×320, 800×1100 и 1100×800 dp.
