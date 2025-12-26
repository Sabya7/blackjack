package com.sabya.blackjack.domain.events;

import com.sabya.blackjack.domain.valueobjects.Card;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PlayerDoubledDownEvent(
        UUID roundId,
        UUID playerId,
        UUID handId,
        BigDecimal additionalBet,
        Card card,
        Instant occurredOn
) implements DomainEvent {
    
    public PlayerDoubledDownEvent(UUID roundId, UUID playerId, UUID handId, 
                                  BigDecimal additionalBet, Card card) {
        this(roundId, playerId, handId, additionalBet, card, Instant.now());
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
        return "PlayerDoubledDown";
    }
}


