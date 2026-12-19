-- Лабораторна робота №11: реляційна база даних "Відділи - Співробітники - Завдання"
SET NAMES utf8mb4;
DROP DATABASE IF EXISTS company_db;
CREATE DATABASE company_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE company_db;

CREATE TABLE departments (
    department_id INT          NOT NULL AUTO_INCREMENT,
    name          CHAR(30)     NOT NULL,
    phone         CHAR(15)     NULL,            -- (O) необов'язкове поле
    PRIMARY KEY (department_id)
);

CREATE TABLE employees (
    employee_id   INT          NOT NULL AUTO_INCREMENT,
    last_name     VARCHAR(20)  NOT NULL,
    first_name    VARCHAR(10)  NOT NULL,
    position      VARCHAR(20)  NULL,            -- (O) необов'язкове поле
    department_id INT          NOT NULL,
    PRIMARY KEY (employee_id),
    CONSTRAINT departments_employees_fk
        FOREIGN KEY (department_id) REFERENCES departments (department_id)
);

CREATE TABLE tasks (
    task_id       INT          NOT NULL AUTO_INCREMENT,
    description   VARCHAR(50)  NOT NULL,
    employee_id   INT          NOT NULL,
    PRIMARY KEY (task_id),
    CONSTRAINT employees_tasks_fk
        FOREIGN KEY (employee_id) REFERENCES employees (employee_id)
        ON DELETE CASCADE                       -- завдання видаляються разом із співробітником
);

INSERT INTO departments (name, phone) VALUES
    ('Розробка',     '+380441234501'),
    ('Тестування',   '+380441234502'),
    ('Бухгалтерія',  NULL),
    ('Підтримка',    '+380441234504');

INSERT INTO employees (last_name, first_name, position, department_id) VALUES
    ('Шевченко',  'Олег',    'Java-розробник',   1),
    ('Коваль',    'Марія',   'Тімлід',           1),
    ('Бондар',    'Андрій',  'QA-інженер',       2),
    ('Мельник',   'Ірина',   'Автотестувальник', 2),
    ('Ткачук',    'Дмитро',  'Бухгалтер',        3),
    ('Лисенко',   'Софія',   NULL,               4),
    ('Гончар',    'Максим',  'Оператор',         4);

INSERT INTO tasks (description, employee_id) VALUES
    ('Реалізувати REST API для замовлень',     1),
    ('Виправити помилку авторизації',          1),
    ('Code review модуля платежів',            2),
    ('Скласти тест-план релізу 2.0',           3),
    ('Написати автотести для форми входу',     4),
    ('Підготувати квартальний звіт',           5),
    ('Обробити звернення клієнтів за тиждень', 6),
    ('Оновити базу знань підтримки',           7);
