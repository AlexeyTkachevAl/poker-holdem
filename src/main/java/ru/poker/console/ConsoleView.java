package ru.poker.console;

import ru.poker.engine.GameEvent;
import ru.poker.model.Card;
import ru.poker.model.Player;
import ru.poker.model.PokerGame;

import java.util.List;

/**
 * Весь вывод в консоль — только здесь.
 */
public class ConsoleView {

    public void printState(PokerGame game) {
        System.out.println("\n===== СТОЛ =====");
        System.out.println("Фаза: " + game.getPhase());
        System.out.println("Банк: " + game.getPot().total());
        System.out.print("Общие карты: ");
        if (game.getCommunityCards().isEmpty()) {
            System.out.println("—");
        } else {
            for (Card c : game.getCommunityCards()) System.out.print(c + " ");
            System.out.println();
        }
        System.out.println("Игроки:");
        for (Player p : game.getPlayers()) {
            System.out.printf("  #%d %s | стек=%d | ставка=%d | статус=%s | рука=%s%n",
                    p.getId(), p.getName(), p.getStack(), p.getCurrentBet(),
                    p.getStatus(), p.getHand());
        }
    }

    public void printEvents(List<GameEvent> events) {
        for (GameEvent e : events) {
            System.out.println("  • " + e.description());
        }
    }

    public void printLine(String s) {
        System.out.println(s);
    }
}