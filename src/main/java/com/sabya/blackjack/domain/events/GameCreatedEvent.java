package com.sabya.blackjack.domain.events;

import com.sabya.blackjack.domain.valueobjects.GameConfig;
import java.time.Instant;
import java.util.UUID;

public record GameCreatedEvent(
        UUID gameId,
        GameConfig config,
        Instant occurredOn
) implements DomainEvent {
    
    public GameCreatedEvent(UUID gameId, GameConfig config) {
        this(gameId, config, Instant.now());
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
        return "GameCreated";
    }
}


