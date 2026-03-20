package com.example.bankcards.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CardCreateRequest {
    @NotBlank
    @Size(min = 16, max = 16, message = "Card number must be 16 digits")
    private String cardNumber; // Сюда админ вводит реальный номер

    @NotBlank
    private String holderName;

    @NotNull
    @Future(message = "Expiration date must be in the future")
    private LocalDate expirationDate;

    @PositiveOrZero
    private BigDecimal initialBalance;

    @NotNull
    private Long userId; // К какому пользователю привязать карту
}
