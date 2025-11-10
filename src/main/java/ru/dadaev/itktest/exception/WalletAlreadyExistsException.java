package ru.dadaev.itktest.exception;

import java.util.UUID;

public class WalletAlreadyExistsException extends WalletException {
    public WalletAlreadyExistsException(UUID walletId) {
        super("Кошелёк уже существует: " + walletId);
    }
}

