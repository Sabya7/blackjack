package com.sabya.blackjack.infrastructure.eventstore;

public class ConcurrencyException extends RuntimeException {
    public ConcurrencyException(String message) {
        super(message);
    }
}