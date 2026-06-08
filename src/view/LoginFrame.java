package view;

import database.DatabaseManager;
import java.awt.*;
import java.util.Random;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.User;

/**
 * Клас LoginFrame представляє вікно входу користувача
 * Простий вхід тільки по імені без пароля
 */
public class LoginFrame extends JFrame {
    // Космічна кольорова палітра
    private static final Color PRIMARY_COLOR = new Color(52, 152, 219, 170);
    private static final Color TEXT_COLOR = Color.WHITE;
    private static final Color LIGHT_TEXT_COLOR = new Color(200, 200, 200);

    // Компоненти інтерфейсу
    private JTextField usernameField;
    private JButton enterButton;

    // Менеджер бази даних
    private DatabaseManager dbManager;

    /**
     * Конструктор створює вікно входу
     */
    public LoginFrame() {
        // Ініціалізуємо менеджер бази даних
        dbManager = DatabaseManager.getInstance();

        // Налаштування вікна
        setTitle("П'ятнашки - Вхід");
        setSize(500, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Повне закриття програми
        setLocationRelativeTo(null);
        setResizable(false);

        // Створюємо інтерфейс
        initComponents();

        setVisible(true);
    }

    /**
     * Ініціалізує компоненти інтерфейсу
     */
    private void initComponents() {
        // Головна панель
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Космічний градієнт: від темно-синього до глибокого фіолетового
                Color color1 = new Color(15, 12, 41);
                Color color2 = new Color(48, 43, 99);
                Color color3 = new Color(36, 36, 62);
                
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, getHeight(), color3);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Малюємо зірочки, що миготять
                Random starRnd = new Random(42); // Фіксований seed, щоб зірки не стрибали
                for (int i = 0; i < 70; i++) {
                    int x = starRnd.nextInt(getWidth());
                    int y = starRnd.nextInt(getHeight());
                    // Обчислюємо яскравість на основі часу для ефекту миготіння
                    double flicker = Math.sin(System.currentTimeMillis() / 400.0 + i) * 0.5 + 0.5;
                    int alpha = (int) (flicker * 200);
                    g2d.setColor(new Color(255, 255, 255, alpha));
                    int size = (i % 7 == 0) ? 2 : 1;
                    g2d.fillOval(x, y, size, size);
                }
            }
        };
        mainPanel.setLayout(null); // Використовуємо абсолютне позиціонування
        mainPanel.setBorder(new EmptyBorder(30, 50, 30, 50));

        // Заголовок
        JLabel titleLabel = new JLabel("Гра П'ятнашки", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setBounds(50, 60, 400, 40);

        // Підзаголовок
        JLabel subtitleLabel = new JLabel("Введіть своє ім'я", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(LIGHT_TEXT_COLOR);
        subtitleLabel.setBounds(50, 105, 400, 25);

        // Мітка для поля
        JLabel usernameLabel = new JLabel("Ваше ім'я:");
        usernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameLabel.setForeground(TEXT_COLOR);
        usernameLabel.setBounds(50, 170, 400, 25);

        // Поле вводу імені
        usernameField = new JTextField();
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        usernameField.setBounds(50, 200, 400, 50);
        usernameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 2),
            new EmptyBorder(10, 15, 10, 15)
        ));
        usernameField.setBackground(Color.WHITE);
        usernameField.setForeground(new Color(44, 62, 80)); // Темний колір для тексту на білому фоні
        usernameField.setHorizontalAlignment(JTextField.CENTER);

        // Кнопка входу
        enterButton = new RoundedButton("Грати");
        enterButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        enterButton.setBackground(PRIMARY_COLOR);
        enterButton.setForeground(Color.WHITE);
        enterButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        enterButton.setBounds(50, 280, 400, 55);
        enterButton.addActionListener(e -> handleLogin());

        // Ефект наведення
        enterButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                enterButton.setBackground(PRIMARY_COLOR.darker());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                enterButton.setBackground(PRIMARY_COLOR);
            }
        });

        // Додаємо всі компоненти
        mainPanel.add(titleLabel);
        mainPanel.add(subtitleLabel);
        mainPanel.add(usernameLabel);
        mainPanel.add(usernameField);
        mainPanel.add(enterButton);

        add(mainPanel);

        // Дозволяємо вхід по Enter
        usernameField.addActionListener(e -> enterButton.doClick());

        // Фокус на поле вводу
        usernameField.requestFocusInWindow();
        
        // Запускаємо таймер для анімації миготіння зірок
        new Timer(50, e -> mainPanel.repaint()).start();
    }

    /**
     * Налаштовує кольори діалогових вікон під космічну тему
     */
    private void setupDialogTheme() {
        Color darkBlue = new Color(36, 36, 62);
        UIManager.put("OptionPane.background", darkBlue);
        UIManager.put("Panel.background", darkBlue);
        UIManager.put("OptionPane.messageForeground", Color.WHITE);
        UIManager.put("Button.foreground", new Color(15, 12, 41)); 
        UIManager.put("Button.background", PRIMARY_COLOR);
        UIManager.put("Button.opaque", true);
        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 14));
    }

    /**
     * Обробка логіки входу
     */
    private void handleLogin() {
        setupDialogTheme(); // Застосовуємо тему перед показом повідомлень
        String username = usernameField.getText().trim();

        // Перевірка на порожнє поле
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Будь ласка, введіть своє ім'я!",
                "Помилка",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // Перевірка мінімальної довжини
        if (username.length() < 2) {
            JOptionPane.showMessageDialog(
                this,
                "Ім'я має містити мінімум 2 символи!",
                "Помилка",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // Спробуємо увійти
        User user = dbManager.loginUser(username);

        // Якщо користувача не знайдено - створюємо нового
        if (user == null) {
            User newUser = new User(username);
            boolean success = dbManager.registerUser(newUser);

            if (success) {
                // Після реєстрації входимо
                user = dbManager.loginUser(username);
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Помилка створення користувача!",
                    "Помилка",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }
        }

        // Відкриваємо гру
        if (user != null) {
            dispose();
            new GameFrame(user);
        }
    }

    /**
     * Точка входу в програму
     */
    public static void main(String[] args) {
        // Встановлюємо системний вигляд інтерфейсу
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Запускаємо GUI в потоці обробки подій
        SwingUtilities.invokeLater(() -> new LoginFrame());
    }
}
