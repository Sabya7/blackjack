package com.sabya.blackjack.infrastructure.eventstore;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DomainEventEntityRepository extends JpaRepository<DomainEventEntity, UUID> {

    List<DomainEventEntity> findByAggregateIdOrderByVersionAsc(UUID aggregateId);

    List<DomainEventEntity> findByAggregateIdAndVersionGreaterThanOrderByVersionAsc(
            UUID aggregateId, Long fromVersion);

    @Query("SELECT MAX(e.version) FROM DomainEventEntity e WHERE e.aggregateId = :aggregateId")
    Optional<Long> findMaxVersionByAggregateId(@Param("aggregateId") UUID aggregateId);
}
