package ru.dadaev.itktest.exception;

import java.util.UUID;

public class WalletNotFoundException extends WalletException {
    public WalletNotFoundException(UUID walletId) {
        super("Кошелёк не найден: " + walletId);
    }
}

