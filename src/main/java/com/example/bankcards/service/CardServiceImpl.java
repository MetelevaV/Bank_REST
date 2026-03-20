package com.example.bankcards.service;

import com.example.bankcards.dto.CardCreateRequest;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.EncryptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CardServiceImpl implements CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final EncryptionService encryptionService;

    @Override
    @Transactional
    public CardResponse createCard(CardCreateRequest dto) {
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Card card = Card.builder()
                .cardNumberEncrypted(encryptionService.encrypt(dto.getCardNumber()))
                .holderName(dto.getHolderName())
                .expirationDate(dto.getExpirationDate())
                .status(CardStatus.ACTIVE)
                .balance(dto.getInitialBalance() != null ? dto.getInitialBalance() : BigDecimal.ZERO)
                .user(user)
                .build();

        return mapToDto(cardRepository.save(card));
    }

    @Override
    public Page<CardResponse> getUserCards(String username, Pageable pageable) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return cardRepository.findAllByUser(user, pageable).map(this::mapToDto);
    }

    @Override
    @Transactional(readOnly = true) // Указываем, что это только чтение
    public Page<CardResponse> getAllCards(Pageable pageable) {
        // 1. Получаем все карты из базы с учетом пагинации
        // 2. Превращаем каждую карту (Entity) в CardResponse (DTO) через наш метод mapToDto
        return cardRepository.findAll(pageable)
                .map(this::mapToDto);
    }

    @Override
    @Transactional
    public void transfer(String username, TransferRequest dto) {
        String fromEnc = encryptionService.encrypt(dto.getFromCardNumber());
        String toEnc = encryptionService.encrypt(dto.getToCardNumber());

        Card from = cardRepository.findByCardNumberEncrypted(fromEnc)
                .orElseThrow(() -> new RuntimeException("Source card not found"));
        Card to = cardRepository.findByCardNumberEncrypted(toEnc)
                .orElseThrow(() -> new RuntimeException("Destination card not found"));

        if (!from.getUser().getUsername().equals(username)) {
            throw new RuntimeException("Access denied: Not your card");
        }

        if (from.getBalance().compareTo(dto.getAmount()) < 0) {
            throw new RuntimeException("Insufficient funds");
        }

        from.setBalance(from.getBalance().subtract(dto.getAmount()));
        to.setBalance(to.getBalance().add(dto.getAmount()));

        cardRepository.save(from);
        cardRepository.save(to);
    }

    @Override
    @Transactional
    public CardResponse updateStatus(Long cardId, CardStatus status) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card not found"));
        card.setStatus(status);
        return mapToDto(cardRepository.save(card));
    }

    private CardResponse mapToDto(Card card) {
        String decrypted = encryptionService.decrypt(card.getCardNumberEncrypted());
        String masked = encryptionService.mask(decrypted);

        return CardResponse.builder()
                .id(card.getId())
                .maskedNumber(masked)
                .holderName(card.getHolderName())
                .expirationDate(card.getExpirationDate())
                .status(card.getStatus().name())
                .balance(card.getBalance())
                .build();
    }
}