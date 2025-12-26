package com.sabya.blackjack.domain.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record InsuranceSettledEvent(
        UUID roundId,
        UUID playerId,
        BigDecimal insuranceBet,
        BigDecimal payout,
        Instant occurredOn
) implements DomainEvent {
    
    public InsuranceSettledEvent(UUID roundId, UUID playerId, BigDecimal insuranceBet, BigDecimal payout) {
        this(roundId, playerId, insuranceBet, payout, Instant.now());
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
        return "InsuranceSettled";
    }
}


