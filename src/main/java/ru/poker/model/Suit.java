package ru.poker.model;

/**
 * Масть игральной карты.
 * <p>
 * В Техасском холдеме масть важна только для определения флеша
 * ({@link HandRank#FLUSH}) и стрит-флеша ({@link HandRank#STRAIGHT_FLUSH}).
 * Для остальных комбинаций сравниваются только достоинства.
 */
public enum Suit {
    CLUBS("♣"),
    DIAMONDS("♦"),
    HEARTS("♥"),
    SPADES("♠");

    private final String symbol;

    Suit(String symbol) {
        this.symbol = symbol;
    }

    /**
     * @return символ масти для вывода в консоль
     */
    public String getSymbol() {
        return symbol;
    }

    /**
     * @return {@code true}, если масть красная (бубны или червы)
     */
    public boolean isRed() {
        return this == DIAMONDS || this == HEARTS;
    }
}