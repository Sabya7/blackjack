package com.sabya.blackjack.infrastructure.eventstore;

import com.sabya.blackjack.domain.events.DomainEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class JpaEventStore implements EventStore {
    private final DomainEventEntityRepository repository;
    private final EventSerializer serializer;
    private final ApplicationEventPublisher eventPublisher;

    public JpaEventStore(DomainEventEntityRepository repository, EventSerializer serializer,
                        ApplicationEventPublisher eventPublisher) {
        this.repository = repository;
        this.serializer = serializer;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public void save(List<DomainEvent> events, Long expectedVersion) {
        if (events.isEmpty()) {
            return;
        }

        UUID aggregateId = events.get(0).getAggregateId();

        Long currentVersion = repository.findMaxVersionByAggregateId(aggregateId)
                .orElse(0L);

        if (!currentVersion.equals(expectedVersion)) {
            throw new ConcurrencyException(
                    String.format("Concurrency conflict: expected version %d, but current is %d",
                            expectedVersion, currentVersion)
            );
        }

        Long nextVersion = currentVersion + 1;
        for (DomainEvent event : events) {
            String eventData = serializer.serialize(event);
            DomainEventEntity entity = new DomainEventEntity(
                    aggregateId,
                    event.getEventType(),
                    eventData,
                    event.occurredOn(),
                    nextVersion
            );
            repository.save(entity);
            eventPublisher.publishEvent(event);
            nextVersion++;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<DomainEvent> getEvents(UUID aggregateId) {
        List<DomainEventEntity> entities = repository.findByAggregateIdOrderByVersionAsc(aggregateId);
        return deserializeEvents(entities);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DomainEvent> getEventsAfter(UUID aggregateId, Long fromVersion) {
        List<DomainEventEntity> entities = repository.findByAggregateIdAndVersionGreaterThanOrderByVersionAsc(
                aggregateId, fromVersion);
        return deserializeEvents(entities);
    }

    private List<DomainEvent> deserializeEvents(List<DomainEventEntity> entities) {
        return entities.stream()
                .map(entity -> serializer.deserialize(entity.getEventData(), entity.getEventType()))
                .collect(Collectors.toList());
    }
}
