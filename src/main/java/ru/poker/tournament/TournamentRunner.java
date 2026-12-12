package ru.poker.tournament;

import ru.poker.engine.PokerEngine;
import ru.poker.model.Player;
import ru.poker.player.PlayerStrategy;
import ru.poker.player.SmartBotStrategy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Турнир: N независимых раздач с фиксированными стеками.
 * <p>
 * Каждая раздача создаёт свежих игроков, свежий {@link PokerEngine} и
 * собственный {@link Random} с seed'ом, производным от общего seed турнира
 * и номера раздачи. Это гарантирует воспроизводимость: один и тот же
 * seed турнира даёт одинаковый список {@link HandSummary} — как при
 * последовательном, так и при параллельном прогоне.
 */
public class TournamentRunner {

    /** Количество игроков за столом в каждой раздаче. */
    private static final int PLAYERS_PER_HAND = 3;

    /** Начальный стек каждого игрока в каждой раздаче. */
    private static final int INITIAL_STACK = 1000;

    /** Малый блайнд. */
    private static final int SMALL_BLIND = 10;

    /** Большой блайнд. */
    private static final int BIG_BLIND = 20;

    /**
     * Прогоняет N независимых раздач.
     *
     * @param handCount  число раздач
     * @param baseSeed   базовый seed турнира
     * @return список итогов раздач в порядке номеров
     */
    public List<HandSummary> run(int handCount, long baseSeed) {
        List<HandSummary> summaries = new ArrayList<>(handCount);
        for (int i = 1; i <= handCount; i++) {
            summaries.add(runSingleHand(i, baseSeed));
        }
        return summaries;
    }

    /**
     * Прогоняет одну раздачу с номером {@code handNumber}.
     * <p>
     * Seed раздачи = {@code baseSeed * 31 + handNumber} — детерминированная
     * функция, не зависящая от порядка вызовов. Поэтому параллельный прогон
     * (раздачи в разных потоках) даёт те же результаты.
     *
     * @param handNumber номер раздачи (с 1)
     * @param baseSeed   базовый seed турнира
     * @return итог раздачи
     */
    public HandSummary runSingleHand(int handNumber, long baseSeed) {
        long handSeed = baseSeed * 31L + handNumber;

        List<Player> players = new ArrayList<>();
        for (int id = 0; id < PLAYERS_PER_HAND; id++) {
            players.add(new Player(id, "Bot-" + id, INITIAL_STACK));
        }

        Map<Integer, PlayerStrategy> strategies = new HashMap<>();
        for (Player p : players) {
            strategies.put(p.getId(), new SmartBotStrategy(new Random(handSeed + p.getId())));
        }

        PokerEngine engine = new PokerEngine(players, strategies,
                new Random(handSeed), SMALL_BLIND, BIG_BLIND);

        Map<Integer, Integer> stackBefore = HandSummaryExtractor.snapshotStacks(engine);
        engine.playHand();
        return HandSummaryExtractor.extract(engine, handNumber, stackBefore);
    }
}