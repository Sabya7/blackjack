package com.sabya.blackjack.application.command;


import java.math.BigDecimal;
import java.util.UUID;

public record PlaceBetCommand(
        UUID roundId,
        UUID playerId,
        BigDecimal amount
) {
    public PlaceBetCommand {
        if (roundId == null) {
            throw new IllegalArgumentException("Round ID cannot be null");
        }
        if (playerId == null) {
            throw new IllegalArgumentException("Player ID cannot be null");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Bet amount must be positive");
        }
    }
}
