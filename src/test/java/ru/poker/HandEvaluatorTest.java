package ru.poker;

import org.junit.jupiter.api.Test;
import ru.poker.model.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HandEvaluatorTest {

    // Утилита для быстрого создания карт (например, "AS" = Ace of Spades)
    private static List<Card> make(String... specs) {
        List<Card> cards = new ArrayList<>();
        for (String s : specs) {
            Rank r = switch (s.charAt(0)) {
                case 'A' -> Rank.ACE;
                case 'K' -> Rank.KING;
                case 'Q' -> Rank.QUEEN;
                case 'J' -> Rank.JACK;
                case 'T' -> Rank.TEN;
                default -> Rank.valueOf(switch (s.charAt(0)) {
                    case '2' -> "TWO"; case '3' -> "THREE"; case '4' -> "FOUR";
                    case '5' -> "FIVE"; case '6' -> "SIX"; case '7' -> "SEVEN";
                    case '8' -> "EIGHT"; case '9' -> "NINE";
                    default -> throw new IllegalArgumentException(s);
                });
            };
            Suit suit = switch (s.charAt(1)) {
                case 'S' -> Suit.SPADES;
                case 'H' -> Suit.HEARTS;
                case 'D' -> Suit.DIAMONDS;
                case 'C' -> Suit.CLUBS;
                default -> throw new IllegalArgumentException(s);
            };
            cards.add(new Card(r, suit));
        }
        return cards;
    }

    @Test
    void royalFlush() {
        HandResult r = HandEvaluator.evaluate(make("AS", "KS", "QS", "JS", "TS", "2H", "3D"));
        assertEquals(HandRank.ROYAL_FLUSH, r.getRank());
    }

    @Test
    void straightFlush() {
        HandResult r = HandEvaluator.evaluate(make("9H", "8H", "7H", "6H", "5H", "2C", "AD"));
        assertEquals(HandRank.STRAIGHT_FLUSH, r.getRank());
    }

    @Test
    void fourOfAKind() {
        HandResult r = HandEvaluator.evaluate(make("AS", "AH", "AD", "AC", "KS", "2H", "3D"));
        assertEquals(HandRank.FOUR_OF_A_KIND, r.getRank());
    }

    @Test
    void fullHouse() {
        HandResult r = HandEvaluator.evaluate(make("AS", "AH", "AD", "KS", "KH", "2C", "3D"));
        assertEquals(HandRank.FULL_HOUSE, r.getRank());
    }

    @Test
    void flush() {
        HandResult r = HandEvaluator.evaluate(make("AS", "KS", "9S", "5S", "2S", "2H", "3D"));
        assertEquals(HandRank.FLUSH, r.getRank());
    }

    @Test
    void straight() {
        HandResult r = HandEvaluator.evaluate(make("9H", "8S", "7D", "6C", "5H", "2C", "3D"));
        assertEquals(HandRank.STRAIGHT, r.getRank());
    }

    @Test
    void wheelIsFiveHighStraight() {
        HandResult r = HandEvaluator.evaluate(make("AH", "2S", "3D", "4C", "5H", "KS", "QD"));
        assertEquals(HandRank.STRAIGHT, r.getRank());

        // Проверяем, что среди карт стрита есть Пятерка (значение 5)
        boolean hasFive = r.getTiebreakers().stream()
                .anyMatch(card -> card.getRank().getValue() == 5);
        assertTrue(hasFive, "Стрит-колесо должно содержать Пятерку");
    }

    @Test
    void threeOfAKind() {
        HandResult r = HandEvaluator.evaluate(make("AS", "AH", "AD", "KS", "QH", "2C", "3D"));
        assertEquals(HandRank.THREE_OF_A_KIND, r.getRank());
    }

    @Test
    void twoPair() {
        HandResult r = HandEvaluator.evaluate(make("AS", "AH", "KD", "KH", "QH", "2C", "3D"));
        assertEquals(HandRank.TWO_PAIR, r.getRank());
    }

    @Test
    void onePair() {
        HandResult r = HandEvaluator.evaluate(make("AS", "AH", "KD", "QH", "JH", "2C", "3D"));
        assertEquals(HandRank.ONE_PAIR, r.getRank());
    }

    @Test
    void highCard() {
        HandResult r = HandEvaluator.evaluate(make("AS", "KH", "QD", "JH", "9H", "2C", "3D"));
        assertEquals(HandRank.HIGH_CARD, r.getRank());
    }

    @Test
    void fullHouseBeatsFlush() {
        HandResult fh = HandEvaluator.evaluate(make("AS", "AH", "AD", "KS", "KH", "2C", "3D"));
        HandResult f = HandEvaluator.evaluate(make("2S", "5S", "9S", "JS", "KS", "2H", "3D"));
        assertTrue(fh.compareTo(f) > 0);
    }

    @Test
    void kickerResolvesTie() {
        // У Игрока 1: Пара Тузов + кикер Король
        HandResult r1 = HandEvaluator.evaluate(make("AS", "AH", "KD", "QH", "JH", "2C", "3D"));
        // У Игрока 2: Пара Тузов + кикер Дама (вместо короля дали десятку)
        HandResult r2 = HandEvaluator.evaluate(make("AC", "AD", "TH", "QH", "JH", "2C", "3D"));

        assertTrue(r1.compareTo(r2) > 0, "Пара тузов с королем должна бить пару тузов с десяткой");
    }

    @Test
    void moreThanSevenCardsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> HandEvaluator.evaluate(make("AS", "KS", "QS", "JS", "TS", "2H", "3D", "4C")));
    }
}