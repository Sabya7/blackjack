package com.sabya.blackjack.domain.events;

import com.sabya.blackjack.domain.valueobjects.Card;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record HandSplitEvent(
        UUID roundId,
        UUID playerId,
        UUID originalHandId,
        UUID newHandId1,
        UUID newHandId2,
        Card card1,
        Card card2,
        BigDecimal additionalBet,
        Instant occurredOn
) implements DomainEvent {
    
    public HandSplitEvent(UUID roundId, UUID playerId, UUID originalHandId,
                         UUID newHandId1, UUID newHandId2,
                         Card card1, Card card2, BigDecimal additionalBet) {
        this(roundId, playerId, originalHandId, newHandId1, newHandId2, 
             card1, card2, additionalBet, Instant.now());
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
        return "HandSplit";
    }
}

