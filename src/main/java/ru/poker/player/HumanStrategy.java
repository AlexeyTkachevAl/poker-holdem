package ru.poker.player;

import ru.poker.engine.Action;
import ru.poker.engine.ActionType;
import ru.poker.model.Player;
import ru.poker.model.PokerGame;

import java.util.Scanner;

/**
 * Стратегия для игры за человека через консоль.
 * Запрашивает ввод с клавиатуры, когда приходит очередь хода.
 */
public class HumanStrategy implements PlayerStrategy {

    private final Scanner scanner;

    public HumanStrategy(Scanner scanner) {
        this.scanner = scanner;
    }

    @Override
    public Action decide(Player self, PokerGame game) {
        int toCall = game.getCurrentBet() - self.getCurrentBet();

        System.out.println("\n--- ВАШ ХОД ---");
        System.out.println("Ваши карты: " + self.getHand());
        System.out.println("На столе: " + (game.getCommunityCards().isEmpty() ? "—" : game.getCommunityCards()));
        System.out.println("Банк: " + game.getPot().total());
        System.out.println("Ваш стек: " + self.getStack());
        System.out.println("Ваша ставка в этом раунде: " + self.getCurrentBet());
        System.out.println("Ставка для колла: " + toCall);

        while (true) {
            System.out.println("Действия: ");
            if (toCall > 0) {
                System.out.println("  [f] Фолд");
                System.out.println("  [c] Колл (" + toCall + ")");
                System.out.println("  [r] Рейз");
            } else {
                System.out.println("  [k] Чек");
                System.out.println("  [r] Бет/Рейз");
            }
            System.out.println("  [a] Ва-банк (All-in)");
            System.out.print("> ");

            String input = scanner.nextLine().trim().toLowerCase();

            switch (input) {
                case "f":
                    if (toCall > 0) return Action.fold(self.getId());
                    System.out.println("Нельзя фолдить, если нет ставки. Используйте чек.");
                    break;
                case "c":
                    if (toCall > 0) return Action.call(self.getId());
                    System.out.println("Нет ставки для колла. Используйте чек.");
                    break;
                case "k":
                    if (toCall == 0) return Action.check(self.getId());
                    System.out.println("Нельзя чекнуть, есть ставка. Используйте колл или фолд.");
                    break;
                case "r":
                    System.out.print("Введите новую общую ставку (минимум " + (game.getCurrentBet() + game.getMinRaise()) + "): ");
                    try {
                        int amount = Integer.parseInt(scanner.nextLine().trim());
                        if (amount < game.getCurrentBet() + game.getMinRaise()) {
                            System.out.println("Ставка слишком мала.");
                        } else {
                            return Action.raise(self.getId(), amount);
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Введите число.");
                    }
                    break;
                case "a":
                    return Action.allIn(self.getId());
                default:
                    System.out.println("Неизвестная команда.");
            }
        }
    }
}