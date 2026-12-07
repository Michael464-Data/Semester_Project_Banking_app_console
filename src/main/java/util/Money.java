package util;

import java.math.BigDecimal;

public class Money {
    private static final String SYMBOL = "$";

    public static String format(BigDecimal amount) {
        return SYMBOL + String.format("%,.2f", amount);
    }

    public static BigDecimal parse(String text) {
        String t = text == null ? "" : text.trim();
        if (!t.matches("\\d+(\\.\\d{1,2})?")) {
            throw new BankException("Enter a valid amount, like 100 or 25.50.");
        }
        return new BigDecimal(t);
    }
}