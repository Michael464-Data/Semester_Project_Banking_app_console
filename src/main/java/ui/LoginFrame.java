package ui;

import model.Customer;
import service.AccountService;
import service.AuthService;
import util.BankException;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class LoginFrame extends JFrame {
    private final AuthService auth = new AuthService();
    private final AccountService accounts = new AccountService();

    private final JTextField usernameField = new JTextField();
    private final JPasswordField pinField = new JPasswordField();


    public LoginFrame() {
        setTitle("Banking App");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Remove the default Java icon
        setIconImage(new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB));

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(buildBrandPanel());
        root.add(buildFormPanel());
        setContentPane(root);

        setSize(880, 540);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private JPanel buildBrandPanel() {
        JPanel p = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.antialias(g2);
                g2.setPaint(new GradientPaint(0, 0, Theme.PRIMARY, getWidth(), getHeight(), Theme.PRIMARY_DARK));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 16));
                g2.fillOval(-90, getHeight() - 220, 320, 320);
                g2.fillOval(getWidth() - 170, -110, 280, 280);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);

        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel(Icons.badge(Icons.Kind.BANK, 92, new Color(255, 255, 255, 40), Color.WHITE));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel name = Theme.label("Banking App", Font.BOLD, 32, Color.WHITE);
        name.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel tag = Theme.label("Simple, secure everyday banking", Font.PLAIN, 15, Theme.PRIMARY_SOFT_TEXT);
        tag.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel features = new JPanel();
        features.setOpaque(false);
        features.setLayout(new BoxLayout(features, BoxLayout.Y_AXIS));
        features.setAlignmentX(Component.CENTER_ALIGNMENT);
        features.add(feature(Icons.Kind.DEPOSIT, "Deposit and withdraw anytime"));
        features.add(Box.createVerticalStrut(14));
        features.add(feature(Icons.Kind.TRANSFER, "Transfer to any account"));
        features.add(Box.createVerticalStrut(14));
        features.add(feature(Icons.Kind.HISTORY, "See every transaction"));

        col.add(logo);
        col.add(Box.createVerticalStrut(22));
        col.add(name);
        col.add(Box.createVerticalStrut(8));
        col.add(tag);
        col.add(Box.createVerticalStrut(44));
        col.add(features);
        p.add(col);
        return p;
    }

    private JLabel feature(Icons.Kind kind, String text) {
        JLabel l = new JLabel(text, new Icons(kind, 20, Color.WHITE), SwingConstants.LEFT);
        l.setIconTextGap(12);
        l.setFont(Theme.font(Font.PLAIN, 14));
        l.setForeground(Color.WHITE);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JPanel buildFormPanel() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(Theme.BG);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setPreferredSize(new Dimension(320, 390));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridy = 0; g.insets = new Insets(0, 0, 4, 0);
        form.add(Theme.label("Welcome back", Font.BOLD, 28, Theme.TEXT), g);
        g.gridy = 1; g.insets = new Insets(0, 0, 24, 0);
        form.add(Theme.label("Log in to your account", Font.PLAIN, 14, Theme.MUTED), g);

        g.gridy = 2; g.insets = new Insets(0, 0, 6, 0);
        form.add(Theme.fieldLabel("USERNAME"), g);
        g.gridy = 3; g.insets = new Insets(0, 0, 14, 0);
        form.add(new FieldPanel(Icons.Kind.USER, usernameField), g);

        g.gridy = 4; g.insets = new Insets(0, 0, 6, 0);
        form.add(Theme.fieldLabel("PIN"), g);
        g.gridy = 5; g.insets = new Insets(0, 0, 22, 0);
        form.add(new FieldPanel(Icons.Kind.LOCK, pinField), g);

        RoundedButton loginBtn = Theme.primaryButton("Log in");
        RoundedButton registerBtn = Theme.secondaryButton("Create an account");
        g.gridy = 6; g.insets = new Insets(0, 0, 10, 0);
        form.add(loginBtn, g);
        g.gridy = 7; g.insets = new Insets(0, 0, 0, 0);
        form.add(registerBtn, g);

        loginBtn.addActionListener(e -> doLogin());
        registerBtn.addActionListener(e -> new RegisterDialog(this).setVisible(true));
        getRootPane().setDefaultButton(loginBtn);

        outer.add(form);
        return outer;
    }

    private void doLogin() {
        try {
            Customer c = auth.login(usernameField.getText(), new String(pinField.getPassword()));
            if (c == null) {
                JOptionPane.showMessageDialog(this, "Wrong username or PIN.",
                        "Can't log in", JOptionPane.WARNING_MESSAGE);
                pinField.setText("");
                return;
            }
            int accountId = accounts.getAccountIdForCustomer(c.getId());
            new DashboardFrame(c, accountId).setVisible(true);
            dispose();
        } catch (BankException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Can't log in", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Database problem: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
