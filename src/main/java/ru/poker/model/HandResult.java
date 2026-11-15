package ru.poker.model;

import java.util.List;

/**
 * Результат оценки руки: категория и упорядоченный список «кикеров»
 * (значений достоинств, по которым разрешается равенство внутри категории).
 * <p>
 * Реализует {@link Comparable}: сначала сравнивается категория,
 * затем — кикеры по очереди.
 */
public final class HandResult implements Comparable<HandResult> {

    private final HandRank rank;
    private final List<Integer> tiebreakers;

    /**
     * @param rank        категория комбинации
     * @param tiebreakers значения достоинств для разрешения ничьих (от старшего к младшему)
     */
    public HandResult(HandRank rank, List<Integer> tiebreakers) {
        this.rank = rank;
        this.tiebreakers = List.copyOf(tiebreakers);
    }

    public HandRank getRank() {
        return rank;
    }

    public List<Integer> getTiebreakers() {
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
            cmp = Integer.compare(tiebreakers.get(i), o.tiebreakers.get(i));
            if (cmp != 0) return cmp;
        }
        return Integer.compare(tiebreakers.size(), o.tiebreakers.size());
    }

    @Override
    public String toString() {
        return rank.getTitle() + (tiebreakers.isEmpty() ? "" : " " + tiebreakers);
    }
}