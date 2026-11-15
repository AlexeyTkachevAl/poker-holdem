package ru.poker.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Определяет лучшую пятикарточную комбинацию из семи карт
 * (2 в руке + 5 на столе) в Техасском холдеме.
 */
public final class HandEvaluator {

    private HandEvaluator() {}

    /**
     * Выбирает лучшую комбинацию из семи карт.
     * @param cards ровно 7 карт
     * @return результат оценки
     * @throws IllegalArgumentException если карт не 7
     */
    public static HandResult evaluate(List<Card> cards) {
        if (cards.size() != 7) {
            throw new IllegalArgumentException("Ожидалось 7 карт, получено " + cards.size());
        }

        HandResult best = null;
        // Перебираем все 21 сочетание по 5 карт
        for (int a = 0; a < 7; a++)
            for (int b = a + 1; b < 7; b++)
                for (int c = b + 1; c < 7; c++)
                    for (int d = c + 1; d < 7; d++)
                        for (int e = d + 1; e < 7; e++) {
                            List<Card> combo = List.of(
                                    cards.get(a), cards.get(b), cards.get(c),
                                    cards.get(d), cards.get(e));
                            HandResult r = evaluateFive(combo);
                            if (best == null || r.compareTo(best) > 0) {
                                best = r;
                            }
                        }
        return best;
    }

    /**
     * Оценивает ровно 5 карт.
     */
    static HandResult evaluateFive(List<Card> hand) {
        // Сортируем карты от старшей к младшей
        List<Card> sorted = new ArrayList<>(hand);
        sorted.sort(Collections.reverseOrder());

        // Считаем частоту каждого достоинства
        Map<Integer, Integer> freq = new TreeMap<>(Collections.reverseOrder());
        for (Card c : sorted) {
            freq.merge(c.getRank().getValue(), 1, Integer::sum);
        }

        boolean flush = sorted.stream().map(Card::getSuit).distinct().count() == 1;
        List<Integer> values = new ArrayList<>();
        for (Card c : sorted) values.add(c.getRank().getValue());
        int straightHigh = straightHigh(values);

        // 1. Стрит-флеш / Роял-флеш
        if (flush && straightHigh > 0) {
            if (straightHigh == 14) {
                return new HandResult(HandRank.ROYAL_FLUSH, List.of(14));
            }
            return new HandResult(HandRank.STRAIGHT_FLUSH, List.of(straightHigh));
        }

        // 2. Каре
        int four = valueWithFreq(freq, 4);
        if (four > 0) {
            List<Integer> tb = new ArrayList<>();
            tb.add(four);
            for (int v : freq.keySet()) if (v != four) tb.add(v);
            return new HandResult(HandRank.FOUR_OF_A_KIND, tb);
        }

        // 3. Фулл-хаус
        int three = valueWithFreq(freq, 3);
        int two = valueWithFreq(freq, 2);
        if (three > 0 && two > 0) {
            return new HandResult(HandRank.FULL_HOUSE, List.of(three, two));
        }

        // 4. Флеш
        if (flush) {
            return new HandResult(HandRank.FLUSH, values);
        }

        // 5. Стрит
        if (straightHigh > 0) {
            return new HandResult(HandRank.STRAIGHT, List.of(straightHigh));
        }

        // 6. Тройка
        if (three > 0) {
            List<Integer> tb = new ArrayList<>();
            tb.add(three);
            for (int v : freq.keySet()) if (v != three) tb.add(v);
            return new HandResult(HandRank.THREE_OF_A_KIND, tb);
        }

        // 7. Две пары
        List<Integer> pairs = new ArrayList<>();
        for (Map.Entry<Integer, Integer> e : freq.entrySet()) {
            if (e.getValue() == 2) pairs.add(e.getKey());
        }
        if (pairs.size() >= 2) {
            Collections.sort(pairs, Collections.reverseOrder());
            int p1 = pairs.get(0);
            int p2 = pairs.get(1);
            int kicker = 0;
            for (int v : freq.keySet()) {
                if (v != p1 && v != p2) { kicker = v; break; }
            }
            return new HandResult(HandRank.TWO_PAIR, List.of(p1, p2, kicker));
        }

        // 8. Пара
        if (two > 0) {
            List<Integer> tb = new ArrayList<>();
            tb.add(two);
            for (int v : freq.keySet()) if (v != two) tb.add(v);
            return new HandResult(HandRank.ONE_PAIR, tb);
        }

        // 9. Старшая карта
        return new HandResult(HandRank.HIGH_CARD, values);
    }

    /**
     * Возвращает значение старшей карты стрита (A-2-3-4-5 даёт 5, не 14), иначе 0.
     */
    private static int straightHigh(List<Integer> values) {
        List<Integer> distinct = new ArrayList<>();
        for (int v : values) if (!distinct.contains(v)) distinct.add(v);
        Collections.sort(distinct, Collections.reverseOrder());
        if (distinct.size() < 5) return 0;

        // Проверка обычного стрита
        for (int i = 0; i + 4 < distinct.size(); i++) {
            if (distinct.get(i) - 1 == distinct.get(i + 1)
                    && distinct.get(i + 1) - 1 == distinct.get(i + 2)
                    && distinct.get(i + 2) - 1 == distinct.get(i + 3)
                    && distinct.get(i + 3) - 1 == distinct.get(i + 4)) {
                return distinct.get(i);
            }
        }
        // Колесо A-2-3-4-5 (туз играет как 1)
        List<Integer> wheel = List.of(14, 5, 4, 3, 2);
        if (distinct.containsAll(wheel)) return 5;
        return 0;
    }

    private static int valueWithFreq(Map<Integer, Integer> freq, int target) {
        for (Map.Entry<Integer, Integer> e : freq.entrySet()) {
            if (e.getValue() == target) return e.getKey();
        }
        return 0;
    }
}