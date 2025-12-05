package Proyect.IoTParkers.subscriptions.infrastructure.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class PaymentUtils {
    public static String generateOrderNumber(long nextNumber) {
        return String.format("%06d", nextNumber);
    }

    public static String generateTransactionId() {
        return "TX" + System.currentTimeMillis();
    }

    public static String generateAmountFormat(BigDecimal amount) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setDecimalSeparator('.');
        return new DecimalFormat("0.00", symbols).format(amount);
    }
}
