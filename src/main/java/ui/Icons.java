package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

// Vector icons drawn with Java2D on a 24x24 grid, so no image files are needed.
public class Icons implements Icon {
    public enum Kind {
        BANK, USER, LOCK, HOME, DEPOSIT, WITHDRAW, TRANSFER, HISTORY, LOGOUT, WALLET, ARROW_UP, ARROW_DOWN
    }

    private final Kind kind;
    private final int size;
    private final Color color;

    public Icons(Kind kind, int size, Color color) {
        this.kind = kind;
        this.size = size;
        this.color = color;
    }

    // A filled circle with an icon centered inside it
    public static Icon badge(Kind kind, int diameter, Color circleColor, Color iconColor) {
        Icon inner = new Icons(kind, diameter / 2, iconColor);
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.antialias(g2);
                g2.setColor(circleColor);
                g2.fillOval(x, y, diameter - 1, diameter - 1);
                g2.dispose();
                inner.paintIcon(c, g, x + diameter / 4, y + diameter / 4);
            }

            @Override
            public int getIconWidth() { return diameter; }

            @Override
            public int getIconHeight() { return diameter; }
        };
    }

    @Override
    public int getIconWidth() { return size; }

    @Override
    public int getIconHeight() { return size; }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        g2.translate(x, y);
        double s = size / 24.0;
        g2.scale(s, s);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (kind) {
            case BANK -> {
                poly(g2, true, 3, 9, 12, 3, 21, 9);
                for (int cx : new int[]{6, 10, 14, 18}) line(g2, cx, 11, cx, 17);
                line(g2, 3, 20, 21, 20);
            }
            case USER -> {
                g2.draw(new Ellipse2D.Double(8, 4, 8, 8));
                g2.draw(new Arc2D.Double(4, 14, 16, 14, 0, 180, Arc2D.OPEN));
            }
            case LOCK -> {
                g2.draw(new RoundRectangle2D.Double(5, 11, 14, 10, 4, 4));
                g2.draw(new Arc2D.Double(8, 3, 8, 10, 0, 180, Arc2D.OPEN));
                line(g2, 8, 8, 8, 11);
                line(g2, 16, 8, 16, 11);
                g2.fill(new Ellipse2D.Double(11, 14.5, 2, 2));
            }
            case HOME -> {
                poly(g2, false, 3, 11, 12, 3, 21, 11);
                poly(g2, false, 5, 10, 5, 20, 19, 20, 19, 10);
                g2.draw(new Rectangle2D.Double(10, 14, 4, 6));
            }
            case DEPOSIT -> {
                line(g2, 12, 3, 12, 14);
                poly(g2, false, 7, 9, 12, 14, 17, 9);
                poly(g2, false, 4, 15, 4, 20, 20, 20, 20, 15);
            }
            case WITHDRAW -> {
                line(g2, 12, 15, 12, 4);
                poly(g2, false, 7, 9, 12, 4, 17, 9);
                poly(g2, false, 4, 15, 4, 20, 20, 20, 20, 15);
            }
            case TRANSFER -> {
                line(g2, 4, 8, 20, 8);
                poly(g2, false, 16, 4, 20, 8, 16, 12);
                line(g2, 20, 16, 4, 16);
                poly(g2, false, 8, 12, 4, 16, 8, 20);
            }
            case HISTORY -> {
                g2.draw(new Ellipse2D.Double(3, 3, 18, 18));
                poly(g2, false, 12, 7, 12, 12, 16, 14);
            }
            case LOGOUT -> {
                poly(g2, false, 10, 4, 5, 4, 5, 20, 10, 20);
                line(g2, 10, 12, 20, 12);
                poly(g2, false, 16, 8, 20, 12, 16, 16);
            }
            case WALLET -> {
                g2.draw(new RoundRectangle2D.Double(3, 6, 18, 14, 4, 4));
                line(g2, 3, 10, 21, 10);
                g2.fill(new Ellipse2D.Double(15.5, 13.5, 2.4, 2.4));
            }
            case ARROW_UP -> {
                line(g2, 12, 19, 12, 5);
                poly(g2, false, 6, 11, 12, 5, 18, 11);
            }
            case ARROW_DOWN -> {
                line(g2, 12, 5, 12, 19);
                poly(g2, false, 6, 13, 12, 19, 18, 13);
            }
        }
        g2.dispose();
    }

    private static void line(Graphics2D g2, double x1, double y1, double x2, double y2) {
        g2.draw(new Line2D.Double(x1, y1, x2, y2));
    }

    private static void poly(Graphics2D g2, boolean close, double... pts) {
        Path2D.Double p = new Path2D.Double();
        p.moveTo(pts[0], pts[1]);
        for (int i = 2; i < pts.length; i += 2) p.lineTo(pts[i], pts[i + 1]);
        if (close) p.closePath();
        g2.draw(p);
    }
}
