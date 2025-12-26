package com.sabya.blackjack.domain.aggregates;

import com.sabya.blackjack.domain.AggregateRoot;
import com.sabya.blackjack.domain.Shoe;
import com.sabya.blackjack.domain.events.DomainEvent;
import com.sabya.blackjack.domain.events.GameCreatedEvent;
import com.sabya.blackjack.domain.events.PlayerJoinedEvent;
import com.sabya.blackjack.domain.events.PlayerLeftEvent;
import com.sabya.blackjack.domain.events.RoundCreatedEvent;
import com.sabya.blackjack.domain.valueobjects.GameConfig;
import lombok.Getter;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
public class Game extends AggregateRoot {
    private GameConfig config;
    private Set<UUID> playerIds;
    private UUID currentRoundId;
    private Shoe shoe;
    
    public Game() {
        this.playerIds = new HashSet<>();
    }
    
    @Override
    protected void handle(DomainEvent event) {
        if (event instanceof GameCreatedEvent) {
            handle((GameCreatedEvent) event);
        } else if (event instanceof PlayerJoinedEvent) {
            handle((PlayerJoinedEvent) event);
        } else if (event instanceof PlayerLeftEvent) {
            handle((PlayerLeftEvent) event);
        } else if (event instanceof RoundCreatedEvent) {
            handle((RoundCreatedEvent) event);
        }
    }
    
    private void handle(GameCreatedEvent event) {
        this.config = event.config();
        this.shoe = new Shoe(config.getNumberOfDecks(), config.getPenetrationThreshold());
    }
    
    private void handle(PlayerJoinedEvent event) {
        playerIds.add(event.playerId());
    }
    
    private void handle(PlayerLeftEvent event) {
        playerIds.remove(event.playerId());
    }
    
    private void handle(RoundCreatedEvent event) {
        this.currentRoundId = event.roundId();
    }
    
    public static Game create(UUID gameId, GameConfig config) {
        Game game = new Game();
        game.setId(gameId);
        game.raise(new GameCreatedEvent(gameId, config));
        return game;
    }
    
    public void joinPlayer(UUID playerId) {
        if (playerId == null) {
            throw new IllegalArgumentException("Player ID cannot be null");
        }
        
        if (playerIds.contains(playerId)) {
            throw new IllegalStateException("Player already in game: " + playerId);
        }
        
        if (playerIds.size() >= config.getMaxPlayers()) {
            throw new IllegalStateException("Game is full. Max players: " + config.getMaxPlayers());
        }
        
        if (currentRoundId != null) {
            throw new IllegalStateException("Cannot join during active round: " + currentRoundId);
        }
        
        raise(new PlayerJoinedEvent(getId(), playerId));
    }
    
    public void leavePlayer(UUID playerId) {
        if (playerId == null) {
            throw new IllegalArgumentException("Player ID cannot be null");
        }
        
        if (!playerIds.contains(playerId)) {
            throw new IllegalStateException("Player not in game: " + playerId);
        }
        
        if (currentRoundId != null) {
            throw new IllegalStateException("Cannot leave during active round: " + currentRoundId);
        }
        
        raise(new PlayerLeftEvent(getId(), playerId));
    }
    
    public UUID startNewRound() {
        if (playerIds.isEmpty()) {
            throw new IllegalStateException("Cannot start round with no players");
        }
        
        if (currentRoundId != null) {
            throw new IllegalStateException("Round already in progress: " + currentRoundId);
        }
        
        UUID roundId = UUID.randomUUID();
        raise(new RoundCreatedEvent(getId(), roundId));
        return roundId;
    }
    
    public void completeRound() {
        this.currentRoundId = null;
    }
    
    public Shoe getShoe() {
        return shoe;
    }
}

