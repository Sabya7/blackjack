package com.sabya.blackjack.domain.events;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RoundStartedEvent(
        UUID roundId,
        UUID gameId,
        List<UUID> playerIds,
        Instant occurredOn
) implements DomainEvent {

    public RoundStartedEvent(UUID roundId, UUID gameId, List<UUID> playerIds) {
        this(roundId, gameId, playerIds, Instant.now());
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
        return "RoundStarted";
    }
}