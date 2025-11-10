package ru.dadaev.itktest.wallet;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import ru.dadaev.itktest.support.IntegrationTestBase;
import ru.dadaev.itktest.dto.WalletCreateRequestDto;
import ru.dadaev.itktest.entity.OperationType;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

class WalletControllerIntegrationTest extends IntegrationTestBase {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Создание кошелька с начальным балансом")
    void createWallet() throws Exception {
        UUID walletId = UUID.randomUUID();
        WalletCreateRequestDto request = WalletCreateRequestDto.builder()
                .walletId(walletId)
                .initialBalance(new BigDecimal("100.00"))
                .build();

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/wallets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.walletId").value(walletId.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.balance").value("100.00"));
    }

    @Test
    @DisplayName("Пополнение кошелька и чтение баланса")
    void depositAndRetrieveBalance() throws Exception {
        UUID walletId = UUID.randomUUID();
        createWallet(walletId, BigDecimal.ZERO);

        performOperation(walletId, OperationType.DEPOSIT, new BigDecimal("150.25"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.balance").value("150.25"));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/wallets/{walletId}", walletId))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.balance").value("150.25"));
    }

    @Test
    @DisplayName("Ошибка списания при недостатке средств")
    void withdrawInsufficientFunds() throws Exception {
        UUID walletId = UUID.randomUUID();
        createWallet(walletId, new BigDecimal("50.00"));

        performOperation(walletId, OperationType.WITHDRAW, new BigDecimal("100.00"))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.code").value("INSUFFICIENT_FUNDS"));
    }

    @Test
    @DisplayName("Ответ 404 при обращении к несуществующему кошельку")
    void walletNotFound() throws Exception {
        UUID walletId = UUID.randomUUID();

        performOperation(walletId, OperationType.DEPOSIT, new BigDecimal("10.00"))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.code").value("WALLET_NOT_FOUND"));
    }

    private void createWallet(UUID walletId, BigDecimal initialBalance) throws Exception {
        WalletCreateRequestDto request = WalletCreateRequestDto.builder()
                .walletId(walletId)
                .initialBalance(initialBalance)
                .build();
        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/wallets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(MockMvcResultMatchers.status().isCreated());
    }

    private ResultActions performOperation(UUID walletId, OperationType operationType, BigDecimal amount) throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("walletId", walletId.toString());
        payload.put("operationType", operationType.name());
        payload.put("amount", amount);

        return mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/wallet")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(payload)));
    }
}

