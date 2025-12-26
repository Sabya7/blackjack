package com.sabya.blackjack.domain.events;

import java.time.Instant;
import java.util.UUID;

public interface DomainEvent {
    UUID getAggregateId();
    Instant occurredOn();
    String getEventType();
}