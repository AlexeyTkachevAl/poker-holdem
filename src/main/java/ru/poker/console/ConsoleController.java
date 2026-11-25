package ru.poker.console;

import ru.poker.engine.PokerEngine;
import ru.poker.model.Player;
import ru.poker.player.HumanStrategy;
import ru.poker.player.PlayerStrategy;
import ru.poker.player.RandomBotStrategy;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;

/**
 * Запуск партии в консоли. Человек — игрок 0, остальные — случайные боты.
 */
public class ConsoleController {

    private final ConsoleView view = new ConsoleView();

    public void run() {
        Scanner scanner = new Scanner(System.in);
        // Зерно 42L дает фиксированную последовательность карт
        Random random = new Random(42L);

        Player human = new Player(0, "Вы", 1000);
        Player bot1 = new Player(1, "Бот-1", 1000);
        Player bot2 = new Player(2, "Бот-2", 1000);

        HumanStrategy humanStrategy = new HumanStrategy(scanner);
        Map<Integer, PlayerStrategy> strategies = new HashMap<>();
        strategies.put(0, humanStrategy);
        strategies.put(1, new RandomBotStrategy(new Random(1L)));
        strategies.put(2, new RandomBotStrategy(new Random(2L)));

        PokerEngine engine = new PokerEngine(List.of(human, bot1, bot2), strategies,
                random, 10, 20);

        view.printLine("=== Добро пожаловать в Техасский Холдем ===");
        view.printLine("Блайнды: 10/20. У каждого по 1000 фишек.");

        int handNumber = 1;
        while (human.getStack() > 0 && (bot1.getStack() > 0 || bot2.getStack() > 0)) {
            view.printLine("\n================ РАЗДАЧА " + handNumber + " ================");

            engine.playHand();

            view.printState(engine.getGame());
            view.printEvents(engine.getEvents());

            handNumber++;

            System.out.print("\nЕщё раздачу? (y/n): ");
            String ans = scanner.nextLine().trim();
            if (!ans.equalsIgnoreCase("y")) break;
        }

        view.printLine("\nИгра окончена. Спасибо за игру!");
    }
}