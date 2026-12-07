package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// A button that paints its own rounded background, so it looks the same on any Look and Feel.
public class RoundedButton extends JButton {
    private Color bg;
    private Color hoverBg;
    private final Color borderColor;
    private final int radius = 12;
    private boolean over;

    public RoundedButton(String text, Color bg, Color hoverBg, Color fg, Color borderColor) {
        super(text);
        this.bg = bg;
        this.hoverBg = hoverBg;
        this.borderColor = borderColor;
        setForeground(fg);
        setFont(Theme.font(Font.BOLD, 14));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(11, 16, 11, 16));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { over = true; repaint(); }

            @Override
            public void mouseExited(MouseEvent e) { over = false; repaint(); }
        });
    }

    public void setColors(Color bg, Color hoverBg, Color fg) {
        this.bg = bg;
        this.hoverBg = hoverBg;
        setForeground(fg);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        Color fill = over ? hoverBg : bg;
        if (fill != null) {
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius * 2, radius * 2);
        }
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius * 2, radius * 2);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
