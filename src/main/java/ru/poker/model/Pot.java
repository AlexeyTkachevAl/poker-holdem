package ru.poker.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Главный и побочные банки. Побочные банки формируются при неравных стеках:
 * каждый игрок претендует только на ту часть банка, которую покрыл.
 */
public class Pot {

    private final List<SidePot> sidePots = new ArrayList<>();

    /**
     * Пересчитывает побочные банки из вкладов игроков.
     * @param players все игроки (включая сбросивших — они вкладывают, но не претендуют)
     */
    public void recalculate(List<Player> players) {
        sidePots.clear();
        List<Player> contributors = new ArrayList<>();
        for (Player p : players) {
            if (p.getTotalBetInHand() > 0) contributors.add(p);
        }
        contributors.sort((a, b) -> Integer.compare(a.getTotalBetInHand(), b.getTotalBetInHand()));

        int previous = 0;
        for (int i = 0; i < contributors.size(); i++) {
            Player p = contributors.get(i);
            int level = p.getTotalBetInHand();
            if (level == previous) continue;

            int potAmount = 0;
            List<Player> eligible = new ArrayList<>();
            for (Player c : contributors) {
                int contribution = Math.min(c.getTotalBetInHand(), level) - previous;
                if (contribution > 0) potAmount += contribution;
                if (c.getTotalBetInHand() >= level && c.getStatus() != PlayerStatus.FOLDED
                        && c.getStatus() != PlayerStatus.OUT) {
                    eligible.add(c);
                }
            }
            if (potAmount > 0) {
                sidePots.add(new SidePot(potAmount, eligible));
            }
            previous = level;
        }
    }

    public List<SidePot> getSidePots() {
        return sidePots;
    }

    /**
     * @return суммарный банк
     */
    public int total() {
        return sidePots.stream().mapToInt(SidePot::getAmount).sum();
    }
}