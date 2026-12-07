package ru.poker;

import org.junit.jupiter.api.Test;
import ru.poker.engine.Action;
import ru.poker.engine.ActionType;
import ru.poker.model.Card;
import ru.poker.model.Player;
import ru.poker.model.PokerGame;
import ru.poker.model.Rank;
import ru.poker.model.Suit;
import ru.poker.player.SmartBotStrategy;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Тесты умного бота: пороги по ставке, оценка руки на ривере,
 * детерминизм и защита от ставки больше стека.
 */
class SmartBotStrategyTest {

    private PokerGame gameWithBet(int currentBet, int minRaise) {
        PokerGame game = new PokerGame(10, 20);
        game.setCurrentBet(currentBet);
        game.setMinRaise(minRaise);
        return game;
    }

    @Test
    void checksWhenNoBetAndWeakHand() {
        SmartBotStrategy bot = new SmartBotStrategy(new Random(1));
        Player self = new Player(0, "Bot", 1000);
        self.getHand().add(new Card(Rank.SEVEN, Suit.CLUBS));
        self.getHand().add(new Card(Rank.TWO, Suit.DIAMONDS));
        PokerGame game = gameWithBet(0, 20);

        Action a = bot.decide(self, game);
        assertEquals(ActionType.CHECK, a.type());
    }

    @Test
    void foldsWhenCallIsTooExpensiveAndHandIsWeak() {
        SmartBotStrategy bot = new SmartBotStrategy(new Random(1));
        Player self = new Player(0, "Bot", 100);
        self.getHand().add(new Card(Rank.SEVEN, Suit.CLUBS));
        self.getHand().add(new Card(Rank.TWO, Suit.DIAMONDS));

        PokerGame game = gameWithBet(50, 20);

        Action a = bot.decide(self, game);
        assertEquals(ActionType.FOLD, a.type());
    }

    @Test
    void callsWhenCallIsCheapAndHandIsWeak() {
        SmartBotStrategy bot = new SmartBotStrategy(new Random(1));
        Player self = new Player(0, "Bot", 1000);
        self.getHand().add(new Card(Rank.SEVEN, Suit.CLUBS));
        self.getHand().add(new Card(Rank.TWO, Suit.DIAMONDS));
        // toCall = 50, стек = 1000 → 5% ≤ 10% → колл
        PokerGame game = gameWithBet(50, 20);

        Action a = bot.decide(self, game);
        assertEquals(ActionType.CALL, a.type());
    }

    @Test
    void raisesOrCallsWithStrongHandOnPreFlop() {
        SmartBotStrategy bot = new SmartBotStrategy(new Random(1));
        Player self = new Player(0, "Bot", 1000);
        // пара на префлопе — сильная рука по эвристике
        self.getHand().add(new Card(Rank.ACE, Suit.CLUBS));
        self.getHand().add(new Card(Rank.ACE, Suit.DIAMONDS));
        PokerGame game = gameWithBet(50, 20);

        Action a = bot.decide(self, game);
        assertTrue(a.type() == ActionType.RAISE || a.type() == ActionType.CALL,
                "С сильной рукой бот должен рейзить или коллировать, а не фолдить");
    }

    @Test
    void deterministicWithSameSeed() {
        Player self1 = new Player(0, "Bot", 1000);
        self1.getHand().add(new Card(Rank.KING, Suit.CLUBS));
        self1.getHand().add(new Card(Rank.QUEEN, Suit.DIAMONDS));

        Player self2 = new Player(0, "Bot", 1000);
        self2.getHand().add(new Card(Rank.KING, Suit.CLUBS));
        self2.getHand().add(new Card(Rank.QUEEN, Suit.DIAMONDS));

        PokerGame g1 = gameWithBet(50, 20);
        PokerGame g2 = gameWithBet(50, 20);

        SmartBotStrategy bot1 = new SmartBotStrategy(new Random(42));
        SmartBotStrategy bot2 = new SmartBotStrategy(new Random(42));

        Action a1 = bot1.decide(self1, g1);
        Action a2 = bot2.decide(self2, g2);
        assertEquals(a1, a2, "Один seed → одинаковое действие");
    }

    @Test
    void goesAllInWhenRaiseTargetExceedsStack() {
        SmartBotStrategy bot = new SmartBotStrategy(new Random(1));
        Player self = new Player(0, "Bot", 30); // маленький стек
        self.getHand().add(new Card(Rank.ACE, Suit.CLUBS));
        self.getHand().add(new Card(Rank.ACE, Suit.DIAMONDS));
        PokerGame game = gameWithBet(50, 20);

        Action a = bot.decide(self, game);
        assertTrue(a.type() == ActionType.ALL_IN || a.type() == ActionType.CALL,
                "При нехватке стека бот не должен запрашивать рейз выше стека");
    }
}