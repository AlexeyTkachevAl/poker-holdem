package ru.poker.tournament;

import ru.poker.engine.GameEvent;
import ru.poker.engine.PokerEngine;
import ru.poker.model.Card;
import ru.poker.model.HandEvaluator;
import ru.poker.model.HandRank;
import ru.poker.model.HandResult;
import ru.poker.model.Player;
import ru.poker.model.PokerGame;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Извлекает {@link HandSummary} из состояния движка после раздачи,
 * не изменяя механику.
 * <p>
 * Победители определяются по изменению стека с учётом вкладов в банк:
 * выигрыш игрока = {@code stackAfter - stackBefore + totalBetInHand}.
 * Если величина положительна — игрок выиграл часть банка.
 * <p>
 * Вскрытие определяется по наличию события «Вскрытие» (его эмитит
 * {@code PokerEngine.showdown()}). Категория выигрышной руки считается
 * через {@link HandEvaluator} по 7 картам победителя, если вскрытие было.
 */
public final class HandSummaryExtractor {

    private HandSummaryExtractor() {
    }

    /**
     * Строит итог раздачи.
     *
     * @param engine     движок после {@code playHand()}
     * @param handNumber номер раздачи
     * @param stackBefore стеки игроков до раздачи (ключ — id игрока)
     * @return итог раздачи
     */
    public static HandSummary extract(PokerEngine engine,
                                      int handNumber,
                                      Map<Integer, Integer> stackBefore) {
        PokerGame game = engine.getGame();
        List<Player> players = game.getPlayers();

        int potSize = players.stream()
                .mapToInt(Player::getTotalBetInHand)
                .sum();

        boolean showdown = engine.getEvents().stream()
                .map(GameEvent::description)
                .anyMatch(d -> d.contains("Вскрытие"));

        List<Integer> winners = new ArrayList<>();
        for (Player p : players) {
            int before = stackBefore.getOrDefault(p.getId(), p.getStack());
            int net = p.getStack() - before + p.getTotalBetInHand();
            if (net > 0) {
                winners.add(p.getId());
            }
        }

        HandRank winningRank = null;
        if (showdown && !winners.isEmpty()) {
            Player winner = players.stream()
                    .filter(p -> p.getId() == winners.get(0))
                    .findFirst()
                    .orElse(null);
            if (winner != null && winner.getHand().size() == 2
                    && game.getCommunityCards().size() == 5) {
                List<Card> seven = new ArrayList<>(winner.getHand());
                seven.addAll(game.getCommunityCards());
                HandResult result = HandEvaluator.evaluate(seven);
                winningRank = result.getRank();
            }
        }

        return new HandSummary(handNumber, potSize, showdown, winners, winningRank);
    }

    /**
     * Снимает стеки игроков до раздачи.
     *
     * @param engine движок до {@code playHand()}
     * @return карта id → стек
     */
    public static Map<Integer, Integer> snapshotStacks(PokerEngine engine) {
        Map<Integer, Integer> map = new HashMap<>();
        for (Player p : engine.getGame().getPlayers()) {
            map.put(p.getId(), p.getStack());
        }
        return map;
    }
}