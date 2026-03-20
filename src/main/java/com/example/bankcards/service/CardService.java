package com.example.bankcards.service;

import com.example.bankcards.dto.CardCreateRequest;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.CardStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CardService {
    CardResponse createCard(CardCreateRequest dto);
    Page<CardResponse> getUserCards(String username, Pageable pageable);
    Page<CardResponse> getAllCards(Pageable pageable);
    void transfer(String username, TransferRequest dto);
    CardResponse updateStatus(Long cardId, CardStatus status);
}
