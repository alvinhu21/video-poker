package com.cardGames.poker.services;

import com.cardGames.poker.enums.PokerHandName;
import com.cardGames.poker.enums.Suit;
import com.cardGames.poker.models.Card;
import com.cardGames.poker.models.Player;
import com.cardGames.poker.models.PokerHand;
import com.cardGames.poker.repositories.PokerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class PokerService {

    private static final Logger logger = LoggerFactory.getLogger(PokerService.class);
    private final PokerRepository pokerRepository;

    /**
     * Pre-defined payout table to minimize object allocation during high-frequency
     * evaluation.
     */
    private static final Map<PokerHandName, HandDetail> PAYOUT_TABLE;

    static {
        Map<PokerHandName, HandDetail> tempMap = new EnumMap<>(PokerHandName.class);
        tempMap.put(PokerHandName.ROYAL_FLUSH, new HandDetail("Royal Flush", 250));
        tempMap.put(PokerHandName.STRAIGHT_FLUSH, new HandDetail("Straight Flush", 50));
        tempMap.put(PokerHandName.FOUR_OF_A_KIND, new HandDetail("Four of a Kind", 25));
        tempMap.put(PokerHandName.FULL_HOUSE, new HandDetail("Full House", 9));
        tempMap.put(PokerHandName.FLUSH, new HandDetail("Flush", 6));
        tempMap.put(PokerHandName.STRAIGHT, new HandDetail("Straight", 4));
        tempMap.put(PokerHandName.THREE_OF_A_KIND, new HandDetail("Three of a kind", 3));
        tempMap.put(PokerHandName.TWO_PAIR, new HandDetail("Two Pair", 2));
        tempMap.put(PokerHandName.JACKS_OR_BETTER, new HandDetail("Jacks or better", 1));
        PAYOUT_TABLE = Collections.unmodifiableMap(tempMap);
    }

    public PokerService(PokerRepository pokerRepository) {
        this.pokerRepository = pokerRepository;
    }

    private record HandDetail(String label, Integer value) {
    }

    /**
     * Entry point for hand evaluation. Converts raw cards into a PokerHand with
     * scores.
     */
    public PokerHand evaluateHand(Card[] cards) {
        if (cards == null || cards.length != 5) {
            logger.warn("Received invalid card array for evaluation.");
            return new PokerHand(PokerHandName.HIGH_CARD, "High card", 0);
        }

        PokerHandName name = calculateHandName(cards);
        HandDetail detail = PAYOUT_TABLE.getOrDefault(name, new HandDetail("High card", 0));

        return new PokerHand(name, detail.label, detail.value);
    }

    private PokerHandName calculateHandName(Card[] cards) {
        Map<Integer, Integer> rankCounts = new HashMap<>();
        Set<Suit> suits = new HashSet<>();

        for (Card card : cards) {
            if (card != null) {
                rankCounts.put(card.getRank(), rankCounts.getOrDefault(card.getRank(), 0) + 1);
                suits.add(card.getSuit());
            }
        }

        boolean isFlush = (suits.size() == 1);
        boolean isStraight = checkStraight(rankCounts.keySet());

        // 1. Check for Flush variants
        if (isFlush) {
            if (isStraight) {
                // Royal Flush check: Straight ending in Ace (14)
                if (rankCounts.containsKey(14) && rankCounts.containsKey(10)) {
                    return PokerHandName.ROYAL_FLUSH;
                }
                return PokerHandName.STRAIGHT_FLUSH;
            }
            // We return Flush later if no higher sets are found
        }

        // 2. Check for Sets (4 of a kind, Full House, etc.)
        PokerHandName setType = evaluateRankFrequencies(rankCounts);
        if (setType != PokerHandName.HIGH_CARD) {
            // A Full House or 4-of-a-kind beats a basic Flush
            if (setType == PokerHandName.FOUR_OF_A_KIND || setType == PokerHandName.FULL_HOUSE) {
                return setType;
            }
        }

        // 3. Check remaining logic in descending order of value
        if (isFlush)
            return PokerHandName.FLUSH;
        if (isStraight)
            return PokerHandName.STRAIGHT;

        return setType; // Returns 3-of-a-kind, 2-pair, Jacks+, or High Card
    }

    private PokerHandName evaluateRankFrequencies(Map<Integer, Integer> rankCounts) {
        int pairs = 0;
        boolean hasThree = false;
        boolean hasFour = false;
        boolean hasJacksOrBetter = false;

        for (Map.Entry<Integer, Integer> entry : rankCounts.entrySet()) {
            int count = entry.getValue();
            int rank = entry.getKey();

            if (count == 4)
                hasFour = true;
            else if (count == 3)
                hasThree = true;
            else if (count == 2) {
                pairs++;
                if (rank >= 11)
                    hasJacksOrBetter = true;
            }
        }

        if (hasFour)
            return PokerHandName.FOUR_OF_A_KIND;
        if (hasThree && pairs > 0)
            return PokerHandName.FULL_HOUSE;
        if (hasThree)
            return PokerHandName.THREE_OF_A_KIND;
        if (pairs == 2)
            return PokerHandName.TWO_PAIR;
        if (hasJacksOrBetter)
            return PokerHandName.JACKS_OR_BETTER;

        return PokerHandName.HIGH_CARD;
    }

    private boolean checkStraight(Set<Integer> ranks) {
        if (ranks.size() != 5)
            return false;

        List<Integer> sorted = new ArrayList<>(ranks);
        Collections.sort(sorted);

        // Standard Straight: Max - Min = 4
        if (sorted.get(4) - sorted.get(0) == 4)
            return true;

        // Low Ace Straight (5, 4, 3, 2, A)
        return sorted.containsAll(Arrays.asList(14, 2, 3, 4, 5));
    }

    @Transactional
    public void saveGame(Player player) {
        if (player.getId() == null) {
            pokerRepository.save(player);
            return;
        }

        int rows = pokerRepository.updatePlayerDirectly(
                player.getId(), player.getFirstName(), player.getLastName(), player.getScore());

        if (rows == 0) {
            pokerRepository.insertPlayer(
                    player.getId(), player.getFirstName(), player.getLastName(), player.getScore());
        }
    }
}