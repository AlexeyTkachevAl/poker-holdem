package ru.poker.player;

import ru.poker.engine.Action;
import ru.poker.model.Player;
import ru.poker.model.PokerGame;

/**
 * Стратегия принятия решений. Реализуется ботами или консольным вводом.
 */
public interface PlayerStrategy {
    /**
     * Принимает решение по текущему состоянию.
     * @param self сам игрок, чей ход
     * @param game состояние стола на текущий момент
     * @return действие, которое нужно применить
     */
    Action decide(Player self, PokerGame game);
}