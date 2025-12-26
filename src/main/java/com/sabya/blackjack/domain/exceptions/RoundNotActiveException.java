package com.sabya.blackjack.domain.exceptions;

public class RoundNotActiveException extends RuntimeException {
    public RoundNotActiveException(String message) {
        super(message);
    }
    
    public RoundNotActiveException(String message, Throwable cause) {
        super(message, cause);
    }
}


