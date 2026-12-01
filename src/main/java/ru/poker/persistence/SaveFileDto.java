package ru.poker.persistence;

import java.util.ArrayList;
import java.util.List;

/**
 * Корневой объект JSON-файла сохранения:
 * состояние стола + журнал действий + метаданные.
 */
public class SaveFileDto {

    /** Версия формата — на случай будущих изменений. */
    public int formatVersion = 1;

    /** Состояние стола на момент сохранения. */
    public GameStateDto state;

    /** Журнал действий, приведших к этому состоянию (может быть пустым). */
    public List<ActionLogEntryDto> actionLog = new ArrayList<>();

    /** Произвольная метка (например, "after flop"). */
    public String comment;
}