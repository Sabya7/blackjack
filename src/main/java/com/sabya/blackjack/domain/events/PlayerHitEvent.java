package com.sabya.blackjack.domain.events;

import com.sabya.blackjack.domain.valueobjects.Card;

import java.time.Instant;
import java.util.UUID;

public record PlayerHitEvent(
        UUID roundId,
        UUID playerId,
        UUID handId,
        Card card,
        Instant occurredOn
) implements DomainEvent {
    
    public PlayerHitEvent(UUID roundId, UUID playerId, UUID handId, Card card) {
        this(roundId, playerId, handId, card, Instant.now());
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
        return "PlayerHit";
    }
}