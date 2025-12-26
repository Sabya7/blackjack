package com.sabya.blackjack.domain.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record InsuranceTakenEvent(
        UUID roundId,
        UUID playerId,
        BigDecimal amount,
        Instant occurredOn
) implements DomainEvent {
    
    public InsuranceTakenEvent(UUID roundId, UUID playerId, BigDecimal amount) {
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
        return "InsuranceTaken";
    }
}


