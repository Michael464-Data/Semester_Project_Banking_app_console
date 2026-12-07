package ui;

import javax.swing.*;
import java.awt.*;

public final class Theme {
    public static final Color PRIMARY = new Color(0x0F6E56);
    public static final Color PRIMARY_HOVER = new Color(0x0B5A47);
    public static final Color PRIMARY_DARK = new Color(0x0A4D3C);
    public static final Color PRIMARY_TINT = new Color(0xDDF3E8);
    public static final Color PRIMARY_SOFT_TEXT = new Color(0xBFE8D9);
    public static final Color BG = new Color(0xF4F7F5);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(0xD9E2DD);
    public static final Color TEXT = new Color(0x1B2A24);
    public static final Color MUTED = new Color(0x5E6E66);
    public static final Color GREEN = new Color(0x0F6E56);
    public static final Color GREEN_BG = new Color(0xE1F5EE);
    public static final Color RED = new Color(0xA32D2D);
    public static final Color RED_BG = new Color(0xFCEBEB);

    private Theme() {}

    public static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    public static JLabel label(String text, int style, int size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    public static JLabel fieldLabel(String text) {
        return label(text, Font.BOLD, 12, MUTED);
    }

    public static RoundedButton primaryButton(String text) {
        return new RoundedButton(text, PRIMARY, PRIMARY_HOVER, Color.WHITE, null);
    }

    public static RoundedButton secondaryButton(String text) {
        return new RoundedButton(text, Color.WHITE, PRIMARY_TINT, PRIMARY, BORDER);
    }

    public static void antialias(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    // A white rounded panel with a thin border, used for the content blocks
    public static class Card extends JPanel {
        public Card(LayoutManager layout) {
            super(layout);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            antialias(g2);
            g2.setColor(CARD);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            g2.setColor(BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
