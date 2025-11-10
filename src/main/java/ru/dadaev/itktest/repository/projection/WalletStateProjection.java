package ru.dadaev.itktest.repository.projection;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public interface WalletStateProjection {

    UUID getId();

    BigDecimal getBalance();

    long getVersion();

    OffsetDateTime getCreatedAt();

    OffsetDateTime getUpdatedAt();
}
