package com.sabya.blackjack.domain.aggregates;

import com.sabya.blackjack.domain.AggregateRoot;
import com.sabya.blackjack.domain.Hand;
import com.sabya.blackjack.domain.Shoe;
import com.sabya.blackjack.domain.events.BetPlacedEvent;
import com.sabya.blackjack.domain.events.CardDealtEvent;
import com.sabya.blackjack.domain.events.DomainEvent;
import com.sabya.blackjack.domain.events.HandSettledEvent;
import com.sabya.blackjack.domain.events.HandSplitEvent;
import com.sabya.blackjack.domain.events.InsuranceSettledEvent;
import com.sabya.blackjack.domain.events.InsuranceTakenEvent;
import com.sabya.blackjack.domain.events.PlayerDoubledDownEvent;
import com.sabya.blackjack.domain.events.PlayerHitEvent;
import com.sabya.blackjack.domain.events.PlayerSurrenderedEvent;
import com.sabya.blackjack.domain.events.PlayerStoodEvent;
import com.sabya.blackjack.domain.events.RoundCompletedEvent;
import com.sabya.blackjack.domain.events.RoundStartedEvent;
import com.sabya.blackjack.domain.services.DealerRules;
import com.sabya.blackjack.domain.services.DealerService;
import com.sabya.blackjack.domain.services.SettlementResult;
import com.sabya.blackjack.domain.services.SettlementService;
import com.sabya.blackjack.domain.valueobjects.Card;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.*;

@Getter
public class Round extends AggregateRoot {
    private UUID gameId;
    private RoundState state;
    private List<UUID> playerIds;
    private Map<UUID, List<Hand>> playerHands;
    private Hand dealerHand;
    private Shoe shoe;
    private Map<UUID, BigDecimal> bets;
    private Map<UUID, BigDecimal> insuranceBets;
    private Set<UUID> surrenderedHands;
    private UUID currentPlayerId;
    private int currentPlayerIndex;
    private UUID currentHandId;
    private Card dealerHoleCard;
    private Card dealerUpCard;

    private static final UUID DEALER_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");

    public Round() {
        this.state = RoundState.BETTING;
        this.playerHands = new HashMap<>();
        this.bets = new HashMap<>();
        this.insuranceBets = new HashMap<>();
        this.surrenderedHands = new HashSet<>();
        this.dealerHand = new Hand();
        this.currentPlayerIndex = 0;
    }

    @Override
    protected void handle(DomainEvent event) {
        if (event instanceof RoundStartedEvent) {
            handle((RoundStartedEvent) event);
        } else if (event instanceof BetPlacedEvent) {
            handle((BetPlacedEvent) event);
        } else if (event instanceof CardDealtEvent) {
            handle((CardDealtEvent) event);
        } else if (event instanceof PlayerHitEvent) {
            handle((PlayerHitEvent) event);
        } else if (event instanceof PlayerStoodEvent) {
            handle((PlayerStoodEvent) event);
        } else if (event instanceof PlayerDoubledDownEvent) {
            handle((PlayerDoubledDownEvent) event);
        } else if (event instanceof HandSplitEvent) {
            handle((HandSplitEvent) event);
        } else if (event instanceof InsuranceTakenEvent) {
            handle((InsuranceTakenEvent) event);
        } else if (event instanceof InsuranceSettledEvent) {
            handle((InsuranceSettledEvent) event);
        } else if (event instanceof PlayerSurrenderedEvent) {
            handle((PlayerSurrenderedEvent) event);
        } else if (event instanceof HandSettledEvent) {
            handle((HandSettledEvent) event);
        } else if (event instanceof RoundCompletedEvent) {
            handle((RoundCompletedEvent) event);
        }
    }

    private void handle(RoundStartedEvent event) {
        this.gameId = event.gameId();
        this.playerIds = new ArrayList<>(event.playerIds());
        this.state = RoundState.BETTING;
        for (UUID playerId : playerIds) {
            this.playerHands.put(playerId, new ArrayList<>());
        }
    }

    private void handle(BetPlacedEvent event) {
        this.bets.put(event.playerId(), event.amount());
    }

    private void handle(CardDealtEvent event) {
        Card card = event.card();
        if (isDealer(event.recipientId())) {
            dealerHand.addCard(card);
        } else {
            List<Hand> hands = playerHands.get(event.recipientId());
            if (hands.isEmpty()) {
                Hand hand = new Hand();
                hand.addCard(card);
                hands.add(hand);
            } else {
                hands.get(0).addCard(card);
            }
        }
    }

    private void handle(PlayerHitEvent event) {
        List<Hand> hands = playerHands.get(event.playerId());
        if (hands != null && !hands.isEmpty()) {
            Hand hand = hands.stream()
                    .filter(h -> h.getId().equals(event.handId()))
                    .findFirst()
                    .orElse(null);
            if (hand != null) {
                hand.addCard(event.card());
            }
        }
    }

    private void handle(PlayerStoodEvent event) {
    }
    
    private void handle(PlayerDoubledDownEvent event) {
        List<Hand> hands = playerHands.get(event.playerId());
        if (hands != null && !hands.isEmpty()) {
            Hand hand = hands.stream()
                    .filter(h -> h.getId().equals(event.handId()))
                    .findFirst()
                    .orElse(null);
            if (hand != null) {
                hand.addCard(event.card());
            }
        }
        BigDecimal currentBet = bets.get(event.playerId());
        if (currentBet != null) {
            bets.put(event.playerId(), currentBet.add(event.additionalBet()));
        }
    }
    
    private void handle(HandSplitEvent event) {
        List<Hand> hands = playerHands.get(event.playerId());
        if (hands == null || hands.isEmpty()) {
            return;
        }
        
        Hand originalHand = hands.stream()
                .filter(h -> h.getId().equals(event.originalHandId()))
                .findFirst()
                .orElse(null);
        
        if (originalHand == null || originalHand.size() != 2) {
            return;
        }
        
        hands.remove(originalHand);
        
        List<Card> originalCards = originalHand.getCards();
        Card originalCard1 = originalCards.get(0);
        Card originalCard2 = originalCards.get(1);
        
        Hand hand1 = new Hand(event.newHandId1(), originalCard1);
        Hand hand2 = new Hand(event.newHandId2(), originalCard2);
        
        hand1.addCard(event.card1());
        hand2.addCard(event.card2());
        
        hands.add(hand1);
        hands.add(hand2);
        
        BigDecimal currentBet = bets.get(event.playerId());
        if (currentBet != null) {
            bets.put(event.playerId(), currentBet.add(event.additionalBet()));
        }
    }
    
    private void handle(InsuranceTakenEvent event) {
        insuranceBets.put(event.playerId(), event.amount());
    }
    
    private void handle(InsuranceSettledEvent event) {
    }
    
    private void handle(PlayerSurrenderedEvent event) {
        surrenderedHands.add(event.handId());
    }

    private void handle(HandSettledEvent event) {

    }

    private void handle(RoundCompletedEvent event) {
        this.state = RoundState.COMPLETED;
    }

    public void placeBet(UUID playerId, BigDecimal amount) {
        if (state != RoundState.BETTING) {
            throw new IllegalStateException("Cannot place bet in state: " + state);
        }
        if (!playerIds.contains(playerId)) {
            throw new IllegalArgumentException("Player not in this round: " + playerId);
        }
        if (bets.containsKey(playerId)) {
            throw new IllegalStateException("Bet already placed for player: " + playerId);
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Bet amount must be positive");
        }
        raise(new BetPlacedEvent(getId(), playerId, amount));
    }

    public void startDealing() {
        if (state != RoundState.BETTING) {
            throw new IllegalStateException("Cannot start dealing in state: " + state);
        }
        if (bets.size() != playerIds.size()) {
            throw new IllegalStateException("Not all players have placed bets");
        }
        this.state = RoundState.DEALING;
        dealInitialCards();
    }

    private boolean isDealer(UUID recipientId) {
        return DEALER_ID.equals(recipientId);
    }

    public void hit(UUID playerId, UUID handId) {
        if (state != RoundState.PLAYER_ACTIONS) {
            throw new IllegalStateException("Cannot hit in state: " + state);
        }
        
        if (!playerId.equals(currentPlayerId)) {
            throw new IllegalStateException("Not player's turn: " + playerId);
        }
        
        List<Hand> hands = playerHands.get(playerId);
        if (hands == null || hands.isEmpty()) {
            throw new IllegalStateException("Player has no hands: " + playerId);
        }
        
        Hand hand = hands.stream()
                .filter(h -> h.getId().equals(handId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Hand not found: " + handId));
        
        if (hand.isBusted()) {
            throw new IllegalStateException("Cannot hit on busted hand");
        }
        
        if (hand.getValue() == 21) {
            throw new IllegalStateException("Cannot hit on 21");
        }
        
        Card card = shoe.dealCard();
        
        raise(new PlayerHitEvent(getId(), playerId, handId, card));
        
        if (hand.isBusted() || hand.getValue() == 21) {
            moveToNextHandOrPlayer(playerId);
        }
    }
    
    public void stand(UUID playerId, UUID handId) {
        if (state != RoundState.PLAYER_ACTIONS) {
            throw new IllegalStateException("Cannot stand in state: " + state);
        }
        
        if (!playerId.equals(currentPlayerId)) {
            throw new IllegalStateException("Not player's turn: " + playerId);
        }
        
        List<Hand> hands = playerHands.get(playerId);
        if (hands == null || hands.isEmpty()) {
            throw new IllegalStateException("Player has no hands: " + playerId);
        }
        
        Hand hand = hands.stream()
                .filter(h -> h.getId().equals(handId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Hand not found: " + handId));
        
        if (hand.isBusted()) {
            throw new IllegalStateException("Cannot stand on busted hand");
        }
        
        raise(new PlayerStoodEvent(getId(), playerId, handId));
        
        moveToNextHandOrPlayer(playerId);
    }
    
    public void doubleDown(UUID playerId, UUID handId) {
        if (state != RoundState.PLAYER_ACTIONS) {
            throw new IllegalStateException("Cannot double down in state: " + state);
        }
        
        if (!playerId.equals(currentPlayerId)) {
            throw new IllegalStateException("Not player's turn: " + playerId);
        }
        
        List<Hand> hands = playerHands.get(playerId);
        if (hands == null || hands.isEmpty()) {
            throw new IllegalStateException("Player has no hands: " + playerId);
        }
        
        Hand hand = hands.stream()
                .filter(h -> h.getId().equals(handId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Hand not found: " + handId));
        
        if (hand.size() != 2) {
            throw new IllegalStateException("Double down only allowed on initial 2 cards");
        }
        
        if (hand.isBusted()) {
            throw new IllegalStateException("Cannot double down on busted hand");
        }
        
        if (hand.getValue() == 21) {
            throw new IllegalStateException("Cannot double down on 21");
        }
        
        BigDecimal bet = bets.get(playerId);
        if (bet == null) {
            throw new IllegalStateException("No bet found for player: " + playerId);
        }
        
        BigDecimal perHandBet = bet;
        if (hands.size() > 1) {
            perHandBet = bet.divide(new BigDecimal(hands.size()), 2, java.math.RoundingMode.HALF_UP);
        }
        
        BigDecimal additionalBet = perHandBet;
        Card card = shoe.dealCard();
        
        raise(new PlayerDoubledDownEvent(getId(), playerId, handId, additionalBet, card));
        
        moveToNextHandOrPlayer(playerId);
    }
    
    public void split(UUID playerId, UUID handId) {
        if (state != RoundState.PLAYER_ACTIONS) {
            throw new IllegalStateException("Cannot split in state: " + state);
        }
        
        if (!playerId.equals(currentPlayerId)) {
            throw new IllegalStateException("Not player's turn: " + playerId);
        }
        
        List<Hand> hands = playerHands.get(playerId);
        if (hands == null || hands.isEmpty()) {
            throw new IllegalStateException("Player has no hands: " + playerId);
        }
        
        Hand handToSplit = hands.stream()
                .filter(h -> h.getId().equals(handId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Hand not found: " + handId));
        
        if (!handToSplit.canSplit()) {
            throw new IllegalStateException("Hand cannot be split: must have 2 cards of same rank");
        }
        
        if (handToSplit.size() != 2) {
            throw new IllegalStateException("Can only split hands with exactly 2 cards");
        }
        
        BigDecimal currentBet = bets.get(playerId);
        if (currentBet == null) {
            throw new IllegalStateException("No bet found for player: " + playerId);
        }
        
        BigDecimal additionalBet = currentBet;
        
        UUID newHandId1 = UUID.randomUUID();
        UUID newHandId2 = UUID.randomUUID();
        
        Card dealtCard1 = shoe.dealCard();
        Card dealtCard2 = shoe.dealCard();
        
        raise(new HandSplitEvent(
                getId(),
                playerId,
                handId,
                newHandId1,
                newHandId2,
                dealtCard1,
                dealtCard2,
                additionalBet
        ));

    }
    
    public void surrender(UUID playerId, UUID handId) {
        if (state != RoundState.PLAYER_ACTIONS) {
            throw new IllegalStateException("Cannot surrender in state: " + state);
        }
        
        if (!playerId.equals(currentPlayerId)) {
            throw new IllegalStateException("Not player's turn: " + playerId);
        }
        
        List<Hand> hands = playerHands.get(playerId);
        if (hands == null || hands.isEmpty()) {
            throw new IllegalStateException("Player has no hands: " + playerId);
        }
        
        Hand hand = hands.stream()
                .filter(h -> h.getId().equals(handId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Hand not found: " + handId));
        
        if (hand.size() != 2) {
            throw new IllegalStateException("Can only surrender on initial two cards");
        }
        
        if (surrenderedHands.contains(handId)) {
            throw new IllegalStateException("Hand already surrendered: " + handId);
        }
        
        BigDecimal bet = bets.get(playerId);
        if (bet == null) {
            throw new IllegalStateException("No bet found for player: " + playerId);
        }
        
        BigDecimal perHandBet = bet;
        if (hands.size() > 1) {
            perHandBet = bet.divide(new BigDecimal(hands.size()), 2, java.math.RoundingMode.HALF_UP);
        }
        
        BigDecimal returnedAmount = perHandBet.divide(new BigDecimal("2"), 2, java.math.RoundingMode.HALF_UP);
        
        raise(new PlayerSurrenderedEvent(getId(), playerId, handId, perHandBet, returnedAmount));
        
        moveToNextPlayer();
    }
    
    public void takeInsurance(UUID playerId, BigDecimal amount) {
        if (state != RoundState.INSURANCE) {
            throw new IllegalStateException("Cannot take insurance in state: " + state);
        }
        
        if (!playerIds.contains(playerId)) {
            throw new IllegalArgumentException("Player not in this round: " + playerId);
        }
        
        if (dealerUpCard == null || dealerUpCard.getRank() != com.sabya.blackjack.domain.valueobjects.Rank.ACE) {
            throw new IllegalStateException("Insurance only available when dealer shows Ace");
        }
        
        BigDecimal originalBet = bets.get(playerId);
        if (originalBet == null) {
            throw new IllegalStateException("No bet found for player: " + playerId);
        }
        
        BigDecimal maxInsurance = originalBet.divide(new BigDecimal("2"), 2, java.math.RoundingMode.HALF_UP);
        if (amount.compareTo(maxInsurance) > 0) {
            throw new IllegalArgumentException("Insurance cannot exceed half of original bet: " + maxInsurance);
        }
        
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Insurance amount must be positive");
        }
        
        if (insuranceBets.containsKey(playerId)) {
            throw new IllegalStateException("Insurance already taken for player: " + playerId);
        }
        
        raise(new InsuranceTakenEvent(getId(), playerId, amount));
    }
    
    public void completeInsurancePhase() {
        if (state != RoundState.INSURANCE) {
            throw new IllegalStateException("Not in insurance phase");
        }
        
        boolean dealerHasBlackjack = dealerHand.isBlackjack();
        
        for (Map.Entry<UUID, BigDecimal> entry : insuranceBets.entrySet()) {
            UUID playerId = entry.getKey();
            BigDecimal insuranceBet = entry.getValue();
            
            if (dealerHasBlackjack) {
                BigDecimal payout = insuranceBet.multiply(new BigDecimal("2"));
                raise(new InsuranceSettledEvent(getId(), playerId, insuranceBet, payout));
            } else {
                raise(new InsuranceSettledEvent(getId(), playerId, insuranceBet, insuranceBet.negate()));
            }
        }
        
        if (dealerHasBlackjack) {
            revealDealerHoleCard();
            this.state = RoundState.SETTLEMENT;
        } else {
            this.state = RoundState.PLAYER_ACTIONS;
            this.currentPlayerIndex = 0;
            if (!playerIds.isEmpty()) {
                this.currentPlayerId = playerIds.get(0);
                initializeCurrentHand();
            }
        }
    }


    private void moveToNextHandOrPlayer(UUID playerId) {
        List<Hand> hands = playerHands.get(playerId);
        if (hands == null || hands.isEmpty()) {
            moveToNextPlayer();
            return;
        }
        
        UUID nextHandId = null;
        for (Hand hand : hands) {
            UUID handId = hand.getId();
            if (surrenderedHands.contains(handId)) {
                continue;
            }
            if (hand.isBusted()) {
                continue;
            }
            if (hand.getValue() == 21 && hand.size() == 2 && hand.isBlackjack()) {
                continue;
            }
            if (hand.getValue() == 21 && hand.size() > 2) {
                continue;
            }
            nextHandId = handId;
            break;
        }
        
        if (nextHandId == null) {

            moveToNextPlayer();
        } else {
            this.currentHandId = nextHandId;
        }
    }

    private void moveToNextPlayer() {
        currentPlayerIndex++;
        currentHandId = null;
        
        if (currentPlayerIndex >= playerIds.size()) {
            this.state = RoundState.DEALER_ACTION;
            this.currentPlayerId = null;
        } else {
            this.currentPlayerId = playerIds.get(currentPlayerIndex);
            List<Hand> hands = playerHands.get(currentPlayerId);
            if (hands != null && !hands.isEmpty()) {
                for (Hand hand : hands) {
                    UUID handId = hand.getId();
                    if (surrenderedHands.contains(handId)) {
                        continue;
                    }
                    if (hand.isBusted()) {
                        continue;
                    }
                    if (hand.getValue() == 21) {
                        continue;
                    }
                    this.currentHandId = handId;
                    break;
                }
            }
        }
    }
    

    private void initializeCurrentHand() {
        if (currentPlayerId == null) {
            this.currentHandId = null;
            return;
        }
        
        List<Hand> hands = playerHands.get(currentPlayerId);
        if (hands == null || hands.isEmpty()) {
            this.currentHandId = null;
            return;
        }
        
        for (Hand hand : hands) {
            UUID handId = hand.getId();
            if (surrenderedHands.contains(handId)) {
                continue;
            }
            if (hand.isBusted()) {
                continue;
            }
            if (hand.getValue() == 21) {
                continue;
            }
            this.currentHandId = handId;
            return;
        }
        
        this.currentHandId = null;
    }

    public static Round startRound(UUID roundId, UUID gameId, List<UUID> playerIds, Shoe shoe) {
        Round round = new Round();
        round.setId(roundId);
        round.gameId = gameId;
        round.playerIds = new ArrayList<>(playerIds);
        round.shoe = shoe;

        for (UUID playerId : playerIds) {
            round.playerHands.put(playerId, new ArrayList<>());
        }

        round.raise(new RoundStartedEvent(roundId, gameId, playerIds));
        return round;
    }

    private void dealInitialCards() {
        for (UUID playerId : playerIds) {
            Card card = shoe.dealCard();
            raise(new CardDealtEvent(getId(), playerId, card, true));
        }
        Card dealerCard1 = shoe.dealCard();
        dealerUpCard = dealerCard1;
        raise(new CardDealtEvent(getId(), DEALER_ID, dealerCard1, true));

        for (UUID playerId : playerIds) {
            Card card = shoe.dealCard();
            raise(new CardDealtEvent(getId(), playerId, card, true));
        }

        Card dealerCard2 = shoe.dealCard();
        dealerHoleCard = dealerCard2;
        dealerHand.addCard(dealerCard2);

        if (dealerUpCard.getRank() == com.sabya.blackjack.domain.valueobjects.Rank.ACE) {
            this.state = RoundState.INSURANCE;
            this.currentPlayerIndex = 0;
            if (!playerIds.isEmpty()) {
                this.currentPlayerId = playerIds.get(0);
            }
        } else {
            this.state = RoundState.PLAYER_ACTIONS;
            this.currentPlayerIndex = 0;
            if (!playerIds.isEmpty()) {
                this.currentPlayerId = playerIds.get(0);
            }
        }
    }

    public void playDealerHand(DealerService dealerService, DealerRules rules) {
        if (state != RoundState.DEALER_ACTION) {
            throw new IllegalStateException("Cannot play dealer hand in state: " + state);
        }

        revealDealerHoleCard();

        while (dealerService.shouldHit(dealerHand, rules) && !dealerHand.isBusted()) {
            Card card = shoe.dealCard();
            raise(new CardDealtEvent(getId(), DEALER_ID, card, true));
        }

        this.state = RoundState.SETTLEMENT;
    }

    private void revealDealerHoleCard() {
        if (dealerHoleCard != null) {
            raise(new CardDealtEvent(getId(), DEALER_ID, dealerHoleCard, true));
            dealerHoleCard = null;
        }
    }

    public void settleRound(SettlementService settlementService) {
        if (state != RoundState.SETTLEMENT) {
            throw new IllegalStateException("Cannot settle round in state: " + state);
        }
        
        for (UUID playerId : playerIds) {
            List<Hand> hands = playerHands.get(playerId);
            if (hands == null || hands.isEmpty()) {
                continue;
            }
            
            BigDecimal bet = bets.get(playerId);
            if (bet == null) {
                continue;
            }
            
            BigDecimal perHandBet = bet;
            if (hands.size() > 1) {
                perHandBet = bet.divide(new BigDecimal(hands.size()), 2, java.math.RoundingMode.HALF_UP);
            }
            
            for (Hand hand : hands) {
                UUID handId = hand.getId();
                
                if (surrenderedHands.contains(handId)) {
                    continue;
                }
                
                SettlementResult result = settlementService.settleHand(hand, dealerHand, perHandBet);
                
                raise(new HandSettledEvent(
                    getId(),
                    playerId,
                    handId,
                    result.type(),
                    result.payout()
                ));
            }
        }
        
        raise(new RoundCompletedEvent(getId()));
    }
}

