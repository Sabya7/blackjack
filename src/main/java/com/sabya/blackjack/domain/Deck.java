package com.sabya.blackjack.domain;

import com.sabya.blackjack.domain.valueobjects.Card;
import com.sabya.blackjack.domain.valueobjects.Rank;
import com.sabya.blackjack.domain.valueobjects.Suit;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

public class Deck {
    private List<Card> cards;
    private static final SecureRandom random = new SecureRandom();

    public Deck() {
        this.cards = new ArrayList<>();

        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                cards.add(new Card(suit, rank));
            }
        }
    }

    public Deck(List<Card> cards) {
        this.cards = new ArrayList<>(cards);
    }

    public void shuffle() {
        for (int i = cards.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Card temp = cards.get(i);
            cards.set(i, cards.get(j));
            cards.set(j, temp);
        }
    }

    public Card dealCard() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("Cannot deal from empty deck");
        }
        return cards.remove(cards.size() - 1);
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    public int size() {
        return cards.size();
    }
}
