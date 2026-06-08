package view;

import database.DatabaseManager;
import java.awt.*;
import java.util.List;
import java.util.Random;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.GameRecord;

/**
 * Клас RecordsFrame представляє вікно з таблицею рекордів
 * Показує топ-10 результатів за кількістю ходів та за часом
 */
public class RecordsFrame extends JDialog {
    // Менеджер бази даних
    private DatabaseManager dbManager;

    // Компоненти інтерфейсу
    private JTabbedPane tabbedPane;
    private JTable movesTable;
    private JTable timeTable;

    /**
     * Конструктор створює вікно рекордів
     * @param parent батьківське вікно
     */
    public RecordsFrame(JFrame parent) {
        super(parent, "Таблиця рекордів", true);
        this.dbManager = DatabaseManager.getInstance();

        // Налаштування вікна
        setSize(600, 400);
        setLocationRelativeTo(parent);
        setResizable(false);

        // Створюємо інтерфейс
        initComponents();

        // Запускаємо анімацію появи
        animateShowing(parent);

        setVisible(true);
    }

    /**
     * Створює ефект плавної появи вікна (випливання знизу вгору)
     */
    private void animateShowing(JFrame parent) {
        final Point targetLocation = getLocation();
        final int startY = targetLocation.y + 40; // Починаємо на 40 пікселів нижче
        setLocation(targetLocation.x, startY);

        Timer animTimer = new Timer(10, null);
        animTimer.addActionListener(new java.awt.event.ActionListener() {
            int currentY = startY;
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (currentY <= targetLocation.y) {
                    setLocation(targetLocation);
                    ((Timer)e.getSource()).stop();
                } else {
                    currentY -= 2; // Швидкість підйому
                    setLocation(targetLocation.x, currentY);
                }
            }
        });
        animTimer.start();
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
                
                Color color1 = new Color(15, 12, 41);
                Color color3 = new Color(36, 36, 62);
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, getHeight(), color3);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                Random starRnd = new Random(42);
                for (int i = 0; i < 50; i++) {
                    int x = starRnd.nextInt(getWidth());
                    int y = starRnd.nextInt(getHeight());
                    double flicker = Math.sin(System.currentTimeMillis() / 450.0 + i) * 0.5 + 0.5;
                    g2d.setColor(new Color(255, 255, 255, (int)(flicker * 150)));
                    g2d.fillOval(x, y, 1, 1);
                }
            }
        };
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Заголовок
        JLabel titleLabel = new JLabel("Таблиця рекордів", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Панель з вкладками
        tabbedPane = new JTabbedPane();
        tabbedPane.setOpaque(false);
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabbedPane.setBackground(new Color(15, 12, 41)); // Колір неактивних вкладок
        tabbedPane.setForeground(new Color(52, 152, 219)); // Колір тексту

        // Вкладка "За кількістю ходів"
        JPanel movesPanel = createRecordsPanel(true);
        tabbedPane.addTab("За ходами", movesPanel);

        // Вкладка "За часом"
        JPanel timePanel = createRecordsPanel(false);
        tabbedPane.addTab("За часом", timePanel);

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // Кнопка закриття
        RoundedButton closeButton = new RoundedButton("Закрити");
        closeButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        closeButton.setBackground(new Color(247, 82, 82));
        closeButton.setForeground(Color.WHITE);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.setPreferredSize(new Dimension(120, 38));
        closeButton.addActionListener(e -> dispose());

        // Ефект наведення
        closeButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                closeButton.setBackground(new Color(220, 60, 60));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                closeButton.setBackground(new Color(247, 82, 82));
            }
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(closeButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
        
        // Анімація зірок
        new Timer(50, e -> mainPanel.repaint()).start();
    }

    /**
     * Створює панель з таблицею рекордів
     * @param byMoves true для сортування за ходами, false для сортування за часом
     * @return панель з таблицею
     */
    private JPanel createRecordsPanel(boolean byMoves) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setOpaque(false);

        // Назви колонок таблиці
        String[] columnNames = {"#", "Гравець", "Ходів", "Час", "Дата"};

        // Модель таблиці (незмінна)
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Всі клітинки незмінні
            }
        };

        // Створюємо таблицю
        JTable table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(28);

        // Налаштування заголовка таблиці (Header) з примусовим стилем для обходу системних тем
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBackground(new Color(41, 128, 185)); // Насичений синій колір
                setForeground(Color.WHITE);             // Білий текст
                setFont(new Font("Segoe UI", Font.BOLD, 13));
                setHorizontalAlignment(JLabel.CENTER);
                setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(255, 255, 255, 50)));
                return this;
            }
        });
        table.getTableHeader().setReorderingAllowed(false);
        table.setGridColor(new Color(255, 255, 255, 30));
        table.setBackground(new Color(20, 20, 45)); // Темно-синій фон для надійності
        table.setOpaque(true);
        table.setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(52, 152, 219, 100));
        table.setSelectionForeground(Color.WHITE);
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));
        table.setFillsViewportHeight(true);

        // Вирівнювання тексту по центру
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                setForeground(Color.WHITE); // Примусово білий текст
                return this;
            }
        };
        
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Встановлюємо ширину колонок
        table.getColumnModel().getColumn(0).setPreferredWidth(50);  // Місце
        table.getColumnModel().getColumn(1).setPreferredWidth(150); // Гравець
        table.getColumnModel().getColumn(2).setPreferredWidth(80);  // Ходів
        table.getColumnModel().getColumn(3).setPreferredWidth(80);  // Час
        table.getColumnModel().getColumn(4).setPreferredWidth(150); // Дата

        // Завантажуємо дані з бази
        List<GameRecord> records;
        if (byMoves) {
            records = dbManager.getTopRecordsByMoves();
            movesTable = table;
        } else {
            records = dbManager.getTopRecordsByTime();
            timeTable = table;
        }

        // Заповнюємо таблицю даними
        int place = 1;
        for (GameRecord record : records) {
            Object[] row = {
                String.valueOf(place),
                record.getUsername(),
                record.getMoves(),
                record.getFormattedTime(),
                formatDate(record.getCompletedAt().toString())
            };
            tableModel.addRow(row);
            place++;
        }

        // Якщо немає рекордів
        if (records.isEmpty()) {
            JLabel emptyLabel = new JLabel("Рекордів поки немає", SwingConstants.CENTER);
            emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 16));
            emptyLabel.setForeground(new Color(130, 143, 156));
            panel.add(emptyLabel, BorderLayout.CENTER);
        } else {
            // Додаємо таблицю в ScrollPane
            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setOpaque(false); // Важливо: прибираємо білий фон
            scrollPane.getViewport().setOpaque(false);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());
            scrollPane.getViewport().setBackground(new Color(0,0,0,0)); // Повна прозорість
            panel.add(scrollPane, BorderLayout.CENTER);
        }

        return panel;
    }

    /**
     * Форматує дату для відображення
     * @param dateString рядок з датою
     * @return відформатована дата
     */
    private String formatDate(String dateString) {
        // Формат: "2026-05-03 12:30:45.0" -> "03.05.2026 12:30"
        try {
            String[] parts = dateString.split(" ");
            String[] dateParts = parts[0].split("-");
            String[] timeParts = parts[1].split(":");

            String day = dateParts[2];
            String month = dateParts[1];
            String year = dateParts[0];
            String hour = timeParts[0];
            String minute = timeParts[1];

            return String.format("%s.%s.%s %s:%s", day, month, year, hour, minute);
        } catch (Exception e) {
            return dateString;
        }
    }
}
