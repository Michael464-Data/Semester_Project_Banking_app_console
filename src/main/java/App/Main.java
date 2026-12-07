package App;

import dao.AccountDAO;
import model.Customer;
import model.Transaction;
import model.TransactionType;
import service.AccountService;
import service.AuthService;
import util.BankException;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class Main {
    private interface Action { void run() throws SQLException; }

    private static final Scanner in = new Scanner(System.in);
    private static final AuthService auth = new AuthService();
    private static final AccountService accounts = new AccountService();
    private static final AccountDAO accountDAO = new AccountDAO();
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    public static void main(String[] args) {
        System.out.println("=== Welcome to the Bank ===");
        boolean running = true;
        while (running) {
            System.out.println("\n1. Register");
            System.out.println("2. Log in");
            System.out.println("0. Exit");
            switch (readChoice()) {
                case 1 -> run(Main::register);
                case 2 -> run(Main::login);
                case 0 -> running = false;
                default -> System.out.println("Invalid option, try again.");
            }
        }
        System.out.println("Goodbye.");
    }

    // ---------- main menu actions ----------

    private static void register() throws SQLException {
        System.out.print("Full name: ");
        String name = in.nextLine();
        System.out.print("Choose a username: ");
        String username = in.nextLine();
        String pin = readSecret("Choose a PIN (4 to 6 digits): ");

        auth.register(name, username, pin);
        System.out.println("Account created. You can log in now.");
    }

    private static void login() throws SQLException {
        System.out.print("Username: ");
        String username = in.nextLine();
        String pin = readSecret("PIN: ");

        Customer customer = auth.login(username, pin);
        if (customer == null) {
            System.out.println("Wrong username or PIN.");
            return;
        }
        int accountId = accountDAO.findByCustomerId(customer.getId()).getId();
        System.out.println("\nWelcome, " + customer.getName() + "!");
        accountMenu(accountId);
    }

    // ---------- logged-in menu ----------

    private static void accountMenu(int accountId) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n--- Account no. " + accountId + " ---");
            System.out.println("1. Check balance");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Transfer");
            System.out.println("5. Transaction history");
            System.out.println("0. Log out");
            switch (readChoice()) {
                case 1 -> run(() -> System.out.println("Balance: " + money(accounts.getBalance(accountId))));
                case 2 -> run(() -> {
                    accounts.deposit(accountId, readAmount("Amount to deposit: "));
                    System.out.println("Deposit successful.");
                });
                case 3 -> run(() -> {
                    accounts.withdraw(accountId, readAmount("Amount to withdraw: "));
                    System.out.println("Withdrawal successful.");
                });
                case 4 -> run(() -> {
                    int toId = readInt("Recipient account number: ");
                    accounts.transfer(accountId, toId, readAmount("Amount to transfer: "));
                    System.out.println("Transfer successful.");
                });
                case 5 -> run(() -> printHistory(accounts.getHistory(accountId)));
                case 0 -> loggedIn = false;
                default -> System.out.println("Invalid option, try again.");
            }
        }
        System.out.println("Logged out.");
    }

    private static void printHistory(List<Transaction> list) {
        if (list.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        System.out.printf("%-20s %-14s %12s%n", "Date", "Type", "Amount");
        for (Transaction t : list) {
            boolean out = t.getType() == TransactionType.WITHDRAW
                    || t.getType() == TransactionType.TRANSFER_OUT;
            System.out.printf("%-20s %-14s %12s%n",
                    t.getCreatedAt().format(DATE_FMT),
                    t.getType().name().replace('_', ' '),
                    (out ? "-" : "+") + money(t.getAmount()));
        }
    }

    // ---------- helpers ----------

    // Runs one action and turns errors into friendly messages so the program never crashes
    private static void run(Action action) {
        try {
            action.run();
        } catch (BankException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database problem: " + e.getMessage());
        }
    }

    private static int readChoice() {
        System.out.print("Choose an option: ");
        try {
            return Integer.parseInt(in.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static int readInt(String prompt) {
        System.out.print(prompt);
        try {
            return Integer.parseInt(in.nextLine().trim());
        } catch (NumberFormatException e) {
            throw new BankException("Enter a valid number.");
        }
    }

    private static BigDecimal readAmount(String prompt) {
        System.out.print(prompt);
        try {
            return new BigDecimal(in.nextLine().trim());
        } catch (NumberFormatException e) {
            throw new BankException("Enter a valid amount, like 100 or 25.50.");
        }
    }

    // Hides the PIN while typing when run from a real terminal.
    // IntelliJ's Run window has no console, so it falls back to normal input there.
    private static String readSecret(String prompt) {
        java.io.Console console = System.console();
        if (console != null) {
            return new String(console.readPassword(prompt));
        }
        System.out.print(prompt);
        return in.nextLine();
    }

    private static String money(BigDecimal amount) {
        return String.format("%,.2f", amount);
    }
}
