package ru.poker.tournament;

import ru.poker.model.HandRank;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Форматирует {@link TournamentStats} в читаемый текст.
 * <p>
 * Отдельный класс — чтобы статистика не печатала сама (то же разделение,
 * что «правила отделены от вывода»). Форматтер возвращает строку; куда её
 * вывести — решает вызывающий код.
 */
public final class StatsFormatter {

    private StatsFormatter() {
    }

    /**
     * @param stats агрегированная статистика
     * @return многострочное текстовое представление
     */
    public static String format(TournamentStats stats) {
        StringBuilder sb = new StringBuilder();
        sb.append("===== СТАТИСТИКА ТУРНИРА =====\n");
        sb.append(String.format("Раздач: %d%n", stats.totalHands()));
        sb.append(String.format("Средний банк: %.2f%n", stats.averagePot()));
        sb.append(String.format("Частота вскрытий: %.2f%%%n", stats.showdownFrequency() * 100.0));

        sb.append("\nДоля выигранных раздач по игрокам:\n");
        stats.winShareByPlayer().entrySet().stream()
                .sorted(Map.Entry.<Integer, Double>comparingByValue().reversed())
                .forEach(e -> sb.append(String.format(
                        "  Игрок %d: %.2f%%%n", e.getKey(), e.getValue() * 100.0)));

        sb.append("\nСредний банк при победе по игрокам:\n");
        stats.averageWinByPlayer().entrySet().stream()
                .sorted(Map.Entry.<Integer, Double>comparingByValue().reversed())
                .forEach(e -> sb.append(String.format(
                        "  Игрок %d: %.2f%n", e.getKey(), e.getValue())));

        sb.append("\nРаспределение категорий выигрышных рук:\n");
        List<Map.Entry<HandRank, Long>> entries = stats.rankDistribution().entrySet().stream()
                .sorted(Comparator.comparingInt(
                        (Map.Entry<HandRank, Long> e) -> e.getKey().getStrength()).reversed())
                .collect(Collectors.toList());
        if (entries.isEmpty()) {
            sb.append("  (нет данных — не было вскрытий)\n");
        } else {
            for (Map.Entry<HandRank, Long> e : entries) {
                sb.append(String.format("  %s: %d%n",
                        e.getKey().getTitle(), e.getValue()));
            }
        }
        return sb.toString();
    }
}