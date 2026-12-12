package ru.poker;

import org.junit.jupiter.api.Test;
import ru.poker.tournament.HandSummary;
import ru.poker.tournament.TournamentRunner;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Тесты турнира: число раздач, воспроизводимость по seed,
 * наличие победителей и банка в каждом итоге.
 */
class TournamentRunnerTest {

    @Test
    void runsRequestedNumberOfHands() {
        TournamentRunner runner = new TournamentRunner();
        List<HandSummary> summaries = runner.run(10, 42L);
        assertEquals(10, summaries.size(), "Должно быть ровно 10 итогов раздач");
    }

    @Test
    void sameSeedProducesSameSummaries() {
        TournamentRunner r1 = new TournamentRunner();
        TournamentRunner r2 = new TournamentRunner();
        List<HandSummary> a = r1.run(20, 123L);
        List<HandSummary> b = r2.run(20, 123L);
        assertEquals(a, b, "Один seed → одинаковые итоги раздач");
    }

    @Test
    void differentSeedsProduceDifferentSummaries() {
        TournamentRunner r1 = new TournamentRunner();
        TournamentRunner r2 = new TournamentRunner();
        List<HandSummary> a = r1.run(20, 1L);
        List<HandSummary> b = r2.run(20, 2L);
        assertNotEquals(a, b, "Разные seed → разные итоги (статистически)");
    }

    @Test
    void everyHandHasWinnerAndPositivePot() {
        TournamentRunner runner = new TournamentRunner();
        List<HandSummary> summaries = runner.run(50, 7L);
        for (HandSummary s : summaries) {
            assertFalse(s.winnerIds().isEmpty(),
                    "В раздаче " + s.handNumber() + " должен быть хотя бы один победитель");
            assertTrue(s.potSize() > 0,
                    "В раздаче " + s.handNumber() + " банк должен быть положительным");
        }
    }

    @Test
    void handNumbersAreSequential() {
        TournamentRunner runner = new TournamentRunner();
        List<HandSummary> summaries = runner.run(15, 99L);
        for (int i = 0; i < summaries.size(); i++) {
            assertEquals(i + 1, summaries.get(i).handNumber(),
                    "Номера раздач должны идти подряд с 1");
        }
    }

    @Test
    void showdownFlagAndWinningRankAreConsistent() {
        TournamentRunner runner = new TournamentRunner();
        List<HandSummary> summaries = runner.run(100, 5L);
        boolean anyShowdown = false;
        for (HandSummary s : summaries) {
            if (s.showdown()) {
                anyShowdown = true;
                assertTrue(s.winningRank() != null,
                        "При вскрытии категория выигрышной руки должна быть известна");
            }
        }
        assertTrue(anyShowdown, "Хотя бы одна раздача из 100 должна дойти до вскрытия");
    }
}