package com.sabya.blackjack.domain.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PlayerSurrenderedEvent(
        UUID roundId,
        UUID playerId,
        UUID handId,
        BigDecimal betAmount,
        BigDecimal returnedAmount,
        Instant occurredOn
) implements DomainEvent {
    
    public PlayerSurrenderedEvent(UUID roundId, UUID playerId, UUID handId, BigDecimal betAmount, BigDecimal returnedAmount) {
        this(roundId, playerId, handId, betAmount, returnedAmount, Instant.now());
    }
    
    @Override
    public UUID getAggregateId() {
        return roundId;
    }
    
    @Override
    public Instant occurredOn() {
        return occurredOn;
    }
    
    @Override
    public String getEventType() {
        return "PlayerSurrendered";
    }
}


