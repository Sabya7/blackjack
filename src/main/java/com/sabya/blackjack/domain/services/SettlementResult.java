package com.sabya.blackjack.domain.services;

import java.math.BigDecimal;

public record SettlementResult(
        SettlementType type,
        BigDecimal payout
) {
    public enum SettlementType {
        WIN,
        BLACKJACK,
        PUSH,
        LOSE
    }
}