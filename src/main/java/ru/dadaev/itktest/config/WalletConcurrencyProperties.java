package ru.dadaev.itktest.config;

import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "wallet.concurrency")
public class WalletConcurrencyProperties {

    private static final int DEFAULT_MAX_ATTEMPTS = 5;

    @Min(1)
    private int maxBalanceUpdateAttempts = DEFAULT_MAX_ATTEMPTS;
}
