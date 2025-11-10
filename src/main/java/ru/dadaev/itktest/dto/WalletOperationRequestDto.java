package ru.dadaev.itktest.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;
import ru.dadaev.itktest.entity.OperationType;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Запрос на проведение операции с кошельком")
public class WalletOperationRequestDto {

    @NotNull(message = "Идентификатор кошелька обязателен")
    @Schema(description = "Идентификатор кошелька, над которым выполняется операция")
    private UUID walletId;

    @NotNull(message = "Тип операции обязателен")
    @Schema(description = "Тип операции: пополнение или списание средств")
    private OperationType operationType;

    @NotNull(message = "Сумма операции обязательна")
    @DecimalMin(value = "0.01", inclusive = true, message = "Сумма операции должна быть не меньше 0.01")
    @Schema(description = "Сумма операции (минимальное значение — 0.01)")
    private BigDecimal amount;
}

