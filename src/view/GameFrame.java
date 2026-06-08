package view;

import model.User;
import model.GameBoard;
import model.GameStats;
import model.GameRecord;
import database.DatabaseManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Клас GameFrame представляє головне вікно гри П'ятнашки
 * Містить ігрове поле, статистику та елементи управління
 * Оновлений дизайн з сучасним інтерфейсом
 */
public class GameFrame extends JFrame {
    // Розмір кнопки плитки в пікселях
    private static final int TILE_SIZE = 100;

    // Сучасна кольорова палітра
    private static final Color TILE_COLOR = new Color(52, 152, 219, 180);
    private static final Color TILE_HOVER_COLOR = new Color(41, 128, 185);
    private static final Color EMPTY_COLOR = new Color(255, 255, 255, 30);
    private static final Color TEXT_COLOR = Color.WHITE;
    private static final Color SECONDARY_TEXT_COLOR = new Color(200, 200, 200);
    private static final Color ACCENT_COLOR = new Color(46, 204, 113);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color WARNING_COLOR = new Color(241, 196, 15, 200);

    // Модель гри
    private GameBoard gameBoard;
    private GameStats gameStats;
    private User currentUser;
    private DatabaseManager dbManager;

    // Компоненти інтерфейсу
    private JButton[][] tileButtons;
    private JLabel movesLabel;
    private JLabel timeLabel;
    private JButton newGameButton;
    private JButton recordsButton;
    private JButton logoutButton;
    private Timer gameTimer;

    // Параметри анімації конфетті
    private List<Particle> confetti = new ArrayList<>();
    private boolean isCelebrating = false;

    /**
     * Конструктор створює головне вікно гри
     * @param user поточний авторизований користувач
     */
    public GameFrame(User user) {
        this.currentUser = user;
        this.dbManager = DatabaseManager.getInstance();
        this.gameBoard = new GameBoard();
        this.gameStats = new GameStats();

        // Налаштування вікна
        setTitle("П'ятнашки - " + user.getUsername());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // Створюємо інтерфейс
        initComponents();

        // Запускаємо таймер для оновлення часу
        startGameTimer();

        pack();
        setLocationRelativeTo(null);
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
                
                // Космічний градієнт
                Color color1 = new Color(15, 12, 41);
                Color color3 = new Color(36, 36, 62);
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, getHeight(), color3);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Зірки
                Random starRnd = new Random(42);
                for (int i = 0; i < 80; i++) {
                    int x = starRnd.nextInt(getWidth());
                    int y = starRnd.nextInt(getHeight());
                    double flicker = Math.sin(System.currentTimeMillis() / 400.0 + i) * 0.5 + 0.5;
                    g2d.setColor(new Color(255, 255, 255, (int)(flicker * 180)));
                    g2d.fillOval(x, y, i % 5 == 0 ? 2 : 1, i % 5 == 0 ? 2 : 1);
                }

                // Малюємо конфетті, якщо гравець виграв
                if (isCelebrating) {
                    for (int i = 0; i < confetti.size(); i++) {
                        confetti.get(i).update();
                        confetti.get(i).draw(g2d);
                    }
                }
            }
        };
        mainPanel.setLayout(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Верхня панель з інформацією
        JPanel topPanel = createTopPanel();
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Ігрове поле
        JPanel gamePanel = createGamePanel();
        mainPanel.add(gamePanel, BorderLayout.CENTER);

        // Нижня панель з кнопками
        JPanel bottomPanel = createBottomPanel();
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
        
        // Анімація зірок
        new Timer(50, e -> mainPanel.repaint()).start();
    }

    /**
     * Створює верхню панель з інформацією про гравця та статистику
     * @return панель з інформацією
     */
    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BorderLayout(10, 10));
        topPanel.setOpaque(false);

        // Панель з ім'ям користувача
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        userPanel.setOpaque(false);
        JLabel userLabel = new JLabel("Гравець: " + currentUser.getUsername());
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        userLabel.setForeground(TEXT_COLOR);
        userPanel.add(userLabel);

        // Панель зі статистикою
        JPanel statsPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        statsPanel.setOpaque(false);

        // Панель для ходів
        JPanel movesPanel = createStatPanel("Ходів", "0", ACCENT_COLOR);
        movesLabel = (JLabel) ((JPanel) movesPanel.getComponent(1)).getComponent(0);

        // Панель для часу
        JPanel timePanel = createStatPanel("Час", "00:00", WARNING_COLOR);
        timeLabel = (JLabel) ((JPanel) timePanel.getComponent(1)).getComponent(0);

        statsPanel.add(movesPanel);
        statsPanel.add(timePanel);

        topPanel.add(userPanel, BorderLayout.NORTH);
        topPanel.add(statsPanel, BorderLayout.CENTER);

        return topPanel;
    }

    /**
     * Створює панель статистики з іконкою та значенням
     */
    private JPanel createStatPanel(String label, String value, Color accentColor) {
        // Використовуємо кастомну панель для коректного малювання напівпрозорого фону
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(255, 255, 255, 25)); // Скляний фон
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2d.setColor(new Color(255, 255, 255, 40)); // Рамка
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
                g2d.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setLayout(new BorderLayout(10, 5));
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel(label);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(SECONDARY_TEXT_COLOR);

        JPanel valuePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        valuePanel.setOpaque(false);
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(accentColor);
        valuePanel.add(valueLabel);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(valuePanel, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Створює панель з ігровим полем (кнопки-плитки)
     * @return панель з ігровим полем
     */
    private JPanel createGamePanel() {
        JPanel gamePanel = new JPanel();
        gamePanel.setLayout(new GridLayout(4, 4, 8, 8));
        gamePanel.setOpaque(false);
        gamePanel.setBorder(new EmptyBorder(10, 0, 10, 0));

        // Ініціалізуємо масив кнопок
        tileButtons = new JButton[4][4];

        // Створюємо кнопки для кожної плитки
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                RoundedButton button = new RoundedButton();
                button.setPreferredSize(new Dimension(TILE_SIZE, TILE_SIZE));
                button.setFont(new Font("Segoe UI", Font.BOLD, 36));
                button.setCursor(new Cursor(Cursor.HAND_CURSOR));

                // Зберігаємо координати в кнопці
                final int r = row;
                final int c = col;

                // Обробник натискання на плитку
                button.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        handleTileClick(r, c);
                    }
                });

                tileButtons[row][col] = button;
                gamePanel.add(button);
            }
        }

        // Оновлюємо відображення поля
        updateBoard();

        return gamePanel;
    }

    /**
     * Створює нижню панель з кнопками управління
     * @return панель з кнопками
     */
    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new GridLayout(1, 3, 15, 0));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        // Кнопка нової гри
        newGameButton = createStyledButton("Нова гра", ACCENT_COLOR, 150);
        newGameButton.addActionListener(e -> startNewGame());

        // Кнопка рекордів
        recordsButton = createStyledButton("Рекорди", WARNING_COLOR, 140);
        recordsButton.addActionListener(e -> showRecords());

        // Кнопка виходу
        logoutButton = createStyledButton("Вихід", DANGER_COLOR, 140);
        logoutButton.addActionListener(e -> logout());

        bottomPanel.add(newGameButton);
        bottomPanel.add(recordsButton);
        bottomPanel.add(logoutButton);

        return bottomPanel;
    }

    /**
     * Створює стилізовану кнопку
     */
    private RoundedButton createStyledButton(String text, Color bgColor, int width) {
        RoundedButton button = new RoundedButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(width, 45));

        return button;
    }

    /**
     * Оновлює відображення ігрового поля
     */
    private void updateBoard() {
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                int value = gameBoard.getTile(row, col);
                RoundedButton button = (RoundedButton) tileButtons[row][col];

                if (value == 0) {
                    // Порожня клітинка
                    button.setText("");
                    button.setBackground(EMPTY_COLOR);
                    button.setEnabled(false);
                    button.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                } else {
                    // Плитка з числом
                    button.setText(String.valueOf(value));
                    button.setBackground(TILE_COLOR);
                    button.setForeground(Color.WHITE);
                    button.setEnabled(true);
                    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
                }
            }
        }
    }

    /**
     * Обробляє натискання на плитку
     * @param row рядок плитки
     * @param col колонка плитки
     */
    private void handleTileClick(int row, int col) {
        // Спробуємо перемістити плитку
        boolean moved = gameBoard.moveTile(row, col);

        if (moved) {
            // Якщо переміщення успішне - оновлюємо статистику
            gameStats.incrementMoves();
            updateStats();
            updateBoard();

            // Перевіряємо, чи гравець виграв
            if (gameBoard.isWin()) {
                handleWin();
            }
        }
    }

    /**
     * Обробляє виграш гравця
     */
    private void handleWin() {
        // Зупиняємо таймер та гру
        gameTimer.stop();
        gameStats.endGame();

        // Запускаємо анімацію свята
        isCelebrating = true;
        confetti.clear();
        for (int i = 0; i < 100; i++) {
            confetti.add(new Particle(getWidth(), getHeight()));
        }

        // Налаштовуємо тему для діалогових вікон
        setupDialogTheme();

        // Створюємо красиве повідомлення про перемогу
        JPanel messagePanel = new JPanel();
        messagePanel.setLayout(new BoxLayout(messagePanel, BoxLayout.Y_AXIS));
        messagePanel.setOpaque(false); // Панель буде прозорою, щоб було видно фон OptionPane
        messagePanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel congrats = new JLabel("Вітаємо! Ви виграли!");
        congrats.setFont(new Font("Segoe UI", Font.BOLD, 22));
        congrats.setForeground(ACCENT_COLOR);
        congrats.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel movesInfo = new JLabel("Ходів: " + gameStats.getMoves());
        movesInfo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        movesInfo.setForeground(TEXT_COLOR);
        movesInfo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel timeInfo = new JLabel("Час: " + gameStats.getFormattedTime());
        timeInfo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        timeInfo.setForeground(TEXT_COLOR);
        timeInfo.setAlignmentX(Component.CENTER_ALIGNMENT);

        messagePanel.add(congrats);
        messagePanel.add(Box.createVerticalStrut(15));
        messagePanel.add(movesInfo);
        messagePanel.add(Box.createVerticalStrut(5));
        messagePanel.add(timeInfo);

        JOptionPane.showMessageDialog(
            this,
            messagePanel,
            "Перемога!",
            JOptionPane.PLAIN_MESSAGE
        );

        // Зберігаємо результат у базу даних
        GameRecord record = new GameRecord(
            currentUser.getId(),
            currentUser.getUsername(),
            gameStats.getMoves(),
            gameStats.getTimeInSeconds()
        );
        dbManager.saveGameRecord(record);

        // Пропонуємо почати нову гру
        int choice = JOptionPane.showConfirmDialog(
            this,
            "Почати нову гру?",
            "Нова гра",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            startNewGame();
        }
    }

    /**
     * Починає нову гру
     */
    private void startNewGame() {
        // Зупиняємо старий таймер
        if (gameTimer != null) {
            gameTimer.stop();
        }

        // Скидаємо гру та статистику
        gameBoard.reset();
        gameStats.reset();
        
        isCelebrating = false;
        confetti.clear();

        // Оновлюємо інтерфейс
        updateBoard();
        updateStats();

        // Запускаємо новий таймер
        startGameTimer();
    }

    /**
     * Запускає таймер для оновлення часу гри
     */
    private void startGameTimer() {
        // Таймер оновлюється кожну секунду
        gameTimer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateStats();
            }
        });
        gameTimer.start();
    }

    /**
     * Оновлює відображення статистики
     */
    private void updateStats() {
        movesLabel.setText(String.valueOf(gameStats.getMoves()));
        timeLabel.setText(gameStats.getFormattedTime());
        
        // Очищуємо білі артефакти, перемальовуючи панелі
        if (movesLabel.getParent() != null) {
            movesLabel.getParent().getParent().repaint();
        }
        if (timeLabel.getParent() != null) {
            timeLabel.getParent().getParent().repaint();
        }
    }

    /**
     * Налаштовує кольори діалогових вікон JOptionPane під космічну тему
     */
    private void setupDialogTheme() {
        Color darkBlue = new Color(36, 36, 62);
        UIManager.put("OptionPane.background", darkBlue);
        UIManager.put("Panel.background", darkBlue);
        UIManager.put("OptionPane.messageForeground", Color.WHITE);
        
        // Встановлюємо темний колір тексту для кнопок (темно-синій), 
        // щоб його було гарантовано видно на світлих кнопках Windows.
        UIManager.put("Button.foreground", new Color(15, 12, 41)); 
        UIManager.put("Button.background", ACCENT_COLOR);
        UIManager.put("Button.opaque", true);
        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 14));
    }

    /**
     * Показує вікно з рекордами
     */
    private void showRecords() {
        new RecordsFrame(this);
    }

    /**
     * Виходить з облікового запису
     */
    private void logout() {
        // Встановлюємо тему перед показом вікна
        setupDialogTheme();

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Ви впевнені, що хочете вийти?",
            "Вихід",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            // Зупиняємо таймер
            if (gameTimer != null) {
                gameTimer.stop();
            }

            // Закриваємо вікно гри та відкриваємо вікно входу
            dispose();
            new LoginFrame();
        }
    }

    /**
     * Внутрішній клас для частинок конфетті
     */
    private class Particle {
        double x, y, vx, vy;
        Color color;
        int size;
        double rotation, vRotation;
        double gravity = 0.2;

        Particle(int screenWidth, int screenHeight) {
            Random rnd = new Random();
            // Початкова точка - центр ігрового поля
            x = screenWidth / 2.0;
            y = screenHeight / 2.0;
            
            // Випадковий напрямок та швидкість вибуху
            double angle = rnd.nextDouble() * Math.PI * 2;
            double speed = rnd.nextDouble() * 12 + 5;
            vx = Math.cos(angle) * speed;
            vy = Math.sin(angle) * speed;
            
            size = rnd.nextInt(8) + 6;
            color = new Color(rnd.nextInt(256), rnd.nextInt(256), rnd.nextInt(256));
            rotation = rnd.nextDouble() * 360;
            vRotation = rnd.nextDouble() * 20 - 10;
        }

        void update() {
            vy += gravity; // Гравітація тягне вниз
            x += vx;
            y += vy;
            rotation += vRotation;
        }

        void draw(Graphics2D g2d) {
            g2d.setColor(color);
            g2d.rotate(Math.toRadians(rotation), x, y);
            g2d.fillRect((int)x, (int)y, size, size);
            g2d.rotate(-Math.toRadians(rotation), x, y);
        }
    }
}
