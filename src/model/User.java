package model;

/**
 * Клас User представляє користувача гри
 * Зберігає інформацію про ім'я користувача та його ідентифікатор
 */
public class User {
    // Унікальний ідентифікатор користувача в базі даних
    private int id;

    // Ім'я користувача
    private String username;

    /**
     * Конструктор для створення нового користувача (без ID)
     * Використовується при реєстрації
     * @param username ім'я користувача
     */
    public User(String username) {
        this.username = username;
    }

    /**
     * Конструктор для створення користувача з ID
     * Використовується при завантаженні з бази даних
     * @param id ідентифікатор користувача
     * @param username ім'я користувача
     */
    public User(int id, String username) {
        this.id = id;
        this.username = username;
    }

    /**
     * Отримує ID користувача
     * @return ID користувача
     */
    public int getId() {
        return id;
    }

    /**
     * Встановлює ID користувача
     * @param id новий ID
     */
    public void setId(int id) {
        this.id = id;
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
     * Перевизначений метод toString для зручного виводу
     * @return рядкове представлення користувача
     */
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                '}';
    }
}
