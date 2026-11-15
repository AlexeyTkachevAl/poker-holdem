package ru.poker;

import org.junit.jupiter.api.Test;
import ru.poker.model.Card;
import ru.poker.model.Rank;
import ru.poker.model.Suit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Тесты базового типа {@link Card}: равенство, сравнение, строковое представление.
 */
class CardTest {

    @Test
    void sameRankAndSuitAreEqual() {
        Card a = new Card(Rank.ACE, Suit.SPADES);
        Card b = new Card(Rank.ACE, Suit.SPADES);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void differentRanksAreNotEqual() {
        Card ace = new Card(Rank.ACE, Suit.SPADES);
        Card king = new Card(Rank.KING, Suit.SPADES);
        assertNotEquals(ace, king);
    }

    @Test
    void differentSuitsAreNotEqual() {
        Card spadeAce = new Card(Rank.ACE, Suit.SPADES);
        Card heartAce = new Card(Rank.ACE, Suit.HEARTS);
        assertNotEquals(spadeAce, heartAce);
    }

    @Test
    void aceIsGreaterThanKing() {
        Card ace = new Card(Rank.ACE, Suit.CLUBS);
        Card king = new Card(Rank.KING, Suit.SPADES);
        assertTrue(ace.compareTo(king) > 0);
    }

    @Test
    void sameRankComparedBySuitDeterministically() {
        Card clubs = new Card(Rank.SEVEN, Suit.CLUBS);
        Card spades = new Card(Rank.SEVEN, Suit.SPADES);
        // порядок мастей задан порядком объявления в enum Suit
        assertTrue(clubs.compareTo(spades) < 0);
    }

    @Test
    void toStringContainsRankAndSuitSymbols() {
        Card card = new Card(Rank.TEN, Suit.HEARTS);
        assertEquals("10♥", card.toString());
    }

    @Test
    void nullRankOrSuitRejected() {
        assertThrows(NullPointerException.class,
                () -> new Card(null, Suit.HEARTS));
        assertThrows(NullPointerException.class,
                () -> new Card(Rank.ACE, null));
    }
}