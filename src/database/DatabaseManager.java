package database;

import model.User;
import model.GameRecord;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Клас DatabaseManager відповідає за всі операції з базою даних
 * Використовує SQLite для зберігання користувачів та рекордів гри
 */
public class DatabaseManager {
    // Шлях до файлу бази даних
    private static final String DB_URL = "jdbc:sqlite:fifteen_puzzle.db";

    // Єдиний екземпляр класу (Singleton pattern)
    private static DatabaseManager instance;

    // З'єднання з базою даних
    private Connection connection;

    /**
     * Приватний конструктор для реалізації Singleton pattern
     * Ініціалізує з'єднання з базою даних та створює таблиці
     */
    private DatabaseManager() {
        try {
            // Завантажуємо драйвер SQLite
            Class.forName("org.sqlite.JDBC");

            // Встановлюємо з'єднання з базою даних
            connection = DriverManager.getConnection(DB_URL);

            // Створюємо таблиці, якщо вони не існують
            createTables();

            System.out.println("База даних успішно підключена!");
        } catch (ClassNotFoundException e) {
            System.err.println("Драйвер SQLite не знайдено: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Помилка підключення до бази даних: " + e.getMessage());
        }
    }

    /**
     * Отримує єдиний екземпляр DatabaseManager (Singleton)
     * @return екземпляр DatabaseManager
     */
    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /**
     * Створює необхідні таблиці в базі даних
     * Таблиця users - для зберігання користувачів (тільки ім'я)
     * Таблиця game_records - для зберігання рекордів гри
     */
    private void createTables() {
        // SQL запит для створення таблиці користувачів
        String createUsersTable = """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """;

        // SQL запит для створення таблиці рекордів
        String createRecordsTable = """
            CREATE TABLE IF NOT EXISTS game_records (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                moves INTEGER NOT NULL,
                time_seconds INTEGER NOT NULL,
                completed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (user_id) REFERENCES users(id)
            )
        """;

        try (Statement stmt = connection.createStatement()) {
            // Виконуємо створення таблиць
            stmt.execute(createUsersTable);
            stmt.execute(createRecordsTable);
            System.out.println("Таблиці успішно створені!");
        } catch (SQLException e) {
            System.err.println("Помилка створення таблиць: " + e.getMessage());
        }
    }

    /**
     * Реєструє нового користувача в системі (тільки ім'я)
     * @param user об'єкт користувача з ім'ям
     * @return true якщо реєстрація успішна, false якщо користувач вже існує
     */
    public boolean registerUser(User user) {
        String sql = "INSERT INTO users (username) VALUES (?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, user.getUsername());
            pstmt.executeUpdate();
            System.out.println("Користувач " + user.getUsername() + " успішно зареєстрований!");
            return true;
        } catch (SQLException e) {
            // Якщо помилка UNIQUE constraint - користувач вже існує
            if (e.getMessage().contains("UNIQUE")) {
                System.err.println("Користувач з таким ім'ям вже існує!");
            } else {
                System.err.println("Помилка реєстрації: " + e.getMessage());
            }
            return false;
        }
    }

    /**
     * Вхід користувача (тільки по імені)
     * @param username ім'я користувача
     * @return об'єкт User якщо користувач існує, null якщо не знайдено
     */
    public User loginUser(String username) {
        String sql = "SELECT id, username FROM users WHERE username = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);

            ResultSet rs = pstmt.executeQuery();

            // Якщо знайдено користувача
            if (rs.next()) {
                User user = new User(
                    rs.getInt("id"),
                    rs.getString("username")
                );
                System.out.println("Користувач " + username + " успішно увійшов!");
                return user;
            } else {
                System.err.println("Користувача з таким ім'ям не знайдено!");
                return null;
            }
        } catch (SQLException e) {
            System.err.println("Помилка входу: " + e.getMessage());
            return null;
        }
    }

    /**
     * Зберігає результат завершеної гри в базу даних
     * @param record об'єкт GameRecord з результатами гри
     * @return true якщо збереження успішне
     */
    public boolean saveGameRecord(GameRecord record) {
        String sql = "INSERT INTO game_records (user_id, moves, time_seconds) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, record.getUserId());
            pstmt.setInt(2, record.getMoves());
            pstmt.setLong(3, record.getTimeInSeconds());
            pstmt.executeUpdate();
            System.out.println("Результат гри збережено!");
            return true;
        } catch (SQLException e) {
            System.err.println("Помилка збереження результату: " + e.getMessage());
            return false;
        }
    }

    /**
     * Отримує топ-10 рекордів за кількістю ходів (менше = краще)
     * @return список рекордів, відсортований за кількістю ходів
     */
    public List<GameRecord> getTopRecordsByMoves() {
        String sql = """
            SELECT gr.id, gr.user_id, u.username, gr.moves, gr.time_seconds, gr.completed_at
            FROM game_records gr
            JOIN users u ON gr.user_id = u.id
            ORDER BY gr.moves ASC, gr.time_seconds ASC
            LIMIT 10
        """;

        return executeRecordQuery(sql);
    }

    /**
     * Отримує топ-10 рекордів за часом проходження (менше = краще)
     * @return список рекордів, відсортований за часом
     */
    public List<GameRecord> getTopRecordsByTime() {
        String sql = """
            SELECT gr.id, gr.user_id, u.username, gr.moves, gr.time_seconds, gr.completed_at
            FROM game_records gr
            JOIN users u ON gr.user_id = u.id
            ORDER BY gr.time_seconds ASC, gr.moves ASC
            LIMIT 10
        """;

        return executeRecordQuery(sql);
    }

    /**
     * Отримує всі рекорди конкретного користувача
     * @param userId ID користувача
     * @return список рекордів користувача
     */
    public List<GameRecord> getUserRecords(int userId) {
        String sql = """
            SELECT gr.id, gr.user_id, u.username, gr.moves, gr.time_seconds, gr.completed_at
            FROM game_records gr
            JOIN users u ON gr.user_id = u.id
            WHERE gr.user_id = ?
            ORDER BY gr.completed_at DESC
        """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            return parseRecordResultSet(rs);
        } catch (SQLException e) {
            System.err.println("Помилка отримання рекордів користувача: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Виконує SQL запит для отримання рекордів
     * @param sql SQL запит
     * @return список рекордів
     */
    private List<GameRecord> executeRecordQuery(String sql) {
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return parseRecordResultSet(rs);
        } catch (SQLException e) {
            System.err.println("Помилка отримання рекордів: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Парсить ResultSet та створює список об'єктів GameRecord
     * @param rs ResultSet з даними
     * @return список рекордів
     */
    private List<GameRecord> parseRecordResultSet(ResultSet rs) throws SQLException {
        List<GameRecord> records = new ArrayList<>();

        while (rs.next()) {
            GameRecord record = new GameRecord(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getString("username"),
                rs.getInt("moves"),
                rs.getLong("time_seconds"),
                rs.getTimestamp("completed_at")
            );
            records.add(record);
        }

        return records;
    }

    /**
     * Закриває з'єднання з базою даних
     * Викликається при завершенні роботи програми
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("З'єднання з базою даних закрито!");
            }
        } catch (SQLException e) {
            System.err.println("Помилка закриття з'єднання: " + e.getMessage());
        }
    }
}
