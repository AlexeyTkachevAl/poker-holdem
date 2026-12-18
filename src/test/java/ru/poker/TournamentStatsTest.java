package ru.poker;

import org.junit.jupiter.api.Test;
import ru.poker.model.HandRank;
import ru.poker.tournament.HandSummary;
import ru.poker.tournament.StatsFormatter;
import ru.poker.tournament.TournamentStats;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Тесты агрегации статистики через Stream API на фиксированных данных.
 */
class TournamentStatsTest {

    private HandSummary hand(int number, int pot, boolean showdown,
                             List<Integer> winners, HandRank rank) {
        return new HandSummary(number, pot, showdown, winners, rank);
    }

    @Test
    void emptyListProducesZeroStats() {
        TournamentStats s = TournamentStats.from(List.of());
        assertEquals(0, s.totalHands());
        assertEquals(0.0, s.averagePot());
        assertEquals(0.0, s.showdownFrequency());
        assertTrue(s.winShareByPlayer().isEmpty());
        assertTrue(s.rankDistribution().isEmpty());
    }

    @Test
    void averagePotAndShowdownFrequency() {
        List<HandSummary> summaries = List.of(
                hand(1, 100, true, List.of(0), HandRank.ONE_PAIR),
                hand(2, 200, false, List.of(1), null),
                hand(3, 300, true, List.of(0), HandRank.FLUSH),
                hand(4, 400, true, List.of(2), HandRank.STRAIGHT)
        );
        TournamentStats s = TournamentStats.from(summaries);

        assertEquals(4, s.totalHands());
        assertEquals(250.0, s.averagePot(), 0.001);
        assertEquals(0.75, s.showdownFrequency(), 0.001); // 3 из 4
    }

    @Test
    void winShareByPlayerCountsAllWinners() {
        // Раздача 2 — деление банка между 0 и 1
        List<HandSummary> summaries = List.of(
                hand(1, 100, false, List.of(0), null),
                hand(2, 200, true, List.of(0, 1), HandRank.ONE_PAIR),
                hand(3, 300, false, List.of(1), null),
                hand(4, 400, false, List.of(1), null)
        );
        TournamentStats s = TournamentStats.from(summaries);

        // Игрок 0 выиграл в раздачах 1 и 2 → 2/4 = 0.5
        assertEquals(0.5, s.winShareByPlayer().get(0), 0.001);
        // Игрок 1 выиграл в раздачах 2, 3, 4 → 3/4 = 0.75
        assertEquals(0.75, s.winShareByPlayer().get(1), 0.001);
    }

    @Test
    void rankDistributionCountsOnlyShowdownsWithRank() {
        List<HandSummary> summaries = List.of(
                hand(1, 100, true, List.of(0), HandRank.ONE_PAIR),
                hand(2, 200, true, List.of(0), HandRank.ONE_PAIR),
                hand(3, 300, true, List.of(1), HandRank.FLUSH),
                hand(4, 400, false, List.of(1), null) // без вскрытия — не учитывается
        );
        TournamentStats s = TournamentStats.from(summaries);

        assertEquals(2L, s.rankDistribution().get(HandRank.ONE_PAIR));
        assertEquals(1L, s.rankDistribution().get(HandRank.FLUSH));
        assertEquals(2, s.rankDistribution().size());
    }

    @Test
    void averageWinByPlayer() {
        List<HandSummary> summaries = List.of(
                hand(1, 100, false, List.of(0), null),
                hand(2, 300, false, List.of(0), null),
                hand(3, 200, false, List.of(1), null)
        );
        TournamentStats s = TournamentStats.from(summaries);

        // Игрок 0: банки 100 и 300 → среднее 200
        assertEquals(200.0, s.averageWinByPlayer().get(0), 0.001);
        // Игрок 1: банк 200 → среднее 200
        assertEquals(200.0, s.averageWinByPlayer().get(1), 0.001);
    }

    @Test
    void formatterProducesReadableText() {
        List<HandSummary> summaries = List.of(
                hand(1, 100, true, List.of(0), HandRank.ONE_PAIR),
                hand(2, 200, false, List.of(1), null)
        );
        TournamentStats s = TournamentStats.from(summaries);
        String text = StatsFormatter.format(s);

        assertTrue(text.contains("СТАТИСТИКА ТУРНИРА"));
        assertTrue(text.contains("Раздач: 2"));
        assertTrue(text.contains("Средний банк: 150,00") || text.contains("Средний банк: 150.00"),
                "Средний банк должен быть 150 — формат зависит от локали");
        assertTrue(text.contains("Пара"), "Должна быть категория 'Пара'");
    }
}