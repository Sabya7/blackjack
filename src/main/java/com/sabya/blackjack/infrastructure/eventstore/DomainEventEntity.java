package com.sabya.blackjack.infrastructure.eventstore;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "domain_events", indexes = {
        @Index(name = "idx_aggregate_id", columnList = "aggregateId"),
        @Index(name = "idx_aggregate_version", columnList = "aggregateId,version")
})
@Getter
public class DomainEventEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID eventId;

    @Column(nullable = false)
    private UUID aggregateId;

    @Column(nullable = false)
    private String eventType;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String eventData;

    @Column(nullable = false)
    private Instant timestamp;

    @Column(nullable = false)
    private Long version;

    protected DomainEventEntity() {
    }

    public DomainEventEntity(UUID aggregateId, String eventType, String eventData, Instant timestamp, Long version) {
        this.aggregateId = aggregateId;
        this.eventType = eventType;
        this.eventData = eventData;
        this.timestamp = timestamp;
        this.version = version;
    }
}