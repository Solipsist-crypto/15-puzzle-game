package controller;

import database.DatabaseManager;
import javax.swing.*;
import view.LoginFrame;

/**
 * Клас Main - точка входу в програму
 * Ініціалізує базу даних та запускає GUI
 */
public class Main {
    /**
     * Головний метод програми
     * @param args аргументи командного рядка (не використовуються)
     */
    public static void main(String[] args) {
        // Виводимо інформацію про запуск
        System.out.println("=================================");
        System.out.println("  Гра П'ятнашки");
        System.out.println("  Версія 1.0");
        System.out.println("=================================");

        // Ініціалізуємо базу даних
        System.out.println("Ініціалізація бази даних...");
        DatabaseManager dbManager = DatabaseManager.getInstance();

        // Встановлюємо системний вигляд інтерфейсу для кращого вигляду
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            System.out.println("Системний вигляд інтерфейсу встановлено");
        } catch (Exception e) {
            System.err.println("Не вдалося встановити системний вигляд: " + e.getMessage());
        }

        // Запускаємо GUI в потоці обробки подій Swing
        SwingUtilities.invokeLater(() -> {
            System.out.println("Запуск графічного інтерфейсу...");
            new LoginFrame();
        });

        // Додаємо hook для коректного закриття бази даних при виході
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Закриття програми...");
            dbManager.closeConnection();
            System.out.println("До побачення!");
        }));
    }
}
