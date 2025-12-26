package com.sabya.blackjack.infrastructure.readmodels;

import com.sabya.blackjack.domain.aggregates.RoundState;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.*;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "game_state_view", indexes = {
        @Index(name = "idx_round_id", columnList = "roundId"),
        @Index(name = "idx_game_id", columnList = "gameId"),
        @Index(name = "idx_state", columnList = "state")
})
@Getter
@Setter
public class GameStateView {
    @Id
    private UUID roundId;

    @Column(nullable = false)
    private UUID gameId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoundState state;

    @ElementCollection
    @CollectionTable(name = "game_state_players", joinColumns = @JoinColumn(name = "round_id"))
    @Column(name = "player_id")
    @OrderColumn(name = "player_order")
    private List<UUID> playerIds = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "game_state_bets", joinColumns = @JoinColumn(name = "round_id"))
    @MapKeyColumn(name = "player_id")
    @Column(name = "bet_amount", nullable = false)
    private Map<UUID, String> bets = new HashMap<>();

    @Column(columnDefinition = "TEXT")
    private String playerHandsJson;

    @Column(columnDefinition = "TEXT")
    private String dealerHandJson;

    @Column(columnDefinition = "TEXT")
    private String settlementResultsJson;

    @Column
    private UUID currentPlayerId;

    @Column(nullable = false)
    private Instant lastUpdated;

    @Version
    private Long version;

    public GameStateView() {
    }

    public GameStateView(UUID roundId, UUID gameId) {
        this.roundId = roundId;
        this.gameId = gameId;
        this.state = RoundState.BETTING;
        this.lastUpdated = Instant.now();
    }
}

