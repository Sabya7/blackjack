package com.sabya.blackjack.domain.events;

import com.sabya.blackjack.domain.services.SettlementResult;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record HandSettledEvent(
    UUID roundId,
    UUID playerId,
    UUID handId,
    SettlementResult.SettlementType result,
    BigDecimal payout,
    Instant occurredOn
) implements DomainEvent {
    
    public HandSettledEvent(UUID roundId, UUID playerId, UUID handId, 
                           SettlementResult.SettlementType result, BigDecimal payout) {
        this(roundId, playerId, handId, result, payout, Instant.now());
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
        return "HandSettled";
    }
}
