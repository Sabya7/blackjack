package com.sabya.blackjack.domain.events;

import com.sabya.blackjack.domain.valueobjects.Card;

import java.time.Instant;
import java.util.UUID;

public record CardDealtEvent(
        UUID roundId,
        UUID recipientId,
        Card card,
        boolean faceUp,
        Instant occurredOn
) implements DomainEvent {
    
    public CardDealtEvent(UUID roundId, UUID recipientId, Card card, boolean faceUp) {
        this(roundId, recipientId, card, faceUp, Instant.now());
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
        return "CardDealt";
    }
}
