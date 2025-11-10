package ru.dadaev.itktest.exception;

import java.util.UUID;

public class WalletConcurrentModificationException extends WalletException {

    public WalletConcurrentModificationException(UUID walletId) {
        super("Кошелёк временно недоступен для операций, повторите запрос позднее: " + walletId);
    }
}
