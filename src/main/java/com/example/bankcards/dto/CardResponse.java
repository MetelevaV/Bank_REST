package com.example.bankcards.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class CardResponse {
    private Long id;
    private String maskedNumber; // Тот самый **** **** **** 1234
    private String holderName;
    private LocalDate expirationDate;
    private String status;
    private BigDecimal balance;
}
