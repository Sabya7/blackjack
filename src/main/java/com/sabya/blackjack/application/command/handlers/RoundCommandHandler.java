package com.sabya.blackjack.application.command.handlers;

import com.sabya.blackjack.application.command.DoubleDownCommand;
import com.sabya.blackjack.application.command.HitCommand;
import com.sabya.blackjack.application.command.InsuranceCommand;
import com.sabya.blackjack.application.command.PlaceBetCommand;
import com.sabya.blackjack.application.command.SplitCommand;
import com.sabya.blackjack.application.command.StandCommand;
import com.sabya.blackjack.application.command.SurrenderCommand;
import com.sabya.blackjack.domain.aggregates.Round;
import com.sabya.blackjack.domain.aggregates.RoundState;
import com.sabya.blackjack.domain.config.BlackjackConfig;
import com.sabya.blackjack.domain.services.DealerRules;
import com.sabya.blackjack.domain.services.DealerService;
import com.sabya.blackjack.domain.services.SettlementService;
import com.sabya.blackjack.infrastructure.eventstore.EventStore;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RoundCommandHandler {
    private final EventStore eventStore;
    private final SettlementService settlementService;
    private final DealerService dealerService;
    private final BlackjackConfig config;
    
    public RoundCommandHandler(EventStore eventStore, SettlementService settlementService, 
                              DealerService dealerService, BlackjackConfig config) {
        this.eventStore = eventStore;
        this.settlementService = settlementService;
        this.dealerService = dealerService;
        this.config = config;
    }
    
    @Transactional
    public void handle(PlaceBetCommand command) {
        Round round = loadRound(command.roundId());
        round.placeBet(command.playerId(), command.amount());
        saveRound(round);
    }
    
    @Transactional
    public void handle(HitCommand command) {
        Round round = loadRound(command.roundId());
        round.hit(command.playerId(), command.handId());
        saveRound(round);
    }
    
    @Transactional
    public void handle(StandCommand command) {
        Round round = loadRound(command.roundId());
        round.stand(command.playerId(), command.handId());
        saveRound(round);
    }
    
    @Transactional
    public void handle(DoubleDownCommand command) {
        Round round = loadRound(command.roundId());
        round.doubleDown(command.playerId(), command.handId());
        saveRound(round);
    }
    
    @Transactional
    public void handle(SplitCommand command) {
        Round round = loadRound(command.roundId());
        round.split(command.playerId(), command.handId());
        saveRound(round);
    }
    
    @Transactional
    public void handle(InsuranceCommand command) {
        Round round = loadRound(command.roundId());
        round.takeInsurance(command.playerId(), command.amount());
        saveRound(round);
    }
    
    @Transactional
    public void handle(SurrenderCommand command) {
        Round round = loadRound(command.roundId());
        round.surrender(command.playerId(), command.handId());
        saveRound(round);
    }
    
    @Transactional
    public void handleCompleteInsurancePhase(UUID roundId) {
        Round round = loadRound(roundId);
        round.completeInsurancePhase();
        saveRound(round);
    }
    

    @Transactional
    public void handlePlayDealerHand(UUID roundId, DealerRules rules) {
        Round round = loadRound(roundId);
        round.playDealerHand(dealerService, rules);
        saveRound(round);
    }
    
    @Transactional
    public void handleStartDealing(UUID roundId) {
        Round round = loadRound(roundId);
        round.startDealing();
        saveRound(round);
    }
    
    private Round loadRound(UUID roundId) {
        var events = eventStore.getEvents(roundId);
        Round round = new Round();
        round.loadFromHistory(events);
        return round;
    }
    
    private void saveRound(Round round) {
        var uncommittedEvents = round.getUncommittedEvents();
        
        if (!uncommittedEvents.isEmpty()) {
            Long expectedVersion = round.getVersion();
            
            eventStore.save(uncommittedEvents, expectedVersion);
            round.markEventsAsCommitted();
        }
        
        if (round.getState() == RoundState.DEALER_ACTION) {
            DealerRules rules = config.isDealerSoft17() 
                    ? DealerRules.HIT_ON_SOFT_17 
                    : DealerRules.STAND_ON_SOFT_17;
            
            round.playDealerHand(dealerService, rules);
            saveRound(round);
        }
        
        if (round.getState() == RoundState.SETTLEMENT) {
            round.settleRound(settlementService);
            saveRound(round);
        }
    }
}

