package ru.dadaev.itktest.repository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ru.dadaev.itktest.entity.Wallet;
import ru.dadaev.itktest.repository.projection.WalletStateProjection;

public interface WalletRepository extends JpaRepository<Wallet, UUID> {

    @Query("""
            select w.id as id,
                   w.balance as balance,
                   w.version as version,
                   w.createdAt as createdAt,
                   w.updatedAt as updatedAt
              from Wallet w
             where w.id = :walletId
            """)
    Optional<WalletStateProjection> findStateById(@Param("walletId") UUID walletId);

    @Modifying(clearAutomatically = false, flushAutomatically = false)
    @Query(value = """
            UPDATE wallets
               SET balance = :newBalance,
                   version = version + 1,
                   updated_at = :updatedAt
             WHERE id = :walletId
               AND version = :expectedVersion
               AND :newBalance >= 0
            """, nativeQuery = true)
    int updateBalance(@Param("walletId") UUID walletId,
                      @Param("newBalance") BigDecimal newBalance,
                      @Param("expectedVersion") long expectedVersion,
                      @Param("updatedAt") OffsetDateTime updatedAt);
}

