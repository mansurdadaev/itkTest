package ru.dadaev.itktest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Schema(description = "Запрос на создание нового кошелька")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WalletCreateRequestDto {

    @NotNull(message = "Идентификатор кошелька обязателен")
    @Schema(description = "Идентификатор создаваемого кошелька")
    private UUID walletId;

    @DecimalMin(value = "0.00", message = "Начальный баланс не может быть отрицательным")
    @Schema(description = "Начальный баланс (по умолчанию 0.00)")
    private BigDecimal initialBalance;
}

