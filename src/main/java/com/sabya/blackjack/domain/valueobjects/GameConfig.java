package com.sabya.blackjack.domain.valueobjects;

import com.sabya.blackjack.domain.services.DealerRules;
import lombok.Value;

import java.math.BigDecimal;

@Value
public class GameConfig {
    int numberOfDecks;
    double penetrationThreshold;
    DealerRules dealerRules;
    BigDecimal minBet;
    BigDecimal maxBet;
    int maxPlayers;
    
    public GameConfig(int numberOfDecks, double penetrationThreshold, DealerRules dealerRules,
                     BigDecimal minBet, BigDecimal maxBet, int maxPlayers) {
        if (numberOfDecks <= 0) {
            throw new IllegalArgumentException("Number of decks must be positive");
        }
        if (penetrationThreshold <= 0 || penetrationThreshold > 1.0) {
            throw new IllegalArgumentException("Penetration threshold must be between 0 and 1");
        }
        if (dealerRules == null) {
            throw new IllegalArgumentException("Dealer rules cannot be null");
        }
        if (minBet == null || minBet.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Min bet must be positive");
        }
        if (maxBet == null || maxBet.compareTo(minBet) < 0) {
            throw new IllegalArgumentException("Max bet must be >= min bet");
        }
        if (maxPlayers <= 0) {
            throw new IllegalArgumentException("Max players must be positive");
        }
        this.numberOfDecks = numberOfDecks;
        this.penetrationThreshold = penetrationThreshold;
        this.dealerRules = dealerRules;
        this.minBet = minBet;
        this.maxBet = maxBet;
        this.maxPlayers = maxPlayers;
    }
}


