package ru.dadaev.itktest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Информация о текущем состоянии кошелька")
public class WalletBalanceResponseDto {

    @Schema(description = "Идентификатор кошелька")
    private UUID walletId;

    @Schema(description = "Текущий баланс кошелька")
    private BigDecimal balance;

    @Schema(description = "Дата и время последнего обновления баланса")
    private OffsetDateTime updatedAt;
}

