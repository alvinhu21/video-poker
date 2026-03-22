package com.cardGames.poker.models;

import com.cardGames.poker.enums.PokerHandName;

public class PokerHand {

    private PokerHandName handId;
    private String handName;
    private Integer handValue;

    public PokerHand(PokerHandName handId, String handName, Integer handValue) {
        this.handId = handId;
        this.handName = handName;
        this.handValue = handValue;
    }

    public PokerHandName getHandId() {
        return this.handId;
    }

    public String getHandName() {
        return this.handName;
    }

    public Integer getHandValue() {
        return this.handValue;
    }
}
