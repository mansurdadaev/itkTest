package ru.dadaev.itktest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.dadaev.itktest.entity.OperationType;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Ответ на запрос операции с кошельком")
public class WalletOperationResponseDto {

    @Schema(description = "Идентификатор кошелька")
    private UUID walletId;

    @Schema(description = "Тип выполненной операции")
    private OperationType operationType;

    @Schema(description = "Сумма операции")
    private BigDecimal amount;

    @Schema(description = "Оставшийся баланс после операции")
    private BigDecimal balance;

    @Schema(description = "Дата и время фиксации операции в UTC")
    private OffsetDateTime processedAt;
}

