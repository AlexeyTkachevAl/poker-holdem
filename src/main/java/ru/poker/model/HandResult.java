package ru.poker.model;

import java.util.List;

/**
 * Результат оценки руки: категория и упорядоченный список «кикеров»
 * (карт, по которым разрешается равенство внутри категории).
 */
public final class HandResult implements Comparable<HandResult> {

    private final HandRank rank;
    private final List<Card> tiebreakers;

    /**
     * @param rank        категория комбинации
     * @param tiebreakers карты для разрешения ничьих (от старшей к младшей)
     */
    public HandResult(HandRank rank, List<Card> tiebreakers) {
        this.rank = rank;
        this.tiebreakers = List.copyOf(tiebreakers);
    }

    public HandRank getRank() {
        return rank;
    }

    public List<Card> getTiebreakers() {
        return tiebreakers;
    }

    /**
     * Сравнение двух рук. Возвращает > 0, если эта рука сильнее.
     */
    @Override
    public int compareTo(HandResult o) {
        int cmp = Integer.compare(rank.getStrength(), o.rank.getStrength());
        if (cmp != 0) return cmp;

        for (int i = 0; i < Math.min(tiebreakers.size(), o.tiebreakers.size()); i++) {
            // Сравниваем карты по их достоинству (метод compareTo из Card)
            cmp = tiebreakers.get(i).compareTo(o.tiebreakers.get(i));
            if (cmp != 0) return cmp;
        }
        return Integer.compare(tiebreakers.size(), o.tiebreakers.size());
    }

    @Override
    public String toString() {
        // Красивый вывод: Категория [Карта1, Карта2, ...]
        StringBuilder sb = new StringBuilder(rank.getTitle());
        if (!tiebreakers.isEmpty()) {
            sb.append(" [");
            for (int i = 0; i < tiebreakers.size(); i++) {
                sb.append(tiebreakers.get(i).toString());
                if (i < tiebreakers.size() - 1) sb.append(", ");
            }
            sb.append("]");
        }
        return sb.toString();
    }
}