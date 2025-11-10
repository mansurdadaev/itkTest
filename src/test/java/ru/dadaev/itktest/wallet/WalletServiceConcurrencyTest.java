package ru.dadaev.itktest.wallet;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.dadaev.itktest.support.IntegrationTestBase;
import ru.dadaev.itktest.dto.WalletCreateRequestDto;
import ru.dadaev.itktest.dto.WalletOperationRequestDto;
import ru.dadaev.itktest.entity.OperationType;
import ru.dadaev.itktest.service.WalletService;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;

class WalletServiceConcurrencyTest extends IntegrationTestBase {

    @Autowired
    private WalletService walletService;

    @Test
    @DisplayName("Конкурентные пополнения не приводят к потере данных")
    void concurrentDeposits() throws InterruptedException {
        UUID walletId = UUID.randomUUID();
        walletService.createWallet(WalletCreateRequestDto.builder()
                .walletId(walletId)
                .initialBalance(BigDecimal.ZERO)
                .build());

        int threads = 50;
        BigDecimal amount = new BigDecimal("1.00");
        ExecutorService executorService = Executors.newFixedThreadPool(threads);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threads);

        for (int i = 0; i < threads; i++) {
            executorService.submit(() -> {
                try {
                    startLatch.await();
                    walletService.processOperation(WalletOperationRequestDto.builder()
                            .walletId(walletId)
                            .operationType(OperationType.DEPOSIT)
                            .amount(amount)
                            .build());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        doneLatch.await();
        executorService.shutdownNow();

        assertThat(walletService.getWallet(walletId).getBalance()).isEqualByComparingTo("50.00");
    }
}

