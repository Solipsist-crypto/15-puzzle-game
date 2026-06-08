package model;

import java.sql.Timestamp;

/**
 * Клас GameRecord представляє запис про завершену гру
 * Зберігає результати гри для таблиці рекордів
 */
public class GameRecord {
    // Унікальний ідентифікатор запису
    private int id;

    // ID користувача, який зіграв цю гру
    private int userId;

    // Ім'я користувача (для зручного відображення)
    private String username;

    // Кількість ходів, зроблених у грі
    private int moves;

    // Час проходження гри в секундах
    private long timeInSeconds;

    // Дата та час завершення гри
    private Timestamp completedAt;

    /**
     * Конструктор для створення нового запису (без ID)
     * Використовується при збереженні нового результату
     * @param userId ID користувача
     * @param username ім'я користувача
     * @param moves кількість ходів
     * @param timeInSeconds час у секундах
     */
    public GameRecord(int userId, String username, int moves, long timeInSeconds) {
        this.userId = userId;
        this.username = username;
        this.moves = moves;
        this.timeInSeconds = timeInSeconds;
        this.completedAt = new Timestamp(System.currentTimeMillis());
    }

    /**
     * Конструктор для створення запису з усіма полями
     * Використовується при завантаженні з бази даних
     * @param id ідентифікатор запису
     * @param userId ID користувача
     * @param username ім'я користувача
     * @param moves кількість ходів
     * @param timeInSeconds час у секундах
     * @param completedAt дата завершення
     */
    public GameRecord(int id, int userId, String username, int moves, long timeInSeconds, Timestamp completedAt) {
        this.id = id;
        this.userId = userId;
        this.username = username;
        this.moves = moves;
        this.timeInSeconds = timeInSeconds;
        this.completedAt = completedAt;
    }

    /**
     * Отримує ID запису
     * @return ID запису
     */
    public int getId() {
        return id;
    }

    /**
     * Встановлює ID запису
     * @param id новий ID
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Отримує ID користувача
     * @return ID користувача
     */
    public int getUserId() {
        return userId;
    }

    /**
     * Встановлює ID користувача
     * @param userId новий ID користувача
     */
    public void setUserId(int userId) {
        this.userId = userId;
    }

    /**
     * Отримує ім'я користувача
     * @return ім'я користувача
     */
    public String getUsername() {
        return username;
    }

    /**
     * Встановлює ім'я користувача
     * @param username нове ім'я
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Отримує кількість ходів
     * @return кількість ходів
     */
    public int getMoves() {
        return moves;
    }

    /**
     * Встановлює кількість ходів
     * @param moves нова кількість ходів
     */
    public void setMoves(int moves) {
        this.moves = moves;
    }

    /**
     * Отримує час у секундах
     * @return час у секундах
     */
    public long getTimeInSeconds() {
        return timeInSeconds;
    }

    /**
     * Встановлює час у секундах
     * @param timeInSeconds новий час
     */
    public void setTimeInSeconds(long timeInSeconds) {
        this.timeInSeconds = timeInSeconds;
    }

    /**
     * Отримує дату завершення гри
     * @return дата завершення
     */
    public Timestamp getCompletedAt() {
        return completedAt;
    }

    /**
     * Встановлює дату завершення гри
     * @param completedAt нова дата
     */
    public void setCompletedAt(Timestamp completedAt) {
        this.completedAt = completedAt;
    }

    /**
     * Форматує час у вигляді MM:SS
     * @return відформатований час
     */
    public String getFormattedTime() {
        long minutes = timeInSeconds / 60;
        long seconds = timeInSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    /**
     * Перевизначений метод toString для зручного виводу
     * @return рядкове представлення запису
     */
    @Override
    public String toString() {
        return "GameRecord{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", moves=" + moves +
                ", time=" + getFormattedTime() +
                ", completedAt=" + completedAt +
                '}';
    }
}
