package ru.dadaev.itktest.exception;

/**
 * Базовое unchecked-исключение сервиса кошельков.
 */
public class WalletException extends RuntimeException {
    public WalletException(String message) {
        super(message);
    }

    public WalletException(String message, Throwable cause) {
        super(message, cause);
    }
}

