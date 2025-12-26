package com.sabya.blackjack.domain;

import com.sabya.blackjack.domain.events.DomainEvent;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
public abstract class AggregateRoot {
    protected UUID id;
    protected Long version = 0L;
    private List<DomainEvent> uncommittedEvents = new ArrayList<>();

    protected AggregateRoot() {
    }

    protected void apply(DomainEvent event) {
        handle(event);
    }

    protected void raise(DomainEvent event) {
        handle(event);
        uncommittedEvents.add(event);
    }


    protected void handle(DomainEvent event) {

    }

    public List<DomainEvent> getUncommittedEvents() {
        return new ArrayList<>(uncommittedEvents);
    }


    public void markEventsAsCommitted() {
        int eventsCount = uncommittedEvents.size();
        uncommittedEvents.clear();
        version += eventsCount; 
    }

    public void loadFromHistory(List<DomainEvent> events) {
        for (DomainEvent event : events) {
            handle(event);
            version++;
        }
    }
    
    protected void setId(UUID id) {
        this.id = id;
    }


    protected void setVersion(Long version) {
        this.version = version;
    }

    public boolean hasUncommittedEvents() {
        return !uncommittedEvents.isEmpty();
    }
}