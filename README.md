# Лабораторна робота №11 — Робота з базами даних (Java + JDBC)

Консольна програма підключається до реляційної БД `company_db` (відділи — співробітники — завдання),
виконує шість запитів і виводить результати в консоль.

## Модель даних

| Таблиця | Поля |
|---|---|
| `departments` | `department_id` INT (PK), `name` CHAR(30), `phone` CHAR(15) — необов'язкове |
| `employees` | `employee_id` INT (PK), `last_name` VARCHAR(20), `first_name` VARCHAR(10), `position` VARCHAR(20) — необов'язкове, `department_id` INT (FK → departments) |
| `tasks` | `task_id` INT (PK), `description` VARCHAR(50), `employee_id` INT (FK → employees, `ON DELETE CASCADE`) |

## Структура проєкту

```
Lab11/
├── sql/schema.sql              створення БД, таблиць і тестових даних
├── db.properties               параметри з'єднання (url, user, password)
└── src/
    ├── DatabaseConnection.java окремий тип для з'єднання, читає db.properties
    ├── CompanyRepository.java  SQL-запити (PreparedStatement)
    ├── Employee.java, Task.java  моделі даних (record)
    └── Main.java               демонстрація всіх запитів
```

## Запити, які виконує програма

1. Список усіх співробітників.
2. Список усіх завдань.
3. Співробітники зазначеного відділу (за назвою).
4. Додавання завдання співробітнику.
5. Завдання зазначеного співробітника.
6. Видалення співробітника (його завдання видаляються каскадно).

## Вимоги

- JDK 17 або новіший
- MySQL Server 8+ та MySQL Workbench
- JDBC-драйвер MySQL Connector/J (файл `mysql-connector-j-X.Y.Z.jar`, завантажити з https://dev.mysql.com/downloads/connector/j/)

## Запуск

1. **Створити БД.** У MySQL Workbench відкрийте `sql/schema.sql` і виконайте (⚡). Або з терміналу:
   ```
   mysql -u root -p --default-character-set=utf8mb4 < sql/schema.sql
   ```
2. **Налаштувати з'єднання.** Відредагуйте `db.properties` (логін і пароль вашого MySQL):
   ```
   db.url=jdbc:mysql://localhost:3306/company_db?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC
   db.user=root
   db.password=root
   ```
3. **Скомпілювати і запустити** (з кореня проєкту; шлях до `.jar` драйвера замініть на свій):
   ```
   javac -encoding UTF-8 -d out src/*.java
   java -cp "out:mysql-connector-j-8.4.0.jar" Main          # Linux / macOS
   java -cp "out;mysql-connector-j-8.4.0.jar" Main          # Windows
   ```
   Необов'язковий аргумент — шлях до іншого файлу властивостей: `java -cp ... Main my.properties`.

### Запуск в IntelliJ IDEA

`File → Project Structure → Libraries → + → Java` — додайте `mysql-connector-j-*.jar`,
позначте `src` як Sources Root, запустіть `Main`. Робочою директорією має бути корінь проєкту
(там лежить `db.properties`).

## Повторний запуск

Програма змінює дані (додає завдання, видаляє співробітника №7). Щоб повернути БД до початкового стану,
виконайте `sql/schema.sql` ще раз.

## Типові помилки

| Повідомлення | Причина |
|---|---|
| `No suitable driver found` | `.jar` драйвера не додано до classpath |
| `Access denied for user` | неправильні `db.user` / `db.password` |
| `Unknown database 'company_db'` | не виконано `schema.sql` |
| `Communications link failure` | сервер MySQL не запущено |
| знаки питання замість кирилиці | виконуйте `schema.sql` з `--default-character-set=utf8mb4`, у консолі — UTF-8 |
