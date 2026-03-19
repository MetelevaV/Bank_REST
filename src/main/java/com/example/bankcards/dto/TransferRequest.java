package com.example.bankcards.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Data
public class TransferRequest {
    @NotBlank
    private String fromCardNumber;

    @NotBlank
    private String toCardNumber;

    @NotNull
    @Positive(message = "Transfer amount must be greater than zero")
    private BigDecimal amount;
}
