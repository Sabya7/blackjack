package com.sabya.blackjack.domain.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record BetPlacedEvent(
        UUID roundId,
        UUID playerId,
        BigDecimal amount,
        Instant occurredOn
) implements DomainEvent {
    
    public BetPlacedEvent(UUID roundId, UUID playerId, BigDecimal amount) {
        this(roundId, playerId, amount, Instant.now());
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
        return "BetPlaced";
    }
}


