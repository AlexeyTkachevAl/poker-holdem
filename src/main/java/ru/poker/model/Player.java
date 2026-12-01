package ru.poker.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Игрок за столом: рука, стек, текущая ставка в раунде, статус.
 */
public class Player {

    private final int id;
    private final String name;
    private int stack;
    private final List<Card> hand = new ArrayList<>();
    private int currentBet;
    private int totalBetInHand;
    private PlayerStatus status = PlayerStatus.ACTIVE;
    private boolean dealer;

    public Player(int id, String name, int stack) {
        this.id = id;
        this.name = name;
        this.stack = stack;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getStack() { return stack; }
    public List<Card> getHand() { return hand; }
    public int getCurrentBet() { return currentBet; }
    public int getTotalBetInHand() { return totalBetInHand; }
    public PlayerStatus getStatus() { return status; }
    public boolean isDealer() { return dealer; }

    public void setStatus(PlayerStatus status) { this.status = status; }
    public void setDealer(boolean dealer) { this.dealer = dealer; }

    /**
     * Очищает руку и текущую ставку перед новой раздачей.
     */
    public void resetForNewHand() {
        hand.clear();
        currentBet = 0;
        totalBetInHand = 0;
        status = stack > 0 ? PlayerStatus.ACTIVE : PlayerStatus.OUT;
    }

    /**
     * Обнуляет текущую ставку раунда (при переходе на флоп/терн/ривер).
     */
    public void clearRoundBet() {
        currentBet = 0;
    }

    /**
     * Снимает деньги в банк.
     * @param amount сумма; не больше стека
     * @return фактически снятая сумма
     */
    public int bet(int amount) {
        int actual = Math.min(amount, stack);
        stack -= actual;
        currentBet += actual;
        totalBetInHand += actual;
        if (stack == 0) {
            status = PlayerStatus.ALL_IN;
        }
        return actual;
    }

    /**
     * Возвращает неиспользованную часть ставки (при превышении).
     */
    public void refund(int amount) {
        stack += amount;
        currentBet -= amount;
        totalBetInHand -= amount;
        if (status == PlayerStatus.ALL_IN && stack > 0) {
            status = PlayerStatus.ACTIVE;
        }
    }

    public void fold() {
        status = PlayerStatus.FOLDED;
    }

    public void winPot(int amount) {
        stack += amount;
    }

    public boolean canAct() {
        return status == PlayerStatus.ACTIVE;
    }

    /**
     * Восстанавливает ставки из сохранённого состояния (для JSON-загрузки).
     * Не меняет стек и статус — только поля ставок.
     *
     * @param currentBet     ставка в текущем раунде
     * @param totalBetInHand суммарный вклад в банк за раздачу
     */
    public void restoreBets(int currentBet, int totalBetInHand) {
        this.currentBet = currentBet;
        this.totalBetInHand = totalBetInHand;
    }

    @Override
    public String toString() {
        return name + "(стек=" + stack + ", ставка=" + currentBet + ")";
    }
}