package ru.poker.tournament;

import ru.poker.model.HandRank;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Агрегированная статистика турнира по списку {@link HandSummary}.
 * <p>
 * Все метрики считаются через Stream API. Класс неизменяемый: поля —
 * {@code record}-компоненты, коллекции обёрнуты в {@code Map.copyOf}.
 * Это позволяет безопасно передавать статистику между потоками.
 *
 * @param totalHands          всего раздач
 * @param averagePot          средний размер банка
 * @param showdownFrequency   частота вскрытий (доля раздач, дошедших до showdown)
 * @param winShareByPlayer    доля выигранных раздач по игрокам (id → доля от totalHands)
 * @param averageWinByPlayer  средний выигрыш (банк) на раздачу по игрокам (id → среднее)
 * @param rankDistribution    распределение категорий выигрышных рук (категория → число раз)
 */
public record TournamentStats(
        int totalHands,
        double averagePot,
        double showdownFrequency,
        Map<Integer, Double> winShareByPlayer,
        Map<Integer, Double> averageWinByPlayer,
        Map<HandRank, Long> rankDistribution) {

    /**
     * Считает статистику по списку итогов раздач.
     *
     * @param summaries итоги раздач
     * @return агрегированная статистика
     */
    public static TournamentStats from(List<HandSummary> summaries) {
        int total = summaries.size();

        double avgPot = summaries.stream()
                .mapToInt(HandSummary::potSize)
                .average()
                .orElse(0.0);

        long showdowns = summaries.stream()
                .filter(HandSummary::showdown)
                .count();
        double showdownFreq = total == 0 ? 0.0 : (double) showdowns / total;

        // Плоский поток победителей: каждая раздача может иметь несколько победителей
        // (деление банка). Считаем, сколько раз каждый id выиграл, затем делим на total.
        Map<Integer, Long> winCountByPlayer = summaries.stream()
                .flatMap(s -> s.winnerIds().stream())
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        Map<Integer, Double> winShare = winCountByPlayer.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> total == 0 ? 0.0 : (double) e.getValue() / total));

        // Средний выигрыш на раздачу: для каждого победителя берём банк раздачи,
        // группируем по id и считаем среднее.
        Map<Integer, Double> avgWin = summaries.stream()
                .flatMap(s -> s.winnerIds().stream().map(id -> Map.entry(id, s.potSize())))
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        Collectors.averagingInt(Map.Entry::getValue)));

        // Распределение категорий: только раздачи со вскрытием и известной категорией.
        Map<HandRank, Long> rankDist = summaries.stream()
                .filter(s -> s.winningRank() != null)
                .collect(Collectors.groupingBy(
                        HandSummary::winningRank,
                        Collectors.counting()));

        return new TournamentStats(
                total,
                avgPot,
                showdownFreq,
                Map.copyOf(winShare),
                Map.copyOf(avgWin),
                Map.copyOf(rankDist));
    }
}