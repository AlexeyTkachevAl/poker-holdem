package ru.poker.player;

import ru.poker.engine.Action;
import ru.poker.model.Player;
import ru.poker.model.PokerGame;

import java.util.Random;

/**
 * Простой случайный бот — нужен для тестов и демонстрации.
 * Действия детерминированы при фиксированном зерне.
 */
public class RandomBotStrategy implements PlayerStrategy {

    private final Random random;

    public RandomBotStrategy(Random random) {
        this.random = random;
    }

    @Override
    public Action decide(Player self, PokerGame game) {
        int toCall = game.getCurrentBet() - self.getCurrentBet();
        int choice = random.nextInt(100);

        if (toCall > 0) {
            // Если нужно уравнять ставку
            if (choice < 20) return Action.fold(self.getId()); // 20% фолд
            if (choice < 80) return Action.call(self.getId()); // 60% колл
            return Action.raise(self.getId(), game.getCurrentBet() + game.getMinRaise()); // 20% рейз
        } else {
            // Если ставка уже равна (можно чекнуть)
            if (choice < 60) return Action.check(self.getId()); // 60% чек
            return Action.raise(self.getId(), game.getBigBlind()); // 40% рейз
        }
    }
}