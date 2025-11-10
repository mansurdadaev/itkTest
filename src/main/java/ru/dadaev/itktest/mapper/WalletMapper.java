package ru.dadaev.itktest.mapper;

import org.springframework.stereotype.Component;

import ru.dadaev.itktest.dto.WalletBalanceResponseDto;
import ru.dadaev.itktest.dto.WalletOperationResponseDto;
import ru.dadaev.itktest.entity.Transaction;
import ru.dadaev.itktest.entity.Wallet;

@Component
public class WalletMapper {

    public WalletBalanceResponseDto toBalanceResponse(Wallet wallet) {
        if (wallet == null) {
            return null;
        }
        WalletBalanceResponseDto dto = new WalletBalanceResponseDto();
        dto.setWalletId(wallet.getId());
        dto.setBalance(wallet.getBalance());
        dto.setUpdatedAt(wallet.getUpdatedAt());
        return dto;
    }

    public WalletOperationResponseDto toOperationResponse(Wallet wallet, Transaction transaction) {
        if (wallet == null || transaction == null) {
            return null;
        }
        WalletOperationResponseDto dto = new WalletOperationResponseDto();
        dto.setWalletId(wallet.getId());
        dto.setOperationType(transaction.getOperationType());
        dto.setAmount(transaction.getAmount());
        dto.setBalance(transaction.getBalanceAfter());
        dto.setProcessedAt(transaction.getCreatedAt());
        return dto;
    }
}
