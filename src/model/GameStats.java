package model;

/**
 * Клас GameStats зберігає статистику поточної гри
 * Відстежує кількість ходів та час гри
 */
public class GameStats {
    // Кількість зроблених ходів
    private int moves;

    // Час початку гри (в мілісекундах)
    private long startTime;

    // Час завершення гри (в мілісекундах)
    private long endTime;

    // Прапорець, чи гра активна
    private boolean gameActive;

    /**
     * Конструктор ініціалізує нову статистику гри
     */
    public GameStats() {
        reset();
    }

    /**
     * Скидає всю статистику та починає нову гру
     */
    public void reset() {
        moves = 0;
        startTime = System.currentTimeMillis();
        endTime = 0;
        gameActive = true;
    }

    /**
     * Збільшує лічильник ходів на 1
     */
    public void incrementMoves() {
        if (gameActive) {
            moves++;
        }
    }

    /**
     * Завершує гру та фіксує час завершення
     */
    public void endGame() {
        if (gameActive) {
            endTime = System.currentTimeMillis();
            gameActive = false;
        }
    }

    /**
     * Отримує кількість зроблених ходів
     * @return кількість ходів
     */
    public int getMoves() {
        return moves;
    }

    /**
     * Отримує час гри в секундах
     * @return час гри в секундах
     */
    public long getTimeInSeconds() {
        if (gameActive) {
            // Якщо гра активна, повертаємо поточний час
            return (System.currentTimeMillis() - startTime) / 1000;
        } else {
            // Якщо гра завершена, повертаємо фінальний час
            return (endTime - startTime) / 1000;
        }
    }

    /**
     * Отримує час гри в мілісекундах
     * @return час гри в мілісекундах
     */
    public long getTimeInMillis() {
        if (gameActive) {
            return System.currentTimeMillis() - startTime;
        } else {
            return endTime - startTime;
        }
    }

    /**
     * Перевіряє, чи гра активна
     * @return true якщо гра активна
     */
    public boolean isGameActive() {
        return gameActive;
    }

    /**
     * Форматує час у вигляді MM:SS
     * @return відформатований час
     */
    public String getFormattedTime() {
        long seconds = getTimeInSeconds();
        long minutes = seconds / 60;
        long secs = seconds % 60;
        return String.format("%02d:%02d", minutes, secs);
    }
}
