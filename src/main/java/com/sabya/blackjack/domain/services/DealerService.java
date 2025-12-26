package com.sabya.blackjack.domain.services;

import com.sabya.blackjack.domain.Hand;
import org.springframework.stereotype.Service;

@Service
public class DealerService {

    public boolean shouldHit(Hand dealerHand, DealerRules rules) {
        int value = dealerHand.getValue();
        boolean isSoft = dealerHand.isSoft();

        if (value < 17) {
            return true;
        }

        if (value == 17) {
            if (isSoft && rules == DealerRules.HIT_ON_SOFT_17) {
                return true;
            }
            return false;
        }

        return false;
    }

    public boolean shouldHit(Hand dealerHand) {
        return shouldHit(dealerHand, DealerRules.STAND_ON_SOFT_17);
    }
}