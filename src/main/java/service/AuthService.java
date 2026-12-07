package service;

import dao.AccountDAO;
import dao.CustomerDAO;
import model.Customer;
import util.BankException;
import util.DBConnection;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.SQLException;
import java.util.HexFormat;

public class AuthService {
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final AccountDAO accountDAO = new AccountDAO();

    public int register(String name, String username, String pin) throws SQLException {
        if (name == null || name.isBlank()) throw new BankException("Name is required.");
        if (username == null || username.length() < 3) throw new BankException("Username must be at least 3 characters.");
        if (pin == null || !pin.matches("\\d{4,6}")) throw new BankException("PIN must be 4 to 6 digits.");
        if (customerDAO.findByUsername(username) != null) throw new BankException("Username already taken.");

        int customerId = customerDAO.register(new Customer(0, name.trim(), username, hash(pin)));
        try (var conn = DBConnection.getConnection()) {
            accountDAO.createAccount(conn, customerId);
        }
        return customerId;
    }

    // Returns the customer if the credentials are right, otherwise null
    public Customer login(String username, String pin) throws SQLException {
        Customer c = customerDAO.findByUsername(username);
        if (c != null && c.getPinHash().equals(hash(pin))) return c;
        return null;
    }

    private String hash(String pin) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(pin.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
