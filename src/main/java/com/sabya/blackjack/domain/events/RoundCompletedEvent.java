package com.sabya.blackjack.domain.events;

import java.time.Instant;
import java.util.UUID;

public record RoundCompletedEvent(
        UUID roundId,
        Instant occurredOn
) implements DomainEvent {

    public RoundCompletedEvent(UUID roundId) {
        this(roundId, Instant.now());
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
        return "RoundCompleted";
    }
}