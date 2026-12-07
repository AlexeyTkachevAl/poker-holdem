package ru.poker.player;

import ru.poker.engine.Action;
import ru.poker.model.Card;
import ru.poker.model.HandEvaluator;
import ru.poker.model.HandRank;
import ru.poker.model.HandResult;
import ru.poker.model.Player;
import ru.poker.model.PokerGame;
import ru.poker.model.Rank;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Умный бот: на префлопе и ранних улицах — пороги по ставке относительно
 * стека плюс эвристика по своим картам; на ривере — полная оценка руки
 * через {@link HandEvaluator} (7 карт: 2 в руке + 5 на столе).
 * <p>
 * Детерминирован при фиксированном {@link Random}: одинаковый seed и
 * одинаковое состояние стола дают одинаковое действие.
 */
public class SmartBotStrategy implements PlayerStrategy {

    /** Доля стека, выше которой колл считается дорогим (фолд без сильной руки). */
    private static final double FOLD_THRESHOLD = 0.25;

    /** Доля стека, ниже которой колл считается дешёвым (колл без сильной руки). */
    private static final double CALL_THRESHOLD = 0.10;

    private final Random random;

    /**
     * @param random генератор случайных чисел (детерминизм при фиксированном seed)
     */
    public SmartBotStrategy(Random random) {
        this.random = random;
    }

    @Override
    public Action decide(Player self, PokerGame game) {
        int toCall = game.getCurrentBet() - self.getCurrentBet();
        boolean river = game.getCommunityCards().size() == 5;

        // Сила руки: на ривере — полная оценка через HandEvaluator,
        // на ранних улицах — эвристика по своим картам.
        boolean strongHand = river ? isStrongOnRiver(self, game) : isStrongPreFlop(self);

        if (toCall <= 0) {
            // Ставки нет: чек или рейз (если рука сильная / блеф)
            if (strongHand && random.nextInt(100) < 60) {
                return raiseToMinimum(self, game);
            }
            if (random.nextInt(100) < 10) {
                return raiseToMinimum(self, game); // редкий блеф
            }
            return Action.check(self.getId());
        }

        // Есть ставка: оцениваем, насколько она дорогая
        double fraction = (double) toCall / Math.max(1, self.getStack());

        if (strongHand) {
            // С сильной рукой — рейз или колл
            if (random.nextInt(100) < 50) {
                return raiseToMinimum(self, game);
            }
            return Action.call(self.getId());
        }

        if (fraction > FOLD_THRESHOLD) {
            return Action.fold(self.getId()); // дорого и слабо — фолд
        }
        if (fraction <= CALL_THRESHOLD) {
            return Action.call(self.getId()); // дёшево — колл
        }
        // Средняя цена: колл с вероятностью, иначе фолд
        return random.nextInt(100) < 50
                ? Action.call(self.getId())
                : Action.fold(self.getId());
    }

    /**
     * Рейз до минимально допустимого уровня (текущая ставка + minRaise),
     * но не больше стека (иначе all-in).
     */
    private Action raiseToMinimum(Player self, PokerGame game) {
        int target = game.getCurrentBet() + game.getMinRaise();
        int maxTarget = self.getCurrentBet() + self.getStack();
        if (target >= maxTarget) {
            return Action.allIn(self.getId());
        }
        return Action.raise(self.getId(), target);
    }

    /**
     * Сильная ли рука на ривере: категория комбинации не ниже пары.
     * Вызывается только когда общих карт 5 (итого 7 карт для оценки).
     */
    private boolean isStrongOnRiver(Player self, PokerGame game) {
        List<Card> seven = new ArrayList<>(self.getHand());
        seven.addAll(game.getCommunityCards());
        if (seven.size() != 7) {
            return isStrongPreFlop(self);
        }
        HandResult result = HandEvaluator.evaluate(seven);
        return result.getRank().getStrength() >= HandRank.ONE_PAIR.getStrength();
    }

    /**
     * Эвристика на префлопе (и ранних улицах, когда 7 карт ещё нет):
     * сильная рука, если есть пара или две карты не ниже дамы.
     */
    private boolean isStrongPreFlop(Player self) {
        List<Card> hand = self.getHand();
        if (hand.size() < 2) {
            return false;
        }
        Card a = hand.get(0);
        Card b = hand.get(1);
        if (a.getRank() == b.getRank()) {
            return true; // пара
        }
        int highThreshold = Rank.QUEEN.getValue();
        return a.getRank().getValue() >= highThreshold
                && b.getRank().getValue() >= highThreshold;
    }
}