package ui;

import model.Customer;
import model.Transaction;
import model.TransactionType;
import service.AccountService;
import util.BankException;
import util.Money;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DashboardFrame extends JFrame {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");
    private static final String[] COLUMNS = {"Date", "Type", "Amount"};

    private interface Action { void run() throws Exception; }
    private interface Submit { void run(String recipient, BigDecimal amount) throws Exception; }

    private final Customer customer;
    private final int accountId;
    private final AccountService accounts = new AccountService();

    private final JLabel balanceLabel = new JLabel();
    private final JLabel pageTitle = new JLabel();
    private final JLabel pageSubtitle = new JLabel();
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final DefaultTableModel recentModel = newTableModel();
    private final DefaultTableModel historyModel = newTableModel();
    private final Map<String, RoundedButton> navButtons = new HashMap<>();

    public DashboardFrame(Customer customer, int accountId) {
        this.customer = customer;
        this.accountId = accountId;

        setTitle("Banking App - " + customer.getName());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1060, 700);
        setMinimumSize(new Dimension(920, 620));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout());

        add(buildRail(), BorderLayout.WEST);
        add(buildMain(), BorderLayout.CENTER);

        refresh();
        show("overview");
    }

    // ---------- layout ----------

    private JPanel buildRail() {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(Theme.BG);
        wrap.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 0));

        Theme.Card rail = new Theme.Card(new BorderLayout());
        rail.setLayout(new BoxLayout(rail, BoxLayout.Y_AXIS));
        rail.setBorder(BorderFactory.createEmptyBorder(14, 10, 14, 10));

        JLabel logo = new JLabel(Icons.badge(Icons.Kind.BANK, 44, Theme.PRIMARY, Color.WHITE));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        rail.add(logo);
        rail.add(Box.createVerticalStrut(18));

        rail.add(navButton("Overview", Icons.Kind.HOME, "overview"));
        rail.add(Box.createVerticalStrut(8));
        rail.add(navButton("Deposit", Icons.Kind.DEPOSIT, "deposit"));
        rail.add(Box.createVerticalStrut(8));
        rail.add(navButton("Withdraw", Icons.Kind.WITHDRAW, "withdraw"));
        rail.add(Box.createVerticalStrut(8));
        rail.add(navButton("Transfer", Icons.Kind.TRANSFER, "transfer"));
        rail.add(Box.createVerticalStrut(8));
        rail.add(navButton("History", Icons.Kind.HISTORY, "history"));
        rail.add(Box.createVerticalGlue());

        RoundedButton logout = railButton("Log out", Icons.Kind.LOGOUT);
        logout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        rail.add(logout);

        wrap.add(rail, BorderLayout.CENTER);
        return wrap;
    }

    private RoundedButton railButton(String tooltip, Icons.Kind kind) {
        RoundedButton b = new RoundedButton("", null, Theme.BG, Theme.MUTED, null);
        b.putClientProperty("kind", kind);
        b.setIcon(new Icons(kind, 22, Theme.MUTED));
        b.setToolTipText(tooltip);
        b.setBorder(BorderFactory.createEmptyBorder());
        Dimension size = new Dimension(46, 46);
        b.setPreferredSize(size);
        b.setMinimumSize(size);
        b.setMaximumSize(size);
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        return b;
    }

    private RoundedButton navButton(String label, Icons.Kind kind, String card) {
        RoundedButton b = railButton(label, kind);
        b.addActionListener(e -> {
            refresh();
            show(card);
        });
        navButtons.put(card, b);
        return b;
    }

    private JPanel buildMain() {
        JPanel main = new JPanel(new BorderLayout(0, 18));
        main.setBackground(Theme.BG);
        main.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 28));

        pageTitle.setFont(Theme.font(Font.BOLD, 24));
        pageTitle.setForeground(Theme.TEXT);
        pageSubtitle.setFont(Theme.font(Font.PLAIN, 14));
        pageSubtitle.setForeground(Theme.MUTED);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(pageTitle);
        titles.add(Box.createVerticalStrut(2));
        titles.add(pageSubtitle);

        Theme.Card chip = new Theme.Card(new BorderLayout());
        chip.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        chip.add(Theme.label("Account no. " + accountId, Font.PLAIN, 13, Theme.TEXT), BorderLayout.CENTER);
        JPanel chipWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        chipWrap.setOpaque(false);
        chipWrap.add(chip);

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(titles, BorderLayout.WEST);
        head.add(chipWrap, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout(0, 16));
        top.setOpaque(false);
        top.add(head, BorderLayout.NORTH);
        top.add(buildBalanceCard(), BorderLayout.CENTER);
        main.add(top, BorderLayout.NORTH);

        content.setOpaque(false);
        content.add(buildOverview(), "overview");
        content.add(amountForm("Deposit money", "Add money to your account", "Deposit", false,
                (rec, amt) -> accounts.deposit(accountId, amt), "Deposit completed."), "deposit");
        content.add(amountForm("Withdraw money", "Take money out of your account", "Withdraw", false,
                (rec, amt) -> accounts.withdraw(accountId, amt), "Withdrawal completed."), "withdraw");
        content.add(amountForm("Transfer money", "Send money to another account", "Send transfer", true,
                (rec, amt) -> {
                    int toId;
                    try {
                        toId = Integer.parseInt(rec);
                    } catch (NumberFormatException e) {
                        throw new BankException("Enter the recipient's account number.");
                    }
                    accounts.transfer(accountId, toId, amt);
                }, "Transfer completed."), "transfer");
        content.add(buildHistory(), "history");
        main.add(content, BorderLayout.CENTER);
        return main;
    }

    private JPanel buildBalanceCard() {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.antialias(g2);
                g2.setColor(Theme.PRIMARY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 28, 28);
                g2.setClip(new java.awt.geom.RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 28, 28));
                g2.setColor(new Color(255, 255, 255, 20));
                g2.fillOval(getWidth() - 190, -80, 270, 270);
                g2.fillOval(getWidth() - 330, 50, 150, 150);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        JLabel caption = Theme.label("Available balance", Font.PLAIN, 14, Theme.PRIMARY_SOFT_TEXT);
        balanceLabel.setFont(Theme.font(Font.BOLD, 36));
        balanceLabel.setForeground(Color.WHITE);
        left.add(caption);
        left.add(Box.createVerticalStrut(4));
        left.add(balanceLabel);

        JLabel wallet = new JLabel(new Icons(Icons.Kind.WALLET, 24, Theme.PRIMARY_SOFT_TEXT));
        wallet.setVerticalAlignment(SwingConstants.TOP);

        card.add(left, BorderLayout.WEST);
        card.add(wallet, BorderLayout.EAST);
        return card;
    }

    private JPanel buildOverview() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setOpaque(false);

        JPanel tiles = new JPanel(new GridLayout(1, 4, 12, 0));
        tiles.setOpaque(false);
        tiles.add(tile("Deposit", Icons.Kind.DEPOSIT, "deposit"));
        tiles.add(tile("Withdraw", Icons.Kind.WITHDRAW, "withdraw"));
        tiles.add(tile("Transfer", Icons.Kind.TRANSFER, "transfer"));
        tiles.add(tile("History", Icons.Kind.HISTORY, "history"));
        p.add(tiles, BorderLayout.NORTH);

        Theme.Card card = new Theme.Card(new BorderLayout(0, 10));
        card.add(Theme.label("Recent activity", Font.BOLD, 16, Theme.TEXT), BorderLayout.NORTH);
        card.add(scroll(newTable(recentModel)), BorderLayout.CENTER);
        p.add(card, BorderLayout.CENTER);
        return p;
    }

    private RoundedButton tile(String label, Icons.Kind kind, String card) {
        RoundedButton b = new RoundedButton(label, Color.WHITE, Theme.PRIMARY_TINT, Theme.TEXT, Theme.BORDER);
        b.setFont(Theme.font(Font.PLAIN, 14));
        b.setIcon(new Icons(kind, 26, Theme.PRIMARY));
        b.setVerticalTextPosition(SwingConstants.BOTTOM);
        b.setHorizontalTextPosition(SwingConstants.CENTER);
        b.setIconTextGap(8);
        b.setPreferredSize(new Dimension(100, 92));
        b.addActionListener(e -> show(card));
        return b;
    }

    private JPanel buildHistory() {
        Theme.Card card = new Theme.Card(new BorderLayout(0, 10));
        card.add(Theme.label("All transactions", Font.BOLD, 16, Theme.TEXT), BorderLayout.NORTH);
        card.add(scroll(newTable(historyModel)), BorderLayout.CENTER);
        return card;
    }

    private JPanel amountForm(String title, String subtitle, String buttonText, boolean withRecipient,
                              Submit submit, String doneMessage) {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setOpaque(false);

        Theme.Card card = new Theme.Card(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        card.setPreferredSize(new Dimension(430, withRecipient ? 410 : 330));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridy = 0; g.insets = new Insets(0, 0, 4, 0);
        card.add(Theme.label(title, Font.BOLD, 22, Theme.TEXT), g);
        g.gridy = 1; g.insets = new Insets(0, 0, 22, 0);
        card.add(Theme.label(subtitle, Font.PLAIN, 14, Theme.MUTED), g);

        JTextField recipient = new JTextField();
        JTextField amount = new JTextField();
        int row = 2;
        if (withRecipient) {
            g.gridy = row++; g.insets = new Insets(0, 0, 6, 0);
            card.add(Theme.fieldLabel("RECIPIENT ACCOUNT NUMBER"), g);
            g.gridy = row++; g.insets = new Insets(0, 0, 14, 0);
            card.add(new FieldPanel(Icons.Kind.BANK, recipient), g);
        }
        g.gridy = row++; g.insets = new Insets(0, 0, 6, 0);
        card.add(Theme.fieldLabel("AMOUNT"), g);
        g.gridy = row++; g.insets = new Insets(0, 0, 22, 0);
        card.add(new FieldPanel(Icons.Kind.WALLET, amount), g);

        RoundedButton btn = Theme.primaryButton(buttonText);
        g.gridy = row; g.insets = new Insets(0, 0, 0, 0);
        card.add(btn, g);

        btn.addActionListener(e -> guarded(() -> {
            submit.run(recipient.getText().trim(), Money.parse(amount.getText()));
            amount.setText("");
            recipient.setText("");
        }, doneMessage));

        outer.add(card);
        return outer;
    }

    // ---------- behaviour ----------

    private void show(String card) {
        cards.show(content, card);
        pageTitle.setText(titleFor(card));
        pageSubtitle.setText(subtitleFor(card));
        navButtons.forEach((key, b) -> {
            boolean active = key.equals(card);
            Icons.Kind kind = (Icons.Kind) b.getClientProperty("kind");
            b.setIcon(new Icons(kind, 22, active ? Theme.PRIMARY : Theme.MUTED));
            b.setColors(active ? Theme.PRIMARY_TINT : null,
                    active ? Theme.PRIMARY_TINT : Theme.BG, Theme.MUTED);
        });
    }

    private String titleFor(String card) {
        return switch (card) {
            case "deposit" -> "Deposit";
            case "withdraw" -> "Withdraw";
            case "transfer" -> "Transfer";
            case "history" -> "Transaction history";
            default -> "Hello, " + firstName();
        };
    }

    private static String subtitleFor(String card) {
        return switch (card) {
            case "deposit", "withdraw", "transfer", "history" -> " ";
            default -> "Here's your account today";
        };
    }

    private String firstName() {
        String name = customer.getName() == null ? "" : customer.getName().trim();
        return name.isEmpty() ? "there" : name.split("\\s+")[0];
    }

    private void guarded(Action action, String doneMessage) {
        try {
            action.run();
            refresh();
            JOptionPane.showMessageDialog(this, doneMessage, "Done", JOptionPane.INFORMATION_MESSAGE);
            show("overview");
        } catch (BankException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Can't complete that",
                    JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Database problem: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refresh() {
        try {
            balanceLabel.setText(Money.format(accounts.getBalance(accountId)));
            List<Transaction> all = accounts.getHistory(accountId);
            recentModel.setRowCount(0);
            historyModel.setRowCount(0);
            for (int i = 0; i < all.size(); i++) {
                Object[] row = toRow(all.get(i));
                historyModel.addRow(row);
                if (i < 4) recentModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Couldn't load your account: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Object[] toRow(Transaction t) {
        String amount = (isMoneyOut(t.getType()) ? "-" : "+") + Money.format(t.getAmount());
        return new Object[]{t.getCreatedAt().format(DATE_FMT), t.getType(), amount};
    }

    private static boolean isMoneyOut(TransactionType type) {
        return type == TransactionType.WITHDRAW || type == TransactionType.TRANSFER_OUT;
    }

    // ---------- tables ----------

    private static DefaultTableModel newTableModel() {
        return new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private static JScrollPane scroll(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setColumnHeaderView(table.getTableHeader());
        sp.setBorder(null);
        sp.getViewport().setBackground(Theme.CARD);
        return sp;
    }

    private static JTable newTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(48);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(Theme.BORDER);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFillsViewportHeight(true);
        t.setBackground(Theme.CARD);
        t.setRowSelectionAllowed(false);
        t.setFocusable(false);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setResizingAllowed(false);
        t.getTableHeader().setDefaultRenderer(new HeaderRenderer());
        for (int i = 0; i < COLUMNS.length; i++) {
            t.getColumnModel().getColumn(i).setCellRenderer(new CellRenderer());
        }
        t.getColumnModel().getColumn(0).setPreferredWidth(220);
        t.getColumnModel().getColumn(1).setPreferredWidth(220);
        t.getColumnModel().getColumn(2).setPreferredWidth(140);
        return t;
    }

    private static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean sel,
                                                       boolean focus, int row, int col) {
            super.getTableCellRendererComponent(table, value, false, false, row, col);
            setOpaque(true);
            setBackground(Theme.CARD);
            setForeground(Theme.MUTED);
            setFont(Theme.font(Font.BOLD, 12));
            setHorizontalAlignment(col == 2 ? RIGHT : LEFT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)));
            return this;
        }
    }

    private static class CellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean sel,
                                                       boolean focus, int row, int col) {
            super.getTableCellRendererComponent(table, value, false, false, row, col);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            setFont(Theme.font(Font.PLAIN, 14));
            setForeground(Theme.TEXT);
            setHorizontalAlignment(LEFT);
            setIcon(null);

            if (col == 0) {
                setForeground(Theme.MUTED);
            } else if (col == 1 && value instanceof TransactionType) {
                TransactionType type = (TransactionType) value;
                boolean out = isMoneyOut(type);
                setText(prettyType(type));
                setIconTextGap(12);
                setIcon(Icons.badge(out ? Icons.Kind.ARROW_UP : Icons.Kind.ARROW_DOWN, 32,
                        out ? Theme.RED_BG : Theme.GREEN_BG, out ? Theme.RED : Theme.GREEN));
            } else if (col == 2) {
                String s = String.valueOf(value);
                setHorizontalAlignment(RIGHT);
                setFont(Theme.font(Font.BOLD, 14));
                setForeground(s.startsWith("-") ? Theme.RED : Theme.GREEN);
            }
            return this;
        }

        private static String prettyType(TransactionType type) {
            String s = type.name().replace('_', ' ').toLowerCase();
            return Character.toUpperCase(s.charAt(0)) + s.substring(1);
        }
    }
}
