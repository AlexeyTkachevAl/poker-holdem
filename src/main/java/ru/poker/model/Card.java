package ru.poker.model;

import java.util.Objects;

/**
 * Игральная карта: пара (достоинство, масть).
 * <p>
 * Класс неизменяемый ({@code final}, все поля {@code final}).
 * Это важно: карты передаются между слоями, хранятся в коллекциях,
 * используются как ключи в {@code HashSet}. Изменяемость привела бы
 * к трудноуловимым ошибкам.
 * <p>
 * Реализует {@link Comparable}: сначала сравнение по достоинству,
 * затем по масти. Это даёт детерминированную сортировку руки и
 * удобно для тестов.
 */
public final class Card implements Comparable<Card> {

    private final Rank rank;
    private final Suit suit;

    /**
     * @param rank достоинство; не {@code null}
     * @param suit масть; не {@code null}
     */
    public Card(Rank rank, Suit suit) {
        this.rank = Objects.requireNonNull(rank, "rank не может быть null");
        this.suit = Objects.requireNonNull(suit, "suit не может быть null");
    }

    /**
     * @return достоинство карты
     */
    public Rank getRank() {
        return rank;
    }

    /**
     * @return масть карты
     */
    public Suit getSuit() {
        return suit;
    }

    /**
     * Сравнение карт: сначала по достоинству, затем по масти.
     * <p>
     * Для покерной оценки это не «сила карты» (масть не делает карту сильнее),
     * а именно порядок для детерминированной сортировки руки.
     */
    @Override
    public int compareTo(Card other) {
        int byRank = Integer.compare(rank.getValue(), other.rank.getValue());
        if (byRank != 0) {
            return byRank;
        }
        return suit.compareTo(other.suit);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Card card)) return false;
        return rank == card.rank && suit == card.suit;
    }

    @Override
    public int hashCode() {
        return Objects.hash(rank, suit);
    }

    @Override
    public String toString() {
        return rank.getSymbol() + suit.getSymbol();
    }
}