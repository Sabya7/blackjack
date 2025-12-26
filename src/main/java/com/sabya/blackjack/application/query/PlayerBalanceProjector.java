package com.sabya.blackjack.application.query;

import com.sabya.blackjack.domain.events.BetPlacedEvent;
import com.sabya.blackjack.domain.events.HandSplitEvent;
import com.sabya.blackjack.domain.events.HandSettledEvent;
import com.sabya.blackjack.domain.events.InsuranceSettledEvent;
import com.sabya.blackjack.domain.events.InsuranceTakenEvent;
import com.sabya.blackjack.domain.events.PlayerDoubledDownEvent;
import com.sabya.blackjack.domain.events.PlayerSurrenderedEvent;
import com.sabya.blackjack.infrastructure.readmodels.PlayerBalanceView;
import com.sabya.blackjack.infrastructure.readmodels.PlayerBalanceViewRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
public class PlayerBalanceProjector {
    private final PlayerBalanceViewRepository repository;
    
    public PlayerBalanceProjector(PlayerBalanceViewRepository repository) {
        this.repository = repository;
    }
    
    @EventListener
    @Transactional
    public void on(BetPlacedEvent event) {
        PlayerBalanceView view = repository.findByPlayerId(event.playerId())
                .orElseThrow(() -> new IllegalStateException(
                        "Player balance not found for player: " + event.playerId()));
        
        BigDecimal newBalance = view.getBalance().subtract(event.amount());
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException(
                    "Insufficient balance: " + view.getBalance() + " < " + event.amount());
        }
        
        view.setBalance(newBalance);
        view.setLastUpdated(event.occurredOn());
        repository.save(view);
    }
    
    @EventListener
    @Transactional
    public void on(PlayerDoubledDownEvent event) {
        PlayerBalanceView view = repository.findByPlayerId(event.playerId())
                .orElseThrow(() -> new IllegalStateException(
                        "Player balance not found for player: " + event.playerId()));
        
        BigDecimal newBalance = view.getBalance().subtract(event.additionalBet());
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException(
                    "Insufficient balance for double down: " + view.getBalance() + " < " + event.additionalBet());
        }
        
        view.setBalance(newBalance);
        view.setLastUpdated(event.occurredOn());
        repository.save(view);
    }
    
    @EventListener
    @Transactional
    public void on(HandSplitEvent event) {
        PlayerBalanceView view = repository.findByPlayerId(event.playerId())
                .orElseThrow(() -> new IllegalStateException(
                        "Player balance not found for player: " + event.playerId()));
        
        BigDecimal newBalance = view.getBalance().subtract(event.additionalBet());
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException(
                    "Insufficient balance for split: " + view.getBalance() + " < " + event.additionalBet());
        }
        
        view.setBalance(newBalance);
        view.setLastUpdated(event.occurredOn());
        repository.save(view);
    }
    
    @EventListener
    @Transactional
    public void on(InsuranceTakenEvent event) {
        PlayerBalanceView view = repository.findByPlayerId(event.playerId())
                .orElseThrow(() -> new IllegalStateException(
                        "Player balance not found for player: " + event.playerId()));
        
        BigDecimal newBalance = view.getBalance().subtract(event.amount());
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException(
                    "Insufficient balance for insurance: " + view.getBalance() + " < " + event.amount());
        }
        
        view.setBalance(newBalance);
        view.setLastUpdated(event.occurredOn());
        repository.save(view);
    }
    
    @EventListener
    @Transactional
    public void on(InsuranceSettledEvent event) {
        PlayerBalanceView view = repository.findByPlayerId(event.playerId())
                .orElseThrow(() -> new IllegalStateException(
                        "Player balance not found for player: " + event.playerId()));
        
        BigDecimal newBalance = view.getBalance().add(event.payout());
        view.setBalance(newBalance);
        view.setLastUpdated(event.occurredOn());
        repository.save(view);
    }
    
    @EventListener
    @Transactional
    public void on(PlayerSurrenderedEvent event) {
        PlayerBalanceView view = repository.findByPlayerId(event.playerId())
                .orElseThrow(() -> new IllegalStateException(
                        "Player balance not found for player: " + event.playerId()));
        
        BigDecimal newBalance = view.getBalance().add(event.returnedAmount());
        view.setBalance(newBalance);
        view.setLastUpdated(event.occurredOn());
        repository.save(view);
    }
    
    @EventListener
    @Transactional
    public void on(HandSettledEvent event) {
        PlayerBalanceView view = repository.findByPlayerId(event.playerId())
                .orElseThrow(() -> new IllegalStateException(
                        "Player balance not found for player: " + event.playerId()));
        

        BigDecimal newBalance = view.getBalance().add(event.payout());
        view.setBalance(newBalance);
        view.setLastUpdated(event.occurredOn());
        repository.save(view);
    }
}

