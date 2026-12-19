package ru.poker;

import org.junit.jupiter.api.Test;
import ru.poker.engine.*;
import ru.poker.model.*;
import ru.poker.player.PlayerStrategy;
import ru.poker.player.RandomBotStrategy;
import ru.poker.engine.GameException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class PokerEngineTest {

    private PokerEngine makeEngine(long seed) {
        Random r = new Random(seed);
        Player p0 = new Player(0, "A", 1000);
        Player p1 = new Player(1, "B", 1000);
        Player p2 = new Player(2, "C", 1000);
        Map<Integer, PlayerStrategy> strat = new HashMap<>();
        strat.put(0, new RandomBotStrategy(new Random(seed + 1)));
        strat.put(1, new RandomBotStrategy(new Random(seed + 2)));
        strat.put(2, new RandomBotStrategy(new Random(seed + 3)));
        return new PokerEngine(List.of(p0, p1, p2), strat, r, 10, 20);
    }

    @Test
    void fullHandProducesEvents() {
        PokerEngine e = makeEngine(1);
        List<GameEvent> events = e.playHand();
        assertFalse(events.isEmpty());
        assertEquals(GamePhase.FINISHED, e.getGame().getPhase());
    }

    @Test
    void sameSeedSameHand() {
        PokerEngine e1 = makeEngine(42);
        PokerEngine e2 = makeEngine(42);
        List<GameEvent> a = e1.playHand();
        List<GameEvent> b = e2.playHand();
        assertEquals(a.size(), b.size());
        for (int i = 0; i < a.size(); i++) {
            assertEquals(a.get(i).description(), b.get(i).description());
        }
    }

    @Test
    void blindsPosted() {
        PokerEngine e = makeEngine(5);
        e.playHand();
        int totalBets = e.getGame().getPlayers().stream()
                .mapToInt(Player::getTotalBetInHand).sum();
        assertTrue(totalBets > 0);
    }

    @Test
    void invalidCheckThrows() {
        PokerEngine e = makeEngine(7);
        Player p = e.getGame().getPlayers().get(0);
        e.getGame().setCurrentBet(100);

        assertThrows(GameException.class,
                () -> e.applyAction(p, Action.check(0)));
    }

    @Test
    void foldMarksPlayer() {
        PokerEngine e = makeEngine(9);
        Player p = e.getGame().getPlayers().get(0);
        e.applyAction(p, Action.fold(0));
        assertEquals(PlayerStatus.FOLDED, p.getStatus());
    }

    @Test
    void raiseBelowMinimumThrows() {
        PokerEngine e = makeEngine(11);
        Player p = e.getGame().getPlayers().get(0);
        e.getGame().setCurrentBet(20);
        e.getGame().setMinRaise(20);


        assertThrows(GameException.class,
                () -> e.applyAction(p, Action.raise(0, 25)));
    }

    @Test
    void callPaysDifference() {
        PokerEngine e = makeEngine(13);
        Player p = e.getGame().getPlayers().get(0);
        e.getGame().setCurrentBet(50);
        e.applyAction(p, Action.call(0));
        assertEquals(50, p.getCurrentBet());
    }
}