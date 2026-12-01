package ru.poker.persistence;

import ru.poker.engine.Action;
import ru.poker.engine.ActionType;

/**
 * DTO одной записи журнала действий для JSON.
 * <p>
 * Поля простые ({@code int}, {@code String}), чтобы Jackson сериализовал
 * без кастомных сериализаторов. Преобразование в доменное {@link Action} —
 * в {@link #toAction()}.
 */
public class ActionLogEntryDto {

    /** Идентификатор игрока, сделавшего действие. */
    public int playerId;

    /** Тип действия строкой: FOLD, CHECK, CALL, RAISE, ALL_IN. */
    public String type;

    /** Сумма (для RAISE — новый уровень ставки, для остальных 0). */
    public int amount;

    /**
     * Пустой конструктор нужен Jackson для десериализации.
     */
    public ActionLogEntryDto() {
    }

    /**
     * @param playerId id игрока
     * @param type     тип действия строкой
     * @param amount   сумма
     */
    public ActionLogEntryDto(int playerId, String type, int amount) {
        this.playerId = playerId;
        this.type = type;
        this.amount = amount;
    }

    /**
     * Создаёт DTO из доменного действия.
     *
     * @param action действие движка
     * @return DTO для JSON
     */
    public static ActionLogEntryDto from(Action action) {
        return new ActionLogEntryDto(
                action.playerId(),
                action.type().name(),
                action.amount());
    }

    /**
     * Восстанавливает доменное действие из DTO.
     *
     * @return действие движка
     */
    public Action toAction() {
        return new Action(playerId, ActionType.valueOf(type), amount);
    }
}