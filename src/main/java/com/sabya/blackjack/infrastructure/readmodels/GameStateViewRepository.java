package com.sabya.blackjack.infrastructure.readmodels;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface GameStateViewRepository extends JpaRepository<GameStateView, UUID> {
    Optional<GameStateView> findByRoundId(UUID roundId);
}


