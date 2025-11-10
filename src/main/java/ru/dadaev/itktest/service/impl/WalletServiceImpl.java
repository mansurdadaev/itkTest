package ru.dadaev.itktest.service.impl;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.dadaev.itktest.dto.WalletBalanceResponseDto;
import ru.dadaev.itktest.dto.WalletCreateRequestDto;
import ru.dadaev.itktest.dto.WalletOperationRequestDto;
import ru.dadaev.itktest.dto.WalletOperationResponseDto;
import ru.dadaev.itktest.entity.OperationType;
import ru.dadaev.itktest.entity.Transaction;
import ru.dadaev.itktest.entity.Wallet;
import ru.dadaev.itktest.exception.InsufficientFundsException;
import ru.dadaev.itktest.exception.WalletAlreadyExistsException;
import ru.dadaev.itktest.exception.WalletConcurrentModificationException;
import ru.dadaev.itktest.exception.WalletNotFoundException;
import ru.dadaev.itktest.mapper.WalletMapper;
import ru.dadaev.itktest.repository.TransactionRepository;
import ru.dadaev.itktest.repository.WalletRepository;
import ru.dadaev.itktest.service.WalletService;
import ru.dadaev.itktest.config.WalletConcurrencyProperties;

import static java.util.Objects.requireNonNull;
import static ru.dadaev.itktest.util.WalletAmountUtils.normalizeAmount;
import static ru.dadaev.itktest.util.WalletAmountUtils.normalizeBalance;

/**
 * Реализация бизнес-логики работы с кошельками.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final WalletMapper walletMapper;
    private final WalletConcurrencyProperties concurrencyProperties;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional
    public WalletOperationResponseDto processOperation(WalletOperationRequestDto requestDto) {
        requireNonNull(requestDto, "Запрос не должен быть null");

        var walletId = requireNonNull(requestDto.getWalletId());
        var operationType = requireNonNull(requestDto.getOperationType());

        var amount = normalizeAmount(requestDto.getAmount());
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма операции должна быть больше нуля");
        }

        var delta = operationType == OperationType.DEPOSIT ? amount : amount.negate();

        for (int attempt = 0; attempt < concurrencyProperties.getMaxBalanceUpdateAttempts(); attempt++) {
            var walletState = walletRepository.findStateById(walletId)
                    .orElseThrow(() -> new WalletNotFoundException(walletId));

            if (operationType == OperationType.WITHDRAW && walletState.getBalance().compareTo(amount) < 0) {
                throw new InsufficientFundsException(walletId, amount);
            }

            var targetBalance = normalizeBalance(walletState.getBalance().add(delta));
            var operationTimestamp = OffsetDateTime.now();

            int updatedRows = walletRepository.updateBalance(walletId, targetBalance, walletState.getVersion(), operationTimestamp);
            if (updatedRows == 1) {
                Wallet walletSnapshot = new Wallet(walletState.getId());
                walletSnapshot.setBalance(targetBalance);
                walletSnapshot.setCreatedAt(walletState.getCreatedAt());
                walletSnapshot.setUpdatedAt(operationTimestamp);
                walletSnapshot.setVersion(walletState.getVersion() + 1);

                Transaction transaction = Transaction.builder()
                        .wallet(entityManager.getReference(Wallet.class, walletId))
                        .operationType(operationType)
                        .amount(amount)
                        .balanceAfter(targetBalance)
                        .build();
                transaction.setCreatedAt(operationTimestamp);
                transactionRepository.save(transaction);

                log.debug("Операция {} для кошелька {} выполнена на сумму {}, новый баланс {}", operationType, walletId, amount, targetBalance);

                return walletMapper.toOperationResponse(walletSnapshot, transaction);
            }
            LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(5));
        }

        throw new WalletConcurrentModificationException(walletId);
    }

    @Override
    @Transactional(readOnly = true)
    public WalletBalanceResponseDto getWallet(UUID walletId) {
        requireNonNull(walletId, "Идентификатор кошелька не должен быть null");
        var wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException(walletId));
        return walletMapper.toBalanceResponse(wallet);
    }

    @Override
    @Transactional
    public WalletBalanceResponseDto createWallet(WalletCreateRequestDto requestDto) {
        requireNonNull(requestDto, "Запрос не должен быть null");
        var walletId = requireNonNull(requestDto.getWalletId(), "Идентификатор кошелька не должен быть null");

        if (walletRepository.existsById(walletId)) {
            throw new WalletAlreadyExistsException(walletId);
        }

        var initialBalanceRaw = requestDto.getInitialBalance();
        if (initialBalanceRaw != null && initialBalanceRaw.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Начальный баланс должен быть неотрицательным");
        }
        var initialBalance = normalizeBalance(initialBalanceRaw);

        var wallet = new Wallet(walletId);
        wallet.setBalance(initialBalance);

        var saved = walletRepository.save(wallet);
        return walletMapper.toBalanceResponse(saved);
    }
}

