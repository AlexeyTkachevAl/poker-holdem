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

    public static HandResult evaluate(List<Card> cards) {
        if (cards.size() != 7) {
            throw new IllegalArgumentException("Ожидалось 7 карт, получено " + cards.size());
        }

        HandResult best = null;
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

    static HandResult evaluateFive(List<Card> hand) {
        List<Card> sorted = new ArrayList<>(hand);
        sorted.sort(Collections.reverseOrder()); // от старшей к младшей

        // Считаем частоту каждого достоинства
        Map<Integer, Integer> freq = new TreeMap<>(Collections.reverseOrder());
        for (Card c : sorted) {
            freq.merge(c.getRank().getValue(), 1, Integer::sum);
        }

        boolean flush = sorted.stream().map(Card::getSuit).distinct().count() == 1;
        int straightHigh = straightHigh(sorted);

        // 1. Стрит-флеш / Роял-флеш
        if (flush && straightHigh > 0) {
            if (straightHigh == 14) {
                // Берем 5 старших карт для вывода
                return new HandResult(HandRank.ROYAL_FLUSH, sorted.subList(0, 5));
            }
            return new HandResult(HandRank.STRAIGHT_FLUSH, sorted.subList(0, 5));
        }

        // 2. Каре
        int four = valueWithFreq(freq, 4);
        if (four > 0) {
            List<Card> tb = new ArrayList<>();
            for (Card c : sorted) {
                if (c.getRank().getValue() == four) tb.add(0, c); // сначала каре
            }
            for (Card c : sorted) {
                if (c.getRank().getValue() != four) { tb.add(c); break; } // потом кикер
            }
            return new HandResult(HandRank.FOUR_OF_A_KIND, tb);
        }

        // 3. Фулл-хаус
        int three = valueWithFreq(freq, 3);
        int two = valueWithFreq(freq, 2);
        if (three > 0 && two > 0) {
            List<Card> tb = new ArrayList<>();
            for (Card c : sorted) if (c.getRank().getValue() == three) tb.add(c);
            for (Card c : sorted) if (c.getRank().getValue() == two) tb.add(c);
            return new HandResult(HandRank.FULL_HOUSE, tb);
        }

        // 4. Флеш
        if (flush) {
            return new HandResult(HandRank.FLUSH, sorted);
        }

        // 5. Стрит
        if (straightHigh > 0) {
            List<Card> tb = new ArrayList<>();
            // Для стрита берем по одной карте каждого достоинства
            List<Integer> used = new ArrayList<>();
            for (Card c : sorted) {
                if (!used.contains(c.getRank().getValue()) && used.size() < 5) {
                    tb.add(c);
                    used.add(c.getRank().getValue());
                }
            }
            return new HandResult(HandRank.STRAIGHT, tb);
        }

        // 6. Тройка
        if (three > 0) {
            List<Card> tb = new ArrayList<>();
            for (Card c : sorted) if (c.getRank().getValue() == three) tb.add(c);
            int kickers = 0;
            for (Card c : sorted) {
                if (c.getRank().getValue() != three && kickers < 2) {
                    tb.add(c);
                    kickers++;
                }
            }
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
            List<Card> tb = new ArrayList<>();
            for (Card c : sorted) if (c.getRank().getValue() == p1) tb.add(c);
            for (Card c : sorted) if (c.getRank().getValue() == p2) tb.add(c);
            for (Card c : sorted) {
                if (c.getRank().getValue() != p1 && c.getRank().getValue() != p2) {
                    tb.add(c);
                    break;
                }
            }
            return new HandResult(HandRank.TWO_PAIR, tb);
        }

        // 8. Пара
        if (two > 0) {
            List<Card> tb = new ArrayList<>();
            for (Card c : sorted) if (c.getRank().getValue() == two) tb.add(c);
            int kickers = 0;
            for (Card c : sorted) {
                if (c.getRank().getValue() != two && kickers < 3) {
                    tb.add(c);
                    kickers++;
                }
            }
            return new HandResult(HandRank.ONE_PAIR, tb);
        }

        // 9. Старшая карта
        return new HandResult(HandRank.HIGH_CARD, sorted);
    }

    private static int straightHigh(List<Card> sorted) {
        List<Integer> distinct = new ArrayList<>();
        for (Card c : sorted) {
            int v = c.getRank().getValue();
            if (!distinct.contains(v)) distinct.add(v);
        }
        if (distinct.size() < 5) return 0;

        for (int i = 0; i + 4 < distinct.size(); i++) {
            if (distinct.get(i) - 1 == distinct.get(i + 1)
                    && distinct.get(i + 1) - 1 == distinct.get(i + 2)
                    && distinct.get(i + 2) - 1 == distinct.get(i + 3)
                    && distinct.get(i + 3) - 1 == distinct.get(i + 4)) {
                return distinct.get(i);
            }
        }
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