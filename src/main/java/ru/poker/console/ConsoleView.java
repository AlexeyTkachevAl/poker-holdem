package ru.poker.console;

import ru.poker.engine.GameEvent;
import ru.poker.model.Card;
import ru.poker.model.Player;
import ru.poker.model.PokerGame;
import ru.poker.tournament.StatsFormatter;
import ru.poker.tournament.TournamentStats;

import java.util.List;

/**
 * Весь вывод в консоль — только здесь.
 * <p>
 * Никакой логики принятия решений и работы с файлами: только печать.
 */
public class ConsoleView {

    /**
     * Печатает состояние стола.
     *
     * @param game текущее состояние
     */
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

    /**
     * Печатает события раздачи.
     *
     * @param events список событий
     */
    public void printEvents(List<GameEvent> events) {
        for (GameEvent e : events) {
            System.out.println("  • " + e.description());
        }
    }

    /**
     * Печатает строку.
     *
     * @param s текст
     */
    public void printLine(String s) {
        System.out.println(s);
    }

    /**
     * Печатает статистику турнира.
     *
     * @param stats агрегированная статистика
     */
    public void printStats(TournamentStats stats) {
        System.out.println(StatsFormatter.format(stats));
    }

    /**
     * Печатает меню.
     */
    public void printMenu() {
        System.out.println("\n========== МЕНЮ ==========");
        System.out.println("  1 — Игра с человеком (консоль)");
        System.out.println("  2 — Турнир: 1000 раздач (последовательно)");
        System.out.println("  3 — Турнир: 1000 раздач (параллельно, 4 потока)");
        System.out.println("  4 — Сохранить состояние в JSON (saves/game-state.json)");
        System.out.println("  5 — Загрузить состояние из JSON (saves/game-state.json)");
        System.out.println("  0 — Выход");
        System.out.print("Выбор: ");
    }
}