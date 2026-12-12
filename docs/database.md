# Локальная база заданий

```mermaid
erDiagram
    TOPICS ||--o{ QUESTIONS : содержит
    QUESTIONS ||--o{ ANSWERS : предлагает

    TOPICS {
        INTEGER id PK
        TEXT name
        INTEGER is_available
    }
    QUESTIONS {
        INTEGER id PK
        INTEGER topic_id FK
        TEXT expression
    }
    ANSWERS {
        INTEGER id PK
        INTEGER question_id FK
        TEXT text
        INTEGER is_correct
    }
```

- `topics` хранит названия и доступность тем.
- `questions.topic_id` указывает на тему, `answers.question_id` указывает на задание.
- Для флагов 0 означает «нет», 1 — «да». Индекс не даёт сохранить два правильных ответа на одно задание.
- Сам SQL лежит в `app/src/main/assets/database/`. Отдельной копии схемы нет: приложение выполняет именно этот файл. В скриптах завершающая точка с запятой должна быть последним значимым символом строки; после него не ставим комментарии.
- `DatabaseHelper.onConfigure()` включает проверку внешних ключей. Вызов `getReadableDatabase()` или `getWritableDatabase()` при первом открытии запускает `onCreate()`. Схема создаётся внутри транзакции.
- Для будущего обновления используем миграцию в `onUpgrade()`, а не удаляем таблицы.

## Как посмотреть данные в Android Studio

1. Установить и запустить debug-сборку на эмуляторе или устройстве с Android 8.0 и новее.
2. Открыть главное меню: при первой загрузке создаётся база mathrepo.db.
3. Открыть **View → Tool Windows → App Inspection → Database Inspector**, выбрать процесс com.example.mathrepo и базу mathrepo.db.
4. Открыть таблицы topics, questions и answers, либо выполнить SQL-запрос ниже. Он должен вернуть 4 темы и по 8 заданий и 32 варианта в каждой.

```sql
SELECT t.name AS topic,
       COUNT(DISTINCT q.id) AS questions,
       COUNT(a.id) AS choices
FROM topics AS t
JOIN questions AS q ON q.topic_id = t.id
JOIN answers AS a ON a.question_id = q.id
WHERE t.is_available = 1
GROUP BY t.id, t.name
ORDER BY t.id;
```

## Формулы в версии 2

В `questions.expression` и `answers.text` храним LaTeX без внешних разделителей, например `\log_{5}(20 - x) = 2`. Текстовые варианты записываем как `\text{решений нет}`. Названия тем остаются обычным текстом.

При обновлении с версии 1 миграция меняет только исходные строки по их ID и прежнему значению. Она не пересоздаёт таблицы и сохраняет связи, порядок вариантов и правильные ответы. Для новых установок LaTeX уже записан в seed.sql.

## Набор заданий в версии 3

По восемь заданий на каждую из четырёх открытых тем: 32 задания, 128 вариантов. Первые 12 остаются на своих местах. Для чистой установки и для перехода 2 → 3 выполняется один и тот же файл `practice.sql`. При переходе 1 → 3 сначала переводятся исходные задания в LaTeX, затем добавляются новые. Геометрия остаётся закрытой.
