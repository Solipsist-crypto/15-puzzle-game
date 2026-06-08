package view;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;

/**
 * Клас RoundedButton - це кастомний JButton з округлими кутами та тінями.
 * Він самостійно малює свій фон, текст та тінь, надаючи більш сучасний вигляд.
 */
public class RoundedButton extends JButton {

    private int arcWidth = 15; // Радіус округлення кутів по ширині
    private int arcHeight = 15; // Радіус округлення кутів по висоті
    private Color shadowColor = new Color(0, 0, 0, 50); // Напівпрозорий чорний для тіні
    private int shadowSize = 4; // Розмір тіні (зміщення)
    private boolean isHovered = false;

    /**
     * Конструктор для RoundedButton з текстом.
     * @param text Текст кнопки.
     */
    public RoundedButton(String text) {
        super(text);
        setContentAreaFilled(false); // Не малювати стандартний фон кнопки
        setFocusPainted(false);     // Не малювати рамку фокусу
        setBorderPainted(false);    // Не малювати стандартну рамку
        setCursor(new Cursor(Cursor.HAND_CURSOR)); // Встановити курсор "рука"

        // Додаємо слухача для ефекту світіння
        addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                isHovered = true;
                repaint();
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                isHovered = false;
                repaint();
            }
        });
    }

    /**
     * Конструктор для RoundedButton без тексту.
     */
    public RoundedButton() {
        this("");
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        // Малюємо тінь
        // Тінь трохи менша, коли кнопка натиснута, щоб імітувати заглиблення
        if (!getModel().isPressed()) {
            g2.setColor(shadowColor);
            g2.fill(new RoundRectangle2D.Double(shadowSize, shadowSize, width - shadowSize, height - shadowSize, arcWidth, arcHeight));
        }

        // Малюємо фон кнопки
        g2.setColor(getBackground());
        g2.fill(new RoundRectangle2D.Double(0, 0, width - shadowSize, height - shadowSize, arcWidth, arcHeight));

        // Малюємо світіння (glow) при наведенні
        if (isHovered) {
            g2.setColor(new Color(255, 255, 255, 40));
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new RoundRectangle2D.Double(2, 2, width - shadowSize - 4, height - shadowSize - 4, arcWidth, arcHeight));
        }

        // Малюємо текст
        FontMetrics fm = g2.getFontMetrics();
        int x = (width - fm.stringWidth(getText())) / 2;
        int y = (fm.getAscent() + (height - fm.getAscent() - fm.getDescent()) / 2);
        g2.setColor(getForeground());
        g2.drawString(getText(), x, y);

        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension size = super.getPreferredSize();
        return new Dimension(size.width + shadowSize, size.height + shadowSize);
    }
}