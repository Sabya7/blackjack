package com.sabya.blackjack.infrastructure.readmodels;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "player_balance_view", indexes = {
        @Index(name = "idx_player_id", columnList = "playerId")
})
@Getter
@Setter
public class PlayerBalanceView {
    @Id
    private UUID playerId;
    
    @Column(nullable = false)
    private String playerName;
    
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;
    
    @Column(nullable = false)
    private Instant lastUpdated;
    
    @Version
    private Long version;
    
    public PlayerBalanceView() {
    }
    
    public PlayerBalanceView(UUID playerId, String playerName, BigDecimal balance) {
        this.playerId = playerId;
        this.playerName = playerName;
        this.balance = balance;
        this.lastUpdated = Instant.now();
    }
}


