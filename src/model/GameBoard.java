package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Клас GameBoard представляє ігрове поле для гри "П'ятнашки"
 * Відповідає за логіку переміщення плиток та перевірку виграшу
 */
public class GameBoard {
    // Розмір поля (4x4 для класичних п'ятнашок)
    private static final int SIZE = 4;

    // Двовимірний масив для зберігання плиток (0 = порожня клітинка)
    private int[][] board;

    // Координати порожньої клітинки
    private int emptyRow;
    private int emptyCol;

    /**
     * Конструктор створює нове ігрове поле
     */
    public GameBoard() {
        board = new int[SIZE][SIZE];
        initializeBoard();
    }

    /**
     * Ініціалізація поля з випадковим розташуванням плиток
     * Гарантує, що згенерована позиція є розв'язною
     */
    private void initializeBoard() {
        // Створюємо список чисел від 0 до 15
        List<Integer> numbers = new ArrayList<>();
        for (int i = 0; i < SIZE * SIZE; i++) {
            numbers.add(i);
        }

        // Перемішуємо до тих пір, поки не отримаємо розв'язну комбінацію
        do {
            Collections.shuffle(numbers);
        } while (!isSolvable(numbers));

        // Заповнюємо поле перемішаними числами
        int index = 0;
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                board[i][j] = numbers.get(index);
                // Запам'ятовуємо позицію порожньої клітинки
                if (board[i][j] == 0) {
                    emptyRow = i;
                    emptyCol = j;
                }
                index++;
            }
        }
    }

    /**
     * Перевіряє, чи є комбінація плиток розв'язною
     * Використовує підрахунок інверсій
     * @param numbers список чисел для перевірки
     * @return true якщо комбінація розв'язна
     */
    private boolean isSolvable(List<Integer> numbers) {
        int inversions = 0;
        int emptyRowFromBottom = 0;

        // Підраховуємо кількість інверсій
        for (int i = 0; i < numbers.size(); i++) {
            if (numbers.get(i) == 0) {
                // Визначаємо рядок порожньої клітинки знизу
                emptyRowFromBottom = SIZE - (i / SIZE);
                continue;
            }
            for (int j = i + 1; j < numbers.size(); j++) {
                if (numbers.get(j) != 0 && numbers.get(i) > numbers.get(j)) {
                    inversions++;
                }
            }
        }

        // Для поля 4x4: комбінація розв'язна, якщо:
        // - кількість інверсій парна і порожня клітинка на непарному рядку знизу
        // - кількість інверсій непарна і порожня клітинка на парному рядку знизу
        if (emptyRowFromBottom % 2 == 0) {
            return inversions % 2 == 1;
        } else {
            return inversions % 2 == 0;
        }
    }

    /**
     * Переміщує плитку на порожнє місце, якщо це можливо
     * @param row рядок плитки
     * @param col колонка плитки
     * @return true якщо переміщення виконано успішно
     */
    public boolean moveTile(int row, int col) {
        // Перевіряємо, чи плитка знаходиться поруч з порожньою клітинкою
        if (!isAdjacent(row, col, emptyRow, emptyCol)) {
            return false;
        }

        // Виконуємо переміщення
        board[emptyRow][emptyCol] = board[row][col];
        board[row][col] = 0;

        // Оновлюємо координати порожньої клітинки
        emptyRow = row;
        emptyCol = col;

        return true;
    }

    /**
     * Перевіряє, чи дві клітинки є сусідніми (по горизонталі або вертикалі)
     * @return true якщо клітинки сусідні
     */
    private boolean isAdjacent(int row1, int col1, int row2, int col2) {
        int rowDiff = Math.abs(row1 - row2);
        int colDiff = Math.abs(col1 - col2);

        // Сусідні клітинки мають різницю 1 по одній осі і 0 по іншій
        return (rowDiff == 1 && colDiff == 0) || (rowDiff == 0 && colDiff == 1);
    }

    /**
     * Перевіряє, чи гравець виграв (всі плитки на своїх місцях)
     * Допускається два варіанти виграшу:
     * 1. Класичний: 1-15 по порядку, порожня клітинка в кінці
     * 2. Альтернативний: 1-13, потім 15, 14, порожня клітинка в кінці
     * @return true якщо гра виграна
     */
    public boolean isWin() {
        // Перевіряємо класичний виграш (1-15 по порядку)
        boolean classicWin = true;
        int expectedValue = 1;

        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (i == SIZE - 1 && j == SIZE - 1) {
                    // Остання клітинка має бути порожньою (0)
                    if (board[i][j] != 0) {
                        classicWin = false;
                    }
                } else if (board[i][j] != expectedValue) {
                    classicWin = false;
                }
                expectedValue++;
            }
        }

        if (classicWin) {
            return true;
        }

        // Перевіряємо альтернативний виграш (14 і 15 поміняні місцями)
        expectedValue = 1;
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (i == SIZE - 1 && j == SIZE - 1) {
                    // Остання клітинка має бути порожньою (0)
                    if (board[i][j] != 0) {
                        return false;
                    }
                } else if (i == SIZE - 1 && j == SIZE - 3) {
                    // Передостання позиція - має бути 15
                    if (board[i][j] != 15) {
                        return false;
                    }
                } else if (i == SIZE - 1 && j == SIZE - 2) {
                    // Остання позиція перед порожньою - має бути 14
                    if (board[i][j] != 14) {
                        return false;
                    }
                } else if (board[i][j] != expectedValue) {
                    return false;
                }

                // Пропускаємо 14 і 15 при підрахунку expectedValue
                if (expectedValue == 13) {
                    expectedValue = 16; // Пропускаємо 14 і 15
                } else if (expectedValue < 13) {
                    expectedValue++;
                }
            }
        }

        return true;
    }

    /**
     * Отримує значення плитки за координатами
     * @param row рядок
     * @param col колонка
     * @return значення плитки (0 для порожньої клітинки)
     */
    public int getTile(int row, int col) {
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) {
            return -1;
        }
        return board[row][col];
    }

    /**
     * Отримує розмір поля
     * @return розмір поля (4 для класичних п'ятнашок)
     */
    public int getSize() {
        return SIZE;
    }

    /**
     * Скидає гру - створює нове випадкове поле
     */
    public void reset() {
        initializeBoard();
    }

    /**
     * Отримує копію поточного стану поля
     * @return двовимірний масив з поточним станом
     */
    public int[][] getBoardCopy() {
        int[][] copy = new int[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++) {
            System.arraycopy(board[i], 0, copy[i], 0, SIZE);
        }
        return copy;
    }
}
