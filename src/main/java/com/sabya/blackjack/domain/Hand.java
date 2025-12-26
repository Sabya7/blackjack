package com.sabya.blackjack.domain;

import com.sabya.blackjack.domain.valueobjects.Card;
import com.sabya.blackjack.domain.valueobjects.Rank;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Hand {
    private UUID id;
    private List<Card> cards;

    public Hand() {
        this.id = UUID.randomUUID();
        this.cards = new ArrayList<>();
    }

    public Hand(Card card) {
        this.id = UUID.randomUUID();
        this.cards = new ArrayList<>();
        if (card == null) {
            throw new IllegalArgumentException("Card cannot be null");
        }
        this.cards.add(card);
    }
    
    public Hand(UUID id, Card card) {
        this.id = id;
        this.cards = new ArrayList<>();
        if (card == null) {
            throw new IllegalArgumentException("Card cannot be null");
        }
        this.cards.add(card);
    }
    
    public UUID getId() {
        return id;
    }

    public void addCard(Card card) {
        if (card == null) {
            throw new IllegalArgumentException("Card cannot be null");
        }
        cards.add(card);
    }

    public List<Card> getCards() {
        return Collections.unmodifiableList(cards);
    }

    public int getValue() {
        int value = 0;
        int aceCount = 0;

        for (Card card : cards) {
            if (card.getRank() == Rank.ACE) {
                aceCount++;
            } else {
                value += card.getPointValue();
            }
        }

        for (int i = 0; i < aceCount; i++) {
            if (value + 11 <= 21) {
                value += 11;
            } else {
                value += 1;
            }
        }

        return value;
    }

    public boolean isBlackjack() {
        return cards.size() == 2 && getValue() == 21;
    }

    public boolean isBusted() {
        return getValue() > 21;
    }

    public boolean canSplit() {
        if (cards.size() != 2) {
            return false;
        }
        return cards.get(0).getRank() == cards.get(1).getRank();
    }

    public boolean isSoft() {
        int value = 0;
        int aceCount = 0;

        for (Card card : cards) {
            if (card.getRank() == Rank.ACE) {
                aceCount++;
            } else {
                value += card.getPointValue();
            }
        }

        for (int i = 0; i < aceCount; i++) {
            if (value + 11 <= 21) {
                return true;
            }
            value += 1;
        }
        return false;
    }

    public int size() {
        return cards.size();
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }
}