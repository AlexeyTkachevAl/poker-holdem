package ru.poker.model;

import java.util.List;

/**
 * Один банк (главный или побочный) и список игроков, имеющих право его забрать.
 * Возникает, когда у игроков разные стеки (кто-то пошел all-in на меньшую сумму).
 */
public class SidePot {

    private final int amount;
    private final List<Player> eligible;

    public SidePot(int amount, List<Player> eligible) {
        this.amount = amount;
        this.eligible = List.copyOf(eligible);
    }

    public int getAmount() { return amount; }
    public List<Player> getEligible() { return eligible; }
}