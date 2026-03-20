package com.example.bankcards.exception;

public class BankApiException extends RuntimeException {
    public BankApiException(String message) {
        super(message);
    }
}