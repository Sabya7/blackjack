package com.sabya.blackjack.domain.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "blackjack.rules")
@Getter
@Setter
public class BlackjackConfig {
    private int decks = 6;
    private double penetrationThreshold = 0.75;
    private boolean dealerSoft17 = true;
    private int maxSplits = 3;
    private boolean allowInsurance = true;
    private boolean allowSurrender = true;
    private double minBet = 10.0;
    private double maxBet = 1000.0;
    private int maxPlayers = 7;
}


