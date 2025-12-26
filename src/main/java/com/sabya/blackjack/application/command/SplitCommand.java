package com.sabya.blackjack.application.command;

import java.util.UUID;

public record SplitCommand(
        UUID roundId,
        UUID playerId,
        UUID handId
) {
    public SplitCommand {
        if (roundId == null) {
            throw new IllegalArgumentException("Round ID cannot be null");
        }
        if (playerId == null) {
            throw new IllegalArgumentException("Player ID cannot be null");
        }
        if (handId == null) {
            throw new IllegalArgumentException("Hand ID cannot be null");
        }
    }
}


