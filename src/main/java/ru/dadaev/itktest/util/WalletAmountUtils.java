package ru.dadaev.itktest.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class WalletAmountUtils {

    private static final BigDecimal ZERO = new BigDecimal("0.00");


    public static BigDecimal normalizeAmount(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Сумма операции не должна быть null");
        }
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal normalizeBalance(BigDecimal balance) {
        if (balance == null) {
            return ZERO;
        }
        return balance.setScale(2, RoundingMode.HALF_UP);
    }
}
