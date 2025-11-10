package ru.dadaev.itktest;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.dadaev.itktest.entity.OperationType;
import ru.dadaev.itktest.entity.Transaction;
import ru.dadaev.itktest.entity.Wallet;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class WalletTest {

    @Test
    @DisplayName("addTransaction поддерживает целостность двусторонней связи кошелька и его истории операций")
    void addTransactionKeepsBidirectionalAssociationConsistent() {
        // given: кошелёк и транзакция без привязки (как будет при создании в сервисе)
        Wallet wallet = new Wallet(UUID.randomUUID());
        Transaction transaction = Transaction.builder()
                .operationType(OperationType.DEPOSIT)
                .amount(new BigDecimal("10.00"))
                .balanceAfter(new BigDecimal("10.00"))
                .build();

        // when: используем доменный метод, чтобы добавить транзакцию в историю кошелька
        wallet.addTransaction(transaction);

        // then: метод гарантирует обе стороны связи — коллекция пополнена, а транзакция знает свой кошелёк
        assertThat(wallet.getTransactions())
                .as("кошелёк хранит ссылку на добавленную транзакцию")
                .containsExactly(transaction);
        assertThat(transaction.getWallet())
                .as("транзакция связана с кошельком после вызова addTransaction")
                .isSameAs(wallet);
    }
}
