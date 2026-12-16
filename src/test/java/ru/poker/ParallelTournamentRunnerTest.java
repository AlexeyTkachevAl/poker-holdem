package ru.poker;

import org.junit.jupiter.api.Test;
import ru.poker.tournament.HandSummary;
import ru.poker.tournament.ParallelTournamentRunner;
import ru.poker.tournament.TournamentRunner;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Тесты параллельного турнира: результат совпадает с последовательным,
 * порядок итогов сохраняется, число потоков валидируется.
 */
class ParallelTournamentRunnerTest {

    @Test
    void parallelMatchesSequential() {
        int handCount = 50;
        long seed = 42L;

        TournamentRunner seq = new TournamentRunner();
        List<HandSummary> expected = seq.run(handCount, seed);

        ParallelTournamentRunner par = new ParallelTournamentRunner();
        List<HandSummary> actual = par.run(handCount, seed, 4);

        assertEquals(expected, actual,
                "Параллельный прогон должен давать те же итоги, что и последовательный");
    }

    @Test
    void parallelMatchesSequentialWithDifferentThreadCounts() {
        int handCount = 30;
        long seed = 7L;

        TournamentRunner seq = new TournamentRunner();
        List<HandSummary> expected = seq.run(handCount, seed);

        ParallelTournamentRunner par = new ParallelTournamentRunner();
        List<HandSummary> withOne = par.run(handCount, seed, 1);
        List<HandSummary> withFour = par.run(handCount, seed, 4);

        assertEquals(expected, withOne, "1 поток → как последовательный");
        assertEquals(expected, withFour, "4 потока → как последовательный");
        assertEquals(withOne, withFour, "Разное число потоков → одинаковый результат");
    }

    @Test
    void handNumbersStayOrdered() {
        ParallelTournamentRunner par = new ParallelTournamentRunner();
        List<HandSummary> result = par.run(40, 99L, 4);
        assertEquals(40, result.size());
        for (int i = 0; i < result.size(); i++) {
            assertEquals(i + 1, result.get(i).handNumber(),
                    "Итоги должны идти в порядке номеров раздач");
        }
    }

    @Test
    void invalidThreadCountRejected() {
        ParallelTournamentRunner par = new ParallelTournamentRunner();
        assertThrows(IllegalArgumentException.class,
                () -> par.run(10, 1L, 0));
    }

    @Test
    void zeroHandsReturnsEmptyList() {
        ParallelTournamentRunner par = new ParallelTournamentRunner();
        List<HandSummary> result = par.run(0, 1L, 2);
        assertEquals(0, result.size());
    }
}