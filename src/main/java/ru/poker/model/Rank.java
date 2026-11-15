package ru.poker.model;

/**
 * Достоинство карты.
 * <p>
 * Значение {@link #getValue()} — числовое представление от 2 до 14,
 * где 11=J, 12=Q, 13=K, 14=A. Именно по этому значению сравниваются
 * карты и строится оценка комбинаций в {@link HandEvaluator}.
 */
public enum Rank {
    TWO(2, "2"),
    THREE(3, "3"),
    FOUR(4, "4"),
    FIVE(5, "5"),
    SIX(6, "6"),
    SEVEN(7, "7"),
    EIGHT(8, "8"),
    NINE(9, "9"),
    TEN(10, "10"),
    JACK(11, "J"),
    QUEEN(12, "Q"),
    KING(13, "K"),
    ACE(14, "A");

    private final int value;
    private final String symbol;

    Rank(int value, String symbol) {
        this.value = value;
        this.symbol = symbol;
    }

    /**
     * @return числовое значение достоинства (2..14)
     */
    public int getValue() {
        return value;
    }

    /**
     * @return символ для вывода (2..10, J, Q, K, A)
     */
    public String getSymbol() {
        return symbol;
    }
}