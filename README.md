# mathrepo

Учебное Android-приложение «Математический тренажёр». В нём 32 задания: по 8 на логарифмы, степени, тригонометрию и квадратные уравнения. Геометрия пока закрыта.

Выберите тему и один из четырёх вариантов ответа. Приложение покажет правильный ответ и отметит ошибку, если она была. После последнего задания можно вернуться к темам. Интернет, регистрация и аккаунт не нужны.

## Скриншоты

| Главное меню | Проверка ответа | Об авторе |
|---|---|---|
| [Светлая тема](docs/screenshots/light-menu.png) | [Светлая тема](docs/screenshots/light-feedback.png) | [Экран автора](docs/screenshots/dark-about.png) |
| [Тёмная тема](docs/screenshots/dark-menu.png) | [Тёмная тема](docs/screenshots/dark-feedback.png) | [Задание до выбора ответа](docs/screenshots/light-exercise.png) |

## Запуск в Android Studio

1. Откройте корневую папку `mathrepo` через **File → Open**.
2. Выполните **Sync Project with Gradle Files**. Для сборки нужны Android SDK 37 и Gradle JVM 25; можно использовать JBR 25 из Android Studio.
3. Выберите конфигурацию `app` и устройство с Android 8.0 (API 26) или новее. Нажмите **Run**.
4. Для проверки оформления переключите тему в настройках Android. Чтобы проверить автономность, отключите Wi-Fi и мобильные данные после установки.

Первичная синхронизация может потребовать интернет для SDK и зависимостей. Уже установленному приложению сеть не нужна.

### Сборка и тестирование в Windows

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
.\gradlew.bat :app:connectedDebugAndroidTest
```

Готовый APK для установки: `app/build/outputs/apk/debug/app-debug.apk`. Это подписанная отладочная сборка для демонстрации, а не публикация в магазине.

## Устройство проекта

- **Java, XML и ViewBinding**: приветствие, меню тем, общий экран задания, экран автора.
- **SQLiteOpenHelper и SQLite**: темы, вопросы и варианты хранятся на устройстве. Инициализация из SQL, запросы выполняются в фоновом потоке.
- **LaTeX и KaTeX**: исходный текст формул хранится в базе. KaTeX, его шрифты и кириллический шрифт интерфейса включены в APK.
- **Светлая и тёмная темы**: одни XML-разметки, разные цветовые ресурсы.
- **Проверки на Android**: прохождение всех четырёх тем, блокировка повторного ответа, возврат из тренировки и экрана автора, целостность базы и миграция.

Подробнее: [экраны и классы](docs/screens.md), [ER-диаграмма и SQLite](docs/database.md), [формулы](docs/formulas.md).

Шрифт [Marck Script](https://github.com/google/fonts/tree/main/ofl/marckscript) распространяется по [SIL Open Font License](app/src/main/assets/licenses/marck_script_ofl.txt). Лицензия [KaTeX](app/src/main/assets/katex/LICENSE) также хранится в проекте.
