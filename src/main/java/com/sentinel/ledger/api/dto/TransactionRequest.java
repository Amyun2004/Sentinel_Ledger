package com.sentinel.ledger.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public record TransactionRequest(
        @NotBlank(message = "sourceAccount must not be blank")
        String sourceAccount,
        @NotBlank(message = "sourceAccount must not be blank")
        String destAccount,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "1.00", message = "Amount must be at least 1 cent")
        BigDecimal amount,

        @NotNull(message = "currency is required")
        @Pattern(regexp = "^[A-Z]{3}", message = "Currency must be a 3-letter ISO code (e.g., USD)")
        String currency
) {
}
