package com.sabya.blackjack.domain.aggregates;

public enum RoundState {
    BETTING,
    DEALING,
    INSURANCE,
    PLAYER_ACTIONS,
    DEALER_ACTION,
    SETTLEMENT,
    COMPLETED
}


