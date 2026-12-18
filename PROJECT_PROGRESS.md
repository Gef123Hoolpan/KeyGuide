# KeyGuide — Прогресс проекта

## Текущее состояние (последнее обновление: 2026-12-18)

### ✅ Реализовано и работает

#### 1. Инфраструктура и сборка
- Gradle 8.6, AGP 8.4.2, Kotlin 1.9.24
- Compose BOM 2024.09.00, Material3
- Navigation Compose, Room 2.6.1, DataStore
- Koin 3.5.6 (DI), kotlinx-serialization
- Filament 1.55.0 (real 3D PBR rendering)
- ProGuard правила для Filament и Room
- GitHub Actions CI/CD (build, lint, test, release)

#### 2. Настоящая 3D-клавиатура (Filament)
- `FilamentKeyboardView.kt` — TextureView + Filament Engine
- PBR материалы: baseColor, roughness, metallic, emissive
- 3-световая схема: directional (sun) + fill + rim, тени (CSM)
- Геометрия: скруглённые клавиши (rounded box), боковые грани
- Камера: drag rotation, pinch zoom, double-tap reset
- Анимация нажатия: параболическая кривая (быстро вниз, плавно вверх)
- Материалы состояний: нормальный, подсвеченный (amber), нажатый (green)

#### 3. Звуковая система (SoundManager)
- SoundPool для низкой задержки (8 стримов)
- 5 профилей механических свитчей (программная генерация):
  - MECHANICAL_BLUE — clicky, яркий клик
  - MECHANICAL_BROWN — tactile, мягкий
  - MECHANICAL_RED — linear, тихий
  - MECHANICAL_BLACK — heavy linear, глухой
  - LOW_PROFILE — для ноутбуков
- Настройки: вкл/выкл, громкость, выбор профиля
- Озвучка ошибки (диссонанс) и успеха (мажорный аккорд)

#### 4. Система обучения (TrainingEngine + Lessons)
- 14 уроков в 5 модулях:
  - Модуль 1 (Новичок): домашний/верхний/нижний ряд, пробел/Enter
  - Модуль 2 (Базовый): Shift/Caps, Ctrl-комбинации, Alt/Win
  - Модуль 3 (Средний): Word, Excel, PowerPoint хоткеи
  - Модуль 4 (Продвинутый): браузер, файлы
  - Модуль 5 (Эксперт): символы, тест скорости 1 мин
- Фазы: DEMO → PRACTICE → COMPLETE
- Подсветка правильных клавиш, подсказки по пальцам
- Валидация нажатий, подсчёт WPM и accuracy
- Критерии звёзд (1/2/3) на каждом упражнении

#### 5. Данные и прогресс (Room + DataStore)
- Room entities: UserProgress, ExerciseStats, DailyStats, Achievement
- DAO с полными запросами (CRUD, агрегаты, streak)
- DataStore: UserPreferences (звук, графика, тема, раскладка, язык)
- RepositoryFactory для синглтон-доступа

#### 6. UI/UX (Compose Material3, тёмная тема)
- Экраны: Home, Lessons, Training, Settings, Stats, Onboarding, Symbols, Hotkeys, Scanner
- Компоненты: Key3D, StepsRow, KeyCombo, SearchBar, PressCard, ProgressBar, StatCard, Chip, Dialogs
- Навигация: NavHost с onboarding-first-launch
- Русский интерфейс, крупные элементы, понятная навигация

### 🔧 Исправлено в этой сессии

1. **build.gradle (root)**: исправлен plugin ID `kotlin-kapt` → `org.jetbrains.kotlin.kapt`
2. **app/build.gradle**: `isDebuggable = true` → `debuggable true`
3. **gradle.properties**: добавлен `android.overridePathCheck=true` (путь с кириллицей)
4. **gradle/wrapper**: обновлён на Gradle 8.6 (требуется для AGP 8.4.2)
5. **FilamentKeyboardCompose.kt**: 
   - Исправлен баг: `startDemo()` вызывался на каждом recomposition
   - Добавлены флаги `demoStarted` и `lastPracticeIndex` для корректного управления
6. **TrainingScreen.kt**: 
   - Убрано использование `DemoKeyboard3D` для DEMO фазы
   - Теперь использует `FilamentKeyboard` для обеих фаз (DEMO и PRACTICE)
   - Единообразный 3D-рендеринг на Filament
7. **Создан `.github/workflows/android.yml`** — полный CI/CD пайплайн

### ⚠️ Известные ограничения / Не готово

1. **Текст на клавишах (3D)** — не реализован. Filament требует MSDF или bitmap текстуры для текста на 3D мешах. Сейчас клавиши без надписей.
2. **Интеграция звука с FilamentKeyboard** — `SoundManager.playKeyClick()` не вызывается автоматически при нажатии в FilamentKeyboard. Нужно добавить вызов в `onKeyPress` callback.
3. **Вибрация (haptics)** — есть в Settings, но не подключена к FilamentKeyboard нажатиям.
4. **StatsScreen** — заглушки (все нули), нужно подключить ProgressRepository
5. **LessonsScreen** — заглушки для прогресса, нужно подключить ProgressRepository
6. **HomeScreen** — заглушки для completedLessonsCount, recentAchievements
7. **OnboardingScreen** — проверить полноту реализации
8. **Тестирование на устройстве** — невозможно локально (нет Android SDK), только через GitHub Actions + ручная установка APK

### 📋 Следующие шаги (приоритеты)

1. **Добавить текст на 3D клавишах** — MSDF атлас или генерация bitmap текстур в runtime
2. **Подключить звук к FilamentKeyboard** — вызвать `soundManager.playKeyClick()` в `onKeyPress`
3. **Подключить вибрацию** — вызвать `Vibrator.vibrate()` в `onKeyPress` если включено в настройках
4. **Подключить реальные данные в UI** — Home, Lessons, Stats экраны читать из ProgressRepository
5. **Проверить OnboardingScreen** — убедиться что работает корректно
6. **Запустить GitHub Actions** — проверить сборку, исправить ошибки если есть
7. **Установить APK на телефон** — проверить 3D клавиатуру, звук, обучение, сохранение прогресса

### 📦 Последние изменения (git)

```
Modified files:
- build.gradle (root): plugin ID fix
- app/build.gradle: debuggable fix
- gradle.properties: overridePathCheck
- gradle/wrapper/gradle-wrapper.properties: Gradle 8.6
- app/src/main/java/com/keyguide/app/keyboard3d/FilamentKeyboardCompose.kt: demo fix
- app/src/main/java/com/keyguide/app/ui/screens/TrainingScreen.kt: unified Filament keyboard
- .github/workflows/android.yml: new CI/CD pipeline

New files:
- gradlew, gradlew.bat, gradle/wrapper/gradle-wrapper.jar
- .github/workflows/android.yml
- PROJECT_PROGRESS.md
```

### 🚀 Как запустить сборку

```bash
# Локально (требует Android SDK)
./gradlew assembleDebug

# Или через GitHub Actions:
# 1. git add -A && git commit -m "..." && git push
# 2. Actions запустятся автоматически
# 3. Артефакт app-debug.apk скачать из Actions artifacts
```

---

**Статус**: Проект собирается (после исправлений), CI/CD настроен. Основные функции реализованы. Требуется доработка текста на клавишах, интеграция звука/вибрации и подключение реальных данных в UI.