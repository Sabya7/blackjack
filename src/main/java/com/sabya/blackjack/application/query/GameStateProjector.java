package com.sabya.blackjack.application.query;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.MapType;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.sabya.blackjack.domain.aggregates.RoundState;
import com.sabya.blackjack.domain.events.BetPlacedEvent;
import com.sabya.blackjack.domain.events.CardDealtEvent;
import com.sabya.blackjack.domain.events.HandSplitEvent;
import com.sabya.blackjack.domain.events.HandSettledEvent;
import com.sabya.blackjack.domain.events.InsuranceSettledEvent;
import com.sabya.blackjack.domain.events.InsuranceTakenEvent;
import com.sabya.blackjack.domain.events.PlayerDoubledDownEvent;
import com.sabya.blackjack.domain.events.PlayerHitEvent;
import com.sabya.blackjack.domain.events.PlayerSurrenderedEvent;
import com.sabya.blackjack.domain.events.PlayerStoodEvent;
import com.sabya.blackjack.domain.events.RoundCompletedEvent;
import com.sabya.blackjack.domain.events.RoundStartedEvent;
import com.sabya.blackjack.domain.services.SettlementResult;
import com.sabya.blackjack.domain.valueobjects.Card;
import com.sabya.blackjack.infrastructure.readmodels.GameStateView;
import com.sabya.blackjack.infrastructure.readmodels.GameStateViewRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Component
public class GameStateProjector {
    private static final UUID DEALER_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");
    
    private final GameStateViewRepository repository;
    private final ObjectMapper objectMapper;
    
    public GameStateProjector(GameStateViewRepository repository) {
        this.repository = repository;
        this.objectMapper = new ObjectMapper();
    }
    
    @EventListener
    @Transactional
    public void on(RoundStartedEvent event) {
        GameStateView view = new GameStateView(event.roundId(), event.gameId());
        view.setPlayerIds(new ArrayList<>(event.playerIds()));
        view.setState(RoundState.BETTING);
        view.setLastUpdated(event.occurredOn());
        repository.save(view);
    }
    
    @EventListener
    @Transactional
    public void on(BetPlacedEvent event) {
        GameStateView view = getOrCreateView(event.roundId());
        view.getBets().put(event.playerId(), event.amount().toString());
        view.setLastUpdated(event.occurredOn());
        repository.save(view);
    }
    
    @EventListener
    @Transactional
    public void on(CardDealtEvent event) {
        GameStateView view = getOrCreateView(event.roundId());
        
        if (isDealer(event.recipientId())) {
            updateDealerHand(view, event.card(), event.faceUp());
        } else {
            updatePlayerHand(view, event.recipientId(), event.card(), event.faceUp());
        }
        
        view.setLastUpdated(event.occurredOn());
        repository.save(view);
    }
    
    @EventListener
    @Transactional
    public void on(PlayerHitEvent event) {
        GameStateView view = getOrCreateView(event.roundId());
        updatePlayerHand(view, event.playerId(), event.card(), true);
        view.setLastUpdated(event.occurredOn());
        repository.save(view);
    }
    
    @EventListener
    @Transactional
    public void on(PlayerStoodEvent event) {
        GameStateView view = getOrCreateView(event.roundId());
        view.setLastUpdated(event.occurredOn());
        repository.save(view);
    }
    
    @EventListener
    @Transactional
    public void on(PlayerDoubledDownEvent event) {
        GameStateView view = getOrCreateView(event.roundId());
        updatePlayerHand(view, event.playerId(), event.card(), true);
        String currentBetStr = view.getBets().get(event.playerId());
        if (currentBetStr != null) {
            BigDecimal currentBet = new BigDecimal(currentBetStr);
            BigDecimal newBet = currentBet.add(event.additionalBet());
            view.getBets().put(event.playerId(), newBet.toString());
        }
        view.setLastUpdated(event.occurredOn());
        repository.save(view);
    }
    
    @EventListener
    @Transactional
    public void on(HandSplitEvent event) {
        GameStateView view = getOrCreateView(event.roundId());
        try {
            Map<UUID, List<Map<String, Object>>> playerHands = parseJson(
                    view.getPlayerHandsJson(),
                    new TypeReference<Map<UUID, List<Map<String, Object>>>>() {}
            );
            
            if (playerHands == null) {
                playerHands = new HashMap<>();
            }
            
            List<Map<String, Object>> hands = playerHands.getOrDefault(event.playerId(), new ArrayList<>());
            if (hands.isEmpty()) {
                throw new IllegalStateException("No hands found for player: " + event.playerId());
            }
            
            Map<String, Object> originalHand = hands.remove(0);
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> originalCards = (List<Map<String, Object>>) originalHand.get("cards");
            
            if (originalCards == null || originalCards.size() != 2) {
                throw new IllegalStateException("Original hand must have exactly 2 cards for split");
            }
            
            Map<String, Object> hand1 = new HashMap<>();
            List<Map<String, Object>> cards1 = new ArrayList<>();
            cards1.add(originalCards.get(0));
            Map<String, Object> dealtCard1Data = new HashMap<>();
            dealtCard1Data.put("suit", event.card1().getSuit().name());
            dealtCard1Data.put("rank", event.card1().getRank().name());
            dealtCard1Data.put("faceUp", true);
            cards1.add(dealtCard1Data);
            hand1.put("cards", cards1);
            hand1.put("value", calculateHandValue(cards1));
            
            Map<String, Object> hand2 = new HashMap<>();
            List<Map<String, Object>> cards2 = new ArrayList<>();
            cards2.add(originalCards.get(1));
            Map<String, Object> dealtCard2Data = new HashMap<>();
            dealtCard2Data.put("suit", event.card2().getSuit().name());
            dealtCard2Data.put("rank", event.card2().getRank().name());
            dealtCard2Data.put("faceUp", true);
            cards2.add(dealtCard2Data);
            hand2.put("cards", cards2);
            hand2.put("value", calculateHandValue(cards2));
            
            hands.add(hand1);
            hands.add(hand2);
            playerHands.put(event.playerId(), hands);
            
            view.setPlayerHandsJson(objectMapper.writeValueAsString(playerHands));
            
            String currentBetStr = view.getBets().get(event.playerId());
            if (currentBetStr != null) {
                BigDecimal currentBet = new BigDecimal(currentBetStr);
                BigDecimal newBet = currentBet.add(event.additionalBet());
                view.getBets().put(event.playerId(), newBet.toString());
            }
            
            view.setLastUpdated(event.occurredOn());
            repository.save(view);
        } catch (Exception e) {
            throw new RuntimeException("Failed to update split hand", e);
        }
    }
    
    @EventListener
    @Transactional
    public void on(InsuranceTakenEvent event) {
        GameStateView view = getOrCreateView(event.roundId());
        if (view.getState() != RoundState.INSURANCE) {
            view.setState(RoundState.INSURANCE);
        }
        view.setLastUpdated(event.occurredOn());
        repository.save(view);
    }
    
    @EventListener
    @Transactional
    public void on(InsuranceSettledEvent event) {
        GameStateView view = getOrCreateView(event.roundId());
        view.setLastUpdated(event.occurredOn());
        repository.save(view);
    }
    
    @EventListener
    @Transactional
    public void on(PlayerSurrenderedEvent event) {
        GameStateView view = getOrCreateView(event.roundId());
        try {
            Map<UUID, Map<UUID, Map<String, Object>>> settlementResults = parseJson(
                    view.getSettlementResultsJson(),
                    new TypeReference<>() {}
            );
            
            if (settlementResults == null) {
                settlementResults = new HashMap<>();
            }
            
            Map<UUID, Map<String, Object>> playerResults = settlementResults.computeIfAbsent(
                    event.playerId(), k -> new HashMap<>());
            
            Map<String, Object> handResult = new HashMap<>();
            handResult.put("result", "SURRENDERED");
            handResult.put("payout", event.returnedAmount().toString());
            handResult.put("betAmount", event.betAmount().toString());
            
            playerResults.put(event.handId(), handResult);
            
            view.setSettlementResultsJson(objectMapper.writeValueAsString(settlementResults));
        } catch (Exception e) {
        }
        
        view.setLastUpdated(event.occurredOn());
        repository.save(view);
    }
    
    @EventListener
    @Transactional
    public void on(HandSettledEvent event) {
        GameStateView view = getOrCreateView(event.roundId());
        updateSettlementResults(view, event.playerId(), event.handId(), event.result(), event.payout());
        view.setLastUpdated(event.occurredOn());
        repository.save(view);
    }
    
    @EventListener
    @Transactional
    public void on(RoundCompletedEvent event) {
        GameStateView view = getOrCreateView(event.roundId());
        view.setState(RoundState.COMPLETED);
        view.setCurrentPlayerId(null);
        view.setLastUpdated(event.occurredOn());
        repository.save(view);
    }
    
    private GameStateView getOrCreateView(UUID roundId) {
        return repository.findByRoundId(roundId)
                .orElseThrow(() -> new IllegalStateException("GameStateView not found for round: " + roundId));
    }
    
    private boolean isDealer(UUID recipientId) {
        return DEALER_ID.equals(recipientId);
    }
    
    private void updateDealerHand(GameStateView view, Card card, boolean faceUp) {
        try {
            Map<String, Object> dealerHand = parseJson(view.getDealerHandJson(), new TypeReference<Map<String, Object>>() {});
            if (dealerHand == null) {
                dealerHand = new HashMap<>();
                dealerHand.put("cards", new ArrayList<>());
            }
            
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> cards = (List<Map<String, Object>>) dealerHand.getOrDefault("cards", new ArrayList<>());
            
            Map<String, Object> cardData = new HashMap<>();
            cardData.put("suit", card.getSuit().name());
            cardData.put("rank", card.getRank().name());
            cardData.put("faceUp", faceUp);
            cards.add(cardData);
            
            dealerHand.put("cards", cards);
            dealerHand.put("value", calculateHandValue(cards));
            
            view.setDealerHandJson(objectMapper.writeValueAsString(dealerHand));
        } catch (Exception e) {
            throw new RuntimeException("Failed to update dealer hand", e);
        }
    }
    
    private void updatePlayerHand(GameStateView view, UUID playerId, Card card, boolean faceUp) {
        try {
            Map<UUID, List<Map<String, Object>>> playerHands = parseJson(
                    view.getPlayerHandsJson(), 
                    new TypeReference<>() {}
            );
            
            if (playerHands == null) {
                playerHands = new HashMap<>();
            }
            
            List<Map<String, Object>> hands = playerHands.getOrDefault(playerId, new ArrayList<>());
            if (hands.isEmpty()) {
                hands.add(new HashMap<>());
            }
            
            Map<String, Object> hand = hands.get(0);
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> cards = (List<Map<String, Object>>) hand.getOrDefault("cards", new ArrayList<>());
            
            Map<String, Object> cardData = new HashMap<>();
            cardData.put("suit", card.getSuit().name());
            cardData.put("rank", card.getRank().name());
            cardData.put("faceUp", faceUp);
            cards.add(cardData);
            
            hand.put("cards", cards);
            hand.put("value", calculateHandValue(cards));
            
            hands.set(0, hand);
            playerHands.put(playerId, hands);
            
            view.setPlayerHandsJson(objectMapper.writeValueAsString(playerHands));
        } catch (Exception e) {
            throw new RuntimeException("Failed to update player hand", e);
        }
    }
    
    private void updateSettlementResults(GameStateView view, UUID playerId, UUID handId, 
                                        SettlementResult.SettlementType result, BigDecimal payout) {
        try {
            Map<UUID, Map<String, Object>> settlements = parseJson(
                    view.getSettlementResultsJson(),
                    new TypeReference<>() {}
            );
            
            if (settlements == null) {
                settlements = new HashMap<>();
            }
            
            Map<String, Object> settlement = new HashMap<>();
            settlement.put("result", result.name());
            settlement.put("payout", payout.toString());
            settlement.put("handId", handId.toString());
            
            settlements.put(playerId, settlement);
            view.setSettlementResultsJson(objectMapper.writeValueAsString(settlements));
        } catch (Exception e) {
            throw new RuntimeException("Failed to update settlement results", e);
        }
    }
    
    private <T> T parseJson(String json, TypeReference<T> typeRef) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, typeRef);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse JSON: " + json, e);
        }
    }
    
    private int calculateHandValue(List<Map<String, Object>> cards) {
        int value = 0;
        int aceCount = 0;
        
        for (Map<String, Object> cardData : cards) {
            String rank = (String) cardData.get("rank");
            if ("ACE".equals(rank)) {
                aceCount++;
            } else {
                value += getCardPointValue(rank);
            }
        }
        
        for (int i = 0; i < aceCount; i++) {
            if (value + 11 <= 21) {
                value += 11;
            } else {
                value += 1;
            }
        }
        
        return value;
    }
    
    private int getCardPointValue(String rank) {
        return switch (rank) {
            case "TWO" -> 2;
            case "THREE" -> 3;
            case "FOUR" -> 4;
            case "FIVE" -> 5;
            case "SIX" -> 6;
            case "SEVEN" -> 7;
            case "EIGHT" -> 8;
            case "NINE" -> 9;
            case "TEN", "JACK", "QUEEN", "KING" -> 10;
            default -> 0;
        };
    }
}

