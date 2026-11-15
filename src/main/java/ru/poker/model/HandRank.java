package ru.poker.model;

/**
 * Категории покерных комбинаций в порядке возрастания старшинства.
 * <p>
 * Значение {@link #strength} используется для сравнения: чем больше, тем сильнее.
 * Порядок взят из классических правил Техасского холдема.
 */
public enum HandRank {
    HIGH_CARD(1, "Старшая карта"),
    ONE_PAIR(2, "Пара"),
    TWO_PAIR(3, "Две пары"),
    THREE_OF_A_KIND(4, "Тройка"),
    STRAIGHT(5, "Стрит"),
    FLUSH(6, "Флеш"),
    FULL_HOUSE(7, "Фулл-хаус"),
    FOUR_OF_A_KIND(8, "Каре"),
    STRAIGHT_FLUSH(9, "Стрит-флеш"),
    ROYAL_FLUSH(10, "Роял-флеш");

    private final int strength;
    private final String title;

    HandRank(int strength, String title) {
        this.strength = strength;
        this.title = title;
    }

    /**
     * @return числовая сила комбинации (1..10)
     */
    public int getStrength() {
        return strength;
    }

    /**
     * @return русское название для вывода
     */
    public String getTitle() {
        return title;
    }
}