package com.sabya.blackjack.domain.events;

import java.time.Instant;
import java.util.UUID;

public record RoundCreatedEvent(
        UUID gameId,
        UUID roundId,
        Instant occurredOn
) implements DomainEvent {
    
    public RoundCreatedEvent(UUID gameId, UUID roundId) {
        this(gameId, roundId, Instant.now());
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
        return "RoundCreated";
    }
}


