package service;

import dao.AccountDAO;
import dao.TransactionDAO;
import model.Account;
import model.Transaction;
import model.TransactionType;
import util.BankException;
import util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class AccountService {
    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    public int getAccountIdForCustomer(int customerId) throws SQLException {
        Account a = accountDAO.findByCustomerId(customerId);
        if (a == null) throw new BankException("No account found for this customer.");
        return a.getId();
    }

    public BigDecimal getBalance(int accountId) throws SQLException {
        BigDecimal balance = accountDAO.getBalance(accountId);
        if (balance == null) throw new BankException("Account not found.");
        return balance;
    }

    public List<Transaction> getHistory(int accountId) throws SQLException {
        return transactionDAO.findByAccountId(accountId);
    }

    public void deposit(int accountId, BigDecimal amount) throws SQLException {
        validateAmount(amount);
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                BigDecimal balance = lockBalance(conn, accountId);
                accountDAO.updateBalance(conn, accountId, balance.add(amount));
                transactionDAO.record(conn, accountId, TransactionType.DEPOSIT, amount);
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void withdraw(int accountId, BigDecimal amount) throws SQLException {
        validateAmount(amount);
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                BigDecimal balance = lockBalance(conn, accountId);
                if (balance.compareTo(amount) < 0) throw new BankException("Insufficient funds.");
                accountDAO.updateBalance(conn, accountId, balance.subtract(amount));
                transactionDAO.record(conn, accountId, TransactionType.WITHDRAW, amount);
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void transfer(int fromId, int toId, BigDecimal amount) throws SQLException {
        validateAmount(amount);
        if (fromId == toId) throw new BankException("Cannot transfer to the same account.");

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Lock the lower id first so two opposite transfers can't deadlock
                BigDecimal fromBal, toBal;
                if (fromId < toId) {
                    fromBal = lockBalance(conn, fromId);
                    toBal = lockBalance(conn, toId);
                } else {
                    toBal = lockBalance(conn, toId);
                    fromBal = lockBalance(conn, fromId);
                }
                if (fromBal.compareTo(amount) < 0) throw new BankException("Insufficient funds.");

                accountDAO.updateBalance(conn, fromId, fromBal.subtract(amount));
                accountDAO.updateBalance(conn, toId, toBal.add(amount));
                transactionDAO.record(conn, fromId, TransactionType.TRANSFER_OUT, amount);
                transactionDAO.record(conn, toId, TransactionType.TRANSFER_IN, amount);
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private BigDecimal lockBalance(Connection conn, int accountId) throws SQLException {
        BigDecimal balance = accountDAO.getBalanceForUpdate(conn, accountId);
        if (balance == null) throw new BankException("Account " + accountId + " not found.");
        return balance;
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) throw new BankException("Amount must be greater than zero.");
        if (amount.scale() > 2) throw new BankException("Amount can have at most 2 decimal places.");
    }
}