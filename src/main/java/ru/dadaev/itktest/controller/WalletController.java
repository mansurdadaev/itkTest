package ru.dadaev.itktest.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.dadaev.itktest.dto.WalletBalanceResponseDto;
import ru.dadaev.itktest.dto.WalletCreateRequestDto;
import ru.dadaev.itktest.dto.WalletOperationRequestDto;
import ru.dadaev.itktest.dto.WalletOperationResponseDto;
import ru.dadaev.itktest.service.WalletService;

import java.util.UUID;

@Tag(name = "Wallets", description = "REST-методы для работы с кошельками")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class WalletController {

    private final WalletService walletService;

    @Operation(summary = "Создать кошелёк")
    @PostMapping("/wallets")
    public ResponseEntity<WalletBalanceResponseDto> createWallet(@Valid @RequestBody WalletCreateRequestDto requestDto) {
        var responseDto = walletService.createWallet(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @Operation(summary = "Выполнить операцию с кошельком")
    @PostMapping("/wallet")
    public ResponseEntity<WalletOperationResponseDto> processOperation(@Valid @RequestBody WalletOperationRequestDto requestDto) {
        var responseDto = walletService.processOperation(requestDto);
        return ResponseEntity.ok(responseDto);
    }

    @Operation(summary = "Получить баланс кошелька")
    @GetMapping("/wallets/{walletId}")
    public ResponseEntity<WalletBalanceResponseDto> getBalance(@PathVariable UUID walletId) {
        var responseDto = walletService.getWallet(walletId);
        return ResponseEntity.ok(responseDto);
    }
}

