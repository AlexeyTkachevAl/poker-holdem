package ru.poker;

import org.junit.jupiter.api.Test;
import ru.poker.model.Card;
import ru.poker.model.Deck;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Тесты колоды: состав, снятие карт, уникальность, воспроизводимость.
 */
class DeckTest {

    @Test
    void freshDeckHas52Cards() {
        Deck deck = new Deck(new Random(1));
        assertEquals(52, deck.size());
    }

    @Test
    void drawReducesSizeByOne() {
        Deck deck = new Deck(new Random(1));
        deck.draw();
        assertEquals(51, deck.size());
    }

    @Test
    void allCardsInDeckAreUnique() {
        Deck deck = new Deck(new Random(1));
        deck.shuffle();
        Set<Card> seen = new HashSet<>();
        while (deck.size() > 0) {
            Card c = deck.draw();
            assertTrue(seen.add(c), "Дубль карты: " + c);
        }
        assertEquals(52, seen.size(), "Должно быть ровно 52 уникальные карты");
    }

    @Test
    void sameSeedProducesSameShuffle() {
        Deck a = new Deck(new Random(42));
        Deck b = new Deck(new Random(42));
        a.shuffle();
        b.shuffle();

        List<Card> sa = a.snapshot();
        List<Card> sb = b.snapshot();
        assertEquals(sa, sb, "Один seed → одинаковый порядок карт");
    }

    @Test
    void differentSeedsProduceDifferentShuffle() {
        Deck a = new Deck(new Random(42));
        Deck b = new Deck(new Random(43));
        a.shuffle();
        b.shuffle();
        assertNotEquals(a.snapshot(), b.snapshot(),
                "Разные seed, скорее всего, дают разный порядок");
    }

    @Test
    void shuffleActuallyChangesOrder() {
        Deck deck = new Deck(new Random(7));
        List<Card> before = deck.snapshot();
        deck.shuffle();
        List<Card> after = deck.snapshot();
        // Полное совпадение порядка при перемешивании 52 карт практически невозможно
        assertNotEquals(before, after);
    }

    @Test
    void drawFromEmptyDeckThrows() {
        Deck deck = new Deck(new Random(1));
        for (int i = 0; i < 52; i++) {
            deck.draw();
        }
        assertEquals(0, deck.size());
        assertThrows(IllegalStateException.class, deck::draw);
    }

    @Test
    void nullRandomRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Deck(null));
    }
}