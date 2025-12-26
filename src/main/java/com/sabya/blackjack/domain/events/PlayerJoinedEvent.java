package com.sabya.blackjack.domain.events;

import java.time.Instant;
import java.util.UUID;

public record PlayerJoinedEvent(
        UUID gameId,
        UUID playerId,
        Instant occurredOn
) implements DomainEvent {
    
    public PlayerJoinedEvent(UUID gameId, UUID playerId) {
        this(gameId, playerId, Instant.now());
    }
    
    @Override
    public UUID getAggregateId() {
        return gameId;
    }
    
    @Override
    public Instant occurredOn() {
        return occurredOn;
    }
    
    @Override
    public String getEventType() {
        return "PlayerJoined";
    }
}


