package ru.dadaev.itktest.exception;

import java.math.BigDecimal;
import java.util.UUID;

public class InsufficientFundsException extends WalletException {
    public InsufficientFundsException(UUID walletId, BigDecimal attemptedAmount) {
        super(String.format("На кошельке %s недостаточно средств для суммы %s", walletId, attemptedAmount));
    }
}

