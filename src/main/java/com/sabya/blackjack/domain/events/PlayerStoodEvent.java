package com.sabya.blackjack.domain.events;

import java.time.Instant;
import java.util.UUID;

public record PlayerStoodEvent(
        UUID roundId,
        UUID playerId,
        UUID handId,
        Instant occurredOn
) implements DomainEvent {
    
    public PlayerStoodEvent(UUID roundId, UUID playerId, UUID handId) {
        this(roundId, playerId, handId, Instant.now());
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
        return "PlayerStood";
    }
}