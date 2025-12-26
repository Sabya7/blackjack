package com.sabya.blackjack.domain;

import com.sabya.blackjack.domain.valueobjects.Card;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
public class Shoe {
    private final List<Card> cards;
    private final int numberOfDecks;
    private final double penetrationThreshold;
    private int initialCardCount;

    public Shoe(int numberOfDecks) {
        this(numberOfDecks, 0.75);
    }

    public Shoe(int numberOfDecks, double penetrationThreshold) {
        if (numberOfDecks <= 0) {
            throw new IllegalArgumentException("Number of decks must be positive");
        }
        if (penetrationThreshold <= 0 || penetrationThreshold > 1.0) {
            throw new IllegalArgumentException("Penetration threshold must be between 0 and 1");
        }
        this.numberOfDecks = numberOfDecks;
        this.penetrationThreshold = penetrationThreshold;
        this.cards = new ArrayList<>();
        initializeShoe();
    }

    private void initializeShoe() {
        cards.clear();
        for (int i = 0; i < numberOfDecks; i++) {
            Deck deck = new Deck();
            deck.shuffle();
            while (!deck.isEmpty()) {
                cards.add(deck.dealCard());
            }
        }
        Collections.shuffle(cards);
        initialCardCount = cards.size();
    }

    public Card dealCard() {
        if (shouldReshuffle()) {
            reshuffle();
        }
        if (cards.isEmpty()) {
            throw new IllegalStateException("Cannot deal from empty shoe");
        }
        return cards.remove(cards.size() - 1);
    }

    public boolean shouldReshuffle() {
        if (cards.isEmpty()) {
            return true;
        }
        if (initialCardCount == 0) {
            return true;
        }
        int cardsDealt = initialCardCount - cards.size();
        double penetration = (double) cardsDealt / initialCardCount;
        return penetration >= penetrationThreshold;
    }

    public void reshuffle() {
        initializeShoe();
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    public int size() {
        return cards.size();
    }

    public int getCardsRemaining() {
        return cards.size();
    }

    public double getCurrentPenetration() {
        if (initialCardCount == 0) {
            return 0.0;
        }
        int cardsDealt = initialCardCount - cards.size();
        return (double) cardsDealt / initialCardCount;
    }
}