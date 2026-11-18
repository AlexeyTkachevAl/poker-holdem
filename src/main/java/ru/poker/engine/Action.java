package ru.poker.engine;

/**
 * Действие игрока.
 * @param playerId id игрока
 * @param type тип действия
 * @param amount сумма (для RAISE — новый уровень ставки, для CALL игнорируется)
 */
public record Action(int playerId, ActionType type, int amount) {

    public static Action fold(int playerId) {
        return new Action(playerId, ActionType.FOLD, 0);
    }

    public static Action check(int playerId) {
        return new Action(playerId, ActionType.CHECK, 0);
    }

    public static Action call(int playerId) {
        return new Action(playerId, ActionType.CALL, 0);
    }

    public static Action raise(int playerId, int newLevel) {
        return new Action(playerId, ActionType.RAISE, newLevel);
    }

    public static Action allIn(int playerId) {
        return new Action(playerId, ActionType.ALL_IN, 0);
    }
}