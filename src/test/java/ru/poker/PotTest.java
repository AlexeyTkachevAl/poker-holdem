package ru.poker;

import org.junit.jupiter.api.Test;
import ru.poker.model.Player;
import ru.poker.model.Pot;
import ru.poker.model.SidePot;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты расчета главного и побочных банков.
 */
class PotTest {

    @Test
    void equalStacksMakeSinglePot() {
        Player a = new Player(0, "A", 1000);
        Player b = new Player(1, "B", 1000);
        a.bet(100);
        b.bet(100);
        Pot pot = new Pot();
        pot.recalculate(List.of(a, b));
        assertEquals(200, pot.total());
        assertEquals(1, pot.getSidePots().size());
    }

    @Test
    void unequalStacksMakeSidePots() {
        Player a = new Player(0, "A", 50);
        Player b = new Player(1, "B", 100);
        Player c = new Player(2, "C", 100);

        a.bet(50); // идет all-in на 50
        b.bet(100);
        c.bet(100);

        Pot pot = new Pot();
        pot.recalculate(List.of(a, b, c));
        assertEquals(250, pot.total());
        assertTrue(pot.getSidePots().size() >= 2, "Должны быть побочные банки");

        // Первый банк (главный) должен быть на 150 (по 50 от каждого)
        assertEquals(150, pot.getSidePots().get(0).getAmount());
        // Второй банк (побочный) на 100 (по 50 от b и c)
        assertEquals(100, pot.getSidePots().get(1).getAmount());
    }

    @Test
    void foldedPlayerContributesButNotEligible() {
        Player a = new Player(0, "A", 1000);
        Player b = new Player(1, "B", 1000);
        a.bet(50);
        a.fold();
        b.bet(100);

        Pot pot = new Pot();
        pot.recalculate(List.of(a, b));
        assertEquals(150, pot.total());
        for (SidePot sp : pot.getSidePots()) {
            assertFalse(sp.getEligible().contains(a), "Сбросивший не может претендовать на банк");
        }
    }
}