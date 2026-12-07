package ui;

import service.AuthService;
import util.BankException;

import javax.swing.*;
import java.awt.*;

public class RegisterDialog extends JDialog {
    private final AuthService auth = new AuthService();

    private final JTextField nameField = new JTextField();
    private final JTextField usernameField = new JTextField();
    private final JPasswordField pinField = new JPasswordField();
    private final JPasswordField confirmField = new JPasswordField();

    public RegisterDialog(Frame owner) {
        super(owner, "Create an account", true);

        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(Theme.BG);
        outer.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setPreferredSize(new Dimension(320, 470));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridy = 0; g.insets = new Insets(0, 0, 4, 0);
        form.add(Theme.label("Create an account", Font.BOLD, 24, Theme.TEXT), g);
        g.gridy = 1; g.insets = new Insets(0, 0, 20, 0);
        form.add(Theme.label("It only takes a minute", Font.PLAIN, 14, Theme.MUTED), g);

        addField(form, g, 2, "FULL NAME", Icons.Kind.USER, nameField);
        addField(form, g, 4, "USERNAME", Icons.Kind.USER, usernameField);
        addField(form, g, 6, "PIN (4 TO 6 DIGITS)", Icons.Kind.LOCK, pinField);
        addField(form, g, 8, "CONFIRM PIN", Icons.Kind.LOCK, confirmField);

        RoundedButton create = Theme.primaryButton("Create account");
        g.gridy = 10; g.insets = new Insets(10, 0, 0, 0);
        form.add(create, g);

        create.addActionListener(e -> submit());
        getRootPane().setDefaultButton(create);

        outer.add(form);
        setContentPane(outer);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void addField(JPanel form, GridBagConstraints g, int row, String label,
                          Icons.Kind icon, JTextField field) {
        g.gridy = row; g.insets = new Insets(0, 0, 6, 0);
        form.add(Theme.fieldLabel(label), g);
        g.gridy = row + 1; g.insets = new Insets(0, 0, 12, 0);
        form.add(new FieldPanel(icon, field), g);
    }

    private void submit() {
        String pin = new String(pinField.getPassword());
        String confirm = new String(confirmField.getPassword());
        try {
            if (!pin.equals(confirm)) throw new BankException("The PINs don't match.");
            auth.register(nameField.getText(), usernameField.getText(), pin);
            JOptionPane.showMessageDialog(this, "Your account is ready. You can log in now.",
                    "Account created", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (BankException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Can't create account",
                    JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Database problem: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
