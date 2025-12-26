package com.sabya.blackjack.infrastructure.readmodels;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PlayerBalanceViewRepository extends JpaRepository<PlayerBalanceView, UUID> {
    Optional<PlayerBalanceView> findByPlayerId(UUID playerId);
}


