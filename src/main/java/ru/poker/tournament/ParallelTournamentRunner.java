package ru.poker.tournament;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Параллельный прогон турнира: раздачи выполняются в пуле потоков.
 * <p>
 * Каждая раздача независима (свежие игроки, движок, {@link java.util.Random})
 * и имеет seed, производный от номера раздачи, а не от порядка выполнения.
 * Поэтому результат параллельного прогона совпадает с результатом
 * последовательного {@link TournamentRunner}.
 * <p>
 * Итоги собираются в порядке номеров раздач (1, 2, 3, ...), а не в порядке
 * завершения потоков.
 */
public class ParallelTournamentRunner {

    private final TournamentRunner sequentialRunner = new TournamentRunner();

    /**
     * Прогоняет N раздач в пуле из {@code threadCount} потоков.
     *
     * @param handCount   число раздач
     * @param baseSeed    базовый seed турнира
     * @param threadCount число потоков в пуле (должно быть ≥ 1)
     * @return список итогов раздач в порядке номеров
     * @throws IllegalArgumentException если {@code threadCount < 1}
     * @throws RuntimeException         если какая-то раздача завершилась ошибкой
     */
    public List<HandSummary> run(int handCount, long baseSeed, int threadCount) {
        if (threadCount < 1) {
            throw new IllegalArgumentException("threadCount должен быть ≥ 1, получено " + threadCount);
        }

        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        try {
            List<Future<HandSummary>> futures = new ArrayList<>(handCount);
            for (int i = 1; i <= handCount; i++) {
                final int handNumber = i;
                Callable<HandSummary> task = () ->
                        sequentialRunner.runSingleHand(handNumber, baseSeed);
                futures.add(pool.submit(task));
            }

            List<HandSummary> result = new ArrayList<>(handCount);
            for (Future<HandSummary> f : futures) {
                result.add(f.get());
            }
            return result;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Параллельный прогон прерван", e);
        } catch (ExecutionException e) {
            throw new RuntimeException("Раздача завершилась ошибкой", e.getCause());
        } finally {
            pool.shutdown();
            try {
                if (!pool.awaitTermination(10, TimeUnit.SECONDS)) {
                    pool.shutdownNow();
                }
            } catch (InterruptedException e) {
                pool.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
}