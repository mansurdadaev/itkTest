package ru.dadaev.itktest.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

import java.time.OffsetDateTime;
import java.util.Map;

/**
 * DTO-обёртка для единообразной выдачи ошибок API клиенту.
 */
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiError {
    private final String code;
    private final String message;
    private final int status;
    private final OffsetDateTime timestamp;
    private final Map<String, Object> details;

    public ApiError(String code, String message, int status) {
        this(code, message, status, OffsetDateTime.now(), null);
    }

    public ApiError(String code, String message, int status, OffsetDateTime timestamp, Map<String, Object> details) {
        this.code = code;
        this.message = message;
        this.status = status;
        this.timestamp = timestamp == null ? OffsetDateTime.now() : timestamp;
        this.details = details;
    }

    public ApiError withDetails(Map<String, Object> additionalDetails) {
        return new ApiError(code, message, status, timestamp, additionalDetails);
    }
}

