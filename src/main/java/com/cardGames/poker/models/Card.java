package com.cardGames.poker.models;

import com.cardGames.poker.enums.Suit;

public class Card {
    private Suit suit;
    private Integer rank;

    public Card(Suit suit, Integer rank) {
        this.suit = suit;
        this.rank = rank;
    }

    public Suit getSuit() {
        return this.suit;
    }

    public Integer getRank() {
        return this.rank;
    }

    // getters and setters
}