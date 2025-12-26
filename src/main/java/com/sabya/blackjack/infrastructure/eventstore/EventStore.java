package com.sabya.blackjack.infrastructure.eventstore;

import com.sabya.blackjack.domain.events.DomainEvent;
import java.util.List;
import java.util.UUID;

public interface EventStore {
    void save(List<DomainEvent> events, Long expectedVersion);

    List<DomainEvent> getEvents(UUID aggregateId);

    List<DomainEvent> getEventsAfter(UUID aggregateId, Long fromVersion);
}