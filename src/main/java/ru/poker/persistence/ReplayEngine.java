package ru.poker.persistence;

import ru.poker.engine.Action;
import ru.poker.engine.PokerEngine;
import ru.poker.model.Player;
import ru.poker.model.PokerGame;

import java.util.List;

/**
 * Повтор партии из журнала действий: применяет действия по порядку
 * к движку и возвращает полученное состояние. Нужен для проверки
 * требования «повтор партии из журнала даёт ту же позицию».
 * <p>
 * Журнал должен содержать действия, совместимые с текущим состоянием
 * стола (например, сохранённые после раздачи). Для полного реплея с начала
 * раздачи журнал должен начинаться с блайндов/раздачи — это ответственность
 * вызывающего кода.
 */
public final class ReplayEngine {

    private ReplayEngine() {
    }

    /**
     * Применяет журнал действий к движку.
     *
     * @param engine    движок с восстановленным состоянием
     * @param actionLog журнал действий
     * @return движок после применения всех действий
     * @throws IllegalArgumentException если игрок из журнала не найден
     */
    public static PokerEngine replay(PokerEngine engine, List<Action> actionLog) {
        PokerGame game = engine.getGame();
        for (Action a : actionLog) {
            Player p = game.getPlayers().stream()
                    .filter(pl -> pl.getId() == a.playerId())
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Игрок id=" + a.playerId() + " не найден"));
            engine.applyAction(p, a);
        }
        return engine;
    }
}