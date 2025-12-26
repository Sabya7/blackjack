package com.sabya.blackjack.infrastructure.eventstore;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sabya.blackjack.domain.events.*;
import org.springframework.stereotype.Component;

@Component
public class EventSerializer {
    private final ObjectMapper objectMapper;

    public EventSerializer() {
        this.objectMapper = new ObjectMapper();
    }

    public String serialize(DomainEvent event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize event: " + event.getEventType(), e);
        }
    }

    public DomainEvent deserialize(String eventData, String eventType) {
        try {
            Class<? extends DomainEvent> eventClass = getEventClass(eventType);
            return objectMapper.readValue(eventData, eventClass);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize event: " + eventType, e);
        }
    }

    @SuppressWarnings("unchecked")
    private Class<? extends DomainEvent> getEventClass(String eventType) {
        return switch (eventType) {
            case "GameCreated" -> GameCreatedEvent.class;
            case "PlayerJoined" -> PlayerJoinedEvent.class;
            case "PlayerLeft" -> PlayerLeftEvent.class;
            case "RoundCreated" -> RoundCreatedEvent.class;
            case "RoundStarted" -> RoundStartedEvent.class;
            case "BetPlaced" -> BetPlacedEvent.class;
            case "CardDealt" -> CardDealtEvent.class;
            case "PlayerHit" -> PlayerHitEvent.class;
            case "PlayerStood" -> PlayerStoodEvent.class;
            case "PlayerDoubledDown" -> PlayerDoubledDownEvent.class;
            case "HandSplit" -> HandSplitEvent.class;
            case "InsuranceTaken" -> InsuranceTakenEvent.class;
            case "InsuranceSettled" -> InsuranceSettledEvent.class;
            case "PlayerSurrendered" -> PlayerSurrenderedEvent.class;
            case "HandSettled" -> HandSettledEvent.class;
            case "RoundCompleted" -> RoundCompletedEvent.class;
            default -> throw new IllegalArgumentException("Unknown event type: " + eventType);
        };
    }
}
