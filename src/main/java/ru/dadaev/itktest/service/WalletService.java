package ru.dadaev.itktest.service;

import ru.dadaev.itktest.dto.WalletBalanceResponseDto;
import ru.dadaev.itktest.dto.WalletCreateRequestDto;
import ru.dadaev.itktest.dto.WalletOperationRequestDto;
import ru.dadaev.itktest.dto.WalletOperationResponseDto;

import java.util.UUID;

/**
 * Сервис управления балансами и операциями кошельков.
 */
public interface WalletService {

    /**
     * Выполняет банковскую операцию над кошельком и возвращает результат в виде DTO.
     *
     * @param requestDto входящий запрос
     * @return информация об успешно проведённой операции
     */
    WalletOperationResponseDto processOperation(WalletOperationRequestDto requestDto);

    /**
     * Возвращает агрегированную информацию по кошельку.
     *
     * @param walletId идентификатор кошелька
     * @return текущее состояние кошелька
     */
    WalletBalanceResponseDto getWallet(UUID walletId);

    /**
     * Создает новый кошелек с указанными параметрами.
     *
     * @param requestDto данные для создания
     * @return состояние созданного кошелька
     */
    WalletBalanceResponseDto createWallet(WalletCreateRequestDto requestDto);
}

