package ru.poker.tournament;

import ru.poker.model.HandRank;

import java.util.List;

/**
 * Итог одной раздачи для статистики турнира.
 * <p>
 * Не зависит от {@link ru.poker.engine.PokerEngine} и не хранит ссылок на
 * доменные объекты — только значения. Это позволяет безопасно собирать
 * статистику в параллельных потоках и сериализовать при необходимости.
 *
 * @param handNumber    номер раздачи в турнире (с 1)
 * @param potSize       суммарный банк раздачи
 * @param showdown      дошло ли до вскрытия
 * @param winnerIds     id победителей (может быть несколько при делении банка)
 * @param winningRank   категория выигрышной руки, или {@code null} при победе без вскрытия
 */
public record HandSummary(
        int handNumber,
        int potSize,
        boolean showdown,
        List<Integer> winnerIds,
        HandRank winningRank) {

    /**
     * Компактный конструктор: защищает список победителей от null
     * и делает его неизменяемым.
     */
    public HandSummary {
        winnerIds = winnerIds == null ? List.of() : List.copyOf(winnerIds);
    }

    /**
     * @return {@code true}, если победитель один
     */
    public boolean hasSingleWinner() {
        return winnerIds.size() == 1;
    }
}