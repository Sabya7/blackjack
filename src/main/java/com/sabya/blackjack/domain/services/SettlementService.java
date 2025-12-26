package com.sabya.blackjack.domain.services;

import com.sabya.blackjack.domain.Hand;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class SettlementService {

    public SettlementResult settleHand(Hand playerHand, Hand dealerHand, BigDecimal bet) {
        if (playerHand.isBusted()) {
            return new SettlementResult(
                    SettlementResult.SettlementType.LOSE,
                    bet.negate()
            );
        }

        if (dealerHand.isBusted()) {
            return new SettlementResult(
                    SettlementResult.SettlementType.WIN,
                    bet
            );
        }

        boolean playerBlackjack = playerHand.isBlackjack();
        boolean dealerBlackjack = dealerHand.isBlackjack();

        if (playerBlackjack && dealerBlackjack) {
            return new SettlementResult(
                    SettlementResult.SettlementType.PUSH,
                    BigDecimal.ZERO
            );
        }

        if (playerBlackjack) {
            BigDecimal payout = bet.multiply(new BigDecimal("1.5"))
                    .setScale(2, RoundingMode.HALF_UP);
            return new SettlementResult(
                    SettlementResult.SettlementType.BLACKJACK,
                    payout
            );
        }

        if (dealerBlackjack) {
            return new SettlementResult(
                    SettlementResult.SettlementType.LOSE,
                    bet.negate()
            );
        }

        int playerValue = playerHand.getValue();
        int dealerValue = dealerHand.getValue();

        if (playerValue > dealerValue) {
            return new SettlementResult(
                    SettlementResult.SettlementType.WIN,
                    bet
            );
        } else if (playerValue == dealerValue) {
            return new SettlementResult(
                    SettlementResult.SettlementType.PUSH,
                    BigDecimal.ZERO
            );
        } else {
            return new SettlementResult(
                    SettlementResult.SettlementType.LOSE,
                    bet.negate()
            );
        }
    }


    public BigDecimal calculateNetChange(SettlementResult result) {
        return result.payout();
    }
}