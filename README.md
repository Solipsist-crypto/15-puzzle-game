# FifteenPuzzle — гра "П'ятнашки"

## Опис проєкту
Навчальна настільна програма для класичної гри "П'ятнашки" на Java. У проєкті реалізовано графічний інтерфейс на Java Swing, логіку ігрового поля 4x4, облік ходів і часу, а також збереження результатів у базі даних SQLite.

## Автор
Мошенський Ростислав Павлович

## Функціональність
- Вхід / реєстрація користувача
- Генерація розв’язного стартового поля
- Рух плиток у полі 4x4
- Облік кількості ходів
- Таймер гри
- Збереження результатів у базі даних SQLite
- Відображення топ-10 рекордів за ходами і за часом
- Кастомний інтерфейс на основі Java Swing

## Структура проєкту
```
FifteenPuzzle/
├── src/
│   ├── controller/      # Точка входу та запуск програми
│   ├── database/        # Робота з SQLite
│   ├── model/           # Ігрова логіка та моделі даних
│   ├── view/            # GUI компоненти
├── lib/                # Зовнішні бібліотеки
├── test/               # Unit-тести
├── bin/                # Скомпільовані класи
├── compile.sh          # Скрипт компіляції і запуску
└── README.md
```

## Вимоги
- Java 17 або вище
- SQLite JDBC драйвер: `lib/sqlite-jdbc-3.45.0.0.jar`
- SLF4J API: `lib/slf4j-api-2.0.9.jar`
- SLF4J Simple: `lib/slf4j-simple-2.0.9.jar`

## Використання

### Вхід/Реєстрація
- Введіть ім'я користувача.
- Якщо ім'я нове — програма створить обліковий запис.
- Якщо користувач існує — виконається вхід.

### Гра
- Натискайте на плитку поруч з порожньою клітинкою.
- Мета: розташувати числа від 1 до 15 у правильному порядку.
- Ведеться облік кількості ходів і часу партії.

### Рекорди
- Після виграшу результат зберігається автоматично.
- Відображаються рекорди за ходами і за часом.

## База даних
Проєкт використовує SQLite для локального збереження даних.

### Таблиця `users`
- `id` — унікальний ідентифікатор
- `username` — ім'я користувача (унікальне)
- `created_at` — дата створення

### Таблиця `game_records`
- `id` — унікальний ідентифікатор
- `user_id` — посилання на користувача
- `moves` — кількість ходів
- `time_seconds` — час гри у секундах
- `completed_at` — дата завершення

## Технічна архітектура
Проєкт реалізовано у стилі MVC:
- **Model**: `GameBoard`, `GameStats`, `User`, `GameRecord`
- **View**: `LoginFrame`, `GameFrame`, `RecordsFrame`, `RoundedButton`
- **Controller**: `Main`
- **Database**: `DatabaseManager`

## Тестування
У папці `test/` реалізовано unit-тести для класів `GameBoard` та `GameStats`.

## Джерела
1. Oracle. Java SE 17 Documentation. https://docs.oracle.com/en/java/javase/17/
2. Oracle. Java Swing Documentation. https://docs.oracle.com/javase/8/docs/api/javax/swing/package-summary.html
3. SQLite Documentation. https://www.sqlite.org/docs.html
4. SQLite JDBC Driver. https://github.com/xerial/sqlite-jdbc


## Ліцензія
Навчальний навчальний проект для курсової роботи.

## Як запустити вручну

1. **Клонуйте репозиторій:**
   ```bash
   git clone https://github.com/your-username/FifteenPuzzle.git
   cd FifteenPuzzle
   ```

2. **Компіляція проєкту:**
   Для Windows (PowerShell):
   ```powershell
   if (!(Test-Path bin)) { New-Item -ItemType Directory -Path bin }
   javac -encoding UTF-8 -d bin -cp "lib/*" src/model/*.java src/database/*.java src/view/*.java src/controller/*.java
   ```

3. **Запуск гри:**
   ```powershell
   java -cp "bin;lib/*" controller.Main
   ```

4. **Запуск тестів:**
   ```powershell
   javac -encoding UTF-8 -d bin -cp "bin;lib/*" test/*.java
   java -cp "bin;lib/*" TestRunner
   ```
   *(Примітка: Переконайтеся, що всі необхідні бібліотеки знаходяться в папці `lib/`)*
```
